package com.gabrielfreire.wardex.domain.model

import com.gabrielfreire.wardex.testutil.champion
import org.junit.Assert.assertEquals
import org.junit.Test

class ChampionSearchTest {
    private val champions = listOf(
        champion("Kaisa", tags = listOf("Marksman")).copy(name = "Kai'Sa", title = "a Filha do Vazio"),
        champion("Nunu", tags = listOf("Tank", "Mage")).copy(name = "Nunu & Willump", title = "o Menino e Seu Yeti"),
        champion("Leblanc", tags = listOf("Assassin", "Mage")).copy(name = "LeBlanc", title = "a Farsante"),
    )

    private fun List<Champion>.ids() = map { it.id }

    @Test
    fun `sem busca e sem classe devolve todos na ordem original`() {
        assertEquals(listOf("Kaisa", "Nunu", "Leblanc"), champions.filterBy("", null).ids())
    }

    @Test
    fun `busca ignora maiusculas, acentos e espacos nas pontas`() {
        assertEquals(listOf("Leblanc"), champions.filterBy("  leBLÁNC ", null).ids())
    }

    @Test
    fun `busca tambem procura no titulo`() {
        assertEquals(listOf("Kaisa"), champions.filterBy("vazio", null).ids())
    }

    @Test
    fun `filtra pela classe e combina com a busca`() {
        assertEquals(listOf("Nunu", "Leblanc"), champions.filterBy("", "Mage").ids())
        assertEquals(listOf("Leblanc"), champions.filterBy("farsante", "Mage").ids())
        assertEquals(emptyList<String>(), champions.filterBy("kai", "Mage").ids())
    }
}
