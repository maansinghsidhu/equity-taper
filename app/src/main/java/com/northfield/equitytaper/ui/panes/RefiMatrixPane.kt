package com.northfield.equitytaper.ui.panes

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.equitytaper.R
import com.northfield.equitytaper.data.firebase.ClosingDisclosureParserRepository
import com.northfield.equitytaper.domain.model.ClosingDisclosureParseResult
import com.northfield.equitytaper.domain.model.RefiEvaluation
import com.northfield.equitytaper.ui.theme.TabularTelemetryStyle
import java.text.NumberFormat
import java.util.Locale

@Composable
fun RefiMatrixPane(
    inspectedMonth: Int,
    refiEvaluations: List<RefiEvaluation>,
    isPro: Boolean,
    isAiParsing: Boolean,
    aiParseResult: ClosingDisclosureParseResult?,
    onOpenAddRefi: () -> Unit,
    onDeleteRefi: (String) -> Unit,
    onParseDisclosure: (String, Bitmap?) -> Unit,
    onApplyParsedRefi: (ClosingDisclosureParseResult) -> Unit,
    onUpgradePro: () -> Unit,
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
        RefiHeaderRow(
            inspectedMonth = inspectedMonth,
            quoteCount = refiEvaluations.size,
            isPro = isPro,
            onOpenAddRefi = onOpenAddRefi,
            onUpgradePro = onUpgradePro,
        )
        RefiQuotesSection(
            refiEvaluations = refiEvaluations,
            isPro = isPro,
            currency = currency,
            onDeleteRefi = onDeleteRefi,
            onUpgradePro = onUpgradePro,
        )
        GeminiClosingDisclosureCard(
            isPro = isPro,
            isParsing = isAiParsing,
            parseResult = aiParseResult,
            currency = currency,
            onParse = onParseDisclosure,
            onApplyAsRefi = onApplyParsedRefi,
            onUpgradePro = onUpgradePro,
        )
    }
}

@Composable
private fun RefiHeaderRow(
    inspectedMonth: Int,
    quoteCount: Int,
    isPro: Boolean,
    onOpenAddRefi: () -> Unit,
    onUpgradePro: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.refi_matrix_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.refi_evaluated_at_month, inspectedMonth),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Button(
            onClick = { if (!isPro && quoteCount >= 1) onUpgradePro() else onOpenAddRefi() },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("button_add_refi"),
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.action_add_quote))
        }
    }
}

@Composable
private fun RefiQuotesSection(
    refiEvaluations: List<RefiEvaluation>,
    isPro: Boolean,
    currency: NumberFormat,
    onDeleteRefi: (String) -> Unit,
    onUpgradePro: () -> Unit,
) {
    if (refiEvaluations.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.refi_empty_title), style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.refi_empty_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    } else {
        val visibleQuotes = if (isPro) refiEvaluations else refiEvaluations.take(1)
        visibleQuotes.forEach { eval ->
            RefiQuoteCard(eval = eval, currency = currency, onDelete = { onDeleteRefi(eval.scenario.id) })
        }
        if (!isPro && refiEvaluations.size > 1) {
            ProMatrixUpsellCard(hiddenCount = refiEvaluations.size - 1, onUpgradePro = onUpgradePro)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RefiQuoteCard(
    eval: RefiEvaluation,
    currency: NumberFormat,
    onDelete: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(eval.scenario.lenderName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(
                            R.string.refi_quote_specs,
                            eval.scenario.newRateBps / 100.0,
                            eval.scenario.newTermMonths / 12,
                            eval.scenario.discountPointsBps / 100.0,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_refi_quote),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            RefiMetricsFlow(eval = eval, currency = currency)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RefiMetricsFlow(eval: RefiEvaluation, currency: NumberFormat) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Column {
            Text(stringResource(R.string.refi_monthly_delta_label), style = MaterialTheme.typography.labelSmall)
            val deltaSign = if (eval.monthlySavingsCents >= 0) "+" else "-"
            Text(
                text = stringResource(
                    R.string.refi_monthly_delta_value,
                    deltaSign,
                    currency.format(kotlin.math.abs(eval.monthlySavingsCents) / 100.0),
                ),
                style = MaterialTheme.typography.titleSmall.merge(TabularTelemetryStyle),
                color = if (eval.monthlySavingsCents >= 0) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
        }
        Column {
            Text(stringResource(R.string.refi_npv_breakeven_label), style = MaterialTheme.typography.labelSmall)
            Text(
                text = eval.npvBreakevenMonth?.let {
                    stringResource(R.string.pmi_month_value, it)
                } ?: stringResource(R.string.refi_breakeven_never),
                style = MaterialTheme.typography.titleSmall.merge(TabularTelemetryStyle),
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        Column {
            Text(stringResource(R.string.refi_net_npv_gain_label), style = MaterialTheme.typography.labelSmall)
            Text(
                text = currency.format(eval.netNpvSavingsCents / 100.0),
                style = MaterialTheme.typography.titleSmall.merge(TabularTelemetryStyle),
            )
        }
    }
}

@Composable
private fun ProMatrixUpsellCard(
    hiddenCount: Int,
    onUpgradePro: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.refi_upsell_title, hiddenCount),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = stringResource(R.string.refi_upsell_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Button(onClick = onUpgradePro, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Default.Lock, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_pro_short))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GeminiClosingDisclosureCard(
    isPro: Boolean,
    isParsing: Boolean,
    parseResult: ClosingDisclosureParseResult?,
    currency: NumberFormat,
    onParse: (String, Bitmap?) -> Unit,
    onApplyAsRefi: (ClosingDisclosureParseResult) -> Unit,
    onUpgradePro: () -> Unit,
) {
    val context = LocalContext.current
    var disclosureText by rememberSaveable {
        mutableStateOf(ClosingDisclosureParserRepository.SAMPLE_CLOSING_DISCLOSURE_TEXT)
    }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val bitmap = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }.getOrNull()
            onParse(disclosureText, bitmap)
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.gemini_parser_title), style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.gemini_parser_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = disclosureText,
                onValueChange = { disclosureText = it },
                label = { Text(stringResource(R.string.gemini_input_label)) },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            DisclosureActionButtons(
                isPro = isPro,
                isParsing = isParsing,
                onParseClick = { if (isPro) onParse(disclosureText, null) else onUpgradePro() },
                onPickPhoto = {
                    if (isPro) {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    } else {
                        onUpgradePro()
                    }
                },
            )
            if (parseResult != null) {
                ParsedDisclosurePreview(
                    parseResult = parseResult,
                    currency = currency,
                    onApplyAsRefi = { onApplyAsRefi(parseResult) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DisclosureActionButtons(
    isPro: Boolean,
    isParsing: Boolean,
    onParseClick: () -> Unit,
    onPickPhoto: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onParseClick,
            enabled = !isParsing,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("button_parse_disclosure"),
        ) {
            if (isParsing) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(end = 6.dp))
            }
            val extractRes = if (isPro) R.string.action_extract_terms else R.string.action_extract_terms_pro
            Text(stringResource(extractRes))
        }
        OutlinedButton(
            onClick = onPickPhoto,
            enabled = !isParsing,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(Icons.Default.ImageSearch, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.action_pick_photo))
        }
    }
}

@Composable
private fun ParsedDisclosurePreview(
    parseResult: ClosingDisclosureParseResult,
    currency: NumberFormat,
    onApplyAsRefi: () -> Unit,
) {
    Spacer(modifier = Modifier.height(10.dp))
    val summaryLine = stringResource(
        R.string.gemini_parsed_summary,
        parseResult.lenderName,
        (parseResult.aprBps / 100.0).toString(),
        parseResult.termMonths / 12,
        currency.format(parseResult.totalClosingCostsCents / 100.0),
    )
    Text(
        text = summaryLine,
        style = MaterialTheme.typography.bodyMedium.merge(TabularTelemetryStyle),
        color = MaterialTheme.colorScheme.primary,
    )
    Text(
        text = parseResult.confidenceNote,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedButton(
        onClick = onApplyAsRefi,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("button_apply_parsed_refi"),
    ) {
        Text(stringResource(R.string.action_add_parsed_terms))
    }
}
