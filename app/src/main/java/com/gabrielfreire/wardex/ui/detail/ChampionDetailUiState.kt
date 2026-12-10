package com.gabrielfreire.wardex.ui.detail

import com.gabrielfreire.wardex.domain.model.ChampionDetail
import com.gabrielfreire.wardex.domain.model.FailureReason

/** Estado da tela de detalhe. Com os detalhes salvos, a tela mostra o conteúdo mesmo offline. */
sealed interface ChampionDetailUiState {
    /** Os detalhes ainda não estão salvos e estão sendo baixados. */
    data object Loading : ChampionDetailUiState

    /** Os detalhes não estão salvos e o download falhou. */
    data class Error(val reason: FailureReason) : ChampionDetailUiState

    data class Content(val detail: ChampionDetail) : ChampionDetailUiState
}
