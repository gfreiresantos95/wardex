package com.gabrielfreire.wardex.testutil

import androidx.paging.PagingData
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.ChampionDetail
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.domain.repository.ChampionRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Repository em memória. [cache] simula o banco; [refresh] devolve [nextRefreshResult]
 * e, se [refreshGate] estiver definido, só termina quando ele for completado. Os detalhes funcionam
 * igual: [details] simula os detalhes salvos e [refreshChampionDetail] devolve [nextDetailResult].
 */
class FakeChampionRepository : ChampionRepository {
    val cache = MutableStateFlow<List<Champion>>(emptyList())
    val dataVersion = MutableStateFlow<String?>(null)
    var nextRefreshResult: RefreshResult = RefreshResult.UpToDate
    var refreshGate: CompletableDeferred<Unit>? = null
    var refreshCalls = 0
        private set

    val details = MutableStateFlow<Map<String, ChampionDetail>>(emptyMap())
    var nextDetailResult: RefreshResult = RefreshResult.UpToDate
    val detailRequests = mutableListOf<String>()

    override fun observeChampionCount(): Flow<Int> = cache.map { it.size }

    override fun observeChampions(): Flow<List<Champion>> = cache

    override fun observeDataVersion(): Flow<String?> = dataVersion

    override fun observeFirstChampions(count: Int): Flow<List<Champion>> = cache.map { it.take(count) }

    override fun pagedChampions(skip: Int, pageSize: Int): Flow<PagingData<Champion>> =
        cache.map { PagingData.from(it.drop(skip)) }

    override suspend fun refresh(): RefreshResult {
        refreshCalls++
        refreshGate?.await()
        return nextRefreshResult
    }

    override fun observeChampionDetail(championId: String): Flow<ChampionDetail?> = details.map { it[championId] }

    override suspend fun refreshChampionDetail(championId: String): RefreshResult {
        detailRequests += championId
        return nextDetailResult
    }
}
