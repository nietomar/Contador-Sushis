package com.contadorsushis.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.contadorsushis.domain.model.BackgroundSkin
import com.contadorsushis.domain.model.Catalog
import com.contadorsushis.domain.model.CatalogItem
import com.contadorsushis.domain.model.Equipment
import com.contadorsushis.domain.model.HistoryRecord
import com.contadorsushis.domain.model.SoundSkin
import com.contadorsushis.domain.model.SushiSkin
import com.contadorsushis.ui.coins.CoinsScreen
import com.contadorsushis.ui.counter.CounterScreen
import com.contadorsushis.ui.counter.CounterUiState
import com.contadorsushis.ui.history.HistoryDialog
import com.contadorsushis.ui.history.HistoryDialogs
import com.contadorsushis.ui.history.HistoryScreen
import com.contadorsushis.ui.history.HistoryUiState
import com.contadorsushis.ui.inventory.InventoryScreen
import com.contadorsushis.ui.inventory.InventoryUiState
import com.contadorsushis.ui.model.color
import com.contadorsushis.ui.store.StoreScreen
import com.contadorsushis.ui.store.StoreUiState
import com.contadorsushis.ui.theme.SushiCounterTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/**
 * Captura cada pantalla del Figma. `recordRoborazziDebug` guarda las imágenes de referencia y
 * `verifyRoborazziDebug` falla si algo cambió de aspecto.
 */
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(RobolectricTestRunner::class)
class ScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val equipment = Equipment()
    private val catalog = Catalog(
        backgrounds = BackgroundSkin.entries.map { CatalogItem(it, it.isFree, equipment.isUsing(it)) },
        sushis = SushiSkin.entries.map { CatalogItem(it, it.isFree, equipment.isUsing(it)) },
        sounds = SoundSkin.entries.map { CatalogItem(it, it.isFree || it == SoundSkin.GOTA, equipment.isUsing(it)) },
    )
    private val record24 = HistoryRecord(2, 24, LocalDate.of(2025, 11, 7))
    private val record31 = HistoryRecord(1, 31, LocalDate.of(2024, 7, 6))
    private val history = HistoryUiState(false, listOf(record24, record31), bestRecordId = record31.id)

    @Test
    fun contador_en_0() = capture("contador_en_0") { Counter(CounterUiState(false, count = 0, coins = 7)) }

    @Test
    fun contador_primera_vez() = capture("contador_primera_vez") {
        Counter(CounterUiState(false, isTapHintVisible = true))
    }

    @Test
    fun contador_volumen() = capture(
        name = "contador_volumen",
        prepare = { compose.onNodeWithContentDescription("Ajustar volumen").performClick() },
    ) { Counter(CounterUiState(false, count = 3, coins = 10)) }

    @Test
    fun contador_en_silencio() = capture("contador_en_silencio") {
        Counter(CounterUiState(false, count = 3, coins = 10, volume = 0f))
    }

    @Test
    fun contador_moneda_en_vuelo() {
        var coins by mutableIntStateOf(7)
        capture(
            name = "contador_moneda_en_vuelo",
            prepare = {
                compose.mainClock.autoAdvance = false
                coins = 8
                Snapshot.sendApplyNotifications()
                compose.mainClock.advanceTimeBy(330)
            },
        ) { Counter(CounterUiState(false, count = 4, coins = coins)) }
    }

    @Test
    fun contador_con_record() = capture("contador_con_record") {
        Counter(CounterUiState(false, count = 32, coins = 8, isNewRecord = true))
    }

    @Test
    fun contador_con_otro_fondo_y_sushi() = capture("contador_jengibre_pepino", BackgroundSkin.JENGIBRE) {
        Counter(CounterUiState(false, count = 0, coins = 7, sushi = SushiSkin.PEPINO))
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun contador_en_pantalla_chica() = capture("contador_pantalla_chica") {
        Counter(CounterUiState(false, count = 12345, coins = 12345, isNewRecord = true))
    }

    @Test
    fun modal_reiniciar() = capture("modal_reiniciar") {
        Counter(CounterUiState(false, count = 3, coins = 10, isResetDialogVisible = true))
    }

    @Test
    @Config(qualifiers = "w390dp-h1360dp-xhdpi")
    fun tienda() = capture("tienda") {
        StoreScreen(StoreUiState(false, 7, catalog), SnackbarHostState(), {}, {}, {}, {})
    }

    @Test
    @Config(qualifiers = "w390dp-h900dp-xhdpi")
    fun inventario() = capture("inventario") {
        InventoryScreen(InventoryUiState(false, 7, catalog.onlyUnlocked()), {}, {}, {}, {})
    }

    @Test
    fun monedas() = capture("monedas") { CoinsScreen(7, {}, {}) }

    @Test
    fun historial() = capture("historial") { History(history) }

    @Test
    fun historial_vacio() = capture("historial_vacio") { History(HistoryUiState(isLoading = false)) }

    @Test
    fun modal_eliminar_historial() = capture("modal_eliminar_historial") {
        History(history.copy(dialog = HistoryDialog.ClearHistory))
    }

    @Test
    fun modal_opciones() = capture("modal_opciones") {
        History(history.copy(dialog = HistoryDialog.RecordOptions(record24)))
    }

    @Test
    fun modal_eliminar_registro() = capture("modal_eliminar_registro") {
        History(history.copy(dialog = HistoryDialog.DeleteRecord(record24)))
    }

    @Composable
    private fun Counter(state: CounterUiState) = CounterScreen(state, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})

    @Composable
    private fun History(state: HistoryUiState) {
        HistoryScreen(state, {}, {}, {})
        HistoryDialogs(state.dialog, {}, {}, {}, {}, {})
    }

    private fun capture(
        name: String,
        background: BackgroundSkin = BackgroundSkin.WASABI,
        prepare: () -> Unit = {},
        content: @Composable () -> Unit,
    ) {
        compose.setContent {
            SushiCounterTheme(background = background.color) {
                Surface(color = MaterialTheme.colorScheme.background, content = content)
            }
        }
        compose.waitForIdle()
        prepare()
        compose.waitForIdle()
        captureScreenRoboImage("src/test/screenshots/$name.png")
    }
}
