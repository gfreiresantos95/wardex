package com.gabrielfreire.wardex.data.local

import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.domain.model.ItemGold

private const val STATS_SEPARATOR = "\n"

fun Item.toEntity(position: Int) = ItemEntity(
    id = id,
    position = position,
    name = name,
    plaintext = plaintext,
    stats = stats.joinToString(STATS_SEPARATOR),
    effects = effects,
    category = category.name,
    goldTotal = gold.total,
    goldBase = gold.base,
    goldSell = gold.sell,
    from = from,
    into = into,
    icon = icon,
    searchTerms = searchTerms,
)

/** Uma categoria que não existe mais nesta versão do app (cache antigo) vira lendário, a mais comum. */
fun ItemEntity.toDomain() = Item(
    id = id,
    name = name,
    plaintext = plaintext,
    stats = if (stats.isEmpty()) emptyList() else stats.split(STATS_SEPARATOR),
    effects = effects,
    category = ItemCategory.entries.firstOrNull { it.name == category } ?: ItemCategory.LEGENDARY,
    gold = ItemGold(total = goldTotal, base = goldBase, sell = goldSell),
    from = from,
    into = into,
    icon = icon,
    searchTerms = searchTerms,
)
