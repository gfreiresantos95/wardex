package com.gabrielfreire.wardex.data.local

import com.gabrielfreire.wardex.domain.model.Champion
import com.gabrielfreire.wardex.domain.model.ChampionImages

fun Champion.toEntity(position: Int) = ChampionEntity(
    id = id,
    position = position,
    key = key,
    name = name,
    title = title,
    blurb = blurb,
    tags = tags,
    difficulty = difficulty,
    iconUrl = images.icon,
    splashUrl = images.splash,
    loadingUrl = images.loading,
)

fun ChampionEntity.toDomain() = Champion(
    id = id,
    key = key,
    name = name,
    title = title,
    blurb = blurb,
    tags = tags,
    difficulty = difficulty,
    images = ChampionImages(icon = iconUrl, splash = splashUrl, loading = loadingUrl),
)
