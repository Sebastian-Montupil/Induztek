package com.example.induztek.viewmodel

import com.example.induztek.data.repository.SesionRepository
import com.example.induztek.model.Rol
import com.example.induztek.model.Usuario
import com.example.induztek.network.CambiarContrasenaDto
import com.example.induztek.network.RecuperarRequestDto
import com.example.induztek.network.RestablecerRequestDto
import com.example.induztek.network.UsuarioApi
import com.example.induztek.network.UsuarioResponseDto
import com.example.induztek.network.UsuarioUpdateDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PerfilViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeUsuarioApi(
        var perfilResponse: UsuarioResponseDto = UsuarioResponseDto(),
        var shouldThrowHttp: Int? = null,
        var shouldThrowIo: Boolean = false,
        var shouldThrowGeneric: Boolean = false,
    ) : UsuarioApi {
        override suspend fun obtenerPerfilMe(): UsuarioResponseDto {
            if (shouldThrowHttp != null) {
                throw HttpException(Response.error<Any>(shouldThrowHttp!!, "".toResponseBody()))
            }
            if (shouldThrowIo) {
                throw IOException("Error de red")
            }
            if (shouldThrowGeneric) {
                throw RuntimeException("Error genérico")
            }
            return perfilResponse
        }

        override suspend fun actualizarPerfil(id: Long, request: UsuarioUpdateDto): UsuarioResponseDto {
            if (shouldThrowHttp != null) {
                throw HttpException(Response.error<Any>(shouldThrowHttp!!, "".toResponseBody()))
            }
            if (shouldThrowIo) {
                throw IOException("Error de red")
            }
            if (shouldThrowGeneric) {
                throw RuntimeException("Error genérico")
            }
            return perfilResponse.copy(nombre = request.nombre, correo = request.correo, ciudad = request.ciudad)
        }

        override suspend fun cambiarContrasena(id: Long, request: CambiarContrasenaDto) {
            if (shouldThrowHttp != null) {
                throw HttpException(Response.error<Any>(shouldThrowHttp!!, "".toResponseBody()))
            }
            if (shouldThrowIo) {
                throw IOException("Error de red")
            }
            if (shouldThrowGeneric) {
                throw RuntimeException("Error genérico")
            }
        }

        override suspend fun recuperarContrasena(request: RecuperarRequestDto): Response<Void> {
            return Response.success(null)
        }

        override suspend fun restablecerContrasena(request: RestablecerRequestDto): Response<Void> {
            return Response.success(null)
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val usuario = Usuario(
            id = "1",
            nombreCompleto = "Juan Perez",
            rut = "12345678-9",
            correo = "juan@induztek.cl",
            rol = Rol.JEFE_TECNICO,
            activo = true,
            cargo = "Santiago",
        )
        SesionRepository.establecerUsuario(usuario)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        SesionRepository.cerrarSesion()
    }

    @Test
    fun cargarPerfil_inicializaEstadoConUsuarioActual() {
        val api = FakeUsuarioApi()
        val viewModel = PerfilViewModel(api)
        val state = viewModel.uiState.value

        assertEquals("Juan Perez", state.nombre)
        assertEquals("juan@induztek.cl", state.correo)
        assertEquals("Santiago", state.ciudad)
        assertEquals("JEFE_TECNICO", state.rol)
    }

    @Test
    fun actualizarPerfil_sinSesion_muestraError() = runTest(testDispatcher) {
        SesionRepository.cerrarSesion()
        val api = FakeUsuarioApi()
        val viewModel = PerfilViewModel(api)

        viewModel.actualizarPerfil()
        val state = viewModel.uiState.value
        assertEquals("No se encontró el ID de usuario activo.", state.mensajeError)
    }

    @Test
    fun actualizarPerfil_camposVacios_muestraError() = runTest(testDispatcher) {
        val api = FakeUsuarioApi()
        val viewModel = PerfilViewModel(api)

        viewModel.onNombreCambia("")
        viewModel.onCorreoCambia("")
        viewModel.onCiudadCambia("")
        viewModel.actualizarPerfil()

        val state = viewModel.uiState.value
        assertEquals("Nombre, correo y ciudad son obligatorios.", state.mensajeError)
    }

    @Test
    fun actualizarPerfil_exitoso_actualizaEstado() = runTest(testDispatcher) {
        val dto = UsuarioResponseDto(id = 1, nombre = "Juan Actualizado", correo = "juan.nuevo@induztek.cl", ciudad = "Concepción")
        val api = FakeUsuarioApi(perfilResponse = dto)
        val viewModel = PerfilViewModel(api)

        viewModel.onNombreCambia("Juan Actualizado")
        viewModel.onCorreoCambia("juan.nuevo@induztek.cl")
        viewModel.onCiudadCambia("Concepción")
        viewModel.onContrasenaActualCambia("Abcdefg1!")

        viewModel.actualizarPerfil()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Perfil actualizado exitosamente.", state.mensajeExito)
        assertNull(state.mensajeError)
        assertEquals("Juan Actualizado", SesionRepository.usuarioActual.value?.nombreCompleto)
    }

    @Test
    fun actualizarPerfil_errorHttp401_muestraMensaje() = runTest(testDispatcher) {
        val api = FakeUsuarioApi(shouldThrowHttp = 401)
        val viewModel = PerfilViewModel(api)

        viewModel.onNombreCambia("Juan Actualizado")
        viewModel.onCorreoCambia("juan.nuevo@induztek.cl")
        viewModel.onCiudadCambia("Concepción")

        viewModel.actualizarPerfil()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Sesión expirada o no autorizada.", state.mensajeError)
    }

    @Test
    fun actualizarPerfil_errorHttp403_muestraMensaje() = runTest(testDispatcher) {
        val api = FakeUsuarioApi(shouldThrowHttp = 403)
        val viewModel = PerfilViewModel(api)

        viewModel.onNombreCambia("Juan Actualizado")
        viewModel.onCorreoCambia("juan.nuevo@induztek.cl")
        viewModel.onCiudadCambia("Concepción")

        viewModel.actualizarPerfil()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("No tienes permiso para actualizar este perfil.", state.mensajeError)
    }

    @Test
    fun actualizarPerfil_errorHttp500_muestraMensaje() = runTest(testDispatcher) {
        val api = FakeUsuarioApi(shouldThrowHttp = 500)
        val viewModel = PerfilViewModel(api)

        viewModel.onNombreCambia("Juan Actualizado")
        viewModel.onCorreoCambia("juan.nuevo@induztek.cl")
        viewModel.onCiudadCambia("Concepción")

        viewModel.actualizarPerfil()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Ocurrió un problema en el servidor.", state.mensajeError)
    }

    @Test
    fun actualizarPerfil_errorIo_muestraMensaje() = runTest(testDispatcher) {
        val api = FakeUsuarioApi(shouldThrowIo = true)
        val viewModel = PerfilViewModel(api)

        viewModel.onNombreCambia("Juan Actualizado")
        viewModel.onCorreoCambia("juan.nuevo@induztek.cl")
        viewModel.onCiudadCambia("Concepción")

        viewModel.actualizarPerfil()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("No se pudo conectar con el servidor.", state.mensajeError)
    }

    @Test
    fun actualizarPerfil_errorGenerico_muestraMensaje() = runTest(testDispatcher) {
        val api = FakeUsuarioApi(shouldThrowGeneric = true)
        val viewModel = PerfilViewModel(api)

        viewModel.onNombreCambia("Juan Actualizado")
        viewModel.onCorreoCambia("juan.nuevo@induztek.cl")
        viewModel.onCiudadCambia("Concepción")

        viewModel.actualizarPerfil()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.mensajeError)
    }

    @Test
    fun cambiarContrasena_camposVacios_muestraError() = runTest(testDispatcher) {
        val api = FakeUsuarioApi()
        val viewModel = PerfilViewModel(api)

        viewModel.onContrasenaActualCambia("")
        viewModel.onContrasenaNuevaCambia("")
        viewModel.onConfirmarContrasenaCambia("")
        viewModel.cambiarContrasena()

        val state = viewModel.uiState.value
        assertEquals("Todos los campos de contraseña son obligatorios.", state.mensajeErrorContrasena)
    }

    @Test
    fun cambiarContrasena_muyCorta_muestraError() = runTest(testDispatcher) {
        val api = FakeUsuarioApi()
        val viewModel = PerfilViewModel(api)

        viewModel.onContrasenaActualCambia("Abcdefg1!")
        viewModel.onContrasenaNuevaCambia("Ab1!")
        viewModel.onConfirmarContrasenaCambia("Ab1!")
        viewModel.cambiarContrasena()

        val state = viewModel.uiState.value
        assertEquals("La contraseña debe tener al menos 8 caracteres.", state.mensajeErrorContrasena)
    }

    @Test
    fun cambiarContrasena_noCoinciden_muestraError() = runTest(testDispatcher) {
        val api = FakeUsuarioApi()
        val viewModel = PerfilViewModel(api)

        viewModel.onContrasenaActualCambia("Abcdefg1!")
        viewModel.onContrasenaNuevaCambia("Newpass1!")
        viewModel.onConfirmarContrasenaCambia("OtraClave2@")
        viewModel.cambiarContrasena()

        val state = viewModel.uiState.value
        assertEquals("Las nuevas contraseñas no coinciden.", state.mensajeErrorContrasena)
    }

    @Test
    fun cambiarContrasena_exitoso_actualizaEstado() = runTest(testDispatcher) {
        val api = FakeUsuarioApi()
        val viewModel = PerfilViewModel(api)

        viewModel.onContrasenaActualCambia("Abcdefg1!")
        viewModel.onContrasenaNuevaCambia("Newpass1!")
        viewModel.onConfirmarContrasenaCambia("Newpass1!")

        viewModel.cambiarContrasena()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Contraseña cambiada exitosamente.", state.mensajeExitoContrasena)
        assertNull(state.mensajeErrorContrasena)
    }

    @Test
    fun cambiarContrasena_errorHttp401_muestraMensaje() = runTest(testDispatcher) {
        val api = FakeUsuarioApi(shouldThrowHttp = 401)
        val viewModel = PerfilViewModel(api)

        viewModel.onContrasenaActualCambia("Abcdefg1!")
        viewModel.onContrasenaNuevaCambia("Newpass1!")
        viewModel.onConfirmarContrasenaCambia("Newpass1!")

        viewModel.cambiarContrasena()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("La contraseña actual es incorrecta o la sesión expiró.", state.mensajeErrorContrasena)
    }

    @Test
    fun cambiarContrasena_errorHttp403_muestraMensaje() = runTest(testDispatcher) {
        val api = FakeUsuarioApi(shouldThrowHttp = 403)
        val viewModel = PerfilViewModel(api)

        viewModel.onContrasenaActualCambia("Abcdefg1!")
        viewModel.onContrasenaNuevaCambia("Newpass1!")
        viewModel.onConfirmarContrasenaCambia("Newpass1!")

        viewModel.cambiarContrasena()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("No tienes permiso para realizar esta acción.", state.mensajeErrorContrasena)
    }

    @Test
    fun cambiarContrasena_errorHttp500_muestraMensaje() = runTest(testDispatcher) {
        val api = FakeUsuarioApi(shouldThrowHttp = 500)
        val viewModel = PerfilViewModel(api)

        viewModel.onContrasenaActualCambia("Abcdefg1!")
        viewModel.onContrasenaNuevaCambia("Newpass1!")
        viewModel.onConfirmarContrasenaCambia("Newpass1!")

        viewModel.cambiarContrasena()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Ocurrió un problema en el servidor.", state.mensajeErrorContrasena)
    }

    @Test
    fun cambiarContrasena_errorIo_muestraMensaje() = runTest(testDispatcher) {
        val api = FakeUsuarioApi(shouldThrowIo = true)
        val viewModel = PerfilViewModel(api)

        viewModel.onContrasenaActualCambia("Abcdefg1!")
        viewModel.onContrasenaNuevaCambia("Newpass1!")
        viewModel.onConfirmarContrasenaCambia("Newpass1!")

        viewModel.cambiarContrasena()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("No se pudo conectar con el servidor.", state.mensajeErrorContrasena)
    }

    @Test
    fun limpiarMensajes_eliminaError() {
        val api = FakeUsuarioApi()
        val viewModel = PerfilViewModel(api)
        viewModel.onNombreCambia("")
        viewModel.actualizarPerfil()
        viewModel.limpiarMensajes()

        val state = viewModel.uiState.value
        assertNull(state.mensajeError)
        assertNull(state.mensajeExito)
        assertNull(state.mensajeErrorContrasena)
        assertNull(state.mensajeExitoContrasena)
    }
}
