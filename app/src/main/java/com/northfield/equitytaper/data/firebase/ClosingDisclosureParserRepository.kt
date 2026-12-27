package com.northfield.equitytaper.data.firebase

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.equitytaper.domain.model.ClosingDisclosureParseResult
import com.northfield.equitytaper.domain.model.ParseSourceMode
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt
import kotlin.math.roundToLong

class ClosingDisclosureParserRepository(
    private val context: Context,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun parseDocument(
        rawText: String,
        imageBitmap: Bitmap? = null,
    ): ClosingDisclosureParseResult {
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            val liveAttempt = runCatching {
                val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel("gemini-2.5-flash")
                val prompt = buildStructuredPrompt(rawText)
                val response = if (imageBitmap != null) {
                    model.generateContent(
                        content {
                            image(imageBitmap)
                            text(prompt)
                        },
                    )
                } else {
                    model.generateContent(prompt)
                }
                val body = extractJsonObject(response.text.orEmpty())
                json.decodeFromString(ClosingDisclosureParseResult.serializer(), body)
                    .copy(sourceMode = ParseSourceMode.GEMINI_LIVE)
            }
            if (liveAttempt.isSuccess) {
                return liveAttempt.getOrThrow()
            }
        }
        return parseDeterministicOffline(rawText, hasImage = imageBitmap != null)
    }

    fun parseDeterministicOffline(
        rawText: String,
        hasImage: Boolean = false,
    ): ClosingDisclosureParseResult {
        val text = rawText.ifBlank { SAMPLE_CLOSING_DISCLOSURE_TEXT }
        val principalCents = extractDollarCents(
            text,
            "(?:loan\\s*amount|principal)[^$0-9]*\\$?([0-9,]+(?:\\.[0-9]{1,2})?)",
        ) ?: 385_000_00L
        val aprBps = extractPercentBps(
            text,
            "(?:apr|interest\\s*rate)[^0-9]*([0-9]+(?:\\.[0-9]{1,3})?)\\s*%?",
        ) ?: 562
        val termMonths = extractTermMonths(text) ?: 360
        val escrowCents = extractDollarCents(
            text,
            "(?:escrow|taxes?\\s*&?\\s*insurance)[^$0-9]*\\$?([0-9,]+(?:\\.[0-9]{1,2})?)",
        ) ?: 465_00L
        val pmiCents = extractDollarCents(
            text,
            "(?:pmi|mortgage\\s*insurance)[^$0-9]*\\$?([0-9,]+(?:\\.[0-9]{1,2})?)",
        ) ?: 0L
        val originationCents = extractDollarCents(
            text,
            "(?:origination|lender\\s*fee)[^$0-9]*\\$?([0-9,]+(?:\\.[0-9]{1,2})?)",
        ) ?: 1_295_00L
        val pointsCents = extractDollarCents(
            text,
            "(?:discount\\s*points?|points)[^$0-9]*\\$?([0-9,]+(?:\\.[0-9]{1,2})?)",
        ) ?: 1_925_00L
        val totalClosingCents = extractDollarCents(
            text,
            "(?:closing\\s*costs|total\\s*loan\\s*costs)[^$0-9]*\\$?([0-9,]+(?:\\.[0-9]{1,2})?)",
        ) ?: (originationCents + pointsCents + 2_450_00L)
        val lenderMatch = Regex(
            "(?:lender|creditor)\\s*[:\\-]\\s*([A-Za-z0-9 &.,'-]{3,40})",
            RegexOption.IGNORE_CASE,
        ).find(text)
            ?.groupValues
            ?.getOrNull(1)
            ?.trim()
            ?: "Apex National Mortgage"

        val note = if (hasImage) {
            "Offline/Preview parser used on image attachment (Gemini Live runs when online)."
        } else {
            "Deterministic local parser preview (Gemini 2.5 Flash runs when online)."
        }

        return ClosingDisclosureParseResult(
            lenderName = lenderMatch,
            principalCents = principalCents,
            aprBps = aprBps,
            termMonths = termMonths,
            monthlyEscrowCents = escrowCents,
            monthlyPmiCents = pmiCents,
            originationFeesCents = originationCents,
            discountPointsCents = pointsCents,
            totalClosingCostsCents = totalClosingCents,
            sourceMode = ParseSourceMode.OFFLINE_PREVIEW,
            confidenceNote = note,
        )
    }

    private fun buildStructuredPrompt(rawText: String): String =
        """
        Extract mortgage Loan Estimate / Closing Disclosure fields and return ONLY valid JSON matching:
        {
          "lenderName": "String",
          "principalCents": 0,
          "aprBps": 0,
          "termMonths": 360,
          "monthlyEscrowCents": 0,
          "monthlyPmiCents": 0,
          "originationFeesCents": 0,
          "discountPointsCents": 0,
          "totalClosingCostsCents": 0,
          "sourceMode": "GEMINI_LIVE",
          "confidenceNote": "Brief note"
        }
        Convert dollar values to integer cents (e.g. $400,000 -> 40000000) and
        percentages to basis points (5.625% -> 563).
        Document text:
        $rawText
        """.trimIndent()

    private fun extractJsonObject(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start >= 0 && end > start) raw.substring(start, end + 1) else raw
    }

    private fun extractDollarCents(text: String, pattern: String): Long? {
        val match = Regex(pattern, RegexOption.IGNORE_CASE).find(text) ?: return null
        val cleaned = match.groupValues[1].replace(",", "")
        return cleaned.toDoubleOrNull()?.let { (it * 100.0).roundToLong() }
    }

    private fun extractPercentBps(text: String, pattern: String): Int? {
        val match = Regex(pattern, RegexOption.IGNORE_CASE).find(text) ?: return null
        return match.groupValues[1].toDoubleOrNull()?.let { (it * 100.0).roundToInt() }
    }

    private fun extractTermMonths(text: String): Int? =
        Regex("(\\d{1,2})\\s*(?:year|yr)s?", RegexOption.IGNORE_CASE).find(text)
            ?.groupValues
            ?.getOrNull(1)
            ?.toIntOrNull()
            ?.times(12)
            ?: Regex("(\\d{2,3})\\s*months?", RegexOption.IGNORE_CASE).find(text)
                ?.groupValues
                ?.getOrNull(1)
                ?.toIntOrNull()

    companion object {
        const val SAMPLE_CLOSING_DISCLOSURE_TEXT =
            "Lender: Meridian Federal Credit Union | Loan Amount: $385,000.00 | " +
                "Interest Rate: 5.50% | Term: 30 years | Escrow Taxes & Insurance: $465.00/mo | " +
                "PMI: $0.00 | Origination Fee: $1,195.00 | Discount Points: $1,925.00 | " +
                "Total Closing Costs: $4,620.00"
    }
}
