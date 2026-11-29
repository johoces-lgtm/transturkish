package com.example.transturkish.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.transturkish.data.ImagenDataStore
import com.example.transturkish.data.ImagenStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ImagenViewModel @JvmOverloads constructor(
    application: Application,
    private val usuarioId: String = "invitado",
    private val imagenDataStore: ImagenDataStore =
        ImagenDataStore(application),
    private val imagenStorage: ImagenStorage =
        ImagenStorage(application),
    private val dispatcherIO: kotlinx.coroutines.CoroutineDispatcher =
        Dispatchers.IO
) : AndroidViewModel(application) {

    private val _imagenUri = MutableStateFlow<Uri?>(null)
    val imagenUri = _imagenUri.asStateFlow()

    private val _revision = MutableStateFlow(0)
    val revision = _revision.asStateFlow()

    private val _ocupado = MutableStateFlow(false)
    val ocupado = _ocupado.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        cargarImagenGuardada()
    }

    private fun cargarImagenGuardada() {

        ejecutar {

            val ruta = imagenDataStore
                .obtenerRutaFoto(usuarioId)
                .first()

            _imagenUri.value = withContext(dispatcherIO) {

                ruta?.let {
                    imagenStorage.obtenerUriImagen(it)
                }
            }

            _revision.value += 1
        }
    }

    fun actualizarImagen(uri: Uri) {

        ejecutar {

            val archivo = withContext(dispatcherIO) {

                imagenStorage.guardarImagen(uri, usuarioId)
            }

            imagenDataStore.guardarRutaFoto(
                usuarioId,
                archivo.absolutePath
            )

            _imagenUri.value = withContext(dispatcherIO) { imagenStorage.obtenerUriImagen(archivo.absolutePath) }

            _revision.value += 1
        }
    }

    fun eliminarImagen() {

        ejecutar {

            val eliminada = withContext(dispatcherIO) {

                imagenStorage.eliminarImagen(usuarioId)
            }

            if (!eliminada) {
                throw IllegalStateException("No se pudo eliminar la foto")
            }

            imagenDataStore.eliminarRutaFoto(usuarioId)

            _imagenUri.value = null

            _revision.value += 1
        }
    }

    private fun ejecutar(operacion: suspend () -> Unit) {

        if (_ocupado.value) return

        _ocupado.value = true
        _error.value = null

        viewModelScope.launch {

            try {

                operacion()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _error.value = "No se pudo completar la operacion de imagen"

            } finally {

                _ocupado.value = false
            }
        }
    }
}

class ImagenViewModelFactory(
    private val application: Application,
    private val usuarioId: String
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(ImagenViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return ImagenViewModel(
                application,
                usuarioId
            ) as T
        }

        throw IllegalArgumentException("ViewModel desconocido")
    }
}