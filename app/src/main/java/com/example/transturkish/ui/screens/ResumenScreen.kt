package com.example.transturkish.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.transturkish.viewmodel.UsuarioViewModel
import com.example.transturkish.viewmodel.AuthViewModel
import com.example.transturkish.data.model.RegistroRequest
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.compose.BackHandler

@Composable
fun ResumenScreen(
    viewModel: UsuarioViewModel,
    authViewModel: AuthViewModel,
    onRegistroCompletado: () -> Unit
) {

    val estado by viewModel.estado.collectAsState()
    val auth by authViewModel.estado.collectAsState()

    BackHandler(enabled = auth.cargando) {}

    LaunchedEffect(auth.registroCompleto, auth.cargando) {
        if (auth.registroCompleto && !auth.cargando) {

            viewModel.limpiarFormulario()
            authViewModel.limpiarResultado()

            onRegistroCompletado()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Text(
            text = "Revisa tus datos",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Comprueba la información de tu cuenta.",
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.bodyLarge
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),

            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                DatoResumen(
                    titulo = "Nombre",
                    valor = estado.nombre
                )

                HorizontalDivider()

                DatoResumen(
                    titulo = "Correo electrónico",
                    valor = estado.correo
                )

                HorizontalDivider()

                DatoResumen(
                    titulo = "Dirección",
                    valor = estado.direccion
                )

                HorizontalDivider()

                DatoResumen(
                    titulo = "Contraseña",
                    valor = if (estado.clave.isNotEmpty()) {
                        "Ingresada"
                    } else {
                        "No ingresada"
                    }
                )

                HorizontalDivider()

                DatoResumen(
                    titulo = "Términos y condiciones",
                    valor = if (estado.aceptaTerminos) {
                        "Aceptados"
                    } else {
                        "No aceptados"
                    }
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),

            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Datos validados",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Confirma los datos para crear tu cuenta.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Button(
            onClick = {
                if (viewModel.validarFormulario()) {
                    authViewModel.registrar(
                        RegistroRequest(
                            nombre = estado.nombre.trim(),
                            correo = estado.correo.trim(),
                            clave = estado.clave,
                            direccion = estado.direccion.trim(),
                            aceptaTerminos = estado.aceptaTerminos
                        )
                    )
                }
            },
            enabled = !auth.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (auth.cargando) "Creando cuenta..."
                else "Confirmar registro"
            )
        }

        if (auth.cargando) {
            CircularProgressIndicator()
        }

        auth.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

// Componente reutilizable para mostrar los datos
@Composable
private fun DatoResumen(
    titulo: String,
    valor: String
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = titulo,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary
        )

        Text(
            text = valor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
