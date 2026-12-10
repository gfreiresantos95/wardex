package com.gabrielfreire.wardex.data.remote

import com.gabrielfreire.wardex.data.remote.dto.ChampionDetailDto
import com.gabrielfreire.wardex.data.remote.dto.SkinDto
import com.gabrielfreire.wardex.data.remote.dto.SpellDto
import com.gabrielfreire.wardex.domain.model.Ability
import com.gabrielfreire.wardex.domain.model.AbilitySlot
import com.gabrielfreire.wardex.domain.model.ChampionDetail
import com.gabrielfreire.wardex.domain.model.ChampionRatings
import com.gabrielfreire.wardex.domain.model.Skin

/** As habilidades ativas chegam na ordem das teclas. */
private val SpellSlots = listOf(AbilitySlot.Q, AbilitySlot.W, AbilitySlot.E, AbilitySlot.R)

/** Nome que a API dá à skin padrão, em todos os idiomas. */
private const val DEFAULT_SKIN_NAME = "default"

/** Custo exibido pela API quando a habilidade não gasta recurso. */
private const val NO_COST = "0"

private val LineBreakTag = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)
private val AnyTag = Regex("<[^>]+>")
private val RepeatedBlankLines = Regex("\n{3,}")

fun ChampionDetailDto.toDomain(version: String) = ChampionDetail(
    id = id,
    name = name,
    title = title,
    lore = lore.toPlainText(),
    tags = tags,
    resource = partype,
    ratings = ChampionRatings(
        attack = info.attack,
        defense = info.defense,
        magic = info.magic,
        difficulty = info.difficulty,
    ),
    abilities = buildList {
        add(
            Ability(
                slot = AbilitySlot.PASSIVE,
                name = passive.name,
                description = passive.description.toPlainText(),
                icon = DataDragonImageUrls.passive(version, passive.image.full),
            ),
        )
        spells.zip(SpellSlots) { spell, slot -> add(spell.toDomain(slot, version)) }
    },
    skins = skins.filter { it.parentSkin == null }.map { it.toDomain(id) },
    allyTips = allytips.map { it.toPlainText() },
    enemyTips = enemytips.map { it.toPlainText() },
    splash = DataDragonImageUrls.splash(id),
)

private fun SpellDto.toDomain(slot: AbilitySlot, version: String) = Ability(
    slot = slot,
    name = name,
    description = description.toPlainText(),
    icon = DataDragonImageUrls.spell(version, image.full),
    cooldown = cooldownBurn.takeIf { it.isNotBlank() },
    cost = costBurn.takeIf { it.isNotBlank() && it != NO_COST },
)

private fun SkinDto.toDomain(championId: String) = Skin(
    num = num,
    name = name.takeUnless { it.equals(DEFAULT_SKIN_NAME, ignoreCase = true) },
    splash = DataDragonImageUrls.splash(championId, num),
    loading = DataDragonImageUrls.loading(championId, num),
)

/**
 * As descrições vêm com marcação do jogo (`<br>`, `<magicDamage>` etc.).
 * Quebras de linha viram `\n` e as demais marcações são removidas, mantendo o texto.
 */
internal fun String.toPlainText(): String = this
    .replace(LineBreakTag, "\n")
    .replace(AnyTag, "")
    .replace(RepeatedBlankLines, "\n\n")
    .trim()
