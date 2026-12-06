package com.example.induztek.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.induztek.domain.validation.ValidadorContrasena
import com.example.induztek.model.RecuperarContrasenaUiState
import com.example.induztek.network.RecuperarRequestDto
import com.example.induztek.network.RestablecerRequestDto
import com.example.induztek.network.RetrofitClient
import com.example.induztek.network.UsuarioApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class RecuperarContrasenaViewModel(
    private val usuarioApi: UsuarioApi = RetrofitClient.crearServicio(UsuarioApi::class.java),
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarContrasenaUiState())
    val uiState: StateFlow<RecuperarContrasenaUiState> = _uiState.asStateFlow()

    fun onCorreoCambia(correo: String) {
        _uiState.update { it.copy(correo = correo, mensajeError = null, mensajeExito = null) }
    }

    fun onCodigoCambia(codigo: String) {
        _uiState.update { it.copy(codigo = codigo, mensajeError = null, mensajeExito = null) }
    }

    fun onContrasenaNuevaCambia(pass: String) {
        _uiState.update { it.copy(contrasenaNueva = pass, mensajeError = null, mensajeExito = null) }
    }

    fun onConfirmarContrasenaCambia(pass: String) {
        _uiState.update { it.copy(confirmarContrasena = pass, mensajeError = null, mensajeExito = null) }
    }

    fun solicitarCodigo() {
        val currentState = _uiState.value
        if (currentState.cargando) {
            return
        }

        val correo = currentState.correo.trim()
        if (correo.isEmpty() || !correo.contains("@") || !correo.contains(".")) {
            _uiState.update { it.copy(mensajeError = "Por favor ingrese un correo electrónico válido.") }
            return
        }

        _uiState.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }

        viewModelScope.launch {
            try {
                val dto = RecuperarRequestDto(correo = correo)
                val response = usuarioApi.recuperarContrasena(dto)
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            paso = 2,
                            mensajeExito = "Código de recuperación enviado a su correo.",
                            mensajeError = null,
                        )
                    }
                } else {
                    val code = response.code()
                    val mensaje = when (code) {
                        404 -> "El correo electrónico no se encuentra registrado."
                        500 -> "Ocurrió un problema en el servidor."
                        else -> "Error al solicitar código ($code)."
                    }
                    _uiState.update { it.copy(cargando = false, mensajeError = mensaje) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                val mensaje = when (e.code()) {
                    404 -> "El correo electrónico no se encuentra registrado."
                    500 -> "Ocurrió un problema en el servidor."
                    else -> "Error al solicitar código (${e.code()})."
                }
                _uiState.update { it.copy(cargando = false, mensajeError = mensaje) }
            } catch (e: IOException) {
                _uiState.update { it.copy(cargando = false, mensajeError = "No se pudo conectar con el servidor.") }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, mensajeError = "Error: ${e.localizedMessage ?: "Desconocido"}") }
            }
        }
    }

    fun restablecerContrasena(onExito: () -> Unit) {
        val currentState = _uiState.value
        if (currentState.cargando) {
            return
        }

        val correo = currentState.correo.trim()
        val codigo = currentState.codigo.trim()
        val nueva = currentState.contrasenaNueva
        val confirmar = currentState.confirmarContrasena

        if (codigo.length != 6 || !codigo.all { it.isDigit() }) {
            _uiState.update { it.copy(mensajeError = "El código debe tener exactamente 6 dígitos numéricos.") }
            return
        }

        val errorContrasena = ValidadorContrasena.validar(nueva)
        if (errorContrasena != null) {
            _uiState.update { it.copy(mensajeError = errorContrasena) }
            return
        }

        if (nueva != confirmar) {
            _uiState.update { it.copy(mensajeError = "Las nuevas contraseñas no coinciden.") }
            return
        }

        _uiState.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }

        viewModelScope.launch {
            try {
                val dto = RestablecerRequestDto(correo = correo, codigo = codigo, nueva = nueva)
                val response = usuarioApi.restablecerContrasena(dto)
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeExito = "Contraseña restablecida exitosamente. Ya puede iniciar sesión.",
                            mensajeError = null,
                        )
                    }
                    onExito()
                } else {
                    val code = response.code()
                    val mensaje = when (code) {
                        400 -> "El código de recuperación es inválido o ha expirado."
                        500 -> "Ocurrió un problema en el servidor."
                        else -> "Error al restablecer contraseña ($code)."
                    }
                    _uiState.update { it.copy(cargando = false, mensajeError = mensaje) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                val mensaje = when (e.code()) {
                    400 -> "El código de recuperación es inválido o ha expirado."
                    500 -> "Ocurrió un problema en el servidor."
                    else -> "Error al restablecer contraseña (${e.code()})."
                }
                _uiState.update { it.copy(cargando = false, mensajeError = mensaje) }
            } catch (e: IOException) {
                _uiState.update { it.copy(cargando = false, mensajeError = "No se pudo conectar con el servidor.") }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, mensajeError = "Error: ${e.localizedMessage ?: "Desconocido"}") }
            }
        }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensajeError = null, mensajeExito = null) }
    }
}
