package com.gabrielfreire.wardex.testutil

import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.domain.repository.ItemRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Repository de itens em memória. [cache] simula o banco; [refresh] devolve [nextRefreshResult] e, se
 * [refreshGate] estiver definido, só termina quando ele for completado.
 */
class FakeItemRepository : ItemRepository {
    val cache = MutableStateFlow<List<Item>>(emptyList())
    var nextRefreshResult: RefreshResult = RefreshResult.UpToDate
    var refreshGate: CompletableDeferred<Unit>? = null
    var refreshCalls = 0
        private set

    override fun observeItems(): Flow<List<Item>> = cache

    override suspend fun refresh(): RefreshResult {
        refreshCalls++
        refreshGate?.await()
        return nextRefreshResult
    }
}
