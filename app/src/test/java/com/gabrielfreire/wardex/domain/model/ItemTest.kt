package com.gabrielfreire.wardex.domain.model

import com.gabrielfreire.wardex.testutil.item
import org.junit.Assert.assertEquals
import org.junit.Test

class ItemTest {
    private val longSword = item("1036", "Espada Longa", ItemCategory.BASIC)
    private val pickaxe = item("1037", "Picareta", ItemCategory.BASIC)
    private val caulfield = item("3133", "Martelo de Guerra de Caulfield", ItemCategory.EPIC, from = listOf("1036"))
    private val boots = item("1001", "Botas", ItemCategory.BOOTS).copy(searchTerms = "bota;sapato")
    private val collector = item(
        "6676",
        "A Coletora",
        ItemCategory.LEGENDARY,
        from = listOf("3133", "1037", "9999"),
    )
    private val all = listOf(longSword, pickaxe, caulfield, boots, collector)

    @Test
    fun `receita desce por todos os niveis e ignora componentes ausentes`() {
        val recipe = collector.recipe(all.associateBy { it.id })

        assertEquals(
            ItemRecipe(
                collector,
                listOf(
                    ItemRecipe(caulfield, listOf(ItemRecipe(longSword, emptyList()))),
                    ItemRecipe(pickaxe, emptyList()),
                ),
            ),
            recipe,
        )
    }

    @Test
    fun `busca ignora acentos e maiusculas e procura nos apelidos`() {
        assertEquals(listOf(caulfield), all.filterBy("caulfíeld", category = null))
        assertEquals(listOf(boots), all.filterBy("SAPATO", category = null))
        assertEquals(listOf(longSword, pickaxe), all.filterBy("  ", category = ItemCategory.BASIC))
    }

    @Test
    fun `busca combina texto e categoria`() {
        assertEquals(listOf(pickaxe), all.filterBy("pica", category = ItemCategory.BASIC))
        assertEquals(emptyList<Item>(), all.filterBy("pica", category = ItemCategory.LEGENDARY))
    }
}
