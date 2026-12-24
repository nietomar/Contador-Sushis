package com.contadorsushis.ui.coins

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.contadorsushis.R
import com.contadorsushis.ui.component.ShopSection
import com.contadorsushis.ui.component.ShopTab

@Composable
fun CoinsRoot(
    onTabClick: (ShopTab) -> Unit,
    onBack: () -> Unit,
    viewModel: CoinsViewModel = hiltViewModel(),
) {
    val coins by viewModel.coins.collectAsStateWithLifecycle()
    coins?.let { CoinsScreen(coins = it, onTabClick = onTabClick, onBack = onBack) }
}

@Composable
fun CoinsScreen(coins: Int, onTabClick: (ShopTab) -> Unit, onBack: () -> Unit) {
    ShopSection(selectedTab = ShopTab.Coins, coins = coins, onTabClick = onTabClick, onBack = onBack) {
        Box(
            modifier = Modifier.fillMaxSize().padding(bottom = 96.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.coins_coming_soon),
                style = MaterialTheme.typography.headlineMedium,
            )
        }
    }
}
