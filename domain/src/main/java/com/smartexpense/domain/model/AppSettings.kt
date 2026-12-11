package com.smartexpense.domain.model

data class AppSettings(
    val theme: AppTheme = AppTheme.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val budgetAlertThresholds: Set<Int> = BudgetAlertThresholds.DEFAULT,
    val isEmailVisible: Boolean = true,
    val spendoraId: String = "",
    /** Persisted so an offline user is not sent back to the auth screen. */
    val offlineModeEnabled: Boolean = false,
    /** Signed-in users can pause cloud syncing and stay local-only. */
    val cloudBackupEnabled: Boolean = true
)
