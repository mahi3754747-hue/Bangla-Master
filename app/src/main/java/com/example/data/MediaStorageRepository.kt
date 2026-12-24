package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.ui.components.encodeImageUriToDataUrl
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

/**
 * Unified direct media uploader backed by Firebase Storage (`gen-lang-client-0684432759.firebasestorage.app`).
 * - Photos: compressed JPEG uploaded to Firebase Storage; if Storage is not yet activated in the
 *   user's Firebase Console, safely falls back to compact Base64 data URL so photos still render on all devices.
 * - Videos & Voice clips: uploaded directly to Firebase Storage with clear Bengali error guidance if unavailable.
 */
object MediaStorageRepository {
    private const val TAG = "MediaStorageRepo"
    private const val MAX_PHOTO_BYTES = 850_000
    private const val MAX_VIDEO_BYTES = 1024L * 1024L * 1024L // 1 GB
    private const val MAX_AUDIO_BYTES = 1024L * 1024L * 1024L // 1 GB

    suspend fun uploadImage(
        context: Context,
        uri: Uri,
        folder: String,
        maxDimension: Int = 960,
        allowFirestoreFallback: Boolean = true
    ): Result<String> = withContext(Dispatchers.IO) {
        val compressedBytes = runCatching { compressImageToJpeg(context, uri, maxDimension) }.getOrNull()
            ?: return@withContext Result.failure(IllegalArgumentException("ছবিটি পড়া যায়নি। অন্য ছবি নির্বাচন করুন।"))

        val storageResult = runCatching {
            val storage = Firebase.storage
            val ref = storage.reference.child("$folder/${UUID.randomUUID()}.jpg")
            ref.putBytes(compressedBytes).await()
            ref.downloadUrl.await().toString()
        }

        storageResult.onSuccess { return@withContext Result.success(it) }

        val err = storageResult.exceptionOrNull()
        Log.w(TAG, "Firebase Storage photo upload failed ($folder); fallback=$allowFirestoreFallback", err)
        if (allowFirestoreFallback) {
            val fallbackDataUrl = encodeImageUriToDataUrl(context, uri, maxDimension = 560)
            if (!fallbackDataUrl.isNullOrBlank()) {
                return@withContext Result.success(fallbackDataUrl)
            }
        }
        Result.failure(
            IllegalStateException(
                "ছবি আপলোড হয়নি। Firebase Console-এ Storage চালু করুন অথবা ছোট ছবি ব্যবহার করুন।"
            )
        )
    }

    suspend fun uploadVideo(
        context: Context,
        uri: Uri,
        folder: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val size = resolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
            if (size > MAX_VIDEO_BYTES) {
                throw IllegalArgumentException("ভিডিও সাইজ ১ GB-এর কম হতে হবে।")
            }
            val mime = resolver.getType(uri) ?: "video/mp4"
            val ext = if (mime.contains("webm")) "webm" else "mp4"
            val ref = Firebase.storage.reference.child("$folder/${UUID.randomUUID()}.$ext")
            ref.putFile(uri).await()
            ref.downloadUrl.await().toString()
        }.recoverCatching { err ->
            Log.e(TAG, "Firebase Storage video upload failed", err)
            if (err is IllegalArgumentException) throw err
            throw IllegalStateException(
                "ভিডিও আপলোডের জন্য Firebase Console-এ Firebase Storage চালু থাকা আবশ্যক।"
            )
        }
    }

    suspend fun uploadVoiceFile(
        file: File,
        folder: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!file.exists() || file.length() <= 0L) {
            return@withContext Result.failure(IllegalArgumentException("ভয়েস রেকর্ডিং খালি। একটু দীর্ঘ সময় ধরে বলুন।"))
        }
        if (file.length() > MAX_AUDIO_BYTES) {
            return@withContext Result.failure(IllegalArgumentException("ভয়েস মেসেজ ১ GB-এর কম হতে হবে।"))
        }

        val storageResult = runCatching {
            val ref = Firebase.storage.reference.child("$folder/${UUID.randomUUID()}.m4a")
            ref.putFile(Uri.fromFile(file)).await()
            ref.downloadUrl.await().toString()
        }
        storageResult.onSuccess { return@withContext Result.success(it) }

        val err = storageResult.exceptionOrNull()
        Log.w(TAG, "Firebase Storage voice upload failed ($folder); attempting compact Firestore fallback", err)

        // Safe inline fallback matching firestore.rules mediaUrl.size() <= 250_000
        if (file.length() <= 180_000L) {
            val encoded = runCatching {
                val raw = file.readBytes()
                val b64 = android.util.Base64.encodeToString(raw, android.util.Base64.NO_WRAP)
                "data:audio/mp4;base64,$b64"
            }.getOrNull()
            if (!encoded.isNullOrBlank() && encoded.length <= 248_000) {
                return@withContext Result.success(encoded)
            }
        }

        Result.failure(
            IllegalStateException(
                "ভয়েস মেসেজ পাঠাতে ব্যর্থ (ফাইল বড় হলে Firebase Console-এ Storage চালু করুন অথবা ছোট ভয়েস পাঠান)।"
            )
        )
    }

    private const val MAX_DOC_BYTES = 1024L * 1024L * 1024L // 1 GB

    data class UploadedDocument(
        val url: String,
        val fileName: String,
        val sizeBytes: Long
    )

    suspend fun uploadDocument(
        context: Context,
        uri: Uri,
        folder: String
    ): Result<UploadedDocument> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            var displayName = "document_${System.currentTimeMillis()}"
            var sizeBytes = 0L
            resolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
                    if (nameIdx >= 0) cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
                    if (sizeIdx >= 0) sizeBytes = cursor.getLong(sizeIdx)
                }
            }
            if (sizeBytes <= 0L) {
                sizeBytes = resolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: 0L
            }
            require(sizeBytes <= MAX_DOC_BYTES) { "ডকুমেন্ট সাইজ ১ GB-এর কম হতে হবে।" }
            val safeName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(80)
            val ref = Firebase.storage.reference.child("$folder/${UUID.randomUUID()}_$safeName")
            ref.putFile(uri).await()
            val url = ref.downloadUrl.await().toString()
            UploadedDocument(url = url, fileName = displayName.take(100), sizeBytes = sizeBytes)
        }.recoverCatching { err ->
            Log.e(TAG, "Firebase Storage document upload failed", err)
            if (err is IllegalArgumentException) throw err
            throw IllegalStateException(
                "ডকুমেন্ট পাঠানোর জন্য Firebase Console-এ Firebase Storage চালু করুন।"
            )
        }
    }

    private fun compressImageToJpeg(context: Context, uri: Uri, maxDimension: Int): ByteArray? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / sample > maxDimension * 2 || bounds.outHeight / sample > maxDimension * 2) {
            sample *= 2
        }
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null

        val maxSide = maxOf(decoded.width, decoded.height)
        val scaled = if (maxSide > maxDimension) {
            val scale = maxDimension.toFloat() / maxSide.toFloat()
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true
            ).also { if (it !== decoded) decoded.recycle() }
        } else decoded

        val out = ByteArrayOutputStream()
        var quality = 86
        do {
            out.reset()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            quality -= 10
        } while (out.size() > MAX_PHOTO_BYTES && quality >= 35)
        scaled.recycle()
        return out.toByteArray()
    }
}
