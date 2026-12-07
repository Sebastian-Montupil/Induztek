package com.example.induztek.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.induztek.data.repository.EquipoFotoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import kotlin.coroutines.coroutineContext

data class EquipoFotoUiState(
    val equipoId: Long? = null,
    val fotoCamara: Bitmap? = null,
    val fotoGaleria: Bitmap? = null,
    val cargando: Boolean = false,
    val subiendo: Boolean = false,
    val mensaje: String? = null
)

class EquipoFotoViewModel(
    private val repository: EquipoFotoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EquipoFotoUiState())
    val uiState = _uiState.asStateFlow()

    private var cargaJob: Job? = null

    fun seleccionarEquipo(equipoId: Long?) {
        cargaJob?.cancel()

        val idValido = equipoId?.takeIf { it > 0L }

        _uiState.update {
            it.copy(
                equipoId = idValido,
                fotoCamara = null,
                fotoGaleria = null,
                cargando = false
            )
        }

        if (idValido != null) {
            cargarFotos(idValido)
        }
    }

    fun recargarFotos() {
        val equipoId = _uiState.value.equipoId ?: return
        cargarFotos(equipoId)
    }

    fun guardarFotoCamara(equipoId: Long, bitmap: Bitmap) {
        subirFoto(equipoId) {
            repository.guardarFotoCamara(equipoId, bitmap)
        }
    }

    fun guardarFotoGaleria(equipoId: Long, uri: Uri) {
        subirFoto(equipoId) {
            repository.guardarFotoGaleria(equipoId, uri)
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }

    private fun cargarFotos(
        equipoId: Long,
        despuesDeSubir: Boolean = false
    ) {
        cargaJob?.cancel()

        _uiState.update { it.copy(cargando = true) }

        cargaJob = viewModelScope.launch {
            try {
                val fotos = repository.cargarFotos(equipoId)

                if (_uiState.value.equipoId == equipoId) {
                    _uiState.update {
                        it.copy(
                            fotoCamara = fotos.camara,
                            fotoGaleria = fotos.galeria
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (_uiState.value.equipoId == equipoId) {
                    val mensaje = if (despuesDeSubir) {
                        "La foto se guardó, pero no se pudo actualizar " +
                                "la vista. Intenta recargar."
                    } else {
                        "No se pudieron cargar las fotos. " +
                                "Comprueba la conexión e intenta nuevamente."
                    }

                    _uiState.update { it.copy(mensaje = mensaje) }
                }
            } finally {
                if (
                    coroutineContext.isActive &&
                    _uiState.value.equipoId == equipoId
                ) {
                    _uiState.update { it.copy(cargando = false) }
                }
            }
        }
    }

    private fun subirFoto(
        equipoId: Long,
        operacion: suspend () -> Unit
    ) {
        if (_uiState.value.subiendo) return

        if (equipoId <= 0L) {
            _uiState.update {
                it.copy(mensaje = "Debes seleccionar un equipo registrado.")
            }
            return
        }

        _uiState.update {
            it.copy(subiendo = true, mensaje = null)
        }

        viewModelScope.launch {
            try {
                operacion()

                _uiState.update {
                    it.copy(
                        mensaje = "Foto guardada en el servidor " +
                                "para el equipo $equipoId."
                    )
                }

                if (_uiState.value.equipoId == equipoId) {
                    cargarFotos(equipoId, despuesDeSubir = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                _uiState.update {
                    it.copy(
                        mensaje = e.message ?: "La fotografía no es válida."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        mensaje = "No se pudo confirmar la subida. " +
                                "Comprueba la conexión y recarga las fotos " +
                                "antes de volver a intentarlo."
                    )
                }
            } finally {
                _uiState.update { it.copy(subiendo = false) }
            }
        }
    }
}

class EquipoFotoViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val applicationContext = context.applicationContext

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EquipoFotoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EquipoFotoViewModel(
                EquipoFotoRepository(applicationContext)
            ) as T
        }

        throw IllegalArgumentException("ViewModel desconocido.")
    }
}