package org.mypayment.gh.feature.verification.presentation

import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.mvi.util.AppConstants.SIX
import com.mypayment.gh.core.network.BusinessException
import com.mypayment.gh.core.network.UserStore
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeUseCase
import org.mypayment.gh.feature.verification.domain.VerificationException
import org.mypayment.gh.feature.verification.domain.VerificationFlow
import org.mypayment.gh.feature.verification.domain.VerifyCodeUseCase
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.code_expired
import paymentapp.core.designsystem.generated.resources.enter_six_digit_code
import paymentapp.core.designsystem.generated.resources.invalid_code
import paymentapp.core.designsystem.generated.resources.new_code_sent
import paymentapp.core.designsystem.generated.resources.service_unavailable
import paymentapp.core.designsystem.generated.resources.too_many_attempts
import paymentapp.core.designsystem.generated.resources.too_many_requests
import paymentapp.core.designsystem.generated.resources.verification_failed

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
            setState { copy(error = UiText.of(Res.string.enter_six_digit_code)) }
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
                postEffect(VerificationEffect.ShowResendSuccess(UiText.of(Res.string.new_code_sent)))
            }
        ).invokeOnCompletion { setState { copy(resendLoading = false) } }
    }

    private fun handleVerificationError(message: UiText, attemptsRemaining: Int? = null) {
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
                handleVerificationError(UiText.orElse(e.message, Res.string.invalid_code), e.attemptsRemaining)
            is VerificationException.VerificationCodeExpired ->
                handleVerificationError(UiText.orElse(e.message, Res.string.code_expired))
            is VerificationException.TooManyAttempts ->
                handleVerificationError(UiText.orElse(e.message, Res.string.too_many_attempts))
            is VerificationException.RateLimitExceeded ->
                handleVerificationError(UiText.orElse(e.message, Res.string.too_many_requests))
            is VerificationException.ServiceUnavailable ->
                handleVerificationError(UiText.orElse(e.message, Res.string.service_unavailable))
            else -> handleVerificationError(UiText.orElse(e.message, Res.string.verification_failed))
        }
    }
}
