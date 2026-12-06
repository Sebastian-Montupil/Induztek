package com.example.induztek.model

data class RecuperarContrasenaUiState(
    val paso: Int = 1,
    val correo: String = "",
    val codigo: String = "",
    val contrasenaNueva: String = "",
    val confirmarContrasena: String = "",
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val mensajeExito: String? = null,
)
