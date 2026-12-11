package com.smartexpense.domain.usecase

import com.smartexpense.domain.repository.AccountDataManager
import com.smartexpense.domain.repository.AuthRepository
import com.smartexpense.domain.repository.SettingsRepository

class AuthUseCase(
    private val authRepository: AuthRepository,
    private val accountDataManager: AccountDataManager,
    private val settingsRepository: SettingsRepository
) {

    suspend fun signIn(
        email: String,
        password: String,
        keepLocalData: Boolean = true
    ) {
        require(email.isNotBlank()) {
            "Email is required"
        }
        require(password.isNotBlank()) {
            "Password is required"
        }

        authRepository.signIn(
            email = email.trim(),
            password = password
        )

        prepareLocalAccount(keepLocalData)
    }

    suspend fun signUp(
        email: String,
        password: String,
        keepLocalData: Boolean = true
    ) {
        require(email.isNotBlank()) {
            "Email is required"
        }
        require(password.length >= 8) {
            "Password must be at least 8 characters"
        }

        authRepository.signUp(
            email = email.trim(),
            password = password
        )

        prepareLocalAccount(keepLocalData)
    }

    suspend fun signOut() {
        authRepository.signOut()
        // Clear the local copy and return to the offline owner so the next
        // person using this device cannot see the signed-out account's data.
        accountDataManager.onSignedOut()
        settingsRepository.setOfflineModeEnabled(false)
    }

    /**
     * Lets the user enter the app without an account. Their data stays in the
     * local database only until they choose to sign up or sign in.
     */
    suspend fun continueOffline() {
        settingsRepository.setOfflineModeEnabled(true)
    }

    /**
     * True when the app is offline and already holds data. Signing in then
     * needs an explicit keep-or-replace decision so offline work is never
     * silently discarded or merged into an existing account.
     */
    suspend fun requiresLocalDataDecision(): Boolean {
        if (authRepository.isSignedIn()) return false
        return accountDataManager.hasLocalData()
    }

    suspend fun isSignedIn(): Boolean = authRepository.isSignedIn()

    suspend fun getCurrentUserId(): String? {
        return authRepository.getCurrentUserId()
    }

    suspend fun getDataOwnerId(): String {
        return authRepository.getDataOwnerId()
    }

    /**
     * Sign-up may only return a user once the email is confirmed, so there is
     * nothing to prepare in that case.
     */
    private suspend fun prepareLocalAccount(keepLocalData: Boolean) {
        val userId = authRepository.getCurrentUserId() ?: return

        accountDataManager.onUserAuthenticated(
            userId = userId,
            keepLocalData = keepLocalData
        )
        settingsRepository.setCloudBackupEnabled(true)
        settingsRepository.setOfflineModeEnabled(false)
    }
}
