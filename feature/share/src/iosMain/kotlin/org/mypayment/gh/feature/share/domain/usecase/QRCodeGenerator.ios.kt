package org.mypayment.gh.feature.share.domain.usecase

import kotlinx.cinterop.*
import platform.CoreGraphics.*
import platform.CoreImage.*
import platform.Foundation.*
import platform.UIKit.*
import platform.posix.memcpy

actual class QRCodeGenerator actual constructor() {

    @OptIn(ExperimentalForeignApi::class)
    actual fun generate(
        data: String,
        size: Int,
        errorCorrectionLevel: ErrorCorrectionLevel
    ): ByteArray {

        val filter = CIFilter.filterWithName("CIQRCodeGenerator")
            ?: error("Unable to create CIQRCodeGenerator")

        filter.setValue(data.toNSData(), forKey = "inputMessage")

        val correctionLevel = when (errorCorrectionLevel) {
            ErrorCorrectionLevel.LOW -> "L"
            ErrorCorrectionLevel.MEDIUM -> "M"
            ErrorCorrectionLevel.QUARTILE -> "Q"
            ErrorCorrectionLevel.HIGH -> "H"
        }
        filter.setValue(correctionLevel, forKey = "inputCorrectionLevel")

        val outputImage = filter.outputImage
            ?: error("Failed to generate QR code")

        val extent = outputImage.extent
        val scaleX = size.toDouble() / CGRectGetWidth(extent)
        val scaleY = size.toDouble() / CGRectGetHeight(extent)

        val transformedImage = outputImage.imageByApplyingTransform(
            CGAffineTransformMakeScale(scaleX, scaleY)
        )

        val context = CIContext.context()
        val cgImage = context.createCGImage(
            transformedImage,
            fromRect = transformedImage.extent
        ) ?: error("Failed to create CGImage")

        val image = UIImage.imageWithCGImage(cgImage)

        val pngData = UIImagePNGRepresentation(image)
            ?: error("Failed to convert image to PNG")

        return pngData.toByteArray()
    }

    actual enum class ErrorCorrectionLevel {
        LOW, MEDIUM, QUARTILE, HIGH
    }
}

/* ---------- Helpers ---------- */

private fun String.toNSData(): NSData =
    (this as NSString).dataUsingEncoding(NSUTF8StringEncoding)
        ?: error("Failed to encode string")

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val length = this.length.toInt()
    val byteArray = ByteArray(length)

    val src = this.bytes ?: error("NSData.bytes is null")

    byteArray.usePinned {
        memcpy(it.addressOf(0), src, this.length)
    }

    return byteArray
}
