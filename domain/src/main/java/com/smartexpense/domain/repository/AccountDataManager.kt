package com.smartexpense.domain.repository

/**
 * Prepares the local database for the account that just signed in.
 *
 * The app keeps one account's data on the device at a time. When a different
 * account is used, the previous account's rows are removed so its expenses,
 * categories, and budgets can never leak into the new account.
 */
interface AccountDataManager {

    /** True when this device holds expenses, budgets, bills or paychecks. */
    suspend fun hasLocalData(): Boolean

    /**
     * Prepares the local database for the account that just signed in.
     *
     * @param keepLocalData when the app was used offline, keep the rows
     * created on this device and attach them to the account. When false the
     * local rows are replaced by whatever the account restores from the cloud.
     */
    suspend fun onUserAuthenticated(userId: String, keepLocalData: Boolean)

    /**
     * Turns the signed-in account's local copy into private offline data
     * again after sign-out. Local rows are removed so another person using
     * the device cannot see the previous account's data.
     */
    suspend fun onSignedOut()
}
