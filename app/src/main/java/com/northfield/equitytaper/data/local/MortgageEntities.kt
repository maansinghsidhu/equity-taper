package com.northfield.equitytaper.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.equitytaper.domain.model.LumpSumCurtailment
import com.northfield.equitytaper.domain.model.MortgageInput
import com.northfield.equitytaper.domain.model.PaymentCadence
import com.northfield.equitytaper.domain.model.RateType
import com.northfield.equitytaper.domain.model.RefiScenarioInput

@Entity(tableName = "mortgage_loans")
data class MortgageLoanEntity(
    @PrimaryKey val id: String,
    val name: String,
    val principalCents: Long,
    val homeValueCents: Long,
    val annualRateBps: Int,
    val termMonths: Int,
    val rateType: String,
    val armAdjustmentCapBps: Int,
    val armAnnualStepBps: Int,
    val paymentCadence: String,
    val extraMonthlyCents: Long,
    val pmiMonthlyCents: Long,
    val pmiAutoDrop: Boolean,
    val escrowMonthlyCents: Long,
    val updatedAtMillis: Long,
)

@Entity(
    tableName = "lump_sum_events",
    foreignKeys = [
        ForeignKey(
            entity = MortgageLoanEntity::class,
            parentColumns = ["id"],
            childColumns = ["loanId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("loanId")],
)
data class LumpSumEventEntity(
    @PrimaryKey val id: String,
    val loanId: String,
    val monthIndex: Int,
    val amountCents: Long,
    val recastPayment: Boolean,
    val label: String,
)

@Entity(
    tableName = "refi_scenarios",
    foreignKeys = [
        ForeignKey(
            entity = MortgageLoanEntity::class,
            parentColumns = ["id"],
            childColumns = ["loanId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("loanId")],
)
data class RefiScenarioEntity(
    @PrimaryKey val id: String,
    val loanId: String,
    val lenderName: String,
    val newRateBps: Int,
    val newTermMonths: Int,
    val closingCostsCents: Long,
    val discountPointsBps: Int,
    val rollClosingCostsIntoLoan: Boolean,
    val discountRateBps: Int,
    val updatedAtMillis: Long,
)

fun MortgageLoanEntity.toDomain(lumpSums: List<LumpSumEventEntity>): MortgageInput =
    MortgageInput(
        id = id,
        name = name,
        principalCents = principalCents,
        homeValueCents = homeValueCents,
        annualRateBps = annualRateBps,
        termMonths = termMonths,
        rateType = runCatching { RateType.valueOf(rateType) }.getOrDefault(RateType.FIXED),
        armAdjustmentCapBps = armAdjustmentCapBps,
        armAnnualStepBps = armAnnualStepBps,
        paymentCadence = runCatching { PaymentCadence.valueOf(paymentCadence) }
            .getOrDefault(PaymentCadence.MONTHLY),
        extraMonthlyCents = extraMonthlyCents,
        pmiMonthlyCents = pmiMonthlyCents,
        pmiAutoDrop = pmiAutoDrop,
        escrowMonthlyCents = escrowMonthlyCents,
        lumpSums = lumpSums.map {
            LumpSumCurtailment(
                id = it.id,
                monthIndex = it.monthIndex,
                amountCents = it.amountCents,
                recastPayment = it.recastPayment,
                label = it.label,
            )
        }.sortedBy { it.monthIndex },
        updatedAtMillis = updatedAtMillis,
    )

fun MortgageInput.toEntity(): MortgageLoanEntity =
    MortgageLoanEntity(
        id = id,
        name = name,
        principalCents = principalCents,
        homeValueCents = homeValueCents,
        annualRateBps = annualRateBps,
        termMonths = termMonths,
        rateType = rateType.name,
        armAdjustmentCapBps = armAdjustmentCapBps,
        armAnnualStepBps = armAnnualStepBps,
        paymentCadence = paymentCadence.name,
        extraMonthlyCents = extraMonthlyCents,
        pmiMonthlyCents = pmiMonthlyCents,
        pmiAutoDrop = pmiAutoDrop,
        escrowMonthlyCents = escrowMonthlyCents,
        updatedAtMillis = updatedAtMillis,
    )

fun RefiScenarioEntity.toDomain(): RefiScenarioInput =
    RefiScenarioInput(
        id = id,
        lenderName = lenderName,
        newRateBps = newRateBps,
        newTermMonths = newTermMonths,
        closingCostsCents = closingCostsCents,
        discountPointsBps = discountPointsBps,
        rollClosingCostsIntoLoan = rollClosingCostsIntoLoan,
        discountRateBps = discountRateBps,
        updatedAtMillis = updatedAtMillis,
        loanId = loanId,
    )

fun RefiScenarioInput.toEntity(loanId: String): RefiScenarioEntity =
    RefiScenarioEntity(
        id = id,
        loanId = this.loanId.ifBlank { loanId },
        lenderName = lenderName,
        newRateBps = newRateBps,
        newTermMonths = newTermMonths,
        closingCostsCents = closingCostsCents,
        discountPointsBps = discountPointsBps,
        rollClosingCostsIntoLoan = rollClosingCostsIntoLoan,
        discountRateBps = discountRateBps,
        updatedAtMillis = updatedAtMillis,
    )
