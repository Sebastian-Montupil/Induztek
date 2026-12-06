package com.example.induztek.domain.validation

object ValidadorContrasena {

    private val upperCaseRegex = Regex(".*[A-Z].*")
    private val lowerCaseRegex = Regex(".*[a-z].*")
    private val digitRegex = Regex(".*\\d.*")
    private val specialCharRegex = Regex(".*[!@#\$%^&*(),.?\":{}|<>_\\-+=\\[\\]\\\\/].*")

    fun validar(contrasena: String): String? {
        if (contrasena.length < 8) {
            return "La contraseña debe tener al menos 8 caracteres."
        }
        if (!upperCaseRegex.matches(contrasena)) {
            return "La contraseña debe contener al menos una letra mayúscula."
        }
        if (!lowerCaseRegex.matches(contrasena)) {
            return "La contraseña debe contener al menos una letra minúscula."
        }
        if (!digitRegex.matches(contrasena)) {
            return "La contraseña debe contener al menos un número."
        }
        if (!specialCharRegex.matches(contrasena)) {
            return "La contraseña debe contener al menos un carácter especial."
        }
        return null
    }
}
