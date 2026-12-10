package com.gabrielfreire.wardex.domain.model

import java.text.Normalizer

private val Diacritics = Regex("\\p{Mn}+")

/** Texto sem acentos e em minúsculas, para a busca ignorar os dois. */
private fun String.normalizedForSearch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(Diacritics, "").lowercase()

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
