package com.gabrielfreire.wardex.ui.items.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.domain.model.ItemRecipe
import com.gabrielfreire.wardex.testutil.FakeItemRepository
import com.gabrielfreire.wardex.testutil.MainDispatcherRule
import com.gabrielfreire.wardex.testutil.item
import com.gabrielfreire.wardex.ui.navigation.ItemDetailDestination
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ItemDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeItemRepository()

    private val longSword = item("1036", "Espada Longa", ItemCategory.BASIC).copy(into = listOf("3133"))
    private val caulfield = item("3133", "Martelo de Guerra de Caulfield", ItemCategory.EPIC, from = listOf("1036"))

    private fun createViewModel(itemId: String) = ItemDetailViewModel(
        SavedStateHandle(mapOf(ItemDetailDestination.ARG_ITEM_ID to itemId)),
        repository,
    )

    @Test
    fun `mostra o item com a receita e as evolucoes`() = runTest {
        repository.cache.value = listOf(longSword, caulfield)

        createViewModel("1036").uiState.test {
            assertEquals(
                ItemDetailUiState.Content(
                    item = longSword,
                    recipe = ItemRecipe(longSword, emptyList()),
                    upgrades = listOf(caulfield),
                ),
                expectMostRecentItem(),
            )
        }
    }

    @Test
    fun `item fora do catalogo mostra NotFound`() = runTest {
        repository.cache.value = listOf(longSword)

        createViewModel("9999").uiState.test {
            assertEquals(ItemDetailUiState.NotFound, expectMostRecentItem())
        }
    }
}
