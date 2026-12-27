package com.northfield.equitytaper.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.equitytaper.R
import com.northfield.equitytaper.domain.model.AmortizationRow
import com.northfield.equitytaper.domain.model.AmortizationSummary
import com.northfield.equitytaper.ui.theme.TabularTelemetryStyle
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlueprintTelemetryCard(
    summary: AmortizationSummary,
    inspectedMonth: Int,
    onScrubMonth: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currency = remember {
        NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }
    }
    val safeIndex = (inspectedMonth - 1).coerceIn(0, summary.rows.lastIndex.coerceAtLeast(0))
    val inspectedRow = summary.rows.getOrNull(safeIndex)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricReadout(
                    label = stringResource(R.string.telemetry_months_shaved_label),
                    value = stringResource(R.string.telemetry_months_shaved_value, summary.monthsShaved),
                    accentColor = MaterialTheme.colorScheme.primary,
                    tag = "telemetry_months_shaved",
                )
                MetricReadout(
                    label = stringResource(R.string.telemetry_interest_saved_label),
                    value = currency.format(summary.interestSavedCents / 100.0),
                    accentColor = MaterialTheme.colorScheme.secondary,
                    tag = "telemetry_interest_saved",
                )
                MetricReadout(
                    label = stringResource(R.string.telemetry_payoff_horizon_label),
                    value = stringResource(
                        R.string.telemetry_payoff_horizon_value,
                        summary.acceleratedMonths / 12,
                        summary.acceleratedMonths % 12,
                    ),
                    accentColor = MaterialTheme.colorScheme.onSurface,
                    tag = "telemetry_payoff_horizon",
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            SynchronizedAmortizationCanvas(
                summary = summary,
                inspectedMonth = inspectedMonth,
                onScrubMonth = onScrubMonth,
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (inspectedRow != null) {
                InspectedMonthStrip(row = inspectedRow, currency = currency)
            }
        }
    }
}

@Composable
private fun MetricReadout(
    label: String,
    value: String,
    accentColor: Color,
    tag: String,
) {
    Column(modifier = Modifier.testTag(tag)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        AnimatedContent(targetState = value, label = tag) { target ->
            Text(
                text = target,
                style = MaterialTheme.typography.titleMedium.merge(TabularTelemetryStyle),
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
            )
        }
    }
}

@Composable
fun SynchronizedAmortizationCanvas(
    summary: AmortizationSummary,
    inspectedMonth: Int,
    onScrubMonth: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var lastYearTick by remember { mutableIntStateOf(inspectedMonth / 12) }
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainerLowest
    val canvasDescription = stringResource(R.string.cd_amortization_canvas, inspectedMonth)

    val updateMonthFromX = { x: Float, width: Float ->
        val fraction = (x / width.coerceAtLeast(1f)).coerceIn(0f, 1f)
        val count = summary.rows.size.coerceAtLeast(1)
        val month = (1 + (fraction * (count - 1)).roundToInt()).coerceIn(1, count)
        val newYearTick = month / 12
        if (newYearTick != lastYearTick) {
            lastYearTick = newYearTick
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onScrubMonth(month)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .background(surfaceBg, RoundedCornerShape(12.dp))
            .border(1.dp, gridColor, RoundedCornerShape(12.dp))
            .testTag("amortization_canvas")
            .semantics {
                contentDescription = canvasDescription
            }
            .pointerInput(summary.rows.size) {
                detectTapGestures { offset -> updateMonthFromX(offset.x, size.width.toFloat()) }
            }
            .pointerInput(summary.rows.size) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    updateMonthFromX(change.position.x, size.width.toFloat())
                }
            },
    ) {
        CanvasPlotArea(summary = summary, inspectedMonth = inspectedMonth)
    }
}

@Composable
private fun CanvasPlotArea(
    summary: AmortizationSummary,
    inspectedMonth: Int,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val brassColor = MaterialTheme.colorScheme.secondary
    val verdigrisColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val baselineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    val totalMonths = summary.baselineRows.size.coerceAtLeast(1)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .padding(horizontal = 10.dp, vertical = 12.dp),
    ) {
        drawBlueprintGrid(gridColor)
        val maxBalance = (summary.baselineRows.firstOrNull()?.beginningBalanceCents ?: 1L)
            .coerceAtLeast(1L)
            .toFloat()

        if (summary.baselineRows.isNotEmpty() && summary.rows.isNotEmpty()) {
            drawSavingsEnvelope(
                baseline = summary.baselineRows,
                accelerated = summary.rows,
                totalMonths = totalMonths,
                maxBalance = maxBalance,
                envelopeColor = brassColor.copy(alpha = 0.16f),
            )
            drawBalanceCurve(summary.baselineRows, totalMonths, maxBalance, baselineColor, dashed = true)
            drawBalanceCurve(summary.rows, totalMonths, maxBalance, primaryColor, dashed = false)
            drawMilestones(summary, totalMonths, verdigrisColor, brassColor)
        }

        val scrubFraction = ((inspectedMonth - 1).toFloat() / (totalMonths - 1).coerceAtLeast(1))
            .coerceIn(0f, 1f)
        val scrubX = scrubFraction * size.width
        drawLine(
            color = brassColor,
            start = Offset(scrubX, 0f),
            end = Offset(scrubX, size.height),
            strokeWidth = 2.dp.toPx(),
        )
        drawCircle(
            color = brassColor,
            radius = 5.5.dp.toPx(),
            center = Offset(scrubX, 8.dp.toPx()),
        )
    }
}

private fun DrawScope.drawBlueprintGrid(gridColor: Color) {
    for (r in 1 until 4) {
        val y = size.height * r / 4
        drawLine(gridColor.copy(alpha = 0.5f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    }
    for (c in 1 until 6) {
        val x = size.width * c / 6
        drawLine(gridColor.copy(alpha = 0.5f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
    }
}

private fun DrawScope.drawBalanceCurve(
    rows: List<AmortizationRow>,
    totalMonths: Int,
    maxBalance: Float,
    color: Color,
    dashed: Boolean,
) {
    val path = Path()
    val denom = (totalMonths - 1).coerceAtLeast(1).toFloat()
    rows.forEachIndexed { idx, row ->
        val x = (idx / denom) * size.width
        val y = size.height - ((row.endingBalanceCents / maxBalance) * size.height)
        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    val effect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) else null
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = if (dashed) 2.dp.toPx() else 3.dp.toPx(), cap = StrokeCap.Round, pathEffect = effect),
    )
}

private fun DrawScope.drawSavingsEnvelope(
    baseline: List<AmortizationRow>,
    accelerated: List<AmortizationRow>,
    totalMonths: Int,
    maxBalance: Float,
    envelopeColor: Color,
) {
    val denom = (totalMonths - 1).coerceAtLeast(1).toFloat()
    val path = Path()
    baseline.forEachIndexed { idx, row ->
        val x = (idx / denom) * size.width
        val y = size.height - ((row.endingBalanceCents / maxBalance) * size.height)
        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    for (idx in baseline.lastIndex downTo 0) {
        val x = (idx / denom) * size.width
        val accBal = accelerated.getOrNull(idx)?.endingBalanceCents ?: 0L
        val y = size.height - ((accBal / maxBalance) * size.height)
        path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = envelopeColor)
}

private fun DrawScope.drawMilestones(
    summary: AmortizationSummary,
    totalMonths: Int,
    verdigrisColor: Color,
    brassColor: Color,
) {
    val denom = (totalMonths - 1).coerceAtLeast(1).toFloat()
    summary.pmiDroppedMonth?.let { m ->
        val x = ((m - 1) / denom) * size.width
        drawLine(
            color = verdigrisColor,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
        )
    }
    summary.rows.filter { it.lumpSumCents > 0L }.forEach { lumpRow ->
        val x = ((lumpRow.monthIndex - 1) / denom) * size.width
        drawCircle(
            color = brassColor,
            radius = 3.5.dp.toPx(),
            center = Offset(x, size.height - 6.dp.toPx()),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InspectedMonthStrip(
    row: AmortizationRow,
    currency: NumberFormat,
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Column {
            Text(
                text = stringResource(
                    R.string.inspected_month_year,
                    row.monthIndex,
                    (row.monthIndex - 1) / 12 + 1,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.inspected_balance, currency.format(row.endingBalanceCents / 100.0)),
                style = MaterialTheme.typography.titleSmall.merge(TabularTelemetryStyle),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Column {
            Text(
                text = stringResource(
                    R.string.inspected_principal_interest,
                    currency.format(row.principalPaidCents / 100.0),
                    currency.format(row.interestPaidCents / 100.0),
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            val pmiTag = if (row.pmiCents > 0L) {
                stringResource(R.string.inspected_pmi_amount, currency.format(row.pmiCents / 100.0))
            } else {
                stringResource(R.string.inspected_pmi_zero)
            }
            Text(
                text = stringResource(R.string.inspected_ltv_pmi, row.ltvBps / 100.0, pmiTag),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}
