package com.northfield.equitytaper.data.local

import com.northfield.equitytaper.domain.engine.CsvAmortizationCodec
import com.northfield.equitytaper.domain.engine.EquityTaperBackupPayload
import com.northfield.equitytaper.domain.model.LumpSumCurtailment
import com.northfield.equitytaper.domain.model.MortgageInput
import com.northfield.equitytaper.domain.model.PaymentCadence
import com.northfield.equitytaper.domain.model.RateType
import com.northfield.equitytaper.domain.model.RefiScenarioInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

class EquityTaperRepository(
    private val dao: MortgageDao,
    private val prefs: UserPreferencesRepository,
    private val onLoansChanged: suspend () -> Unit = {},
) {
    val loansFlow: Flow<List<MortgageInput>> = combine(
        dao.observeLoans(),
        dao.observeAllLumpSums(),
    ) { loans, lumpSums ->
        val byLoan = lumpSums.groupBy { it.loanId }
        loans.map { it.toDomain(byLoan[it.id].orEmpty()) }
    }

    fun observeRefiScenarios(loanId: String): Flow<List<RefiScenarioInput>> =
        dao.observeRefiScenarios(loanId).combine(prefs.preferencesFlow) { scenarios, _ ->
            scenarios.map { it.toDomain() }
        }

    suspend fun ensureSeededOnFirstLaunch() {
        val snapshot = prefs.getSnapshot()
        if (snapshot.seededInitialSample) return
        if (dao.getLoansOnce().isEmpty()) {
            val now = System.currentTimeMillis()
            val primaryLoanId = "loan-primary-residence"
            val sampleLoan = MortgageInput(
                id = primaryLoanId,
                name = "Primary Residence — 30Y Fixed",
                principalCents = 420_000_00L,
                homeValueCents = 500_000_00L,
                annualRateBps = 650,
                termMonths = 360,
                rateType = RateType.FIXED,
                paymentCadence = PaymentCadence.MONTHLY,
                extraMonthlyCents = 250_00L,
                pmiMonthlyCents = 175_00L,
                pmiAutoDrop = true,
                escrowMonthlyCents = 490_00L,
                lumpSums = listOf(
                    LumpSumCurtailment(
                        id = "lump-year-2",
                        monthIndex = 24,
                        amountCents = 15_000_00L,
                        recastPayment = true,
                        label = "Year-2 Bonus Recast",
                    ),
                ),
                updatedAtMillis = now,
            )
            saveLoan(sampleLoan)
            saveRefiScenario(
                loanId = primaryLoanId,
                scenario = RefiScenarioInput(
                    id = "refi-cu-15y",
                    lenderName = "Northfield Credit Union 15Y",
                    newRateBps = 537,
                    newTermMonths = 180,
                    closingCostsCents = 4_200_00L,
                    discountPointsBps = 50,
                    rollClosingCostsIntoLoan = false,
                    discountRateBps = 450,
                    updatedAtMillis = now,
                ),
            )
            saveRefiScenario(
                loanId = primaryLoanId,
                scenario = RefiScenarioInput(
                    id = "refi-direct-30y",
                    lenderName = "Direct Lender 30Y",
                    newRateBps = 575,
                    newTermMonths = 360,
                    closingCostsCents = 3_600_00L,
                    discountPointsBps = 0,
                    rollClosingCostsIntoLoan = false,
                    discountRateBps = 450,
                    updatedAtMillis = now - 1000L,
                ),
            )
            prefs.setActiveLoanId(primaryLoanId)
        }
        prefs.markSampleSeeded()
    }

    suspend fun saveLoan(loan: MortgageInput, notifyWidget: Boolean = true) {
        val now = System.currentTimeMillis()
        val stamped = loan.copy(
            id = loan.id.ifBlank { UUID.randomUUID().toString() },
            updatedAtMillis = now,
        )
        val lumpEntities = stamped.lumpSums.map {
            LumpSumEventEntity(
                id = it.id.ifBlank { UUID.randomUUID().toString() },
                loanId = stamped.id,
                monthIndex = it.monthIndex,
                amountCents = it.amountCents,
                recastPayment = it.recastPayment,
                label = it.label,
            )
        }
        dao.replaceLoanWithLumpSums(stamped.toEntity(), lumpEntities)
        prefs.setActiveLoanId(stamped.id)
        if (notifyWidget) onLoansChanged()
    }

    suspend fun deleteLoan(loanId: String) {
        dao.deleteLoan(loanId)
        val remaining = dao.getLoansOnce()
        prefs.setActiveLoanId(remaining.firstOrNull()?.id)
        onLoansChanged()
    }

    suspend fun saveRefiScenario(loanId: String, scenario: RefiScenarioInput) {
        val stamped = scenario.copy(
            id = scenario.id.ifBlank { UUID.randomUUID().toString() },
            updatedAtMillis = System.currentTimeMillis(),
        )
        dao.upsertRefiScenario(stamped.toEntity(loanId))
    }

    suspend fun deleteRefiScenario(scenarioId: String) {
        dao.deleteRefiScenario(scenarioId)
    }

    suspend fun exportBackupJson(): String {
        val loans = dao.getLoansOnce()
        val lumpSums = dao.getLumpSumsForAll()
        val byLoan = lumpSums.groupBy { it.loanId }
        val scenarios = dao.getAllRefiScenariosOnce().map { it.toDomain() }
        val payload = EquityTaperBackupPayload(
            exportedAtMillis = System.currentTimeMillis(),
            loans = loans.map { it.toDomain(byLoan[it.id].orEmpty()) },
            refiScenarios = scenarios,
        )
        return CsvAmortizationCodec.encodeBackupJson(payload)
    }

    suspend fun importBackupJson(rawJson: String): Result<Int> {
        val parsed = CsvAmortizationCodec.decodeBackupJson(rawJson)
        return parsed.map { payload ->
            for (loan in payload.loans) {
                saveLoan(loan, notifyWidget = false)
            }
            val fallbackLoanId = payload.loans.firstOrNull()?.id
            val validLoanIds = payload.loans.map { it.id }.toSet()
            for (scenario in payload.refiScenarios) {
                val targetLoanId = scenario.loanId.takeIf { it in validLoanIds } ?: fallbackLoanId
                if (targetLoanId != null) {
                    saveRefiScenario(targetLoanId, scenario)
                }
            }
            if (payload.loans.isNotEmpty()) {
                onLoansChanged()
            }
            payload.loans.size
        }
    }

    suspend fun getAllLoansSnapshot(): List<MortgageInput> {
        val loans = dao.getLoansOnce()
        val lumpSums = dao.getLumpSumsForAll()
        val byLoan = lumpSums.groupBy { it.loanId }
        return loans.map { it.toDomain(byLoan[it.id].orEmpty()) }
    }

    suspend fun getAllScenariosSnapshot(): List<RefiScenarioEntity> =
        dao.getAllRefiScenariosOnce()

    private suspend fun MortgageDao.getLumpSumsForAll(): List<LumpSumEventEntity> {
        val loans = getLoansOnce()
        return loans.flatMap { getLumpSumsForLoan(it.id) }
    }
}
