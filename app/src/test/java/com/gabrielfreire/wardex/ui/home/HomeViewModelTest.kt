package com.gabrielfreire.wardex.ui.home

import app.cash.turbine.test
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.testutil.FakeChampionRepository
import com.gabrielfreire.wardex.testutil.MainDispatcherRule
import com.gabrielfreire.wardex.testutil.champion
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeChampionRepository()

    @Test
    fun `ao abrir atualiza os dados em segundo plano`() {
        HomeViewModel(repository)

        assertEquals(1, repository.refreshCalls)
    }

    @Test
    fun `mostra o patch, a quantidade e o primeiro campeao do cache`() = runTest {
        repository.dataVersion.value = "16.24.1"
        repository.cache.value = listOf(champion("Aatrox"), champion("Ahri"))

        HomeViewModel(repository).uiState.test {
            val state = expectMostRecentItem()
            assertEquals("16.24.1", state.dataVersion)
            assertEquals(2, state.championCount)
            assertEquals("Aatrox", state.featuredChampion?.id)
        }
    }

    @Test
    fun `sem cache e com falha continua mostrando os atalhos sem erro`() = runTest {
        repository.nextRefreshResult = RefreshResult.Failed(FailureReason.NO_CONNECTION)

        HomeViewModel(repository).uiState.test {
            assertEquals(HomeUiState(), expectMostRecentItem())
        }
    }

    @Test
    fun `trocar o idioma do aparelho atualiza os dados`() {
        val viewModel = HomeViewModel(repository)

        viewModel.onDeviceLanguageChange("pt-BR")
        viewModel.onDeviceLanguageChange("pt-BR")
        assertEquals(1, repository.refreshCalls)

        viewModel.onDeviceLanguageChange("en-US")
        assertEquals(2, repository.refreshCalls)
    }
}
