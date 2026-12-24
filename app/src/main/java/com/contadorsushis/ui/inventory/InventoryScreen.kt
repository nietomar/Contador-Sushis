package com.contadorsushis.ui.inventory

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.contadorsushis.domain.model.Cosmetic
import com.contadorsushis.domain.model.SoundSkin
import com.contadorsushis.ui.component.CatalogGrid
import com.contadorsushis.ui.component.ShopSection
import com.contadorsushis.ui.component.ShopTab
import com.contadorsushis.ui.component.TileStatus

@Composable
fun InventoryRoot(
    onTabClick: (ShopTab) -> Unit,
    onBack: () -> Unit,
    viewModel: InventoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    if (uiState.isLoading) return

    InventoryScreen(
        uiState = uiState,
        onItemClick = viewModel::onItemClick,
        onPreviewClick = viewModel::onPreviewClick,
        onTabClick = onTabClick,
        onBack = onBack,
    )
}

@Composable
fun InventoryScreen(
    uiState: InventoryUiState,
    onItemClick: (Cosmetic) -> Unit,
    onPreviewClick: (SoundSkin) -> Unit,
    onTabClick: (ShopTab) -> Unit,
    onBack: () -> Unit,
) {
    ShopSection(
        selectedTab = ShopTab.Inventory,
        coins = uiState.coins,
        onTabClick = onTabClick,
        onBack = onBack,
    ) {
        CatalogGrid(
            catalog = uiState.unlockedItems,
            statusOf = { if (it.isInUse) TileStatus.InUse else TileStatus.Usable },
            onItemClick = onItemClick,
            onPreviewClick = onPreviewClick,
        )
    }
}
