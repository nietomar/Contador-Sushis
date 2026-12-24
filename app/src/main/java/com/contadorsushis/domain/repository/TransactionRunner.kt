package com.contadorsushis.domain.repository

/**
 * Agrupa varias escrituras en una sola operación: o se guardan todas o ninguna.
 *
 * Permite que los casos de uso combinen repositorios sin saber que detrás hay una base de datos.
 */
interface TransactionRunner {
    suspend fun <T> run(block: suspend () -> T): T
}
