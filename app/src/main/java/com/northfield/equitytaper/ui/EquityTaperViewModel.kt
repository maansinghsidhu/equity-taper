package com.northfield.equitytaper.ui

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.savedstate.SavedStateRegistryOwner
import com.northfield.equitytaper.EquityTaperApplication
import com.northfield.equitytaper.data.billing.AppTier
import com.northfield.equitytaper.data.billing.BillingUiState
import com.northfield.equitytaper.data.billing.EntitlementRepository
import com.northfield.equitytaper.data.billing.ProPlanId
import com.northfield.equitytaper.data.firebase.AuthAccountState
import com.northfield.equitytaper.data.firebase.ClosingDisclosureParserRepository
import com.northfield.equitytaper.data.firebase.CloudSyncRepository
import com.northfield.equitytaper.data.firebase.FirebaseAuthManager
import com.northfield.equitytaper.data.local.EquityTaperRepository
import com.northfield.equitytaper.data.local.ThemePreference
import com.northfield.equitytaper.data.local.UserPreferencesRepository
import com.northfield.equitytaper.data.local.UserPreferencesState
import com.northfield.equitytaper.domain.engine.CsvAmortizationCodec
import com.northfield.equitytaper.domain.engine.MortgageAmortizationEngine
import com.northfield.equitytaper.domain.engine.PdfReportExporter
import com.northfield.equitytaper.domain.model.AmortizationSummary
import com.northfield.equitytaper.domain.model.ClosingDisclosureParseResult
import com.northfield.equitytaper.domain.model.LumpSumCurtailment
import com.northfield.equitytaper.domain.model.MortgageInput
import com.northfield.equitytaper.domain.model.PaymentCadence
import com.northfield.equitytaper.domain.model.RefiEvaluation
import com.northfield.equitytaper.domain.model.RefiScenarioInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class WorkbenchPane {
    CURTAIL,
    SCHEDULE,
    REFI,
    LOANS,
}

data class EquityTaperUiState(
    val isLoading: Boolean = true,
    val loans: List<MortgageInput> = emptyList(),
    val activeLoan: MortgageInput? = null,
    val summary: AmortizationSummary? = null,
    val inspectedMonth: Int = 12,
    val activePane: WorkbenchPane = WorkbenchPane.CURTAIL,
    val extraMonthlyDraftCents: Long? = null,
    val lumpSumDraftCents: Long = 10_000_00L,
    val lumpSumMonthDraft: Int = 12,
    val lumpSumRecastDraft: Boolean = true,
    val refiEvaluations: List<RefiEvaluation> = emptyList(),
    val billing: BillingUiState = BillingUiState(),
    val prefs: UserPreferencesState = UserPreferencesState(),
    val auth: AuthAccountState = AuthAccountState(),
    val aiParseResult: ClosingDisclosureParseResult? = null,
    val isAiParsing: Boolean = false,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
) {
    val isPro: Boolean
        get() = billing.activeTier == AppTier.PRO
}

private data class DraftSimState(
    val inspectedMonth: Int = 12,
    val activePane: WorkbenchPane = WorkbenchPane.CURTAIL,
    val extraMonthlyDraftCents: Long? = null,
    val lumpSumDraftCents: Long = 10_000_00L,
    val lumpSumMonthDraft: Int = 12,
    val lumpSumRecastDraft: Boolean = true,
)

private data class OverlayState(
    val aiParseResult: ClosingDisclosureParseResult? = null,
    val isAiParsing: Boolean = false,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val isLoading: Boolean = true,
)

data class EquityTaperServices(
    val repo: EquityTaperRepository,
    val prefsRepo: UserPreferencesRepository,
    val entitlementRepo: EntitlementRepository,
    val authManager: FirebaseAuthManager,
    val cloudSyncRepo: CloudSyncRepository,
    val parserRepo: ClosingDisclosureParserRepository,
)

@OptIn(ExperimentalCoroutinesApi::class)
class EquityTaperViewModel(
    private val services: EquityTaperServices,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {

    private val repo get() = services.repo
    private val prefsRepo get() = services.prefsRepo
    private val entitlementRepo get() = services.entitlementRepo
    private val authManager get() = services.authManager
    private val cloudSyncRepo get() = services.cloudSyncRepo
    private val parserRepo get() = services.parserRepo

    private val draftSim = MutableStateFlow(
        DraftSimState(
            inspectedMonth = savedStateHandle[KEY_INSPECTED_MONTH] ?: 12,
            activePane = savedStateHandle.get<String>(KEY_ACTIVE_PANE)
                ?.let { runCatching { WorkbenchPane.valueOf(it) }.getOrNull() }
                ?: WorkbenchPane.CURTAIL,
            lumpSumDraftCents = savedStateHandle[KEY_LUMP_SUM_CENTS] ?: 10_000_00L,
            lumpSumMonthDraft = savedStateHandle[KEY_LUMP_SUM_MONTH] ?: 12,
            lumpSumRecastDraft = savedStateHandle[KEY_LUMP_SUM_RECAST] ?: true,
        ),
    )
    private val overlay = MutableStateFlow(OverlayState())

    private val activeLoanAndScenarios = combine(
        repo.loansFlow,
        prefsRepo.preferencesFlow,
    ) { loans, pref ->
        val active = loans.firstOrNull { it.id == pref.activeLoanId } ?: loans.firstOrNull()
        Triple(loans, active, pref)
    }.flatMapLatest { (loans, active, pref) ->
        if (active == null) {
            flowOf(Pair(Triple(loans, active, pref), emptyList<RefiScenarioInput>()))
        } else {
            repo.observeRefiScenarios(active.id).combine(flowOf(Unit)) { scenarios, _ ->
                Pair(Triple(loans, active, pref), scenarios)
            }
        }
    }

    val uiState: StateFlow<EquityTaperUiState> = combine(
        activeLoanAndScenarios,
        draftSim,
        entitlementRepo.state,
        authManager.authState,
        overlay,
    ) { (loanTuple, scenarios), draft, billing, auth, ov ->
        val (loans, active, pref) = loanTuple
        val effectiveLoan = active?.let { loan ->
            val extra = draft.extraMonthlyDraftCents ?: loan.extraMonthlyCents
            loan.copy(extraMonthlyCents = extra)
        }
        val summary = effectiveLoan?.let { MortgageAmortizationEngine.generateSummary(it) }
        val maxMonth = (summary?.rows?.size ?: 1).coerceAtLeast(1)
        val clampedMonth = draft.inspectedMonth.coerceIn(1, maxMonth)
        val refis = if (effectiveLoan != null && summary != null) {
            scenarios.map { sc ->
                MortgageAmortizationEngine.evaluateRefiScenario(
                    currentLoan = effectiveLoan,
                    summary = summary,
                    inspectionMonth = clampedMonth,
                    scenario = sc,
                )
            }
        } else {
            emptyList()
        }

        EquityTaperUiState(
            isLoading = ov.isLoading,
            loans = loans,
            activeLoan = effectiveLoan,
            summary = summary,
            inspectedMonth = clampedMonth,
            activePane = draft.activePane,
            extraMonthlyDraftCents = draft.extraMonthlyDraftCents,
            lumpSumDraftCents = draft.lumpSumDraftCents,
            lumpSumMonthDraft = draft.lumpSumMonthDraft.coerceIn(1, maxMonth),
            lumpSumRecastDraft = draft.lumpSumRecastDraft,
            refiEvaluations = refis,
            billing = billing,
            prefs = pref,
            auth = auth,
            aiParseResult = ov.aiParseResult,
            isAiParsing = ov.isAiParsing,
            isSyncing = ov.isSyncing,
            statusMessage = ov.statusMessage ?: billing.statusMessage,
            showPaywallSheet = ov.showPaywallSheet,
            showSettingsSheet = ov.showSettingsSheet,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EquityTaperUiState(),
    )

    init {
        viewModelScope.launch {
            repo.ensureSeededOnFirstLaunch()
            overlay.value = overlay.value.copy(isLoading = false)
        }
    }

    fun selectPane(pane: WorkbenchPane) {
        savedStateHandle[KEY_ACTIVE_PANE] = pane.name
        draftSim.value = draftSim.value.copy(activePane = pane)
    }

    fun scrubToMonth(monthIndex: Int) {
        val clamped = monthIndex.coerceAtLeast(1)
        savedStateHandle[KEY_INSPECTED_MONTH] = clamped
        draftSim.value = draftSim.value.copy(inspectedMonth = clamped)
    }

    fun updateExtraMonthlyDraft(cents: Long) {
        draftSim.value = draftSim.value.copy(extraMonthlyDraftCents = cents.coerceAtLeast(0L))
    }

    fun commitExtraMonthly() {
        val current = uiState.value.activeLoan ?: return
        val draftExtra = draftSim.value.extraMonthlyDraftCents ?: return
        viewModelScope.launch {
            repo.saveLoan(current.copy(extraMonthlyCents = draftExtra))
            draftSim.value = draftSim.value.copy(extraMonthlyDraftCents = null)
        }
    }

    fun setPaymentCadence(cadence: PaymentCadence) {
        val current = uiState.value.activeLoan ?: return
        viewModelScope.launch {
            repo.saveLoan(current.copy(paymentCadence = cadence))
        }
    }

    fun updateLumpSumDraft(amountCents: Long? = null, monthIndex: Int? = null, recast: Boolean? = null) {
        val current = draftSim.value
        val nextAmount = amountCents?.coerceAtLeast(0L) ?: current.lumpSumDraftCents
        val nextMonth = monthIndex?.coerceAtLeast(1) ?: current.lumpSumMonthDraft
        val nextRecast = recast ?: current.lumpSumRecastDraft
        savedStateHandle[KEY_LUMP_SUM_CENTS] = nextAmount
        savedStateHandle[KEY_LUMP_SUM_MONTH] = nextMonth
        savedStateHandle[KEY_LUMP_SUM_RECAST] = nextRecast
        draftSim.value = current.copy(
            lumpSumDraftCents = nextAmount,
            lumpSumMonthDraft = nextMonth,
            lumpSumRecastDraft = nextRecast,
        )
    }

    fun addLumpSumCurtailment() {
        val current = uiState.value.activeLoan ?: return
        val draft = draftSim.value
        if (draft.lumpSumDraftCents <= 0L) return
        val label = if (draft.lumpSumRecastDraft) {
            "Month ${draft.lumpSumMonthDraft} Recast"
        } else {
            "Month ${draft.lumpSumMonthDraft} Curtailment"
        }
        val newEvent = LumpSumCurtailment(
            id = UUID.randomUUID().toString(),
            monthIndex = draft.lumpSumMonthDraft,
            amountCents = draft.lumpSumDraftCents,
            recastPayment = draft.lumpSumRecastDraft,
            label = label,
        )
        viewModelScope.launch {
            repo.saveLoan(current.copy(lumpSums = current.lumpSums + newEvent))
            overlay.value = overlay.value.copy(statusMessage = "Applied $label")
        }
    }

    fun removeLumpSumCurtailment(eventId: String) {
        val current = uiState.value.activeLoan ?: return
        viewModelScope.launch {
            repo.saveLoan(current.copy(lumpSums = current.lumpSums.filterNot { it.id == eventId }))
        }
    }

    fun selectLoan(loanId: String) {
        viewModelScope.launch {
            prefsRepo.setActiveLoanId(loanId)
            draftSim.value = draftSim.value.copy(extraMonthlyDraftCents = null, inspectedMonth = 12)
        }
    }

    fun saveLoan(loan: MortgageInput) {
        viewModelScope.launch {
            repo.saveLoan(loan)
            draftSim.value = draftSim.value.copy(extraMonthlyDraftCents = null)
            overlay.value = overlay.value.copy(statusMessage = "Saved ${loan.name}")
        }
    }

    fun deleteLoan(loanId: String) {
        viewModelScope.launch {
            repo.deleteLoan(loanId)
            overlay.value = overlay.value.copy(statusMessage = "Loan deleted.")
        }
    }

    fun saveRefiScenario(scenario: RefiScenarioInput) {
        val loanId = uiState.value.activeLoan?.id ?: return
        viewModelScope.launch {
            repo.saveRefiScenario(loanId, scenario)
            overlay.value = overlay.value.copy(statusMessage = "Saved refi quote: ${scenario.lenderName}")
        }
    }

    fun deleteRefiScenario(scenarioId: String) {
        viewModelScope.launch {
            repo.deleteRefiScenario(scenarioId)
        }
    }

    fun parseClosingDisclosure(rawText: String, bitmap: Bitmap? = null) {
        if (!uiState.value.isPro) {
            overlay.value = overlay.value.copy(showPaywallSheet = true)
            return
        }
        viewModelScope.launch {
            overlay.value = overlay.value.copy(isAiParsing = true, statusMessage = null)
            val parsed = withContext(Dispatchers.IO) {
                parserRepo.parseDocument(rawText, bitmap)
            }
            cloudSyncRepo.recordAiParseAudit(parsed)
            overlay.value = overlay.value.copy(
                isAiParsing = false,
                aiParseResult = parsed,
                statusMessage = "Parsed ${parsed.lenderName} (${parsed.sourceMode.name})",
            )
        }
    }

    fun applyParsedDisclosureAsRefi(parsed: ClosingDisclosureParseResult) {
        val scenario = RefiScenarioInput(
            id = UUID.randomUUID().toString(),
            lenderName = parsed.lenderName,
            newRateBps = parsed.aprBps,
            newTermMonths = parsed.termMonths,
            closingCostsCents = parsed.totalClosingCostsCents,
            discountPointsBps = if (parsed.principalCents > 0L) {
                ((parsed.discountPointsCents * 10_000L) / parsed.principalCents).toInt()
            } else {
                0
            },
            rollClosingCostsIntoLoan = false,
        )
        saveRefiScenario(scenario)
    }

    fun exportCsvAsync(context: Context, onReady: (File) -> Unit) {
        val loan = uiState.value.activeLoan
        val summary = uiState.value.summary
        if (loan == null || summary == null) return
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                val csv = CsvAmortizationCodec.exportScheduleCsv(loan.name, summary)
                val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                File(dir, "EquityTaper_Schedule.csv").apply { writeText(csv, Charsets.UTF_8) }
            }
            overlay.value = overlay.value.copy(statusMessage = "Exported ${summary.rows.size}-month CSV.")
            onReady(file)
        }
    }

    fun exportPdfAsync(context: Context, onReady: (File) -> Unit) {
        val loan = uiState.value.activeLoan
        val summary = uiState.value.summary
        val refis = uiState.value.refiEvaluations
        when {
            !uiState.value.isPro -> {
                overlay.value = overlay.value.copy(showPaywallSheet = true)
            }
            loan != null && summary != null -> {
                viewModelScope.launch {
                    val file = withContext(Dispatchers.IO) {
                        PdfReportExporter.generateBrandedReport(
                            context = context,
                            loan = loan,
                            summary = summary,
                            refiEvaluations = refis,
                        )
                    }
                    overlay.value = overlay.value.copy(statusMessage = "Generated Branded PDF Dossier.")
                    onReady(file)
                }
            }
        }
    }

    suspend fun exportBackupJsonString(): String = withContext(Dispatchers.IO) {
        repo.exportBackupJson()
    }

    fun importBackupJsonString(rawJson: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { repo.importBackupJson(rawJson) }
            overlay.value = overlay.value.copy(
                statusMessage = result.fold(
                    onSuccess = { count -> "Imported $count loan(s) from backup." },
                    onFailure = { err -> err.localizedMessage ?: "Invalid backup JSON." },
                ),
            )
        }
    }

    fun setPaywallVisible(visible: Boolean) {
        overlay.value = overlay.value.copy(showPaywallSheet = visible)
    }

    fun setSettingsVisible(visible: Boolean) {
        overlay.value = overlay.value.copy(showSettingsSheet = visible)
    }

    fun launchPurchase(activity: Activity, plan: ProPlanId) {
        entitlementRepo.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        entitlementRepo.restorePurchases()
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch {
            entitlementRepo.setDebugProPreview(enabled)
        }
    }

    fun setThemePreference(mode: ThemePreference) {
        viewModelScope.launch { prefsRepo.setThemePreference(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setUseDynamicColor(enabled) }
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            val result = authManager.signInWithGoogle(activityContext)
            overlay.value = overlay.value.copy(
                statusMessage = result.fold(
                    onSuccess = { "Signed in as ${it.email ?: it.uid}" },
                    onFailure = { it.localizedMessage ?: "Google Sign-In unavailable." },
                ),
            )
        }
    }

    fun signOut() {
        authManager.signOut()
        overlay.value = overlay.value.copy(statusMessage = "Signed out of cloud sync.")
    }

    fun syncCloudNow() {
        if (!uiState.value.isPro) {
            overlay.value = overlay.value.copy(showPaywallSheet = true)
            return
        }
        viewModelScope.launch {
            overlay.value = overlay.value.copy(isSyncing = true)
            val result = withContext(Dispatchers.IO) { cloudSyncRepo.syncToCloud() }
            overlay.value = overlay.value.copy(
                isSyncing = false,
                statusMessage = result.fold(
                    onSuccess = { count -> "Synced $count loan(s) to Cloud Firestore." },
                    onFailure = { err -> err.localizedMessage ?: "Cloud sync unavailable offline." },
                ),
            )
        }
    }

    fun clearStatusMessage() {
        overlay.value = overlay.value.copy(statusMessage = null)
        entitlementRepo.clearStatusMessage()
    }

    class Factory(
        private val app: EquityTaperApplication,
        owner: SavedStateRegistryOwner,
    ) : AbstractSavedStateViewModelFactory(owner, null) {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(key: String, modelClass: Class<T>, handle: SavedStateHandle): T =
            EquityTaperViewModel(
                services = EquityTaperServices(
                    repo = app.mortgageRepository,
                    prefsRepo = app.preferencesRepository,
                    entitlementRepo = app.entitlementRepository,
                    authManager = app.authManager,
                    cloudSyncRepo = app.cloudSyncRepository,
                    parserRepo = app.disclosureParserRepository,
                ),
                savedStateHandle = handle,
            ) as T
    }

    companion object {
        private const val KEY_ACTIVE_PANE = "active_pane"
        private const val KEY_INSPECTED_MONTH = "inspected_month"
        private const val KEY_LUMP_SUM_CENTS = "lump_sum_cents"
        private const val KEY_LUMP_SUM_MONTH = "lump_sum_month"
        private const val KEY_LUMP_SUM_RECAST = "lump_sum_recast"
    }
}
