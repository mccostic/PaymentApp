package org.mypayment.gh.feature.share.util

interface ClipboardManager {
    fun copyToClipboard(text: String)
}

interface ShareManager {
    fun shareText(text: String, title: String)
    fun shareImage(imageBytes: ByteArray, title: String)
}

interface FileManager {
    suspend fun saveImageToGallery(imageBytes: ByteArray, fileName: String): Boolean
}
