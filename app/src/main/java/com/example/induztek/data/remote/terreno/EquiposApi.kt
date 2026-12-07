package com.example.induztek.data.remote.terreno

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface EquiposApi {

    @GET("api/equipos")
    suspend fun listarEquipos(
        @Query("clienteId") clienteId: String? = null,
        @Query("instalacionId") instalacionId: String? = null
    ): List<EquipoResponse>

    @GET("api/equipos/{id}")
    suspend fun obtenerEquipo(
        @Path("id") id: Long
    ): EquipoResponse

    @POST("api/equipos")
    suspend fun registrarEquipo(
        @Body request: RegistrarEquipoRequest
    ): EquipoResponse

    @Multipart
    @POST("api/equipos/{id}/fotos/{origen}")
    suspend fun subirFoto(
        @Path("id") id: Long,
        @Path("origen") origen: String,
        @Part archivo: MultipartBody.Part
    ): EquipoResponse

    @Streaming
    @GET("api/equipos/fotos/{nombre}")
    suspend fun descargarFoto(
        @Path("nombre") nombre: String
    ): ResponseBody
}

interface InstrumentosApi {

    @GET("api/instrumentos")
    suspend fun listarInstrumentos(): List<InstrumentoResponse>

    @GET("api/instrumentos/{id}")
    suspend fun obtenerInstrumento(
        @Path("id") id: Long
    ): InstrumentoResponse

    @POST("api/instrumentos")
    suspend fun registrarInstrumento(
        @Body request: RegistrarInstrumentoRequest
    ): InstrumentoResponse
}

interface CalibracionesApi {

    @GET("api/calibraciones")
    suspend fun listarCalibraciones(
        @Query("instrumentoId") instrumentoId: Long? = null
    ): List<CalibracionResponse>

    @GET("api/calibraciones/{id}")
    suspend fun obtenerCalibracion(
        @Path("id") id: Long
    ): CalibracionResponse

    @POST("api/calibraciones")
    suspend fun registrarCalibracion(
        @Body request: RegistrarCalibracionRequest
    ): CalibracionResponse
}