package com.example.induztek.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.example.induztek.data.remote.terreno.EquipoResponse
import com.example.induztek.data.remote.terreno.EquiposApi
import com.example.induztek.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.InputStream

data class FotosEquipo(
    val camara: Bitmap?,
    val galeria: Bitmap?
)

class EquipoFotoRepository(
    context: Context,
    private val api: EquiposApi =
        RetrofitClient.crearServicio(EquiposApi::class.java)
) {

    private val applicationContext = context.applicationContext

    private val maximoSubida = 5 * 1024 * 1024
    private val maximoOriginal = 20 * 1024 * 1024

    private val rutaFotoPermitida = Regex(
        "^/api/equipos/fotos/" +
                "([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-" +
                "[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-" +
                "[0-9a-fA-F]{12}\\.(?:jpg|png))$"
    )

    suspend fun guardarFotoCamara(
        equipoId: Long,
        bitmap: Bitmap
    ): EquipoResponse = withContext(Dispatchers.IO) {
        validarEquipoId(equipoId)

        val datos = convertirAJpeg(bitmap)

        subirFoto(
            equipoId = equipoId,
            origen = "camara",
            datos = datos
        )
    }

    suspend fun guardarFotoGaleria(
        equipoId: Long,
        uri: Uri
    ): EquipoResponse = withContext(Dispatchers.IO) {
        validarEquipoId(equipoId)

        val datosOriginales = abrirImagen(uri).use { entrada ->
            leerConLimite(entrada, maximoOriginal)
        }

        val bitmap = decodificarImagen(datosOriginales)

        val datos = try {
            convertirAJpeg(bitmap)
        } finally {
            bitmap.recycle()
        }

        subirFoto(
            equipoId = equipoId,
            origen = "galeria",
            datos = datos
        )
    }

    suspend fun cargarFotos(
        equipoId: Long
    ): FotosEquipo = withContext(Dispatchers.IO) {
        validarEquipoId(equipoId)

        val equipo = api.obtenerEquipo(equipoId)

        FotosEquipo(
            camara = descargarFoto(equipo.fotoCamaraUrl),
            galeria = descargarFoto(equipo.fotoGaleriaUrl)
        )
    }

    private suspend fun subirFoto(
        equipoId: Long,
        origen: String,
        datos: ByteArray
    ): EquipoResponse {
        require(datos.isNotEmpty()) {
            "La fotografía está vacía."
        }

        require(datos.size <= maximoSubida) {
            "La fotografía supera el máximo de 5 MB."
        }

        val cuerpo = datos.toRequestBody(
            "image/jpeg".toMediaType()
        )

        val archivo = MultipartBody.Part.createFormData(
            "archivo",
            "equipo_${equipoId}_${origen}.jpg",
            cuerpo
        )

        return api.subirFoto(
            id = equipoId,
            origen = origen,
            archivo = archivo
        )
    }

    private suspend fun descargarFoto(
        ruta: String?
    ): Bitmap? {
        if (ruta.isNullOrBlank()) {
            return null
        }

        val coincidencia = rutaFotoPermitida.matchEntire(ruta)
            ?: throw IllegalStateException(
                "El servidor devolvió una ruta de fotografía inválida."
            )

        val nombre = coincidencia.groupValues[1]

        return api.descargarFoto(nombre).use { respuesta ->
            val datos = respuesta.byteStream().use { entrada ->
                leerConLimite(entrada, maximoSubida)
            }

            decodificarImagen(datos)
        }
    }

    private fun convertirAJpeg(
        original: Bitmap
    ): ByteArray {
        val ladoMayor = maxOf(original.width, original.height)

        val reducida = if (ladoMayor > 1600) {
            val escala = 1600f / ladoMayor

            Bitmap.createScaledBitmap(
                original,
                (original.width * escala).toInt().coerceAtLeast(1),
                (original.height * escala).toInt().coerceAtLeast(1),
                true
            )
        } else {
            original
        }

        try {
            return ByteArrayOutputStream().use { salida ->
                check(
                    reducida.compress(
                        Bitmap.CompressFormat.JPEG,
                        90,
                        salida
                    )
                ) {
                    "No se pudo preparar la fotografía."
                }

                salida.toByteArray()
            }
        } finally {
            if (reducida !== original) {
                reducida.recycle()
            }
        }
    }

    private fun decodificarImagen(
        datos: ByteArray
    ): Bitmap {
        val opciones = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        BitmapFactory.decodeByteArray(
            datos,
            0,
            datos.size,
            opciones
        )

        require(
            opciones.outWidth > 0 &&
                    opciones.outHeight > 0
        ) {
            "El archivo no contiene una imagen válida."
        }

        val ladoMayor = maxOf(
            opciones.outWidth,
            opciones.outHeight
        )

        var muestra = 1

        while (ladoMayor / muestra > 1600) {
            muestra *= 2
        }

        opciones.inSampleSize = muestra
        opciones.inJustDecodeBounds = false

        return BitmapFactory.decodeByteArray(
            datos,
            0,
            datos.size,
            opciones
        ) ?: throw IllegalStateException(
            "No se pudo leer la fotografía."
        )
    }

    private fun abrirImagen(uri: Uri): InputStream {
        val resolver = applicationContext.contentResolver

        return resolver.openInputStream(uri)
            ?: resolver.openFileDescriptor(uri, "r")?.let {
                ParcelFileDescriptor.AutoCloseInputStream(it)
            }
            ?: throw IllegalStateException(
                "No se pudo abrir la imagen seleccionada."
            )
    }

    private fun leerConLimite(
        entrada: InputStream,
        limite: Int
    ): ByteArray {
        return ByteArrayOutputStream().use { salida ->
            val buffer = ByteArray(8192)
            var total = 0

            while (true) {
                val cantidad = entrada.read(buffer)

                if (cantidad == -1) {
                    break
                }

                total += cantidad

                require(total <= limite) {
                    "La imagen supera el máximo permitido de " +
                            "${limite / (1024 * 1024)} MB."
                }

                salida.write(buffer, 0, cantidad)
            }

            salida.toByteArray()
        }
    }

    private fun validarEquipoId(equipoId: Long) {
        require(equipoId > 0L) {
            "Debes seleccionar un equipo registrado."
        }
    }
}