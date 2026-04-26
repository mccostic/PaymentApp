package com.mypayment.gh.core.designsystem.util
import java.util.Currency
import java.util.Locale

actual fun currencySymbol(currencyCode: String): String {
    return try {
        Currency.getInstance(currencyCode).getSymbol(Locale.getDefault())
    } catch (_: Exception) {
        currencyCode
    }
}