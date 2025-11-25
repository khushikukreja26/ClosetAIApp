package com.example.closetai.utils

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

// Convert URI → File for backend upload
fun uriToFile(context: Context, uri: Uri): File {
    val input = context.contentResolver.openInputStream(uri)
        ?: throw IllegalArgumentException("Cannot open input stream from URI")
    
    // Get MIME type to determine file extension
    val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
    val extension = when {
        mimeType.contains("jpeg") || mimeType.contains("jpg") -> "jpg"
        mimeType.contains("png") -> "png"
        mimeType.contains("webp") -> "webp"
        else -> "jpg" // Default to jpg
    }
    
    val file = File(context.cacheDir, "image_${System.currentTimeMillis()}.$extension")
    
    try {
        FileOutputStream(file).use { output ->
            input.use { inputStream ->
                inputStream.copyTo(output)
                output.flush()
            }
        }
    } catch (e: Exception) {
        if (file.exists()) {
            file.delete()
        }
        throw e
    }
    
    return file
}

// Get MIME type from URI
fun getMimeType(context: Context, uri: Uri): String {
    return context.contentResolver.getType(uri) ?: "image/jpeg"
}

// Create a blank media store entry for CAMERA output
fun createImageUri(context: Context): Uri? {
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "photo_${System.currentTimeMillis()}.jpg")
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        put(MediaStore.MediaColumns.RELATIVE_PATH, "DCIM/Camera")
    }

    return context.contentResolver.insert(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        contentValues
    )
}