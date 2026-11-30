package com.example.transturkish.data

object SesionCompartida {

    @Volatile
    private var token: String? = null

    fun actualizar(nuevoToken: String?) {
        token = nuevoToken
    }

    fun autorizacion(): String? {
        return token?.let { "Bearer $it" }
    }
}