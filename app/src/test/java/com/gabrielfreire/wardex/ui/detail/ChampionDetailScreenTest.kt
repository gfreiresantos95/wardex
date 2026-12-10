package com.gabrielfreire.wardex.ui.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.testutil.championDetail
import com.gabrielfreire.wardex.ui.theme.WardexTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Testes de UI da tela de detalhe, rodando na JVM com Robolectric. */
@RunWith(RobolectricTestRunner::class)
class ChampionDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var backCalls = 0
    private var retryCalls = 0

    private fun setScreen(uiState: ChampionDetailUiState) {
        composeRule.setContent {
            WardexTheme {
                ChampionDetailScreen(uiState = uiState, onBack = { backCalls++ }, onRetry = { retryCalls++ })
            }
        }
    }

    @Test
    fun conteudo_mostraCabecalhoHabilidadesESkins() {
        setScreen(ChampionDetailUiState.Content(championDetail("Ahri")))

        composeRule.onNodeWithText("Título de Ahri").assertIsDisplayed()
        composeRule.onNodeWithText("Mago").assertIsDisplayed()
        composeRule.onNodeWithTag(ChampionDetailListTestTag).performScrollToKey("ability_Q")
        composeRule.onNodeWithText("Q de Ahri").assertIsDisplayed()
        composeRule.onNodeWithText("Recarga: 7 s · Custo: 50 Mana").assertIsDisplayed()
        composeRule.onNodeWithTag(ChampionDetailListTestTag).performScrollToKey("skins")
        composeRule.onNodeWithText("Padrão").assertIsDisplayed()
        composeRule.onNodeWithText("Ahri Especial").assertIsDisplayed()
    }

    @Test
    fun conteudo_leAtributosComoTextoNoLeitorDeTela() {
        setScreen(ChampionDetailUiState.Content(championDetail("Ahri")))

        composeRule.onNodeWithTag(ChampionDetailListTestTag).performScrollToKey("ratings")
        composeRule.onNodeWithContentDescription("Dificuldade: 0 de 10").assertIsDisplayed()
    }

    @Test
    fun voltar_chamaOnBack() {
        setScreen(ChampionDetailUiState.Loading)

        composeRule.onNodeWithText("Carregando detalhes…").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Voltar").performClick()

        assertEquals(1, backCalls)
    }

    @Test
    fun erro_mostraMensagemETentaDeNovo() {
        setScreen(ChampionDetailUiState.Error(FailureReason.SERVER))

        composeRule.onNodeWithText("O servidor de dados está indisponível", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Tentar novamente").performClick()

        assertEquals(1, retryCalls)
    }
}
