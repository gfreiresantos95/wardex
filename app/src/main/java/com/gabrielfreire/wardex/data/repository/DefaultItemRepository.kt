package com.gabrielfreire.wardex.data.repository

import com.gabrielfreire.wardex.data.local.DatasetInfoEntity
import com.gabrielfreire.wardex.data.local.ItemDao
import com.gabrielfreire.wardex.data.local.toDomain
import com.gabrielfreire.wardex.data.local.toEntity
import com.gabrielfreire.wardex.data.remote.ChampionRemoteDataSource
import com.gabrielfreire.wardex.data.remote.DataLanguageProvider
import com.gabrielfreire.wardex.data.remote.RemoteError
import com.gabrielfreire.wardex.data.remote.toFailureReason
import com.gabrielfreire.wardex.domain.model.FailureReason
import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.model.RefreshResult
import com.gabrielfreire.wardex.domain.repository.ItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultItemRepository @Inject constructor(
    private val remote: ChampionRemoteDataSource,
    private val dao: ItemDao,
    private val languageProvider: DataLanguageProvider,
) : ItemRepository {

    /** Uma atualização de cada vez: a tela inicial e a de itens podem pedir ao mesmo tempo. */
    private val refreshMutex = Mutex()

    override fun observeItems(): Flow<List<Item>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    /** Baixa de novo quando sai um patch novo ou quando o idioma do aparelho muda. */
    override suspend fun refresh(): RefreshResult = refreshMutex.withLock {
        try {
            val language = languageProvider.current()
            val latestVersion = remote.fetchLatestVersion()
            val info = dao.getDatasetInfo(DatasetInfoEntity.ITEMS)
            if (info?.version == latestVersion && info.language == language && dao.count() > 0) {
                RefreshResult.UpToDate
            } else {
                val items = remote.fetchItems(latestVersion, language)
                if (items.isEmpty()) {
                    // Nunca troca um cache bom por uma lista vazia.
                    RefreshResult.Failed(FailureReason.INVALID_DATA)
                } else {
                    dao.replaceAll(latestVersion, language, items.mapIndexed { index, item -> item.toEntity(index) })
                    RefreshResult.Updated
                }
            }
        } catch (e: RemoteError) {
            RefreshResult.Failed(e.toFailureReason())
        }
    }
}
