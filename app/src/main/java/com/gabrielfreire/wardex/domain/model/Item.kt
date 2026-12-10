package com.gabrielfreire.wardex.domain.model

/**
 * Categoria do item na loja, na ordem em que a loja do jogo apresenta: primeiro o que se compra no início
 * da partida, por último os itens completos.
 */
enum class ItemCategory {
    /** Itens de início de partida, que não vêm de outros nem viram outros (ex.: Lâmina de Doran). */
    STARTER,

    /** Poções, elixires e sentinelas. */
    CONSUMABLE,

    BOOTS,

    /** Componentes simples: não vêm de outros itens, mas viram outros (ex.: Espada Longa). */
    BASIC,

    /** Componentes intermediários: vêm de outros itens e viram outros. */
    EPIC,

    /** Itens completos: vêm de outros e não viram mais nada. */
    LEGENDARY,
}

/** Preço em ouro: o [total], o custo da última combinação ([base]) e o valor de venda ([sell]). */
data class ItemGold(val total: Int, val base: Int, val sell: Int)

/**
 * Item da loja do Summoner's Rift.
 *
 * @property plaintext resumo de uma linha (pode ser vazio).
 * @property stats atributos, uma linha cada (ex.: "75 de Dano de Ataque").
 * @property effects passivas e ativas em texto corrido (pode ser vazio).
 * @property from ids dos componentes; [into] ids dos itens em que ele se transforma.
 * @property searchTerms apelidos usados na busca (ex.: siglas), separados por `;`.
 */
data class Item(
    val id: String,
    val name: String,
    val plaintext: String,
    val stats: List<String>,
    val effects: String,
    val category: ItemCategory,
    val gold: ItemGold,
    val from: List<String>,
    val into: List<String>,
    val icon: String,
    val searchTerms: String = "",
)

/** Árvore de receita: o item e, para cada componente, a receita do componente. */
data class ItemRecipe(val item: Item, val components: List<ItemRecipe>)

/** Limite de profundidade da receita, só por segurança: na loja real ela não passa de 4 níveis. */
private const val MAX_RECIPE_DEPTH = 6

/** Monta a receita completa do item, buscando os componentes em [itemsById]. Componentes ausentes ficam de fora. */
fun Item.recipe(itemsById: Map<String, Item>): ItemRecipe = recipe(itemsById, depth = 0)

private fun Item.recipe(itemsById: Map<String, Item>, depth: Int): ItemRecipe = ItemRecipe(
    item = this,
    components = if (depth >= MAX_RECIPE_DEPTH) {
        emptyList()
    } else {
        from.mapNotNull { id -> itemsById[id]?.recipe(itemsById, depth + 1) }
    },
)
