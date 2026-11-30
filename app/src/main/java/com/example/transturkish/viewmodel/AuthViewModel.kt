package com.example.transturkish.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.transturkish.data.SesionDataStore
import com.example.transturkish.data.model.LoginRequest
import com.example.transturkish.data.model.RegistroRequest
import com.example.transturkish.model.AuthUiState
import com.example.transturkish.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository(),
    private val almacenamiento: SesionDataStore? = null,
    private val actualizarTokenCompartido: (String?) -> Unit = {}
) : ViewModel() {

    private val _estado = MutableStateFlow(AuthUiState())

    val estado = _estado.asStateFlow()

    private var token: String? = null

    init {
        if (almacenamiento != null) {
            restaurarSesion()
        }
    }

    fun restaurarSesion() {

        if (_estado.value.usuario != null) return

        val datos = almacenamiento ?: return

        ejecutar {

            val guardado = datos.obtenerToken()

            if (guardado != null) {

                try {

                    val perfil = repository.obtenerPerfil(guardado)

                    token = guardado
                    actualizarTokenCompartido(guardado)

                    _estado.update {
                        it.copy(usuario = perfil)
                    }

                } catch (e: HttpException) {

                    if (e.code() == 401) {

                        datos.eliminarToken()

                        token = null
                        actualizarTokenCompartido(null)

                        _estado.update {
                            it.copy(usuario = null)
                        }

                    } else {
                        throw e
                    }
                }
            }
        }
    }

    fun registrar(datos: RegistroRequest) {

        ejecutar {

            repository.registrar(datos)

            _estado.update {
                it.copy(registroCompleto = true)
            }
        }
    }

    fun iniciarSesion(datos: LoginRequest) {

        ejecutar {

            val sesion = repository.iniciarSesion(datos)

            almacenamiento?.guardarToken(sesion.token)

            token = sesion.token
            actualizarTokenCompartido(sesion.token)

            _estado.update {
                it.copy(usuario = sesion.usuario)
            }
        }
    }

    fun cerrarSesion() {

        val tokenActual = token ?: return

        ejecutar {

            try {

                repository.cerrarSesion(tokenActual)

            } catch (e: HttpException) {

                if (e.code() != 401) {
                    throw e
                }
            }

            almacenamiento?.eliminarToken()

            token = null
            actualizarTokenCompartido(null)

            _estado.update {
                it.copy(usuario = null)
            }
        }
    }

    fun limpiarResultado() {

        if (_estado.value.cargando) return

        _estado.update {
            it.copy(
                error = null,
                registroCompleto = false
            )
        }
    }

    private fun ejecutar(
        operacion: suspend () -> Unit
    ) {

        if (_estado.value.cargando) return

        _estado.update {
            it.copy(
                cargando = true,
                error = null,
                registroCompleto = false
            )
        }

        viewModelScope.launch {

            try {

                operacion()

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                val mensaje = when (e.code()) {

                    400 -> "Revisa los datos ingresados"

                    401 -> "Correo o contraseña incorrectos"

                    403 -> "Registro no habilitado para este correo"
                    409 -> "Este correo ya está registrado"

                    else -> "Error del servidor"
                }

                _estado.update {
                    it.copy(error = mensaje)
                }

            } catch (e: Exception) {

                _estado.update {
                    it.copy(
                        error = "No se pudo conectar con el servidor"
                    )
                }

            } finally {

                _estado.update {
                    it.copy(cargando = false)
                }
            }
        }
    }
}