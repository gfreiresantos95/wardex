package com.gabrielfreire.wardex.ui.home

import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.FailureReason

/** Estado da tela principal. A lista paginada fica fora daqui, em um Flow de PagingData. */
sealed interface HomeUiState {
    /** Primeira abertura: ainda não há cache e os dados estão sendo baixados. */
    data object Loading : HomeUiState

    /** Não há cache e o download falhou. */
    data class Error(val reason: FailureReason) : HomeUiState

    /** O download deu certo, mas não veio nenhum campeão. */
    data object Empty : HomeUiState

    /**
     * Há dados para exibir.
     *
     * @property refreshError falha da última atualização. Os dados exibidos são os do cache.
     */
    data class Content(
        val carousel: List<Champion>,
        val isRefreshing: Boolean = false,
        val refreshError: FailureReason? = null,
    ) : HomeUiState
}
