package com.contadorsushis.ui.counter

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.contadorsushis.R
import com.contadorsushis.domain.model.BackgroundSkin
import com.contadorsushis.ui.component.AppButton
import com.contadorsushis.ui.component.AppIconButton
import com.contadorsushis.ui.component.CoinPill
import com.contadorsushis.ui.component.ConfirmDialog
import com.contadorsushis.ui.model.color
import com.contadorsushis.ui.theme.SushiCounterTheme

/** Conecta la pantalla con su ViewModel. */
@Composable
fun CounterRoot(
    onCoinsClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onStoreClick: () -> Unit,
    onInventoryClick: () -> Unit,
    viewModel: CounterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    if (uiState.isLoading) return

    CounterScreen(
        uiState = uiState,
        onSushiClick = viewModel::onSushiClick,
        onVolumeChange = viewModel::onVolumeChange,
        onSubtractClick = viewModel::onSubtractClick,
        onResetClick = viewModel::onResetClick,
        onResetConfirm = viewModel::onResetConfirm,
        onResetDismiss = viewModel::onResetDismiss,
        onCoinsClick = onCoinsClick,
        onHistoryClick = onHistoryClick,
        onStoreClick = onStoreClick,
        onInventoryClick = onInventoryClick,
    )
}

/** Pantalla sin dependencias: recibe estado y avisa de los toques. Así se previsualiza y se prueba. */
@Composable
fun CounterScreen(
    uiState: CounterUiState,
    onSushiClick: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSubtractClick: () -> Unit,
    onResetClick: () -> Unit,
    onResetConfirm: () -> Unit,
    onResetDismiss: () -> Unit,
    onCoinsClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onStoreClick: () -> Unit,
    onInventoryClick: () -> Unit,
) {
    val coinFlight = rememberCoinFlightState(uiState.coins)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CoinPill(
                coins = coinFlight.displayedCoins,
                onClick = onCoinsClick,
                modifier = Modifier.graphicsLayer {
                    scaleX = coinFlight.pillScale.value
                    scaleY = coinFlight.pillScale.value
                },
                iconModifier = Modifier.coinFlightDestination(coinFlight),
            )
            Spacer(Modifier.weight(1f))
            VolumeControl(volume = uiState.volume, onVolumeChange = onVolumeChange)
            AppIconButton(
                icon = R.drawable.ic_history,
                contentDescription = stringResource(R.string.history_title),
                onClick = onHistoryClick,
            )
        }
        Column(
            modifier = Modifier.weight(1f).padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SushiPlate(
                count = uiState.count,
                sushi = uiState.sushi,
                isNewRecord = uiState.isNewRecord,
                onClick = onSushiClick,
                modifier = Modifier.weight(1f, fill = false).coinFlightOrigin(coinFlight),
                isTapHintVisible = uiState.isTapHintVisible,
            )
            CounterActions(
                enabled = uiState.canModify,
                onSubtractClick = onSubtractClick,
                onResetClick = onResetClick,
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            NavigationButton(
                icon = R.drawable.ic_store,
                contentDescription = stringResource(R.string.store_title),
                onClick = onStoreClick,
                modifier = Modifier.weight(1f),
            )
            NavigationButton(
                icon = R.drawable.ic_inventory,
                contentDescription = stringResource(R.string.inventory_title),
                onClick = onInventoryClick,
                modifier = Modifier.weight(1f),
            )
        }
    }

    CoinFlights(state = coinFlight, modifier = Modifier.fillMaxSize())

    if (uiState.isResetDialogVisible) {
        ConfirmDialog(
            title = stringResource(R.string.counter_reset_title),
            message = stringResource(R.string.counter_reset_message),
            onConfirm = onResetConfirm,
            onDismiss = onResetDismiss,
        )
    }
}

@Composable
private fun CounterActions(enabled: Boolean, onSubtractClick: () -> Unit, onResetClick: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        AppButton(
            onClick = onSubtractClick,
            modifier = Modifier.size(width = 96.dp, height = 64.dp),
            enabled = enabled,
        ) {
            val description = stringResource(R.string.counter_subtract_description)
            Text(
                text = stringResource(R.string.counter_subtract),
                modifier = Modifier.clearAndSetSemantics { contentDescription = description },
                style = MaterialTheme.typography.headlineMedium,
            )
        }
        AppIconButton(
            icon = R.drawable.ic_reset,
            contentDescription = stringResource(R.string.counter_reset),
            onClick = onResetClick,
            modifier = Modifier.size(64.dp),
            enabled = enabled,
            iconSize = 28.dp,
        )
    }
}

@Composable
private fun NavigationButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppIconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier.height(72.dp),
        iconSize = 34.dp,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    )
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun CounterScreenPreview() {
    SushiCounterTheme(background = BackgroundSkin.WASABI.color) {
        Surface(color = MaterialTheme.colorScheme.background) {
            CounterScreen(
                uiState = CounterUiState(isLoading = false, count = 32, coins = 8, isNewRecord = true),
                onSushiClick = {},
                onVolumeChange = {},
                onSubtractClick = {},
                onResetClick = {},
                onResetConfirm = {},
                onResetDismiss = {},
                onCoinsClick = {},
                onHistoryClick = {},
                onStoreClick = {},
                onInventoryClick = {},
            )
        }
    }
}
