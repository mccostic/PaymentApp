package org.mypayment.gh.feature.share.domain.usecase

import android.graphics.Bitmap
import android.graphics.Color
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.mypayment.gh.core.mvi.util.AppConstants.HUNDRED
import java.io.ByteArrayOutputStream

actual class QRCodeGenerator actual constructor() {
    actual fun generate(
        data: String,
        size: Int,
        errorCorrectionLevel: ErrorCorrectionLevel,
    ): ByteArray {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to when (errorCorrectionLevel) {
                ErrorCorrectionLevel.LOW -> com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.L
                ErrorCorrectionLevel.MEDIUM -> com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M
                ErrorCorrectionLevel.QUARTILE -> com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.Q
                ErrorCorrectionLevel.HIGH -> com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.H
            },
            EncodeHintType.MARGIN to 1
        )

        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, size, size, hints)

        val bitmap = createBitmap(size, size, Bitmap.Config.RGB_565)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap[x, y] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
            }
        }

        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, HUNDRED, stream)
        return stream.toByteArray()
    }

    actual enum class ErrorCorrectionLevel { LOW, MEDIUM, QUARTILE, HIGH }
}
