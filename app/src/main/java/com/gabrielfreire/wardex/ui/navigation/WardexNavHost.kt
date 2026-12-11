package com.gabrielfreire.wardex.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gabrielfreire.wardex.ui.champions.ChampionsRoute
import com.gabrielfreire.wardex.ui.detail.ChampionDetailRoute
import com.gabrielfreire.wardex.ui.home.HomeRoute
import com.gabrielfreire.wardex.ui.home.HomeSection
import com.gabrielfreire.wardex.ui.items.ItemsRoute
import com.gabrielfreire.wardex.ui.items.detail.ItemDetailRoute
import kotlinx.serialization.Serializable

/** Tela inicial: apresenta o app e leva às seções. */
@Serializable
data object HomeDestination

/** Seção de campeões: carrossel e lista. */
@Serializable
data object ChampionsDestination

/** Tela de detalhe de um campeão. */
@Serializable
data class ChampionDetailDestination(val championId: String) {
    companion object {
        /** Nome do argumento na rota; precisa ser igual ao nome da propriedade [championId]. */
        const val ARG_CHAMPION_ID = "championId"
    }
}

/** Catálogo de itens da loja. */
@Serializable
data object ItemsDestination

/** Detalhe de um item: atributos, efeitos e receita. */
@Serializable
data class ItemDetailDestination(val itemId: String) {
    companion object {
        /** Nome do argumento na rota; precisa ser igual ao nome da propriedade [itemId]. */
        const val ARG_ITEM_ID = "itemId"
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
            HomeRoute(
                onSectionClick = { section ->
                    when (section) {
                        HomeSection.CHAMPIONS -> navController.navigate(ChampionsDestination)
                        HomeSection.ITEMS -> navController.navigate(ItemsDestination)
                        // Seções ainda sem tela: o cartão fica sem toque, então não chega aqui.
                        HomeSection.RUNES, HomeSection.SUMMONER_SPELLS -> Unit
                    }
                },
            )
        }
        composable<ChampionsDestination> {
            ChampionsRoute(
                onChampionClick = { id -> navController.navigate(ChampionDetailDestination(id)) },
                onBack = navController::navigateUp,
            )
        }
        composable<ChampionDetailDestination> {
            ChampionDetailRoute(onBack = navController::navigateUp)
        }
        composable<ItemsDestination> {
            ItemsRoute(
                onItemClick = { id -> navController.navigate(ItemDetailDestination(id)) },
                onBack = navController::navigateUp,
            )
        }
        composable<ItemDetailDestination> {
            ItemDetailRoute(
                onItemClick = { id -> navController.navigate(ItemDetailDestination(id)) },
                onBack = navController::navigateUp,
            )
        }
    }
}
