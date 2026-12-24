package org.mypayment.gh.feature.auth.presentation

import com.mypayment.gh.core.designsystem.SelectableItem

/**
 * Countries whose phone numbers can be used to sign in.
 *
 * @param nationalLength digits after the dialling code, without any leading 0.
 */
enum class PhoneCountry(
    val isoCode: String,
    override val displayName: String,
    val dialCode: String,
    private val nationalLength: Int,
    val example: String
) : SelectableItem {
    GHANA("GH", "Ghana", "+233", 9, "024 123 4567"),
    CANADA("CA", "Canada", "+1", 10, "416 555 0123"),
    NETHERLANDS("NL", "Netherlands", "+31", 9, "06 12345678");

    override val id: String get() = isoCode
    override val trailingText: String get() = dialCode

    /**
     * Turns what the user typed into E.164 form, or null if it is not a valid number here.
     * A leading 0 or an already typed dialling code is accepted.
     */
    fun toE164(input: String): String? {
        val trimmed = input.trim()
        val prefix = dialCode.removePrefix("+")
        var digits = trimmed.filter { it.isDigit() }

        if (trimmed.startsWith("+")) {
            if (!digits.startsWith(prefix)) return null
            digits = digits.removePrefix(prefix)
        } else if (digits.length > nationalLength && digits.startsWith(prefix)) {
            digits = digits.removePrefix(prefix)
        }
        digits = digits.removePrefix("0")

        return if (digits.length == nationalLength) dialCode + digits else null
    }

    companion object {
        /** The country with this ISO 3166 code, or null if it is not one we support. */
        fun fromIsoCode(isoCode: String): PhoneCountry? =
            entries.firstOrNull { it.isoCode.equals(isoCode, ignoreCase = true) }
    }
}
