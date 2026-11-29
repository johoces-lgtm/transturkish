package com.example.transturkish.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.transturkish.viewmodel.EstadoViewModel

@Composable
fun PantallaPrincipal(
    modifier: Modifier = Modifier,
    viewModel: EstadoViewModel = viewModel(),
    onVolver: (() -> Unit)? = null
) {

    val modoOscuro by viewModel.activo.collectAsState()

    val guardando by viewModel.guardando.collectAsState()

    val mostrarMensaje by viewModel.mostrarMensaje.collectAsState()

    val error by viewModel.error.collectAsState()

    val colorAnimado by animateColorAsState(
        targetValue = if (modoOscuro == true) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        animationSpec = tween(500),
        label = "colorPreferencias"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        if (onVolver != null) {

            TextButton(onClick = onVolver) {
                Text("Volver al inicio")
            }
        }

        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )

        Text(
            text = "Preferencias",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Personaliza tu experiencia de aprendizaje.",
            color = MaterialTheme.colorScheme.secondary
        )

        if (modoOscuro == null) {

            CircularProgressIndicator()

        } else {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorAnimado,
                    contentColor =
                        MaterialTheme.colorScheme.onSurface
                )
            ) {

                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Modo oscuro",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = if (modoOscuro == true) {
                                "Tema oscuro activado"
                            } else {
                                "Tema claro activado"
                            }
                        )
                    }

                    Switch(
                        checked = modoOscuro == true,
                        enabled = !guardando,
                        onCheckedChange = {
                            viewModel.alternarEstado()
                        }
                    )
                }
            }
        }

        AnimatedVisibility(visible = mostrarMensaje) {

            Text(
                text = "Preferencia guardada correctamente",
                color = MaterialTheme.colorScheme.primary
            )
        }

        error?.let {

            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Acerca de TransTurkish",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text("Version 1.0")

                Text(
                    "Aprende vocabulario turco, practica y traduce palabras."
                )
            }
        }
    }
}