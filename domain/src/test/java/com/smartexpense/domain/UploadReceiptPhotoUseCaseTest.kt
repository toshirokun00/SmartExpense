package com.smartexpense.domain

import com.smartexpense.domain.model.AppSettings
import com.smartexpense.domain.repository.AuthRepository
import com.smartexpense.domain.repository.ExpenseRepository
import com.smartexpense.domain.repository.SettingsRepository
import com.smartexpense.domain.usecase.UploadReceiptPhotoUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class UploadReceiptPhotoUseCaseTest {

    private lateinit var expenseRepository: ExpenseRepository
    private lateinit var authRepository: AuthRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var useCase: UploadReceiptPhotoUseCase

    @Before
    fun setUp() {
        expenseRepository = mockk()
        authRepository = mockk()
        settingsRepository = mockk()
        useCase = UploadReceiptPhotoUseCase(
            expenseRepository = expenseRepository,
            authRepository = authRepository,
            settingsRepository = settingsRepository
        )
    }

    @Test
    fun `offline receipt keeps the local uri`() = runTest {
        coEvery { authRepository.isSignedIn() } returns false

        assertEquals(
            "content://receipt",
            useCase("content://receipt")
        )
        coVerify(exactly = 0) { expenseRepository.uploadReceiptPhoto(any()) }
    }

    @Test
    fun `paused cloud backup keeps the local uri`() = runTest {
        coEvery { authRepository.isSignedIn() } returns true
        coEvery {
            settingsRepository.getSettings()
        } returns flowOf(AppSettings(cloudBackupEnabled = false))

        assertEquals(
            "content://receipt",
            useCase("content://receipt")
        )
        coVerify(exactly = 0) { expenseRepository.uploadReceiptPhoto(any()) }
    }

    @Test
    fun `signed in receipt is uploaded`() = runTest {
        coEvery { authRepository.isSignedIn() } returns true
        coEvery {
            settingsRepository.getSettings()
        } returns flowOf(AppSettings(cloudBackupEnabled = true))
        coEvery {
            expenseRepository.uploadReceiptPhoto("content://receipt")
        } returns "https://cdn/receipt.jpg"

        assertEquals(
            "https://cdn/receipt.jpg",
            useCase("content://receipt")
        )
        coVerify(exactly = 1) {
            expenseRepository.uploadReceiptPhoto("content://receipt")
        }
    }
}
