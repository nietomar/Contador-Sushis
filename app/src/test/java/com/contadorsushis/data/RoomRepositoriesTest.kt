package com.contadorsushis.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.contadorsushis.data.local.AppDatabase
import com.contadorsushis.data.local.entity.EquipmentEntity
import com.contadorsushis.data.repository.RoomCounterRepository
import com.contadorsushis.data.repository.RoomHistoryRepository
import com.contadorsushis.data.repository.RoomInventoryRepository
import com.contadorsushis.data.repository.RoomTransactionRunner
import com.contadorsushis.data.repository.RoomWalletRepository
import com.contadorsushis.domain.model.BackgroundSkin
import com.contadorsushis.domain.model.Counter
import com.contadorsushis.domain.model.Equipment
import com.contadorsushis.domain.model.SoundSkin
import com.contadorsushis.domain.model.SushiSkin
import com.contadorsushis.domain.usecase.IncrementCounterUseCase
import com.contadorsushis.fake.fixedClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

/** Comprueba los repositorios contra una base de datos Room de verdad, en memoria. */
@RunWith(RobolectricTestRunner::class)
class RoomRepositoriesTest {
    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun `el contador empieza en cero y emite cada cambio`() = runBlocking {
        val repository = RoomCounterRepository(database.counterDao())
        val saved = Counter(24, LocalDate.of(2025, 11, 7))

        repository.counter.test {
            assertEquals(Counter(), awaitItem())
            repository.saveCounter(saved)
            assertEquals(saved, awaitItem())
        }
    }

    @Test
    fun `el historial va del más reciente al más antiguo`() = runBlocking {
        val repository = RoomHistoryRepository(database.historyDao())
        repository.addRecord(24, LocalDate.of(2025, 11, 7))
        repository.addRecord(31, LocalDate.of(2024, 7, 6))
        repository.addRecord(12, LocalDate.of(2025, 11, 7))

        assertEquals(listOf(12, 24, 31), repository.records.first().map { it.count })

        repository.deleteRecord(repository.records.first().first().id)
        assertEquals(listOf(24, 31), repository.records.first().map { it.count })

        repository.clear()
        assertTrue(repository.records.first().isEmpty())
    }

    @Test
    fun `los artículos gratuitos vienen desbloqueados y las compras se suman`() = runBlocking {
        val repository = RoomInventoryRepository(database.inventoryDao())
        val free = setOf(BackgroundSkin.WASABI, BackgroundSkin.JENGIBRE, SushiSkin.SALMON, SushiSkin.PEPINO, SoundSkin.BURBUJA)
        assertEquals(free, repository.unlocked.first())

        repository.unlock(BackgroundSkin.YUZU)
        repository.unlock(BackgroundSkin.YUZU)
        assertEquals(free + BackgroundSkin.YUZU, repository.unlocked.first())
    }

    @Test
    fun `un artículo guardado que ya no existe se cambia por el de fábrica`() = runBlocking {
        database.inventoryDao().upsertEquipment(EquipmentEntity(backgroundId = "retirado", sushiId = "sushi_atun", soundId = "sound_gota"))

        assertEquals(
            Equipment(BackgroundSkin.WASABI, SushiSkin.ATUN, SoundSkin.GOTA),
            RoomInventoryRepository(database.inventoryDao()).equipment.first(),
        )
    }

    @Test
    fun `los toques simultáneos no se pierden`() = runBlocking {
        val counter = RoomCounterRepository(database.counterDao())
        val wallet = RoomWalletRepository(database.walletDao())
        val increment = IncrementCounterUseCase(counter, wallet, RoomTransactionRunner(database), fixedClock)

        withContext(Dispatchers.Default) { List(50) { launch { increment() } }.joinAll() }

        assertEquals(50, counter.getCounter().count)
        assertEquals(50, wallet.getCoins())
    }

    @Test
    fun `si algo falla en la transacción no se guarda nada`() = runBlocking {
        val wallet = RoomWalletRepository(database.walletDao())

        runCatching {
            RoomTransactionRunner(database).run {
                wallet.saveCoins(10)
                error("fallo a la mitad")
            }
        }

        assertEquals(0, wallet.getCoins())
    }
}
