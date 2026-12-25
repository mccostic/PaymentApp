package org.mypayment.gh.feature.share

import org.mypayment.gh.feature.share.presentation.SharePaymentEffect.SaveImage
import org.mypayment.gh.feature.share.presentation.SharePaymentEffect.ShareImage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class SharePaymentEffectTest {

    @Test
    fun `image effects are compared by their bytes`() {
        val save = SaveImage(byteArrayOf(1))
        val share = ShareImage(byteArrayOf(1))

        assertEquals(save, save)
        assertEquals(save, SaveImage(byteArrayOf(1)))
        assertEquals(save.hashCode(), SaveImage(byteArrayOf(1)).hashCode())
        assertNotEquals(save, SaveImage(byteArrayOf(2)))
        assertNotEquals<Any?>(save, share)
        assertNotEquals<Any?>(save, null)

        assertEquals(share, share)
        assertEquals(share, ShareImage(byteArrayOf(1)))
        assertEquals(share.hashCode(), ShareImage(byteArrayOf(1)).hashCode())
        assertNotEquals(share, ShareImage(byteArrayOf(2)))
        assertNotEquals<Any?>(share, save)
        assertNotEquals<Any?>(share, null)
    }
}
