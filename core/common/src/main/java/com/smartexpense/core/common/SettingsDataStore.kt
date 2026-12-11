package com.smartexpense.core.common

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.smartexpense.core.common.SettingsDataStore.Keys.BUDGET_ALERT_THRESHOLDS
import com.smartexpense.core.common.SettingsDataStore.Keys.BUDGET_ALERT_THRESHOLDS_CONFIGURED
import com.smartexpense.core.common.SettingsDataStore.Keys.CLOUD_BACKUP_ENABLED
import com.smartexpense.core.common.SettingsDataStore.Keys.EMAIL_VISIBLE
import com.smartexpense.core.common.SettingsDataStore.Keys.NOTIFICATIONS_ENABLED
import com.smartexpense.core.common.SettingsDataStore.Keys.OFFLINE_MODE_ENABLED
import com.smartexpense.core.common.SettingsDataStore.Keys.SPENDORA_ID
import com.smartexpense.core.common.SettingsDataStore.Keys.THEME
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


private val Context.settingsDataStore by preferencesDataStore(
    name = "settings"
)

class SettingsDataStore(
    private val context: Context
)  {

    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val BUDGET_ALERT_THRESHOLDS = stringSetPreferencesKey("budget_alert_thresholds")
        val BUDGET_ALERT_THRESHOLDS_CONFIGURED =
            booleanPreferencesKey("budget_alert_thresholds_configured")
        val EMAIL_VISIBLE = booleanPreferencesKey("email_visible")
        val SPENDORA_ID = stringPreferencesKey("spendora_id")
        val OFFLINE_MODE_ENABLED = booleanPreferencesKey("offline_mode_enabled")
        val CLOUD_BACKUP_ENABLED = booleanPreferencesKey("cloud_backup_enabled")
    }

        val theme: Flow<String> =
            context.settingsDataStore.data.map { preferences ->
                preferences[THEME] ?: "SYSTEM"
            }

        val notificationsEnabled: Flow<Boolean> =
            context.settingsDataStore.data.map { preferences ->
                preferences[NOTIFICATIONS_ENABLED] ?: true
            }

        /** Whether the signed-in user's email is shown on the Profile screen. */
        val emailVisible: Flow<Boolean> =
            context.settingsDataStore.data.map { preferences ->
                preferences[EMAIL_VISIBLE] ?: true
            }

        /** Cached public Spendora account ID for offline display. */
        val spendoraId: Flow<String> =
            context.settingsDataStore.data.map { preferences ->
                preferences[SPENDORA_ID] ?: ""
            }

        /**
         * Whether the user chose to continue without an account. Keeps the
         * startup flow in the app instead of returning to the auth screen.
         */
        val offlineModeEnabled: Flow<Boolean> =
            context.settingsDataStore.data.map { preferences ->
                preferences[OFFLINE_MODE_ENABLED] ?: false
            }

        /** Whether signed-in data is allowed to sync to the cloud. */
        val cloudBackupEnabled: Flow<Boolean> =
            context.settingsDataStore.data.map { preferences ->
                preferences[CLOUD_BACKUP_ENABLED] ?: true
            }

        /**
         * Persisted budget alert thresholds.
         *
         * Emits `null` when the user has never configured thresholds so the
         * repository can apply its defaults. Once configured, an empty set is a
         * valid value meaning "no budget alerts" and is emitted as-is.
         */
        val budgetAlertThresholds: Flow<Set<Int>?> =
            context.settingsDataStore.data.map { preferences ->
                val configured =
                    preferences[BUDGET_ALERT_THRESHOLDS_CONFIGURED] == true ||
                        preferences.contains(BUDGET_ALERT_THRESHOLDS)

                if (!configured) {
                    null
                } else {
                    preferences[BUDGET_ALERT_THRESHOLDS]
                        ?.mapNotNull { it.toIntOrNull() }
                        ?.toSet()
                        ?: emptySet()
                }
            }

        suspend fun setTheme(theme: String) {
            context.settingsDataStore.edit { preferences ->
                preferences[THEME] = theme
            }
        }

        suspend fun setNotificationsEnabled(enabled: Boolean) {
            context.settingsDataStore.edit { preferences ->
                preferences[NOTIFICATIONS_ENABLED] = enabled
            }
        }

        suspend fun setEmailVisible(visible: Boolean) {
            context.settingsDataStore.edit { preferences ->
                preferences[EMAIL_VISIBLE] = visible
            }
        }

        suspend fun setSpendoraId(spendoraId: String) {
            context.settingsDataStore.edit { preferences ->
                preferences[SPENDORA_ID] = spendoraId
            }
        }

        suspend fun setOfflineModeEnabled(enabled: Boolean) {
            context.settingsDataStore.edit { preferences ->
                preferences[OFFLINE_MODE_ENABLED] = enabled
            }
        }

        suspend fun setCloudBackupEnabled(enabled: Boolean) {
            context.settingsDataStore.edit { preferences ->
                preferences[CLOUD_BACKUP_ENABLED] = enabled
            }
        }

        suspend fun setBudgetAlertThresholds(thresholds: Set<Int>) {
            context.settingsDataStore.edit { preferences ->
                preferences[BUDGET_ALERT_THRESHOLDS] =
                    thresholds.map { it.toString() }.toSet()
                preferences[BUDGET_ALERT_THRESHOLDS_CONFIGURED] = true
            }
        }
}
