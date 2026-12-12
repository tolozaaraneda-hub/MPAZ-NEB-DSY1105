package com.example.proyectosemestral20.navegacion

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyectosemestral20.modelo.Modulos
import com.example.proyectosemestral20.modelo.PerfilUsuario
import com.example.proyectosemestral20.ui.pantallas.PantallaInsignias
import com.example.proyectosemestral20.ui.pantallas.PantallaLectura
import com.example.proyectosemestral20.ui.pantallas.PantallaLogin
import com.example.proyectosemestral20.ui.pantallas.PantallaMatematica
import com.example.proyectosemestral20.ui.pantallas.PantallaMenuEstudiante
import com.example.proyectosemestral20.ui.pantallas.PantallaPanelAdmin
import com.example.proyectosemestral20.ui.pantallas.PantallaPanelAsistente
import com.example.proyectosemestral20.ui.pantallas.PantallaPanelDocente

/**
 * Navegacion principal de la aplicacion con Navigation Compose.
 * Conecta el ingreso con los 4 perfiles de usuario (Estudiante, Asistente,
 * Docente y Administrador) y los modulos de actividades e insignias.
 */
@Composable
fun NavegacionApp() {
    val navController = rememberNavController()

    val volverAlLogin: () -> Unit = {
        navController.navigate(Rutas.LOGIN) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN,
        enterTransition = {
            slideInHorizontally(initialOffsetX = { 300 }, animationSpec = tween(250)) +
                    fadeIn(animationSpec = tween(250))
        },
        exitTransition = {
            slideOutHorizontally(targetOffsetX = { -300 }, animationSpec = tween(250)) +
                    fadeOut(animationSpec = tween(250))
        }
    ) {
        composable(Rutas.LOGIN) {
            PantallaLogin(
                onIngreso = { perfil, codigo ->
                    val destino = when (perfil) {
                        PerfilUsuario.ESTUDIANTE -> Rutas.menuEstudiante(codigo)
                        PerfilUsuario.ASISTENTE -> Rutas.PANEL_ASISTENTE
                        PerfilUsuario.DOCENTE -> Rutas.PANEL_DOCENTE
                        PerfilUsuario.ADMINISTRADOR -> Rutas.PANEL_ADMIN
                    }
                    navController.navigate(destino) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Rutas.MENU_ESTUDIANTE,
            arguments = listOf(navArgument(Rutas.ARG_CODIGO) { type = NavType.StringType })
        ) { entrada ->
            val codigo = entrada.arguments?.getString(Rutas.ARG_CODIGO).orEmpty()
            PantallaMenuEstudiante(
                codigo = codigo,
                onComenzarActividad = { modulo ->
                    val rutaModulo = if (modulo == Modulos.MATEMATICA) {
                        Rutas.moduloMatematica(codigo)
                    } else {
                        Rutas.moduloLectura(codigo)
                    }
                    navController.navigate(rutaModulo)
                },
                onVerInsignias = {
                    navController.navigate(Rutas.INSIGNIAS)
                },
                onCerrarSesion = volverAlLogin
            )
        }

        composable(
            route = Rutas.MODULO_LECTURA,
            arguments = listOf(navArgument(Rutas.ARG_CODIGO) { type = NavType.StringType })
        ) { entrada ->
            val codigo = entrada.arguments?.getString(Rutas.ARG_CODIGO).orEmpty()
            PantallaLectura(
                codigo = codigo,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = Rutas.MODULO_MATEMATICA,
            arguments = listOf(navArgument(Rutas.ARG_CODIGO) { type = NavType.StringType })
        ) { entrada ->
            val codigo = entrada.arguments?.getString(Rutas.ARG_CODIGO).orEmpty()
            PantallaMatematica(
                codigo = codigo,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.INSIGNIAS) {
            PantallaInsignias(
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.PANEL_ASISTENTE) {
            PantallaPanelAsistente(
                onCerrarSesion = volverAlLogin
            )
        }

        composable(Rutas.PANEL_DOCENTE) {
            PantallaPanelDocente(
                onCerrarSesion = volverAlLogin
            )
        }

        composable(Rutas.PANEL_ADMIN) {
            PantallaPanelAdmin(
                onCerrarSesion = volverAlLogin,
                onIrADocente = { navController.navigate(Rutas.PANEL_DOCENTE) },
                onIrAAsistente = { navController.navigate(Rutas.PANEL_ASISTENTE) }
            )
        }
    }
}