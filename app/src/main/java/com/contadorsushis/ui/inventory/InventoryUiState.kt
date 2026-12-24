package com.contadorsushis.ui.inventory

import com.contadorsushis.domain.model.Catalog

/** @property unlockedItems catálogo reducido a lo que el usuario ya tiene. */
data class InventoryUiState(
    val isLoading: Boolean = true,
    val coins: Int = 0,
    val unlockedItems: Catalog = Catalog(),
)
