package com.gabrielfreire.wardex.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class DataDragonImageUrlsTest {
    @Test
    fun `icone usa a versao do patch e o arquivo da imagem`() {
        assertEquals(
            "https://ddragon.leagueoflegends.com/cdn/16.24.1/img/champion/Aatrox.png",
            DataDragonImageUrls.icon("16.24.1", "Aatrox.png"),
        )
    }

    @Test
    fun `splash e loading usam o id do campeao e a skin padrao`() {
        assertEquals(
            "https://ddragon.leagueoflegends.com/cdn/img/champion/splash/MonkeyKing_0.jpg",
            DataDragonImageUrls.splash("MonkeyKing"),
        )
        assertEquals(
            "https://ddragon.leagueoflegends.com/cdn/img/champion/loading/MonkeyKing_0.jpg",
            DataDragonImageUrls.loading("MonkeyKing"),
        )
    }
}
