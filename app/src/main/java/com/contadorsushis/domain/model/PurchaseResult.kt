package com.contadorsushis.domain.model

/** Resultado de una compra. Que falten monedas es un caso esperado, no una excepción. */
sealed interface PurchaseResult {
    data object Success : PurchaseResult
    data object AlreadyUnlocked : PurchaseResult
    data class NotEnoughCoins(val missing: Int) : PurchaseResult
}
