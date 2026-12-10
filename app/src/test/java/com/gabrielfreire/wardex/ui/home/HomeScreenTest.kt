package com.gabrielfreire.wardex.ui.home

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performScrollToNode
import com.gabrielfreire.wardex.testutil.champion
import com.gabrielfreire.wardex.ui.theme.WardexTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Testes de UI da tela inicial, rodando na JVM com Robolectric. */
@RunWith(RobolectricTestRunner::class)
class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val clickedSections = mutableListOf<HomeSection>()

    private fun setScreen(uiState: HomeUiState) {
        composeRule.setContent {
            WardexTheme {
                HomeScreen(uiState = uiState, onSectionClick = { clickedSections += it })
            }
        }
    }

    @Test
    fun mostraNomeSloganEPatch() {
        setScreen(HomeUiState(dataVersion = "16.24.1"))

        composeRule.onNodeWithText("Wardex").assertIsDisplayed()
        composeRule.onNodeWithText("Visão total, na palma da mão.").assertIsDisplayed()
        composeRule.onNodeWithText("Dados do patch 16.24.1").assertIsDisplayed()
    }

    @Test
    fun semCache_naoMostraOPatch() {
        setScreen(HomeUiState())

        composeRule.onNodeWithText("Dados do patch", substring = true).assertDoesNotExist()
    }

    @Test
    fun atalhoDeCampeoes_mostraQuantidadeEAbreASecao() {
        setScreen(HomeUiState(championCount = 172, featuredChampion = champion("Ahri")))

        composeRule.onNodeWithText("172 campeões").assertIsDisplayed()
        composeRule.onNodeWithText("Campeões").performClick()

        assertEquals(listOf(HomeSection.CHAMPIONS), clickedSections)
    }

    @Test
    fun atalhoDeItens_mostraQuantidadeEAbreASecao() {
        setScreen(HomeUiState(itemCount = 211))

        composeRule.onNodeWithTag(HomeSectionsTestTag).performScrollToKey(HomeSection.ITEMS.name)
        composeRule.onNodeWithText("211 itens").assertIsDisplayed()
        composeRule.onNodeWithText("Itens").performClick()

        assertEquals(listOf(HomeSection.ITEMS), clickedSections)
    }

    @Test
    fun secoesFuturas_aparecemComoEmBreveSemToque() {
        setScreen(HomeUiState())

        composeRule.onNodeWithText("Campeões").assertHasClickAction()
        composeRule.onNodeWithTag(HomeSectionsTestTag).performScrollToKey(HomeSection.SUMMONER_SPELLS.name)
        composeRule.onNode(hasText("Feitiços de invocador"))
            .assertIsDisplayed()
            .assertHasNoClickAction()
    }

    @Test
    fun mostraOAvisoLegalDaRiot() {
        setScreen(HomeUiState())

        composeRule.onNodeWithTag(HomeSectionsTestTag)
            .performScrollToNode(hasText("não é endossado pela Riot Games", substring = true))
        composeRule.onNodeWithText("não é endossado pela Riot Games", substring = true).assertIsDisplayed()
    }
}
