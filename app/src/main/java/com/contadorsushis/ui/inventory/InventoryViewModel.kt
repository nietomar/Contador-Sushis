package com.contadorsushis.ui.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contadorsushis.domain.model.Cosmetic
import com.contadorsushis.domain.model.SoundSkin
import com.contadorsushis.domain.repository.WalletRepository
import com.contadorsushis.domain.usecase.EquipCosmeticUseCase
import com.contadorsushis.domain.usecase.ObserveCatalogUseCase
import com.contadorsushis.domain.usecase.PlaySoundUseCase
import com.contadorsushis.ui.asUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InventoryViewModel @Inject constructor(
    observeCatalog: ObserveCatalogUseCase,
    walletRepository: WalletRepository,
    private val equipCosmetic: EquipCosmeticUseCase,
    private val playSound: PlaySoundUseCase,
) : ViewModel() {
    val uiState: StateFlow<InventoryUiState> =
        combine(observeCatalog(), walletRepository.coins) { catalog, coins ->
            InventoryUiState(isLoading = false, coins = coins, unlockedItems = catalog.onlyUnlocked())
        }.asUiState(viewModelScope, initialValue = InventoryUiState())

    fun onItemClick(item: Cosmetic) {
        viewModelScope.launch { equipCosmetic(item) }
        if (item is SoundSkin) onPreviewClick(item)
    }

    fun onPreviewClick(sound: SoundSkin) {
        viewModelScope.launch { playSound(sound) }
    }
}
