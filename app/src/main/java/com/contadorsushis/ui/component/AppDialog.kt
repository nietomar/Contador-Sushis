package com.contadorsushis.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.contadorsushis.R

/**
 * Modal de la app. Siempre lleva un tache arriba a la derecha y también se cierra
 * tocando fuera o con el gesto de volver.
 */
@Composable
fun AppDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        // El sistema oscurece en negro; se desactiva para pintar el velo verdoso del diseño.
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setDimAmount(0f) }

        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    )
                    .clearAndSetSemantics { },
            )
            Surface(
                modifier = Modifier
                    .safeDrawingPadding()
                    .padding(24.dp)
                    .widthIn(max = 342.dp)
                    // Los toques sobre la tarjeta no deben llegar al velo.
                    .pointerInput(Unit) { },
                shape = RoundedCornerShape(32.dp),
            ) {
                Box {
                    Column(
                        Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(start = 24.dp, top = 26.dp, end = 24.dp, bottom = 24.dp),
                    ) {
                        Text(
                            text = title,
                            modifier = Modifier.padding(end = 48.dp).semantics { heading() },
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = message,
                            modifier = Modifier.padding(top = 5.dp, end = 44.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        content()
                    }
                    AppIconButton(
                        icon = R.drawable.ic_close,
                        contentDescription = stringResource(R.string.action_close),
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.TopEnd).padding(20.dp).size(44.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }
        }
    }
}

/** Modal de «¿Estás seguro…?» con Sí y No. En rojo cuando la acción no se puede deshacer. */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    AppDialog(title = title, message = message, onDismiss = onDismiss) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DialogButton(
                text = stringResource(R.string.action_yes),
                onClick = onConfirm,
                color = if (isDestructive) colors.error else colors.primary,
                contentColor = if (isDestructive) colors.onError else colors.onPrimary,
                modifier = Modifier.weight(1f),
            )
            DialogButton(
                text = stringResource(R.string.action_no),
                onClick = onDismiss,
                color = colors.surfaceVariant,
                contentColor = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DialogButton(
    text: String,
    onClick: () -> Unit,
    color: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    AppButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        color = color,
        contentColor = contentColor,
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}
