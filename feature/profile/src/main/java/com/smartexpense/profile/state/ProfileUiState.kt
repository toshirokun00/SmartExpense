package com.smartexpense.profile.state

data class ProfileUiState(
    val username: String = "",
    val spendoraId: String = "",
    val avatarUri: String? = null,
    val email: String = "",
    val isEmailVisible: Boolean = true,
    /** False while the app is used without an account (offline mode). */
    val isSignedIn: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val saveMessage: String? = null
)
