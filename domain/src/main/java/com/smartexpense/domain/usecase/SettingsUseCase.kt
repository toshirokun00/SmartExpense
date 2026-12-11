package com.smartexpense.domain.usecase

import com.smartexpense.domain.model.AppSettings
import com.smartexpense.domain.model.AppTheme
import com.smartexpense.domain.model.BudgetAlertThresholds
import com.smartexpense.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsUseCase(
    private val repository: SettingsRepository
) {
    fun getSettings(): Flow<AppSettings> {
        return repository.getSettings()
    }

    suspend fun setTheme(theme: AppTheme) {
        repository.setTheme(theme)
    }

    suspend fun setNotificationsEnabled(
        enabled: Boolean
    ) {
        repository.setNotificationsEnabled(enabled)
    }

    suspend fun setBudgetAlertThresholds(
        thresholds: Set<Int>
    ) {
        repository.setBudgetAlertThresholds(
            BudgetAlertThresholds.normalize(thresholds)
        )
    }

    suspend fun setEmailVisible(visible: Boolean) {
        repository.setEmailVisible(visible)
    }

    suspend fun setSpendoraId(spendoraId: String) {
        repository.setSpendoraId(spendoraId)
    }

    suspend fun setOfflineModeEnabled(enabled: Boolean) {
        repository.setOfflineModeEnabled(enabled)
    }

    suspend fun setCloudBackupEnabled(enabled: Boolean) {
        repository.setCloudBackupEnabled(enabled)
    }
}
