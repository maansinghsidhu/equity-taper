package com.northfield.equitytaper.ui

import android.app.Activity
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.equitytaper.data.billing.AppTier
import com.northfield.equitytaper.data.billing.BillingUiState
import com.northfield.equitytaper.data.billing.EntitlementRepository
import com.northfield.equitytaper.data.billing.ProPlanId
import com.northfield.equitytaper.data.firebase.ClosingDisclosureParserRepository
import com.northfield.equitytaper.data.firebase.CloudSyncRepository
import com.northfield.equitytaper.data.firebase.FirebaseAuthManager
import com.northfield.equitytaper.data.local.EquityTaperDatabase
import com.northfield.equitytaper.data.local.EquityTaperRepository
import com.northfield.equitytaper.data.local.UserPreferencesRepository
import com.northfield.equitytaper.ui.theme.EquityTaperTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class EquityTaperUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var testDb: EquityTaperDatabase? = null

    @After
    fun tearDown() {
        testDb?.close()
    }

    private class FakeEntitlementRepository : EntitlementRepository {
        private val _state = MutableStateFlow(BillingUiState())
        override val state: StateFlow<BillingUiState> = _state
        override fun refreshPurchases() = Unit
        override fun launchPurchase(activity: Activity, plan: ProPlanId) = Unit
        override fun restorePurchases() = Unit
        override suspend fun setDebugProPreview(enabled: Boolean) {
            _state.value = _state.value.copy(
                activeTier = if (enabled) AppTier.PRO else AppTier.FREE,
                isDebugPreviewEnabled = enabled,
            )
        }
        override fun clearStatusMessage() = Unit
    }

    private fun buildViewModel(): EquityTaperViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = UserPreferencesRepository(context)
        runBlocking { prefs.clearAll() }
        val db = Room.inMemoryDatabaseBuilder(context, EquityTaperDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        testDb = db
        val repo = EquityTaperRepository(db.mortgageDao(), prefs)
        val auth = FirebaseAuthManager(context)
        val sync = CloudSyncRepository(context, repo, auth, prefs)
        val parser = ClosingDisclosureParserRepository(context)
        return EquityTaperViewModel(
            services = EquityTaperServices(
                repo = repo,
                prefsRepo = prefs,
                entitlementRepo = FakeEntitlementRepository(),
                authManager = auth,
                cloudSyncRepo = sync,
                parserRepo = parser,
            ),
        )
    }

    private fun waitForTelemetryLoaded() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("telemetry_months_shaved")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    @Test
    fun `cold start renders telemetry canvas and switches across workbench panes`() {
        val vm = buildViewModel()
        composeRule.setContent {
            EquityTaperTheme {
                EquityTaperScreen(viewModel = vm)
            }
        }

        waitForTelemetryLoaded()
        composeRule.onNodeWithTag("telemetry_months_shaved").assertIsDisplayed()
        composeRule.onNodeWithTag("amortization_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("button_apply_lump_sum").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("pane_tab_SCHEDULE").performClick()
        composeRule.onNodeWithTag("button_export_csv").assertIsDisplayed()

        composeRule.onNodeWithTag("pane_tab_REFI").performClick()
        composeRule.onNodeWithTag("button_parse_disclosure").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("pane_tab_LOANS").performClick()
        composeRule.onNodeWithTag("button_add_loan").assertIsDisplayed()
    }

    @Test
    fun `pro preview unlocks closing disclosure parser in refi pane`() {
        val vm = buildViewModel()
        composeRule.setContent {
            EquityTaperTheme {
                EquityTaperScreen(viewModel = vm)
            }
        }
        waitForTelemetryLoaded()
        vm.setDebugProPreview(true)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("pane_tab_REFI").performClick()
        composeRule.onNodeWithTag("button_parse_disclosure").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Add Parsed Terms to Refi Matrix")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithText("Add Parsed Terms to Refi Matrix").performScrollTo().assertIsDisplayed()
    }
}
