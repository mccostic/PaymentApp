package org.mypayment.gh.feature.auth.presentation

import androidx.lifecycle.viewModelScope
import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import kotlinx.coroutines.launch
import org.mypayment.gh.feature.auth.domain.DetectCountryUseCase
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeUseCase
import org.mypayment.gh.feature.auth.domain.SendVerificationException
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.phone_invalid_for_country
import paymentapp.core.designsystem.generated.resources.phone_invalid_format
import paymentapp.core.designsystem.generated.resources.phone_not_registered
import paymentapp.core.designsystem.generated.resources.phone_required
import paymentapp.core.designsystem.generated.resources.send_code_failed
import paymentapp.core.designsystem.generated.resources.sms_unavailable
import paymentapp.core.designsystem.generated.resources.too_many_attempts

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
            setState { copy(error = UiText.of(Res.string.phone_required)) }
            return
        }

        val country = state.value.country
        val e164 = country.toE164(phoneNumber)
        if (e164 == null) {
            setState { copy(error = UiText.of(Res.string.phone_invalid_for_country, UiText.of(country.nameResource))) }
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
                        error = UiText.orElse(e.message, Res.string.phone_invalid_format)
                    )
                }
            }

            is SendVerificationException.PhoneNumberNotRegistered -> {
                setState {
                    copy(
                        loading = false,
                        error = UiText.orElse(e.message, Res.string.phone_not_registered)
                    )
                }
            }

            is SendVerificationException.RateLimitExceeded -> {
                setState {
                    copy(
                        loading = false,
                        error = UiText.orElse(e.message, Res.string.too_many_attempts)
                    )
                }
            }

            is SendVerificationException.ServiceUnavailable -> {
                setState {
                    copy(
                        loading = false,
                        error = UiText.orElse(e.message, Res.string.sms_unavailable)
                    )
                }
            }

            else -> {
                setState {
                    copy(
                        loading = false,
                        error = UiText.orElse(e.message, Res.string.send_code_failed)
                    )
                }
            }
        }
    }
}
