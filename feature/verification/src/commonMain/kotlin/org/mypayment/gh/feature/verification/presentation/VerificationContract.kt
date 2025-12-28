package org.mypayment.gh.feature.verification.presentation

/**
 * Intent - All possible user actions on verification screen
 */
sealed interface VerificationIntent {
    data class CodeChanged(val value: String) : VerificationIntent
    data class Initialize(val phoneNumber: String, val requestId: String) : VerificationIntent
    data object Submit : VerificationIntent
    data object ResendCode : VerificationIntent
    data object ClearError : VerificationIntent
    data object HideDialog : VerificationIntent
}

/**
 * State - UI state for verification screen
 */
data class VerificationState(
    val phoneNumber: String = "",
    val verificationCode: String = "",
    val loading: Boolean = false,
    val requestId: String = "",
    val resendLoading: Boolean = false,
    val error: String? = null,
    val resendSuccess: Boolean = false,
    val attemptsRemaining: Int? = null,
    val showErrorDialog: Boolean = false,
    val title: String? = null
)

/**
 * Effect - One-time events/side effects
 */
sealed interface VerificationEffect {
    data object NavigateToAddAccount : VerificationEffect
    data object NavigateToDashboard : VerificationEffect
    data class ShowResendSuccess(val message: String) : VerificationEffect
}
