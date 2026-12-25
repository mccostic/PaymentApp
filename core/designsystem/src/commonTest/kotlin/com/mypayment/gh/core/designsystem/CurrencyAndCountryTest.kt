package com.mypayment.gh.core.designsystem

import com.mypayment.gh.core.designsystem.util.countryFlagEmoji
import com.mypayment.gh.core.designsystem.util.currencyFractionDigits
import com.mypayment.gh.core.designsystem.util.currencySymbol
import kotlin.test.Test
import kotlin.test.assertEquals

class CurrencyAndCountryTest {

    @Test
    fun `currency symbol falls back to the code`() {
        assertEquals("₵", currencySymbol("ghs"))
        assertEquals("XYZ", currencySymbol("XYZ"))
        assertEquals(" ", currencySymbol(" "))
    }

    @Test
    fun `decimal places follow the currency`() {
        assertEquals(0, currencyFractionDigits("jpy"))
        assertEquals(3, currencyFractionDigits("KWD"))
        assertEquals(2, currencyFractionDigits("GHS"))
    }

    @Test
    fun `flag is built from a two letter country code`() {
        assertEquals("\uD83C\uDDEC\uD83C\uDDED", countryFlagEmoji("gh"))
        assertEquals("", countryFlagEmoji("GHA"))
    }
}
