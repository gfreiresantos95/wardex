package com.gabrielfreire.wardex.ui.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.Ability
import com.gabrielfreire.wardex.domain.model.AbilitySlot
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview

/** Habilidade: ícone com a tecla, nome, recarga, custo e descrição. */
@Composable
fun AbilityItem(
    ability: Ability,
    resource: String,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.semantics(mergeDescendants = true) {},
    ) {
        Box {
            AsyncImage(
                model = ability.icon,
                contentDescription = null,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            SlotBadge(ability.slot, Modifier.align(Alignment.BottomEnd))
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
            Text(text = ability.name, style = MaterialTheme.typography.titleMedium)
            abilityStats(ability, resource)?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(text = ability.description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Tecla da habilidade ("Passiva", "Q", "W"...). */
@Composable
private fun SlotBadge(
    slot: AbilitySlot,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier,
    ) {
        Text(
            text = slotLabel(slot),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
private fun slotLabel(slot: AbilitySlot): String = when (slot) {
    AbilitySlot.PASSIVE -> stringResource(R.string.detail_ability_passive)
    else -> slot.name
}

/** "Recarga: 7 s · Custo: 55/65/75 Mana", só com as partes que a habilidade tem. */
@Composable
private fun abilityStats(ability: Ability, resource: String): String? = listOfNotNull(
    ability.cooldown?.let { stringResource(R.string.detail_ability_cooldown, it) },
    ability.cost?.let { stringResource(R.string.detail_ability_cost, "$it $resource".trim()) },
).joinToString(" · ").ifEmpty { null }

@PreviewThemes
@Composable
private fun AbilityItemPreview() {
    WardexPreview {
        AbilityItem(PreviewData.detail.abilities[1], PreviewData.detail.resource, Modifier.padding(16.dp))
    }
}

@PreviewThemes
@Composable
private fun PassiveAbilityItemPreview() {
    WardexPreview {
        AbilityItem(PreviewData.detail.abilities.first(), PreviewData.detail.resource, Modifier.padding(16.dp))
    }
}
