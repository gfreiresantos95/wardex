package com.gabrielfreire.wardex.ui.items.detail

import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.model.ItemRecipe

/** Estado do detalhe do item. Os dados vêm do catálogo salvo, então não há estado de erro de rede. */
sealed interface ItemDetailUiState {
    data object Loading : ItemDetailUiState

    /** O item não está no catálogo salvo (ex.: saiu da loja num patch novo). */
    data object NotFound : ItemDetailUiState

    /**
     * @property recipe árvore com os componentes do item (vazia para itens sem receita).
     * @property upgrades itens em que este se transforma.
     */
    data class Content(
        val item: Item,
        val recipe: ItemRecipe,
        val upgrades: List<Item>,
    ) : ItemDetailUiState
}
