package com.example.transturkish

import com.example.transturkish.data.model.*
import com.example.transturkish.repository.AuthRepository
import com.example.transturkish.viewmodel.AuthViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import java.io.IOException
import io.mockk.every
import retrofit2.HttpException

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest : StringSpec({

val perfil = PerfilUsuario(
        id = 1L,
        nombre = "Estudiante",
        correo = "prueba@example.com",
        direccion = "Santiago"
    )

val login = LoginRequest(
        correo = perfil.correo,
        clave = "Clave123"
    )

val registro = RegistroRequest(
        nombre = perfil.nombre,
        correo = perfil.correo,
        clave = "Clave123",
        direccion = perfil.direccion,
        aceptaTerminos = true
    )

beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

afterTest {
        Dispatchers.resetMain()
    }

    "La aplicacion comienza sin usuario autenticado" {

        val vm = AuthViewModel(mockk())

vm.estado.value.usuario shouldBe null
        vm.estado.value.cargando shouldBe false
        vm.estado.value.error shouldBe null
    }

    "Un registro correcto confirma la creacion de la cuenta" {

        runTest {

            val repo = mockk<AuthRepository>()

coEvery {
                repo.registrar(registro)
            } returns perfil

            val vm = AuthViewModel(repo)

            vm.registrar(registro)

            vm.estado.value.cargando shouldBe true

            advanceUntilIdle()

vm.estado.value.registroCompleto shouldBe true
            vm.estado.value.cargando shouldBe false
            vm.estado.value.error shouldBe null
        }
    }

    "Un inicio de sesion correcto recupera al usuario" {

        runTest {

            val repo = mockk<AuthRepository>()

coEvery {
                repo.iniciarSesion(login)
            } returns SesionResponse(
                "token-prueba", perfil
            )

            val vm = AuthViewModel(repo)

            vm.iniciarSesion(login)

            advanceUntilIdle()

vm.estado.value.usuario shouldBe perfil
            vm.estado.value.cargando shouldBe false
        }
    }

    "Un error de conexion no crea una sesion" {

        runTest {

            val repo = mockk<AuthRepository>()

coEvery {
                repo.iniciarSesion(login)
            } throws IOException("Sin conexion")

            val vm = AuthViewModel(repo)

            vm.iniciarSesion(login)

            advanceUntilIdle()

vm.estado.value.usuario shouldBe null
            vm.estado.value.cargando shouldBe false
            vm.estado.value.error shouldBe
                "No se pudo conectar con el servidor"
        }
    }

    "Las credenciales incorrectas muestran un mensaje" {

        runTest {

            val repo = mockk<AuthRepository>()

coEvery {
                repo.iniciarSesion(login)
            } throws mockk<HttpException> { every { code() } returns 401 }

            val vm = AuthViewModel(repo)

            vm.iniciarSesion(login)

            advanceUntilIdle()

vm.estado.value.usuario shouldBe null
            vm.estado.value.error shouldBe
                "Correo o contraseña incorrectos"
        }
    }

    "El correo duplicado informa el conflicto" {

        runTest {

            val repo = mockk<AuthRepository>()

coEvery {
                repo.registrar(registro)
            } throws mockk<HttpException> { every { code() } returns 409 }

            val vm = AuthViewModel(repo)

            vm.registrar(registro)

            advanceUntilIdle()

vm.estado.value.registroCompleto shouldBe false
            vm.estado.value.error shouldBe
                "Este correo ya está registrado"
        }
    }

    "No se realizan solicitudes duplicadas mientras carga" {

        runTest {

            val repo = mockk<AuthRepository>()

coEvery {
                repo.iniciarSesion(login)
            } returns SesionResponse(
                "token-prueba", perfil
            )

            val vm = AuthViewModel(repo)

vm.iniciarSesion(login)
            vm.iniciarSesion(login)

            advanceUntilIdle()

coVerify(exactly = 1) {
                repo.iniciarSesion(login)
            }
        }
    }

    "Cerrar sesion elimina al usuario autenticado" {

        runTest {

            val repo = mockk<AuthRepository>()

coEvery {
                repo.iniciarSesion(login)
            } returns SesionResponse(
                "token-prueba", perfil
            )

coEvery {
                repo.cerrarSesion("token-prueba")
            } returns Unit

            val vm = AuthViewModel(repo)

            vm.iniciarSesion(login)

            advanceUntilIdle()

            vm.cerrarSesion()

            advanceUntilIdle()

            vm.estado.value.usuario shouldBe null

coVerify(exactly = 1) {
                repo.cerrarSesion("token-prueba")
            }
        }
    }
})