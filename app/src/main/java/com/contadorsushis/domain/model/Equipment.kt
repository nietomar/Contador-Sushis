package com.contadorsushis.domain.model

/** El fondo y el sushi que el usuario tiene en uso. */
data class Equipment(
    val background: BackgroundSkin = BackgroundSkin.WASABI,
    val sushi: SushiSkin = SushiSkin.SALMON,
) {
    fun isUsing(item: Cosmetic): Boolean = when (item) {
        is BackgroundSkin -> item == background
        is SushiSkin -> item == sushi
    }

    fun with(item: Cosmetic): Equipment = when (item) {
        is BackgroundSkin -> copy(background = item)
        is SushiSkin -> copy(sushi = item)
    }
}
