package com.gabrielfreire.wardex.domain.model

/** Classes dos campeões, como vêm da API (em inglês), na ordem dos filtros. */
val ChampionClasses = listOf("Assassin", "Fighter", "Mage", "Marksman", "Support", "Tank")

/**
 * Campeões da classe [tag] (todas, se nula) cujo nome ou título contém a [query], ignorando acentos e
 * maiúsculas. Mantém a ordem original.
 */
fun List<Champion>.filterBy(query: String, tag: String?): List<Champion> {
    val normalizedQuery = query.trim().normalizedForSearch()
    return filter { champion ->
        (tag == null || tag in champion.tags) &&
            (
                normalizedQuery.isEmpty() ||
                    champion.name.normalizedForSearch().contains(normalizedQuery) ||
                    champion.title.normalizedForSearch().contains(normalizedQuery)
                )
    }
}
