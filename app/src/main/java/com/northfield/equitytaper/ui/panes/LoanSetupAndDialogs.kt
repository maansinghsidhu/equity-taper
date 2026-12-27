package com.northfield.equitytaper.ui.panes

import android.app.Activity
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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
    var pendingDeleteLoan by remember { mutableStateOf<MortgageInput?>(null) }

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
            Text("Mortgage Profiles", style = MaterialTheme.typography.titleMedium)
            Button(
                onClick = onOpenNewLoan,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("button_add_loan"),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(" New Loan", modifier = Modifier.padding(start = 4.dp))
            }
        }

        loans.forEach { loan ->
            val selected = loan.id == activeLoanId
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectLoan(loan.id) },
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(loan.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${currency.format(loan.principalCents / 100.0)} · " +
                                "${loan.annualRateBps / 100.0}% · ${loan.termMonths / 12}y · " +
                                loan.rateType.name,
                            style = MaterialTheme.typography.bodySmall.merge(TabularTelemetryStyle),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (selected) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Active loan",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = { pendingDeleteLoan = loan },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete loan")
                    }
                }
            }
        }
    }

    pendingDeleteLoan?.let { loan ->
        AlertDialog(
            onDismissRequest = { pendingDeleteLoan = null },
            title = { Text("Delete \"${loan.name}\"?") },
            text = { Text("This removes the local loan schedule and its refinance quotes.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteLoan(loan.id)
                        pendingDeleteLoan = null
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteLoan = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateLoanDialog(
    onDismiss: () -> Unit,
    onCreate: (MortgageInput) -> Unit,
) {
    var name by remember { mutableStateOf("Home Purchase 30Y") }
    var principalText by remember { mutableStateOf("400000") }
    var homeValueText by remember { mutableStateOf("475000") }
    var rateText by remember { mutableStateOf("6.375") }
    var termYearsText by remember { mutableStateOf("30") }
    var pmiText by remember { mutableStateOf("160") }
    var rateType by remember { mutableStateOf(RateType.FIXED) }

    val principalVal = principalText.toDoubleOrNull()
    val homeVal = homeValueText.toDoubleOrNull()
    val rateVal = rateText.toDoubleOrNull()
    val termYears = termYearsText.toIntOrNull()
    val isValid = name.isNotBlank() &&
        principalVal != null && principalVal > 0.0 &&
        homeVal != null && homeVal > 0.0 &&
        rateVal != null && rateVal >= 0.0 && rateVal <= 50.0 &&
        termYears != null && termYears in 1..50

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Mortgage Schedule") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Loan Label") },
                    singleLine = true,
                    modifier = Modifier.testTag("input_loan_name"),
                )
                OutlinedTextField(
                    value = principalText,
                    onValueChange = { principalText = it },
                    label = { Text("Loan Principal ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("input_loan_principal"),
                )
                OutlinedTextField(
                    value = homeValueText,
                    onValueChange = { homeValueText = it },
                    label = { Text("Home Value ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it },
                    label = { Text("Interest Rate (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("input_loan_rate"),
                )
                OutlinedTextField(
                    value = termYearsText,
                    onValueChange = { termYearsText = it },
                    label = { Text("Term (Years)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = pmiText,
                    onValueChange = { pmiText = it },
                    label = { Text("Monthly PMI ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RateType.entries.forEach { rt ->
                        FilterChip(
                            selected = rateType == rt,
                            onClick = { rateType = rt },
                            label = { Text(rt.name) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    val loan = MortgageInput(
                        id = UUID.randomUUID().toString(),
                        name = name.trim(),
                        principalCents = ((principalVal ?: 0.0) * 100.0).roundToLong(),
                        homeValueCents = ((homeVal ?: 0.0) * 100.0).roundToLong(),
                        annualRateBps = ((rateVal ?: 0.0) * 100.0).roundToInt(),
                        termMonths = (termYears ?: 30) * 12,
                        rateType = rateType,
                        pmiMonthlyCents = ((pmiText.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong(),
                        pmiAutoDrop = true,
                    )
                    onCreate(loan)
                    onDismiss()
                },
                modifier = Modifier.testTag("button_confirm_create_loan"),
            ) {
                Text("Save Loan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun AddRefiScenarioDialog(
    onDismiss: () -> Unit,
    onCreate: (RefiScenarioInput) -> Unit,
) {
    var lender by remember { mutableStateOf("Regional Bank 20Y") }
    var rateText by remember { mutableStateOf("5.25") }
    var termYearsText by remember { mutableStateOf("20") }
    var closingText by remember { mutableStateOf("3800") }
    var pointsText by remember { mutableStateOf("0.50") }
    var rollCosts by remember { mutableStateOf(false) }

    val rateVal = rateText.toDoubleOrNull()
    val termYears = termYearsText.toIntOrNull()
    val closingVal = closingText.toDoubleOrNull()
    val isValid = lender.isNotBlank() &&
        rateVal != null && rateVal in 0.0..50.0 &&
        termYears != null && termYears in 1..40 &&
        closingVal != null && closingVal >= 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Refinance Quote") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = lender,
                    onValueChange = { lender = it },
                    label = { Text("Lender / Product") },
                    singleLine = true,
                    modifier = Modifier.testTag("input_refi_lender"),
                )
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it },
                    label = { Text("New Rate (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = termYearsText,
                    onValueChange = { termYearsText = it },
                    label = { Text("New Term (Years)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = closingText,
                    onValueChange = { closingText = it },
                    label = { Text("Closing Costs ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = pointsText,
                    onValueChange = { pointsText = it },
                    label = { Text("Discount Points (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Roll closing costs into loan")
                    Switch(checked = rollCosts, onCheckedChange = { rollCosts = it })
                }
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    val scenario = RefiScenarioInput(
                        id = UUID.randomUUID().toString(),
                        lenderName = lender.trim(),
                        newRateBps = ((rateVal ?: 0.0) * 100.0).roundToInt(),
                        newTermMonths = (termYears ?: 20) * 12,
                        closingCostsCents = ((closingVal ?: 0.0) * 100.0).roundToLong(),
                        discountPointsBps = ((pointsText.toDoubleOrNull() ?: 0.0) * 100.0).roundToInt(),
                        rollClosingCostsIntoLoan = rollCosts,
                    )
                    onCreate(scenario)
                    onDismiss()
                },
                modifier = Modifier.testTag("button_confirm_add_refi"),
            ) {
                Text("Add Quote")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProPaywallSheet(
    billing: BillingUiState,
    onDismiss: () -> Unit,
    onPurchase: (Activity, ProPlanId) -> Unit,
    onRestore: () -> Unit,
) {
    val activity = LocalContext.current as? Activity

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("EquityTaper Pro", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Gemini 2.5 Flash Closing Disclosure parser, Multi-Lender Refi Matrix, " +
                    "Branded PDF Dossier exports, and Multi-Device Cloud Sync.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            billing.catalog.forEach { item ->
                val isBestValue = item.plan == ProPlanId.YEARLY
                val title = when (item.plan) {
                    ProPlanId.MONTHLY -> "Monthly Pro"
                    ProPlanId.YEARLY -> "Annual Pro (Best Value)"
                    ProPlanId.LIFETIME -> "Lifetime Unlock"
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
                        color = if (isBestValue) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = item.formattedPrice,
                                style = MaterialTheme.typography.bodyMedium.merge(TabularTelemetryStyle),
                            )
                        }
                        Button(
                            enabled = activity != null && billing.activeTier != AppTier.PRO,
                            onClick = { activity?.let { onPurchase(it, item.plan) } },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(if (billing.activeTier == AppTier.PRO) "Active" else "Select")
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onRestore,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("Restore Google Play Purchases")
            }
            Spacer(modifier = Modifier.height(16.dp))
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
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Settings, Sync & Backup", style = MaterialTheme.typography.headlineSmall)

            Text("Appearance", style = MaterialTheme.typography.titleSmall)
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Material You Dynamic Color", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = prefs.useDynamicColor, onCheckedChange = onDynamicColorChange)
            }

            HorizontalDivider()

            Text("Optional Cloud Sync (Tenant + Named Firestore)", style = MaterialTheme.typography.titleSmall)
            Text(
                text = auth.statusNote ?: "Local offline mode active.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (auth.isSignedIn) {
                    OutlinedButton(onClick = onSignOut, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Sign Out")
                    }
                } else {
                    OutlinedButton(onClick = onSignInGoogle, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Google Sign-In")
                    }
                }
                Button(
                    onClick = onSyncNow,
                    enabled = !isSyncing,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Default.CloudSync, contentDescription = null)
                    Text(if (isPro) " Sync Cloud" else " Sync Cloud (Pro)")
                }
            }

            HorizontalDivider()

            Text("Local JSON Backup", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onExportJsonBackup, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Export JSON")
                }
                OutlinedButton(onClick = onImportJsonBackup, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Import JSON")
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Debug / Test Pro Preview", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Preview Pro tools locally when offline or before Play Console billing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = prefs.debugProPreview,
                    onCheckedChange = onDebugProChange,
                    modifier = Modifier.testTag("switch_debug_pro_preview"),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
