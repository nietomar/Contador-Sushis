package com.contadorsushis.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.contadorsushis.R
import com.contadorsushis.domain.model.HistoryRecord
import com.contadorsushis.ui.component.AppIconButton
import com.contadorsushis.ui.component.RecordBadge
import com.contadorsushis.ui.component.RecordBadgeSize
import com.contadorsushis.ui.component.SheetScaffold
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

internal fun LocalDate.toDisplayText(): String = format(DateFormat)

@Composable
fun HistoryRoot(onBack: () -> Unit, viewModel: HistoryViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnBack by rememberUpdatedState(onBack)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                HistoryEvent.RecordRestored -> currentOnBack()
            }
        }
    }
    if (uiState.isLoading) return

    HistoryScreen(
        uiState = uiState,
        onBack = onBack,
        onClearClick = viewModel::onClearClick,
        onOptionsClick = viewModel::onOptionsClick,
    )
    HistoryDialogs(
        dialog = uiState.dialog,
        onDismiss = viewModel::onDialogDismiss,
        onClearConfirm = viewModel::onClearConfirm,
        onRestoreClick = viewModel::onRestoreClick,
        onDeleteClick = viewModel::onDeleteClick,
        onDeleteConfirm = viewModel::onDeleteConfirm,
    )
}

@Composable
fun HistoryScreen(
    uiState: HistoryUiState,
    onBack: () -> Unit,
    onClearClick: () -> Unit,
    onOptionsClick: (HistoryRecord) -> Unit,
) {
    SheetScaffold(
        onBack = onBack,
        header = {
            Text(
                text = stringResource(R.string.history_title),
                modifier = Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
            )
            AppIconButton(
                icon = R.drawable.ic_trash,
                contentDescription = stringResource(R.string.history_clear),
                onClick = onClearClick,
                enabled = uiState.records.isNotEmpty(),
            )
        },
    ) {
        if (uiState.records.isEmpty()) {
            EmptyHistory()
        } else {
            RecordList(uiState.records, uiState.bestRecordId, onOptionsClick)
        }
    }
}

@Composable
private fun RecordList(
    records: List<HistoryRecord>,
    bestRecordId: Long?,
    onOptionsClick: (HistoryRecord) -> Unit,
) {
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 32.dp + navigationBar),
    ) {
        items(records, key = { it.id }) { record ->
            RecordRow(
                record = record,
                isBest = record.id == bestRecordId,
                onOptionsClick = { onOptionsClick(record) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun RecordRow(
    record: HistoryRecord,
    isBest: Boolean,
    onOptionsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy((-4).dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = record.count.toString(), style = MaterialTheme.typography.headlineLarge)
                    if (isBest) RecordBadge(RecordBadgeSize.Small)
                }
                Text(
                    text = record.achievedOn.toDisplayText(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            AppIconButton(
                icon = R.drawable.ic_more,
                contentDescription = stringResource(R.string.history_options, record.count),
                onClick = onOptionsClick,
                iconSize = 28.dp,
                color = Color.Transparent,
            )
        }
        HorizontalDivider(thickness = 2.dp)
    }
}

@Composable
private fun EmptyHistory() {
    Column(
        modifier = Modifier.fillMaxSize().padding(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.history_empty_title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.history_empty_message),
            modifier = Modifier.widthIn(max = 260.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}
