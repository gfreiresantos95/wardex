package com.gabrielfreire.wardex.ui.items.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.domain.model.ItemRecipe
import com.gabrielfreire.wardex.testutil.item
import com.gabrielfreire.wardex.ui.theme.WardexTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Testes de UI do detalhe do item, rodando na JVM com Robolectric. */
@RunWith(RobolectricTestRunner::class)
class ItemDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val clickedItems = mutableListOf<String>()

    private val longSword = item("1036", "Espada Longa", ItemCategory.BASIC, total = 350)
    private val caulfield = item(
        "3133",
        "Martelo de Guerra de Caulfield",
        ItemCategory.EPIC,
        total = 1050,
        from = listOf("1036"),
    ).copy(stats = listOf("20 de Dano de Ataque"))
    private val collector = item("6676", "A Coletora", ItemCategory.LEGENDARY, total = 3000)

    private fun setScreen(uiState: ItemDetailUiState) {
        composeRule.setContent {
            WardexTheme {
                ItemDetailScreen(uiState = uiState, onItemClick = { clickedItems += it }, onBack = {})
            }
        }
    }

    @Test
    fun mostraAtributosReceitaEEvolucoes() {
        setScreen(
            ItemDetailUiState.Content(
                item = caulfield,
                recipe = ItemRecipe(caulfield, listOf(ItemRecipe(longSword, emptyList()))),
                upgrades = listOf(collector),
            ),
        )

        composeRule.onNodeWithText("Épicos").assertIsDisplayed()
        composeRule.onNodeWithText("20 de Dano de Ataque").assertIsDisplayed()
        composeRule.onNodeWithTag(ItemDetailListTestTag).performScrollToNode(hasText("Receita"))
        composeRule.onNodeWithText("Espada Longa").assertIsDisplayed()
        composeRule.onNodeWithText("350 de ouro").assertIsDisplayed()
        composeRule.onNodeWithTag(ItemDetailListTestTag).performScrollToNode(hasText("A Coletora"))
        composeRule.onNodeWithText("A Coletora").performClick()

        assertEquals(listOf("6676"), clickedItems)
    }

    @Test
    fun itemNaoEncontrado_explicaOMotivo() {
        setScreen(ItemDetailUiState.NotFound)

        composeRule.onNodeWithText("Item não encontrado", substring = true).assertIsDisplayed()
    }
}
