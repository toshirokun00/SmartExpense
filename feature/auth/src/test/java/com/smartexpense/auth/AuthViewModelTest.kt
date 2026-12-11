package com.smartexpense.auth

import app.cash.turbine.test
import com.smartexpense.auth.effect.AuthEffect
import com.smartexpense.auth.intent.AuthIntent
import com.smartexpense.auth.viewmodel.AuthViewModel
import com.smartexpense.domain.network.NO_INTERNET_MESSAGE
import com.smartexpense.domain.network.NetworkStatusProvider
import com.smartexpense.domain.usecase.AuthUseCase
import com.smartexpense.domain.usecase.ScheduleSyncUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.UnknownHostException


@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private lateinit var authUseCase: AuthUseCase
    private lateinit var scheduleSyncUseCase: ScheduleSyncUseCase
    private lateinit var viewModel: AuthViewModel
    private lateinit var testDispatcher: TestDispatcher

    @Before
    fun setUp() {
        testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)

        authUseCase = mockk(relaxed = true)
        scheduleSyncUseCase = mockk(relaxed = true)
        viewModel = AuthViewModel(authUseCase, scheduleSyncUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `email changed updates ui state`() = runTest(testDispatcher) {
        viewModel.onIntent(AuthIntent.EmailChanged("user@example.com"))

        assertEquals("user@example.com", viewModel.uiState.value.email)
    }

    @Test
    fun `toggle auth mode switches to sign up`() = runTest(testDispatcher) {
        viewModel.onIntent(AuthIntent.ToggleAuthMode)

        assertTrue(viewModel.uiState.value.isSignUp)
    }

    @Test
    fun `password mismatch shows error without signing up`() =
        runTest(testDispatcher) {
            viewModel.onIntent(AuthIntent.EmailChanged("user@example.com"))
            viewModel.onIntent(AuthIntent.PasswordChanged("Password123"))
            viewModel.onIntent(
                AuthIntent.ConfirmPasswordChanged("Different123")
            )
            viewModel.onIntent(AuthIntent.SignUp)

            assertEquals(
                "Passwords do not match",
                viewModel.uiState.value.errorMessage
            )
            assertFalse(viewModel.uiState.value.isLoading)

            coVerify(exactly = 0) {
                authUseCase.signUp(any(), any())
            }
        }

    @Test
    fun `successful sign in emits navigate to home`() =
        runTest(testDispatcher) {
            coEvery {
                authUseCase.signIn("user@example.com", "Password123", true)
            } returns Unit

            viewModel.effect.test {
                viewModel.onIntent(
                    AuthIntent.EmailChanged("user@example.com")
                )
                viewModel.onIntent(
                    AuthIntent.PasswordChanged("Password123")
                )
                viewModel.onIntent(AuthIntent.SignIn)

                advanceUntilIdle()

                assertEquals(
                    AuthEffect.NavigateToHome,
                    awaitItem()
                )
                assertFalse(viewModel.uiState.value.isLoading)

                cancelAndIgnoreRemainingEvents()
            }

            coVerify(exactly = 1) {
                authUseCase.signIn("user@example.com", "Password123", true)
            }
        }

    @Test
    fun `successful sign in schedules a background sync`() =
        runTest(testDispatcher) {
            coEvery {
                authUseCase.signIn("user@example.com", "Password123", true)
            } returns Unit

            viewModel.onIntent(AuthIntent.EmailChanged("user@example.com"))
            viewModel.onIntent(AuthIntent.PasswordChanged("Password123"))
            viewModel.onIntent(AuthIntent.SignIn)

            advanceUntilIdle()

            coVerify(exactly = 1) { scheduleSyncUseCase() }
        }

    @Test
    fun `failed sign in updates error message`() =
        runTest(testDispatcher) {
            coEvery {
                authUseCase.signIn("user@example.com", "wrong", true)
            } throws IllegalArgumentException("Invalid credentials")

            viewModel.onIntent(
                AuthIntent.EmailChanged("user@example.com")
            )
            viewModel.onIntent(AuthIntent.PasswordChanged("wrong"))
            viewModel.onIntent(AuthIntent.SignIn)

            advanceUntilIdle()

            assertEquals(
                "Invalid credentials",
                viewModel.uiState.value.errorMessage
            )
            assertFalse(viewModel.uiState.value.isLoading)
        }

    @Test
    fun `successful sign up with active session emits navigate to home`() =
        runTest(testDispatcher) {
            coEvery {
                authUseCase.signUp("user@example.com", "Password123")
            } returns Unit
            coEvery {
                authUseCase.getCurrentUserId()
            } returns "user-123"

            viewModel.onIntent(
                AuthIntent.EmailChanged("user@example.com")
            )
            viewModel.onIntent(AuthIntent.PasswordChanged("Password123"))
            viewModel.onIntent(
                AuthIntent.ConfirmPasswordChanged("Password123")
            )

            viewModel.effect.test {
                viewModel.onIntent(AuthIntent.SignUp)

                advanceUntilIdle()

                assertEquals(
                    AuthEffect.NavigateToHome,
                    awaitItem()
                )

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `successful sign up without active session emits email confirmation`() =
        runTest(testDispatcher) {
            coEvery {
                authUseCase.signUp("user@example.com", "Password123")
            } returns Unit
            coEvery {
                authUseCase.getCurrentUserId()
            } returns null

            viewModel.onIntent(
                AuthIntent.EmailChanged("user@example.com")
            )
            viewModel.onIntent(AuthIntent.PasswordChanged("Password123"))
            viewModel.onIntent(
                AuthIntent.ConfirmPasswordChanged("Password123")
            )

            viewModel.effect.test {
                viewModel.onIntent(AuthIntent.SignUp)

                advanceUntilIdle()

                assertEquals(
                    AuthEffect.NavigateToEmailConfirmation,
                    awaitItem()
                )

                cancelAndIgnoreRemainingEvents()
            }
        }
    @Test
    fun `offline sign in shows no internet message without calling use case`() =
        runTest(testDispatcher) {
            val offlineViewModel = AuthViewModel(
                authUseCase,
                scheduleSyncUseCase,
                NetworkStatusProvider { false }
            )

            offlineViewModel.onIntent(AuthIntent.SignIn)

            assertEquals(
                NO_INTERNET_MESSAGE,
                offlineViewModel.uiState.value.errorMessage
            )
            coVerify(exactly = 0) { authUseCase.signIn(any(), any(), any()) }
        }

    @Test
    fun `offline sign up shows no internet message without calling use case`() =
        runTest(testDispatcher) {
            val offlineViewModel = AuthViewModel(
                authUseCase,
                scheduleSyncUseCase,
                NetworkStatusProvider { false }
            )
            offlineViewModel.onIntent(AuthIntent.EmailChanged("user@example.com"))
            offlineViewModel.onIntent(AuthIntent.PasswordChanged("Password123"))
            offlineViewModel.onIntent(
                AuthIntent.ConfirmPasswordChanged("Password123")
            )

            offlineViewModel.onIntent(AuthIntent.SignUp)

            assertEquals(
                NO_INTERNET_MESSAGE,
                offlineViewModel.uiState.value.errorMessage
            )
            coVerify(exactly = 0) { authUseCase.signUp(any(), any()) }
        }

    @Test
    fun `network exception is mapped to no internet message`() =
        runTest(testDispatcher) {
            coEvery {
                authUseCase.signIn(any(), any(), any())
            } throws UnknownHostException("Unable to resolve host")

            viewModel.onIntent(AuthIntent.SignIn)
            advanceUntilIdle()

            assertEquals(
                NO_INTERNET_MESSAGE,
                viewModel.uiState.value.errorMessage
            )
        }

    @Test
    fun `repeating the same error creates a fresh message event`() =
        runTest(testDispatcher) {
            coEvery {
                authUseCase.signIn(any(), any(), any())
            } throws IllegalArgumentException("Invalid credentials")

            viewModel.onIntent(AuthIntent.SignIn)
            advanceUntilIdle()
            val firstEventId = viewModel.uiState.value.messageEventId

            viewModel.onIntent(AuthIntent.SignIn)
            advanceUntilIdle()

            assertEquals("Invalid credentials", viewModel.uiState.value.errorMessage)
            assertTrue(viewModel.uiState.value.messageEventId > firstEventId)
        }


    @Test
    fun `sign in with local data asks how to handle it before authenticating`() =
        runTest(testDispatcher) {
            coEvery { authUseCase.requiresLocalDataDecision() } returns true

            viewModel.onIntent(AuthIntent.EmailChanged("user@example.com"))
            viewModel.onIntent(AuthIntent.PasswordChanged("Password123"))
            viewModel.onIntent(AuthIntent.SignIn)
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.showLocalDataChoice)
            assertFalse(viewModel.uiState.value.isLoading)
            coVerify(exactly = 0) { authUseCase.signIn(any(), any(), any()) }
        }

    @Test
    fun `keeping local data signs in with the merge flag`() =
        runTest(testDispatcher) {
            coEvery { authUseCase.requiresLocalDataDecision() } returns true
            coEvery {
                authUseCase.signIn("user@example.com", "Password123", true)
            } returns Unit

            viewModel.onIntent(AuthIntent.EmailChanged("user@example.com"))
            viewModel.onIntent(AuthIntent.PasswordChanged("Password123"))
            viewModel.onIntent(AuthIntent.SignIn)
            advanceUntilIdle()

            viewModel.effect.test {
                viewModel.onIntent(AuthIntent.ChooseKeepLocalData)
                advanceUntilIdle()

                assertEquals(AuthEffect.NavigateToHome, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }

            assertFalse(viewModel.uiState.value.showLocalDataChoice)
            coVerify(exactly = 1) {
                authUseCase.signIn("user@example.com", "Password123", true)
            }
            coVerify(exactly = 1) { scheduleSyncUseCase() }
        }

    @Test
    fun `using cloud data signs in with the replace flag`() =
        runTest(testDispatcher) {
            coEvery { authUseCase.requiresLocalDataDecision() } returns true
            coEvery {
                authUseCase.signIn("user@example.com", "Password123", false)
            } returns Unit

            viewModel.onIntent(AuthIntent.EmailChanged("user@example.com"))
            viewModel.onIntent(AuthIntent.PasswordChanged("Password123"))
            viewModel.onIntent(AuthIntent.SignIn)
            advanceUntilIdle()

            viewModel.effect.test {
                viewModel.onIntent(AuthIntent.ChooseUseCloudData)
                advanceUntilIdle()

                assertEquals(AuthEffect.NavigateToHome, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }

            assertFalse(viewModel.uiState.value.showLocalDataChoice)
            coVerify(exactly = 1) {
                authUseCase.signIn("user@example.com", "Password123", false)
            }
        }

    @Test
    fun `cancelling the local data choice keeps the dialog closed`() =
        runTest(testDispatcher) {
            coEvery { authUseCase.requiresLocalDataDecision() } returns true

            viewModel.onIntent(AuthIntent.SignIn)
            advanceUntilIdle()
            assertTrue(viewModel.uiState.value.showLocalDataChoice)

            viewModel.onIntent(AuthIntent.CancelLocalDataChoice)

            assertFalse(viewModel.uiState.value.showLocalDataChoice)
            coVerify(exactly = 0) { authUseCase.signIn(any(), any(), any()) }
        }

    @Test
    fun `continue offline enables offline mode and navigates home`() =
        runTest(testDispatcher) {
            coEvery { authUseCase.continueOffline() } returns Unit

            viewModel.effect.test {
                viewModel.onIntent(AuthIntent.ContinueOffline)
                advanceUntilIdle()

                assertEquals(AuthEffect.NavigateToHome, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }

            coVerify(exactly = 1) { authUseCase.continueOffline() }
            assertFalse(viewModel.uiState.value.isLoading)
        }

    @Test
    fun `setting sign up mode updates the state directly`() =
        runTest(testDispatcher) {
            viewModel.onIntent(AuthIntent.SetAuthMode(isSignUp = true))

            assertTrue(viewModel.uiState.value.isSignUp)

            viewModel.onIntent(AuthIntent.SetAuthMode(isSignUp = false))

            assertFalse(viewModel.uiState.value.isSignUp)
        }
}
