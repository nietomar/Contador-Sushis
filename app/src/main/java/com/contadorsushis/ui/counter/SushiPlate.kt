package com.contadorsushis.ui.counter

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.contadorsushis.R
import com.contadorsushis.domain.model.SushiSkin
import com.contadorsushis.ui.component.RecordBadge
import com.contadorsushis.ui.component.RecordBadgeSize
import com.contadorsushis.ui.model.drawable

/** Lado del plato en el Figma. Las demás medidas de este archivo son relativas a él. */
private val PlateSize = 344.dp

/** Con más cifras que estas, el número se encoge para no salirse del sushi. */
private const val MAX_FULL_SIZE_DIGITS = 3

/** El sushi central: cada toque suma uno. Se encoge si la pantalla es más chica que el diseño. */
@Composable
fun SushiPlate(
    count: Int,
    sushi: SushiSkin,
    isNewRecord: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isTapHintVisible: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(if (isPressed) 0.95f else 1f, label = "pressScale")

    BoxWithConstraints(
        modifier = modifier
            .sizeIn(maxWidth = PlateSize, maxHeight = PlateSize)
            .aspectRatio(1f),
    ) {
        val scale = maxWidth / PlateSize

        Box(
            modifier = Modifier
                .size(maxWidth)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClickLabel = stringResource(R.string.counter_add),
                    role = Role.Button,
                    onClick = onClick,
                ),
        ) {
            Image(
                painter = painterResource(sushi.drawable),
                contentDescription = null,
                modifier = Modifier
                    .offset(x = 32.dp * scale, y = 24.dp * scale)
                    .size(width = 280.dp * scale, height = 304.dp * scale)
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    },
            )
            val digits = count.toString()
            val shrink = (MAX_FULL_SIZE_DIGITS.toFloat() / digits.length).coerceAtMost(1f)
            // En dp y no en sp: el número debe caber en el sushi con cualquier tamaño de letra.
            val fontSize = with(LocalDensity.current) { (88.dp * scale * shrink).toSp() }
            Text(
                text = digits,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-10).dp * scale),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = fontSize, lineHeight = fontSize),
                maxLines = 1,
                softWrap = false,
            )
        }
        if (isNewRecord) {
            RecordBadge(
                size = RecordBadgeSize.Large,
                scale = scale,
                modifier = Modifier.offset(x = 84.dp * scale, y = 286.dp * scale),
            )
        }
        if (isTapHintVisible) TapHint(modifier = Modifier.matchParentSize(), scale = scale)
    }
}
