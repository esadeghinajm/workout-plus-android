package com.workoutplus.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import java.io.File
import java.util.UUID

/** Saves user progress photos to the app's files directory. */
object PhotoStore {

    private fun folder(context: Context): File {
        val dir = File(context.filesDir, "ProgressPhotos")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun save(context: Context, uri: Uri): String? {
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            val name = UUID.randomUUID().toString() + ".jpg"
            val out = File(folder(context), name)
            input.use { ins -> out.outputStream().use { outs -> ins.copyTo(outs) } }
            name
        } catch (e: Exception) {
            Log.e("PhotoStore", "Saving a progress photo failed: ${e.message}")
            null
        }
    }

    fun saveBitmap(context: Context, bitmap: Bitmap): String? {
        return try {
            val name = UUID.randomUUID().toString() + ".jpg"
            val out = File(folder(context), name)
            out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            name
        } catch (e: Exception) {
            Log.e("PhotoStore", "Saving a progress photo failed: ${e.message}")
            null
        }
    }

    fun load(context: Context, filename: String?): Bitmap? {
        if (filename == null) return null
        return try {
            val file = File(folder(context), filename)
            if (!file.exists()) null else BitmapFactory.decodeFile(file.absolutePath)
        } catch (e: Exception) {
            null
        }
    }

    fun delete(context: Context, filename: String?) {
        if (filename == null) return
        try {
            File(folder(context), filename).delete()
        } catch (e: Exception) {
            // ignore
        }
    }
}
