package com.mypayment.gh.core.designsystem.util

import java.util.Currency
import java.util.Locale

private val CURRENCY_SYMBOLS = mapOf(
    "GHS" to "₵",  "NGN" to "₦",  "KES" to "KSh", "TZS" to "TSh",
    "UGX" to "USh", "ZAR" to "R",  "XOF" to "CFA", "XAF" to "FCFA",
    "RWF" to "RF",  "ETB" to "Br", "MAD" to "MAD", "EGP" to "E£",
    "USD" to "$",   "EUR" to "€",  "GBP" to "£",   "JPY" to "¥",
    "CNY" to "¥",   "CAD" to "CA$","AUD" to "A$",  "CHF" to "CHF",
    "INR" to "₹",   "BRL" to "R$", "MXN" to "MX$"
)

actual fun currencySymbol(currencyCode: String): String {
    if (currencyCode.isBlank()) return currencyCode
    return CURRENCY_SYMBOLS[currencyCode] ?: try {
        Currency.getInstance(currencyCode).getSymbol(Locale.getDefault())
    } catch (_: Exception) {
        currencyCode
    }
}