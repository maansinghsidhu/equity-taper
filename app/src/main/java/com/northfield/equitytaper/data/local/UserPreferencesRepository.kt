package com.northfield.equitytaper.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.equityTaperDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "equity_taper_prefs",
)

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferencesState(
    val activeLoanId: String? = null,
    val useDynamicColor: Boolean = false,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val debugProPreview: Boolean = false,
    val seededInitialSample: Boolean = false,
    val lastSyncedAtMillis: Long = 0L,
)

class UserPreferencesRepository(
    private val context: Context,
) {
    private object Keys {
        val ACTIVE_LOAN_ID = stringPreferencesKey("active_loan_id")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val SEEDED_SAMPLE = booleanPreferencesKey("seeded_initial_sample")
        val LAST_SYNCED_MILLIS = longPreferencesKey("last_synced_at_millis")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.equityTaperDataStore.data
        .map { prefs ->
            UserPreferencesState(
                activeLoanId = prefs[Keys.ACTIVE_LOAN_ID],
                useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
                themePreference = runCatching {
                    ThemePreference.valueOf(prefs[Keys.THEME_MODE] ?: ThemePreference.SYSTEM.name)
                }.getOrDefault(ThemePreference.SYSTEM),
                debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
                seededInitialSample = prefs[Keys.SEEDED_SAMPLE] ?: false,
                lastSyncedAtMillis = prefs[Keys.LAST_SYNCED_MILLIS] ?: 0L,
            )
        }
        .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): UserPreferencesState = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setActiveLoanId(loanId: String?) {
        withContext(Dispatchers.IO) {
            context.equityTaperDataStore.edit { prefs ->
                if (loanId == null) {
                    prefs.remove(Keys.ACTIVE_LOAN_ID)
                } else {
                    prefs[Keys.ACTIVE_LOAN_ID] = loanId
                }
            }
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.equityTaperDataStore.edit { prefs ->
                prefs[Keys.USE_DYNAMIC_COLOR] = enabled
            }
        }
    }

    suspend fun setThemePreference(mode: ThemePreference) {
        withContext(Dispatchers.IO) {
            context.equityTaperDataStore.edit { prefs ->
                prefs[Keys.THEME_MODE] = mode.name
            }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.equityTaperDataStore.edit { prefs ->
                prefs[Keys.DEBUG_PRO_PREVIEW] = enabled
            }
        }
    }

    suspend fun markSampleSeeded() {
        withContext(Dispatchers.IO) {
            context.equityTaperDataStore.edit { prefs ->
                prefs[Keys.SEEDED_SAMPLE] = true
            }
        }
    }

    suspend fun setLastSyncedAt(millis: Long) {
        withContext(Dispatchers.IO) {
            context.equityTaperDataStore.edit { prefs ->
                prefs[Keys.LAST_SYNCED_MILLIS] = millis
            }
        }
    }

    suspend fun clearAll() {
        withContext(Dispatchers.IO) {
            context.equityTaperDataStore.edit { it.clear() }
        }
    }
}
