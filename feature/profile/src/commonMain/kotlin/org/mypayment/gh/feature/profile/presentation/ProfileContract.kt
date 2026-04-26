package org.mypayment.gh.feature.profile.presentation

import com.mypayment.gh.core.designsystem.ThemePreference

sealed interface ProfileIntent {
    data class SetTheme(val pref: ThemePreference) : ProfileIntent
    object Logout : ProfileIntent
}

sealed interface ProfileEffect {
    object NavigateToLogin : ProfileEffect
}

data class ProfileState(
    val userPhone: String? = null,
    val userFirstName: String? = null,
    val userLastName: String? = null,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val isLoggingOut: Boolean = false
)
