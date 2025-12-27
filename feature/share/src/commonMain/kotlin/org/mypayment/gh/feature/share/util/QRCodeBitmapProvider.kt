package org.mypayment.gh.feature.share.util

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.ImageBitmap

interface QRCodeBitmapProvider {
    fun setQRCodeBitmap(bytes: ByteArray)
    fun getQRCodeBitmap(bytes: ByteArray): ImageBitmap?
    fun getQRCodeBytes(): ByteArray?
}

class QRCodeBitmapProviderImpl : QRCodeBitmapProvider {
    private var qrCodeBytes: ByteArray? = null

    override fun setQRCodeBitmap(bytes: ByteArray) {
        qrCodeBytes = bytes
        val platformImage = platformImageFromByteArray(bytes)
        println("setQRCodeBitmap:${platformImage}}")
        println("platformImage?.toImageBitmap():${platformImage?.toImageBitmap()}")
    }

    override fun getQRCodeBitmap(bytes: ByteArray): ImageBitmap?{
        val platformImage = platformImageFromByteArray(bytes)
        return platformImage?.toImageBitmap()
    }

    override fun getQRCodeBytes(): ByteArray? = qrCodeBytes
}



expect class PlatformImage

expect fun platformImageFromByteArray(bytes: ByteArray): PlatformImage?

expect fun PlatformImage.toImageBitmap(): ImageBitmap