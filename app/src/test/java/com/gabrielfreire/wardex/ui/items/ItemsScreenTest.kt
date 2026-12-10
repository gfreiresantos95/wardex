package com.gabrielfreire.wardex.ui.items

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextInput
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.testutil.item
import com.gabrielfreire.wardex.ui.theme.WardexTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Testes de UI do catálogo de itens, rodando na JVM com Robolectric. */
@RunWith(RobolectricTestRunner::class)
class ItemsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val queries = mutableListOf<String>()
    private val categories = mutableListOf<ItemCategory?>()
    private val clickedItems = mutableListOf<String>()
    private var refreshCalls = 0

    private val sections = listOf(
        ItemSection(ItemCategory.BOOTS, listOf(item("3009", "Botas da Rapidez", ItemCategory.BOOTS, total = 1000))),
        ItemSection(
            ItemCategory.LEGENDARY,
            listOf(item("3031", "Gume do Infinito", ItemCategory.LEGENDARY, total = 3450)),
        ),
    )

    private fun setScreen(uiState: ItemsUiState) {
        composeRule.setContent {
            WardexTheme {
                ItemsScreen(
                    uiState = uiState,
                    onQueryChange = { queries += it },
                    onCategorySelect = { categories += it },
                    onRefresh = { refreshCalls++ },
                    onRefreshErrorDismiss = {},
                    onItemClick = { clickedItems += it },
                    onBack = {},
                )
            }
        }
    }

    @Test
    fun conteudo_mostraSecoesComPrecoFormatado() {
        setScreen(ItemsUiState.Content(sections))

        composeRule.onNodeWithText("Botas da Rapidez").assertIsDisplayed()
        composeRule.onNodeWithText("1.000").assertIsDisplayed()
        composeRule.onNodeWithTag(ItemListTestTag).performScrollToKey("3031")
        composeRule.onNodeWithText("Gume do Infinito").assertIsDisplayed()
        composeRule.onNodeWithText("3.450").assertIsDisplayed()
    }

    @Test
    fun tocarNoItem_abreODetalhe() {
        setScreen(ItemsUiState.Content(sections))

        composeRule.onNodeWithTag(ItemListTestTag).performScrollToKey("3031")
        composeRule.onNodeWithText("Gume do Infinito").performClick()

        assertEquals(listOf("3031"), clickedItems)
    }

    @Test
    fun buscaEFiltro_avisamOViewModel() {
        setScreen(ItemsUiState.Content(sections))

        composeRule.onNodeWithText("Buscar item").performTextInput("gume")
        composeRule.onNodeWithText("Iniciais").performClick()
        composeRule.onNodeWithText("Todos").performClick()

        assertEquals(listOf("gume"), queries)
        assertEquals(listOf(ItemCategory.STARTER, null), categories)
    }

    @Test
    fun buscaPreenchida_temBotaoParaLimpar() {
        setScreen(ItemsUiState.Content(sections, query = "gume"))

        composeRule.onNodeWithContentDescription("Limpar busca").performClick()

        assertEquals(listOf(""), queries)
    }

    @Test
    fun filtroSemResultado_mostraAviso() {
        setScreen(ItemsUiState.Content(sections = emptyList(), query = "xyz"))

        composeRule.onNodeWithText("Nenhum item corresponde à busca.").assertIsDisplayed()
    }

    @Test
    fun erroSemCache_mostraMensagemETentaDeNovo() {
        setScreen(ItemsUiState.Error(FailureReason.NO_CONNECTION))

        composeRule.onNodeWithText("Sem conexão", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Tentar novamente").performClick()

        assertEquals(1, refreshCalls)
    }
}
