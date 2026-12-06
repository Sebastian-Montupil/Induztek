package com.example.induztek.network

data class RestablecerRequestDto(
    val correo: String,
    val codigo: String,
    val nueva: String,
)
