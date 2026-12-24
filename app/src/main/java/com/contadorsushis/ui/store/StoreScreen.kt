package com.contadorsushis.ui.store

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.contadorsushis.R
import com.contadorsushis.domain.model.Cosmetic
import com.contadorsushis.domain.model.SoundSkin
import com.contadorsushis.ui.component.CatalogGrid
import com.contadorsushis.ui.component.ShopSection
import com.contadorsushis.ui.component.ShopTab
import com.contadorsushis.ui.component.TileStatus
import kotlinx.coroutines.flow.collectLatest

@Composable
fun StoreRoot(
    onTabClick: (ShopTab) -> Unit,
    onBack: () -> Unit,
    viewModel: StoreViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    LaunchedEffect(viewModel, resources) {
        // collectLatest: un aviso nuevo reemplaza al anterior en vez de hacer fila.
        viewModel.events.collectLatest { event ->
            when (event) {
                is StoreEvent.NotEnoughCoins -> snackbarHostState.showSnackbar(
                    resources.getQuantityString(R.plurals.store_missing_coins, event.missing, event.missing),
                )
            }
        }
    }
    if (uiState.isLoading) return

    StoreScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onItemClick = viewModel::onItemClick,
        onPreviewClick = viewModel::onPreviewClick,
        onTabClick = onTabClick,
        onBack = onBack,
    )
}

@Composable
fun StoreScreen(
    uiState: StoreUiState,
    snackbarHostState: SnackbarHostState,
    onItemClick: (Cosmetic) -> Unit,
    onPreviewClick: (SoundSkin) -> Unit,
    onTabClick: (ShopTab) -> Unit,
    onBack: () -> Unit,
) {
    ShopSection(
        selectedTab = ShopTab.Store,
        coins = uiState.coins,
        onTabClick = onTabClick,
        onBack = onBack,
        snackbarHostState = snackbarHostState,
    ) {
        CatalogGrid(
            catalog = uiState.catalog,
            statusOf = {
                when {
                    it.isInUse -> TileStatus.InUse
                    it.isUnlocked -> TileStatus.Unlocked
                    else -> TileStatus.ForSale(it.cosmetic.price)
                }
            },
            onItemClick = onItemClick,
            onPreviewClick = onPreviewClick,
        )
    }
}
