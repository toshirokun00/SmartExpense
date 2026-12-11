package com.smartexpense.auth.state

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isSignUp: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    /** Increments for every new message so repeated errors re-show the toast. */
    val messageEventId: Long = 0L,
    /**
     * The device already holds offline data and the user is signing in, so the
     * app asks whether to keep that data or use the account's cloud copy.
     */
    val showLocalDataChoice: Boolean = false
)