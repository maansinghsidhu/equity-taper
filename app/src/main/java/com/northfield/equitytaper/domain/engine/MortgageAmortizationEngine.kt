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
    ): Long {
        if (principalCents <= 0L || termMonths <= 0) return 0L
        if (annualRateBps <= 0) {
            return BigDecimal(principalCents)
                .divide(BigDecimal(termMonths), 0, RoundingMode.HALF_UP)
                .toLong()
        }
        val principal = BigDecimal(principalCents)
        val monthlyRate = BigDecimal(annualRateBps).divide(monthlyRateDivisor, 14, RoundingMode.HALF_UP)
        val growthFactor = BigDecimal.ONE.add(monthlyRate).pow(termMonths, mathContext)
        val numerator = principal.multiply(monthlyRate, mathContext).multiply(growthFactor, mathContext)
        val denominator = growthFactor.subtract(BigDecimal.ONE, mathContext)
        if (denominator.compareTo(BigDecimal.ZERO) == 0) return 0L
        return numerator.divide(denominator, 0, RoundingMode.HALF_UP).toLong()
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
        val closingCosts = scenario.closingCostsCents.coerceAtLeast(0L)
        val totalUpfrontFee = closingCosts + pointsCost
        val newPrincipal = if (scenario.rollClosingCostsIntoLoan) {
            remainingBalance + totalUpfrontFee
        } else {
            remainingBalance
        }
        val newTerm = scenario.newTermMonths.coerceIn(12, 600)
        val newPAndI = calculateMonthlyPAndICents(newPrincipal, scenario.newRateBps.coerceAtLeast(0), newTerm)
        val monthlySavings = currentPAndI - newPAndI
        val simpleBreakeven = if (monthlySavings > 0L && totalUpfrontFee > 0L) {
            ((totalUpfrontFee + monthlySavings - 1L) / monthlySavings).toInt()
        } else if (monthlySavings > 0L) {
            1
        } else {
            null
        }

        val npvResult = computeRefiNpvAndBreakeven(
            remainingBalanceCents = remainingBalance,
            currentRateBps = effectiveCurrentRate,
            remainingMonths = remainingMonths,
            newPrincipalCents = newPrincipal,
            newRateBps = scenario.newRateBps.coerceAtLeast(0),
            newTermMonths = newTerm,
            outOfPocketFeeCents = if (scenario.rollClosingCostsIntoLoan) 0L else totalUpfrontFee,
            discountRateBps = scenario.discountRateBps.coerceIn(0, 2000),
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

    private fun simulateSchedule(input: MortgageInput): SimulationResult {
        if (input.principalCents <= 0L) {
            return SimulationResult(emptyList(), null, null)
        }
        val rows = ArrayList<AmortizationRow>(input.termMonths)
        val lumpSumsByMonth = input.lumpSums
            .filter { it.monthIndex >= 1 && it.amountCents > 0L }
            .groupBy { it.monthIndex }

        var balance = input.principalCents
        var cumulativePrincipal = 0L
        var cumulativeInterest = 0L
        var currentRateBps = input.annualRateBps
        var scheduledPI = calculateMonthlyPAndICents(balance, currentRateBps, input.termMonths)
        var eightyMonth: Int? = null
        var pmiDropMonth: Int? = null

        for (month in 1..input.termMonths) {
            if (balance <= 0L) break

            val adjustedRate = rateForMonth(input, month)
            if (adjustedRate != currentRateBps) {
                currentRateBps = adjustedRate
                val remainingTerm = max(1, input.termMonths - month + 1)
                scheduledPI = calculateMonthlyPAndICents(balance, currentRateBps, remainingTerm)
            }

            val beginningBalance = balance
            val beginningLtv = computeLtvBps(beginningBalance, input.homeValueCents)
            val pmiActive = input.pmiMonthlyCents > 0L &&
                (!input.pmiAutoDrop || beginningLtv > 7800)
            val pmiThisMonth = if (pmiActive) input.pmiMonthlyCents else 0L
            if (input.pmiMonthlyCents > 0L && input.pmiAutoDrop && !pmiActive && pmiDropMonth == null) {
                pmiDropMonth = month
            }

            val interestCents = computeMonthlyInterestCents(beginningBalance, currentRateBps)
            val basePrincipalTarget = max(0L, min(beginningBalance, scheduledPI - interestCents))
            var remainingAfterBase = beginningBalance - basePrincipalTarget

            val biweeklyExtra = if (input.paymentCadence == PaymentCadence.BIWEEKLY) {
                scheduledPI / 12L
            } else {
                0L
            }
            val requestedExtra = input.extraMonthlyCents + biweeklyExtra
            val actualExtra = min(remainingAfterBase, requestedExtra)
            remainingAfterBase -= actualExtra

            val monthLumps = lumpSumsByMonth[month].orEmpty()
            val requestedLump = monthLumps.sumOf { it.amountCents }
            val actualLump = min(remainingAfterBase, requestedLump)
            remainingAfterBase -= actualLump

            val totalPrincipalPaid = basePrincipalTarget + actualExtra + actualLump
            val endingBalance = remainingAfterBase
            cumulativePrincipal += totalPrincipalPaid
            cumulativeInterest += interestCents

            val endingLtv = computeLtvBps(endingBalance, input.homeValueCents)
            if (eightyMonth == null && input.homeValueCents > 0L && endingLtv <= 8000) {
                eightyMonth = month
            }

            var recastApplied = false
            val shouldRecast = monthLumps.any { it.recastPayment } && actualLump > 0L && endingBalance > 0L
            if (shouldRecast) {
                val remainingMonthsAfter = input.termMonths - month
                if (remainingMonthsAfter > 0) {
                    scheduledPI = calculateMonthlyPAndICents(endingBalance, currentRateBps, remainingMonthsAfter)
                    recastApplied = true
                }
            }

            rows += AmortizationRow(
                monthIndex = month,
                beginningBalanceCents = beginningBalance,
                scheduledPAndICents = scheduledPI,
                principalPaidCents = totalPrincipalPaid,
                interestPaidCents = interestCents,
                extraPrincipalCents = actualExtra,
                lumpSumCents = actualLump,
                pmiCents = pmiThisMonth,
                escrowCents = input.escrowMonthlyCents,
                endingBalanceCents = endingBalance,
                cumulativePrincipalCents = cumulativePrincipal,
                cumulativeInterestCents = cumulativeInterest,
                ltvBps = endingLtv,
                recastApplied = recastApplied,
                effectiveRateBps = currentRateBps,
            )
            balance = endingBalance
        }

        return SimulationResult(
            rows = rows,
            eightyPercentLtvMonth = eightyMonth,
            pmiDroppedMonth = pmiDropMonth,
        )
    }

    private fun rateForMonth(input: MortgageInput, month: Int): Int {
        val firstAdjustMonth = when (input.rateType) {
            RateType.FIXED -> return input.annualRateBps
            RateType.ARM_5_1 -> 61
            RateType.ARM_7_1 -> 85
        }
        if (month < firstAdjustMonth) return input.annualRateBps
        val adjustmentYears = ((month - firstAdjustMonth) / 12) + 1
        val step = min(input.armAdjustmentCapBps, adjustmentYears * input.armAnnualStepBps)
        return (input.annualRateBps + step).coerceAtMost(5000)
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

    private data class NpvComputationResult(
        val breakevenMonth: Int?,
        val netNpvSavingsCents: Long,
        val lifetimeInterestDeltaCents: Long,
    )

    private fun computeRefiNpvAndBreakeven(
        remainingBalanceCents: Long,
        currentRateBps: Int,
        remainingMonths: Int,
        newPrincipalCents: Long,
        newRateBps: Int,
        newTermMonths: Int,
        outOfPocketFeeCents: Long,
        discountRateBps: Int,
    ): NpvComputationResult {
        val oldMonthlyPI = calculateMonthlyPAndICents(remainingBalanceCents, currentRateBps, remainingMonths)
        val newMonthlyPI = calculateMonthlyPAndICents(newPrincipalCents, newRateBps, newTermMonths)

        var oldBal = remainingBalanceCents
        var newBal = newPrincipalCents
        var oldTotalInterest = 0L
        var newTotalInterest = 0L

        val monthlyDiscount = discountRateBps.toDouble() / 120_000.0
        var cumulativeNpvCashSavings = -outOfPocketFeeCents.toDouble()
        var breakevenMonth: Int? = null
        val horizon = max(remainingMonths, newTermMonths)

        for (month in 1..horizon) {
            val oldPaymentThisMonth = if (oldBal > 0L) {
                val oldInterest = computeMonthlyInterestCents(oldBal, currentRateBps)
                val oldPrincipal = min(oldBal, max(0L, oldMonthlyPI - oldInterest))
                oldBal -= oldPrincipal
                oldTotalInterest += oldInterest
                oldInterest + oldPrincipal
            } else {
                0L
            }

            val newPaymentThisMonth = if (newBal > 0L) {
                val newInterest = computeMonthlyInterestCents(newBal, newRateBps)
                val newPrincipal = min(newBal, max(0L, newMonthlyPI - newInterest))
                newBal -= newPrincipal
                newTotalInterest += newInterest
                newInterest + newPrincipal
            } else {
                0L
            }

            val monthlyCashDelta = (oldPaymentThisMonth - newPaymentThisMonth).toDouble()
            val discountFactor = Math.pow(1.0 + monthlyDiscount, month.toDouble())
            cumulativeNpvCashSavings += monthlyCashDelta / discountFactor

            if (breakevenMonth == null && cumulativeNpvCashSavings >= 0.0) {
                // Include equity difference at this month so rolled costs don't give false instant breakeven
                val equityAdjusted = cumulativeNpvCashSavings + (oldBal - newBal).toDouble() / discountFactor
                if (equityAdjusted >= 0.0) {
                    breakevenMonth = month
                }
            }
        }

        return NpvComputationResult(
            breakevenMonth = breakevenMonth,
            netNpvSavingsCents = Math.round(cumulativeNpvCashSavings),
            lifetimeInterestDeltaCents = oldTotalInterest - newTotalInterest,
        )
    }
}
