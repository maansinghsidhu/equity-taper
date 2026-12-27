package com.northfield.equitytaper.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.equitytaper.MainActivity
import com.northfield.equitytaper.R
import com.northfield.equitytaper.data.local.EquityTaperDatabase
import com.northfield.equitytaper.data.local.UserPreferencesRepository
import com.northfield.equitytaper.data.local.toDomain
import com.northfield.equitytaper.domain.engine.MortgageAmortizationEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

data class WidgetTelemetry(
    val loanName: String,
    val equityPercent: Int,
    val countdownLabel: String,
    val interestSavedLabel: String,
    val monthsShaved: Int,
)

class EquityPayoffWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val telemetry = loadTelemetry(context)
        provideContent {
            GlanceTheme {
                WidgetCard(context, telemetry)
            }
        }
    }

    @Composable
    private fun WidgetCard(
        context: Context,
        telemetry: WidgetTelemetry,
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .cornerRadius(16.dp)
                .clickable(actionStartActivity<MainActivity>())
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = context.getString(R.string.widget_brand_header),
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = context.getString(R.string.widget_equity_percent, telemetry.equityPercent),
                    style = TextStyle(
                        color = GlanceTheme.colors.secondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            Text(
                text = telemetry.loanName,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = telemetry.countdownLabel,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = context.getString(
                    R.string.widget_saved_summary,
                    telemetry.interestSavedLabel,
                    telemetry.monthsShaved,
                ),
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 11.sp,
                ),
                maxLines = 1,
            )
        }
    }

    private suspend fun loadTelemetry(context: Context): WidgetTelemetry =
        withContext(Dispatchers.IO) {
            val db = EquityTaperDatabase.getInstance(context)
            val dao = db.mortgageDao()
            val prefs = UserPreferencesRepository(context).getSnapshot()
            val loans = dao.getLoansOnce()
            val activeEntity = loans.firstOrNull { it.id == prefs.activeLoanId } ?: loans.firstOrNull()
            if (activeEntity == null) {
                return@withContext WidgetTelemetry(
                    loanName = context.getString(R.string.widget_empty_loan),
                    equityPercent = 0,
                    countdownLabel = context.getString(R.string.widget_empty_countdown),
                    interestSavedLabel = "$0",
                    monthsShaved = 0,
                )
            }
            val lumps = dao.getLumpSumsForLoan(activeEntity.id)
            val loan = activeEntity.toDomain(lumps)
            val summary = MortgageAmortizationEngine.generateSummary(loan)
            val years = summary.acceleratedMonths / 12
            val months = summary.acceleratedMonths % 12
            val equityCents = (loan.homeValueCents - loan.principalCents).coerceAtLeast(0L)
            val equityPct = if (loan.homeValueCents > 0L) {
                ((equityCents * 100L) / loan.homeValueCents).toInt()
            } else {
                0
            }
            val currency = NumberFormat.getCurrencyInstance(Locale.US).apply {
                maximumFractionDigits = 0
            }
            WidgetTelemetry(
                loanName = loan.name,
                equityPercent = equityPct.coerceIn(0, 100),
                countdownLabel = context.getString(R.string.widget_countdown_label, years, months),
                interestSavedLabel = currency.format(summary.interestSavedCents / 100.0),
                monthsShaved = summary.monthsShaved,
            )
        }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(EquityPayoffWidget::class.java)
                val widget = EquityPayoffWidget()
                ids.forEach { widget.update(context, it) }
            }
        }
    }
}

class EquityPayoffWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = EquityPayoffWidget()
}
