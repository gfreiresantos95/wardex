package com.gabrielfreire.wardex.ui.champions

import app.cash.turbine.test
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.domain.usecase.GetChampionsFeedUseCase
import com.gabrielfreire.wardex.testutil.FakeChampionRepository
import com.gabrielfreire.wardex.testutil.MainDispatcherRule
import com.gabrielfreire.wardex.testutil.champion
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ChampionsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeChampionRepository()

    private fun createViewModel() = ChampionsViewModel(GetChampionsFeedUseCase(repository), repository)

    private fun champions(count: Int) = (1..count).map { champion("Champion$it") }

    @Test
    fun `sem cache e baixando mostra Loading`() = runTest {
        repository.refreshGate = CompletableDeferred()

        createViewModel().uiState.test {
            assertEquals(ChampionsUiState.Loading, awaitItem())
        }
    }

    @Test
    fun `download com sucesso mostra o carrossel com 5 campeoes`() = runTest {
        repository.refreshGate = CompletableDeferred()
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(ChampionsUiState.Loading, awaitItem())

            repository.cache.value = champions(20)
            repository.refreshGate?.complete(Unit)

            val content = expectMostRecentItem() as ChampionsUiState.Content
            assertEquals((1..5).map { "Champion$it" }, content.carousel.map { it.id })
            assertEquals(false, content.isRefreshing)
            assertEquals(null, content.refreshError)
        }
    }

    @Test
    fun `sem cache e com falha mostra Error com o motivo`() = runTest {
        repository.nextRefreshResult = RefreshResult.Failed(FailureReason.NO_CONNECTION)

        createViewModel().uiState.test {
            assertEquals(ChampionsUiState.Error(FailureReason.NO_CONNECTION), awaitItem())
        }
    }

    @Test
    fun `com cache e com falha mostra os dados salvos e o erro da atualizacao`() = runTest {
        repository.cache.value = champions(10)
        repository.nextRefreshResult = RefreshResult.Failed(FailureReason.SERVER)

        createViewModel().uiState.test {
            val content = awaitItem() as ChampionsUiState.Content
            assertEquals(5, content.carousel.size)
            assertEquals(FailureReason.SERVER, content.refreshError)
        }
    }

    @Test
    fun `dismissRefreshError limpa o erro e mantem os dados`() = runTest {
        repository.cache.value = champions(10)
        repository.nextRefreshResult = RefreshResult.Failed(FailureReason.SERVER)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.dismissRefreshError()

            val content = awaitItem() as ChampionsUiState.Content
            assertEquals(null, content.refreshError)
            assertEquals(5, content.carousel.size)
        }
    }

    @Test
    fun `sem busca nem filtro nao ha resultados de busca`() = runTest {
        repository.cache.value = champions(10)

        createViewModel().uiState.test {
            assertEquals(null, (awaitItem() as ChampionsUiState.Content).searchResults)
        }
    }

    @Test
    fun `busca e filtro por classe mostram so os campeoes que atendem aos dois`() = runTest {
        repository.cache.value = listOf(
            champion("Ahri", tags = listOf("Mage", "Assassin")),
            champion("Akali", tags = listOf("Assassin")),
            champion("Annie", tags = listOf("Mage")),
            champion("Zed", tags = listOf("Assassin")),
        )
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.onQueryChange("A")
            viewModel.onClassSelect("Assassin")

            val content = expectMostRecentItem() as ChampionsUiState.Content
            assertEquals("A", content.query)
            assertEquals("Assassin", content.selectedClass)
            assertEquals(listOf("Ahri", "Akali"), content.searchResults?.map { it.id })
        }
    }

    @Test
    fun `limpar a busca e o filtro volta ao carrossel e a lista`() = runTest {
        repository.cache.value = champions(10)
        val viewModel = createViewModel()
        viewModel.onQueryChange("Champion1")
        viewModel.onClassSelect("Fighter")

        viewModel.onQueryChange("")
        viewModel.onClassSelect(null)

        viewModel.uiState.test {
            assertEquals(null, (awaitItem() as ChampionsUiState.Content).searchResults)
        }
    }

    @Test
    fun `download sem campeoes mostra Empty`() = runTest {
        repository.nextRefreshResult = RefreshResult.Updated

        createViewModel().uiState.test {
            assertEquals(ChampionsUiState.Empty, awaitItem())
        }
    }

    @Test
    fun `refresh tenta de novo e ignora chamadas enquanto ja esta atualizando`() = runTest {
        repository.nextRefreshResult = RefreshResult.Failed(FailureReason.NO_CONNECTION)
        val viewModel = createViewModel()
        assertEquals(1, repository.refreshCalls)

        repository.refreshGate = CompletableDeferred()
        viewModel.refresh()
        viewModel.refresh()

        assertEquals(2, repository.refreshCalls)
    }

    @Test
    fun `primeiro idioma informado pela tela nao atualiza de novo`() {
        val viewModel = createViewModel()

        viewModel.onDeviceLanguageChange("pt-BR")
        viewModel.onDeviceLanguageChange("pt-BR")

        assertEquals(1, repository.refreshCalls)
    }

    @Test
    fun `troca de idioma do aparelho atualiza os dados`() {
        val viewModel = createViewModel()
        viewModel.onDeviceLanguageChange("pt-BR")

        viewModel.onDeviceLanguageChange("en-US")

        assertEquals(2, repository.refreshCalls)
    }
}
