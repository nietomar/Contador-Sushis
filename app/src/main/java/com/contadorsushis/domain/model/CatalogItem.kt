package com.contadorsushis.domain.model

/** Un artículo del catálogo junto con su situación para este usuario. */
data class CatalogItem<out T : Cosmetic>(
    val cosmetic: T,
    val isUnlocked: Boolean,
    val isInUse: Boolean,
)

/** Catálogo completo. La tienda lo muestra entero; el inventario, solo lo desbloqueado. */
data class Catalog(
    val backgrounds: List<CatalogItem<BackgroundSkin>> = emptyList(),
    val sushis: List<CatalogItem<SushiSkin>> = emptyList(),
    val sounds: List<CatalogItem<SoundSkin>> = emptyList(),
) {
    fun onlyUnlocked(): Catalog = Catalog(
        backgrounds = backgrounds.filter { it.isUnlocked },
        sushis = sushis.filter { it.isUnlocked },
        sounds = sounds.filter { it.isUnlocked },
    )
}
