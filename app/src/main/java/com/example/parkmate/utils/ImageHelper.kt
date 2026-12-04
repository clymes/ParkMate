package com.example.parkmate.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.net.toUri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageHelper {

    fun saveImagesToInternalStorage(context: Context, uris: List<String>): List<String> {
        val savedPaths = mutableListOf<String>()
        val imagesDir = File(context.filesDir, "parking_images")
        if (!imagesDir.exists()) {
            imagesDir.mkdirs()
        }

        for (uriString in uris) {
            if (uriString.startsWith(imagesDir.absolutePath)) {
                savedPaths.add(uriString)
                continue
            }

            try {
                val uri = uriString.toUri()
                val fileName = "img_${UUID.randomUUID()}.jpg"
                val destFile = File(imagesDir, fileName)

                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    FileOutputStream(destFile).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                savedPaths.add(destFile.absolutePath)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return savedPaths
    }

    fun loadBitmapsFromPaths(context: Context, paths: List<String>): List<ImageBitmap> {
        val bitmaps = mutableListOf<ImageBitmap>()
        for (path in paths) {
            try {
                if (path.startsWith("content://")) {
                    // Gestisce gli URI temporanei del picker in fase di creazione parcheggio
                    val uri = path.toUri()
                    val bitmap = decodeBitmapFromUri(context, uri)
                    if (bitmap != null) bitmaps.add(bitmap.asImageBitmap())
                } else {
                    val file = File(path)
                    if (file.exists()) {
                        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                        if (bitmap != null) bitmaps.add(bitmap.asImageBitmap())
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return bitmaps
    }

    private fun decodeBitmapFromUri(context: Context, uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deleteImages(paths: List<String>) {
        for (path in paths) {
            try {
                if (!path.startsWith("content://")) {
                    val file = File(path)
                    if (file.exists()) {
                        file.delete()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
