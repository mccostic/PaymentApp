package com.mypayment.gh.core.designsystem.util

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
    "NZD" to "NZ$", "OMR" to "ر.ع", "PAB" to "B/.",  "PEN" to "S/",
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

// Currencies that don't use 2 decimal places (sourced from ISO 4217).
// 0 = no minor unit (e.g. JPY), 3 = milli-unit (e.g. KWD).
private val CURRENCY_FRACTION_DIGITS = mapOf(
    "BHD" to 3, "IQD" to 3, "JOD" to 3, "KWD" to 3, "LYD" to 3, "OMR" to 3, "TND" to 3,
    "BIF" to 0, "CLP" to 0, "DJF" to 0, "GNF" to 0, "ISK" to 0, "JPY" to 0, "KMF" to 0,
    "KPW" to 0, "KRW" to 0, "MGA" to 0, "PYG" to 0, "RWF" to 0, "UGX" to 0, "VND" to 0,
    "VUV" to 0, "XAF" to 0, "XOF" to 0, "XPF" to 0
)

fun currencySymbol(currencyCode: String): String {
    if (currencyCode.isBlank()) return currencyCode
    return CURRENCY_SYMBOLS[currencyCode.uppercase()] ?: currencyCode
}

fun currencyFractionDigits(currencyCode: String): Int =
    CURRENCY_FRACTION_DIGITS[currencyCode.uppercase()] ?: 2

fun countryFlagEmoji(countryCode: String): String {
    if (countryCode.length != 2) return ""
    val base = 0x1F1E6 - 'A'.code
    return countryCode.uppercase().map { char ->
        val cp = char.code + base
        val high = ((cp - 0x10000) shr 10) + 0xD800
        val low = ((cp - 0x10000) and 0x3FF) + 0xDC00
        "${high.toChar()}${low.toChar()}"
    }.joinToString("")
}

// Currency → ISO 3166-1 alpha-2 (or ISO 3166-1 regional) country code.
// Multi-country currencies use a best-fit regional code (EUR→EU, USD→US, XAF/XOF→regional).
private val CURRENCY_COUNTRY = mapOf(
    "EUR" to "EU", "USD" to "US", "XAF" to "CM", "XOF" to "SN", "XPF" to "PF",
    "AED" to "AE", "AFN" to "AF", "ALL" to "AL", "AMD" to "AM", "AOA" to "AO",
    "ARS" to "AR", "AUD" to "AU", "AZN" to "AZ", "BAM" to "BA", "BBD" to "BB",
    "BDT" to "BD", "BGN" to "BG", "BHD" to "BH", "BIF" to "BI", "BND" to "BN",
    "BOB" to "BO", "BRL" to "BR", "BTN" to "BT", "BWP" to "BW", "BYN" to "BY",
    "BZD" to "BZ", "CDF" to "CD", "CHF" to "CH", "CLP" to "CL", "CNY" to "CN",
    "COP" to "CO", "CRC" to "CR", "CUP" to "CU", "CVE" to "CV", "CZK" to "CZ",
    "DJF" to "DJ", "DKK" to "DK", "DOP" to "DO", "DZD" to "DZ", "EGP" to "EG",
    "ERN" to "ER", "ETB" to "ET", "FJD" to "FJ", "GBP" to "GB", "GEL" to "GE",
    "GHS" to "GH", "GMD" to "GM", "GNF" to "GN", "GTQ" to "GT", "GYD" to "GY",
    "HKD" to "HK", "HNL" to "HN", "HTG" to "HT", "HUF" to "HU", "IDR" to "ID",
    "ILS" to "IL", "INR" to "IN", "IQD" to "IQ", "IRR" to "IR", "ISK" to "IS",
    "JMD" to "JM", "JOD" to "JO", "JPY" to "JP", "KES" to "KE", "KGS" to "KG",
    "KHR" to "KH", "KMF" to "KM", "KPW" to "KP", "KRW" to "KR", "KWD" to "KW",
    "KYD" to "KY", "KZT" to "KZ", "LAK" to "LA", "LBP" to "LB", "LKR" to "LK",
    "LRD" to "LR", "LSL" to "LS", "LYD" to "LY", "MAD" to "MA", "MDL" to "MD",
    "MGA" to "MG", "MKD" to "MK", "MMK" to "MM", "MNT" to "MN", "MOP" to "MO",
    "MRU" to "MR", "MUR" to "MU", "MVR" to "MV", "MWK" to "MW", "MXN" to "MX",
    "MYR" to "MY", "MZN" to "MZ", "NAD" to "NA", "NGN" to "NG", "NIO" to "NI",
    "NOK" to "NO", "NPR" to "NP", "NZD" to "NZ", "OMR" to "OM", "PAB" to "PA",
    "PEN" to "PE", "PGK" to "PG", "PHP" to "PH", "PKR" to "PK", "PLN" to "PL",
    "PYG" to "PY", "QAR" to "QA", "RON" to "RO", "RSD" to "RS", "RUB" to "RU",
    "RWF" to "RW", "SAR" to "SA", "SBD" to "SB", "SCR" to "SC", "SDG" to "SD",
    "SEK" to "SE", "SGD" to "SG", "SLE" to "SL", "SOS" to "SO", "SRD" to "SR",
    "SSP" to "SS", "STN" to "ST", "SYP" to "SY", "SZL" to "SZ", "THB" to "TH",
    "TJS" to "TJ", "TMT" to "TM", "TND" to "TN", "TOP" to "TO", "TRY" to "TR",
    "TTD" to "TT", "TWD" to "TW", "TZS" to "TZ", "UAH" to "UA", "UGX" to "UG",
    "UYU" to "UY", "UZS" to "UZ", "VED" to "VE", "VES" to "VE", "VND" to "VN",
    "VUV" to "VU", "WST" to "WS", "YER" to "YE", "ZAR" to "ZA", "ZMW" to "ZM"
)

fun currencyToCountryCode(currencyCode: String): String =
    CURRENCY_COUNTRY[currencyCode.uppercase()] ?: ""
