package com.contadorsushis.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class HistoryRecordTest {
    @Test
    fun `el récord es la cuenta más alta`() {
        val records = listOf(record(1, 24, 2025), record(2, 31, 2024), record(3, 8, 2023))
        assertEquals(2L, records.best()?.id)
    }

    @Test
    fun `en un empate gana el más antiguo`() {
        val records = listOf(record(1, 31, 2025), record(2, 31, 2024))
        assertEquals(2L, records.best()?.id)
    }

    @Test
    fun `sin registros no hay récord`() = assertNull(emptyList<HistoryRecord>().best())

    private fun record(id: Long, count: Int, year: Int) = HistoryRecord(id, count, LocalDate.of(year, 1, 1))
}
