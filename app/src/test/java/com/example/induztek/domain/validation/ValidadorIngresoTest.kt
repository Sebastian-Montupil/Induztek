package com.example.induztek.domain.validation

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadorIngresoTest {

    @Test
    fun correoVacioDevuelveError() {
        assertNotNull(ValidadorIngreso.validarCorreo(""))
        assertNotNull(ValidadorIngreso.validarCorreo("   "))
    }

    @Test
    fun correoConFormatoIncorrectoDevuelveError() {
        val correos = listOf(
            "sebastian",
            "sebastian@",
            "@empresa.cl",
            "sebastian@empresa",
            "sebastian@@empresa.cl",
            "sebas tian@empresa.cl",
            "sebastian@empresa..cl",
            ".sebastian@empresa.cl",
            "sebastian.@empresa.cl",
            "sebastian@empresa.cl.",
        )

        correos.forEach { correo ->
            assertNotNull(
                "Debía rechazar el correo: $correo",
                ValidadorIngreso.validarCorreo(correo),
            )
        }
    }

    @Test
    fun correoValidoNoDevuelveError() {
        assertNull(
            ValidadorIngreso.validarCorreo("sebastian@empresa.cl"),
        )

        assertNull(
            ValidadorIngreso.validarCorreo("vicente+terreno@empresa.cl"),
        )
    }

    @Test
    fun correoConEspaciosEnLosExtremosEsAceptado() {
        assertNull(
            ValidadorIngreso.validarCorreo("  sebastian@empresa.cl  "),
        )
    }

    @Test
    fun contrasenaVaciaDevuelveError() {
        assertNotNull(ValidadorIngreso.validarContrasena(""))
        assertNotNull(ValidadorIngreso.validarContrasena("   "))
    }

    @Test
    fun ingresoNoImponeReglasDeCreacionDeContrasena() {
        assertNull(ValidadorIngreso.validarContrasena("12345"))
        assertNull(ValidadorIngreso.validarContrasena("Mi clave actual"))
    }
}