package org.mypayment.gh.feature.share.presentation

import androidx.compose.ui.graphics.ImageBitmap
import com.mypayment.gh.core.designsystem.UiText
import org.mypayment.gh.feature.account.domain.model.Account

sealed interface SharePaymentIntent {
    data class Initialize(
        val id: String,
                          val amount: String,
                          val allowPayerAmount: Boolean,
                          val description: String,
                          val accountId: Long,
                          val paymentLink: String,
                          val currency: String
    ) : SharePaymentIntent
    object SelectLinkMethod : SharePaymentIntent
    object SelectQRMethod : SharePaymentIntent
    object CopyLink : SharePaymentIntent
    object ShareLink : SharePaymentIntent
    object SaveQRCode : SharePaymentIntent
    object ShareQRCode : SharePaymentIntent
    object Dismiss : SharePaymentIntent
}

data class SharePaymentState(
    val paymentRequestId: String = "",
    val amount: String = "",
    val allowPayerAmount: Boolean = false,
    val description: String = "",
    val account: Account? = null,
    val selectedMethod: ShareMethod = ShareMethod.NONE,
    val paymentLink: String = "",
    val qrCodeData: String = "",
    val loading: Boolean = false,
    val error: UiText? = null,
    val bitmap: ImageBitmap? = null,
    val currency: String? = null
)

enum class ShareMethod {
    NONE, LINK, QR_CODE
}

sealed interface SharePaymentEffect {
    object NavigateBack : SharePaymentEffect
    data class ShowSuccess(val message: UiText) : SharePaymentEffect
    data class ShowError(val message: UiText) : SharePaymentEffect
    data class CopyToClipboard(val text: String) : SharePaymentEffect
    data class ShareContent(val text: UiText, val title: UiText) : SharePaymentEffect
    data class SaveImage(val qrCodeBitmap: ByteArray) : SharePaymentEffect {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || this::class != other::class) return false

            other as SaveImage

            return qrCodeBitmap.contentEquals(other.qrCodeBitmap)
        }

        override fun hashCode() = qrCodeBitmap.contentHashCode()
    }

    data class ShareImage(val qrCodeBitmap: ByteArray) : SharePaymentEffect {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || this::class != other::class) return false

            other as ShareImage

            return qrCodeBitmap.contentEquals(other.qrCodeBitmap)
        }

        override fun hashCode() = qrCodeBitmap.contentHashCode()
    }
}
