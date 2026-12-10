package com.gabrielfreire.wardex.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.repository.ChampionRepository
import com.gabrielfreire.wardex.domain.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val championRepository: ChampionRepository,
    private val itemRepository: ItemRepository,
) : ViewModel() {

    /** Idioma do aparelho visto pela tela na última vez; nulo até a primeira composição. */
    private var deviceLanguageTag: String? = null

    val uiState: StateFlow<HomeUiState> = combine(
        championRepository.observeDataVersion(),
        championRepository.observeChampionCount(),
        championRepository.observeFirstChampions(1),
        itemRepository.observeItems(),
    ) { version, championCount, firstChampions, items ->
        HomeUiState(
            dataVersion = version,
            championCount = championCount,
            featuredChampion = firstChampions.firstOrNull(),
            itemCount = items.size,
            featuredItem = items.firstInApiOrder(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), HomeUiState())

    init {
        refresh()
    }

    /**
     * Atualiza campeões e itens em segundo plano, para as seções já abrirem com o patch novo e funcionarem
     * offline depois. O resultado é ignorado aqui: sem cache, quem mostra o erro é a tela da seção, que tenta
     * de novo ao abrir.
     */
    private fun refresh() {
        viewModelScope.launch { championRepository.refresh() }
        viewModelScope.launch { itemRepository.refresh() }
    }

    /** Igual à tela de campeões: trocar o idioma do aparelho com o app aberto baixa os dados no idioma novo. */
    fun onDeviceLanguageChange(languageTag: String) {
        val previous = deviceLanguageTag
        deviceLanguageTag = languageTag
        if (previous != null && previous != languageTag) refresh()
    }

    /**
     * O primeiro item da resposta da API, como o campeão do outro atalho. O catálogo salvo está na ordem da
     * loja, e o `item.json` vem ordenado pelo id numérico.
     */
    private fun List<Item>.firstInApiOrder(): Item? = minByOrNull { it.id.toIntOrNull() ?: Int.MAX_VALUE }

    private companion object {
        /** Mantém os fluxos ativos durante mudanças de configuração, como girar a tela. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
