package org.mypayment.gh.feature.share.domain.usecase


import com.mypayment.gh.core.network.ApiResult

interface GenerateQRCodeUseCase {
    suspend operator fun invoke(data: String): ApiResult<ByteArray>
}

class GenerateQRCodeUseCaseImpl(
    private val qrCodeGenerator: QRCodeGenerator
) : GenerateQRCodeUseCase {
    override suspend fun invoke(data: String): ApiResult<ByteArray> {
        return try {
            val qrCodeBytes = qrCodeGenerator.generate(
                data = data,
                size = 512,
                errorCorrectionLevel = QRCodeGenerator.ErrorCorrectionLevel.HIGH
            )
            ApiResult.Success(qrCodeBytes)
        } catch (e: Exception) {
            println("*******************************************GenerateQRCodeUseCase:${e}")
            ApiResult.Error(com.mypayment.gh.core.network.AppException.Unknown(cause = e))
        }
    }
}
