package org.mypayment.gh.feature.history.presentation

internal const val DEFAULT_COUNTRY_CODE = "GH"

/** The country of an E.164 phone number, among those the app lets you sign in with. */
internal fun countryCodeOfPhone(phone: String?): String = when {
    phone == null -> DEFAULT_COUNTRY_CODE
    phone.startsWith("+31") -> "NL"
    phone.startsWith("+1") -> "CA"
    else -> DEFAULT_COUNTRY_CODE
}
