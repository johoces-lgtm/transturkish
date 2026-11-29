package com.example.transturkish.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.sesionDataStore by preferencesDataStore(
    name = "sesion_usuario"
)

class SesionDataStore(private val context: Context) {

    private val TOKEN = stringPreferencesKey("token_sesion")

    suspend fun guardarToken(token: String) {

        context.sesionDataStore.edit {
            it[TOKEN] = token
        }
    }

    suspend fun obtenerToken(): String? {

        return context.sesionDataStore.data.first()[TOKEN]
    }

    suspend fun eliminarToken() {

        context.sesionDataStore.edit {
            it.remove(TOKEN)
        }
    }
}