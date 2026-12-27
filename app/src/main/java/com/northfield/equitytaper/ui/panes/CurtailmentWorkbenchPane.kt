package com.northfield.equitytaper.ui.panes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.equitytaper.R
import com.northfield.equitytaper.domain.model.AmortizationSummary
import com.northfield.equitytaper.domain.model.LumpSumCurtailment
import com.northfield.equitytaper.domain.model.MortgageInput
import com.northfield.equitytaper.domain.model.PaymentCadence
import com.northfield.equitytaper.ui.theme.TabularTelemetryStyle
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

@Composable
fun CurtailmentWorkbenchPane(
    loan: MortgageInput,
    summary: AmortizationSummary,
    lumpSumDraftCents: Long,
    lumpSumMonthDraft: Int,
    lumpSumRecastDraft: Boolean,
    onExtraMonthlyChange: (Long) -> Unit,
    onExtraMonthlyCommit: () -> Unit,
    onCadenceChange: (PaymentCadence) -> Unit,
    onLumpSumDraftChange: (Long?, Int?, Boolean?) -> Unit,
    onApplyLumpSum: () -> Unit,
    onRemoveLumpSum: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currency = remember {
        NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ExtraPrincipalCard(
            loan = loan,
            currency = currency,
            onExtraMonthlyChange = onExtraMonthlyChange,
            onExtraMonthlyCommit = onExtraMonthlyCommit,
            onCadenceChange = onCadenceChange,
        )
        LumpSumRecastCard(
            loan = loan,
            summary = summary,
            lumpSumDraftCents = lumpSumDraftCents,
            lumpSumMonthDraft = lumpSumMonthDraft,
            lumpSumRecastDraft = lumpSumRecastDraft,
            currency = currency,
            onLumpSumDraftChange = onLumpSumDraftChange,
            onApplyLumpSum = onApplyLumpSum,
            onRemoveLumpSum = onRemoveLumpSum,
        )
        PmiDropOffCard(loan = loan, summary = summary, currency = currency)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExtraPrincipalCard(
    loan: MortgageInput,
    currency: NumberFormat,
    onExtraMonthlyChange: (Long) -> Unit,
    onExtraMonthlyCommit: () -> Unit,
    onCadenceChange: (PaymentCadence) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.curtail_extra_monthly_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.curtail_per_month, currency.format(loan.extraMonthlyCents / 100.0)),
                    style = MaterialTheme.typography.titleMedium.merge(TabularTelemetryStyle),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Slider(
                value = (loan.extraMonthlyCents / 100f).coerceIn(0f, 3000f),
                onValueChange = { dollars ->
                    onExtraMonthlyChange(((dollars / 25f).roundToLong() * 25L) * 100L)
                },
                onValueChangeFinished = onExtraMonthlyCommit,
                valueRange = 0f..3000f,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("slider_extra_monthly"),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = loan.paymentCadence == PaymentCadence.MONTHLY,
                    onClick = { onCadenceChange(PaymentCadence.MONTHLY) },
                    label = { Text(stringResource(R.string.cadence_monthly)) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
                FilterChip(
                    selected = loan.paymentCadence == PaymentCadence.BIWEEKLY,
                    onClick = { onCadenceChange(PaymentCadence.BIWEEKLY) },
                    label = { Text(stringResource(R.string.cadence_biweekly)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cadence_toggle_biweekly"),
                )
            }
        }
    }
}

@Composable
private fun LumpSumRecastCard(
    loan: MortgageInput,
    summary: AmortizationSummary,
    lumpSumDraftCents: Long,
    lumpSumMonthDraft: Int,
    lumpSumRecastDraft: Boolean,
    currency: NumberFormat,
    onLumpSumDraftChange: (Long?, Int?, Boolean?) -> Unit,
    onApplyLumpSum: () -> Unit,
    onRemoveLumpSum: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            LumpSumSlidersBlock(
                termMonths = loan.termMonths,
                lumpSumDraftCents = lumpSumDraftCents,
                lumpSumMonthDraft = lumpSumMonthDraft,
                lumpSumRecastDraft = lumpSumRecastDraft,
                currency = currency,
                onLumpSumDraftChange = onLumpSumDraftChange,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onApplyLumpSum,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("button_apply_lump_sum"),
            ) {
                Text(stringResource(R.string.curtail_apply_button))
            }
            LumpSumAppliedList(
                summary = summary,
                lumpSums = loan.lumpSums,
                currency = currency,
                onRemoveLumpSum = onRemoveLumpSum,
            )
        }
    }
}

@Composable
private fun LumpSumSlidersBlock(
    termMonths: Int,
    lumpSumDraftCents: Long,
    lumpSumMonthDraft: Int,
    lumpSumRecastDraft: Boolean,
    currency: NumberFormat,
    onLumpSumDraftChange: (Long?, Int?, Boolean?) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.curtail_lump_sum_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = currency.format(lumpSumDraftCents / 100.0),
            style = MaterialTheme.typography.titleMedium.merge(TabularTelemetryStyle),
            color = MaterialTheme.colorScheme.secondary,
        )
    }
    Slider(
        value = (lumpSumDraftCents / 100f).coerceIn(0f, 100_000f),
        onValueChange = { dollars ->
            onLumpSumDraftChange(((dollars / 1000f).roundToLong() * 1000L) * 100L, null, null)
        },
        valueRange = 0f..100_000f,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("slider_lump_sum"),
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.curtail_apply_at_month, lumpSumMonthDraft),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stringResource(R.string.curtail_year_label, (lumpSumMonthDraft - 1) / 12 + 1),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Slider(
        value = lumpSumMonthDraft.toFloat(),
        onValueChange = { onLumpSumDraftChange(null, it.toInt().coerceAtLeast(1), null) },
        valueRange = 1f..termMonths.toFloat().coerceAtLeast(12f),
        modifier = Modifier.fillMaxWidth(),
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.curtail_recast_title), style = MaterialTheme.typography.bodyLarge)
            Text(
                text = stringResource(R.string.curtail_recast_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = lumpSumRecastDraft,
            onCheckedChange = { onLumpSumDraftChange(null, null, it) },
            modifier = Modifier.testTag("switch_recast_payment"),
        )
    }
}

@Composable
private fun LumpSumAppliedList(
    summary: AmortizationSummary,
    lumpSums: List<LumpSumCurtailment>,
    currency: NumberFormat,
    onRemoveLumpSum: (String) -> Unit,
) {
    summary.recastMonthlyPAndICents?.let { recastPI ->
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(
                R.string.curtail_recast_summary,
                currency.format(recastPI / 100.0),
                currency.format(summary.baselineMonthlyPAndICents / 100.0),
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.tertiary,
        )
    }
    lumpSums.forEach { event ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val baseRow = stringResource(
                R.string.curtail_event_row,
                event.monthIndex,
                currency.format(event.amountCents / 100.0),
            )
            val recastSuffix = if (event.recastPayment) {
                " ${stringResource(R.string.curtail_event_recast_tag)}"
            } else {
                ""
            }
            Text(
                text = "$baseRow$recastSuffix",
                style = MaterialTheme.typography.bodyMedium.merge(TabularTelemetryStyle),
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = { onRemoveLumpSum(event.id) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.cd_remove_lump_sum))
            }
        }
    }
}

@Composable
private fun PmiDropOffCard(
    loan: MortgageInput,
    summary: AmortizationSummary,
    currency: NumberFormat,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(stringResource(R.string.pmi_card_title), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            if (loan.pmiMonthlyCents <= 0L) {
                Text(
                    text = stringResource(R.string.pmi_none_active),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val req = summary.eightyPercentLtvMonth?.let {
                    stringResource(R.string.pmi_month_value, it)
                } ?: stringResource(R.string.pmi_already_80)
                val autoDrop = summary.pmiDroppedMonth?.let {
                    stringResource(R.string.pmi_month_value, it)
                } ?: stringResource(R.string.pmi_already_78)
                Text(
                    text = stringResource(R.string.pmi_eligibility_line, req, autoDrop),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(
                        R.string.pmi_saved_line,
                        currency.format(summary.pmiSavedCents / 100.0),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
        }
    }
}
