package com.northfield.equitytaper.ui.panes

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.equitytaper.R
import com.northfield.equitytaper.data.billing.AppTier
import com.northfield.equitytaper.data.billing.BillingUiState
import com.northfield.equitytaper.data.billing.ProPlanId
import com.northfield.equitytaper.data.firebase.AuthAccountState
import com.northfield.equitytaper.data.local.ThemePreference
import com.northfield.equitytaper.data.local.UserPreferencesState
import com.northfield.equitytaper.domain.model.MortgageInput
import com.northfield.equitytaper.domain.model.RateType
import com.northfield.equitytaper.domain.model.RefiScenarioInput
import com.northfield.equitytaper.ui.theme.TabularTelemetryStyle
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@Composable
fun LoanPortfolioPane(
    loans: List<MortgageInput>,
    activeLoanId: String?,
    onSelectLoan: (String) -> Unit,
    onOpenNewLoan: () -> Unit,
    onDeleteLoan: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currency = remember {
        NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }
    }
    var pendingDeleteLoanId by rememberSaveable { mutableStateOf<String?>(null) }
    val pendingDeleteLoan = loans.firstOrNull { it.id == pendingDeleteLoanId }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.loans_title), style = MaterialTheme.typography.titleMedium)
            Button(
                onClick = onOpenNewLoan,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("button_add_loan"),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_new_loan))
            }
        }
        loans.forEach { loan ->
            LoanRowCard(
                loan = loan,
                selected = loan.id == activeLoanId,
                currency = currency,
                onSelect = { onSelectLoan(loan.id) },
                onRequestDelete = { pendingDeleteLoanId = loan.id },
            )
        }
    }

    pendingDeleteLoan?.let { loan ->
        ConfirmDeleteLoanDialog(
            loanName = loan.name,
            onConfirm = {
                onDeleteLoan(loan.id)
                pendingDeleteLoanId = null
            },
            onDismiss = { pendingDeleteLoanId = null },
        )
    }
}

@Composable
private fun LoanRowCard(
    loan: MortgageInput,
    selected: Boolean,
    currency: NumberFormat,
    onSelect: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(loan.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(
                        R.string.loan_card_specs,
                        currency.format(loan.principalCents / 100.0),
                        (loan.annualRateBps / 100.0).toString(),
                        loan.termMonths / 12,
                        loan.rateType.name,
                    ),
                    style = MaterialTheme.typography.bodySmall.merge(TabularTelemetryStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = stringResource(R.string.cd_active_loan),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = onRequestDelete, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.cd_delete_loan))
            }
        }
    }
}

@Composable
private fun ConfirmDeleteLoanDialog(
    loanName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_delete_loan_title, loanName)) },
        text = { Text(stringResource(R.string.dialog_delete_loan_body)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
fun CreateLoanDialog(
    onDismiss: () -> Unit,
    onCreate: (MortgageInput) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("Home Purchase 30Y") }
    var principalText by rememberSaveable { mutableStateOf("400000") }
    var homeValueText by rememberSaveable { mutableStateOf("475000") }
    var rateText by rememberSaveable { mutableStateOf("6.375") }
    var termYearsText by rememberSaveable { mutableStateOf("30") }
    var pmiText by rememberSaveable { mutableStateOf("160") }
    var rateTypeName by rememberSaveable { mutableStateOf(RateType.FIXED.name) }
    val rateType = runCatching { RateType.valueOf(rateTypeName) }.getOrDefault(RateType.FIXED)

    val parsedLoan = buildValidatedLoan(
        LoanFormDraft(name, principalText, homeValueText, rateText, termYearsText, pmiText, rateType),
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_create_loan_title)) },
        text = {
            CreateLoanFieldsColumn(
                name = name,
                onNameChange = { name = it },
                principalText = principalText,
                onPrincipalChange = { principalText = it },
                homeValueText = homeValueText,
                onHomeValueChange = { homeValueText = it },
                rateText = rateText,
                onRateChange = { rateText = it },
                termYearsText = termYearsText,
                onTermYearsChange = { termYearsText = it },
                pmiText = pmiText,
                onPmiChange = { pmiText = it },
                rateType = rateType,
                onRateTypeChange = { rateTypeName = it.name },
            )
        },
        confirmButton = {
            Button(
                enabled = parsedLoan != null,
                onClick = {
                    parsedLoan?.let(onCreate)
                    onDismiss()
                },
                modifier = Modifier.testTag("button_confirm_create_loan"),
            ) {
                Text(stringResource(R.string.action_save_loan))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateLoanFieldsColumn(
    name: String,
    onNameChange: (String) -> Unit,
    principalText: String,
    onPrincipalChange: (String) -> Unit,
    homeValueText: String,
    onHomeValueChange: (String) -> Unit,
    rateText: String,
    onRateChange: (String) -> Unit,
    termYearsText: String,
    onTermYearsChange: (String) -> Unit,
    pmiText: String,
    onPmiChange: (String) -> Unit,
    rateType: RateType,
    onRateTypeChange: (RateType) -> Unit,
) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.field_loan_label)) },
            singleLine = true,
            modifier = Modifier.testTag("input_loan_name"),
        )
        OutlinedTextField(
            value = principalText,
            onValueChange = onPrincipalChange,
            label = { Text(stringResource(R.string.field_loan_principal)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.testTag("input_loan_principal"),
        )
        OutlinedTextField(
            value = homeValueText,
            onValueChange = onHomeValueChange,
            label = { Text(stringResource(R.string.field_home_value)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
        )
        OutlinedTextField(
            value = rateText,
            onValueChange = onRateChange,
            label = { Text(stringResource(R.string.field_interest_rate)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.testTag("input_loan_rate"),
        )
        OutlinedTextField(
            value = termYearsText,
            onValueChange = onTermYearsChange,
            label = { Text(stringResource(R.string.field_term_years)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        OutlinedTextField(
            value = pmiText,
            onValueChange = onPmiChange,
            label = { Text(stringResource(R.string.field_monthly_pmi)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RateType.entries.forEach { rt ->
                FilterChip(
                    selected = rateType == rt,
                    onClick = { onRateTypeChange(rt) },
                    label = { Text(rt.name) },
                )
            }
        }
    }
}

private data class LoanFormDraft(
    val name: String,
    val principalText: String,
    val homeValueText: String,
    val rateText: String,
    val termYearsText: String,
    val pmiText: String,
    val rateType: RateType,
)

private fun buildValidatedLoan(draft: LoanFormDraft): MortgageInput? {
    val p = draft.principalText.toDoubleOrNull()?.takeIf { it > 0.0 }
    val h = draft.homeValueText.toDoubleOrNull()?.takeIf { it > 0.0 }
    val r = draft.rateText.toDoubleOrNull()?.takeIf { it in 0.0..50.0 }
    val y = draft.termYearsText.toIntOrNull()?.takeIf { it in 1..50 }
    val hasAmounts = p != null && h != null
    val hasTerms = r != null && y != null
    return if (draft.name.isNotBlank() && hasAmounts && hasTerms) {
        MortgageInput(
            id = UUID.randomUUID().toString(),
            name = draft.name.trim(),
            principalCents = (p!! * 100.0).roundToLong(),
            homeValueCents = (h!! * 100.0).roundToLong(),
            annualRateBps = (r!! * 100.0).roundToInt(),
            termMonths = y!! * 12,
            rateType = draft.rateType,
            pmiMonthlyCents = ((draft.pmiText.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong(),
            pmiAutoDrop = true,
        )
    } else {
        null
    }
}

@Composable
fun AddRefiScenarioDialog(
    onDismiss: () -> Unit,
    onCreate: (RefiScenarioInput) -> Unit,
) {
    var lender by rememberSaveable { mutableStateOf("Regional Bank 20Y") }
    var rateText by rememberSaveable { mutableStateOf("5.25") }
    var termYearsText by rememberSaveable { mutableStateOf("20") }
    var closingText by rememberSaveable { mutableStateOf("3800") }
    var pointsText by rememberSaveable { mutableStateOf("0.50") }
    var rollCosts by rememberSaveable { mutableStateOf(false) }

    val validated = buildValidatedRefi(
        RefiFormDraft(lender, rateText, termYearsText, closingText, pointsText, rollCosts),
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_add_refi_title)) },
        text = {
            AddRefiFieldsColumn(
                lender = lender,
                onLenderChange = { lender = it },
                rateText = rateText,
                onRateChange = { rateText = it },
                termYearsText = termYearsText,
                onTermYearsChange = { termYearsText = it },
                closingText = closingText,
                onClosingChange = { closingText = it },
                pointsText = pointsText,
                onPointsChange = { pointsText = it },
                rollCosts = rollCosts,
                onRollCostsChange = { rollCosts = it },
            )
        },
        confirmButton = {
            Button(
                enabled = validated != null,
                onClick = {
                    validated?.let(onCreate)
                    onDismiss()
                },
                modifier = Modifier.testTag("button_confirm_add_refi"),
            ) {
                Text(stringResource(R.string.action_add_quote_confirm))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun AddRefiFieldsColumn(
    lender: String,
    onLenderChange: (String) -> Unit,
    rateText: String,
    onRateChange: (String) -> Unit,
    termYearsText: String,
    onTermYearsChange: (String) -> Unit,
    closingText: String,
    onClosingChange: (String) -> Unit,
    pointsText: String,
    onPointsChange: (String) -> Unit,
    rollCosts: Boolean,
    onRollCostsChange: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = lender,
            onValueChange = onLenderChange,
            label = { Text(stringResource(R.string.field_lender_product)) },
            singleLine = true,
            modifier = Modifier.testTag("input_refi_lender"),
        )
        OutlinedTextField(
            value = rateText,
            onValueChange = onRateChange,
            label = { Text(stringResource(R.string.field_new_rate)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
        )
        OutlinedTextField(
            value = termYearsText,
            onValueChange = onTermYearsChange,
            label = { Text(stringResource(R.string.field_new_term_years)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        OutlinedTextField(
            value = closingText,
            onValueChange = onClosingChange,
            label = { Text(stringResource(R.string.field_closing_costs)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
        )
        OutlinedTextField(
            value = pointsText,
            onValueChange = onPointsChange,
            label = { Text(stringResource(R.string.field_discount_points)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.field_roll_closing_costs),
                modifier = Modifier.weight(1f),
            )
            Switch(checked = rollCosts, onCheckedChange = onRollCostsChange)
        }
    }
}

private data class RefiFormDraft(
    val lender: String,
    val rateText: String,
    val termYearsText: String,
    val closingText: String,
    val pointsText: String,
    val rollCosts: Boolean,
)

private fun buildValidatedRefi(draft: RefiFormDraft): RefiScenarioInput? {
    val r = draft.rateText.toDoubleOrNull()?.takeIf { it in 0.0..50.0 }
    val y = draft.termYearsText.toIntOrNull()?.takeIf { it in 1..40 }
    val c = draft.closingText.toDoubleOrNull()?.takeIf { it >= 0.0 }
    val validNumbers = r != null && y != null && c != null
    return if (draft.lender.isNotBlank() && validNumbers) {
        RefiScenarioInput(
            id = UUID.randomUUID().toString(),
            lenderName = draft.lender.trim(),
            newRateBps = (r!! * 100.0).roundToInt(),
            newTermMonths = y!! * 12,
            closingCostsCents = (c!! * 100.0).roundToLong(),
            discountPointsBps = ((draft.pointsText.toDoubleOrNull() ?: 0.0) * 100.0).roundToInt(),
            rollClosingCostsIntoLoan = draft.rollCosts,
        )
    } else {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProPaywallSheet(
    billing: BillingUiState,
    onDismiss: () -> Unit,
    onPurchase: (Activity, ProPlanId) -> Unit,
    onRestore: () -> Unit,
) {
    val activity = LocalActivity.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.paywall_title), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            billing.catalog.forEach { item ->
                ProPlanCard(
                    plan = item.plan,
                    formattedPrice = item.formattedPrice,
                    isActive = billing.activeTier == AppTier.PRO,
                    canPurchase = activity != null && billing.activeTier != AppTier.PRO,
                    onSelect = { activity?.let { onPurchase(it, item.plan) } },
                )
            }
            OutlinedButton(
                onClick = onRestore,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_restore_purchases))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProPlanCard(
    plan: ProPlanId,
    formattedPrice: String,
    isActive: Boolean,
    canPurchase: Boolean,
    onSelect: () -> Unit,
) {
    val isBestValue = plan == ProPlanId.YEARLY
    val titleRes = when (plan) {
        ProPlanId.MONTHLY -> R.string.plan_monthly_title
        ProPlanId.YEARLY -> R.string.plan_yearly_title
        ProPlanId.LIFETIME -> R.string.plan_lifetime_title
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isBestValue) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isBestValue) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(titleRes), style = MaterialTheme.typography.titleMedium)
                Text(formattedPrice, style = MaterialTheme.typography.bodyMedium.merge(TabularTelemetryStyle))
            }
            Button(enabled = canPurchase, onClick = onSelect, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(if (isActive) R.string.plan_state_active else R.string.plan_state_select))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsAndSyncSheet(
    prefs: UserPreferencesState,
    auth: AuthAccountState,
    isPro: Boolean,
    isSyncing: Boolean,
    onDismiss: () -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onDebugProChange: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.settings_sheet_title), style = MaterialTheme.typography.headlineSmall)
            AppearanceSettingsBlock(prefs, onThemeChange, onDynamicColorChange)
            HorizontalDivider()
            CloudSyncSettingsBlock(auth, isPro, isSyncing, onSignInGoogle, onSignOut, onSyncNow)
            HorizontalDivider()
            BackupSettingsBlock(onExportJsonBackup, onImportJsonBackup)
            HorizontalDivider()
            DebugProPreviewRow(prefs.debugProPreview, onDebugProChange)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSettingsBlock(
    prefs: UserPreferencesState,
    onThemeChange: (ThemePreference) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
) {
    Text(stringResource(R.string.settings_appearance), style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemePreference.entries.forEach { mode ->
            FilterChip(
                selected = prefs.themePreference == mode,
                onClick = { onThemeChange(mode) },
                label = { Text(mode.name) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.settings_dynamic_color),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = prefs.useDynamicColor, onCheckedChange = onDynamicColorChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudSyncSettingsBlock(
    auth: AuthAccountState,
    isPro: Boolean,
    isSyncing: Boolean,
    onSignInGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
) {
    Text(stringResource(R.string.settings_cloud_sync_title), style = MaterialTheme.typography.titleSmall)
    Text(
        text = auth.statusNote ?: stringResource(R.string.settings_local_offline_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (auth.isSignedIn) {
            OutlinedButton(onClick = onSignOut, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_sign_out))
            }
        } else {
            OutlinedButton(onClick = onSignInGoogle, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_google_sign_in))
            }
        }
        Button(onClick = onSyncNow, enabled = !isSyncing, modifier = Modifier.heightIn(min = 48.dp)) {
            Icon(Icons.Default.CloudSync, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(if (isPro) R.string.action_sync_cloud else R.string.action_sync_cloud_pro))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BackupSettingsBlock(
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
) {
    Text(stringResource(R.string.settings_local_backup), style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onExportJsonBackup, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.action_export_json))
        }
        OutlinedButton(onClick = onImportJsonBackup, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.action_import_json))
        }
    }
}

@Composable
private fun DebugProPreviewRow(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.settings_debug_pro_title), style = MaterialTheme.typography.titleSmall)
            Text(
                text = stringResource(R.string.settings_debug_pro_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            modifier = Modifier.testTag("switch_debug_pro_preview"),
        )
    }
}
