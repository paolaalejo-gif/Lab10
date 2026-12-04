package com.alejo.lab10.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.alejo.lab10.data.ApiClient
import com.alejo.lab10.data.SerieApiService

@Composable
fun SeriesApp() {
    val servicio = remember { ApiClient.series }
    val navController = rememberNavController()
    Scaffold(
        topBar = { BarraSuperior() },
        bottomBar = { BarraInferior(navController) },
        floatingActionButton = { BotonFAB(navController) }
    ) { pv -> Contenido(pv, navController, servicio) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior() {
    CenterAlignedTopAppBar(title = { Text("SERIES APP", fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary))
}

@Composable
fun BarraInferior(navController: NavHostController) {
    val entrada by navController.currentBackStackEntryAsState()
    val ruta = entrada?.destination?.route
    NavigationBar {
        listOf("inicio" to "Inicio", "series" to "Series").forEach { (destino, titulo) ->
            NavigationBarItem(
                selected = if (destino == "series") ruta?.startsWith("serie") == true else ruta == destino,
                onClick = { navController.navigate(destino) { popUpTo("inicio"); launchSingleTop = true } },
                icon = { Icon(if (destino == "inicio") Icons.Outlined.Home else Icons.Outlined.Favorite, contentDescription = null) },
                label = { Text(titulo) })
        }
    }
}

@Composable
fun BotonFAB(navController: NavHostController) {
    val entrada by navController.currentBackStackEntryAsState()
    if (entrada?.destination?.route == "series") {
        FloatingActionButton(onClick = { navController.navigate("serieNuevo") }) {
            Icon(Icons.Filled.Add, contentDescription = "Agregar serie")
        }
    }
}

@Composable
fun Contenido(pv: PaddingValues, navController: NavHostController, servicio: SerieApiService) {
    NavHost(navController, startDestination = "inicio", modifier = Modifier.fillMaxSize().padding(pv)) {
        composable("inicio") { ScreenInicio { navController.navigate("series") } }
        composable("series") { ContenidoSeriesListado(navController, servicio) }
        composable("serieNuevo") { ContenidoSerieEditar(navController, servicio) }
        composable("serieVer/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
            ContenidoSerieEditar(navController, servicio, requireNotNull(it.arguments).getInt("id"))
        }
        composable("serieDel/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
            ContenidoSerieEliminar(navController, servicio, requireNotNull(it.arguments).getInt("id"))
        }
    }
}
