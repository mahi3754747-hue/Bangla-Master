package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.data.DefaultPresets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private const val DATA_URL_PREFIX = "data:image/jpeg;base64,"
private const val MAX_BASE64_LENGTH = 180_000

/**
 * Zero-permission direct image encoder: reads a photo picked via Android Photo Picker,
 * resizes + JPEG-compresses it off the main thread, and returns a compact Base64 data URL
 * suitable for storing directly in Firestore so EVERY user on EVERY phone sees the image.
 */
suspend fun encodeImageUriToDataUrl(
    context: Context,
    uri: Uri,
    maxDimension: Int = 640
): String? = withContext(Dispatchers.IO) {
    runCatching {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return@withContext null

        var sample = 1
        while ((boundsOpts.outWidth / sample) > maxDimension * 2 ||
            (boundsOpts.outHeight / sample) > maxDimension * 2
        ) {
            sample *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@withContext null

        val maxSide = maxOf(decoded.width, decoded.height)
        val scaled = if (maxSide > maxDimension) {
            val scale = maxDimension.toFloat() / maxSide.toFloat()
            val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
            val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val baos = ByteArrayOutputStream()
        var quality = 76
        var encoded: String
        do {
            baos.reset()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            encoded = DATA_URL_PREFIX + b64
            quality -= 12
        } while (encoded.length > MAX_BASE64_LENGTH && quality >= 28)

        scaled.recycle()
        if (encoded.length <= 240_000) encoded else null
    }.getOrNull()
}

fun decodeDataUrlBitmap(imageData: String): Bitmap? {
    if (!imageData.startsWith("data:image")) return null
    val commaIdx = imageData.indexOf(',')
    if (commaIdx < 0 || commaIdx >= imageData.lastIndex) return null
    return runCatching {
        val raw = Base64.decode(imageData.substring(commaIdx + 1), Base64.DEFAULT)
        BitmapFactory.decodeByteArray(raw, 0, raw.size)
    }.getOrNull()
}

/**
 * Shared renderer for Game Mode & Match images.
 * Decodes directly uploaded Firestore Base64 images so they NEVER render black on other phones,
 * supports http(s) URLs as fallback, and falls back to bundled artwork if empty/invalid.
 */
@Composable
fun ModeImage(
    imageData: String,
    presetKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val cleanData = imageData.trim()
    val decodedBitmap = remember(cleanData) {
        if (cleanData.startsWith("data:image")) decodeDataUrlBitmap(cleanData)?.asImageBitmap() else null
    }
    when {
        decodedBitmap != null -> {
            Image(
                bitmap = decodedBitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        cleanData.startsWith("http://") || cleanData.startsWith("https://") -> {
            AsyncImage(
                model = cleanData,
                contentDescription = contentDescription,
                contentScale = contentScale,
                error = painterResource(id = DefaultPresets.drawableForPreset(presetKey)),
                placeholder = painterResource(id = DefaultPresets.drawableForPreset(presetKey)),
                modifier = modifier
            )
        }
        else -> {
            Image(
                painter = painterResource(id = DefaultPresets.drawableForPreset(presetKey)),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
    }
}
