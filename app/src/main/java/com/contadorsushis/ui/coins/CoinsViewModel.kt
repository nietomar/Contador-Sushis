package com.contadorsushis.ui.coins

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contadorsushis.domain.repository.WalletRepository
import com.contadorsushis.ui.asUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/** Por ahora la pantalla solo necesita el saldo. `null` mientras se lee. */
@HiltViewModel
class CoinsViewModel @Inject constructor(walletRepository: WalletRepository) : ViewModel() {
    val coins: StateFlow<Int?> = walletRepository.coins.asUiState(viewModelScope, initialValue = null)
}
