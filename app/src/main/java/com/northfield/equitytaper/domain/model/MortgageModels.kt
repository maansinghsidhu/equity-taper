package com.northfield.equitytaper.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class RateType {
    FIXED,
    ARM_5_1,
    ARM_7_1,
}

@Serializable
enum class PaymentCadence {
    MONTHLY,
    BIWEEKLY,
}

@Serializable
data class LumpSumCurtailment(
    val id: String,
    val monthIndex: Int,
    val amountCents: Long,
    val recastPayment: Boolean,
    val label: String = "",
)

@Serializable
data class MortgageInput(
    val id: String,
    val name: String,
    val principalCents: Long,
    val homeValueCents: Long,
    val annualRateBps: Int,
    val termMonths: Int,
    val rateType: RateType = RateType.FIXED,
    val armAdjustmentCapBps: Int = 200,
    val armAnnualStepBps: Int = 50,
    val paymentCadence: PaymentCadence = PaymentCadence.MONTHLY,
    val extraMonthlyCents: Long = 0L,
    val pmiMonthlyCents: Long = 0L,
    val pmiAutoDrop: Boolean = true,
    val escrowMonthlyCents: Long = 0L,
    val lumpSums: List<LumpSumCurtailment> = emptyList(),
    val updatedAtMillis: Long = 0L,
)

data class AmortizationRow(
    val monthIndex: Int,
    val beginningBalanceCents: Long,
    val scheduledPAndICents: Long,
    val principalPaidCents: Long,
    val interestPaidCents: Long,
    val extraPrincipalCents: Long,
    val lumpSumCents: Long,
    val pmiCents: Long,
    val escrowCents: Long,
    val endingBalanceCents: Long,
    val cumulativePrincipalCents: Long,
    val cumulativeInterestCents: Long,
    val ltvBps: Int,
    val recastApplied: Boolean,
    val effectiveRateBps: Int,
) {
    val totalOutflowCents: Long
        get() = principalPaidCents + interestPaidCents + pmiCents + escrowCents
}

data class AmortizationSummary(
    val baselineMonths: Int,
    val acceleratedMonths: Int,
    val monthsShaved: Int,
    val baselineTotalInterestCents: Long,
    val acceleratedTotalInterestCents: Long,
    val interestSavedCents: Long,
    val pmiSavedCents: Long,
    val eightyPercentLtvMonth: Int?,
    val pmiDroppedMonth: Int?,
    val baselineMonthlyPAndICents: Long,
    val currentMonthlyPAndICents: Long,
    val recastMonthlyPAndICents: Long?,
    val rows: List<AmortizationRow>,
    val baselineRows: List<AmortizationRow>,
)

@Serializable
data class RefiScenarioInput(
    val id: String,
    val lenderName: String,
    val newRateBps: Int,
    val newTermMonths: Int,
    val closingCostsCents: Long,
    val discountPointsBps: Int = 0,
    val rollClosingCostsIntoLoan: Boolean = false,
    val discountRateBps: Int = 450,
    val updatedAtMillis: Long = 0L,
    val loanId: String = "",
)

data class RefiEvaluation(
    val scenario: RefiScenarioInput,
    val existingRemainingBalanceCents: Long,
    val newPrincipalCents: Long,
    val currentMonthlyPAndICents: Long,
    val newMonthlyPAndICents: Long,
    val monthlySavingsCents: Long,
    val totalUpfrontFeeCents: Long,
    val pointsCostCents: Long,
    val simpleBreakevenMonth: Int?,
    val npvBreakevenMonth: Int?,
    val netNpvSavingsCents: Long,
    val lifetimeInterestDeltaCents: Long,
)

@Serializable
enum class ParseSourceMode {
    GEMINI_LIVE,
    OFFLINE_PREVIEW,
}

@Serializable
data class ClosingDisclosureParseResult(
    val lenderName: String,
    val principalCents: Long,
    val aprBps: Int,
    val termMonths: Int,
    val monthlyEscrowCents: Long,
    val monthlyPmiCents: Long,
    val originationFeesCents: Long,
    val discountPointsCents: Long,
    val totalClosingCostsCents: Long,
    val sourceMode: ParseSourceMode,
    val confidenceNote: String,
)
