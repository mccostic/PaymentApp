package org.mypayment.gh.feature.share.presentation

import com.mypayment.gh.core.designsystem.UiText
import com.mypayment.gh.core.mvi.MviViewModel
import com.mypayment.gh.core.network.BusinessException
import org.mypayment.gh.feature.share.domain.usecase.GenerateQRCodeUseCase
import org.mypayment.gh.feature.share.util.QRCodeBitmapProvider
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.error_generic
import paymentapp.core.designsystem.generated.resources.link_copied
import paymentapp.core.designsystem.generated.resources.payment_request_title
import paymentapp.core.designsystem.generated.resources.qr_saved
import paymentapp.core.designsystem.generated.resources.qr_unavailable
import paymentapp.core.designsystem.generated.resources.share_failed
import paymentapp.core.designsystem.generated.resources.share_message

class SharePaymentViewModel(
    private val generateQRCodeUseCase: GenerateQRCodeUseCase,
    private val qrCodeBitmapProvider: QRCodeBitmapProvider
) : MviViewModel<SharePaymentIntent, SharePaymentState, SharePaymentEffect>(
    initialState = SharePaymentState()
) {

    override suspend fun handleIntent(intent: SharePaymentIntent) {
        when (intent) {
            is SharePaymentIntent.Initialize -> initialize(
                intent.id,
                amount = intent.amount,
                allowPayerAmount = intent.allowPayerAmount,
                description = intent.description,
                accountId = intent.accountId,
                paymentLink = intent.paymentLink,
                currency = intent.currency
            )
            SharePaymentIntent.SelectLinkMethod -> selectLinkMethod()
            SharePaymentIntent.SelectQRMethod -> selectQRMethod()
            SharePaymentIntent.CopyLink -> copyLink()
            SharePaymentIntent.ShareLink -> shareLink()
            SharePaymentIntent.SaveQRCode -> saveQRCode()
            SharePaymentIntent.ShareQRCode -> shareQRCode()
            SharePaymentIntent.Dismiss -> postEffect(SharePaymentEffect.NavigateBack)
        }
    }

    private fun initialize(
        id: String?,
        amount: String?,
                            allowPayerAmount: Boolean?,
                            description: String?,
                            accountId: Long?,
                            paymentLink: String?,
                           currency: String?
    ) {
        setState {
            copy(
                paymentRequestId = id.orEmpty(),
                loading = false,
                error = null,
                amount = amount.orEmpty(),
                allowPayerAmount = allowPayerAmount == true,
                qrCodeData = paymentLink.orEmpty(),
                paymentLink = paymentLink.orEmpty(),
                description = description.orEmpty(),
                currency = currency.orEmpty()
            )
        }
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
        postEffect(SharePaymentEffect.ShowSuccess(UiText.of(Res.string.link_copied)))
    }

    private fun shareLink() {
        val link = state.value.paymentLink
        val description = state.value.description
        postEffect(
            SharePaymentEffect.ShareContent(
                text = UiText.of(Res.string.share_message, description, link),
                title = UiText.of(Res.string.payment_request_title)
            )
        )
    }

    private fun saveQRCode() {
        val qrCodeBytes = qrCodeBitmapProvider.getQRCodeBytes()
        if (qrCodeBytes != null) {
            postEffect(SharePaymentEffect.SaveImage(qrCodeBytes))
            postEffect(SharePaymentEffect.ShowSuccess(UiText.of(Res.string.qr_saved)))
        } else {
            postEffect(SharePaymentEffect.ShowError(UiText.of(Res.string.qr_unavailable)))
        }
    }

    private fun shareQRCode() {
        val qrCodeBytes = qrCodeBitmapProvider.getQRCodeBytes()
        if (qrCodeBytes != null) {
            postEffect(SharePaymentEffect.ShareImage(qrCodeBytes))
        } else {
            postEffect(SharePaymentEffect.ShowError(UiText.of(Res.string.qr_unavailable)))
        }
    }

    override fun onBusinessError(e: BusinessException) {
        setState { copy(loading = false, error = UiText.orElse(e.message, Res.string.error_generic)) }
        postEffect(SharePaymentEffect.ShowError(UiText.orElse(e.message, Res.string.share_failed)))
    }
}
