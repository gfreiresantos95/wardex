package com.gabrielfreire.wardex.data.remote

import com.gabrielfreire.wardex.data.remote.dto.ItemListResponseDto
import com.gabrielfreire.wardex.di.NetworkModule
import com.gabrielfreire.wardex.domain.model.Item
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.domain.model.ItemGold
import org.junit.Assert.assertEquals
import org.junit.Test

/** Usa o `item.json` de teste: um recorte da resposta real com um exemplo de cada regra do catálogo. */
class ItemMappersTest {
    private val items: List<Item> = NetworkModule.provideJson()
        .decodeFromString(ItemListResponseDto.serializer(), fixture("item.json"))
        .toDomain(version = "16.24.1")

    private fun item(id: String) = items.first { it.id == id }

    @Test
    fun `deixa so os itens da loja do Summoners Rift, na ordem da loja`() {
        // Ficam de fora: 323070 (cópia de outro modo), 1107 (mesmo nome do 1101), 3039 (outro mapa),
        // 3330 (exclusivo de um campeão) e 1501 (não se compra).
        assertEquals(
            listOf("1101", "1055", "3340", "2003", "1001", "3006", "3070", "1018", "1037", "1038", "3031"),
            items.map { it.id },
        )
    }

    @Test
    fun `classifica cada item pela receita e pelas tags`() {
        assertEquals(ItemCategory.STARTER, item("1055").category)
        assertEquals(ItemCategory.CONSUMABLE, item("2003").category)
        assertEquals(ItemCategory.CONSUMABLE, item("3340").category)
        assertEquals(ItemCategory.BOOTS, item("3006").category)
        assertEquals(ItemCategory.BASIC, item("1038").category)
        assertEquals(ItemCategory.LEGENDARY, item("3031").category)
    }

    @Test
    fun `separa os atributos dos efeitos e tira a marcacao`() {
        val infinityEdge = item("3031")

        assertEquals(
            listOf("75 de Dano de Ataque", "25% de Chance de Acerto Crítico", "30% de Dano de Acerto Crítico"),
            infinityEdge.stats,
        )
        assertEquals("", infinityEdge.effects)
        assertEquals(ItemGold(total = 3500, base = 725, sell = 2450), infinityEdge.gold)
    }

    @Test
    fun `receita e evolucoes so citam itens do catalogo`() {
        assertEquals(listOf("1038", "1037", "1018"), item("3031").from)
        // A Espada vira 7 itens na loja, mas só o Gume do Infinito está no recorte.
        assertEquals(listOf("3031"), item("1038").into)
        // As Grevas vêm das Botas e de um item fora do recorte.
        assertEquals(listOf("1001"), item("3006").from)
    }

    @Test
    fun `monta a url do icone com a versao`() {
        assertEquals(
            "https://ddragon.leagueoflegends.com/cdn/16.24.1/img/item/3031.png",
            item("3031").icon,
        )
    }

    private fun fixture(name: String): String =
        requireNotNull(javaClass.classLoader?.getResource(name)) { "Fixture $name não encontrada" }.readText()
}
