package com.gabrielfreire.wardex.data.remote

import com.gabrielfreire.wardex.data.remote.dto.ItemDto
import com.gabrielfreire.wardex.data.remote.dto.ItemListResponseDto
import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.domain.model.ItemGold

/** Id do Summoner's Rift no campo `maps`. */
private const val SUMMONERS_RIFT = "11"

/**
 * Os itens da loja têm ids de até 4 dígitos. Ids maiores (ex.: 323003, 663146) são cópias de itens para
 * outros modos ou missões de função, com o mesmo nome do original.
 */
private const val MAX_STORE_ITEM_ID = 9999

private val StatsBlock = Regex("<stats>(.*?)</stats>", RegexOption.DOT_MATCHES_ALL)
private val LineBreak = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)

/**
 * Converte o `item.json` nos itens que um jogador encontra na loja do Summoner's Rift, já na ordem da loja
 * (categoria, preço e nome). Ficam de fora itens de outros mapas, exclusivos de um campeão, escondidos e as
 * cópias com o mesmo nome. Componentes e evoluções que não estão no catálogo também saem das listas.
 */
fun ItemListResponseDto.toDomain(version: String): List<Item> {
    val storeItems = data
        .filter { (id, item) -> item.isInStore(id) }
        .entries
        .sortedBy { (id, _) -> id.toInt() }
        // Variantes com o mesmo nome (ex.: os mascotes da selva): fica a de menor id.
        .distinctBy { (_, item) -> item.name }
        .associate { (id, item) -> id to item }
    return storeItems
        .map { (id, item) -> item.toDomain(id, version, storeItems.keys) }
        .sortedWith(compareBy<Item>({ it.category }, { it.gold.total }, { it.name }))
}

private fun ItemDto.isInStore(id: String): Boolean =
    (id.toIntOrNull() ?: Int.MAX_VALUE) <= MAX_STORE_ITEM_ID &&
        gold.purchasable &&
        maps[SUMMONERS_RIFT] == true &&
        inStore &&
        !hideFromAll &&
        requiredChampion == null &&
        requiredAlly == null

private fun ItemDto.toDomain(id: String, version: String, catalogIds: Set<String>) = Item(
    id = id,
    name = name,
    plaintext = plaintext.toPlainText(),
    stats = stats(),
    effects = description.replace(StatsBlock, "").toPlainText(),
    category = category(),
    gold = ItemGold(total = gold.total, base = gold.base, sell = gold.sell),
    from = from.filter { it in catalogIds },
    into = into.filter { it in catalogIds },
    icon = DataDragonImageUrls.item(version, image.full),
    searchTerms = colloq,
)

/** Linhas do bloco `<stats>` da descrição, sem marcação. */
private fun ItemDto.stats(): List<String> {
    val block = StatsBlock.find(description)?.groupValues?.get(1) ?: return emptyList()
    return block.split(LineBreak).map { it.toPlainText() }.filter { it.isNotEmpty() }
}

private fun ItemDto.category(): ItemCategory = when {
    "Consumable" in tags || "Trinket" in tags -> ItemCategory.CONSUMABLE
    "Boots" in tags -> ItemCategory.BOOTS
    from.isEmpty() && into.isEmpty() -> ItemCategory.STARTER
    from.isEmpty() -> ItemCategory.BASIC
    into.isEmpty() -> ItemCategory.LEGENDARY
    else -> ItemCategory.EPIC
}
