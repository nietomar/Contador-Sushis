package com.contadorsushis.ui.history

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.contadorsushis.R
import com.contadorsushis.domain.model.HistoryRecord
import com.contadorsushis.ui.component.AppButton
import com.contadorsushis.ui.component.AppDialog
import com.contadorsushis.ui.component.ConfirmDialog

/** Muestra el modal que indique [dialog], o ninguno. */
@Composable
fun HistoryDialogs(
    dialog: HistoryDialog?,
    onDismiss: () -> Unit,
    onClearConfirm: () -> Unit,
    onRestoreClick: (HistoryRecord) -> Unit,
    onDeleteClick: (HistoryRecord) -> Unit,
    onDeleteConfirm: (HistoryRecord) -> Unit,
) {
    when (dialog) {
        null -> Unit
        HistoryDialog.ClearHistory -> ConfirmDialog(
            title = stringResource(R.string.history_clear_title),
            message = stringResource(R.string.history_clear_message),
            onConfirm = onClearConfirm,
            onDismiss = onDismiss,
            isDestructive = true,
        )
        is HistoryDialog.RecordOptions -> RecordOptionsDialog(
            record = dialog.record,
            onRestoreClick = { onRestoreClick(dialog.record) },
            onDeleteClick = { onDeleteClick(dialog.record) },
            onDismiss = onDismiss,
        )
        is HistoryDialog.DeleteRecord -> ConfirmDialog(
            title = stringResource(R.string.history_delete_title),
            message = stringResource(
                R.string.history_delete_message,
                dialog.record.sushiCountText(),
                dialog.record.achievedOn.toDisplayText(),
            ),
            onConfirm = { onDeleteConfirm(dialog.record) },
            onDismiss = onDismiss,
            isDestructive = true,
        )
    }
}

@Composable
private fun RecordOptionsDialog(
    record: HistoryRecord,
    onRestoreClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppDialog(
        title = record.sushiCountText(),
        message = record.achievedOn.toDisplayText(),
        onDismiss = onDismiss,
    ) {
        Column(
            modifier = Modifier.padding(top = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OptionButton(
                icon = R.drawable.ic_reset,
                text = stringResource(R.string.history_restore),
                contentColor = MaterialTheme.colorScheme.onSurface,
                onClick = onRestoreClick,
            )
            OptionButton(
                icon = R.drawable.ic_trash,
                text = stringResource(R.string.history_delete),
                contentColor = MaterialTheme.colorScheme.error,
                onClick = onDeleteClick,
            )
        }
    }
}

@Composable
private fun OptionButton(
    @DrawableRes icon: Int,
    text: String,
    contentColor: Color,
    onClick: () -> Unit,
) {
    AppButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = contentColor,
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun HistoryRecord.sushiCountText(): String =
    pluralStringResource(R.plurals.history_sushi_count, count, count)
