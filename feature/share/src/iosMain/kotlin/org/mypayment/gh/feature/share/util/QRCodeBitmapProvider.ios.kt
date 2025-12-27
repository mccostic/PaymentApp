
package org.mypayment.gh.feature.share.util

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image

actual typealias PlatformImage = Image

actual fun platformImageFromByteArray(bytes: ByteArray): PlatformImage? {
    return try {
        Image.makeFromEncoded(bytes)
    } catch (e: Exception) {
        null
    }
}

actual fun PlatformImage.toImageBitmap(): ImageBitmap {
    return this.toComposeImageBitmap()
}


