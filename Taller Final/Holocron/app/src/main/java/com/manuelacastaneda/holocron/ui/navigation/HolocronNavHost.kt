package com.manuelacastaneda.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.manuelacastaneda.holocron.ui.detalle.DetalleScreen
import com.manuelacastaneda.holocron.ui.home.HomeScreen
import com.manuelacastaneda.holocron.ui.peliculas.PeliculasScreen
import com.manuelacastaneda.holocron.ui.personajes.PersonajesScreen
import com.manuelacastaneda.holocron.ui.planetas.PlanetasScreen

object Rutas {
    const val HOME = "home"
    const val PERSONAJES = "personajes"
    const val DETALLE = "detalle/{id}"
    const val PELICULAS = "peliculas"
    const val PLANETAS = "planetas"

    fun detalle(id: Int) = "detalle/$id"
}

@Composable
fun HolocronNavHost(navController: NavHostController = rememberNavController()) {
    val volver: () -> Unit = {
        if (navController.previousBackStackEntry != null) navController.popBackStack()
    }

    NavHost(navController = navController, startDestination = Rutas.HOME) {
        composable(Rutas.HOME) {
            HomeScreen(
                onPersonajes = { navController.navigate(Rutas.PERSONAJES) },
                onPeliculas = { navController.navigate(Rutas.PELICULAS) },
                onPlanetas = { navController.navigate(Rutas.PLANETAS) }
            )
        }
        composable(Rutas.PERSONAJES) {
            PersonajesScreen(
                onPersonajeClick = { id -> navController.navigate(Rutas.detalle(id)) },
                onVolver = volver
            )
        }
        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            val id = entrada.arguments?.getInt("id") ?: 0
            DetalleScreen(id = id, onVolver = volver)
        }
        composable(Rutas.PELICULAS) {
            PeliculasScreen(onVolver = volver)
        }
        composable(Rutas.PLANETAS) {
            PlanetasScreen(onVolver = volver)
        }
    }
}
