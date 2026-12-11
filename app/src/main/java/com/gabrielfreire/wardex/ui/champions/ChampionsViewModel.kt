package com.gabrielfreire.wardex.ui.champions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.domain.model.filterBy
import com.gabrielfreire.wardex.domain.repository.ChampionRepository
import com.gabrielfreire.wardex.domain.usecase.GetChampionsFeedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChampionsViewModel @Inject constructor(
    getChampionsFeed: GetChampionsFeedUseCase,
    private val repository: ChampionRepository,
) : ViewModel() {

    private val feed = getChampionsFeed()

    /** Situação da última atualização feita a partir da rede. */
    private data class RefreshStatus(val isRefreshing: Boolean = false, val error: FailureReason? = null)

    private val refreshStatus = MutableStateFlow(RefreshStatus())

    /** Busca e filtro por classe escolhidos na tela. */
    private data class ChampionFilter(val query: String = "", val selectedClass: String? = null) {
        val isActive: Boolean get() = query.isNotBlank() || selectedClass != null
    }

    private val filter = MutableStateFlow(ChampionFilter())

    /** Idioma do aparelho visto pela tela na última vez; nulo até a primeira composição. */
    private var deviceLanguageTag: String? = null

    /** Lista abaixo do carrossel, já sem os campeões do carrossel. */
    val champions: Flow<PagingData<Champion>> = feed.list.cachedIn(viewModelScope)

    val uiState: StateFlow<ChampionsUiState> = combine(
        feed.carousel,
        repository.observeChampions(),
        refreshStatus,
        filter,
    ) { carousel, all, status, filter ->
        when {
            all.isNotEmpty() -> ChampionsUiState.Content(
                carousel = carousel,
                query = filter.query,
                selectedClass = filter.selectedClass,
                searchResults = if (filter.isActive) all.filterBy(filter.query, filter.selectedClass) else null,
                isRefreshing = status.isRefreshing,
                refreshError = status.error,
            )
            status.isRefreshing -> ChampionsUiState.Loading
            status.error != null -> ChampionsUiState.Error(status.error)
            else -> ChampionsUiState.Empty
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ChampionsUiState.Loading)

    init {
        refresh()
    }

    /** Busca dados novos. Ignorado se já houver uma atualização em andamento. */
    fun refresh() {
        if (refreshStatus.value.isRefreshing) return
        refreshStatus.value = RefreshStatus(isRefreshing = true)
        viewModelScope.launch {
            val result = repository.refresh()
            refreshStatus.value = RefreshStatus(error = (result as? RefreshResult.Failed)?.reason)
        }
    }

    /**
     * A tela informa o idioma do aparelho a cada composição. Trocar o idioma com o app aberto recria a tela
     * mas não este ViewModel, então é aqui que a mudança dispara uma atualização, que baixa os dados no
     * idioma novo. A primeira chamada só registra o idioma: a atualização da abertura já está no `init`.
     */
    fun onDeviceLanguageChange(languageTag: String) {
        val previous = deviceLanguageTag
        deviceLanguageTag = languageTag
        if (previous != null && previous != languageTag) refresh()
    }

    fun onQueryChange(query: String) {
        filter.update { it.copy(query = query) }
    }

    /** Escolhe a classe do filtro; nula mostra todas. */
    fun onClassSelect(championClass: String?) {
        filter.update { it.copy(selectedClass = championClass) }
    }

    /** A UI já avisou o usuário sobre a falha da atualização (ex.: a snackbar foi fechada). */
    fun dismissRefreshError() {
        refreshStatus.update { it.copy(error = null) }
    }

    private companion object {
        /** Mantém os fluxos ativos durante mudanças de configuração, como girar a tela. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
