package com.northfield.equitytaper.domain.engine

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.equitytaper.domain.model.AmortizationSummary
import com.northfield.equitytaper.domain.model.MortgageInput
import com.northfield.equitytaper.domain.model.RefiEvaluation
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

object PdfReportExporter {
    private const val PAGE_WIDTH = 612
    private const val PAGE_HEIGHT = 792
    private const val MARGIN = 40f

    private class ReportPaints {
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E40AF")
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val heading = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
            textSize = 12.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F2937")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B45309")
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rule = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }
    }

    fun generateBrandedReport(
        context: Context,
        loan: MortgageInput,
        summary: AmortizationSummary,
        refiEvaluations: List<RefiEvaluation>,
    ): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = loan.name.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "loan" }.take(32)
        val outFile = File(exportDir, "EquityTaper_${safeName}_Report.pdf")
        val currency = NumberFormat.getCurrencyInstance(Locale.US)
        val paints = ReportPaints()
        val document = PdfDocument()

        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var y = drawHeaderAndTelemetry(page.canvas, paints, currency, loan, summary)
        y = drawRefiSection(page.canvas, paints, currency, refiEvaluations, y)
        y = drawScheduleHeader(page.canvas, paints, y)

        for (row in summary.rows) {
            if (y > PAGE_HEIGHT - MARGIN) {
                document.finishPage(page)
                pageNum++
                page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                y = MARGIN + 14f
                page.canvas.drawText("EQUITYTAPER SCHEDULE (Page $pageNum)", MARGIN, y, paints.heading)
                y += 16f
                page.canvas.drawText(SCHEDULE_COLS, MARGIN, y, paints.body)
                y += 12f
            }
            val extraPlusLump = row.extraPrincipalCents + row.lumpSumCents
            val line = String.format(
                Locale.US,
                "%-4d  %-11s  %-11s  %-11s  %-13s  %.1f%%",
                row.monthIndex,
                currency.format(row.principalPaidCents / 100.0),
                currency.format(row.interestPaidCents / 100.0),
                currency.format(extraPlusLump / 100.0),
                currency.format(row.endingBalanceCents / 100.0),
                row.ltvBps / 100.0,
            )
            page.canvas.drawText(line, MARGIN, y, paints.body)
            y += 12f
        }

        document.finishPage(page)
        FileOutputStream(outFile).use { document.writeTo(it) }
        document.close()
        return outFile
    }

    private fun drawHeaderAndTelemetry(
        canvas: Canvas,
        paints: ReportPaints,
        currency: NumberFormat,
        loan: MortgageInput,
        summary: AmortizationSummary,
    ): Float {
        var y = MARGIN + 12f
        canvas.drawText("EQUITYTAPER // AMORTIZATION DOSSIER", MARGIN, y, paints.title)
        y += 17f
        val meta = "Loan: ${loan.name.take(30)} | Term: ${loan.termMonths} mo | " +
            "Rate: ${loan.annualRateBps / 100.0}%"
        canvas.drawText(meta, MARGIN, y, paints.body)
        y += 10f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, paints.rule)
        y += 18f

        canvas.drawText("EXECUTIVE PAYOFF TELEMETRY", MARGIN, y, paints.heading)
        y += 16f
        val kpis = listOf(
            "Principal: ${currency.format(loan.principalCents / 100.0)}  " +
                "Home Value: ${currency.format(loan.homeValueCents / 100.0)}",
            "Payoff: ${summary.acceleratedMonths} mo vs ${summary.baselineMonths} mo " +
                "(${summary.monthsShaved} mo shaved)",
            "Interest Saved: ${currency.format(summary.interestSavedCents / 100.0)}  " +
                "PMI Saved: ${currency.format(summary.pmiSavedCents / 100.0)}",
            "Baseline P&I: ${currency.format(summary.baselineMonthlyPAndICents / 100.0)}  " +
                "Current P&I: ${currency.format(summary.currentMonthlyPAndICents / 100.0)}",
        )
        for (line in kpis) {
            canvas.drawText(line, MARGIN, y, paints.accent)
            y += 14f
        }
        return y
    }

    private fun drawRefiSection(
        canvas: Canvas,
        paints: ReportPaints,
        currency: NumberFormat,
        refiEvaluations: List<RefiEvaluation>,
        startY: Float,
    ): Float {
        if (refiEvaluations.isEmpty()) return startY
        var y = startY + 8f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, paints.rule)
        y += 16f
        canvas.drawText("REFINANCE BREAKEVEN MATRIX", MARGIN, y, paints.heading)
        y += 15f
        for (eval in refiEvaluations.take(5)) {
            val be = eval.npvBreakevenMonth?.let { "Mo $it" } ?: "Never"
            val line = "${eval.scenario.lenderName.take(16).padEnd(17)} " +
                "${eval.scenario.newRateBps / 100.0}%  " +
                "Save: ${currency.format(eval.monthlySavingsCents / 100.0)}/mo  " +
                "BE: $be  NPV: ${currency.format(eval.netNpvSavingsCents / 100.0)}"
            canvas.drawText(line, MARGIN, y, paints.body)
            y += 13f
        }
        return y
    }

    private fun drawScheduleHeader(canvas: Canvas, paints: ReportPaints, startY: Float): Float {
        var y = startY + 8f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, paints.rule)
        y += 16f
        canvas.drawText("AMORTIZATION SCHEDULE (MONTHLY LEDGER)", MARGIN, y, paints.heading)
        y += 14f
        canvas.drawText(SCHEDULE_COLS, MARGIN, y, paints.body)
        return y + 12f
    }

    private const val SCHEDULE_COLS =
        "MO    PRINCIPAL    INTEREST     EXTRA/LUMP   ENDING BAL     LTV"
}
