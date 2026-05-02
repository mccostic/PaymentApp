package org.mypayment.gh.feature.verification.presentation

import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.mvi.util.AppConstants.SIX
import com.mypayment.gh.core.network.BusinessException
import com.mypayment.gh.core.network.UserStore
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeUseCase
import org.mypayment.gh.feature.verification.domain.VerificationException
import org.mypayment.gh.feature.verification.domain.VerificationFlow
import org.mypayment.gh.feature.verification.domain.VerifyCodeUseCase

class VerificationViewModel(
    private val verifyCode: VerifyCodeUseCase,
    private val sendVerificationCodeUseCase: SendVerificationCodeUseCase,
    private val userStore: UserStore
) : MviViewModel<VerificationIntent, VerificationState, VerificationEffect>(
    initialState = VerificationState()
) {

    override suspend fun handleIntent(intent: VerificationIntent) = when (intent) {
        is VerificationIntent.CodeChanged -> {
            val sanitized = intent.value.filter { it.isDigit() }.take(SIX)
            setState { copy(verificationCode = sanitized, error = null, resendSuccess = false) }
        }

        VerificationIntent.Submit -> submit()

        VerificationIntent.ResendCode -> resendCode()

        VerificationIntent.ClearError -> setState { copy(error = null) }

        is VerificationIntent.Initialize -> setState { copy(phoneNumber = intent.phoneNumber) }

        VerificationIntent.HideDialog -> setState { copy(showErrorDialog = false, error = null) }
    }

    private fun submit() {
        val s = state.value
        if (s.verificationCode.length != SIX) {
            setState { copy(error = "Please enter the 6-digit code") }
            return
        }
        setState { copy(loading = true, error = null) }
        launchApi(
            call = { verifyCode(phoneNumber = s.phoneNumber, code = s.verificationCode, requestId = "") },
            onSuccess = { result ->
                setState { copy(loading = false) }
                when (result.flow) {
                    VerificationFlow.SIGNUP -> postEffect(
                        VerificationEffect.NavigateToCompleteSignup(
                            signupTicket = result.signupTicket.orEmpty(),
                            phoneNumber = result.phoneNumber.orEmpty().ifBlank { s.phoneNumber }
                        )
                    )
                    VerificationFlow.LOGIN -> {
                        userStore.save(
                            phone = result.phoneNumber.orEmpty().ifBlank { s.phoneNumber },
                            firstName = result.user?.firstName,
                            lastName = result.user?.lastName,

                        )
                        postEffect(VerificationEffect.NavigateToDashboard)
                    }
                }
            }
        ).invokeOnCompletion { setState { copy(loading = false) } }
    }

    private fun resendCode() {
        val phoneNumber = state.value.phoneNumber
        setState { copy(resendLoading = true, error = null, resendSuccess = false) }
        launchApi(
            call = { sendVerificationCodeUseCase(phoneNumber) },
            onSuccess = {
                setState { copy(resendLoading = false, resendSuccess = true, verificationCode = "") }
                postEffect(VerificationEffect.ShowResendSuccess("New code sent!"))
            }
        ).invokeOnCompletion { setState { copy(resendLoading = false) } }
    }

    private fun handleVerificationError(message: String, attemptsRemaining: Int? = null) {
        setState {
            copy(
                loading = false,
                resendLoading = false,
                error = message,
                attemptsRemaining = attemptsRemaining ?: this.attemptsRemaining
            )
        }
    }

    override fun onBusinessError(e: BusinessException) {
        when (e) {
            is VerificationException.InvalidVerificationCode ->
                handleVerificationError(e.message ?: "Invalid verification code", e.attemptsRemaining)
            is VerificationException.VerificationCodeExpired ->
                handleVerificationError(e.message ?: "Code expired. Please request a new one")
            is VerificationException.TooManyAttempts ->
                handleVerificationError(e.message ?: "Too many attempts. Please try again later")
            is VerificationException.RateLimitExceeded ->
                handleVerificationError(e.message ?: "Too many requests. Please wait before trying again")
            is VerificationException.ServiceUnavailable ->
                handleVerificationError(e.message ?: "Service unavailable. Please try again")
            else -> handleVerificationError(e.message ?: "Verification failed")
        }
    }
}
