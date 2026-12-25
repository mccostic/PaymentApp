package org.mypayment.gh.feature.share

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.mypayment.gh.feature.share.util.QRCodeBitmapProviderImpl
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class QRCodeBitmapProviderTest {

    private val bytes = byteArrayOf(1, 2)

    @BeforeTest
    fun setUp() = mockkStatic(BitmapFactory::class)

    @AfterTest
    fun tearDown() = unmockkStatic(BitmapFactory::class)

    @Test
    fun `bytes are kept and decoded`() {
        every { BitmapFactory.decodeByteArray(any(), any(), any()) } returns mockk<Bitmap>()
        val provider = QRCodeBitmapProviderImpl()
        assertNull(provider.getQRCodeBytes())

        provider.setQRCodeBitmap(bytes)

        assertContentEquals(bytes, provider.getQRCodeBytes())
        assertNotNull(provider.getQRCodeBitmap(bytes))
    }

    @Test
    fun `bytes that are not an image give no bitmap`() {
        every { BitmapFactory.decodeByteArray(any(), any(), any()) } returns null
        val provider = QRCodeBitmapProviderImpl()

        provider.setQRCodeBitmap(bytes)

        assertNull(provider.getQRCodeBitmap(bytes))
    }
}
