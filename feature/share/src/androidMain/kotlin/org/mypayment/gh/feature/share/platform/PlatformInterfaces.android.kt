package org.mypayment.gh.feature.share.platform

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.mypayment.gh.core.mvi.util.AppConstants.HUNDRED
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.mypayment.gh.feature.share.util.ClipboardManager
import org.mypayment.gh.feature.share.util.FileManager
import org.mypayment.gh.feature.share.util.ShareManager
import java.io.File
import java.io.FileOutputStream
import android.content.ClipboardManager as AndroidClipboard

actual class ClipboardManager(
    private val context: Context
) : ClipboardManager {
    actual override fun copyToClipboard(text: String, label: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as AndroidClipboard
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
    }
}

actual class ShareManager(
    private val context: Context
) : ShareManager {
    actual override fun shareText(text: String, title: String) {
        val intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_TITLE, title)
            type = "text/plain"
        }

        val chooser = Intent.createChooser(intent, title)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    actual override fun shareImage(imageBytes: ByteArray, title: String) {
        val imagesFolder = File(context.cacheDir, "images")
        imagesFolder.mkdirs()

        val file = File(imagesFolder, "qr_code.png")
        FileOutputStream(file).use { it.write(imageBytes) }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TITLE, title)
            type = "image/png"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(intent, title)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}

actual class FileManager(
    private val context: Context
) : FileManager {
    actual override suspend fun saveImageToGallery(imageBytes: ByteArray, fileName: String) = withContext(Dispatchers.IO) {
            try {
                val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/MoneyLink")
                    }
                }

                val uri = context.contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    contentValues
                )

                uri?.let {
                    context.contentResolver.openOutputStream(it)?.use { outputStream ->
                        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, HUNDRED, outputStream)
                    }
                    true
                } ?: false
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }
