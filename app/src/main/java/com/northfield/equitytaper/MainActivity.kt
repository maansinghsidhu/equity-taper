package com.northfield.equitytaper

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.equitytaper.ui.EquityTaperScreen
import com.northfield.equitytaper.ui.EquityTaperViewModel
import com.northfield.equitytaper.ui.WorkbenchPane
import com.northfield.equitytaper.ui.theme.EquityTaperTheme

class MainActivity : ComponentActivity() {
    private val viewModel: EquityTaperViewModel by viewModels {
        EquityTaperViewModel.Factory(application as EquityTaperApplication, this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            handleShortcutIntent(intent)
        }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            EquityTaperTheme(
                themePreference = state.prefs.themePreference,
                useDynamicColor = state.prefs.useDynamicColor,
            ) {
                EquityTaperScreen(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcutIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        (application as EquityTaperApplication).entitlementRepository.refreshPurchases()
    }

    private fun handleShortcutIntent(intent: Intent?) {
        when (intent?.action) {
            ACTION_EXTRA_SIM -> viewModel.selectPane(WorkbenchPane.CURTAIL)
            ACTION_REFI_CHECK -> viewModel.selectPane(WorkbenchPane.REFI)
        }
    }

    companion object {
        const val ACTION_EXTRA_SIM = "com.northfield.equitytaper.ACTION_EXTRA_SIM"
        const val ACTION_REFI_CHECK = "com.northfield.equitytaper.ACTION_REFI_CHECK"
    }
}
