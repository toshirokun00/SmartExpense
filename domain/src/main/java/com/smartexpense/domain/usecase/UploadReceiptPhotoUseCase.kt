package com.smartexpense.domain.usecase

import com.smartexpense.domain.repository.AuthRepository
import com.smartexpense.domain.repository.ExpenseRepository
import com.smartexpense.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first

class UploadReceiptPhotoUseCase(
    private val expenseRepository: ExpenseRepository,
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository
) {
    /**
     * Uploads the receipt only when the user has an account and cloud backup
     * is on. Offline or paused users keep the local URI so the expense can
     * still be saved without touching the network.
     */
    suspend operator fun invoke(localUri: String): String? {
        if (!authRepository.isSignedIn()) return localUri
        if (!settingsRepository.getSettings().first().cloudBackupEnabled) {
            return localUri
        }
        return expenseRepository.uploadReceiptPhoto(localUri)
    }
}
