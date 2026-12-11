package com.gabrielfreire.wardex.ui.items

import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.model.ItemCategory

/** Itens de uma categoria, na ordem da loja. */
data class ItemSection(val category: ItemCategory, val items: List<Item>)

/** Estado do catálogo de itens. Segue o da tela de campeões: sem cache, carregando, erro ou vazio. */
sealed interface ItemsUiState {
    data object Loading : ItemsUiState

    data class Error(val reason: FailureReason) : ItemsUiState

    data object Empty : ItemsUiState

    /**
     * Há itens salvos. [sections] já vem filtrada pela [query] e pela [selectedCategory] (nula = todas) e
     * fica vazia quando nada corresponde ao filtro.
     */
    data class Content(
        val sections: List<ItemSection>,
        val query: String = "",
        val selectedCategory: ItemCategory? = null,
        val isRefreshing: Boolean = false,
        val refreshError: FailureReason? = null,
    ) : ItemsUiState
}
