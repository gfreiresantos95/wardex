package com.gabrielfreire.wardex.testutil

import com.gabrielfreire.wardex.data.remote.dto.ChampionDetailDto
import com.gabrielfreire.wardex.data.remote.dto.ChampionImageDto
import com.gabrielfreire.wardex.data.remote.dto.PassiveDto
import com.gabrielfreire.wardex.data.remote.dto.SkinDto
import com.gabrielfreire.wardex.data.remote.dto.SpellDto
import com.gabrielfreire.wardex.data.remote.toDomain
import com.gabrielfreire.wardex.domain.model.ChampionDetail

/** Detalhes de teste no formato da API, com passiva, uma habilidade e duas skins. */
fun championDetailDto(id: String) = ChampionDetailDto(
    id = id,
    name = id,
    title = "título de $id",
    lore = "história de $id",
    tags = listOf("Mage"),
    partype = "Mana",
    skins = listOf(SkinDto(num = 0, name = "default"), SkinDto(num = 1, name = "$id Especial")),
    spells = listOf(
        SpellDto(name = "Q de $id", cooldownBurn = "7", costBurn = "50", image = ChampionImageDto("${id}Q.png"))
    ),
    passive = PassiveDto(name = "Passiva de $id", image = ChampionImageDto("${id}_P.png")),
)

/** Os mesmos detalhes de [championDetailDto], já no modelo de domínio. */
fun championDetail(id: String, version: String = "16.24.1"): ChampionDetail =
    championDetailDto(id).toDomain(version)
