package auth

import org.mypayment.gh.feature.auth.presentation.PhoneCountry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PhoneCountryTest {

    @Test
    fun `Ghana numbers become E164`() {
        listOf("0241234567", "241234567", "024 123 4567", "233241234567", "+233 24 123 4567", "+2330241234567")
            .forEach { assertEquals("+233241234567", PhoneCountry.GHANA.toE164(it), it) }
    }

    @Test
    fun `Canada numbers become E164`() {
        listOf("4165550123", "(416) 555-0123", "14165550123", "+1 416 555 0123")
            .forEach { assertEquals("+14165550123", PhoneCountry.CANADA.toE164(it), it) }
    }

    @Test
    fun `Netherlands numbers become E164`() {
        listOf("0612345678", "612345678", "06 1234 5678", "31612345678", "+31 6 12345678")
            .forEach { assertEquals("+31612345678", PhoneCountry.NETHERLANDS.toE164(it), it) }
    }

    @Test
    fun `countries are found by ISO code`() {
        assertEquals(PhoneCountry.NETHERLANDS, PhoneCountry.fromIsoCode("nl"))
        assertNull(PhoneCountry.fromIsoCode("US"))
    }

    @Test
    fun `wrong length or another country's code is rejected`() {
        listOf("", "02412345", "02412345678", "+31612345678")
            .forEach { assertNull(PhoneCountry.GHANA.toE164(it), it) }
        assertNull(PhoneCountry.CANADA.toE164("416555012"))
    }
}
