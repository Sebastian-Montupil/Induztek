package com.example.induztek.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadorContrasenaTest {

    @Test
    fun validar_contrasenaValida_retornaNull() {
        val resultado = ValidadorContrasena.validar("Abcdefg1!")
        assertNull(resultado)
    }

    @Test
    fun validar_menosDeOchoCaracteres_retornaError() {
        val resultado = ValidadorContrasena.validar("Ab1!")
        assertEquals("La contraseña debe tener al menos 8 caracteres.", resultado)
    }

    @Test
    fun validar_sinMayuscula_retornaError() {
        val resultado = ValidadorContrasena.validar("abcdefg1!")
        assertEquals("La contraseña debe contener al menos una letra mayúscula.", resultado)
    }

    @Test
    fun validar_sinMinuscula_retornaError() {
        val resultado = ValidadorContrasena.validar("ABCDEFG1!")
        assertEquals("La contraseña debe contener al menos una letra minúscula.", resultado)
    }

    @Test
    fun validar_sinNumero_retornaError() {
        val resultado = ValidadorContrasena.validar("Abcdefgh!")
        assertEquals("La contraseña debe contener al menos un número.", resultado)
    }

    @Test
    fun validar_sinCaracterEspecial_retornaError() {
        val resultado = ValidadorContrasena.validar("Abcdefg12")
        assertEquals("La contraseña debe contener al menos un carácter especial.", resultado)
    }
}
