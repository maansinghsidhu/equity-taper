package com.northfield.equitytaper.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.northfield.equitytaper.data.billing.AppTier
import com.northfield.equitytaper.data.billing.PlayBillingEntitlementRepository
import com.northfield.equitytaper.data.firebase.ClosingDisclosureParserRepository
import com.northfield.equitytaper.data.local.UserPreferencesRepository
import com.northfield.equitytaper.domain.model.ParseSourceMode
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndAiFallbackTest {

    @Test
    fun `closing disclosure deterministic parser extracts terms offline`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val parser = ClosingDisclosureParserRepository(context)
        val result = parser.parseDocument(ClosingDisclosureParserRepository.SAMPLE_CLOSING_DISCLOSURE_TEXT)
        assertEquals(ParseSourceMode.OFFLINE_PREVIEW, result.sourceMode)
        assertEquals(385_000_00L, result.principalCents)
        assertEquals(550, result.aprBps)
        assertEquals(360, result.termMonths)
        assertEquals(465_00L, result.monthlyEscrowCents)
        assertEquals(4_620_00L, result.totalClosingCostsCents)
        assertTrue(result.lenderName.contains("Meridian"))
    }

    @Test
    fun `debug pro preview toggles app tier without play billing connection`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = UserPreferencesRepository(context)
        val entitlement = PlayBillingEntitlementRepository(context, prefs)
        assertEquals(AppTier.FREE, entitlement.state.value.activeTier)
        entitlement.setDebugProPreview(true)
        assertTrue(prefs.getSnapshot().debugProPreview)
    }
}
