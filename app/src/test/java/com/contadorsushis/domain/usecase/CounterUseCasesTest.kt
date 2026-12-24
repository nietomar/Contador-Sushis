package com.contadorsushis.domain.usecase

import com.contadorsushis.domain.model.Counter
import com.contadorsushis.domain.model.HistoryRecord
import com.contadorsushis.fake.FakeCounterRepository
import com.contadorsushis.fake.FakeHistoryRepository
import com.contadorsushis.fake.FakeWalletRepository
import com.contadorsushis.fake.ImmediateTransactionRunner
import com.contadorsushis.fake.TODAY
import com.contadorsushis.fake.fixedClock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CounterUseCasesTest {
    private val oldDate = LocalDate.of(2024, 7, 6)

    @Test
    fun `sumar aumenta el contador y da una moneda`() = runTest {
        val counter = FakeCounterRepository()
        val wallet = FakeWalletRepository(7)
        val increment = IncrementCounterUseCase(counter, wallet, ImmediateTransactionRunner, fixedClock)

        repeat(3) { increment() }

        assertEquals(Counter(3, TODAY), counter.getCounter())
        assertEquals(10, wallet.getCoins())
    }

    @Test
    fun `restar baja el contador y quita una moneda`() = runTest {
        val counter = FakeCounterRepository(Counter(3, oldDate))
        val wallet = FakeWalletRepository(10)

        DecrementCounterUseCase(counter, wallet, ImmediateTransactionRunner, fixedClock)()

        assertEquals(2, counter.getCounter().count)
        assertEquals(9, wallet.getCoins())
    }

    @Test
    fun `restar en cero no cambia nada`() = runTest {
        val counter = FakeCounterRepository()
        val wallet = FakeWalletRepository(7)

        DecrementCounterUseCase(counter, wallet, ImmediateTransactionRunner, fixedClock)()

        assertEquals(0, counter.getCounter().count)
        assertEquals(7, wallet.getCoins())
    }

    @Test
    fun `las monedas ya gastadas no bajan de cero al restar`() = runTest {
        val counter = FakeCounterRepository(Counter(5, oldDate))
        val wallet = FakeWalletRepository(0)

        DecrementCounterUseCase(counter, wallet, ImmediateTransactionRunner, fixedClock)()

        assertEquals(4, counter.getCounter().count)
        assertEquals(0, wallet.getCoins())
    }

    @Test
    fun `reiniciar guarda la cuenta con el día en que se alcanzó`() = runTest {
        val counter = FakeCounterRepository(Counter(31, oldDate))
        val history = FakeHistoryRepository()

        ResetCounterUseCase(counter, history, ImmediateTransactionRunner, fixedClock)()

        assertEquals(0, counter.getCounter().count)
        assertEquals(listOf(HistoryRecord(1, 31, oldDate)), history.records.value)
    }

    @Test
    fun `reiniciar en cero no crea un registro`() = runTest {
        val history = FakeHistoryRepository()

        ResetCounterUseCase(FakeCounterRepository(), history, ImmediateTransactionRunner, fixedClock)()

        assertTrue(history.records.value.isEmpty())
    }

    @Test
    fun `restaurar recupera la cuenta y conserva el registro`() = runTest {
        val record = HistoryRecord(1, 24, oldDate)
        val counter = FakeCounterRepository(Counter(3, TODAY))
        val history = FakeHistoryRepository(record)

        RestoreRecordUseCase(counter, history, ImmediateTransactionRunner)(record.id)

        assertEquals(Counter(24, oldDate), counter.getCounter())
        assertEquals(listOf(record), history.records.value)
    }

    @Test
    fun `hay récord nuevo solo al superar el anterior`() = runTest {
        val history = FakeHistoryRepository(HistoryRecord(1, 31, oldDate), HistoryRecord(2, 24, TODAY))
        suspend fun isNewRecordAt(count: Int) =
            ObserveIsNewRecordUseCase(FakeCounterRepository(Counter(count, TODAY)), history)().first()

        assertFalse(isNewRecordAt(25))
        assertFalse(isNewRecordAt(31))
        assertTrue(isNewRecordAt(32))
    }

    @Test
    fun `sin historial no hay récord que superar`() = runTest {
        val counter = FakeCounterRepository(Counter(5, TODAY))

        assertFalse(ObserveIsNewRecordUseCase(counter, FakeHistoryRepository())().first())
    }
}
