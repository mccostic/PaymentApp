package com.mypayment.gh.core.designsystem.util

import io.fluidsonic.currency.Currency as FluidCurrency

private val CURRENCY_SYMBOLS = mapOf(
    "AED" to "د.إ", "AFN" to "؋",   "ALL" to "L",    "AMD" to "֏",
    "ANG" to "ƒ",   "AOA" to "Kz",  "ARS" to "$",    "AUD" to "A$",
    "AWG" to "ƒ",   "AZN" to "₼",   "BAM" to "KM",   "BBD" to "$",
    "BDT" to "৳",   "BGN" to "лв",  "BHD" to "BD",   "BIF" to "Fr",
    "BMD" to "$",   "BND" to "$",   "BOB" to "Bs.",  "BRL" to "R$",
    "BSD" to "$",   "BTN" to "Nu",  "BWP" to "P",    "BYN" to "Br",
    "BZD" to "$",   "CAD" to "CA$", "CDF" to "Fr",   "CHF" to "Fr",
    "CLP" to "$",   "CNY" to "¥",   "COP" to "$",    "CRC" to "₡",
    "CUP" to "$",   "CVE" to "$",   "CZK" to "Kč",   "DJF" to "Fr",
    "DKK" to "kr",  "DOP" to "$",   "DZD" to "د.ج",  "EGP" to "E£",
    "ERN" to "Nfk", "ETB" to "Br",  "EUR" to "€",    "FJD" to "$",
    "FKP" to "£",   "GBP" to "£",   "GEL" to "₾",    "GHS" to "₵",
    "GIP" to "£",   "GMD" to "D",   "GNF" to "Fr",   "GTQ" to "Q",
    "GYD" to "$",   "HKD" to "HK$", "HNL" to "L",    "HTG" to "G",
    "HUF" to "Ft",  "IDR" to "Rp",  "ILS" to "₪",    "INR" to "₹",
    "IQD" to "ع.د", "IRR" to "﷼",   "ISK" to "kr",   "JMD" to "$",
    "JOD" to "JD",  "JPY" to "¥",   "KES" to "KSh",  "KGS" to "с",
    "KHR" to "៛",   "KMF" to "Fr",  "KPW" to "₩",    "KRW" to "₩",
    "KWD" to "KD",  "KYD" to "$",   "KZT" to "₸",    "LAK" to "₭",
    "LBP" to "ل.ل", "LKR" to "Rs",  "LRD" to "$",    "LSL" to "L",
    "LYD" to "ل.د", "MAD" to "MAD", "MDL" to "L",    "MGA" to "Ar",
    "MKD" to "ден", "MMK" to "K",   "MNT" to "₮",    "MOP" to "P",
    "MRU" to "UM",  "MUR" to "Rs",  "MVR" to "Rf",   "MWK" to "MK",
    "MXN" to "MX$", "MYR" to "RM",  "MZN" to "MT",   "NAD" to "$",
    "NGN" to "₦",   "NIO" to "C$",  "NOK" to "kr",   "NPR" to "Rs",
    "NZD" to "NZ$", "OMR" to "ر.ع","PAB" to "B/.",   "PEN" to "S/",
    "PGK" to "K",   "PHP" to "₱",   "PKR" to "Rs",   "PLN" to "zł",
    "PYG" to "₲",   "QAR" to "ر.ق", "RON" to "lei",  "RSD" to "din",
    "RUB" to "₽",   "RWF" to "RF",  "SAR" to "ر.س",  "SBD" to "$",
    "SCR" to "Rs",  "SDG" to "£",   "SEK" to "kr",   "SGD" to "S$",
    "SHP" to "£",   "SLE" to "Le",  "SOS" to "Sh",   "SRD" to "$",
    "SSP" to "£",   "STN" to "Db",  "SVC" to "₡",    "SYP" to "£",
    "SZL" to "L",   "THB" to "฿",   "TJS" to "SM",   "TMT" to "T",
    "TND" to "د.ت", "TOP" to "T$",  "TRY" to "₺",    "TTD" to "$",
    "TWD" to "$",   "TZS" to "TSh", "UAH" to "₴",    "UGX" to "USh",
    "USD" to "$",   "UYU" to "$",   "UZS" to "so'm", "VED" to "Bs.D",
    "VES" to "Bs.S","VND" to "₫",   "VUV" to "Vt",   "WST" to "T",
    "XAF" to "FCFA","XCD" to "$",   "XOF" to "CFA",  "XPF" to "Fr",
    "YER" to "﷼",   "ZAR" to "R",   "ZMW" to "ZK",   "ZWL" to "$"
)

fun currencySymbol(currencyCode: String): String {
    if (currencyCode.isBlank()) return currencyCode
    return CURRENCY_SYMBOLS[currencyCode.uppercase()] ?: currencyCode
}

fun currencyFractionDigits(currencyCode: String): Int =
    FluidCurrency.forCodeOrNull(currencyCode)?.defaultFractionDigits?.takeIf { it >= 0 } ?: 2
