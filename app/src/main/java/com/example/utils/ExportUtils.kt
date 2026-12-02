package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ExportUtils {
    fun saveAndShareBitmap(context: Context, bitmap: Bitmap, format: String = "PNG"): Intent? {
        try {
            val cachePath = File(context.cacheDir, "images")
            cachePath.mkdirs()
            val fileName = "StampCraft_${System.currentTimeMillis()}.${format.lowercase()}"
            val file = File(cachePath, fileName)
            val stream = FileOutputStream(file)
            
            val compressFormat = if (format == "JPEG") Bitmap.CompressFormat.JPEG else Bitmap.CompressFormat.PNG
            val quality = if (format == "JPEG") 95 else 100
            
            bitmap.compress(compressFormat, quality, stream)
            stream.flush()
            stream.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            
            return Intent(Intent.ACTION_SEND).apply {
                type = if (format == "JPEG") "image/jpeg" else "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}
