package com.northfield.equitytaper.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EquityTaperUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeEntitlementRepository : EntitlementRepository {
        private val _state = MutableStateFlow(BillingUiState())
        override val state: StateFlow<BillingUiState> = _state
        override fun refreshPurchases() = Unit
        override fun launchPurchase(activity: android.app.Activity, plan: ProPlanId) = Unit
        override fun restorePurchases() = Unit
        override suspend fun setDebugProPreview(enabled: Boolean) {
            _state.value = _state.value.copy(
                activeTier = if (enabled) AppTier.PRO else AppTier.FREE,
                isDebugPreviewEnabled = enabled,
            )
        }
    }

    private fun buildViewModel(): EquityTaperViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = UserPreferencesRepository(context)
        val db = EquityTaperDatabase.getInstance(context)
        val repo = EquityTaperRepository(db.mortgageDao(), prefs)
        val auth = FirebaseAuthManager(context)
        val sync = CloudSyncRepository(context, repo, auth, prefs)
        val parser = ClosingDisclosureParserRepository(context)
        return EquityTaperViewModel(
            repo = repo,
            prefsRepo = prefs,
            entitlementRepo = FakeEntitlementRepository(),
            authManager = auth,
            cloudSyncRepo = sync,
            parserRepo = parser,
        )
    }

    @Test
    fun `cold start renders telemetry canvas and switches across workbench panes`() {
        val vm = buildViewModel()
        composeRule.setContent {
            EquityTaperTheme {
                EquityTaperScreen(viewModel = vm)
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("telemetry_months_shaved").assertIsDisplayed()
        composeRule.onNodeWithTag("amortization_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("button_apply_lump_sum").assertIsDisplayed()

        composeRule.onNodeWithTag("pane_tab_SCHEDULE").performClick()
        composeRule.onNodeWithTag("button_export_csv").assertIsDisplayed()

        composeRule.onNodeWithTag("pane_tab_REFI").performClick()
        composeRule.onNodeWithTag("button_parse_disclosure").assertIsDisplayed()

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
        composeRule.waitForIdle()
        vm.setDebugProPreview(true)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("pane_tab_REFI").performClick()
        composeRule.onNodeWithTag("button_parse_disclosure").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Add Parsed Terms to Refi Matrix").assertIsDisplayed()
    }
}
