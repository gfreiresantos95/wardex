package com.gabrielfreire.wardex.ui.items

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.domain.model.filterBy
import com.gabrielfreire.wardex.domain.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ItemsViewModel @Inject constructor(
    private val repository: ItemRepository,
) : ViewModel() {

    private data class RefreshStatus(val isRefreshing: Boolean = false, val error: FailureReason? = null)

    private data class Filter(val query: String = "", val category: ItemCategory? = null)

    private val refreshStatus = MutableStateFlow(RefreshStatus())
    private val filter = MutableStateFlow(Filter())

    /** Idioma do aparelho visto pela tela na última vez; nulo até a primeira composição. */
    private var deviceLanguageTag: String? = null

    val uiState: StateFlow<ItemsUiState> = combine(
        repository.observeItems(),
        filter,
        refreshStatus,
    ) { items, filter, status ->
        when {
            items.isNotEmpty() -> ItemsUiState.Content(
                sections = items
                    .filterBy(filter.query, filter.category)
                    .groupBy { it.category }
                    .map { (category, itemsInCategory) -> ItemSection(category, itemsInCategory) }
                    .sortedBy { it.category },
                query = filter.query,
                selectedCategory = filter.category,
                isRefreshing = status.isRefreshing,
                refreshError = status.error,
            )
            status.isRefreshing -> ItemsUiState.Loading
            status.error != null -> ItemsUiState.Error(status.error)
            else -> ItemsUiState.Empty
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ItemsUiState.Loading)

    init {
        refresh()
    }

    fun onQueryChange(query: String) {
        filter.update { it.copy(query = query) }
    }

    /** Escolhe a categoria exibida; nula mostra todas. */
    fun onCategorySelect(category: ItemCategory?) {
        filter.update { it.copy(category = category) }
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

    /** Igual à tela de campeões: trocar o idioma do aparelho com o app aberto baixa os itens no idioma novo. */
    fun onDeviceLanguageChange(languageTag: String) {
        val previous = deviceLanguageTag
        deviceLanguageTag = languageTag
        if (previous != null && previous != languageTag) refresh()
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
