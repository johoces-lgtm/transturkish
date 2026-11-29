package com.example.transturkish.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.transturkish.data.EstadoDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EstadoViewModel @JvmOverloads constructor(
    application: Application,
    private val estadoDataStore: EstadoDataStore =
        EstadoDataStore(application)
) : AndroidViewModel(application) {

    private val _activo =
        MutableStateFlow<Boolean?>(null)

    val activo = _activo.asStateFlow()

    private val _mostrarMensaje =
        MutableStateFlow(false)

    val mostrarMensaje =
        _mostrarMensaje.asStateFlow()

    private val _guardando =
        MutableStateFlow(false)

    val guardando = _guardando.asStateFlow()

    private val _error =
        MutableStateFlow<String?>(null)

    val error = _error.asStateFlow()

    init {
        cargarEstado()
    }

    private fun cargarEstado() {

        viewModelScope.launch {

            try {

                _activo.value =
                    estadoDataStore.obtenerEstado().first() ?: false

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _activo.value = false

                _error.value =
                    "No se pudieron cargar las preferencias"
            }
        }
    }

    fun alternarEstado() {

        val actual = _activo.value ?: return

        if (_guardando.value) return

        _guardando.value = true
        _error.value = null

        viewModelScope.launch {

            try {

                val nuevoValor = !actual

                estadoDataStore.guardarEstado(nuevoValor)

                _activo.value = nuevoValor

                _mostrarMensaje.value = true

                delay(1200)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _error.value =
                    "No se pudo guardar la preferencia"

            } finally {

                _mostrarMensaje.value = false

                _guardando.value = false
            }
        }
    }
}