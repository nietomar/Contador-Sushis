package com.contadorsushis.ui.store

import com.contadorsushis.domain.model.Catalog

data class StoreUiState(
    val isLoading: Boolean = true,
    val coins: Int = 0,
    val catalog: Catalog = Catalog(),
)

sealed interface StoreEvent {
    data class NotEnoughCoins(val missing: Int) : StoreEvent
}
