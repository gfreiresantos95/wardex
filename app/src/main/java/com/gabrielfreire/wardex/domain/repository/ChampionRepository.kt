package com.gabrielfreire.wardex.domain.repository

import androidx.paging.PagingData
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.RefreshResult
import kotlinx.coroutines.flow.Flow

/**
 * Fonte única dos campeões. Offline-first: a UI sempre lê do cache local, e [refresh]
 * só baixa dados novos quando sai um patch novo do jogo.
 */
interface ChampionRepository {
    /** Quantidade de campeões no cache. Zero significa que ainda não há dados para exibir. */
    fun observeChampionCount(): Flow<Int>

    /** Os primeiros [count] campeões, na ordem da API. Emite de novo quando o cache muda. */
    fun observeFirstChampions(count: Int): Flow<List<Champion>>

    /** Campeões paginados, na ordem da API, pulando os [skip] primeiros. */
    fun pagedChampions(skip: Int, pageSize: Int): Flow<PagingData<Champion>>

    /** Atualiza o cache se houver versão nova. Nunca lança exceção; falhas vêm em [RefreshResult.Failed]. */
    suspend fun refresh(): RefreshResult
}
