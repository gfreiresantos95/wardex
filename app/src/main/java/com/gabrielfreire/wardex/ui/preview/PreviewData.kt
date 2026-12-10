package com.gabrielfreire.wardex.ui.preview

import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.ChampionImages
import com.gabrielfreire.wardex.domain.usecase.GetChampionsFeedUseCase.Companion.CAROUSEL_SIZE

/** Campeões de exemplo para as previews, no formato em que chegam da API (títulos em minúsculas). */
object PreviewData {
    val champions: List<Champion> = listOf(
        champion("Aatrox", "a Espada Darkin", listOf("Fighter"), difficulty = 4),
        champion("Ahri", "a Raposa de Nove Caudas", listOf("Mage", "Assassin"), difficulty = 5),
        champion("Akali", "a Assassina Renegada", listOf("Assassin"), difficulty = 7),
        champion("Akshan", "o Sentinela Rebelde", listOf("Marksman", "Assassin"), difficulty = 7),
        champion("Alistar", "o Minotauro", listOf("Tank", "Support"), difficulty = 7),
        champion("Ambessa", "a Matriarca da Guerra", listOf("Fighter", "Assassin"), difficulty = 10),
        champion("Amumu", "a Múmia Triste", listOf("Tank", "Support"), difficulty = 3),
        champion("Anivia", "a Criofênix", listOf("Mage", "Support"), difficulty = 10),
        // Nome e título longos, para conferir as reticências e a quebra de linha.
        champion(
            "MonkeyKing",
            "o Rei Macaco que atravessa as montanhas de Ionia em busca do próximo desafio",
            listOf("Fighter", "Tank", "Support"),
            difficulty = 3,
            name = "Wukong, o Nome Muito Longo de Exemplo",
        ),
    )

    val carousel: List<Champion> = champions.take(CAROUSEL_SIZE)
    val list: List<Champion> = champions.drop(CAROUSEL_SIZE)

    private fun champion(
        id: String,
        title: String,
        tags: List<String>,
        difficulty: Int,
        name: String = id,
    ) = Champion(
        id = id,
        key = id,
        name = name,
        title = title,
        blurb = "",
        tags = tags,
        difficulty = difficulty,
        images = ChampionImages(icon = "icon/$id", splash = "splash/$id", loading = "loading/$id"),
    )
}
