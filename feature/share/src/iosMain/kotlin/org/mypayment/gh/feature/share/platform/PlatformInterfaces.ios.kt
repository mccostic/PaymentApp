package org.mypayment.gh.feature.share.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.dataWithBytes
import platform.Photos.PHAuthorizationStatusAuthorized
import platform.Photos.PHPhotoLibrary
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageWriteToSavedPhotosAlbum
import platform.UIKit.UIPasteboard

actual class ClipboardManager {
    actual fun copyToClipboard(text: String, label: String) {
        UIPasteboard.generalPasteboard.string = text
    }
}

actual class ShareManager {
    @OptIn(ExperimentalForeignApi::class)
    actual fun shareText(text: String, title: String) {
        val items = listOf(text)
        presentShareSheet(items)
    }

    @OptIn(ExperimentalForeignApi::class)
    actual fun shareImage(imageBytes: ByteArray, title: String) {
        val nsData = imageBytes.usePinned { pinned ->
            NSData.dataWithBytes(pinned.addressOf(0), imageBytes.size.toULong())
        }

        val image = UIImage.imageWithData(nsData)
        val items = listOfNotNull(image)
        presentShareSheet(items)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun presentShareSheet(items: List<Any>) {
        val activityViewController = UIActivityViewController(
            activityItems = items,
            applicationActivities = null
        )

        val rootViewController = UIApplication.sharedApplication
            .keyWindow?.rootViewController

        rootViewController?.presentViewController(
            activityViewController,
            animated = true,
            completion = null
        )
    }
}

actual class FileManager {
    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun saveImageToGallery(imageBytes: ByteArray, fileName: String): Boolean {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
            try {
                val nsData = imageBytes.usePinned { pinned ->
                    NSData.dataWithBytes(pinned.addressOf(0), imageBytes.size.toULong())
                }

                val image = UIImage.imageWithData(nsData) ?: return@withContext false

                val status = PHPhotoLibrary.authorizationStatus()
                if (status != PHAuthorizationStatusAuthorized) {
                    PHPhotoLibrary.requestAuthorization { newStatus ->
                        if (newStatus == PHAuthorizationStatusAuthorized) {
                            UIImageWriteToSavedPhotosAlbum(image, null, null, null)
                        }
                    }
                    false
                } else {
                    UIImageWriteToSavedPhotosAlbum(image, null, null, null)
                    true
                }
            } catch (e: Exception) {
                false
            }
        }
    }
}

