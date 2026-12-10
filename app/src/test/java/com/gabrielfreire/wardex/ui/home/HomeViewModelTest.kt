package com.gabrielfreire.wardex.ui.home

import app.cash.turbine.test
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.testutil.FakeChampionRepository
import com.gabrielfreire.wardex.testutil.FakeItemRepository
import com.gabrielfreire.wardex.testutil.MainDispatcherRule
import com.gabrielfreire.wardex.testutil.champion
import com.gabrielfreire.wardex.testutil.item
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeChampionRepository()
    private val itemRepository = FakeItemRepository()

    private fun createViewModel() = HomeViewModel(repository, itemRepository)

    @Test
    fun `ao abrir atualiza campeoes e itens em segundo plano`() {
        createViewModel()

        assertEquals(1, repository.refreshCalls)
        assertEquals(1, itemRepository.refreshCalls)
    }

    @Test
    fun `mostra o patch, a quantidade e o primeiro campeao do cache`() = runTest {
        repository.dataVersion.value = "16.24.1"
        repository.cache.value = listOf(champion("Aatrox"), champion("Ahri"))
        itemRepository.cache.value = listOf(item("3031"))

        createViewModel().uiState.test {
            val state = expectMostRecentItem()
            assertEquals("16.24.1", state.dataVersion)
            assertEquals(2, state.championCount)
            assertEquals("Aatrox", state.featuredChampion?.id)
            assertEquals(1, state.itemCount)
        }
    }

    @Test
    fun `o atalho de itens usa o primeiro item da API, o de menor id`() = runTest {
        itemRepository.cache.value = listOf(item("3031"), item("1001"), item("2003"))

        createViewModel().uiState.test {
            assertEquals("1001", expectMostRecentItem().featuredItem?.id)
        }
    }

    @Test
    fun `sem cache e com falha continua mostrando os atalhos sem erro`() = runTest {
        repository.nextRefreshResult = RefreshResult.Failed(FailureReason.NO_CONNECTION)

        createViewModel().uiState.test {
            assertEquals(HomeUiState(), expectMostRecentItem())
        }
    }

    @Test
    fun `trocar o idioma do aparelho atualiza os dados`() {
        val viewModel = createViewModel()

        viewModel.onDeviceLanguageChange("pt-BR")
        viewModel.onDeviceLanguageChange("pt-BR")
        assertEquals(1, repository.refreshCalls)

        viewModel.onDeviceLanguageChange("en-US")
        assertEquals(2, repository.refreshCalls)
        assertEquals(2, itemRepository.refreshCalls)
    }
}
