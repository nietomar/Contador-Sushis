package com.contadorsushis.data.mapper

import com.contadorsushis.data.local.entity.EquipmentEntity
import com.contadorsushis.domain.model.BackgroundSkin
import com.contadorsushis.domain.model.Equipment
import com.contadorsushis.domain.model.SoundSkin
import com.contadorsushis.domain.model.SushiSkin

/** Si un id guardado ya no existe en el catálogo, se usa el artículo por defecto. */
fun EquipmentEntity?.toDomain(): Equipment {
    val default = Equipment()
    if (this == null) return default
    return Equipment(
        background = BackgroundSkin.entries.find { it.id == backgroundId } ?: default.background,
        sushi = SushiSkin.entries.find { it.id == sushiId } ?: default.sushi,
        sound = SoundSkin.entries.find { it.id == soundId } ?: default.sound,
    )
}

fun Equipment.toEntity(): EquipmentEntity =
    EquipmentEntity(backgroundId = background.id, sushiId = sushi.id, soundId = sound.id)
