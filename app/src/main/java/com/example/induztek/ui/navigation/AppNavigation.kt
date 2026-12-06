package com.example.induztek.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.induztek.data.repository.SesionRepository
import com.example.induztek.ui.screens.EquiposScreen
import com.example.induztek.ui.screens.IngresoScreen
import com.example.induztek.ui.screens.InicioScreen
import com.example.induztek.ui.screens.NuevaVisitaScreen
import com.example.induztek.ui.screens.PerfilScreen
import com.example.induztek.ui.screens.RecuperarContrasenaScreen
import com.example.induztek.ui.screens.RegistroEquipoScreen
import com.example.induztek.ui.screens.VisitasScreen

object Screen {
    const val INGRESO = "ingreso"
    const val INICIO = "inicio"
    const val VISITAS = "visitas"
    const val NUEVA_VISITA = "nueva_visita"
    const val EQUIPOS = "equipos"
    const val REGISTRO_EQUIPO = "registro_equipo"
    const val PERFIL = "perfil"
    const val RECUPERAR_CONTRASENA = "recuperar_contrasena"
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.INGRESO,
        modifier = modifier
    ) {
        composable(Screen.INGRESO) {
            IngresoScreen(
                onIngresoExitoso = {
                    navController.navigate(Screen.INICIO) {
                        popUpTo(Screen.INGRESO) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onNavigateToRecuperar = {
                    navController.navigate(Screen.RECUPERAR_CONTRASENA)
                }
            )
        }
        composable(Screen.INICIO) {
            InicioScreen(
                onNavigateToVisitas = {
                    navController.navigate(Screen.VISITAS)
                },
                onNavigateToEquipos = {
                    navController.navigate(Screen.EQUIPOS)
                },
                onNavigateToPerfil = {
                    navController.navigate(Screen.PERFIL)
                },
                onCerrarSesion = {
                    SesionRepository.cerrarSesion()
                    navController.navigate(Screen.INGRESO) {
                        popUpTo(Screen.INICIO) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Screen.VISITAS) {
            VisitasScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToNuevaVisita = {
                    navController.navigate(Screen.NUEVA_VISITA)
                }
            )
        }
        composable(Screen.NUEVA_VISITA) {
            NuevaVisitaScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.EQUIPOS) {
            EquiposScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onAgregarEquipo = {
                    navController.navigate(Screen.REGISTRO_EQUIPO)
                }
            )
        }
        composable(Screen.REGISTRO_EQUIPO) {
            RegistroEquipoScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.PERFIL) {
            PerfilScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.RECUPERAR_CONTRASENA) {
            RecuperarContrasenaScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
