package org.mypayment.gh.feature.verification.presentation

import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeUseCase
import org.mypayment.gh.feature.verification.domain.VerificationException
import org.mypayment.gh.feature.verification.domain.VerifyCodeUseCase

/**
 * ViewModel for Verification Code Screen
 */
class VerificationViewModel(
    private val verifyCode: VerifyCodeUseCase,
    private val sendVerificationCodeUseCase: SendVerificationCodeUseCase
) : MviViewModel<VerificationIntent, VerificationState, VerificationEffect>(
    initialState = VerificationState(phoneNumber = "")
) {

    override suspend fun handleIntent(intent: VerificationIntent) = when (intent) {
        is VerificationIntent.CodeChanged -> {
            // Only allow digits and max 6 characters
            val sanitized = intent.value.filter { it.isDigit() }.take(6)
            setState {
                copy(
                    verificationCode = sanitized,
                    error = null,
                    resendSuccess = false
                )
            }
        }

        VerificationIntent.Submit -> submit()

        VerificationIntent.ResendCode -> resendCode()

        VerificationIntent.ClearError -> {
            setState { copy(error = null) }
        }

        is VerificationIntent.Initialize -> {
            setState {
                copy(
                    phoneNumber = intent.phoneNumber,
                    requestId = intent.requestId
                )
            }
        }

        VerificationIntent.HideDialog -> {
            setState {
                copy(
                    showErrorDialog = false,
                    error = null
                )
            }
        }
    }

    private fun submit() {
        val s = state.value
        // Validation
        if (s.verificationCode.length != 6) {
            setState { copy(error = "Please enter the 6-digit code") }
            return
        }
        setState { copy(loading = true, error = null) }
        launchApi(
            call = { verifyCode(phoneNumber = s.phoneNumber, code = s.verificationCode, requestId = s.requestId) },
            onSuccess = { result ->
                setState { copy(loading = false) }
                if (result != null) {
                    postEffect(VerificationEffect.NavigateToDashboard)
                    /*if (result.isNewUser == true) {
                        postEffect(VerificationEffect.NavigateToAddAccount)
                    } else {
                        postEffect(VerificationEffect.NavigateToDashboard)
                    }*/
                }
            }
        ).invokeOnCompletion {
            setState { copy(loading = false) }
        }
    }

    private fun resendCode() {
        val phoneNumber = state.value.phoneNumber
        setState { copy(resendLoading = true, error = null, resendSuccess = false) }
        launchApi(
            call = { sendVerificationCodeUseCase(phoneNumber) },
            onSuccess = {
                setState {
                    copy(
                        resendLoading = false,
                        resendSuccess = true,
                        verificationCode = ""
                    )
                }
                postEffect(VerificationEffect.ShowResendSuccess("New code sent!"))
            }
        ).invokeOnCompletion {
            setState { copy(resendLoading = false) }
        }
    }

    override fun onBusinessError(e: BusinessException) {
        when (e) {
            is VerificationException.InvalidVerificationCode -> {
                val remaining = e.attemptsRemaining
                setState {
                    copy(
                        loading = false,
                        resendLoading = false,
                        error = e.message ?: "Invalid verification code",
                        attemptsRemaining = remaining
                    )
                }
            }

            is VerificationException.VerificationCodeExpired -> {
                setState {
                    copy(
                        loading = false,
                        resendLoading = false,
                        error = e.message ?: "Code expired. Please request a new one"
                    )
                }
            }

            is VerificationException.TooManyAttempts -> {
                setState {
                    copy(
                        loading = false,
                        resendLoading = false,
                        error = e.message ?: "Too many attempts. Please try again later"
                    )
                }
            }

            is VerificationException.RateLimitExceeded -> {
                setState {
                    copy(
                        loading = false,
                        resendLoading = false,
                        error = e.message ?: "Too many requests. Please wait before trying again"
                    )
                }
            }

            is VerificationException.ServiceUnavailable -> {
                setState {
                    copy(
                        loading = false,
                        resendLoading = false,
                        error = e.message ?: "Service unavailable. Please try again"
                    )
                }
            }

            else -> {
                setState {
                    copy(
                        loading = false,
                        resendLoading = false,
                        error = e.message ?: "Verification failed"
                    )
                }
            }
        }
    }
}
