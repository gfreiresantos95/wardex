package com.gabrielfreire.wardex.ui.champions

import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.FailureReason

/** Estado da tela de campeões. A lista paginada fica fora daqui, em um Flow de PagingData. */
sealed interface ChampionsUiState {
    /** Primeira abertura: ainda não há cache e os dados estão sendo baixados. */
    data object Loading : ChampionsUiState

    /** Não há cache e o download falhou. */
    data class Error(val reason: FailureReason) : ChampionsUiState

    /** O download deu certo, mas não veio nenhum campeão. */
    data object Empty : ChampionsUiState

    /**
     * Há dados para exibir.
     *
     * @property query texto digitado na busca.
     * @property selectedClass classe escolhida no filtro (como vem da API); nula para todas.
     * @property searchResults campeões que atendem à busca e ao filtro; nulo sem busca nem filtro, quando a
     * tela mostra o carrossel e a lista paginada.
     * @property refreshError falha da última atualização. Os dados exibidos são os do cache.
     */
    data class Content(
        val carousel: List<Champion>,
        val query: String = "",
        val selectedClass: String? = null,
        val searchResults: List<Champion>? = null,
        val isRefreshing: Boolean = false,
        val refreshError: FailureReason? = null,
    ) : ChampionsUiState
}
