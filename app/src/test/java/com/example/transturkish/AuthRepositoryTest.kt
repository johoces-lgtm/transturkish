package com.example.transturkish

import com.example.transturkish.data.model.*
import com.example.transturkish.data.remote.ApiService
import com.example.transturkish.repository.AuthRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.assertions.throwables.shouldThrow
import io.mockk.*
import java.io.IOException

class AuthRepositoryTest : StringSpec({

    val perfil = PerfilUsuario(
        1L,
        "Estudiante",
        "prueba@example.com",
        "Santiago"
    )

    val login = LoginRequest(
        "prueba@example.com",
        "Clave123"
    )

    val registro = RegistroRequest(
        "Estudiante",
        "prueba@example.com",
        "Clave123",
        "Santiago",
        true
    )

    "El repositorio envia correctamente el registro" {

        val api = mockk<ApiService>()

        coEvery {
            api.registrarUsuario(registro)
        } returns perfil

        val repo = AuthRepository(api)

        repo.registrar(registro) shouldBe perfil

        coVerify(exactly = 1) {
            api.registrarUsuario(registro)
        }
    }

    "El repositorio recupera el token y el perfil" {

        val api = mockk<ApiService>()

        val sesion = SesionResponse(
            "token-prueba", perfil
        )

        coEvery {
            api.iniciarSesion(login)
        } returns sesion

        val repo = AuthRepository(api)

        repo.iniciarSesion(login) shouldBe sesion

        coVerify(exactly = 1) {
            api.iniciarSesion(login)
        }
    }

    "Consultar perfil incluye autorizacion Bearer" {

        val api = mockk<ApiService>()

        coEvery {
            api.obtenerPerfil("Bearer token-prueba")
        } returns perfil

        val repo = AuthRepository(api)

        repo.obtenerPerfil("token-prueba") shouldBe perfil

        coVerify(exactly = 1) {
            api.obtenerPerfil("Bearer token-prueba")
        }
    }

    "Cerrar sesion envia el token correcto" {

        val api = mockk<ApiService>()

        coEvery {
            api.cerrarSesion("Bearer token-prueba")
        } returns Unit

        val repo = AuthRepository(api)

        repo.cerrarSesion("token-prueba")

        coVerify(exactly = 1) {
            api.cerrarSesion("Bearer token-prueba")
        }
    }

    "Los errores de conexion llegan al ViewModel" {

        val api = mockk<ApiService>()

        coEvery {
            api.iniciarSesion(login)
        } throws IOException("Sin conexion")

        val repo = AuthRepository(api)

        shouldThrow<IOException> {
            repo.iniciarSesion(login)
        }
    }
})