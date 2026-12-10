package com.gabrielfreire.wardex.ui.items.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.model.recipe
import com.gabrielfreire.wardex.domain.repository.ItemRepository
import com.gabrielfreire.wardex.ui.navigation.ItemDetailDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ItemDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: ItemRepository,
) : ViewModel() {

    private val itemId: String = checkNotNull(savedStateHandle[ItemDetailDestination.ARG_ITEM_ID]) {
        "Rota do detalhe do item sem o argumento ${ItemDetailDestination.ARG_ITEM_ID}"
    }

    val uiState: StateFlow<ItemDetailUiState> = repository.observeItems()
        .map { items -> detailState(items) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ItemDetailUiState.Loading)

    private fun detailState(items: List<Item>): ItemDetailUiState {
        val itemsById = items.associateBy { it.id }
        val item = itemsById[itemId] ?: return ItemDetailUiState.NotFound
        return ItemDetailUiState.Content(
            item = item,
            recipe = item.recipe(itemsById),
            upgrades = item.into.mapNotNull { itemsById[it] },
        )
    }

    private companion object {
        /** Mantém os fluxos ativos durante mudanças de configuração, como girar a tela. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
