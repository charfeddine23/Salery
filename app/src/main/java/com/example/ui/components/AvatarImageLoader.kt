package com.example.ui.components

import android.graphics.BitmapFactory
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
import java.io.File
import java.util.concurrent.TimeUnit

object AvatarImageLoader {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(7, TimeUnit.SECONDS)
            .build()
    }

    private val memoryCache = LruCache<String, ImageBitmap>(32)

    private fun isRemoteUrl(value: String): Boolean =
        value.startsWith("http://", ignoreCase = true) ||
            value.startsWith("https://", ignoreCase = true)

    internal fun localFileStamp(urlOrPath: String): Long {
        val clean = urlOrPath.trim()
        if (clean.isEmpty() || isRemoteUrl(clean)) return 0L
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
        if (clean.isEmpty()) return null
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
                        if (resp.isSuccessful) {
                            val bytes = resp.body?.bytes()
                            if (bytes != null && bytes.isNotEmpty()) {
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                            } else {
                                null
                            }
                        } else {
                            null
                        }
                    }
                } else {
                    val filePath = if (clean.startsWith("file://", ignoreCase = true)) {
                        clean.removePrefix("file://")
                    } else {
                        clean
                    }
                    val file = File(filePath)
                    if (file.exists() && file.isFile) {
                        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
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
