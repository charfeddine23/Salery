package com.example.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.TimeUnit

object AvatarImageLoader {
    private const val MAX_AVATAR_BYTES = 5 * 1024 * 1024 // 5 MB safety cap
    private const val MAX_AVATAR_DIM_PX = 512

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(7, TimeUnit.SECONDS)
            .build()
    }

    private val memoryCache = LruCache<String, ImageBitmap>(32)

    private fun isRemoteUrl(value: String): Boolean =
        value.startsWith("https://", ignoreCase = true)

    private fun calculateInSampleSize(width: Int, height: Int, maxDimPx: Int): Int {
        var inSampleSize = 1
        if (width > maxDimPx || height > maxDimPx) {
            val halfWidth = width / 2
            val halfHeight = height / 2
            while ((halfWidth / inSampleSize) >= maxDimPx || (halfHeight / inSampleSize) >= maxDimPx) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun decodeSampledBytes(bytes: ByteArray, maxDimPx: Int = MAX_AVATAR_DIM_PX): ImageBitmap? {
        if (bytes.isEmpty()) return null
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOpts)
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDimPx)
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)?.asImageBitmap()
    }

    private fun decodeSampledFile(path: String, maxDimPx: Int = MAX_AVATAR_DIM_PX): ImageBitmap? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, boundsOpts)
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDimPx)
        }
        return BitmapFactory.decodeFile(path, decodeOpts)?.asImageBitmap()
    }

    fun decodeSampledBitmap(context: Context, uri: Uri, maxDimPx: Int = MAX_AVATAR_DIM_PX): ImageBitmap? {
        return runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return@runCatching null
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDimPx)
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)?.asImageBitmap()
            }
        }.getOrNull()
    }

    internal fun localFileStamp(urlOrPath: String): Long {
        val clean = urlOrPath.trim()
        if (clean.isEmpty() || isRemoteUrl(clean) || clean.startsWith("http://", ignoreCase = true)) return 0L
        val filePath = if (clean.startsWith("file://", ignoreCase = true)) {
            clean.removePrefix("file://")
        } else {
            clean
        }
        val file = File(filePath)
        return if (file.exists() && file.isFile) file.lastModified() else -1L
    }

    suspend fun loadBitmap(urlOrPath: String): ImageBitmap? {
        val clean = urlOrPath.trim()
        if (clean.isEmpty() || clean.startsWith("http://", ignoreCase = true)) return null
        val cacheKey = if (isRemoteUrl(clean)) clean else "$clean#${localFileStamp(clean)}"
        memoryCache.get(cacheKey)?.let { return it }

        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                if (isRemoteUrl(clean)) {
                    val req = Request.Builder()
                        .url(clean)
                        .header("Accept", "image/*")
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use null
                        val body = resp.body ?: return@use null
                        val declaredLength = body.contentLength()
                        if (declaredLength > MAX_AVATAR_BYTES) return@use null
                        val out = ByteArrayOutputStream()
                        body.byteStream().use { input ->
                            val buf = ByteArray(8192)
                            var total = 0
                            while (true) {
                                val read = input.read(buf)
                                if (read == -1) break
                                total += read
                                if (total > MAX_AVATAR_BYTES) return@use null
                                out.write(buf, 0, read)
                            }
                        }
                        decodeSampledBytes(out.toByteArray())
                    }
                } else {
                    val filePath = if (clean.startsWith("file://", ignoreCase = true)) {
                        clean.removePrefix("file://")
                    } else {
                        clean
                    }
                    val file = File(filePath)
                    if (file.exists() && file.isFile) {
                        decodeSampledFile(file.absolutePath)
                    } else {
                        null
                    }
                }
            }.getOrNull()
        }

        if (loaded != null) {
            memoryCache.put(cacheKey, loaded)
        }
        return loaded
    }
}

@Composable
fun rememberCachedAvatarBitmap(avatarUrlOrPath: String?): ImageBitmap? {
    val clean = avatarUrlOrPath?.trim().orEmpty()
    val localStamp = AvatarImageLoader.localFileStamp(clean)
    val bitmap by produceState<ImageBitmap?>(initialValue = null, clean, localStamp) {
        value = if (clean.isBlank()) null else AvatarImageLoader.loadBitmap(clean)
    }
    return bitmap
}
