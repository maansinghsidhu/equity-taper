package com.northfield.equitytaper.ui.panes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.equitytaper.R
import com.northfield.equitytaper.domain.model.AmortizationRow
import com.northfield.equitytaper.domain.model.AmortizationSummary
import com.northfield.equitytaper.ui.theme.TabularTelemetryStyle
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleLedgerPane(
    summary: AmortizationSummary,
    inspectedMonth: Int,
    isPro: Boolean,
    onSelectMonth: (Int) -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currency = remember {
        NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }
    }
    val listState = rememberLazyListState()

    LaunchedEffect(inspectedMonth, summary.rows.size) {
        if (summary.rows.isNotEmpty()) {
            val targetIdx = (inspectedMonth - 1).coerceIn(0, summary.rows.lastIndex)
            val visible = listState.layoutInfo.visibleItemsInfo.any { it.index == targetIdx }
            if (!visible) {
                listState.animateScrollToItem(targetIdx)
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onExportCsv,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("button_export_csv"),
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_export_csv))
            }
            Button(
                onClick = onExportPdf,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("button_export_pdf"),
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                val labelRes = if (isPro) R.string.action_branded_pdf else R.string.action_branded_pdf_pro
                Text(stringResource(labelRes))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                LedgerHeaderRow()
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(items = summary.rows, key = { it.monthIndex }) { row ->
                        LedgerDataRow(
                            row = row,
                            isSelected = row.monthIndex == inspectedMonth,
                            currency = currency,
                            onClick = { onSelectMonth(row.monthIndex) },
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerHeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.ledger_col_month),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            modifier = Modifier.weight(0.55f),
        )
        Text(
            text = stringResource(R.string.ledger_col_principal),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            modifier = Modifier.weight(1.1f),
        )
        Text(
            text = stringResource(R.string.ledger_col_interest),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            modifier = Modifier.weight(1.0f),
        )
        Text(
            text = stringResource(R.string.ledger_col_balance),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            modifier = Modifier.weight(1.35f),
        )
    }
}

@Composable
private fun LedgerDataRow(
    row: AmortizationRow,
    isSelected: Boolean,
    currency: NumberFormat,
    onClick: () -> Unit,
) {
    val bg = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val moLabel = if (row.recastApplied) "${row.monthIndex}*" else "${row.monthIndex}"
        Text(
            text = moLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.weight(0.55f),
        )
        Text(
            text = currency.format(row.principalPaidCents / 100.0),
            style = MaterialTheme.typography.bodySmall.merge(TabularTelemetryStyle),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.1f),
        )
        Text(
            text = currency.format(row.interestPaidCents / 100.0),
            style = MaterialTheme.typography.bodySmall.merge(TabularTelemetryStyle),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.0f),
        )
        Text(
            text = currency.format(row.endingBalanceCents / 100.0),
            style = MaterialTheme.typography.bodySmall.merge(TabularTelemetryStyle),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.35f),
        )
    }
}
