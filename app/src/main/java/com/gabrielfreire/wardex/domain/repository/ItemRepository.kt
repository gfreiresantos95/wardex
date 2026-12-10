package com.gabrielfreire.wardex.domain.repository

import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.model.RefreshResult
import kotlinx.coroutines.flow.Flow

/**
 * Fonte única dos itens da loja. Segue o mesmo contrato do [ChampionRepository]: a UI lê do cache local, e
 * [refresh] só baixa de novo quando sai um patch novo ou o idioma do aparelho muda.
 */
interface ItemRepository {
    /** Todos os itens, na ordem da loja (categoria, preço e nome). Vazio enquanto não há cache. */
    fun observeItems(): Flow<List<Item>>

    /** Nunca lança exceção; falhas vêm em [RefreshResult.Failed] e não apagam o cache. */
    suspend fun refresh(): RefreshResult
}
