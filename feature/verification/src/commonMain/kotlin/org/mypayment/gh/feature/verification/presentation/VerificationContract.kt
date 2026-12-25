package org.mypayment.gh.feature.verification.presentation

import com.mypayment.gh.core.designsystem.UiText

sealed interface VerificationIntent {
    data class CodeChanged(val value: String) : VerificationIntent
    data class Initialize(val phoneNumber: String) : VerificationIntent
    data object Submit : VerificationIntent
    data object ResendCode : VerificationIntent
    data object ClearError : VerificationIntent
    data object HideDialog : VerificationIntent
}

data class VerificationState(
    val phoneNumber: String = "",
    val verificationCode: String = "",
    val loading: Boolean = false,
    val resendLoading: Boolean = false,
    val error: UiText? = null,
    val resendSuccess: Boolean = false,
    val attemptsRemaining: Int? = null,
    val showErrorDialog: Boolean = false,
    val title: UiText? = null
)

sealed interface VerificationEffect {
    data class NavigateToCompleteSignup(val signupTicket: String, val phoneNumber: String) : VerificationEffect
    data object NavigateToDashboard : VerificationEffect
    data class ShowResendSuccess(val message: UiText) : VerificationEffect
}
