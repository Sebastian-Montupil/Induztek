package com.example.induztek.domain.validation

object ValidadorIngreso {

    private val formatoCorreo =
        Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun validarCorreo(valor: String): String? {
        val correo = valor.trim()

        if (correo.isEmpty()) {
            return "Ingresa tu correo electrónico."
        }

        if (
            !formatoCorreo.matches(correo) ||
            correo.contains("..") ||
            correo.startsWith(".") ||
            correo.contains(".@") ||
            correo.endsWith(".")
        ) {
            return "Ingresa un correo válido. Ejemplo: usuario@empresa.cl."
        }

        return null
    }

    fun validarContrasena(valor: String): String? {
        if (valor.isBlank()) {
            return "Ingresa tu contraseña."
        }

        return null
    }
}