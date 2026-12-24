package com.contadorsushis.ui.navigation

import kotlinx.serialization.Serializable

// Un objeto por destino. El compilador revisa las rutas, así que no hay cadenas que escribir mal.

@Serializable
data object CounterRoute

@Serializable
data object HistoryRoute

@Serializable
data object StoreRoute

@Serializable
data object InventoryRoute

@Serializable
data object CoinsRoute
