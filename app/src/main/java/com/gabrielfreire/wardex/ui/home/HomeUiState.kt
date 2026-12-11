package com.gabrielfreire.wardex.ui.home

import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.Item

/**
 * Estado da tela inicial. Ela funciona mesmo sem cache: os atalhos aparecem sempre, e erros de rede ficam
 * para as telas de cada seção, que sabem mostrá-los.
 *
 * @property dataVersion patch dos dados salvos; nulo enquanto não há cache.
 * @property featuredChampion campeão cuja arte ilustra o atalho de campeões.
 * @property featuredItem item cujo ícone ilustra o atalho de itens.
 */
data class HomeUiState(
    val dataVersion: String? = null,
    val championCount: Int = 0,
    val featuredChampion: Champion? = null,
    val itemCount: Int = 0,
    val featuredItem: Item? = null,
)
