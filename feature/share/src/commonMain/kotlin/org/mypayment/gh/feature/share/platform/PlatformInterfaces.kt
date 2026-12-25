package org.mypayment.gh.feature.share.platform

expect class ClipboardManager {
    fun copyToClipboard(text: String, label: String)
}

// Share Manager
expect class ShareManager {
    fun shareText(text: String, title: String)
    fun shareImage(imageBytes: ByteArray, title: String)
}

// File Manager
expect class FileManager {
    suspend fun saveImageToGallery(imageBytes: ByteArray, fileName: String): Boolean
}
