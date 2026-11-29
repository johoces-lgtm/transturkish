
package com.example.transturkish

import android.os.Bundle
import com.example.transturkish.viewmodel.EstadoViewModel
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.transturkish.ui.components.MiniJuegoTraduccion
import com.example.transturkish.ui.navigation.NavigationEvent
import com.example.transturkish.ui.navigation.Screen
import com.example.transturkish.ui.screens.CamaraScreen
import com.example.transturkish.ui.screens.HomeScreen
import com.example.transturkish.ui.screens.LoginScreen
import com.example.transturkish.ui.screens.PantallaPrincipal
import com.example.transturkish.ui.screens.ProfileScreen
import com.example.transturkish.ui.screens.RegistroScreen
import com.example.transturkish.ui.screens.ResumenScreen
import com.example.transturkish.ui.screens.SettingsScreen
import com.example.transturkish.ui.theme.Guia9Theme
import com.example.transturkish.viewmodel.ImagenViewModel
import com.example.transturkish.viewmodel.ImagenViewModelFactory
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.example.transturkish.viewmodel.MainViewModel
import com.example.transturkish.viewmodel.UsuarioViewModel
import com.example.transturkish.viewmodel.AuthViewModel
import com.example.transturkish.viewmodel.AuthViewModelFactory
import kotlinx.coroutines.flow.collectLatest
import com.example.transturkish.ui.screens.DiccionarioScreen
import com.example.transturkish.ui.screens.TraductorScreen


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            val preferenciasViewModel: EstadoViewModel = viewModel()

            val modoOscuro by preferenciasViewModel.activo.collectAsState()

            Guia9Theme(darkTheme = modoOscuro ?: false) {

                // ViewModel para manejar la navegación
                val viewModel: MainViewModel = viewModel()

                // ViewModel compartido para el formulario
                val usuarioViewModel: UsuarioViewModel = viewModel()

val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(applicationContext)
                )

                // ViewModel compartido para las imágenes del perfil
                

                // Controlador de navegación
                val navController = rememberNavController()

                // Escuchamos los eventos de navegación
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

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Box(
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        NavHost(
                            navController = navController,
                            startDestination = Screen.Home.route
                        ) {
                            // Pantalla de inicio de sesión
                            composable(Screen.Login.route) {
                                LoginScreen(
                                    navController = navController,
                                    authViewModel = authViewModel
                                )
                            }

                            // Pantalla del diccionario
                            composable(Screen.Diccionario.route) {
                                DiccionarioScreen(
                                    navController = navController
                                )
                            }

                            // Pantalla del traductor
                            composable(Screen.Traductor.route) {

                                TraductorScreen(
                                    navController = navController
                                )
                            }

                            // Pantalla de inicio
                            composable(Screen.Home.route) {
                                HomeScreen(
                                    navController = navController,
                                    viewModel = viewModel,
                                    authViewModel = authViewModel
                                )
                            }

                            // Pantalla de minijuego
                            composable("minijuego") {
                                MiniJuegoTraduccion(navController = navController)
                            }


                            // Pantalla de perfil
                            composable(Screen.Profile.route) {
                                val auth by authViewModel.estado.collectAsState()

                                val usuarioId =
                                    auth.usuario?.id?.toString() ?: "invitado"

                                val imagenViewModel: ImagenViewModel = viewModel(
                                    key = "imagen_$usuarioId",
                                    factory = ImagenViewModelFactory(
                                        this@MainActivity.application,
                                        usuarioId
                                    )
                                )

                                key(usuarioId) {

                                    ProfileScreen(
                                        navController = navController,
                                        viewModel = viewModel,
                                        imagenViewModel = imagenViewModel,
                                        usuario = auth.usuario,
                                        sesionCargando = auth.cargando
                                    )
                                }
                            }


                            // Pantalla de configuración
                            composable(Screen.Settings.route) {
                                SettingsScreen(
                                    navController = navController,
                                    viewModel = viewModel
                                )
                            }

                            // Formulario de registro
                            composable("registro") {
                                RegistroScreen(
                                    navController = navController,
                                    viewModel = usuarioViewModel
                                )
                            }

                            // Resumen del formulario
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

                            // Guía 12: Animaciones y estados
                            composable(Screen.Animaciones.route) {
                                PantallaPrincipal(
                                    viewModel = preferenciasViewModel,
                                    onVolver = {
                                        navController.popBackStack()
                                    }
                                )
                            }

                            // Guía 13: Cámara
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
