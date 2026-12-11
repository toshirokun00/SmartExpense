package com.smartexpense.domain

import com.smartexpense.domain.repository.AccountDataManager
import com.smartexpense.domain.repository.AuthRepository
import com.smartexpense.domain.repository.SettingsRepository
import com.smartexpense.domain.usecase.AuthUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class AuthUseCaseTest {

    private lateinit var authRepository: AuthRepository
    private lateinit var accountDataManager: AccountDataManager
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var authUseCase: AuthUseCase

    @Before
    fun setUp() {
        authRepository = mockk(relaxed = true)
        accountDataManager = mockk(relaxed = true)
        settingsRepository = mockk(relaxed = true)
        authUseCase = AuthUseCase(
            authRepository,
            accountDataManager,
            settingsRepository
        )
    }

    @Test
    fun signInPreparesLocalAccountForAuthenticatedUser() = runTest {
        coEvery {
            authRepository.getCurrentUserId()
        } returns "user-123"

        authUseCase.signIn("user@example.com", "password123")

        coVerify(exactly = 1) {
            accountDataManager.onUserAuthenticated(
                userId = "user-123",
                keepLocalData = true
            )
        }
    }

    @Test
    fun signUpPreparesLocalAccountForAuthenticatedUser() = runTest {
        coEvery {
            authRepository.getCurrentUserId()
        } returns "user-456"

        authUseCase.signUp("user@example.com", "password123")

        coVerify(exactly = 1) {
            accountDataManager.onUserAuthenticated(
                userId = "user-456",
                keepLocalData = true
            )
        }
    }

    @Test
    fun signUpWithoutConfirmedUserDoesNotPrepareLocalAccount() = runTest {
        coEvery {
            authRepository.getCurrentUserId()
        } returns null

        authUseCase.signUp("user@example.com", "password123")

        coVerify(exactly = 0) {
            accountDataManager.onUserAuthenticated(any(), any())
        }
    }

    @Test
    fun signInWithValidCredentialsCallsRepository() = runTest {
        coEvery {
            authRepository.signIn("user@example.com", "password123")
        } returns Unit

        authUseCase.signIn(" user@example.com ", "password123")

        coVerify(exactly = 1) {
            authRepository.signIn("user@example.com", "password123")
        }
    }

    @Test
    fun signInWithBlankEmailThrowsException() = runTest {
        try {
            authUseCase.signIn(" ", "password123")
            fail("Expected IllegalArgumentException")
        } catch (exception: IllegalArgumentException) {
            assertEquals("Email is required", exception.message)
        }

        coVerify(exactly = 0) {
            authRepository.signIn(any(), any())
        }
    }

    @Test
    fun signInWithBlankPasswordThrowsException() = runTest {
        try {
            authUseCase.signIn("user@example.com", " ")
            fail("Expected IllegalArgumentException")
        } catch (exception: IllegalArgumentException) {
            assertEquals("Password is required", exception.message)
        }

        coVerify(exactly = 0) {
            authRepository.signIn(any(), any())
        }
    }

    @Test
    fun signUpWithValidCredentialsCallsRepository() = runTest {
        coEvery {
            authRepository.signUp("user@example.com", "password123")
        } returns Unit

        authUseCase.signUp(" user@example.com ", "password123")

        coVerify(exactly = 1) {
            authRepository.signUp("user@example.com", "password123")
        }
    }

    @Test
    fun signUpWithShortPasswordThrowsException() = runTest {
        try {
            authUseCase.signUp("user@example.com", "short")
            fail("Expected IllegalArgumentException")
        } catch (exception: IllegalArgumentException) {
            assertEquals(
                "Password must be at least 8 characters",
                exception.message
            )
        }

        coVerify(exactly = 0) {
            authRepository.signUp(any(), any())
        }
    }

    @Test
    fun signOutCallsRepository() = runTest {
        coEvery { authRepository.signOut() } returns Unit

        authUseCase.signOut()

        coVerify(exactly = 1) {
            authRepository.signOut()
        }
    }

    @Test
    fun getCurrentUserIdReturnsRepositoryValue() = runTest {
        coEvery {
            authRepository.getCurrentUserId()
        } returns "user-123"

        assertEquals("user-123", authUseCase.getCurrentUserId())
    }

    @Test
    fun getCurrentUserIdReturnsNullWhenSignedOut() = runTest {
        coEvery {
            authRepository.getCurrentUserId()
        } returns null

        assertNull(authUseCase.getCurrentUserId())
    }

    @Test
    fun continueOfflinePersistsOfflineMode() = runTest {
        authUseCase.continueOffline()

        coVerify(exactly = 1) {
            settingsRepository.setOfflineModeEnabled(true)
        }
        coVerify(exactly = 0) {
            authRepository.signIn(any(), any())
            accountDataManager.onUserAuthenticated(any(), any())
        }
    }

    @Test
    fun requiresLocalDataDecisionIsFalseWhenSignedIn() = runTest {
        coEvery { authRepository.isSignedIn() } returns true
        coEvery { accountDataManager.hasLocalData() } returns true

        assertEquals(false, authUseCase.requiresLocalDataDecision())
    }

    @Test
    fun requiresLocalDataDecisionIsTrueForOfflineData() = runTest {
        coEvery { authRepository.isSignedIn() } returns false
        coEvery { accountDataManager.hasLocalData() } returns true

        assertEquals(true, authUseCase.requiresLocalDataDecision())
    }

    @Test
    fun requiresLocalDataDecisionIsFalseWithoutLocalData() = runTest {
        coEvery { authRepository.isSignedIn() } returns false
        coEvery { accountDataManager.hasLocalData() } returns false

        assertEquals(false, authUseCase.requiresLocalDataDecision())
    }

    @Test
    fun signInCanReplaceLocalDataWithCloudCopy() = runTest {
        coEvery { authRepository.getCurrentUserId() } returns "user-123"

        authUseCase.signIn(
            email = "user@example.com",
            password = "password123",
            keepLocalData = false
        )

        coVerify(exactly = 1) {
            accountDataManager.onUserAuthenticated(
                userId = "user-123",
                keepLocalData = false
            )
        }
    }

    @Test
    fun signOutClearsLocalAccountAndLeavesOfflineMode() = runTest {
        authUseCase.signOut()

        coVerify(exactly = 1) {
            authRepository.signOut()
            accountDataManager.onSignedOut()
            settingsRepository.setOfflineModeEnabled(false)
        }
    }
}