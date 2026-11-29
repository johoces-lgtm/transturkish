package com.example.transturkish.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.transturkish.data.model.PerfilUsuario
import com.example.transturkish.ui.components.ImagenInteligente
import com.example.transturkish.ui.navigation.Screen
import com.example.transturkish.viewmodel.ImagenViewModel
import com.example.transturkish.viewmodel.MainViewModel
import java.io.File

@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel(),
    imagenViewModel: ImagenViewModel = viewModel(),
    usuario: PerfilUsuario? = null,
    sesionCargando: Boolean = false
) {

    val imagenUri by imagenViewModel.imagenUri.collectAsStateWithLifecycle()
    val revision by imagenViewModel.revision.collectAsStateWithLifecycle()
    val ocupado by imagenViewModel.ocupado.collectAsStateWithLifecycle()
    val error by imagenViewModel.error.collectAsStateWithLifecycle()

    val context = LocalContext.current

    var uriTemporal by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var errorCamara by remember {
        mutableStateOf<String?>(null)
    }

    val disponible = !ocupado && !sesionCargando

    val seleccionarImagen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->

        if (uri != null) {
            imagenViewModel.actualizarImagen(uri)
        }
    }

    val lanzarCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { fotografiaGuardada ->

        if (fotografiaGuardada) {

            uriTemporal?.let {
                imagenViewModel.actualizarImagen(Uri.parse(it))
            }
        }

        uriTemporal = null
    }

    Scaffold(

        bottomBar = {

            NavigationBar {

                NavigationBarItem(
                    selected = false,
                    onClick = {

                        if (!navController.popBackStack(
                                Screen.Home.route, false
                            )) {
                            viewModel.navigateTo(Screen.Home)
                        }
                    },
                    icon = {
                        Icon(Icons.Default.Home, "Inicio")
                    },
                    label = {
                        Text("Inicio")
                    }
                )

                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = {
                        Icon(Icons.Default.Person, "Perfil")
                    },
                    label = {
                        Text("Perfil")
                    }
                )
            }
        }

    ) { innerPadding ->

        Column(

            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Mi perfil",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            key(revision) {

                ImagenInteligente(
                    imagenUri = imagenUri
                )
            }

            Text(
                text = usuario?.nombre ?: "Invitado",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (usuario != null) {
                    "Estudiante de turco"
                } else {
                    "Explora TransTurkish"
                },
                color = MaterialTheme.colorScheme.secondary
            )

            if (usuario != null) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.primaryContainer
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            "Datos de mi cuenta",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text("Correo electrónico")
                        Text(usuario.correo, fontWeight = FontWeight.Medium)

                        HorizontalDivider()

                        Text("Dirección")
                        Text(usuario.direccion, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Text(
                text = "Personaliza tu fotografía",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = {
                    seleccionarImagen.launch("image/*")
                },
                enabled = disponible,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Seleccionar desde galería")
            }

            OutlinedButton(
                onClick = {

                    try {

                        errorCamara = null

                        val nuevaUri = crearUriFoto(context)

                        uriTemporal = nuevaUri.toString()

                        lanzarCamara.launch(nuevaUri)

                    } catch (e: Exception) {

                        errorCamara = "No se pudo abrir la cámara"
                    }
                },
                enabled = disponible,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tomar fotografía")
            }

            AnimatedVisibility(visible = imagenUri != null) {

                OutlinedButton(
                    onClick = {
                        imagenViewModel.eliminarImagen()
                    },
                    enabled = disponible,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Quitar foto del perfil")
                }
            }

            if (ocupado || sesionCargando) {

                CircularProgressIndicator()
            }

            (error ?: errorCamara)?.let {

                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (usuario == null) {

                Button(
                    onClick = {
                        navController.navigate(Screen.Login.route)
                    },
                    enabled = !sesionCargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Iniciar sesión")
                }
            }
        }
    }
}

fun crearUriFoto(context: Context): Uri {

    val carpeta = File(context.cacheDir, "imagenes")
    carpeta.mkdirs()

    val archivo = File.createTempFile(
        "foto_",
        ".jpg",
        carpeta
    )

    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        archivo
    )
}