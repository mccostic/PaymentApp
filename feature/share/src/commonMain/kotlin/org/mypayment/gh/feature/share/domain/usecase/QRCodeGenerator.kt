package org.mypayment.gh.feature.share.domain.usecase


expect class QRCodeGenerator() {
    fun generate(
        data: String,
        size: Int = 512,
        errorCorrectionLevel: ErrorCorrectionLevel = ErrorCorrectionLevel.MEDIUM
    ): ByteArray

    enum class ErrorCorrectionLevel {
        LOW, MEDIUM, QUARTILE, HIGH
    }
}