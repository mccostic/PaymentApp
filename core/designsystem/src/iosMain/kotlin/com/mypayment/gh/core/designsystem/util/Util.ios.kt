package com.mypayment.gh.core.designsystem.util

import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle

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
    CURRENCY_SYMBOLS[currencyCode]?.let { return it }
    val formatter = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterCurrencyStyle
        this.currencyCode = currencyCode
    }
    return formatter.currencySymbol.ifBlank { currencyCode }
}