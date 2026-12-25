package org.mypayment.gh.feature.history.presentation

internal const val DEFAULT_COUNTRY_CODE = "GH"

/** The country of an E.164 phone number, among those the app lets you sign in with. */
internal fun countryCodeOfPhone(phone: String?): String = when {
    phone == null -> DEFAULT_COUNTRY_CODE
    phone.startsWith("+31") -> "NL"
    phone.startsWith("+1") -> "CA"
    else -> DEFAULT_COUNTRY_CODE
}

/**
 * The flag for a currency: the first two letters of an ISO 4217 code name its country
 * (GHS is Ghana), with "EU" for the euro. Null for the X codes, which belong to no country.
 */
internal fun flagCodeOfCurrency(currency: String): String? =
    currency.takeIf { it.length == 3 && !it.startsWith("X", ignoreCase = true) }?.take(2)
