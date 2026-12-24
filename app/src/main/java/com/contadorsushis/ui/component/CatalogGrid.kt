package com.contadorsushis.ui.component

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.contadorsushis.R
import com.contadorsushis.domain.model.BackgroundSkin
import com.contadorsushis.domain.model.Catalog
import com.contadorsushis.domain.model.CatalogItem
import com.contadorsushis.domain.model.Cosmetic
import com.contadorsushis.domain.model.SushiSkin
import com.contadorsushis.ui.model.color
import com.contadorsushis.ui.model.displayName
import com.contadorsushis.ui.model.drawable

/** Cómo se presenta un artículo. La tienda usa los dos primeros y el inventario los dos últimos. */
sealed interface TileStatus {
    data class ForSale(val price: Int) : TileStatus
    data object Unlocked : TileStatus
    data object Usable : TileStatus
    data object InUse : TileStatus

    val isClickable: Boolean get() = this is ForSale || this is Usable
}

private val TileShape = RoundedCornerShape(22.dp)
private val SectionGap = 26.dp
private val RowGap = 18.dp

/** Cuadrícula con las secciones de fondos y sushis. */
@Composable
fun CatalogGrid(
    catalog: Catalog,
    statusOf: (CatalogItem<Cosmetic>) -> TileStatus,
    onItemClick: (Cosmetic) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 96.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            top = 23.dp,
            end = 20.dp,
            bottom = 32.dp - RowGap + navigationBar,
        ),
        horizontalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        section(R.string.catalog_backgrounds, catalog.backgrounds, statusOf, onItemClick)
        section(
            title = R.string.catalog_sushis,
            items = catalog.sushis,
            statusOf = statusOf,
            onItemClick = onItemClick,
            titleModifier = Modifier.padding(top = SectionGap - RowGap),
        )
    }
}

private fun LazyGridScope.section(
    @StringRes title: Int,
    items: List<CatalogItem<Cosmetic>>,
    statusOf: (CatalogItem<Cosmetic>) -> TileStatus,
    onItemClick: (Cosmetic) -> Unit,
    titleModifier: Modifier = Modifier,
) {
    item(key = title, span = { GridItemSpan(maxLineSpan) }) {
        Text(
            text = stringResource(title),
            modifier = titleModifier.padding(bottom = 10.dp).semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
    }
    items(items, key = { it.cosmetic.id }) { item ->
        CosmeticTile(
            cosmetic = item.cosmetic,
            status = statusOf(item),
            onClick = { onItemClick(item.cosmetic) },
            modifier = Modifier.padding(bottom = RowGap),
        )
    }
}

@Composable
private fun CosmeticTile(
    cosmetic: Cosmetic,
    status: TileStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(TileShape)
            .clickable(enabled = status.isClickable, role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Swatch(cosmetic = cosmetic, status = status)
        Text(
            text = stringResource(cosmetic.displayName),
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
        )
        StatusLabel(status)
    }
}

/** Muestra del artículo: un color liso o el dibujo del sushi. */
@Composable
private fun Swatch(cosmetic: Cosmetic, status: TileStatus) {
    val colors = MaterialTheme.colorScheme
    val look = when (cosmetic) {
        is BackgroundSkin -> Modifier.aspectRatio(108f / 84f).background(cosmetic.color, TileShape)
        is SushiSkin -> Modifier.aspectRatio(1f).background(colors.surfaceVariant, TileShape)
    }
    Box(
        modifier = Modifier.fillMaxWidth().then(look).clip(TileShape),
        contentAlignment = Alignment.Center,
    ) {
        if (cosmetic is SushiSkin) {
            Image(
                painter = painterResource(cosmetic.drawable),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(fraction = 87f / 108f),
            )
        }
        when (status) {
            TileStatus.Unlocked -> Box(
                modifier = Modifier.fillMaxSize().background(colors.scrim),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = colors.surface,
                )
            }
            TileStatus.InUse -> Box(Modifier.fillMaxSize().border(4.dp, colors.primary, TileShape))
            is TileStatus.ForSale, TileStatus.Usable -> Unit
        }
    }
}

@Composable
private fun StatusLabel(status: TileStatus) {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.labelMedium
    when (status) {
        is TileStatus.ForSale -> CoinAmount(amount = status.price, iconSize = 18.dp, gap = 5.dp, style = style)
        TileStatus.Unlocked -> Text(
            text = stringResource(R.string.item_unlocked),
            color = colors.onSurfaceVariant,
            style = style,
            maxLines = 1,
        )
        TileStatus.Usable -> Text(
            text = stringResource(R.string.item_use),
            color = colors.onSurfaceVariant,
            style = style,
        )
        TileStatus.InUse -> Text(
            text = stringResource(R.string.item_in_use),
            modifier = Modifier
                .background(colors.primary, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp),
            color = colors.onPrimary,
            style = style,
        )
    }
}
