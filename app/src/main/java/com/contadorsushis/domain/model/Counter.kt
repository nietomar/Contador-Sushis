package com.contadorsushis.domain.model

import java.time.LocalDate

/**
 * La cuenta actual de sushis.
 *
 * @property reachedOn día en que se llegó a [count]; `null` mientras el contador nunca se ha usado.
 */
data class Counter(
    val count: Int = 0,
    val reachedOn: LocalDate? = null,
) {
    init {
        require(count >= 0) { "El contador no puede ser negativo: $count" }
    }

    val isEmpty: Boolean get() = count == 0
}
