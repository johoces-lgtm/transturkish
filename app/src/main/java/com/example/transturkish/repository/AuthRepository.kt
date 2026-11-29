package com.example.transturkish.repository

import com.example.transturkish.BuildConfig

import com.example.transturkish.data.model.*
import com.example.transturkish.data.remote.ApiService
import com.example.transturkish.data.remote.RetrofitInstance

class AuthRepository(
private val apiService: ApiService =
RetrofitInstance.crearServicio(
BuildConfig.BACKEND_URL
)
) {

suspend fun registrar(
        datos: RegistroRequest
    ): PerfilUsuario {
        return apiService.registrarUsuario(datos)
    }

suspend fun iniciarSesion(
        datos: LoginRequest
    ): SesionResponse {
        return apiService.iniciarSesion(datos)
    }

suspend fun obtenerPerfil(
        token: String
    ): PerfilUsuario {
        return apiService.obtenerPerfil("Bearer $token")
    }

suspend fun cerrarSesion(token: String) {
        apiService.cerrarSesion("Bearer $token")
    }
}