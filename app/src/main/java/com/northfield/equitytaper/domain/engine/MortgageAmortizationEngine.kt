package com.northfield.equitytaper.domain.engine

import com.northfield.equitytaper.domain.model.AmortizationRow
import com.northfield.equitytaper.domain.model.AmortizationSummary
import com.northfield.equitytaper.domain.model.LumpSumCurtailment
import com.northfield.equitytaper.domain.model.MortgageInput
import com.northfield.equitytaper.domain.model.PaymentCadence
import com.northfield.equitytaper.domain.model.RateType
import com.northfield.equitytaper.domain.model.RefiEvaluation
import com.northfield.equitytaper.domain.model.RefiScenarioInput
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.max
import kotlin.math.min

object MortgageAmortizationEngine {
    private val mathContext = MathContext(18, RoundingMode.HALF_UP)
    private val monthlyRateDivisor = BigDecimal(120_000)
    private val discountDivisor = BigDecimal(10_000)

    fun calculateMonthlyPAndICents(
        principalCents: Long,
        annualRateBps: Int,
        termMonths: Int,
    ): Long =
        when {
            principalCents <= 0L || termMonths <= 0 -> 0L
            annualRateBps <= 0 ->
                BigDecimal(principalCents)
                    .divide(BigDecimal(termMonths), 0, RoundingMode.HALF_UP)
                    .toLong()
            else -> computeStandardAnnuityCents(principalCents, annualRateBps, termMonths)
        }

    private fun computeStandardAnnuityCents(
        principalCents: Long,
        annualRateBps: Int,
        termMonths: Int,
    ): Long {
        val principal = BigDecimal(principalCents)
        val monthlyRate = BigDecimal(annualRateBps).divide(monthlyRateDivisor, 14, RoundingMode.HALF_UP)
        val growthFactor = BigDecimal.ONE.add(monthlyRate).pow(termMonths, mathContext)
        val numerator = principal.multiply(monthlyRate, mathContext).multiply(growthFactor, mathContext)
        val denominator = growthFactor.subtract(BigDecimal.ONE, mathContext)
        return if (denominator.compareTo(BigDecimal.ZERO) == 0) {
            0L
        } else {
            numerator.divide(denominator, 0, RoundingMode.HALF_UP).toLong()
        }
    }

    fun generateSummary(input: MortgageInput): AmortizationSummary {
        val normalized = normalizeInput(input)
        val baselineInput = normalized.copy(
            paymentCadence = PaymentCadence.MONTHLY,
            extraMonthlyCents = 0L,
            lumpSums = emptyList(),
        )
        val baselineResult = simulateSchedule(baselineInput)
        val acceleratedResult = simulateSchedule(normalized)

        val baselineInterest = baselineResult.rows.lastOrNull()?.cumulativeInterestCents ?: 0L
        val acceleratedInterest = acceleratedResult.rows.lastOrNull()?.cumulativeInterestCents ?: 0L
        val baselinePmiTotal = baselineResult.rows.sumOf { it.pmiCents }
        val acceleratedPmiTotal = acceleratedResult.rows.sumOf { it.pmiCents }

        val baseMonthlyPI = calculateMonthlyPAndICents(
            normalized.principalCents,
            normalized.annualRateBps,
            normalized.termMonths,
        )
        val recastPI = acceleratedResult.rows.lastOrNull { it.recastApplied }?.scheduledPAndICents

        return AmortizationSummary(
            baselineMonths = baselineResult.rows.size,
            acceleratedMonths = acceleratedResult.rows.size,
            monthsShaved = max(0, baselineResult.rows.size - acceleratedResult.rows.size),
            baselineTotalInterestCents = baselineInterest,
            acceleratedTotalInterestCents = acceleratedInterest,
            interestSavedCents = max(0L, baselineInterest - acceleratedInterest),
            pmiSavedCents = max(0L, baselinePmiTotal - acceleratedPmiTotal),
            eightyPercentLtvMonth = acceleratedResult.eightyPercentLtvMonth,
            pmiDroppedMonth = acceleratedResult.pmiDroppedMonth,
            baselineMonthlyPAndICents = baseMonthlyPI,
            currentMonthlyPAndICents = acceleratedResult.rows.lastOrNull()?.scheduledPAndICents ?: baseMonthlyPI,
            recastMonthlyPAndICents = recastPI,
            rows = acceleratedResult.rows,
            baselineRows = baselineResult.rows,
        )
    }

    fun evaluateRefiScenario(
        currentLoan: MortgageInput,
        summary: AmortizationSummary,
        inspectionMonth: Int,
        scenario: RefiScenarioInput,
    ): RefiEvaluation {
        val clampedMonth = inspectionMonth.coerceIn(0, max(0, summary.rows.size - 1))
        val remainingBalance = if (clampedMonth <= 0 || summary.rows.isEmpty()) {
            currentLoan.principalCents.coerceAtLeast(0L)
        } else {
            summary.rows[clampedMonth - 1].endingBalanceCents
        }
        val remainingMonths = max(1, currentLoan.termMonths - clampedMonth)
        val effectiveCurrentRate = if (clampedMonth > 0 && summary.rows.isNotEmpty()) {
            summary.rows[min(clampedMonth, summary.rows.lastIndex)].effectiveRateBps
        } else {
            currentLoan.annualRateBps
        }

        val currentPAndI = calculateMonthlyPAndICents(remainingBalance, effectiveCurrentRate, remainingMonths)
        val pointsCost = BigDecimal(remainingBalance)
            .multiply(BigDecimal(scenario.discountPointsBps.coerceAtLeast(0)))
            .divide(discountDivisor, 0, RoundingMode.HALF_UP)
            .toLong()
        val totalUpfrontFee = scenario.closingCostsCents.coerceAtLeast(0L) + pointsCost
        val newPrincipal = if (scenario.rollClosingCostsIntoLoan) {
            remainingBalance + totalUpfrontFee
        } else {
            remainingBalance
        }
        val newTerm = scenario.newTermMonths.coerceIn(12, 600)
        val newPAndI = calculateMonthlyPAndICents(newPrincipal, scenario.newRateBps.coerceAtLeast(0), newTerm)
        val monthlySavings = currentPAndI - newPAndI
        val simpleBreakeven = computeSimpleBreakeven(monthlySavings, totalUpfrontFee)

        val npvResult = computeRefiNpvAndBreakeven(
            RefiNpvParams(
                remainingBalanceCents = remainingBalance,
                currentRateBps = effectiveCurrentRate,
                remainingMonths = remainingMonths,
                newPrincipalCents = newPrincipal,
                newRateBps = scenario.newRateBps.coerceAtLeast(0),
                newTermMonths = newTerm,
                outOfPocketFeeCents = if (scenario.rollClosingCostsIntoLoan) 0L else totalUpfrontFee,
                discountRateBps = scenario.discountRateBps.coerceIn(0, 2000),
            ),
        )

        return RefiEvaluation(
            scenario = scenario,
            existingRemainingBalanceCents = remainingBalance,
            newPrincipalCents = newPrincipal,
            currentMonthlyPAndICents = currentPAndI,
            newMonthlyPAndICents = newPAndI,
            monthlySavingsCents = monthlySavings,
            totalUpfrontFeeCents = totalUpfrontFee,
            pointsCostCents = pointsCost,
            simpleBreakevenMonth = simpleBreakeven,
            npvBreakevenMonth = npvResult.breakevenMonth,
            netNpvSavingsCents = npvResult.netNpvSavingsCents,
            lifetimeInterestDeltaCents = npvResult.lifetimeInterestDeltaCents,
        )
    }

    private fun computeSimpleBreakeven(monthlySavings: Long, totalUpfrontFee: Long): Int? =
        when {
            monthlySavings <= 0L -> null
            totalUpfrontFee <= 0L -> 1
            else -> ((totalUpfrontFee + monthlySavings - 1L) / monthlySavings).toInt()
        }

    private fun normalizeInput(input: MortgageInput): MortgageInput = input.copy(
        principalCents = input.principalCents.coerceAtLeast(0L),
        homeValueCents = input.homeValueCents.coerceAtLeast(0L),
        annualRateBps = input.annualRateBps.coerceIn(0, 5000),
        termMonths = input.termMonths.coerceIn(1, 600),
        armAdjustmentCapBps = input.armAdjustmentCapBps.coerceIn(0, 1500),
        armAnnualStepBps = input.armAnnualStepBps.coerceIn(0, 500),
        extraMonthlyCents = input.extraMonthlyCents.coerceAtLeast(0L),
        pmiMonthlyCents = input.pmiMonthlyCents.coerceAtLeast(0L),
        escrowMonthlyCents = input.escrowMonthlyCents.coerceAtLeast(0L),
    )

    private data class SimulationResult(
        val rows: List<AmortizationRow>,
        val eightyPercentLtvMonth: Int?,
        val pmiDroppedMonth: Int?,
    )

    private data class MutableSimState(
        var balance: Long,
        var cumulativePrincipal: Long = 0L,
        var cumulativeInterest: Long = 0L,
        var currentRateBps: Int,
        var scheduledPI: Long,
        var eightyMonth: Int? = null,
        var pmiDropMonth: Int? = null,
    )

    private fun simulateSchedule(input: MortgageInput): SimulationResult {
        if (input.principalCents <= 0L) {
            return SimulationResult(emptyList(), null, null)
        }
        val rows = ArrayList<AmortizationRow>(input.termMonths)
        val lumpSumsByMonth = input.lumpSums
            .filter { it.monthIndex >= 1 && it.amountCents > 0L }
            .groupBy { it.monthIndex }
        val state = MutableSimState(
            balance = input.principalCents,
            currentRateBps = input.annualRateBps,
            scheduledPI = calculateMonthlyPAndICents(input.principalCents, input.annualRateBps, input.termMonths),
        )

        for (month in 1..input.termMonths) {
            if (state.balance <= 0L) break
            rows += stepSimulationMonth(input, month, state, lumpSumsByMonth[month].orEmpty())
        }
        return SimulationResult(rows, state.eightyMonth, state.pmiDropMonth)
    }

    private fun stepSimulationMonth(
        input: MortgageInput,
        month: Int,
        state: MutableSimState,
        monthLumps: List<LumpSumCurtailment>,
    ): AmortizationRow {
        val adjustedRate = rateForMonth(input, month)
        if (adjustedRate != state.currentRateBps) {
            state.currentRateBps = adjustedRate
            state.scheduledPI = calculateMonthlyPAndICents(
                state.balance,
                state.currentRateBps,
                max(1, input.termMonths - month + 1),
            )
        }

        val beginningBalance = state.balance
        val pmiThisMonth = resolvePmiForMonth(input, month, beginningBalance, state)
        val interestCents = computeMonthlyInterestCents(beginningBalance, state.currentRateBps)
        val basePrincipalTarget = max(0L, min(beginningBalance, state.scheduledPI - interestCents))
        var remaining = beginningBalance - basePrincipalTarget

        val biweeklyExtra = if (input.paymentCadence == PaymentCadence.BIWEEKLY) state.scheduledPI / 12L else 0L
        val actualExtra = min(remaining, input.extraMonthlyCents + biweeklyExtra)
        remaining -= actualExtra

        val actualLump = min(remaining, monthLumps.sumOf { it.amountCents })
        remaining -= actualLump

        val totalPrincipalPaid = basePrincipalTarget + actualExtra + actualLump
        state.cumulativePrincipal += totalPrincipalPaid
        state.cumulativeInterest += interestCents
        state.balance = remaining

        val endingLtv = computeLtvBps(remaining, input.homeValueCents)
        if (state.eightyMonth == null && input.homeValueCents > 0L && endingLtv <= 8000) {
            state.eightyMonth = month
        }

        val recastApplied = maybeApplyRecast(input, month, monthLumps, actualLump, state)
        return AmortizationRow(
            monthIndex = month,
            beginningBalanceCents = beginningBalance,
            scheduledPAndICents = state.scheduledPI,
            principalPaidCents = totalPrincipalPaid,
            interestPaidCents = interestCents,
            extraPrincipalCents = actualExtra,
            lumpSumCents = actualLump,
            pmiCents = pmiThisMonth,
            escrowCents = input.escrowMonthlyCents,
            endingBalanceCents = remaining,
            cumulativePrincipalCents = state.cumulativePrincipal,
            cumulativeInterestCents = state.cumulativeInterest,
            ltvBps = endingLtv,
            recastApplied = recastApplied,
            effectiveRateBps = state.currentRateBps,
        )
    }

    private fun resolvePmiForMonth(
        input: MortgageInput,
        month: Int,
        beginningBalance: Long,
        state: MutableSimState,
    ): Long {
        if (input.pmiMonthlyCents <= 0L) return 0L
        val beginningLtv = computeLtvBps(beginningBalance, input.homeValueCents)
        val pmiDropped = input.pmiAutoDrop && beginningLtv <= 7800
        if (pmiDropped && state.pmiDropMonth == null) {
            state.pmiDropMonth = month
        }
        return if (pmiDropped) 0L else input.pmiMonthlyCents
    }

    private fun maybeApplyRecast(
        input: MortgageInput,
        month: Int,
        monthLumps: List<LumpSumCurtailment>,
        actualLump: Long,
        state: MutableSimState,
    ): Boolean {
        val canRecast = monthLumps.any { it.recastPayment } && actualLump > 0L && state.balance > 0L
        val remainingMonthsAfter = input.termMonths - month
        return if (canRecast && remainingMonthsAfter > 0) {
            state.scheduledPI = calculateMonthlyPAndICents(state.balance, state.currentRateBps, remainingMonthsAfter)
            true
        } else {
            false
        }
    }

    private fun rateForMonth(input: MortgageInput, month: Int): Int {
        val firstAdjustMonth = when (input.rateType) {
            RateType.FIXED -> Int.MAX_VALUE
            RateType.ARM_5_1 -> 61
            RateType.ARM_7_1 -> 85
        }
        return if (month < firstAdjustMonth) {
            input.annualRateBps
        } else {
            val adjustmentYears = ((month - firstAdjustMonth) / 12) + 1
            val step = min(input.armAdjustmentCapBps, adjustmentYears * input.armAnnualStepBps)
            (input.annualRateBps + step).coerceAtMost(5000)
        }
    }

    private fun computeMonthlyInterestCents(balanceCents: Long, annualRateBps: Int): Long {
        if (balanceCents <= 0L || annualRateBps <= 0) return 0L
        return BigDecimal(balanceCents)
            .multiply(BigDecimal(annualRateBps))
            .divide(monthlyRateDivisor, 0, RoundingMode.HALF_UP)
            .toLong()
    }

    private fun computeLtvBps(balanceCents: Long, homeValueCents: Long): Int {
        if (homeValueCents <= 0L) return 0
        return BigDecimal(balanceCents)
            .multiply(discountDivisor)
            .divide(BigDecimal(homeValueCents), 0, RoundingMode.HALF_UP)
            .toInt()
    }

    private data class RefiNpvParams(
        val remainingBalanceCents: Long,
        val currentRateBps: Int,
        val remainingMonths: Int,
        val newPrincipalCents: Long,
        val newRateBps: Int,
        val newTermMonths: Int,
        val outOfPocketFeeCents: Long,
        val discountRateBps: Int,
    )

    private data class NpvComputationResult(
        val breakevenMonth: Int?,
        val netNpvSavingsCents: Long,
        val lifetimeInterestDeltaCents: Long,
    )

    private fun computeRefiNpvAndBreakeven(params: RefiNpvParams): NpvComputationResult {
        val oldMonthlyPI = calculateMonthlyPAndICents(
            params.remainingBalanceCents,
            params.currentRateBps,
            params.remainingMonths,
        )
        val newMonthlyPI = calculateMonthlyPAndICents(
            params.newPrincipalCents,
            params.newRateBps,
            params.newTermMonths,
        )
        var oldBal = params.remainingBalanceCents
        var newBal = params.newPrincipalCents
        var oldTotalInterest = 0L
        var newTotalInterest = 0L
        val monthlyDiscount = params.discountRateBps.toDouble() / 120_000.0
        var cumulativeNpvCashSavings = -params.outOfPocketFeeCents.toDouble()
        var breakevenMonth: Int? = null
        val horizon = max(params.remainingMonths, params.newTermMonths)

        for (month in 1..horizon) {
            val oldInterest = if (oldBal > 0L) computeMonthlyInterestCents(oldBal, params.currentRateBps) else 0L
            val oldPrincipal = if (oldBal > 0L) min(oldBal, max(0L, oldMonthlyPI - oldInterest)) else 0L
            oldBal -= oldPrincipal
            oldTotalInterest += oldInterest

            val newInterest = if (newBal > 0L) computeMonthlyInterestCents(newBal, params.newRateBps) else 0L
            val newPrincipal = if (newBal > 0L) min(newBal, max(0L, newMonthlyPI - newInterest)) else 0L
            newBal -= newPrincipal
            newTotalInterest += newInterest

            val delta = ((oldInterest + oldPrincipal) - (newInterest + newPrincipal)).toDouble()
            val discountFactor = Math.pow(1.0 + monthlyDiscount, month.toDouble())
            cumulativeNpvCashSavings += delta / discountFactor
            if (breakevenMonth == null && cumulativeNpvCashSavings >= 0.0) {
                val equityAdjusted = cumulativeNpvCashSavings + (oldBal - newBal).toDouble() / discountFactor
                if (equityAdjusted >= 0.0) breakevenMonth = month
            }
        }
        return NpvComputationResult(
            breakevenMonth = breakevenMonth,
            netNpvSavingsCents = Math.round(cumulativeNpvCashSavings),
            lifetimeInterestDeltaCents = oldTotalInterest - newTotalInterest,
        )
    }
}
