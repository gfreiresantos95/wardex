package com.gabrielfreire.wardex.domain.model

/**
 * Itens da [category] (todas, se nula) cujo nome ou apelido contém a [query], ignorando acentos e
 * maiúsculas. Mantém a ordem original.
 */
fun List<Item>.filterBy(query: String, category: ItemCategory?): List<Item> {
    val normalizedQuery = query.trim().normalizedForSearch()
    return filter { item ->
        (category == null || item.category == category) &&
            (
                normalizedQuery.isEmpty() ||
                    item.name.normalizedForSearch().contains(normalizedQuery) ||
                    item.searchTerms.normalizedForSearch().contains(normalizedQuery)
                )
    }
}
