package org.mypayment.gh.feature.share.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

actual typealias PlatformImage = Bitmap

// Null when the bytes are not an image.
actual fun platformImageFromByteArray(bytes: ByteArray): PlatformImage? =
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

actual fun PlatformImage.toImageBitmap(): ImageBitmap = this.asImageBitmap()
