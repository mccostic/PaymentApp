package org.mypayment.gh.feature.auth.presentation

import androidx.lifecycle.viewModelScope
import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import kotlinx.coroutines.launch
import org.mypayment.gh.feature.auth.domain.DetectCountryUseCase
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeUseCase
import org.mypayment.gh.feature.auth.domain.SendVerificationException

/**
 * ViewModel for Phone Number Entry Screen
 */
class PhoneNumberViewModel(
    private val sendVerificationCode: SendVerificationCodeUseCase,
    private val detectCountry: DetectCountryUseCase
) : MviViewModel<PhoneNumberIntent, PhoneNumberState, PhoneNumberEffect>(
    initialState = PhoneNumberState()
) {

    private var hasPickedCountry = false

    init {
        viewModelScope.launch {
            val detected = detectCountry()?.let(PhoneCountry::fromIsoCode) ?: return@launch
            // The answer can arrive late: don't change the country under someone already typing.
            if (!hasPickedCountry && state.value.phoneNumber.isEmpty()) {
                setState { copy(country = detected) }
            }
        }
    }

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

        PhoneNumberIntent.ShowCountryPicker -> {
            setState { copy(showCountryPicker = true) }
        }

        PhoneNumberIntent.HideCountryPicker -> {
            setState { copy(showCountryPicker = false) }
        }

        is PhoneNumberIntent.CountrySelected -> {
            hasPickedCountry = true
            setState { copy(country = intent.country, showCountryPicker = false, error = null) }
        }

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

        val country = state.value.country
        val e164 = country.toE164(phoneNumber)
        if (e164 == null) {
            setState { copy(error = "Please enter a valid ${country.displayName} phone number") }
            return
        }

        setState { copy(loading = true, error = null) }

        launchApi(
            call = { sendVerificationCode(e164) },
            onSuccess = {
                setState { copy(loading = false, error = null) }
                postEffect(PhoneNumberEffect.NavigateToVerification(e164))
            }
        ).invokeOnCompletion {
            setState { copy(loading = false) }
        }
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
