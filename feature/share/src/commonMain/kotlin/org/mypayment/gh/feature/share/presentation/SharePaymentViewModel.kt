package org.mypayment.gh.feature.share.presentation

import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import org.mypayment.gh.feature.share.domain.usecase.GeneratePaymentLinkUseCase
import org.mypayment.gh.feature.share.domain.usecase.GenerateQRCodeUseCase
import org.mypayment.gh.feature.share.util.QRCodeBitmapProvider

class SharePaymentViewModel(
    private val generatePaymentLinkUseCase: GeneratePaymentLinkUseCase,
    private val generateQRCodeUseCase: GenerateQRCodeUseCase,
    private val qrCodeBitmapProvider: QRCodeBitmapProvider
) : MviViewModel<SharePaymentIntent, SharePaymentState, SharePaymentEffect>(
    initialState = SharePaymentState()
) {

    override suspend fun handleIntent(intent: SharePaymentIntent) {
        when (intent) {
            is SharePaymentIntent.Initialize -> initialize(intent.paymentRequestId)
            SharePaymentIntent.SelectLinkMethod -> selectLinkMethod()
            SharePaymentIntent.SelectQRMethod -> selectQRMethod()
            SharePaymentIntent.CopyLink -> copyLink()
            SharePaymentIntent.ShareLink -> shareLink()
            SharePaymentIntent.SaveQRCode -> saveQRCode()
            SharePaymentIntent.ShareQRCode -> shareQRCode()
            SharePaymentIntent.Dismiss -> postEffect(SharePaymentEffect.NavigateBack)
        }
    }

    private fun initialize(paymentRequestId: String) {
        val link =  "https://moneylink.app/pay/$paymentRequestId"
        setState {
            copy(
                paymentRequestId = paymentRequestId,
                loading = true,
                error = null,
                qrCodeData = link,
                paymentLink = link,
                description = ""
            )
        }

        launchApi(
            call = { generatePaymentLinkUseCase(paymentRequestId) },
            onSuccess = { paymentRequest ->
                setState {
                    copy(
                        amount = "100"/*paymentRequest.amount*/,
                        allowPayerAmount = paymentRequest.allowPayerAmount,
                        description = paymentRequest.description,
                        account = paymentRequest.account,
                        paymentLink = link /*paymentRequest.paymentLink*/,
                        qrCodeData = link /*paymentRequest.paymentLink*/,
                        loading = false,
                    )
                }
            }
        )
    }

    private fun selectLinkMethod() {
        setState { copy(selectedMethod = ShareMethod.LINK) }
    }

    private fun selectQRMethod() {
        setState { copy(selectedMethod = ShareMethod.QR_CODE) }
        val bitmap = state.value.bitmap
        if (bitmap != null) {
            return
        }

        setState { copy(loading = true) }
        launchApi(
            call = { generateQRCodeUseCase(state.value.qrCodeData) },
            onSuccess = { qrCodeBytes ->
                qrCodeBitmapProvider.setQRCodeBitmap(qrCodeBytes)
                val bitmap = qrCodeBitmapProvider.getQRCodeBitmap(qrCodeBytes)
                setState { copy(loading = false, bitmap = bitmap) }
            }
        )
    }

    private fun copyLink() {
        val link = state.value.paymentLink
        postEffect(SharePaymentEffect.CopyToClipboard(link))
        postEffect(SharePaymentEffect.ShowSuccess("Link copied to clipboard"))
    }

    private fun shareLink() {
        val link = state.value.paymentLink
        val description = state.value.description
        postEffect(
            SharePaymentEffect.ShareContent(
                text = "Pay me for $description: $link",
                title = "Payment Request"
            )
        )
    }

    private fun saveQRCode() {
        val qrCodeBytes = qrCodeBitmapProvider.getQRCodeBytes()
        if (qrCodeBytes != null) {
            postEffect(SharePaymentEffect.SaveImage(qrCodeBytes))
            postEffect(SharePaymentEffect.ShowSuccess("QR code saved"))
        } else {
            postEffect(SharePaymentEffect.ShowError("QR code not available"))
        }
    }

    private fun shareQRCode() {
        val qrCodeBytes = qrCodeBitmapProvider.getQRCodeBytes()
        if (qrCodeBytes != null) {
            postEffect(SharePaymentEffect.ShareImage(qrCodeBytes))
        } else {
            postEffect(SharePaymentEffect.ShowError("QR code not available"))
        }
    }

    override fun onBusinessError(e: BusinessException) {
        setState { copy(loading = false, error = e.message ?: "An error occurred") }
        postEffect(SharePaymentEffect.ShowError(e.message ?: "Failed to generate share content"))
    }
}
