package com.northfield.equitytaper.domain.engine

import com.northfield.equitytaper.domain.model.AmortizationSummary
import com.northfield.equitytaper.domain.model.MortgageInput
import com.northfield.equitytaper.domain.model.RefiScenarioInput
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Locale

@Serializable
data class EquityTaperBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val loans: List<MortgageInput>,
    val refiScenarios: List<RefiScenarioInput> = emptyList(),
)

object CsvAmortizationCodec {
    const val MAX_IMPORT_BYTES = 512 * 1024
    const val MAX_IMPORT_LOANS = 50
    const val MAX_IMPORT_SCENARIOS = 100

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    private val formulaPrefixes = charArrayOf('=', '+', '-', '@', '\t', '\r')

    fun sanitizeCsvCell(raw: String): String {
        val cleaned = raw
            .replace("\r\n", " ")
            .replace('\n', ' ')
            .replace('\r', ' ')
        val trimmed = cleaned.trimStart()
        val startsWithFormula = (cleaned.firstOrNull()?.let { it in formulaPrefixes } == true) ||
            (trimmed.firstOrNull()?.let { it in formulaPrefixes } == true)
        val neutralized = if (startsWithFormula) "'$cleaned" else cleaned
        return if (neutralized.contains(',') || neutralized.contains('"')) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun exportScheduleCsv(
        loanName: String,
        summary: AmortizationSummary,
    ): String {
        val sb = StringBuilder(summary.rows.size * 96 + 256)
        sb.appendLine(
            listOf(
                "Loan",
                "Month",
                "BeginningBalance",
                "ScheduledPI",
                "PrincipalPaid",
                "InterestPaid",
                "ExtraPrincipal",
                "LumpSum",
                "PMI",
                "Escrow",
                "EndingBalance",
                "LTVPercent",
                "RatePercent",
                "Recast",
            ).joinToString(","),
        )
        val safeLoan = sanitizeCsvCell(loanName)
        for (row in summary.rows) {
            sb.appendLine(
                listOf(
                    safeLoan,
                    row.monthIndex.toString(),
                    formatCentsPlain(row.beginningBalanceCents),
                    formatCentsPlain(row.scheduledPAndICents),
                    formatCentsPlain(row.principalPaidCents),
                    formatCentsPlain(row.interestPaidCents),
                    formatCentsPlain(row.extraPrincipalCents),
                    formatCentsPlain(row.lumpSumCents),
                    formatCentsPlain(row.pmiCents),
                    formatCentsPlain(row.escrowCents),
                    formatCentsPlain(row.endingBalanceCents),
                    String.format(Locale.US, "%.2f", row.ltvBps / 100.0),
                    String.format(Locale.US, "%.3f", row.effectiveRateBps / 100.0),
                    if (row.recastApplied) "YES" else "NO",
                ).joinToString(","),
            )
        }
        return sb.toString()
    }

    fun encodeBackupJson(payload: EquityTaperBackupPayload): String =
        json.encodeToString(EquityTaperBackupPayload.serializer(), payload)

    fun decodeBackupJson(rawJson: String): Result<EquityTaperBackupPayload> {
        if (rawJson.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 512 KB limit."))
        }
        return runCatching {
            val decoded = json.decodeFromString(EquityTaperBackupPayload.serializer(), rawJson)
            require(decoded.loans.size <= MAX_IMPORT_LOANS) {
                "Backup contains too many loans (max $MAX_IMPORT_LOANS)."
            }
            require(decoded.refiScenarios.size <= MAX_IMPORT_SCENARIOS) {
                "Backup contains too many refi scenarios (max $MAX_IMPORT_SCENARIOS)."
            }
            decoded.copy(
                loans = decoded.loans.map { sanitizeLoan(it) },
                refiScenarios = decoded.refiScenarios.map { sanitizeRefiScenario(it) },
            )
        }
    }

    private fun sanitizeLoan(loan: MortgageInput): MortgageInput =
        loan.copy(
            id = loan.id.take(64),
            name = loan.name.take(80),
            principalCents = loan.principalCents.coerceIn(0L, 100_000_000_00L),
            homeValueCents = loan.homeValueCents.coerceIn(0L, 200_000_000_00L),
            annualRateBps = loan.annualRateBps.coerceIn(0, 5000),
            termMonths = loan.termMonths.coerceIn(1, 600),
            extraMonthlyCents = loan.extraMonthlyCents.coerceIn(0L, 10_000_000_00L),
            pmiMonthlyCents = loan.pmiMonthlyCents.coerceIn(0L, 1_000_000_00L),
            escrowMonthlyCents = loan.escrowMonthlyCents.coerceIn(0L, 1_000_000_00L),
            lumpSums = loan.lumpSums.take(60).map { lump ->
                lump.copy(
                    id = lump.id.take(64),
                    monthIndex = lump.monthIndex.coerceIn(1, 600),
                    amountCents = lump.amountCents.coerceIn(0L, 100_000_000_00L),
                    label = lump.label.take(80),
                )
            },
        )

    private fun sanitizeRefiScenario(scenario: RefiScenarioInput): RefiScenarioInput =
        scenario.copy(
            id = scenario.id.take(64),
            loanId = scenario.loanId.take(64),
            lenderName = scenario.lenderName.ifBlank { "Refi Quote" }.take(80),
            newRateBps = scenario.newRateBps.coerceIn(0, 5000),
            newTermMonths = scenario.newTermMonths.coerceIn(12, 600),
            closingCostsCents = scenario.closingCostsCents.coerceIn(0L, 5_000_000_00L),
            discountPointsBps = scenario.discountPointsBps.coerceIn(0, 1000),
            discountRateBps = scenario.discountRateBps.coerceIn(0, 2000),
        )

    private fun formatCentsPlain(cents: Long): String =
        String.format(Locale.US, "%.2f", cents / 100.0)
}
