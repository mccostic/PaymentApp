package org.mypayment.gh.feature.auth.presentation

import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.mvi.util.AppConstants.TEN
import com.mypayment.gh.core.network.BusinessException
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeUseCase
import org.mypayment.gh.feature.auth.domain.SendVerificationException

/**
 * ViewModel for Phone Number Entry Screen
 */
class PhoneNumberViewModel(
    private val sendVerificationCode: SendVerificationCodeUseCase
) : MviViewModel<PhoneNumberIntent, PhoneNumberState, PhoneNumberEffect>(
    initialState = PhoneNumberState()
) {

    override suspend fun handleIntent(intent: PhoneNumberIntent) = when (intent) {
        is PhoneNumberIntent.PhoneNumberChanged -> {
            setState {
                copy(
                    phoneNumber = intent.value,
                    error = null
                )
            }
        }

        PhoneNumberIntent.Submit -> submit()

        PhoneNumberIntent.ClearError -> {
            setState { copy(error = null) }
        }

        PhoneNumberIntent.HideDialog -> {
            setState {
                copy(
                    showErrorDialog = false,
                    error = null
                )
            }
        }
        is PhoneNumberIntent.ShowDialog -> {
            setState {
                copy(
                    showErrorDialog = true,
                    error = intent.message,
                    title = intent.title
                )
            }
        }
    }

    private fun submit() {
        val phoneNumber = state.value.phoneNumber

        // Validation
        if (phoneNumber.isBlank()) {
            setState { copy(error = "Phone number is required") }
            return
        }

        if (!isValidPhoneNumber(phoneNumber)) {
            setState { copy(error = "Please enter a valid phone number") }
            return
        }

        setState { copy(loading = true, error = null) }

        launchApi(
            call = { sendVerificationCode(phoneNumber) },
            onSuccess = {
                setState { copy(loading = false, error = null) }
                postEffect(PhoneNumberEffect.NavigateToVerification(phoneNumber, it?.requestId.orEmpty()))
            }
        ).invokeOnCompletion {
            setState { copy(loading = false) }
        }
    }

    private fun isValidPhoneNumber(phone: String): Boolean {
        // Basic validation - adjust to your needs
        val cleaned = phone.replace(Regex("[^0-9+]"), "")
        return cleaned.length >= TEN
    }

    override fun onBusinessError(e: BusinessException) {
        when (e) {
            is SendVerificationException.InvalidPhoneNumber -> {
                setState {
                    copy(
                        loading = false,
                        error = e.message ?: "Invalid phone number format"
                    )
                }
            }

            is SendVerificationException.PhoneNumberNotRegistered -> {
                setState {
                    copy(
                        loading = false,
                        error = e.message ?: "Phone number not registered"
                    )
                }
            }

            is SendVerificationException.RateLimitExceeded -> {
                setState {
                    copy(
                        loading = false,
                        error = e.message ?: "Too many attempts. Please try again later"
                    )
                }
            }

            is SendVerificationException.ServiceUnavailable -> {
                setState {
                    copy(
                        loading = false,
                        error = e.message ?: "SMS service unavailable. Please try again"
                    )
                }
            }

            else -> {
                setState {
                    copy(
                        loading = false,
                        error = e.message ?: "Failed to send verification code"
                    )
                }
            }
        }
    }
}
