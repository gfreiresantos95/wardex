package com.gabrielfreire.wardex.domain.usecase

import androidx.paging.PagingData
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.repository.ChampionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Conteúdo da tela de campeões: o carrossel com os primeiros campeões e a lista com os seguintes.
 *
 * Os dois vêm da mesma ordenação, e a lista começa exatamente onde o carrossel termina,
 * então nenhum campeão aparece nos dois.
 */
data class ChampionsFeed(
    val carousel: Flow<List<Champion>>,
    val list: Flow<PagingData<Champion>>,
)

class GetChampionsFeedUseCase @Inject constructor(
    private val repository: ChampionRepository,
) {
    operator fun invoke(): ChampionsFeed = ChampionsFeed(
        carousel = repository.observeFirstChampions(CAROUSEL_SIZE),
        list = repository.pagedChampions(skip = CAROUSEL_SIZE, pageSize = PAGE_SIZE),
    )

    companion object {
        /** Quantidade de campeões no carrossel (requisito do projeto). */
        const val CAROUSEL_SIZE = 5

        /** Campeões carregados por página na lista. */
        const val PAGE_SIZE = 20
    }
}
