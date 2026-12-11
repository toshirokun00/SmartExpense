package com.smartexpense.data.repositoryimpl

import android.content.Context
import androidx.core.content.edit
import com.smartexpense.database.AppDatabase
import com.smartexpense.domain.repository.AccountDataManager
import com.smartexpense.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Owns the boundary between offline data and a signed-in account.
 *
 * Local rows are scoped by an owner id. While the app is offline that owner is
 * [AuthRepository.OFFLINE_OWNER_ID]; after sign-in it is the Supabase user id.
 * This class either attaches the offline rows to the account ("keep") or wipes
 * them before the cloud copy is pulled ("replace").
 */
class AccountDataManagerImpl(
    private val context: Context,
    private val database: AppDatabase
) : AccountDataManager {

    override suspend fun hasLocalData(): Boolean = withContext(Dispatchers.IO) {
        database.openHelper.readableDatabase.query(HAS_DATA_QUERY).use { cursor ->
            cursor.moveToFirst() && cursor.getInt(0) == 1
        }
    }

    override suspend fun onUserAuthenticated(
        userId: String,
        keepLocalData: Boolean
    ) = withContext(Dispatchers.IO) {
        val preferences = preferences()
        val previousOwner = preferences.getString(KEY_LAST_OWNER_ID, null)
            ?: preferences.getString(LEGACY_KEY_LAST_USER_ID, null)
        val wasOffline = previousOwner == null ||
            previousOwner == AuthRepository.OFFLINE_OWNER_ID

        when {
            previousOwner == userId -> Unit

            wasOffline -> {
                if (keepLocalData) {
                    claimOfflineRows(
                        oldOwnerId = previousOwner
                            ?: AuthRepository.OFFLINE_OWNER_ID,
                        newOwnerId = userId
                    )
                } else if (hasAnyRows()) {
                    // The user chose the account's cloud copy. Drop the local
                    // rows first so the restore starts from a clean slate.
                    database.clearAllTables()
                }
            }

            else -> {
                // A different real account was used before. Its rows are not
                // scoped strongly enough to be shown under the new account.
                database.clearAllTables()
            }
        }

        preferences.edit {
            putString(KEY_LAST_OWNER_ID, userId)
        }
    }

    override suspend fun onSignedOut() = withContext(Dispatchers.IO) {
        // The account's rows are cleared so the next offline session starts
        // empty and cannot reveal the previous user's data.
        database.clearAllTables()
        preferences().edit {
            putString(KEY_LAST_OWNER_ID, AuthRepository.OFFLINE_OWNER_ID)
        }
    }

    private fun claimOfflineRows(oldOwnerId: String, newOwnerId: String) {
        if (oldOwnerId == newOwnerId) return

        database.runInTransaction {
            val db = database.openHelper.writableDatabase
            OWNED_TABLES.forEach { table ->
                db.execSQL(
                    "UPDATE $table SET userId = ? WHERE userId = ?",
                    arrayOf(newOwnerId, oldOwnerId)
                )
            }
            // A nickname/avatar chosen offline should follow the user into the
            // account unless the account already has its own profile row.
            val accountHasProfile = db.query(
                "SELECT 1 FROM user_profiles WHERE userId = ? LIMIT 1",
                arrayOf(newOwnerId)
            ).use { it.moveToFirst() }
            if (accountHasProfile) {
                db.execSQL(
                    "DELETE FROM user_profiles WHERE userId = ?",
                    arrayOf(oldOwnerId)
                )
            } else {
                db.execSQL(
                    "UPDATE user_profiles SET userId = ? WHERE userId = ?",
                    arrayOf(newOwnerId, oldOwnerId)
                )
            }
        }
    }

    private fun hasAnyRows(): Boolean =
        database.openHelper.readableDatabase.query(HAS_DATA_QUERY).use { cursor ->
            cursor.moveToFirst() && cursor.getInt(0) == 1
        }

    private fun preferences() = context.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    private companion object {
        const val PREFERENCES_NAME = "account_session"
        const val KEY_LAST_OWNER_ID = "last_owner_id"
        const val LEGACY_KEY_LAST_USER_ID = "last_user_id"

        val OWNED_TABLES = listOf(
            "expenses",
            "budgets",
            "bills",
            "bill_payments",
            "paychecks",
            "paycheck_bills",
            "paycheck_schedules",
            "recurring_schedules"
        )

        val HAS_DATA_QUERY = """
            SELECT EXISTS(SELECT 1 FROM expenses)
                OR EXISTS(SELECT 1 FROM budgets)
                OR EXISTS(SELECT 1 FROM bills)
                OR EXISTS(SELECT 1 FROM bill_payments)
                OR EXISTS(SELECT 1 FROM paychecks)
                OR EXISTS(SELECT 1 FROM paycheck_schedules)
                OR EXISTS(SELECT 1 FROM recurring_schedules)
                OR EXISTS(SELECT 1 FROM categories)
                OR EXISTS(SELECT 1 FROM user_profiles)
        """.trimIndent()
    }
}
