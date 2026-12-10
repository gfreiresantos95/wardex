package com.gabrielfreire.wardex.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.domain.repository.ChampionRepository
import com.gabrielfreire.wardex.ui.navigation.ChampionDetailDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChampionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ChampionRepository,
) : ViewModel() {

    /** Id do campeão, recebido pela rota de navegação. */
    private val championId: String = checkNotNull(savedStateHandle[ChampionDetailDestination.ARG_CHAMPION_ID]) {
        "A rota do detalhe precisa do id do campeão"
    }

    private data class LoadStatus(val isLoading: Boolean = false, val error: FailureReason? = null)

    private val loadStatus = MutableStateFlow(LoadStatus())

    val uiState: StateFlow<ChampionDetailUiState> = combine(
        repository.observeChampionDetail(championId),
        loadStatus,
    ) { detail, status ->
        when {
            detail != null -> ChampionDetailUiState.Content(detail)
            status.error != null -> ChampionDetailUiState.Error(status.error)
            else -> ChampionDetailUiState.Loading
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ChampionDetailUiState.Loading)

    init {
        load()
    }

    /** Baixa os detalhes se ainda não estiverem salvos. Ignorado se já houver um download em andamento. */
    fun load() {
        if (loadStatus.value.isLoading) return
        loadStatus.value = LoadStatus(isLoading = true)
        viewModelScope.launch {
            val result = repository.refreshChampionDetail(championId)
            loadStatus.value = LoadStatus(error = (result as? RefreshResult.Failed)?.reason)
        }
    }

    private companion object {
        /** Mantém os fluxos ativos durante mudanças de configuração, como girar a tela. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
