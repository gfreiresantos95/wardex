package com.gabrielfreire.wardex.ui.items

import app.cash.turbine.test
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.testutil.FakeItemRepository
import com.gabrielfreire.wardex.testutil.MainDispatcherRule
import com.gabrielfreire.wardex.testutil.item
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ItemsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeItemRepository()

    private val doransBlade = item("1055", "Lâmina de Doran", ItemCategory.STARTER)
    private val boots = item("1001", "Botas", ItemCategory.BOOTS)
    private val berserkers = item("3006", "Grevas do Berserker", ItemCategory.BOOTS)
    private val infinityEdge = item("3031", "Gume do Infinito", ItemCategory.LEGENDARY)

    @Test
    fun `sem cache e baixando mostra Loading`() = runTest {
        repository.refreshGate = CompletableDeferred()

        ItemsViewModel(repository).uiState.test {
            assertEquals(ItemsUiState.Loading, awaitItem())
        }
    }

    @Test
    fun `sem cache e com falha mostra Error com o motivo`() = runTest {
        repository.nextRefreshResult = RefreshResult.Failed(FailureReason.SERVER)

        ItemsViewModel(repository).uiState.test {
            assertEquals(ItemsUiState.Error(FailureReason.SERVER), awaitItem())
        }
    }

    @Test
    fun `com cache agrupa os itens por categoria na ordem da loja`() = runTest {
        repository.cache.value = listOf(infinityEdge, boots, doransBlade, berserkers)

        ItemsViewModel(repository).uiState.test {
            val content = expectMostRecentItem() as ItemsUiState.Content
            assertEquals(
                listOf(
                    ItemSection(ItemCategory.STARTER, listOf(doransBlade)),
                    ItemSection(ItemCategory.BOOTS, listOf(boots, berserkers)),
                    ItemSection(ItemCategory.LEGENDARY, listOf(infinityEdge)),
                ),
                content.sections,
            )
        }
    }

    @Test
    fun `busca e categoria filtram as secoes`() = runTest {
        repository.cache.value = listOf(doransBlade, boots, berserkers, infinityEdge)
        val viewModel = ItemsViewModel(repository)

        viewModel.uiState.test {
            viewModel.onCategorySelect(ItemCategory.BOOTS)
            viewModel.onQueryChange("grevas")

            val content = expectMostRecentItem() as ItemsUiState.Content
            assertEquals(listOf(ItemSection(ItemCategory.BOOTS, listOf(berserkers))), content.sections)
            assertEquals("grevas", content.query)
            assertEquals(ItemCategory.BOOTS, content.selectedCategory)
        }
    }

    @Test
    fun `com cache e falha na atualizacao mostra o erro sem sair do conteudo`() = runTest {
        repository.cache.value = listOf(infinityEdge)
        repository.nextRefreshResult = RefreshResult.Failed(FailureReason.NO_CONNECTION)
        val viewModel = ItemsViewModel(repository)

        viewModel.uiState.test {
            assertEquals(FailureReason.NO_CONNECTION, (expectMostRecentItem() as ItemsUiState.Content).refreshError)

            viewModel.dismissRefreshError()
            assertEquals(null, (awaitItem() as ItemsUiState.Content).refreshError)
        }
    }

    @Test
    fun `trocar o idioma do aparelho atualiza os itens`() {
        val viewModel = ItemsViewModel(repository)

        viewModel.onDeviceLanguageChange("pt-BR")
        viewModel.onDeviceLanguageChange("en-US")

        assertEquals(2, repository.refreshCalls)
    }
}
