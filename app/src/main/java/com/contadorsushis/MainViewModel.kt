package com.contadorsushis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contadorsushis.domain.model.BackgroundSkin
import com.contadorsushis.domain.repository.InventoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Estado que afecta a toda la app: el color de fondo en uso. `null` mientras se lee. */
@HiltViewModel
class MainViewModel @Inject constructor(
    inventoryRepository: InventoryRepository,
) : ViewModel() {
    val background: StateFlow<BackgroundSkin?> = inventoryRepository.equipment
        .map { it.background }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)
}
