package com.gabrielfreire.wardex.ui.items.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gabrielfreire.wardex.R
import com.gabrielfreire.wardex.domain.model.ItemCategory
import com.gabrielfreire.wardex.ui.preview.PreviewData
import com.gabrielfreire.wardex.ui.preview.PreviewThemes
import com.gabrielfreire.wardex.ui.preview.WardexPreview
import java.text.NumberFormat
import java.util.Locale

/** Os textos do app são em pt-BR, então os números seguem o mesmo formato (ex.: "3.450"), seja qual for o aparelho. */
private val GoldFormat: NumberFormat = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR"))

/** Preço com separador de milhar, sem a unidade (ex.: "3.450"). */
fun formatGold(amount: Int): String = GoldFormat.format(amount)

/** Preço com a unidade (ex.: "3.450 de ouro"). */
@Composable
fun goldLabel(amount: Int): String = stringResource(R.string.items_price, formatGold(amount))

/** Nome da categoria no plural, usado nos filtros e nos títulos de seção. */
@StringRes
fun ItemCategory.label(): Int = when (this) {
    ItemCategory.STARTER -> R.string.items_category_starter
    ItemCategory.CONSUMABLE -> R.string.items_category_consumable
    ItemCategory.BOOTS -> R.string.items_category_boots
    ItemCategory.BASIC -> R.string.items_category_basic
    ItemCategory.EPIC -> R.string.items_category_epic
    ItemCategory.LEGENDARY -> R.string.items_category_legendary
}

/** Ícone do item com cantos arredondados. É decorativo: o nome do item sempre aparece ao lado. */
@Composable
fun ItemIcon(
    url: String,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    AsyncImage(
        model = url,
        contentDescription = null,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp)),
    )
}

@PreviewThemes
@Composable
private fun ItemIconPreview() {
    WardexPreview { ItemIcon(PreviewData.infinityEdge.icon, size = 64.dp) }
}
