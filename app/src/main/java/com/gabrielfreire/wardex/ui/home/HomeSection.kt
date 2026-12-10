package com.gabrielfreire.wardex.ui.home

import androidx.annotation.StringRes
import com.gabrielfreire.wardex.R

/** Seções do app que a tela inicial apresenta, na ordem em que aparecem. */
enum class HomeSection(
    @param:StringRes val title: Int,
    @param:StringRes val description: Int,
    /** Falso para as seções planejadas que ainda não existem: aparecem como "Em breve". */
    val isAvailable: Boolean,
) {
    CHAMPIONS(R.string.home_section_champions, R.string.home_section_champions_description, isAvailable = true),
    ITEMS(R.string.home_section_items, R.string.home_section_items_description, isAvailable = false),
    RUNES(R.string.home_section_runes, R.string.home_section_runes_description, isAvailable = false),
    SUMMONER_SPELLS(
        R.string.home_section_summoner_spells,
        R.string.home_section_summoner_spells_description,
        isAvailable = false,
    ),
}
