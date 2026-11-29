package com.example.transturkish.model

import com.example.transturkish.data.model.PerfilUsuario

data class AuthUiState(
    val usuario: PerfilUsuario? = null,
    val cargando: Boolean = false,
    val registroCompleto: Boolean = false,
    val error: String? = null
)