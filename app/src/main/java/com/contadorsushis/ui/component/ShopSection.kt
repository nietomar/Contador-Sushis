package com.contadorsushis.ui.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.contadorsushis.R

private const val UNSELECTED_TAB_ALPHA = 0.62f

/** Las tres pestañas que comparten encabezado. */
enum class ShopTab(@param:StringRes internal val title: Int) {
    Store(R.string.store_title),
    Inventory(R.string.inventory_title),
    Coins(R.string.coins_title),
}

/** Encabezado común de tienda, inventario y monedas. */
@Composable
fun ShopSection(
    selectedTab: ShopTab,
    coins: Int,
    onTabClick: (ShopTab) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable () -> Unit,
) {
    SheetScaffold(
        onBack = onBack,
        modifier = modifier,
        topBarEnd = {
            CoinPill(
                coins = coins,
                onClick = { onTabClick(ShopTab.Coins) }.takeIf { selectedTab != ShopTab.Coins },
            )
        },
        header = { ShopTabs(selectedTab = selectedTab, onTabClick = onTabClick) },
        snackbarHostState = snackbarHostState,
        content = content,
    )
}

@Composable
private fun ShopTabs(selectedTab: ShopTab, onTabClick: (ShopTab) -> Unit) {
    Row(
        modifier = Modifier.fillMaxSize().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ShopTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        onClick = { if (!isSelected) onTabClick(tab) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(tab.title),
                    modifier = Modifier.alpha(if (isSelected) 1f else UNSELECTED_TAB_ALPHA),
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 20.sp),
                )
                if (isSelected) {
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(5.dp)
                            .background(MaterialTheme.colorScheme.onBackground, CircleShape),
                    )
                }
            }
        }
    }
}
