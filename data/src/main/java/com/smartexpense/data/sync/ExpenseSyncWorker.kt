package com.smartexpense.data.sync

import android.content.ContentValues.TAG
import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.smartexpense.domain.repository.ExpenseRepository
import com.smartexpense.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.CancellationException

class ExpenseSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters,
    private val expenseRepository: ExpenseRepository,
    private val settingsRepository: SettingsRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "Expense sync worker started")

        // Cloud backup can be paused while the user stays signed in. The
        // preference is read on every run so a queued worker cannot upload
        // after the user turned syncing off.
        if (!settingsRepository.getSettings().first().cloudBackupEnabled) {
            Log.d(TAG, "Cloud backup is disabled; skipping sync")
            return Result.success()
        }

        return try {
            expenseRepository.syncPendingExpenses()
            Log.d(TAG, "Expense sync completed successfully")
            Result.success()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e(TAG, "Expense sync failed", exception)
            Result.retry()
        }
    }
    companion object {
        private const val TAG = "ExpenseSyncWorker"
    }
}
