package com.northfield.equitytaper.domain

import com.northfield.equitytaper.domain.engine.CsvAmortizationCodec
import com.northfield.equitytaper.domain.engine.EquityTaperBackupPayload
import com.northfield.equitytaper.domain.engine.MortgageAmortizationEngine
import com.northfield.equitytaper.domain.model.MortgageInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvAndBackupCodecTest {

    @Test
    fun `sanitizeCsvCell neutralizes formula prefixes without over-quoting`() {
        assertEquals("'=CMD()", CsvAmortizationCodec.sanitizeCsvCell("=CMD()"))
        assertEquals("'+SUM(A1)", CsvAmortizationCodec.sanitizeCsvCell("+SUM(A1)"))
        assertEquals("'-1+1", CsvAmortizationCodec.sanitizeCsvCell("-1+1"))
        assertEquals("'@IMPORT", CsvAmortizationCodec.sanitizeCsvCell("@IMPORT"))
        assertEquals("'\t=1", CsvAmortizationCodec.sanitizeCsvCell("\t=1"))
        assertEquals("'\tHello", CsvAmortizationCodec.sanitizeCsvCell("\tHello"))
        assertEquals("\"Oak, St Loan\"", CsvAmortizationCodec.sanitizeCsvCell("Oak, St Loan"))
    }

    @Test
    fun `exportScheduleCsv includes header and sanitized loan name`() {
        val loan = MortgageInput(
            id = "csv-1",
            name = "=EVIL()",
            principalCents = 100_000_00L,
            homeValueCents = 150_000_00L,
            annualRateBps = 500,
            termMonths = 120,
        )
        val summary = MortgageAmortizationEngine.generateSummary(loan)
        val csv = CsvAmortizationCodec.exportScheduleCsv(loan.name, summary)
        val lines = csv.trim().lines()
        assertEquals(121, lines.size)
        assertTrue(lines[1].startsWith("'=EVIL(),1,"))
    }

    @Test
    fun `backup json roundtrip enforces byte and loan count limits`() {
        val loan = MortgageInput(
            id = "b-1",
            name = "Backup Loan",
            principalCents = 250_000_00L,
            homeValueCents = 320_000_00L,
            annualRateBps = 625,
            termMonths = 360,
        )
        val encoded = CsvAmortizationCodec.encodeBackupJson(
            EquityTaperBackupPayload(
                exportedAtMillis = 123456L,
                loans = listOf(loan),
            ),
        )
        val decoded = CsvAmortizationCodec.decodeBackupJson(encoded).getOrThrow()
        assertEquals(1, decoded.loans.size)
        assertEquals("Backup Loan", decoded.loans.first().name)

        val oversized = "x".repeat(CsvAmortizationCodec.MAX_IMPORT_BYTES + 10)
        assertTrue(CsvAmortizationCodec.decodeBackupJson(oversized).isFailure)

        val tooManyLoans = CsvAmortizationCodec.encodeBackupJson(
            EquityTaperBackupPayload(
                exportedAtMillis = 123456L,
                loans = (1..55).map { loan.copy(id = "l-$it") },
            ),
        )
        assertTrue(CsvAmortizationCodec.decodeBackupJson(tooManyLoans).isFailure)
    }
}
