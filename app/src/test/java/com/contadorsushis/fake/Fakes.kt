package com.contadorsushis.fake

import com.contadorsushis.domain.audio.SoundPlayer
import com.contadorsushis.domain.model.Cosmetic
import com.contadorsushis.domain.model.Counter
import com.contadorsushis.domain.model.Equipment
import com.contadorsushis.domain.model.HistoryRecord
import com.contadorsushis.domain.model.Settings
import com.contadorsushis.domain.model.SoundSkin
import com.contadorsushis.domain.repository.CounterRepository
import com.contadorsushis.domain.repository.HistoryRepository
import com.contadorsushis.domain.repository.InventoryRepository
import com.contadorsushis.domain.repository.SettingsRepository
import com.contadorsushis.domain.repository.TransactionRunner
import com.contadorsushis.domain.repository.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset

// Dobles en memoria. Los casos de uso dependen de interfaces, así que se prueban sin Android.

val TODAY: LocalDate = LocalDate.of(2025, 11, 7)
val fixedClock: Clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC)

class FakeCounterRepository(initial: Counter = Counter()) : CounterRepository {
    override val counter = MutableStateFlow(initial)
    override suspend fun getCounter() = counter.value
    override suspend fun saveCounter(counter: Counter) {
        this.counter.value = counter
    }
}

class FakeWalletRepository(initial: Int = 0) : WalletRepository {
    override val coins = MutableStateFlow(initial)
    override suspend fun getCoins() = coins.value
    override suspend fun saveCoins(coins: Int) {
        this.coins.value = coins
    }
}

class FakeHistoryRepository(vararg initial: HistoryRecord) : HistoryRepository {
    override val records = MutableStateFlow(initial.toList())
    override suspend fun getRecord(id: Long) = records.value.find { it.id == id }
    override suspend fun addRecord(count: Int, achievedOn: LocalDate) = records.update {
        listOf(HistoryRecord(id = (it.maxOfOrNull(HistoryRecord::id) ?: 0) + 1, count, achievedOn)) + it
    }
    override suspend fun deleteRecord(id: Long) = records.update { list -> list.filterNot { it.id == id } }
    override suspend fun clear() = records.update { emptyList() }
}

class FakeInventoryRepository(vararg purchased: Cosmetic) : InventoryRepository {
    private val purchased = MutableStateFlow(purchased.toSet())
    override val unlocked = this.purchased.map { it + Cosmetic.all.filter(Cosmetic::isFree) }
    override val equipment = MutableStateFlow(Equipment())
    override suspend fun isUnlocked(item: Cosmetic) = item.isFree || item in purchased.value
    override suspend fun unlock(item: Cosmetic) = purchased.update { it + item }
    override suspend fun getEquipment() = equipment.value
    override suspend fun saveEquipment(equipment: Equipment) {
        this.equipment.value = equipment
    }
}

class FakeSettingsRepository(initial: Settings = Settings()) : SettingsRepository {
    override val settings = MutableStateFlow(initial)
    override suspend fun saveVolume(volume: Float) = settings.update { it.copy(volume = volume) }
    override suspend fun markTapHintSeen() = settings.update { it.copy(isTapHintSeen = true) }
}

/** Anota lo que se le pide reproducir. */
class FakeSoundPlayer : SoundPlayer {
    val played = mutableListOf<Pair<SoundSkin, Float>>()
    override fun play(sound: SoundSkin, volume: Float) {
        played += sound to volume
    }
}

object ImmediateTransactionRunner : TransactionRunner {
    override suspend fun <T> run(block: suspend () -> T): T = block()
}
