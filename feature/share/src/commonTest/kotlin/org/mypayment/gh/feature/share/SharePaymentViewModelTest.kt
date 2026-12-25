package org.mypayment.gh.feature.share

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.colorspace.ColorSpace
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.BusinessException
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.share.domain.usecase.GenerateQRCodeUseCase
import org.mypayment.gh.feature.share.presentation.ShareMethod
import org.mypayment.gh.feature.share.presentation.SharePaymentEffect
import org.mypayment.gh.feature.share.presentation.SharePaymentIntent
import org.mypayment.gh.feature.share.presentation.SharePaymentViewModel
import org.mypayment.gh.feature.share.util.QRCodeBitmapProvider
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.error_generic
import paymentapp.core.designsystem.generated.resources.link_copied
import paymentapp.core.designsystem.generated.resources.payment_request_title
import paymentapp.core.designsystem.generated.resources.qr_saved
import paymentapp.core.designsystem.generated.resources.qr_unavailable
import paymentapp.core.designsystem.generated.resources.share_failed
import paymentapp.core.designsystem.generated.resources.share_message
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse

private class Refused : BusinessException(feature = "share")

private object FakeImage : ImageBitmap {
    override val width = 1
    override val height = 1
    override val colorSpace: ColorSpace = ColorSpaces.Srgb
    override val hasAlpha = false
    override val config = ImageBitmapConfig.Argb8888
    override fun readPixels(
        buffer: IntArray, startX: Int, startY: Int, width: Int, height: Int, bufferOffset: Int, stride: Int
    ) = Unit
    override fun prepareToDraw() = Unit
}

private class FakeBitmapProvider : QRCodeBitmapProvider {
    var stored: ByteArray? = null
    override fun setQRCodeBitmap(bytes: ByteArray) {
        stored = bytes
    }

    var decoded: ImageBitmap? = null
    override fun getQRCodeBitmap(bytes: ByteArray) = decoded
    override fun getQRCodeBytes(): ByteArray? = stored
}

class SharePaymentViewModelTest : ViewModelTest() {

    private val bitmaps = FakeBitmapProvider()
    private var qrResult: ApiResult<ByteArray> = ApiResult.Success(byteArrayOf(1, 2, 3))
    private val encoded = mutableListOf<String>()

    private fun viewModel() = SharePaymentViewModel(
        generateQRCodeUseCase = object : GenerateQRCodeUseCase {
            override suspend fun invoke(data: String): ApiResult<ByteArray> {
                encoded.add(data)
                return qrResult
            }
        },
        qrCodeBitmapProvider = bitmaps
    ).apply {
        sendIntent(SharePaymentIntent.Initialize("5", "10", true, "Lunch", 1, "link", "GHS"))
    }

    @Test
    fun `request details are shown`() = runTest {
        val state = viewModel().state.value

        assertEquals("5", state.paymentRequestId)
        assertEquals("10", state.amount)
        assertEquals(true, state.allowPayerAmount)
        assertEquals("link", state.paymentLink)
        assertEquals("GHS", state.currency)
    }

    @Test
    fun `link can be copied and shared`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.effect.record()

        viewModel.sendIntent(SharePaymentIntent.SelectLinkMethod)
        viewModel.sendIntent(SharePaymentIntent.CopyLink)
        viewModel.sendIntent(SharePaymentIntent.ShareLink)
        viewModel.sendIntent(SharePaymentIntent.Dismiss)

        assertEquals(ShareMethod.LINK, viewModel.state.value.selectedMethod)
        assertEquals(
            listOf(
                SharePaymentEffect.CopyToClipboard("link"),
                SharePaymentEffect.ShowSuccess(UiText.of(Res.string.link_copied)),
                SharePaymentEffect.ShareContent(
                    UiText.of(Res.string.share_message, "Lunch", "link"),
                    UiText.of(Res.string.payment_request_title)
                ),
                SharePaymentEffect.NavigateBack
            ),
            effects
        )
    }

    @Test
    fun `choosing QR generates the code from the link`() = runTest {
        val viewModel = viewModel()

        viewModel.sendIntent(SharePaymentIntent.SelectQRMethod)

        assertEquals(ShareMethod.QR_CODE, viewModel.state.value.selectedMethod)
        assertEquals(listOf("link"), encoded)
        assertContentEquals(byteArrayOf(1, 2, 3), bitmaps.stored)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun `QR code can be saved and shared once generated`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.effect.record()
        viewModel.sendIntent(SharePaymentIntent.SelectQRMethod)

        viewModel.sendIntent(SharePaymentIntent.SaveQRCode)
        viewModel.sendIntent(SharePaymentIntent.ShareQRCode)

        assertEquals(
            listOf(
                SharePaymentEffect.SaveImage(byteArrayOf(1, 2, 3)),
                SharePaymentEffect.ShowSuccess(UiText.of(Res.string.qr_saved)),
                SharePaymentEffect.ShareImage(byteArrayOf(1, 2, 3))
            ),
            effects
        )
    }

    @Test
    fun `saving or sharing without a QR code reports it`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.effect.record()

        viewModel.sendIntent(SharePaymentIntent.SaveQRCode)
        viewModel.sendIntent(SharePaymentIntent.ShareQRCode)

        val unavailable = SharePaymentEffect.ShowError(UiText.of(Res.string.qr_unavailable))
        assertEquals(listOf<SharePaymentEffect>(unavailable, unavailable), effects)
    }

    @Test
    fun `failed QR generation is reported`() = runTest {
        qrResult = ApiResult.Error(Refused())
        val viewModel = viewModel()
        val effects = viewModel.effect.record()

        viewModel.sendIntent(SharePaymentIntent.SelectQRMethod)

        assertEquals(UiText.of(Res.string.error_generic), viewModel.state.value.error)
        assertEquals(
            listOf<SharePaymentEffect>(SharePaymentEffect.ShowError(UiText.of(Res.string.share_failed))),
            effects
        )
    }

    @Test
    fun `QR code is generated only once`() = runTest {
        bitmaps.decoded = FakeImage
        val viewModel = viewModel()

        viewModel.sendIntent(SharePaymentIntent.SelectQRMethod)
        viewModel.sendIntent(SharePaymentIntent.SelectLinkMethod)
        viewModel.sendIntent(SharePaymentIntent.SelectQRMethod)

        assertEquals(1, encoded.size)
        assertEquals(FakeImage, viewModel.state.value.bitmap)
    }
}
