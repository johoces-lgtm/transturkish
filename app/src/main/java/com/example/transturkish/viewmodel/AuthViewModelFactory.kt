package com.example.transturkish.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.transturkish.data.SesionDataStore

class AuthViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(
                almacenamiento = SesionDataStore(
                    context.applicationContext
                )
            ) as T
        }

        throw IllegalArgumentException("ViewModel desconocido")
    }
}