package com.example.transturkish

import android.app.Application
import com.example.transturkish.data.EstadoDataStore
import com.example.transturkish.viewmodel.EstadoViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class EstadoViewModelTest : StringSpec({

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    "Sin preferencia guardada se utiliza tema claro" {

        runTest {

            val datos = mockk<EstadoDataStore>()

            every {
                datos.obtenerEstado()
            } returns flowOf(null)

            val vm = EstadoViewModel(
                mockk<Application>(), datos
            )

            advanceUntilIdle()

            vm.activo.value shouldBe false
        }
    }

    "Recuperar modo oscuro guardado" {

        runTest {

            val datos = mockk<EstadoDataStore>()

            every {
                datos.obtenerEstado()
            } returns flowOf(true)

            val vm = EstadoViewModel(
                mockk<Application>(), datos
            )

            advanceUntilIdle()

            vm.activo.value shouldBe true
        }
    }

    "Activar modo oscuro guarda la preferencia" {

        runTest {

            val datos = mockk<EstadoDataStore>()

            every {
                datos.obtenerEstado()
            } returns flowOf(false)

            coEvery {
                datos.guardarEstado(true)
            } returns Unit

            val vm = EstadoViewModel(
                mockk<Application>(), datos
            )

            advanceUntilIdle()

            vm.alternarEstado()

            advanceUntilIdle()

            vm.activo.value shouldBe true

            coVerify(exactly = 1) {
                datos.guardarEstado(true)
            }
        }
    }

    "Desactivar modo oscuro guarda tema claro" {

        runTest {

            val datos = mockk<EstadoDataStore>()

            every {
                datos.obtenerEstado()
            } returns flowOf(true)

            coEvery {
                datos.guardarEstado(false)
            } returns Unit

            val vm = EstadoViewModel(
                mockk<Application>(), datos
            )

            advanceUntilIdle()

            vm.alternarEstado()

            advanceUntilIdle()

            vm.activo.value shouldBe false
        }
    }

    "Un error al guardar conserva el estado anterior" {

        runTest {

            val datos = mockk<EstadoDataStore>()

            every {
                datos.obtenerEstado()
            } returns flowOf(false)

            coEvery {
                datos.guardarEstado(true)
            } throws IOException("Error de escritura")

            val vm = EstadoViewModel(
                mockk<Application>(), datos
            )

            advanceUntilIdle()

            vm.alternarEstado()

            advanceUntilIdle()

            vm.activo.value shouldBe false

            vm.error.value shouldBe
                "No se pudo guardar la preferencia"
        }
    }

    "Se evitan escrituras simultaneas" {

        runTest {

            val datos = mockk<EstadoDataStore>()

            every {
                datos.obtenerEstado()
            } returns flowOf(false)

            coEvery {
                datos.guardarEstado(true)
            } returns Unit

            val vm = EstadoViewModel(
                mockk<Application>(), datos
            )

            advanceUntilIdle()

            vm.alternarEstado()
            vm.alternarEstado()

            advanceUntilIdle()

            coVerify(exactly = 1) {
                datos.guardarEstado(true)
            }
        }
    }

    "Un error de lectura utiliza tema claro" {

        runTest {

            val datos = mockk<EstadoDataStore>()

            every {
                datos.obtenerEstado()
            } throws IOException("Error de lectura")

            val vm = EstadoViewModel(
                mockk<Application>(), datos
            )

            advanceUntilIdle()

            vm.activo.value shouldBe false

            vm.error.value shouldBe
                "No se pudieron cargar las preferencias"
        }
    }
})