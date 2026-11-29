package com.example.transturkish.data.remote

import com.example.transturkish.data.model.*
import retrofit2.http.*

interface ApiService {

    // Diccionario

@GET("api/palabras")
    suspend fun obtenerPalabras(): List<Palabra>

@POST("api/palabras")
    suspend fun crearPalabra(
        @Body palabra: NuevaPalabra
    ): Unit

@PUT("api/palabras/{id}")
    suspend fun actualizarPalabra(
        @Path("id") id: Long,
        @Body palabra: NuevaPalabra
    ): Unit

@DELETE("api/palabras/{id}")
    suspend fun eliminarPalabra(
        @Path("id") id: Long
    ): Unit

    // Autenticacion

@POST("api/usuarios/registro")
    suspend fun registrarUsuario(
        @Body datos: RegistroRequest
    ): PerfilUsuario

@POST("api/auth/login")
    suspend fun iniciarSesion(
        @Body datos: LoginRequest
    ): SesionResponse

@GET("api/usuarios/me")
    suspend fun obtenerPerfil(
        @Header("Authorization") autorizacion: String
    ): PerfilUsuario

@POST("api/auth/logout")
    suspend fun cerrarSesion(
        @Header("Authorization") autorizacion: String
    ): Unit
}