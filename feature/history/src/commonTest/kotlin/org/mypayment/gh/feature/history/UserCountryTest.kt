package org.mypayment.gh.feature.history

import org.mypayment.gh.feature.history.presentation.countryCodeOfPhone
import org.mypayment.gh.feature.history.presentation.flagCodeOfCurrency
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UserCountryTest {

    @Test
    fun `country of a phone number defaults to Ghana`() {
        assertEquals("GH", countryCodeOfPhone(null))
        assertEquals("NL", countryCodeOfPhone("+31612345678"))
    }

    @Test
    fun `currency flag comes from its first two letters`() {
        assertEquals("GH", flagCodeOfCurrency("GHS"))
        assertNull(flagCodeOfCurrency("XOF"))
        assertNull(flagCodeOfCurrency("GH"))
    }
}
