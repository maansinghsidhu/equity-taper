package com.northfield.equitytaper

import android.app.Application
import com.northfield.equitytaper.data.billing.EntitlementRepository
import com.northfield.equitytaper.data.billing.PlayBillingEntitlementRepository
import com.northfield.equitytaper.data.firebase.ClosingDisclosureParserRepository
import com.northfield.equitytaper.data.firebase.CloudSyncRepository
import com.northfield.equitytaper.data.firebase.FirebaseAuthManager
import com.northfield.equitytaper.data.local.EquityTaperDatabase
import com.northfield.equitytaper.data.local.EquityTaperRepository
import com.northfield.equitytaper.data.local.UserPreferencesRepository
import com.northfield.equitytaper.widget.EquityPayoffWidget

class EquityTaperApplication : Application() {
    lateinit var preferencesRepository: UserPreferencesRepository
        private set
    lateinit var mortgageRepository: EquityTaperRepository
        private set
    lateinit var entitlementRepository: EntitlementRepository
        private set
    lateinit var authManager: FirebaseAuthManager
        private set
    lateinit var cloudSyncRepository: CloudSyncRepository
        private set
    lateinit var disclosureParserRepository: ClosingDisclosureParserRepository
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesRepository = UserPreferencesRepository(this)
        val database = EquityTaperDatabase.getInstance(this)
        mortgageRepository = EquityTaperRepository(
            dao = database.mortgageDao(),
            prefs = preferencesRepository,
            onLoansChanged = { EquityPayoffWidget.refreshAll(this) },
        )
        entitlementRepository = PlayBillingEntitlementRepository(this, preferencesRepository)
        authManager = FirebaseAuthManager(this)
        cloudSyncRepository = CloudSyncRepository(
            context = this,
            localRepo = mortgageRepository,
            authManager = authManager,
            prefs = preferencesRepository,
        )
        disclosureParserRepository = ClosingDisclosureParserRepository(this)
    }
}
