package com.northfield.equitytaper.ui

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.equitytaper.R
import com.northfield.equitytaper.domain.engine.CsvAmortizationCodec
import com.northfield.equitytaper.domain.model.AmortizationSummary
import com.northfield.equitytaper.domain.model.MortgageInput
import com.northfield.equitytaper.ui.components.BlueprintTelemetryCard
import com.northfield.equitytaper.ui.panes.AddRefiScenarioDialog
import com.northfield.equitytaper.ui.panes.CreateLoanDialog
import com.northfield.equitytaper.ui.panes.CurtailmentWorkbenchPane
import com.northfield.equitytaper.ui.panes.LoanPortfolioPane
import com.northfield.equitytaper.ui.panes.ProPaywallSheet
import com.northfield.equitytaper.ui.panes.RefiMatrixPane
import com.northfield.equitytaper.ui.panes.ScheduleLedgerPane
import com.northfield.equitytaper.ui.panes.SettingsAndSyncSheet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream

@Composable
fun EquityTaperScreen(
    viewModel: EquityTaperViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showCreateLoanDialog by rememberSaveable { mutableStateOf(false) }
    var showAddRefiDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true }
            .testTag("root_scaffold"),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            EquityTopBar(
                activeLoanName = state.activeLoan?.name,
                isPro = state.isPro,
                onOpenPaywall = { viewModel.setPaywallVisible(true) },
                onOpenSettings = { viewModel.setSettingsVisible(true) },
            )
        },
    ) { innerPadding ->
        EquityScaffoldBody(
            state = state,
            viewModel = viewModel,
            context = context,
            onOpenNewLoan = { showCreateLoanDialog = true },
            onOpenAddRefi = { showAddRefiDialog = true },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp),
        )
    }

    EquityDialogsAndSheets(
        state = state,
        viewModel = viewModel,
        context = context,
        showCreateLoanDialog = showCreateLoanDialog,
        onDismissCreateLoan = { showCreateLoanDialog = false },
        showAddRefiDialog = showAddRefiDialog,
        onDismissAddRefi = { showAddRefiDialog = false },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EquityTopBar(
    activeLoanName: String?,
    isPro: Boolean,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        title = {
            Column {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
                activeLoanName?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        actions = {
            TextButton(
                onClick = onOpenPaywall,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("top_pro_badge"),
            ) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(if (isPro) R.string.action_pro_badge else R.string.action_upgrade),
                    maxLines = 1,
                    softWrap = false,
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("top_settings_button"),
            ) {
                Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.cd_settings_sync))
            }
        },
    )
}

@Composable
private fun EquityScaffoldBody(
    state: EquityTaperUiState,
    viewModel: EquityTaperViewModel,
    context: Context,
    onOpenNewLoan: () -> Unit,
    onOpenAddRefi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        val loan = state.activeLoan
        val summary = state.summary
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            loan == null || summary == null -> {
                EmptyLoanState(onAddLoan = onOpenNewLoan)
            }
            else -> {
                SplitPaneInspectorContent(
                    state = state,
                    loan = loan,
                    summary = summary,
                    viewModel = viewModel,
                    onOpenNewLoan = onOpenNewLoan,
                    onOpenAddRefi = onOpenAddRefi,
                    onExportCsv = {
                        viewModel.exportCsvAsync(context) { file ->
                            shareExportFile(
                                context,
                                file,
                                "text/csv",
                                context.getString(R.string.share_csv_title),
                            )
                        }
                    },
                    onExportPdf = {
                        viewModel.exportPdfAsync(context) { file ->
                            shareExportFile(
                                context,
                                file,
                                "application/pdf",
                                context.getString(R.string.share_pdf_title),
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun EquityDialogsAndSheets(
    state: EquityTaperUiState,
    viewModel: EquityTaperViewModel,
    context: Context,
    showCreateLoanDialog: Boolean,
    onDismissCreateLoan: () -> Unit,
    showAddRefiDialog: Boolean,
    onDismissAddRefi: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val jsonExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val payload = viewModel.exportBackupJsonString()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(payload.toByteArray(Charsets.UTF_8))
                    }
                }
            }
        }
    }
    val jsonImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        readBoundedText(input, CsvAmortizationCodec.MAX_IMPORT_BYTES + 1)
                    }
                }
                if (text != null) {
                    viewModel.importBackupJsonString(text)
                }
            }
        }
    }

    if (showCreateLoanDialog) {
        CreateLoanDialog(onDismiss = onDismissCreateLoan, onCreate = { viewModel.saveLoan(it) })
    }
    if (showAddRefiDialog) {
        AddRefiScenarioDialog(onDismiss = onDismissAddRefi, onCreate = { viewModel.saveRefiScenario(it) })
    }
    if (state.showPaywallSheet) {
        ProPaywallSheet(
            billing = state.billing,
            onDismiss = { viewModel.setPaywallVisible(false) },
            onPurchase = { act, plan -> viewModel.launchPurchase(act, plan) },
            onRestore = { viewModel.restorePurchases() },
        )
    }
    if (state.showSettingsSheet) {
        SettingsAndSyncSheet(
            prefs = state.prefs,
            auth = state.auth,
            isPro = state.isPro,
            isSyncing = state.isSyncing,
            onDismiss = { viewModel.setSettingsVisible(false) },
            onThemeChange = { viewModel.setThemePreference(it) },
            onDynamicColorChange = { viewModel.setDynamicColor(it) },
            onDebugProChange = { viewModel.setDebugProPreview(it) },
            onSignInGoogle = { viewModel.signInWithGoogle(context) },
            onSignOut = { viewModel.signOut() },
            onSyncNow = { viewModel.syncCloudNow() },
            onExportJsonBackup = { jsonExportLauncher.launch("equitytaper-backup.json") },
            onImportJsonBackup = { jsonImportLauncher.launch(arrayOf("application/json", "text/plain")) },
        )
    }
}

@Composable
private fun SplitPaneInspectorContent(
    state: EquityTaperUiState,
    loan: MortgageInput,
    summary: AmortizationSummary,
    viewModel: EquityTaperViewModel,
    onOpenNewLoan: () -> Unit,
    onOpenAddRefi: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideSplitPane = maxWidth >= 600.dp
        val isShortViewport = maxHeight < 660.dp
        if (isWideSplitPane) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(
                    modifier = Modifier
                        .weight(0.48f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    BlueprintTelemetryCard(
                        summary = summary,
                        inspectedMonth = state.inspectedMonth,
                        onScrubMonth = { viewModel.scrubToMonth(it) },
                    )
                }
                Column(modifier = Modifier.weight(0.52f).fillMaxHeight()) {
                    WorkbenchSwitcherStrip(state.activePane) { viewModel.selectPane(it) }
                    Spacer(modifier = Modifier.height(8.dp))
                    WorkbenchPaneBody(
                        state, loan, summary, viewModel, onOpenNewLoan,
                        onOpenAddRefi, onExportCsv, onExportPdf, Modifier.weight(1f),
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                val compactScrollModifier = if (isShortViewport) {
                    Modifier.weight(0.44f, fill = false).verticalScroll(rememberScrollState())
                } else {
                    Modifier
                }
                Column(modifier = compactScrollModifier) {
                    BlueprintTelemetryCard(
                        summary = summary,
                        inspectedMonth = state.inspectedMonth,
                        onScrubMonth = { viewModel.scrubToMonth(it) },
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                WorkbenchSwitcherStrip(state.activePane) { viewModel.selectPane(it) }
                Spacer(modifier = Modifier.height(6.dp))
                WorkbenchPaneBody(
                    state, loan, summary, viewModel, onOpenNewLoan,
                    onOpenAddRefi, onExportCsv, onExportPdf, Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun WorkbenchSwitcherStrip(
    activePane: WorkbenchPane,
    onSelectPane: (WorkbenchPane) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WorkbenchPane.entries.forEach { pane ->
            val labelRes = when (pane) {
                WorkbenchPane.CURTAIL -> R.string.tab_curtail
                WorkbenchPane.SCHEDULE -> R.string.tab_schedule
                WorkbenchPane.REFI -> R.string.tab_refi_ai
                WorkbenchPane.LOANS -> R.string.tab_loans
            }
            FilterChip(
                selected = activePane == pane,
                onClick = { onSelectPane(pane) },
                label = { Text(stringResource(labelRes), maxLines = 1, softWrap = false) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("pane_tab_${pane.name}"),
            )
        }
    }
}

@Composable
private fun WorkbenchPaneBody(
    state: EquityTaperUiState,
    loan: MortgageInput,
    summary: AmortizationSummary,
    viewModel: EquityTaperViewModel,
    onOpenNewLoan: () -> Unit,
    onOpenAddRefi: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state.activePane) {
        WorkbenchPane.CURTAIL -> CurtailmentWorkbenchPane(
            loan = loan,
            summary = summary,
            lumpSumDraftCents = state.lumpSumDraftCents,
            lumpSumMonthDraft = state.lumpSumMonthDraft,
            lumpSumRecastDraft = state.lumpSumRecastDraft,
            onExtraMonthlyChange = { viewModel.updateExtraMonthlyDraft(it) },
            onExtraMonthlyCommit = { viewModel.commitExtraMonthly() },
            onCadenceChange = { viewModel.setPaymentCadence(it) },
            onLumpSumDraftChange = { amt, mo, recast -> viewModel.updateLumpSumDraft(amt, mo, recast) },
            onApplyLumpSum = { viewModel.addLumpSumCurtailment() },
            onRemoveLumpSum = { viewModel.removeLumpSumCurtailment(it) },
            modifier = modifier,
        )
        WorkbenchPane.SCHEDULE -> ScheduleLedgerPane(
            summary = summary,
            inspectedMonth = state.inspectedMonth,
            isPro = state.isPro,
            onSelectMonth = { viewModel.scrubToMonth(it) },
            onExportCsv = onExportCsv,
            onExportPdf = onExportPdf,
            modifier = modifier,
        )
        WorkbenchPane.REFI -> RefiMatrixPane(
            inspectedMonth = state.inspectedMonth,
            refiEvaluations = state.refiEvaluations,
            isPro = state.isPro,
            isAiParsing = state.isAiParsing,
            aiParseResult = state.aiParseResult,
            onOpenAddRefi = onOpenAddRefi,
            onDeleteRefi = { viewModel.deleteRefiScenario(it) },
            onParseDisclosure = { text, bmp -> viewModel.parseClosingDisclosure(text, bmp) },
            onApplyParsedRefi = { viewModel.applyParsedDisclosureAsRefi(it) },
            onUpgradePro = { viewModel.setPaywallVisible(true) },
            modifier = modifier,
        )
        WorkbenchPane.LOANS -> LoanPortfolioPane(
            loans = state.loans,
            activeLoanId = loan.id,
            onSelectLoan = { viewModel.selectLoan(it) },
            onOpenNewLoan = onOpenNewLoan,
            onDeleteLoan = { viewModel.deleteLoan(it) },
            modifier = modifier,
        )
    }
}

@Composable
private fun EmptyLoanState(onAddLoan: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.empty_no_loan_title), style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.empty_no_loan_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onAddLoan,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("button_empty_add_loan"),
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.action_add_mortgage))
        }
    }
}

private fun readBoundedText(input: InputStream, maxBytes: Int): String {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(4096)
    var total = 0
    while (total < maxBytes) {
        val read = input.read(buffer, 0, minOf(buffer.size, maxBytes - total))
        if (read <= 0) break
        out.write(buffer, 0, read)
        total += read
    }
    return out.toString(Charsets.UTF_8.name())
}

private fun shareExportFile(
    context: Context,
    file: File,
    mimeType: String,
    chooserTitle: String,
) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, chooserTitle)) }
}
