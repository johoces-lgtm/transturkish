package com.example.transturkish

import com.example.transturkish.data.SesionDataStore
import com.example.transturkish.data.model.*
import com.example.transturkish.repository.AuthRepository
import com.example.transturkish.viewmodel.AuthViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import retrofit2.HttpException

@OptIn(ExperimentalCoroutinesApi::class)
class SesionViewModelTest : StringSpec({

    val perfil = PerfilUsuario(
        1L,
        "Estudiante",
        "prueba@example.com",
        "Santiago"
    )

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    "Recuperar una sesion guardada" {

        runTest {

            val repo = mockk<AuthRepository>()
            val datos = mockk<SesionDataStore>()

            coEvery {
                datos.obtenerToken()
            } returns "token-prueba"

            coEvery {
                repo.obtenerPerfil("token-prueba")
            } returns perfil

            val tokens = mutableListOf<String?>()
            val vm = AuthViewModel(repo, datos) { tokens.add(it) }

            advanceUntilIdle()

            vm.estado.value.usuario shouldBe perfil
            tokens.last() shouldBe "token-prueba"
            vm.estado.value.cargando shouldBe false
        }
    }

    "Sin token la aplicacion permanece como invitado" {

        runTest {

            val repo = mockk<AuthRepository>()
            val datos = mockk<SesionDataStore>()

            coEvery {
                datos.obtenerToken()
            } returns null

            val tokens = mutableListOf<String?>()
            val vm = AuthViewModel(repo, datos) { tokens.add(it) }

            advanceUntilIdle()

            vm.estado.value.usuario shouldBe null

            coVerify(exactly = 0) {
                repo.obtenerPerfil(any())
            }
        }
    }

    "Una sesion expirada elimina el token" {

        runTest {

            val repo = mockk<AuthRepository>()
            val datos = mockk<SesionDataStore>(relaxed = true)

            coEvery {
                datos.obtenerToken()
            } returns "token-expirado"

            coEvery {
                repo.obtenerPerfil("token-expirado")
            } throws mockk<HttpException> {
                every { code() } returns 401
            }

            val tokens = mutableListOf<String?>()
            val vm = AuthViewModel(repo, datos) { tokens.add(it) }

            advanceUntilIdle()

            vm.estado.value.usuario shouldBe null

            coVerify(exactly = 1) {
                datos.eliminarToken()
            }
        }
    }

    "Iniciar sesion guarda el token" {

        runTest {

            val repo = mockk<AuthRepository>()
            val datos = mockk<SesionDataStore>(relaxed = true)

            val login = LoginRequest(
                "prueba@example.com",
                "Clave123"
            )

            coEvery {
                datos.obtenerToken()
            } returns null

            coEvery {
                repo.iniciarSesion(login)
            } returns SesionResponse(
                "token-prueba", perfil
            )

            val tokens = mutableListOf<String?>()
            val vm = AuthViewModel(repo, datos) { tokens.add(it) }

            advanceUntilIdle()

            vm.iniciarSesion(login)

            advanceUntilIdle()

            vm.estado.value.usuario shouldBe perfil
            tokens.last() shouldBe "token-prueba"

            coVerify(exactly = 1) {
                datos.guardarToken("token-prueba")
            }
        }
    }

    "Cerrar sesion elimina el token persistente" {

        runTest {

            val repo = mockk<AuthRepository>(relaxed = true)
            val datos = mockk<SesionDataStore>(relaxed = true)

            coEvery {
                datos.obtenerToken()
            } returns "token-prueba"

            coEvery {
                repo.obtenerPerfil("token-prueba")
            } returns perfil

            val tokens = mutableListOf<String?>()
            val vm = AuthViewModel(repo, datos) { tokens.add(it) }

            advanceUntilIdle()

            vm.cerrarSesion()

            advanceUntilIdle()

            vm.estado.value.usuario shouldBe null
            tokens.last() shouldBe null

            coVerify(exactly = 1) {
                datos.eliminarToken()
            }
        }
    }
})