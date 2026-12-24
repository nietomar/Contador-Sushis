package com.contadorsushis.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.contadorsushis.R

enum class RecordBadgeSize(
    @param:DrawableRes internal val background: Int,
    internal val bounds: DpSize,
    internal val star: DpSize,
    internal val fontSize: Dp,
) {
    Large(R.drawable.bg_record_large, DpSize(176.dp, 76.dp), DpSize(174.dp, 73.dp), 26.dp),
    Small(R.drawable.bg_record_small, DpSize(104.dp, 44.dp), DpSize(102.dp, 42.dp), 14.dp),
}

/** Estrella roja de «RÉCORD». [scale] la ajusta cuando el plato se encoge en pantallas chicas. */
@Composable
fun RecordBadge(size: RecordBadgeSize, modifier: Modifier = Modifier, scale: Float = 1f) {
    Box(modifier = modifier.size(size.bounds * scale), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(size.background),
            contentDescription = null,
            modifier = Modifier.size(size.star * scale),
        )
        // El texto va en dp: si creciera con la letra del sistema se saldría de la estrella.
        val fontSize = with(LocalDensity.current) { (size.fontSize * scale).toSp() }
        Text(
            text = stringResource(R.string.record_badge),
            color = MaterialTheme.colorScheme.onError,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = fontSize, lineHeight = fontSize),
            maxLines = 1,
            softWrap = false,
        )
    }
}
