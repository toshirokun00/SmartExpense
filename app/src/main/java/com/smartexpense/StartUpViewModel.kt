package com.smartexpense

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartexpense.navigation.AuthRoute
import com.smartexpense.navigation.DashboardRoute
import com.smartexpense.domain.usecase.AuthUseCase
import com.smartexpense.domain.usecase.ScheduleSyncUseCase
import com.smartexpense.domain.usecase.SettingsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

class StartupViewModel(
    private val authUseCase: AuthUseCase,
    private val scheduleSyncUseCase: ScheduleSyncUseCase,
    private val settingsUseCase: SettingsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(StartupUiState())
    val uiState = _uiState.asStateFlow()

    init {
        resolveStartDestination()
    }

    private fun resolveStartDestination() {
        viewModelScope.launch {
            Log.d("StartupViewModel", "Checking authentication session")

            try {
                val userId = withTimeoutOrNull(5_000L.milliseconds) {
                    authUseCase.getCurrentUserId()
                }
                val offlineMode = withTimeoutOrNull(2_000L.milliseconds) {
                    settingsUseCase.getSettings().first().offlineModeEnabled
                } ?: false

                val destination = if (userId != null || offlineMode) {
                    if (userId != null) {
                        scheduleSyncUseCase()
                    }
                    DashboardRoute
                } else {
                    AuthRoute()
                }

                Log.d(
                    "StartupViewModel",
                    "Resolved destination: $destination"
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        startDestination = destination
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(
                    "StartupViewModel",
                    "Session check failed",
                    exception
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        startDestination = AuthRoute()
                    )
                }
            }
        }
    }
}
