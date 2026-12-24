package com.contadorsushis.domain.usecase

import com.contadorsushis.domain.model.BackgroundSkin
import com.contadorsushis.domain.model.Equipment
import com.contadorsushis.domain.model.PurchaseResult
import com.contadorsushis.domain.model.SoundSkin
import com.contadorsushis.domain.model.SushiSkin
import com.contadorsushis.fake.FakeInventoryRepository
import com.contadorsushis.fake.FakeWalletRepository
import com.contadorsushis.fake.ImmediateTransactionRunner
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CosmeticUseCasesTest {
    @Test
    fun `comprar cobra el precio y desbloquea`() = runTest {
        val inventory = FakeInventoryRepository()
        val wallet = FakeWalletRepository(BackgroundSkin.YUZU.price + 2)

        val result = PurchaseCosmeticUseCase(inventory, wallet, ImmediateTransactionRunner)(BackgroundSkin.YUZU)

        assertEquals(PurchaseResult.Success, result)
        assertEquals(2, wallet.getCoins())
        assertTrue(inventory.isUnlocked(BackgroundSkin.YUZU))
    }

    @Test
    fun `se puede comprar con las monedas exactas`() = runTest {
        val wallet = FakeWalletRepository(BackgroundSkin.YUZU.price)

        PurchaseCosmeticUseCase(FakeInventoryRepository(), wallet, ImmediateTransactionRunner)(BackgroundSkin.YUZU)

        assertEquals(0, wallet.getCoins())
    }

    @Test
    fun `sin monedas suficientes no compra y dice cuánto falta`() = runTest {
        val inventory = FakeInventoryRepository()
        val wallet = FakeWalletRepository(SushiSkin.TAMAGO.price - 3)

        val result = PurchaseCosmeticUseCase(inventory, wallet, ImmediateTransactionRunner)(SushiSkin.TAMAGO)

        assertEquals(PurchaseResult.NotEnoughCoins(missing = 3), result)
        assertEquals(SushiSkin.TAMAGO.price - 3, wallet.getCoins())
        assertFalse(inventory.isUnlocked(SushiSkin.TAMAGO))
    }

    @Test
    fun `no se cobra dos veces el mismo artículo`() = runTest {
        val wallet = FakeWalletRepository(500)
        val inventory = FakeInventoryRepository(SushiSkin.TAMAGO)

        val result = PurchaseCosmeticUseCase(inventory, wallet, ImmediateTransactionRunner)(SushiSkin.TAMAGO)

        assertEquals(PurchaseResult.AlreadyUnlocked, result)
        assertEquals(500, wallet.getCoins())
    }

    @Test
    fun `solo se usa lo desbloqueado`() = runTest {
        val inventory = FakeInventoryRepository(BackgroundSkin.YUZU, SoundSkin.GOTA)
        val equip = EquipCosmeticUseCase(inventory, ImmediateTransactionRunner)

        equip(BackgroundSkin.YUZU)
        equip(SoundSkin.GOTA)
        equip(SushiSkin.IKURA)

        assertEquals(Equipment(BackgroundSkin.YUZU, SushiSkin.SALMON, SoundSkin.GOTA), inventory.getEquipment())
    }

    @Test
    fun `el inventario solo contiene lo desbloqueado`() = runTest {
        val catalog = ObserveCatalogUseCase(FakeInventoryRepository(SushiSkin.ATUN))().first()

        assertEquals(BackgroundSkin.entries, catalog.backgrounds.map { it.cosmetic })
        assertEquals(
            listOf(SushiSkin.SALMON, SushiSkin.PEPINO, SushiSkin.ATUN),
            catalog.onlyUnlocked().sushis.map { it.cosmetic },
        )
        assertEquals(listOf(SoundSkin.BURBUJA), catalog.onlyUnlocked().sounds.map { it.cosmetic })
    }
}
