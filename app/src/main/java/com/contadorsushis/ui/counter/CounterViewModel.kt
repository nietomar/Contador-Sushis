package com.contadorsushis.ui.counter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contadorsushis.domain.repository.CounterRepository
import com.contadorsushis.domain.repository.InventoryRepository
import com.contadorsushis.domain.repository.SettingsRepository
import com.contadorsushis.domain.repository.WalletRepository
import com.contadorsushis.domain.usecase.DecrementCounterUseCase
import com.contadorsushis.domain.usecase.IncrementCounterUseCase
import com.contadorsushis.domain.usecase.ObserveIsNewRecordUseCase
import com.contadorsushis.domain.usecase.PlaySoundUseCase
import com.contadorsushis.domain.usecase.ResetCounterUseCase
import com.contadorsushis.ui.asUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CounterViewModel @Inject constructor(
    counterRepository: CounterRepository,
    walletRepository: WalletRepository,
    inventoryRepository: InventoryRepository,
    private val settingsRepository: SettingsRepository,
    observeIsNewRecord: ObserveIsNewRecordUseCase,
    private val incrementCounter: IncrementCounterUseCase,
    private val decrementCounter: DecrementCounterUseCase,
    private val resetCounter: ResetCounterUseCase,
    private val playSound: PlaySoundUseCase,
) : ViewModel() {
    private val isResetDialogVisible = MutableStateFlow(false)

    val uiState: StateFlow<CounterUiState> = combine(
        counterRepository.counter,
        walletRepository.coins,
        observeIsNewRecord(),
        inventoryRepository.equipment,
        settingsRepository.settings,
    ) { counter, coins, isNewRecord, equipment, settings ->
        CounterUiState(
            isLoading = false,
            count = counter.count,
            coins = coins,
            isNewRecord = isNewRecord,
            sushi = equipment.sushi,
            sound = equipment.sound,
            volume = settings.volume,
            isTapHintVisible = counter.isEmpty && !settings.isTapHintSeen,
        )
    }.combine(isResetDialogVisible) { state, isResetDialogVisible ->
        state.copy(isResetDialogVisible = isResetDialogVisible)
    }.asUiState(viewModelScope, initialValue = CounterUiState())

    fun onSushiClick() {
        // Por separado: el sonido no debe esperar a que se guarde el toque.
        viewModelScope.launch { playSound(uiState.value.sound) }
        viewModelScope.launch {
            incrementCounter()
            settingsRepository.markTapHintSeen()
        }
    }

    /** Al soltar la barra suena una muestra, para oír cómo quedó. */
    fun onVolumeChange(volume: Float) {
        viewModelScope.launch {
            settingsRepository.saveVolume(volume)
            playSound(uiState.value.sound)
        }
    }

    fun onSubtractClick() {
        viewModelScope.launch { decrementCounter() }
    }

    fun onResetClick() {
        isResetDialogVisible.value = true
    }

    fun onResetConfirm() {
        isResetDialogVisible.value = false
        viewModelScope.launch { resetCounter() }
    }

    fun onResetDismiss() {
        isResetDialogVisible.value = false
    }
}
