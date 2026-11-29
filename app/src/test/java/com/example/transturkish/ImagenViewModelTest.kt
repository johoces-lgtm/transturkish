package com.example.transturkish

import android.app.Application
import android.net.Uri
import com.example.transturkish.data.ImagenDataStore
import com.example.transturkish.data.ImagenStorage
import com.example.transturkish.viewmodel.ImagenViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import java.io.File
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ImagenViewModelTest : StringSpec({

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    "Un usuario sin foto comienza con imagen nula" {

        runTest {

            val datos = mockk<ImagenDataStore>()
            val storage = mockk<ImagenStorage>()

            every {
                datos.obtenerRutaFoto("1")
            } returns flowOf(null)

            val vm = ImagenViewModel(
                mockk<Application>(),
                "1",
                datos,
                storage,
                StandardTestDispatcher(testScheduler)
            )

            advanceUntilIdle()

            vm.imagenUri.value shouldBe null
            vm.ocupado.value shouldBe false
            vm.error.value shouldBe null
        }
    }

    "Recuperar fotografia del usuario correcto" {

        runTest {

            val datos = mockk<ImagenDataStore>()
            val storage = mockk<ImagenStorage>()
            val uri = mockk<Uri>()

            every {
                datos.obtenerRutaFoto("2")
            } returns flowOf("perfil_2.jpg")

            every {
                storage.obtenerUriImagen("perfil_2.jpg")
            } returns uri

            val vm = ImagenViewModel(
                mockk<Application>(),
                "2",
                datos,
                storage,
                StandardTestDispatcher(testScheduler)
            )

            advanceUntilIdle()

            vm.imagenUri.value shouldBe uri

            verify(exactly = 1) {
                datos.obtenerRutaFoto("2")
            }
        }
    }

    "Guardar una fotografia actualiza la ruta y revision" {

        runTest {

            val datos = mockk<ImagenDataStore>(relaxed = true)
            val storage = mockk<ImagenStorage>()
            val uri = mockk<Uri>()
            val archivo = File("perfil_1.jpg")

            every {
                datos.obtenerRutaFoto("1")
            } returns flowOf(null)

            every {
                storage.guardarImagen(uri, "1")
            } returns archivo

            every {
                storage.obtenerUriImagen(archivo.absolutePath)
            } returns uri

            val vm = ImagenViewModel(
                mockk<Application>(),
                "1",
                datos,
                storage,
                StandardTestDispatcher(testScheduler)
            )

            advanceUntilIdle()

            val revisionAnterior = vm.revision.value

            vm.actualizarImagen(uri)

            advanceUntilIdle()

            vm.imagenUri.value shouldBe uri

            vm.revision.value shouldBe revisionAnterior + 1

            coVerify(exactly = 1) {
                datos.guardarRutaFoto(
                    "1", archivo.absolutePath
                )
            }
        }
    }

    "Eliminar foto borra la ruta del usuario" {

        runTest {

            val datos = mockk<ImagenDataStore>(relaxed = true)
            val storage = mockk<ImagenStorage>()
            val uri = mockk<Uri>()

            every {
                datos.obtenerRutaFoto("1")
            } returns flowOf("perfil_1.jpg")

            every {
                storage.obtenerUriImagen("perfil_1.jpg")
            } returns uri

            every {
                storage.eliminarImagen("1")
            } returns true

            val vm = ImagenViewModel(
                mockk<Application>(),
                "1",
                datos,
                storage,
                StandardTestDispatcher(testScheduler)
            )

            advanceUntilIdle()

            vm.eliminarImagen()

            advanceUntilIdle()

            vm.imagenUri.value shouldBe null
            vm.ocupado.value shouldBe false

            coVerify(exactly = 1) {
                datos.eliminarRutaFoto("1")
            }
        }
    }

    "Un error al eliminar conserva la foto" {

        runTest {

            val datos = mockk<ImagenDataStore>()
            val storage = mockk<ImagenStorage>()
            val uri = mockk<Uri>()

            every {
                datos.obtenerRutaFoto("1")
            } returns flowOf("perfil_1.jpg")

            every {
                storage.obtenerUriImagen("perfil_1.jpg")
            } returns uri

            every {
                storage.eliminarImagen("1")
            } returns false

            val vm = ImagenViewModel(
                mockk<Application>(),
                "1",
                datos,
                storage,
                StandardTestDispatcher(testScheduler)
            )

            advanceUntilIdle()

            vm.eliminarImagen()

            advanceUntilIdle()

            vm.imagenUri.value shouldBe uri
            vm.ocupado.value shouldBe false

            vm.error.value shouldBe
                "No se pudo completar la operacion de imagen"

            coVerify(exactly = 0) {
                datos.eliminarRutaFoto(any())
            }
        }
    }

    "Un error al guardar conserva el estado anterior" {

        runTest {

            val datos = mockk<ImagenDataStore>()
            val storage = mockk<ImagenStorage>()
            val uri = mockk<Uri>()

            every {
                datos.obtenerRutaFoto("1")
            } returns flowOf(null)

            every {
                storage.guardarImagen(uri, "1")
            } throws IOException("Error de escritura")

            val vm = ImagenViewModel(
                mockk<Application>(),
                "1",
                datos,
                storage,
                StandardTestDispatcher(testScheduler)
            )

            advanceUntilIdle()

            vm.actualizarImagen(uri)

            advanceUntilIdle()

            vm.imagenUri.value shouldBe null
            vm.ocupado.value shouldBe false

            vm.error.value shouldBe
                "No se pudo completar la operacion de imagen"

            coVerify(exactly = 0) {
                datos.guardarRutaFoto(any(), any())
            }
        }
    }

    "No se procesan dos eliminaciones simultaneas" {

        runTest {

            val datos = mockk<ImagenDataStore>(relaxed = true)
            val storage = mockk<ImagenStorage>()

            every {
                datos.obtenerRutaFoto("1")
            } returns flowOf(null)

            every {
                storage.eliminarImagen("1")
            } returns true

            val vm = ImagenViewModel(
                mockk<Application>(),
                "1",
                datos,
                storage,
                StandardTestDispatcher(testScheduler)
            )

            advanceUntilIdle()

            vm.eliminarImagen()
            vm.eliminarImagen()

            advanceUntilIdle()

            verify(exactly = 1) {
                storage.eliminarImagen("1")
            }
        }
    }
})