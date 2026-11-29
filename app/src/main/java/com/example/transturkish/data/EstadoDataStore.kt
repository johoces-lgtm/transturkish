package com.example.transturkish.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(
    name = "preferencias_usuario"
)

class EstadoDataStore(private val context: Context) {

    private val MODO_OSCURO =
        booleanPreferencesKey("modo_oscuro")

    suspend fun guardarEstado(valor: Boolean) {

        context.dataStore.edit { preferencias ->
            preferencias[MODO_OSCURO] = valor
        }
    }

    fun obtenerEstado(): Flow<Boolean?> {

        return context.dataStore.data.map { preferencias ->
            preferencias[MODO_OSCURO]
        }
    }
}