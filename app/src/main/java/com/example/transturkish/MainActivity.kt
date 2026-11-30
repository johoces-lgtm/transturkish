package com.example.transturkish

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.transturkish.ui.components.MiniJuegoTraduccion
import com.example.transturkish.ui.navigation.NavigationEvent
import com.example.transturkish.ui.navigation.Screen
import com.example.transturkish.ui.screens.*
import com.example.transturkish.ui.theme.Guia9Theme
import com.example.transturkish.viewmodel.*
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            val preferenciasViewModel: EstadoViewModel = viewModel()
            val modoOscuro by preferenciasViewModel.activo.collectAsState()

            Guia9Theme(darkTheme = modoOscuro ?: false) {

                val viewModel: MainViewModel = viewModel()
                val usuarioViewModel: UsuarioViewModel = viewModel()

                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(applicationContext)
                )

                val auth by authViewModel.estado.collectAsState()
                val usuarioId = auth.usuario?.id

                // Una navegacion independiente para cada sesion.
                key(usuarioId) {

                    val navController = rememberNavController()

                    if (usuarioId != null) {

                        LaunchedEffect(Unit) {

                            viewModel.navigationEvents.collectLatest { event ->

                                when (event) {

                                    is NavigationEvent.NavigateTo -> {

                                        navController.navigate(event.route.route) {

                                            event.popUpToRoute?.let {
                                                popUpTo(it.route) {
                                                    inclusive = event.inclusive
                                                }
                                            }

                                            launchSingleTop = event.singleTop
                                            restoreState = true
                                        }
                                    }

                                    is NavigationEvent.PopBackStack -> {
                                        navController.popBackStack()
                                    }

                                    is NavigationEvent.NavigateUp -> {
                                        navController.navigateUp()
                                    }
                                }
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.fillMaxSize()
                    ) { innerPadding ->

                        Box(
                            modifier = Modifier.padding(innerPadding)
                        ) {

                            NavHost(
                                navController = navController,
                                startDestination = if (usuarioId == null) {
                                    Screen.Login.route
                                } else {
                                    Screen.Home.route
                                }
                            ) {

                                if (usuarioId == null) {

                                    // Rutas sin autenticacion.

                                    composable(Screen.Login.route) {
                                        LoginScreen(
                                            navController = navController,
                                            authViewModel = authViewModel
                                        )
                                    }

                                    composable("registro") {
                                        RegistroScreen(
                                            navController = navController,
                                            viewModel = usuarioViewModel
                                        )
                                    }

                                    composable("resumen") {
                                        ResumenScreen(
                                            viewModel = usuarioViewModel,
                                            authViewModel = authViewModel,
                                            onRegistroCompletado = {
                                                navController.popBackStack(
                                                    Screen.Login.route,
                                                    false
                                                )
                                            }
                                        )
                                    }

                                } else {

                                    // Rutas disponibles solo con sesion.

                                    composable(Screen.Home.route) {
                                        HomeScreen(
                                            navController = navController,
                                            viewModel = viewModel,
                                            authViewModel = authViewModel
                                        )
                                    }

                                    composable(Screen.Diccionario.route) {
                                        DiccionarioScreen(
                                            navController = navController
                                        )
                                    }

                                    composable(Screen.Traductor.route) {
                                        TraductorScreen(
                                            navController = navController
                                        )
                                    }

                                    composable("minijuego") {
                                        MiniJuegoTraduccion(
                                            navController = navController
                                        )
                                    }

                                    composable(Screen.Profile.route) {

                                        val imagenViewModel: ImagenViewModel =
                                            viewModel(
                                                key = "imagen_$usuarioId",
                                                factory = ImagenViewModelFactory(
                                                    this@MainActivity.application,
                                                    usuarioId.toString()
                                                )
                                            )

                                        ProfileScreen(
                                            navController = navController,
                                            viewModel = viewModel,
                                            imagenViewModel = imagenViewModel,
                                            usuario = auth.usuario,
                                            sesionCargando = auth.cargando
                                        )
                                    }

                                    composable(Screen.Settings.route) {
                                        SettingsScreen(
                                            navController = navController,
                                            viewModel = viewModel
                                        )
                                    }

                                    composable(Screen.Animaciones.route) {
                                        PantallaPrincipal(
                                            viewModel = preferenciasViewModel,
                                            onVolver = {
                                                navController.popBackStack()
                                            }
                                        )
                                    }

                                    composable(Screen.Camara.route) {
                                        CamaraScreen()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}