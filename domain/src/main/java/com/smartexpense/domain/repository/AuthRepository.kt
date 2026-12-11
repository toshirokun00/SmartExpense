package com.smartexpense.domain.repository

interface AuthRepository {

    suspend fun signIn(
        email: String,
        password: String
    )

    suspend fun signUp(
        email: String,
        password: String
    )

    suspend fun signOut()

    /** The Supabase user id, or null when the app is being used offline. */
    suspend fun getCurrentUserId(): String?

    /** True when a real Supabase account is signed in. */
    suspend fun isSignedIn(): Boolean

    /**
     * The id that owns the rows in the local database.
     *
     * Bill, paycheck and recurring rows are scoped by this value. When the app
     * is used offline it must still have an owner so those features keep
     * working, which is what [OFFLINE_OWNER_ID] provides. Syncing still uses
     * [getCurrentUserId], so offline rows are never uploaded accidentally.
     */
    suspend fun getDataOwnerId(): String

    /**
     * Returns the signed-in user's email and account creation date (formatted).
     * Both may be null when no user is signed in.
     */
    suspend fun getCurrentUserDetails(): UserDetails?

    companion object {
        /** Local owner used while the app runs without a Supabase account. */
        const val OFFLINE_OWNER_ID = "local-offline-owner"
    }
}