package com.contadorsushis.ui.counter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contadorsushis.domain.repository.CounterRepository
import com.contadorsushis.domain.repository.InventoryRepository
import com.contadorsushis.domain.repository.WalletRepository
import com.contadorsushis.domain.usecase.DecrementCounterUseCase
import com.contadorsushis.domain.usecase.IncrementCounterUseCase
import com.contadorsushis.domain.usecase.ObserveIsNewRecordUseCase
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
    observeIsNewRecord: ObserveIsNewRecordUseCase,
    private val incrementCounter: IncrementCounterUseCase,
    private val decrementCounter: DecrementCounterUseCase,
    private val resetCounter: ResetCounterUseCase,
) : ViewModel() {
    private val isResetDialogVisible = MutableStateFlow(false)

    val uiState: StateFlow<CounterUiState> = combine(
        counterRepository.counter,
        walletRepository.coins,
        observeIsNewRecord(),
        inventoryRepository.equipment,
        isResetDialogVisible,
    ) { counter, coins, isNewRecord, equipment, isResetDialogVisible ->
        CounterUiState(
            isLoading = false,
            count = counter.count,
            coins = coins,
            isNewRecord = isNewRecord,
            sushi = equipment.sushi,
            isResetDialogVisible = isResetDialogVisible,
        )
    }.asUiState(viewModelScope, initialValue = CounterUiState())

    fun onSushiClick() {
        viewModelScope.launch { incrementCounter() }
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
