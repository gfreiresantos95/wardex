package com.gabrielfreire.wardex.domain.repository

import androidx.paging.PagingData
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.ChampionDetail
import com.gabrielfreire.wardex.domain.model.RefreshResult
import kotlinx.coroutines.flow.Flow

/**
 * Fonte única dos campeões. Offline-first: a UI sempre lê do cache local, e [refresh]
 * só baixa dados novos quando sai um patch novo do jogo.
 */
interface ChampionRepository {
    /** Quantidade de campeões no cache. Zero significa que ainda não há dados para exibir. */
    fun observeChampionCount(): Flow<Int>

    /** Todos os campeões, na ordem da API. Usado pela busca, que filtra em memória. */
    fun observeChampions(): Flow<List<Champion>>

    /** Os primeiros [count] campeões, na ordem da API. Emite de novo quando o cache muda. */
    fun observeFirstChampions(count: Int): Flow<List<Champion>>

    /** Campeões paginados, na ordem da API, pulando os [skip] primeiros. */
    fun pagedChampions(skip: Int, pageSize: Int): Flow<PagingData<Champion>>

    /** Versão do patch dos dados salvos; nula enquanto não há cache. */
    fun observeDataVersion(): Flow<String?>

    /**
     * Atualiza o cache se houver versão nova. Chamadas simultâneas rodam uma de cada vez, então a segunda
     * encontra o cache já atualizado e não baixa tudo de novo.
     * Nunca lança exceção; falhas vêm em [RefreshResult.Failed].
     */
    suspend fun refresh(): RefreshResult

    /** Detalhes salvos do campeão [championId]; nulo enquanto não foram baixados. */
    fun observeChampionDetail(championId: String): Flow<ChampionDetail?>

    /**
     * Baixa os detalhes do campeão se ainda não estiverem salvos na mesma versão da lista.
     * Nunca lança exceção, e uma falha não apaga os detalhes salvos.
     */
    suspend fun refreshChampionDetail(championId: String): RefreshResult
}
