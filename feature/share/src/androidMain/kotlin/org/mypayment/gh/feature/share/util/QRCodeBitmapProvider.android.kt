package org.mypayment.gh.feature.share.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap


actual typealias PlatformImage = Bitmap

actual fun platformImageFromByteArray(bytes: ByteArray): PlatformImage?{
    val res =BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    println("platformImageFromByteArray  ${res.byteCount}")
    println("platformImageFromByteArray  ${res}")
    return res
}

actual fun PlatformImage.toImageBitmap(): ImageBitmap = this.asImageBitmap()
