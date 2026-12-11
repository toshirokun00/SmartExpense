package com.smartexpense.data

import androidx.work.ListenableWorker
import com.smartexpense.data.sync.ExpenseSyncWorker
import com.smartexpense.domain.model.AppSettings
import com.smartexpense.domain.repository.ExpenseRepository
import com.smartexpense.domain.repository.SettingsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ExpenseSyncWorkerTest {

    private lateinit var expenseRepository: ExpenseRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var worker: ExpenseSyncWorker

    @Before
    fun setup() {
        expenseRepository = mockk()
        settingsRepository = mockk()
        coEvery { settingsRepository.getSettings() } returns flowOf(AppSettings())

        worker = ExpenseSyncWorker(
            appContext = mockk(relaxed = true),
            workerParams = mockk(relaxed = true),
            expenseRepository = expenseRepository,
            settingsRepository = settingsRepository
        )
    }

    @Test
    fun `successful sync returns success`() = runTest {
        coEvery {
            expenseRepository.syncPendingExpenses()
        } returns Unit

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.success(), result)

        coVerify(exactly = 1) {
            expenseRepository.syncPendingExpenses()
        }
    }

    @Test
    fun `paused cloud backup skips sync and still succeeds`() = runTest {
        coEvery {
            settingsRepository.getSettings()
        } returns flowOf(AppSettings(cloudBackupEnabled = false))

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.success(), result)

        coVerify(exactly = 0) {
            expenseRepository.syncPendingExpenses()
        }
    }

    @Test
    fun `sync failure returns retry`() = runTest {
        coEvery {
            expenseRepository.syncPendingExpenses()
        } throws IllegalStateException("Network error")

        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.retry(), result)

        coVerify(exactly = 1) {
            expenseRepository.syncPendingExpenses()
        }
    }
}