package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

object MediaHelper {
    private const val MAX_DIM_PX = 360
    private const val JPEG_QUALITY = 58
    private const val MAX_BASE64_LENGTH = 120_000

    suspend fun encodeImageThumbnail(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext null
                val original = inputStream.use { BitmapFactory.decodeStream(it) } ?: return@withContext null
                val scale = max(original.width, original.height).toFloat() / MAX_DIM_PX.toFloat()
                val resized = if (scale > 1f) {
                    Bitmap.createScaledBitmap(
                        original,
                        (original.width / scale).toInt().coerceAtLeast(1),
                        (original.height / scale).toInt().coerceAtLeast(1),
                        true,
                    )
                } else {
                    original
                }
                val out = ByteArrayOutputStream()
                resized.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                if (resized !== original) resized.recycle()
                original.recycle()
                val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                if (encoded.length <= MAX_BASE64_LENGTH) encoded else null
            } catch (_: Exception) {
                null
            }
        }

    fun decodeBase64Bitmap(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.NO_WRAP)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    fun resolveDisplayName(context: Context, uri: Uri, fallback: String): String {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }?.take(180) ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
