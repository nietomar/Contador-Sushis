package com.contadorsushis.domain.model

/** El fondo, el sushi y el sonido que el usuario tiene en uso. */
data class Equipment(
    val background: BackgroundSkin = BackgroundSkin.WASABI,
    val sushi: SushiSkin = SushiSkin.SALMON,
    val sound: SoundSkin = SoundSkin.BURBUJA,
) {
    fun isUsing(item: Cosmetic): Boolean = when (item) {
        is BackgroundSkin -> item == background
        is SushiSkin -> item == sushi
        is SoundSkin -> item == sound
    }

    fun with(item: Cosmetic): Equipment = when (item) {
        is BackgroundSkin -> copy(background = item)
        is SushiSkin -> copy(sushi = item)
        is SoundSkin -> copy(sound = item)
    }
}
