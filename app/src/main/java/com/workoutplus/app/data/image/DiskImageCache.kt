package com.workoutplus.app.data.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import android.util.LruCache
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Downloads images once and stores them permanently on disk.
 * Load order is memory → disk → network.
 */
@Singleton
class DiskImageCache @Inject constructor(@ApplicationContext private val context: Context) {

    private val memory = object : LruCache<String, Bitmap>(48 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    private val locks = HashMap<String, Mutex>()

    private val folder: File by lazy {
        File(context.filesDir, "ExerciseImages").apply { if (!exists()) mkdirs() }
    }

    private fun fileFor(remote: String): File {
        val digest = MessageDigest.getInstance("SHA-256").digest(remote.toByteArray())
        val hex = digest.joinToString("") { "%02x".format(it) }
        val dot = remote.substringAfterLast('/', "").substringAfterLast('.', "")
        val ext = if (dot.isEmpty()) "img" else dot.substringBefore('?').substringBefore('#')
        return File(folder, "$hex.$ext")
    }

    private fun lockFor(key: String): Mutex = synchronized(locks) { locks.getOrPut(key) { Mutex() } }

    suspend fun image(url: String): Bitmap? {
        memory.get(url)?.let { return it }
        if (url.startsWith("local:")) {
            val bmp = com.workoutplus.app.data.PhotoStore.load(context, url.removePrefix("local:"))
            if (bmp != null) memory.put(url, bmp)
            return bmp
        }
        bundledBitmap(url)?.let {
            memory.put(url, it)
            return it
        }
        return lockFor(url).withLock {
            memory.get(url)?.let { return@withLock it }
            val file = fileFor(url)
            if (file.exists()) {
                val bmp = BitmapFactory.decodeFile(file.absolutePath)
                if (bmp != null) {
                    memory.put(url, bmp)
                    return@withLock bmp
                }
            }
            val downloaded = download(url, file)
            if (downloaded != null) memory.put(url, downloaded)
            downloaded
        }
    }

    /**
     * Images shipped inside the APK. Most exercise photos are bundled, so they
     * load instantly and work with no connection at all.
     */
    private fun bundledBitmap(url: String): Bitmap? {
        val marker = "/exercises/"
        val idx = url.indexOf(marker)
        if (idx < 0) return null
        val path = "exercises/" + url.substring(idx + marker.length).substringBefore('?').substringBefore('#')
        return try {
            context.assets.open(path).use { BitmapFactory.decodeStream(it) }
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun download(url: String, file: File): Bitmap? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 20000
                instanceFollowRedirects = true
            }
            val code = conn.responseCode
            if (code !in 200..299) return@withContext null
            val type = conn.contentType?.lowercase() ?: ""
            if (type.isNotEmpty() && !type.startsWith("image/")) {
                Log.e("DiskImageCache", "Refused non-image response for $url")
                return@withContext null
            }
            val bytes = conn.inputStream.use { it.readBytes() }
            if (bytes.size > 12 * 1024 * 1024) return@withContext null
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@withContext null
            try {
                file.writeBytes(bytes)
            } catch (e: Exception) {
                // ignore disk write failures
            }
            bmp
        } catch (e: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    fun isCached(url: String): Boolean =
        memory.get(url) != null || bundledBitmap(url) != null || fileFor(url).exists()

    fun removeOrphans(keeping: List<String>) {
        val live = keeping.map { fileFor(it).name }.toHashSet()
        folder.listFiles()?.forEach { file ->
            if (file.name !in live) file.delete()
        }
    }

    fun stats(): Pair<Int, Long> {
        val files = folder.listFiles() ?: return 0 to 0L
        return files.size to files.sumOf { it.length() }
    }

    suspend fun warm(urls: List<String>, concurrency: Int = 6) {
        if (urls.isEmpty()) return
        coroutineScope {
            val queue = ArrayDeque(urls)
            val workers = minOf(concurrency, urls.size)
            repeat(workers) {
                launch {
                    while (true) {
                        val next = synchronized(queue) { if (queue.isEmpty()) null else queue.removeFirst() }
                        next ?: break
                        image(next)
                    }
                }
            }
        }
    }
}
