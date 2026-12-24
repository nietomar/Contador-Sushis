package com.contadorsushis.ui.counter

import com.contadorsushis.domain.model.Settings
import com.contadorsushis.domain.model.SoundSkin
import com.contadorsushis.domain.model.SushiSkin

data class CounterUiState(
    val isLoading: Boolean = true,
    val count: Int = 0,
    val coins: Int = 0,
    val isNewRecord: Boolean = false,
    val sushi: SushiSkin = SushiSkin.SALMON,
    val sound: SoundSkin = SoundSkin.BURBUJA,
    val volume: Float = Settings().volume,
    val isTapHintVisible: Boolean = false,
    val isResetDialogVisible: Boolean = false,
) {
    /** Con el contador en 0 no hay nada que restar ni reiniciar. */
    val canModify: Boolean get() = count > 0
}
