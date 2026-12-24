package org.mypayment.gh.feature.auth.presentation

import com.mypayment.gh.core.designsystem.UiText

/**
 * Intent - All possible user actions on phone number screen
 */
sealed interface PhoneNumberIntent {
    data class PhoneNumberChanged(val value: String) : PhoneNumberIntent
    data object Submit : PhoneNumberIntent
    data object ShowCountryPicker : PhoneNumberIntent
    data object HideCountryPicker : PhoneNumberIntent
    data class CountrySelected(val country: PhoneCountry) : PhoneNumberIntent
    data object ClearError : PhoneNumberIntent
    data object HideDialog : PhoneNumberIntent
    data class ShowDialog(val message: UiText?, val title: UiText? = null) : PhoneNumberIntent
}

/**
 * State - UI state for phone number screen
 */
data class PhoneNumberState(
    val phoneNumber: String = "",
    val country: PhoneCountry = PhoneCountry.GHANA,
    val showCountryPicker: Boolean = false,
    val requestId: String = "",
    val loading: Boolean = false,
    val error: UiText? = null,
    val showErrorDialog: Boolean = false,
    val title: UiText? = null
)

/**
 * Effect - One-time events/side effects
 */
sealed interface PhoneNumberEffect {
    data class NavigateToVerification(val phoneNumber: String) : PhoneNumberEffect
}
