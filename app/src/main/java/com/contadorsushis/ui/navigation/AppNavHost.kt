package com.contadorsushis.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.contadorsushis.ui.coins.CoinsRoot
import com.contadorsushis.ui.component.ShopTab
import com.contadorsushis.ui.counter.CounterRoot
import com.contadorsushis.ui.history.HistoryRoot
import com.contadorsushis.ui.inventory.InventoryRoot
import com.contadorsushis.ui.store.StoreRoot

/** Mapa de la app. Las pantallas no conocen el `NavController`: solo reciben funciones. */
@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val onBack: () -> Unit = { navController.backToCounter() }
    val onTabClick: (ShopTab) -> Unit = { navController.openFromCounter(it.route) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        NavHost(navController = navController, startDestination = CounterRoute) {
            composable<CounterRoute> {
                CounterRoot(
                    onCoinsClick = { navController.openFromCounter(CoinsRoute) },
                    onHistoryClick = { navController.openFromCounter(HistoryRoute) },
                    onStoreClick = { navController.openFromCounter(StoreRoute) },
                    onInventoryClick = { navController.openFromCounter(InventoryRoute) },
                )
            }
            composable<HistoryRoute> { HistoryRoot(onBack = onBack) }
            composable<StoreRoute> { StoreRoot(onTabClick = onTabClick, onBack = onBack) }
            composable<InventoryRoute> { InventoryRoot(onTabClick = onTabClick, onBack = onBack) }
            composable<CoinsRoute> { CoinsRoot(onTabClick = onTabClick, onBack = onBack) }
        }
    }
}

private val ShopTab.route: Any
    get() = when (this) {
        ShopTab.Store -> StoreRoute
        ShopTab.Inventory -> InventoryRoute
        ShopTab.Coins -> CoinsRoute
    }

/** Abre un destino justo encima del contador, para que las pestañas no se acumulen al volver. */
private fun NavController.openFromCounter(route: Any) {
    navigate(route) {
        popUpTo<CounterRoute>()
        launchSingleTop = true
    }
}

/** A diferencia de `popBackStack()`, tocar dos veces seguidas no cierra también el contador. */
private fun NavController.backToCounter() {
    popBackStack<CounterRoute>(inclusive = false)
}
