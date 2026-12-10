package com.gabrielfreire.wardex.testutil

import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.ChampionImages

/** Cria um campeão de teste; só o [id] importa na maioria dos cenários. */
fun champion(id: String, tags: List<String> = listOf("Fighter")) = Champion(
    id = id,
    key = id.hashCode().toString(),
    name = id,
    title = "título de $id",
    blurb = "resumo de $id",
    tags = tags,
    difficulty = 5,
    images = ChampionImages(icon = "icon/$id", splash = "splash/$id", loading = "loading/$id"),
)
