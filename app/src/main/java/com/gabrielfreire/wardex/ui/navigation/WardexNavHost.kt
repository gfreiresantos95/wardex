package com.gabrielfreire.wardex.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gabrielfreire.wardex.ui.detail.ChampionDetailRoute
import com.gabrielfreire.wardex.ui.home.HomeRoute
import kotlinx.serialization.Serializable

/** Tela principal: carrossel e lista de campeões. */
@Serializable
data object HomeDestination

/** Tela de detalhe de um campeão. */
@Serializable
data class ChampionDetailDestination(val championId: String) {
    companion object {
        /** Nome do argumento na rota; precisa ser igual ao nome da propriedade [championId]. */
        const val ARG_CHAMPION_ID = "championId"
    }
}

/** Navegação entre as telas do app, com rotas tipadas. */
@Composable
fun WardexNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = HomeDestination,
        modifier = modifier,
    ) {
        composable<HomeDestination> {
            HomeRoute(onChampionClick = { id -> navController.navigate(ChampionDetailDestination(id)) })
        }
        composable<ChampionDetailDestination> {
            ChampionDetailRoute(onBack = navController::navigateUp)
        }
    }
}
