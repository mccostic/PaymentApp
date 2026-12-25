package org.mypayment.gh.feature.verification.presentation

import com.mypayment.gh.core.designsystem.UiText

sealed interface CompleteSignupIntent {
    data class Initialize(val signupTicket: String, val phoneNumber: String) : CompleteSignupIntent
    data class FirstNameChanged(val value: String) : CompleteSignupIntent
    data class LastNameChanged(val value: String) : CompleteSignupIntent
    data object Submit : CompleteSignupIntent
}

data class CompleteSignupState(
    val signupTicket: String = "",
    val phoneNumber: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val loading: Boolean = false,
    val error: UiText? = null
)

sealed interface CompleteSignupEffect {
    data object NavigateToDashboard : CompleteSignupEffect
}
