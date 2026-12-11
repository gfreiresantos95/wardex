package com.gabrielfreire.wardex.ui.preview

import com.gabrielfreire.wardex.domain.model.Ability
import com.gabrielfreire.wardex.domain.model.AbilitySlot
import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.ChampionDetail
import com.gabrielfreire.wardex.domain.model.ChampionImages
import com.gabrielfreire.wardex.domain.model.ChampionRatings
import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.domain.model.ItemGold
import com.gabrielfreire.wardex.domain.model.ItemRecipe
import com.gabrielfreire.wardex.domain.model.Skin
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

    /** Detalhe de exemplo, com textos do tamanho dos reais. */
    val detail = ChampionDetail(
        id = "Ahri",
        name = "Ahri",
        title = "a Raposa de Nove Caudas",
        lore = "A ligação de Ahri com a magia do mundo espiritual é inata. Ela é uma vastaya com traços de " +
            "raposa, capaz de manipular as emoções de sua presa e consumir sua essência.\n\n" +
            "Antes um predador selvagem, Ahri hoje busca entender o próprio passado.",
        tags = listOf("Mage", "Assassin"),
        resource = "Mana",
        ratings = ChampionRatings(attack = 3, defense = 4, magic = 8, difficulty = 5),
        abilities = listOf(
            Ability(
                slot = AbilitySlot.PASSIVE,
                name = "Furto de Essência",
                description = "Depois de abater 9 tropas ou monstros, Ahri se cura.",
                icon = "passive/Ahri",
            ),
            Ability(
                slot = AbilitySlot.Q,
                name = "Orbe da Ilusão",
                description = "Ahri lança e puxa de volta seu orbe, causando Dano Mágico na ida " +
                    "e Dano Verdadeiro na volta.",
                icon = "spell/AhriQ",
                cooldown = "7",
                cost = "55/65/75/85/95",
            ),
            Ability(
                slot = AbilitySlot.R,
                name = "Ímpeto Espiritual",
                description = "Ahri avança e dispara raios de essência, causando dano a inimigos próximos.",
                icon = "spell/AhriR",
                cooldown = "130/105/80",
                cost = "100",
            ),
        ),
        skins = listOf(
            Skin(num = 0, name = null, splash = "splash/Ahri_0", loading = "loading/Ahri_0"),
            Skin(num = 1, name = "Ahri da Dinastia", splash = "splash/Ahri_1", loading = "loading/Ahri_1"),
            Skin(num = 2, name = "Ahri Noturna", splash = "splash/Ahri_2", loading = "loading/Ahri_2"),
        ),
        allyTips = listOf("Use Encanto para iniciar seus combos."),
        enemyTips = listOf("Fique atrás das tropas para dificultar o uso de Encanto."),
        splash = "splash/Ahri",
    )

    /** Itens de exemplo com uma receita completa: Gume do Infinito ← Espada G. p. C. + Picareta + Capa da Agilidade. */
    val items: List<Item> = listOf(
        item("1055", "Lâmina de Doran", ItemCategory.STARTER, total = 450)
            .copy(stats = listOf("10 de Dano de Ataque")),
        item("2003", "Poção de Vida", ItemCategory.CONSUMABLE, total = 50),
        item("1001", "Botas", ItemCategory.BOOTS, total = 300)
            .copy(stats = listOf("25 de Velocidade de Movimento")),
        item("1018", "Capa da Agilidade", ItemCategory.BASIC, total = 600).copy(into = listOf("3031")),
        item("1037", "Picareta", ItemCategory.BASIC, total = 875).copy(into = listOf("3031")),
        item("1038", "Espada G. p. C.", ItemCategory.BASIC, total = 1300).copy(into = listOf("3031")),
        item("3031", "Gume do Infinito", ItemCategory.LEGENDARY, total = 3450, from = listOf("1038", "1037", "1018"))
            .copy(
                gold = ItemGold(total = 3450, base = 725, sell = 2415),
                stats = listOf(
                    "65 de Dano de Ataque",
                    "25% de Chance de Acerto Crítico",
                    "40% de Dano de Acerto Crítico",
                ),
                effects = "Perfeição: acertos críticos causam dano adicional.",
            ),
    )

    val infinityEdge: Item = items.first { it.id == "3031" }

    val infinityEdgeRecipe = ItemRecipe(
        item = infinityEdge,
        components = infinityEdge.from.map { id -> ItemRecipe(items.first { it.id == id }, emptyList()) },
    )

    private fun item(
        id: String,
        name: String,
        category: ItemCategory,
        total: Int,
        from: List<String> = emptyList(),
    ) = Item(
        id = id,
        name = name,
        plaintext = "",
        stats = emptyList(),
        effects = "",
        category = category,
        gold = ItemGold(total = total, base = total, sell = total * 7 / 10),
        from = from,
        into = emptyList(),
        icon = "item/$id",
    )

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
