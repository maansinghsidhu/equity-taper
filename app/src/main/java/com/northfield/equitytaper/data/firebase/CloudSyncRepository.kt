package com.northfield.equitytaper.data.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.equitytaper.BuildConfig
import com.northfield.equitytaper.data.local.EquityTaperRepository
import com.northfield.equitytaper.data.local.RefiScenarioEntity
import com.northfield.equitytaper.data.local.UserPreferencesRepository
import com.northfield.equitytaper.domain.model.ClosingDisclosureParseResult
import com.northfield.equitytaper.domain.model.MortgageInput
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(
    private val context: Context,
    private val localRepo: EquityTaperRepository,
    private val authManager: FirebaseAuthManager,
    private val prefs: UserPreferencesRepository,
) {
    private fun getDatabase(): FirebaseFirestore? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return runCatching {
            FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
        }.getOrNull()
    }

    suspend fun syncToCloud(): Result<Int> {
        val uid = authManager.authState.value.uid
        val db = getDatabase()
        return when {
            uid == null -> Result.failure(IllegalStateException("Sign in with Google to enable cloud sync."))
            db == null -> Result.failure(IllegalStateException("Cloud Firestore unavailable in offline build."))
            else -> performSync(db.collection("users").document(uid))
        }
    }

    private suspend fun performSync(userRoot: DocumentReference): Result<Int> = runCatching {
        val loans = localRepo.getAllLoansSnapshot()
        val scenarios = localRepo.getAllScenariosSnapshot()
        for (loan in loans) {
            syncLoan(userRoot, loan)
        }
        for (scenario in scenarios) {
            syncScenario(userRoot, scenario)
        }
        val prefSnapshot = prefs.getSnapshot()
        userRoot.collection("preferences").document("app").set(
            mapOf(
                "activeLoanId" to (prefSnapshot.activeLoanId ?: ""),
                "useDynamicColor" to prefSnapshot.useDynamicColor,
                "themePreference" to prefSnapshot.themePreference.name,
            ),
        ).await()
        prefs.setLastSyncedAt(System.currentTimeMillis())
        loans.size
    }

    private suspend fun syncLoan(userRoot: DocumentReference, loan: MortgageInput) {
        val loanMap = mapOf(
            "id" to loan.id,
            "name" to loan.name,
            "principalCents" to loan.principalCents,
            "homeValueCents" to loan.homeValueCents,
            "annualRateBps" to loan.annualRateBps,
            "termMonths" to loan.termMonths,
            "rateType" to loan.rateType.name,
            "paymentCadence" to loan.paymentCadence.name,
            "extraMonthlyCents" to loan.extraMonthlyCents,
            "pmiMonthlyCents" to loan.pmiMonthlyCents,
            "pmiAutoDrop" to loan.pmiAutoDrop,
            "escrowMonthlyCents" to loan.escrowMonthlyCents,
            "updatedAtMillis" to loan.updatedAtMillis,
        )
        userRoot.collection("records")
            .document("mortgages")
            .collection("items")
            .document(loan.id)
            .set(loanMap)
            .await()

        for (lump in loan.lumpSums) {
            val lumpMap = mapOf(
                "id" to lump.id,
                "loanId" to loan.id,
                "monthIndex" to lump.monthIndex,
                "amountCents" to lump.amountCents,
                "recastPayment" to lump.recastPayment,
                "label" to lump.label,
            )
            userRoot.collection("records")
                .document("extra_payment_events")
                .collection("items")
                .document(lump.id)
                .set(lumpMap)
                .await()
        }
    }

    private suspend fun syncScenario(userRoot: DocumentReference, scenario: RefiScenarioEntity) {
        val scenarioMap = mapOf(
            "id" to scenario.id,
            "loanId" to scenario.loanId,
            "lenderName" to scenario.lenderName,
            "newRateBps" to scenario.newRateBps,
            "newTermMonths" to scenario.newTermMonths,
            "closingCostsCents" to scenario.closingCostsCents,
            "discountPointsBps" to scenario.discountPointsBps,
            "rollClosingCostsIntoLoan" to scenario.rollClosingCostsIntoLoan,
            "discountRateBps" to scenario.discountRateBps,
            "updatedAtMillis" to scenario.updatedAtMillis,
        )
        userRoot.collection("records")
            .document("refi_scenarios")
            .collection("items")
            .document(scenario.id)
            .set(scenarioMap)
            .await()
    }

    suspend fun recordAiParseAudit(result: ClosingDisclosureParseResult) {
        val uid = authManager.authState.value.uid ?: return
        val db = getDatabase() ?: return
        runCatching {
            val docId = "cd_${System.currentTimeMillis()}"
            db.collection("users")
                .document(uid)
                .collection("ai_history")
                .document(docId)
                .set(
                    mapOf(
                        "lenderName" to result.lenderName,
                        "principalCents" to result.principalCents,
                        "aprBps" to result.aprBps,
                        "termMonths" to result.termMonths,
                        "sourceMode" to result.sourceMode.name,
                        "createdAtMillis" to System.currentTimeMillis(),
                    ),
                )
                .await()
        }
    }
}
