package com.example.transturkish.data.model

data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val clave: String,
    val direccion: String,
    val aceptaTerminos: Boolean
)

data class LoginRequest(
    val correo: String,
    val clave: String
)

data class PerfilUsuario(
    val id: Long,
    val nombre: String,
    val correo: String,
    val direccion: String
)

data class SesionResponse(
    val token: String,
    val usuario: PerfilUsuario
)