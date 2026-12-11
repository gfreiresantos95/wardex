package com.gabrielfreire.wardex.ui.champions

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextInput
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.testutil.champion
import com.gabrielfreire.wardex.ui.champions.components.ChampionCarouselTestTag
import com.gabrielfreire.wardex.ui.theme.WardexTheme
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Testes de UI da tela de campeões, rodando na JVM com Robolectric. */
@RunWith(RobolectricTestRunner::class)
class ChampionsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var refreshCalls = 0
    private var dismissCalls = 0
    private val clickedChampions = mutableListOf<String>()
    private val queries = mutableListOf<String>()
    private val selectedClasses = mutableListOf<String?>()

    private fun setScreen(uiState: ChampionsUiState, list: List<Champion> = emptyList()) {
        composeRule.setContent {
            WardexTheme {
                ChampionsScreen(
                    uiState = uiState,
                    champions = flowOf(PagingData.from(list)).collectAsLazyPagingItems(),
                    onQueryChange = { queries += it },
                    onClassSelect = { selectedClasses += it },
                    onRefresh = { refreshCalls++ },
                    onRefreshErrorDismiss = { dismissCalls++ },
                    onChampionClick = { clickedChampions += it },
                    onBack = {},
                )
            }
        }
    }

    @Test
    fun loading_mostraMensagemDeCarregamento() {
        setScreen(ChampionsUiState.Loading)

        composeRule.onNodeWithText("Carregando campeões…").assertIsDisplayed()
    }

    @Test
    fun erroSemConexao_mostraMensagemETentaDeNovo() {
        setScreen(ChampionsUiState.Error(FailureReason.NO_CONNECTION))

        composeRule.onNodeWithText("Sem conexão", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Tentar novamente").performClick()

        assertEquals(1, refreshCalls)
    }

    @Test
    fun conteudo_mostraCarrosselEListaSemRepetir() {
        val carousel = listOf(champion("Aatrox"), champion("Ahri"))
        setScreen(ChampionsUiState.Content(carousel), list = listOf(champion("Zed"), champion("MonkeyKing")))

        composeRule.onNodeWithTag(ChampionCarouselTestTag).assertIsDisplayed()
        composeRule.onNodeWithText("Aatrox").assertIsDisplayed()
        composeRule.onNodeWithText("Todos os campeões").assertIsDisplayed()
        composeRule.onNodeWithTag(ChampionListTestTag).performScrollToKey("Zed")
        composeRule.onNodeWithText("Zed").assertIsDisplayed()
    }

    @Test
    fun busca_mostraSoOsResultadosSemCarrossel() {
        val results = listOf(champion("Ahri"))
        setScreen(
            ChampionsUiState.Content(listOf(champion("Aatrox")), query = "ah", searchResults = results),
            list = listOf(champion("Zed")),
        )

        composeRule.onNodeWithText("Ahri").assertIsDisplayed()
        composeRule.onNodeWithText("Em destaque").assertDoesNotExist()
        composeRule.onNodeWithText("Zed").assertDoesNotExist()
    }

    @Test
    fun buscaSemResultados_mostraMensagem() {
        setScreen(ChampionsUiState.Content(emptyList(), query = "xyz", searchResults = emptyList()))

        composeRule.onNodeWithText("Nenhum campeão corresponde à busca.").assertIsDisplayed()
    }

    @Test
    fun digitarEFiltrar_avisaOViewModel() {
        setScreen(ChampionsUiState.Content(emptyList()))

        composeRule.onNodeWithText("Buscar campeão").performTextInput("ahri")
        composeRule.onNodeWithText("Assassino").performClick()

        assertEquals(listOf("ahri"), queries)
        assertEquals(listOf<String?>("Assassin"), selectedClasses)
    }

    @Test
    fun conteudo_traduzClassesETitulo() {
        val tank = champion("Malphite", tags = listOf("Tank", "Mage"))
        setScreen(ChampionsUiState.Content(carousel = emptyList()), list = listOf(tank))

        // As classes também aparecem nos filtros: confere as do item da lista.
        composeRule.onNode(hasText("Tanque") and hasAnyAncestor(hasTestTag(ChampionListTestTag))).assertIsDisplayed()
        composeRule.onNode(hasText("Mago") and hasAnyAncestor(hasTestTag(ChampionListTestTag))).assertIsDisplayed()
        composeRule.onNodeWithText("Título de Malphite").assertIsDisplayed()
    }

    @Test
    fun falhaNaAtualizacao_mostraSnackbarComDadosSalvos() {
        setScreen(ChampionsUiState.Content(listOf(champion("Ahri")), refreshError = FailureReason.NO_CONNECTION))

        composeRule.onNodeWithText("Sem conexão. Mostrando os dados salvos.").assertIsDisplayed()
        composeRule.onNodeWithText("Tentar novamente").performClick()
        composeRule.waitForIdle()

        assertEquals(1, refreshCalls)
        assertEquals(1, dismissCalls)
    }

    @Test
    fun tocarNoCarrosselOuNaLista_abreODetalheDoCampeao() {
        setScreen(ChampionsUiState.Content(listOf(champion("Ahri"))), list = listOf(champion("Zed")))

        composeRule.onNodeWithText("Ahri").performClick()
        composeRule.onNodeWithTag(ChampionListTestTag).performScrollToKey("Zed")
        composeRule.onNodeWithText("Zed").performClick()

        assertEquals(listOf("Ahri", "Zed"), clickedChampions)
    }
}
