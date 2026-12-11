package com.gabrielfreire.wardex.testutil

import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.domain.model.ItemGold

/** Item de teste; só o [id] é obrigatório. Evoluções, atributos e apelidos vêm vazios: use `copy` para preenchê-los. */
fun item(
    id: String,
    name: String = "Item $id",
    category: ItemCategory = ItemCategory.LEGENDARY,
    total: Int = 1000,
    from: List<String> = emptyList(),
) = Item(
    id = id,
    name = name,
    plaintext = "",
    stats = emptyList(),
    effects = "",
    category = category,
    gold = ItemGold(total = total, base = total, sell = total / 2),
    from = from,
    into = emptyList(),
    icon = "icon/$id",
    searchTerms = "",
)
