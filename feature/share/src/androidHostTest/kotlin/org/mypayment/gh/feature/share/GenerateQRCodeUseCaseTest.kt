package org.mypayment.gh.feature.share

import com.mypayment.gh.core.network.ApiResult
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.share.domain.usecase.GenerateQRCodeUseCaseImpl
import org.mypayment.gh.feature.share.domain.usecase.QRCodeGenerator
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertIs

class GenerateQRCodeUseCaseTest {

    private val generator = mockk<QRCodeGenerator>()

    @Test
    fun `code is generated large with high error correction`() = runTest {
        every { generator.generate(any(), any(), any()) } returns byteArrayOf(1)

        val result = GenerateQRCodeUseCaseImpl(generator)("link")

        assertContentEquals(byteArrayOf(1), assertIs<ApiResult.Success<ByteArray>>(result).data)
        verify { generator.generate("link", 512, QRCodeGenerator.ErrorCorrectionLevel.HIGH) }
    }

    @Test
    fun `generator failure is returned as an error`() = runTest {
        every { generator.generate(any(), any(), any()) } throws IllegalStateException("too long")

        assertIs<ApiResult.Error>(GenerateQRCodeUseCaseImpl(generator)("link"))
    }
}
