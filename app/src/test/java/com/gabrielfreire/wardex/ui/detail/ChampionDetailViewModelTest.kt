package com.gabrielfreire.wardex.ui.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.testutil.FakeChampionRepository
import com.gabrielfreire.wardex.testutil.MainDispatcherRule
import com.gabrielfreire.wardex.testutil.championDetail
import com.gabrielfreire.wardex.ui.navigation.ChampionDetailDestination
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ChampionDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeChampionRepository()

    private fun createViewModel(championId: String = "Ahri") = ChampionDetailViewModel(
        SavedStateHandle(mapOf(ChampionDetailDestination.ARG_CHAMPION_ID to championId)),
        repository,
    )

    @Test
    fun `ao abrir pede os detalhes do campeao da rota`() {
        createViewModel("Zed")

        assertEquals(listOf("Zed"), repository.detailRequests)
    }

    @Test
    fun `com detalhes salvos mostra o conteudo`() = runTest {
        repository.details.value = mapOf("Ahri" to championDetail("Ahri"))

        createViewModel().uiState.test {
            assertEquals(ChampionDetailUiState.Content(championDetail("Ahri")), awaitItem())
        }
    }

    @Test
    fun `sem detalhes salvos e com falha mostra erro e tentar de novo baixa outra vez`() = runTest {
        repository.nextDetailResult = RefreshResult.Failed(FailureReason.NO_CONNECTION)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(ChampionDetailUiState.Error(FailureReason.NO_CONNECTION), awaitItem())

            repository.nextDetailResult = RefreshResult.Updated
            repository.details.value = mapOf("Ahri" to championDetail("Ahri"))
            viewModel.load()

            assertEquals(ChampionDetailUiState.Content(championDetail("Ahri")), expectMostRecentItem())
        }
        assertEquals(2, repository.detailRequests.size)
    }

    @Test
    fun `detalhes que chegam depois substituem o carregamento`() = runTest {
        repository.nextDetailResult = RefreshResult.Updated
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(ChampionDetailUiState.Loading, awaitItem())

            repository.details.value = mapOf("Ahri" to championDetail("Ahri"))

            assertEquals(ChampionDetailUiState.Content(championDetail("Ahri")), awaitItem())
        }
    }
}
