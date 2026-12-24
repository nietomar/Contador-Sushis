package com.contadorsushis.ui.store

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contadorsushis.domain.model.Cosmetic
import com.contadorsushis.domain.model.PurchaseResult
import com.contadorsushis.domain.model.SoundSkin
import com.contadorsushis.domain.repository.WalletRepository
import com.contadorsushis.domain.usecase.EquipCosmeticUseCase
import com.contadorsushis.domain.usecase.ObserveCatalogUseCase
import com.contadorsushis.domain.usecase.PlaySoundUseCase
import com.contadorsushis.domain.usecase.PurchaseCosmeticUseCase
import com.contadorsushis.ui.asUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoreViewModel @Inject constructor(
    observeCatalog: ObserveCatalogUseCase,
    walletRepository: WalletRepository,
    private val purchaseCosmetic: PurchaseCosmeticUseCase,
    private val equipCosmetic: EquipCosmeticUseCase,
    private val playSound: PlaySoundUseCase,
) : ViewModel() {
    private val _events = Channel<StoreEvent>(Channel.BUFFERED)
    val events: Flow<StoreEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<StoreUiState> =
        combine(observeCatalog(), walletRepository.coins) { catalog, coins ->
            StoreUiState(isLoading = false, coins = coins, catalog = catalog)
        }.asUiState(viewModelScope, initialValue = StoreUiState())

    /** El primer toque compra; con el artículo ya comprado, tocarlo lo pone en uso. */
    fun onItemClick(item: Cosmetic) {
        if (item is SoundSkin) onPreviewClick(item)
        viewModelScope.launch {
            when (val result = purchaseCosmetic(item)) {
                is PurchaseResult.NotEnoughCoins -> _events.send(StoreEvent.NotEnoughCoins(result.missing))
                // La compra se refleja sola: el catálogo y las monedas se están observando.
                PurchaseResult.Success -> Unit
                PurchaseResult.AlreadyUnlocked -> equipCosmetic(item)
            }
        }
    }

    fun onPreviewClick(sound: SoundSkin) {
        viewModelScope.launch { playSound(sound) }
    }
}
