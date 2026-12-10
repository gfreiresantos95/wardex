package com.gabrielfreire.wardex.ui.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.testutil.champion
import com.gabrielfreire.wardex.ui.home.components.ChampionCarouselTestTag
import com.gabrielfreire.wardex.ui.theme.WardexTheme
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Testes de UI da tela principal, rodando na JVM com Robolectric. */
@RunWith(RobolectricTestRunner::class)
class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var refreshCalls = 0
    private var dismissCalls = 0
    private val clickedChampions = mutableListOf<String>()

    private fun setScreen(uiState: HomeUiState, list: List<Champion> = emptyList()) {
        composeRule.setContent {
            WardexTheme {
                HomeScreen(
                    uiState = uiState,
                    champions = flowOf(PagingData.from(list)).collectAsLazyPagingItems(),
                    onRefresh = { refreshCalls++ },
                    onRefreshErrorDismiss = { dismissCalls++ },
                    onChampionClick = { clickedChampions += it },
                )
            }
        }
    }

    @Test
    fun loading_mostraMensagemDeCarregamento() {
        setScreen(HomeUiState.Loading)

        composeRule.onNodeWithText("Carregando campeões…").assertIsDisplayed()
    }

    @Test
    fun erroSemConexao_mostraMensagemETentaDeNovo() {
        setScreen(HomeUiState.Error(FailureReason.NO_CONNECTION))

        composeRule.onNodeWithText("Sem conexão", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Tentar novamente").performClick()

        assertEquals(1, refreshCalls)
    }

    @Test
    fun conteudo_mostraCarrosselEListaSemRepetir() {
        val carousel = listOf(champion("Aatrox"), champion("Ahri"))
        setScreen(HomeUiState.Content(carousel), list = listOf(champion("Zed"), champion("MonkeyKing")))

        composeRule.onNodeWithTag(ChampionCarouselTestTag).assertIsDisplayed()
        composeRule.onNodeWithText("Aatrox").assertIsDisplayed()
        composeRule.onNodeWithText("Todos os campeões").assertIsDisplayed()
        composeRule.onNodeWithTag(ChampionListTestTag).performScrollToKey("Zed")
        composeRule.onNodeWithText("Zed").assertIsDisplayed()
    }

    @Test
    fun conteudo_traduzClassesETitulo() {
        val tank = champion("Malphite", tags = listOf("Tank", "Mage"))
        setScreen(HomeUiState.Content(carousel = emptyList()), list = listOf(tank))

        composeRule.onNodeWithText("Tanque").assertIsDisplayed()
        composeRule.onNodeWithText("Mago").assertIsDisplayed()
        composeRule.onNodeWithText("Título de Malphite").assertIsDisplayed()
    }

    @Test
    fun falhaNaAtualizacao_mostraSnackbarComDadosSalvos() {
        setScreen(HomeUiState.Content(listOf(champion("Ahri")), refreshError = FailureReason.NO_CONNECTION))

        composeRule.onNodeWithText("Sem conexão. Mostrando os dados salvos.").assertIsDisplayed()
        composeRule.onNodeWithText("Tentar novamente").performClick()
        composeRule.waitForIdle()

        assertEquals(1, refreshCalls)
        assertEquals(1, dismissCalls)
    }

    @Test
    fun tocarNoCarrosselOuNaLista_abreODetalheDoCampeao() {
        setScreen(HomeUiState.Content(listOf(champion("Ahri"))), list = listOf(champion("Zed")))

        composeRule.onNodeWithText("Ahri").performClick()
        composeRule.onNodeWithTag(ChampionListTestTag).performScrollToKey("Zed")
        composeRule.onNodeWithText("Zed").performClick()

        assertEquals(listOf("Ahri", "Zed"), clickedChampions)
    }
}
