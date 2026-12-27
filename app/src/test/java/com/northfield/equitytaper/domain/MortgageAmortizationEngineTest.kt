package com.northfield.equitytaper.domain

import com.northfield.equitytaper.domain.engine.MortgageAmortizationEngine
import com.northfield.equitytaper.domain.model.LumpSumCurtailment
import com.northfield.equitytaper.domain.model.MortgageInput
import com.northfield.equitytaper.domain.model.PaymentCadence
import com.northfield.equitytaper.domain.model.RateType
import com.northfield.equitytaper.domain.model.RefiScenarioInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MortgageAmortizationEngineTest {

    @Test
    fun `standard 30y fixed 400k at 6_50 percent computes exact monthly P and I`() {
        val pi = MortgageAmortizationEngine.calculateMonthlyPAndICents(
            principalCents = 400_000_00L,
            annualRateBps = 650,
            termMonths = 360,
        )
        assertEquals(252_827L, pi)
    }

    @Test
    fun `biweekly cadence and extra monthly shave months and interest`() {
        val base = MortgageInput(
            id = "loan-1",
            name = "Test",
            principalCents = 400_000_00L,
            homeValueCents = 500_000_00L,
            annualRateBps = 650,
            termMonths = 360,
            paymentCadence = PaymentCadence.BIWEEKLY,
            extraMonthlyCents = 200_00L,
        )
        val summary = MortgageAmortizationEngine.generateSummary(base)
        assertEquals(360, summary.baselineMonths)
        assertTrue(summary.acceleratedMonths < 270)
        assertTrue(summary.monthsShaved > 90)
        assertTrue(summary.interestSavedCents > 100_000_00L)
        assertEquals(0L, summary.rows.last().endingBalanceCents)
    }

    @Test
    fun `lump sum with recast lowers required scheduled P and I`() {
        val loan = MortgageInput(
            id = "loan-recast",
            name = "Recast Test",
            principalCents = 300_000_00L,
            homeValueCents = 400_000_00L,
            annualRateBps = 600,
            termMonths = 360,
            lumpSums = listOf(
                LumpSumCurtailment(
                    id = "ls-1",
                    monthIndex = 12,
                    amountCents = 60_000_00L,
                    recastPayment = true,
                ),
            ),
        )
        val summary = MortgageAmortizationEngine.generateSummary(loan)
        assertNotNull(summary.recastMonthlyPAndICents)
        assertTrue(summary.recastMonthlyPAndICents!! < summary.baselineMonthlyPAndICents)
        assertTrue(summary.rows[11].recastApplied)
    }

    @Test
    fun `pmi auto drop stops pmi at 78 percent LTV`() {
        val loan = MortgageInput(
            id = "loan-pmi",
            name = "PMI Test",
            principalCents = 450_000_00L,
            homeValueCents = 500_000_00L,
            annualRateBps = 600,
            termMonths = 360,
            pmiMonthlyCents = 200_00L,
            pmiAutoDrop = true,
            extraMonthlyCents = 500_00L,
        )
        val summary = MortgageAmortizationEngine.generateSummary(loan)
        assertNotNull(summary.eightyPercentLtvMonth)
        assertNotNull(summary.pmiDroppedMonth)
        assertTrue(summary.pmiDroppedMonth!! >= summary.eightyPercentLtvMonth!!)
        assertEquals(0L, summary.rows[summary.pmiDroppedMonth!! - 1].pmiCents)
        assertTrue(summary.pmiSavedCents > 0L)
    }

    @Test
    fun `arm 5_1 steps rate at month 61 and respects cap`() {
        val loan = MortgageInput(
            id = "loan-arm",
            name = "ARM 5/1",
            principalCents = 350_000_00L,
            homeValueCents = 450_000_00L,
            annualRateBps = 500,
            termMonths = 360,
            rateType = RateType.ARM_5_1,
            armAdjustmentCapBps = 200,
            armAnnualStepBps = 100,
        )
        val summary = MortgageAmortizationEngine.generateSummary(loan)
        assertEquals(500, summary.rows[59].effectiveRateBps)
        assertEquals(600, summary.rows[60].effectiveRateBps)
        assertEquals(700, summary.rows[72].effectiveRateBps)
        assertEquals(700, summary.rows[100].effectiveRateBps)
    }

    @Test
    fun `refi breakeven finds npv month for lower rate and returns null for worse rate`() {
        val loan = MortgageInput(
            id = "loan-refi",
            name = "Refi Base",
            principalCents = 400_000_00L,
            homeValueCents = 500_000_00L,
            annualRateBps = 700,
            termMonths = 360,
        )
        val summary = MortgageAmortizationEngine.generateSummary(loan)
        val goodRefi = MortgageAmortizationEngine.evaluateRefiScenario(
            currentLoan = loan,
            summary = summary,
            inspectionMonth = 12,
            scenario = RefiScenarioInput(
                id = "r1",
                lenderName = "Good CU",
                newRateBps = 550,
                newTermMonths = 348,
                closingCostsCents = 4_000_00L,
                discountPointsBps = 0,
            ),
        )
        assertTrue(goodRefi.monthlySavingsCents > 300_00L)
        assertNotNull(goodRefi.npvBreakevenMonth)
        assertTrue(goodRefi.netNpvSavingsCents > 0L)

        val badRefi = MortgageAmortizationEngine.evaluateRefiScenario(
            currentLoan = loan,
            summary = summary,
            inspectionMonth = 12,
            scenario = RefiScenarioInput(
                id = "r2",
                lenderName = "Bad Lender",
                newRateBps = 825,
                newTermMonths = 348,
                closingCostsCents = 6_000_00L,
            ),
        )
        assertTrue(badRefi.monthlySavingsCents < 0L)
        assertNull(badRefi.npvBreakevenMonth)
    }

    @Test
    fun `zero principal and zero rate edge cases terminate cleanly`() {
        val zeroPrincipal = MortgageInput(
            id = "z1",
            name = "Zero",
            principalCents = 0L,
            homeValueCents = 250_000_00L,
            annualRateBps = 600,
            termMonths = 360,
        )
        val zeroSummary = MortgageAmortizationEngine.generateSummary(zeroPrincipal)
        assertTrue(zeroSummary.rows.isEmpty())

        val zeroRate = MortgageInput(
            id = "z2",
            name = "Zero Rate",
            principalCents = 120_000_00L,
            homeValueCents = 200_000_00L,
            annualRateBps = 0,
            termMonths = 120,
        )
        val zrSummary = MortgageAmortizationEngine.generateSummary(zeroRate)
        assertEquals(120, zrSummary.rows.size)
        assertEquals(100_000L, zrSummary.baselineMonthlyPAndICents)
        assertEquals(0L, zrSummary.acceleratedTotalInterestCents)
    }
}
