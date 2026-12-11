package com.gabrielfreire.wardex.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabrielfreire.wardex.domain.repository.ChampionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ChampionRepository,
) : ViewModel() {

    /** Idioma do aparelho visto pela tela na última vez; nulo até a primeira composição. */
    private var deviceLanguageTag: String? = null

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeDataVersion(),
        repository.observeChampionCount(),
        repository.observeFirstChampions(1),
    ) { version, count, first ->
        HomeUiState(dataVersion = version, championCount = count, featuredChampion = first.firstOrNull())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), HomeUiState())

    init {
        refresh()
    }

    /**
     * Atualiza os dados em segundo plano, para a tela de campeões já abrir com o patch novo. O resultado é
     * ignorado aqui: sem cache, quem mostra o erro é a tela de campeões, que tenta de novo ao abrir.
     */
    private fun refresh() {
        viewModelScope.launch { repository.refresh() }
    }

    /** Igual à tela de campeões: trocar o idioma do aparelho com o app aberto baixa os dados no idioma novo. */
    fun onDeviceLanguageChange(languageTag: String) {
        val previous = deviceLanguageTag
        deviceLanguageTag = languageTag
        if (previous != null && previous != languageTag) refresh()
    }

    private companion object {
        /** Mantém os fluxos ativos durante mudanças de configuração, como girar a tela. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
