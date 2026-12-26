package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class RotationPlanRepository(private val db: FirebaseFirestore) {

    private fun plansCol(userId: String) =
        db.collection("users").document(userId).collection("rotationPlans")

    fun observePlans(userId: String): Flow<List<RotationPlanDoc>> = callbackFlow {
        if (userId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = plansCol(userId)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(40)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val docs = snap?.documents?.mapNotNull { d ->
                    runCatching {
                        RotationPlanDoc(
                            planId = d.getString("planId").orEmpty().ifBlank { d.id },
                            userId = d.getString("userId").orEmpty(),
                            mapId = d.getString("mapId").orEmpty().ifBlank { TacticalMap.BERMUDA.id },
                            title = d.getString("title").orEmpty().ifBlank { "TACTICAL PLAN" },
                            annotationsJson = d.getString("annotationsJson").orEmpty().ifBlank { "[]" },
                            annotationCount = d.getLong("annotationCount") ?: 0L,
                            updatedAtMillis = d.getTimestamp("updatedAt")?.toDate()?.time ?: 0L
                        )
                    }.getOrNull()
                }.orEmpty()
                trySend(docs)
            }
        awaitClose { listener.remove() }
    }

    suspend fun savePlan(
        userId: String,
        planId: String,
        mapId: String,
        title: String,
        annotations: List<PlanAnnotation>,
        isNew: Boolean
    ): Result<Unit> = runCatching {
        require(userId.isNotBlank()) { "Sign in required to save rotation plans." }
        val safeId = planId.replace(Regex("[^A-Za-z0-9_-]"), "").take(40).ifBlank {
            "plan_${System.currentTimeMillis()}"
        }
        val safeMapId = TacticalMap.fromId(mapId).id
        val safeTitle = title.trim().take(80).ifBlank { "${safeMapId.uppercase()} PLAN" }
        val json = RotationJsonCodec.encode(annotations)
        require(json.length <= 120_000) { "Too many drawings on this map. Clear a few items first." }

        val data = hashMapOf<String, Any>(
            "planId" to safeId,
            "userId" to userId,
            "mapId" to safeMapId,
            "title" to safeTitle,
            "annotationsJson" to json,
            "annotationCount" to annotations.size.toLong(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isNew) {
            data["createdAt"] = FieldValue.serverTimestamp()
        }
        plansCol(userId).document(safeId).set(data, SetOptions.merge()).await()
    }

    suspend fun deletePlan(userId: String, planId: String): Result<Unit> = runCatching {
        require(userId.isNotBlank() && planId.isNotBlank())
        plansCol(userId).document(planId).delete().await()
    }
}

object RotationPlanExporter {
    suspend fun exportAndSharePng(
        context: Context,
        map: TacticalMap,
        title: String,
        annotations: List<PlanAnnotation>,
        showGrid: Boolean,
        shadeOutsideZones: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val size = 1080
            val outBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(outBitmap)

            val rawMap = BitmapFactory.decodeResource(context.resources, map.drawableRes)
            if (rawMap != null) {
                canvas.drawBitmap(rawMap, null, Rect(0, 0, size, size), Paint(Paint.FILTER_BITMAP_FLAG))
                rawMap.recycle()
            } else {
                canvas.drawColor(Color.parseColor("#07111C"))
            }

            if (showGrid) {
                val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(60, 0, 210, 255)
                    strokeWidth = 1.6f
                }
                val step = size / 8f
                for (i in 1..7) {
                    canvas.drawLine(step * i, 0f, step * i, size.toFloat(), gridPaint)
                    canvas.drawLine(0f, step * i, size.toFloat(), step * i, gridPaint)
                }
            }

            if (shadeOutsideZones) {
                val zones = annotations.filter { it.type == "ZONE" }
                if (zones.isNotEmpty()) {
                    val layer = canvas.saveLayer(0f, 0f, size.toFloat(), size.toFloat(), null)
                    canvas.drawColor(Color.argb(120, 4, 10, 20))
                    val clearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                    }
                    zones.forEach { z ->
                        val cx = z.x1 * size
                        val cy = z.y1 * size
                        val r = hypot(z.x2 - z.x1, z.y2 - z.y1) * size
                        canvas.drawCircle(cx, cy, max(12f, r), clearPaint)
                    }
                    canvas.restoreToCount(layer)
                }
            }

            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
            }
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }

            annotations.forEach { a ->
                val c = a.colorHex.toInt()
                strokePaint.color = c
                strokePaint.strokeWidth = a.strokeWidth * 2.1f
                strokePaint.pathEffect = null

                val x1 = a.x1 * size
                val y1 = a.y1 * size
                val x2 = a.x2 * size
                val y2 = a.y2 * size

                when (a.type) {
                    "LINE" -> canvas.drawLine(x1, y1, x2, y2, strokePaint)
                    "ARROW" -> {
                        canvas.drawLine(x1, y1, x2, y2, strokePaint)
                        val angle = atan2(y2 - y1, x2 - x1)
                        val headLen = max(24f, a.strokeWidth * 6f)
                        val path = Path().apply {
                            moveTo(x2, y2)
                            lineTo(
                                x2 - headLen * cos(angle - 0.5f),
                                y2 - headLen * sin(angle - 0.5f)
                            )
                            lineTo(
                                x2 - headLen * cos(angle + 0.5f),
                                y2 - headLen * sin(angle + 0.5f)
                            )
                            close()
                        }
                        fillPaint.color = c
                        canvas.drawPath(path, fillPaint)
                    }
                    "CIRCLE" -> {
                        val r = max(8f, hypot(x2 - x1, y2 - y1))
                        canvas.drawCircle(x1, y1, r, strokePaint)
                    }
                    "ZONE" -> {
                        val r = max(14f, hypot(x2 - x1, y2 - y1))
                        strokePaint.pathEffect = DashPathEffect(floatArrayOf(18f, 12f), 0f)
                        canvas.drawCircle(x1, y1, r, strokePaint)
                        strokePaint.pathEffect = null
                        val badgeW = 56f
                        val badgeH = 34f
                        val bx = (x1 + r * 0.7f).coerceIn(badgeW, size - badgeW)
                        val by = (y1 - r * 0.7f).coerceIn(badgeH, size - badgeH)
                        fillPaint.color = c
                        canvas.drawRoundRect(
                            RectF(bx - badgeW / 2, by - badgeH / 2, bx + badgeW / 2, by + badgeH / 2),
                            12f, 12f, fillPaint
                        )
                        textPaint.color = Color.parseColor("#04101C")
                        textPaint.textSize = 22f
                        canvas.drawText("Z${a.zonePhase}", bx, by + 8f, textPaint)
                    }
                    "RECTANGLE" -> {
                        canvas.drawRect(min(x1, x2), min(y1, y2), max(x1, x2), max(y1, y2), strokePaint)
                    }
                    "TEXT" -> {
                        val msg = a.text.ifBlank { return@forEach }
                        textPaint.textSize = a.textSize * 1.9f
                        val tw = textPaint.measureText(msg) + 28f
                        val th = textPaint.textSize + 18f
                        fillPaint.color = Color.argb(190, 6, 16, 28)
                        canvas.drawRoundRect(RectF(x1 - tw / 2, y1 - th / 2, x1 + tw / 2, y1 + th / 2), 14f, 14f, fillPaint)
                        strokePaint.strokeWidth = 2.5f
                        canvas.drawRoundRect(RectF(x1 - tw / 2, y1 - th / 2, x1 + tw / 2, y1 + th / 2), 14f, 14f, strokePaint)
                        textPaint.color = c
                        canvas.drawText(msg, x1, y1 + textPaint.textSize * 0.34f, textPaint)
                    }
                    "MARKER" -> {
                        val preset = RotationPresets.findMarker(a.markerKey)
                        val r = 24f * a.markerScale
                        fillPaint.color = Color.parseColor("#061322")
                        canvas.drawCircle(x1, y1, r + 4f, fillPaint)
                        fillPaint.color = c
                        canvas.drawCircle(x1, y1, r, fillPaint)
                        textPaint.color = if (c == Color.WHITE || c == 0xFFFACC15.toInt()) Color.BLACK else Color.WHITE
                        textPaint.textSize = if (preset.shortBadge.length > 1) r * 0.72f else r * 0.92f
                        canvas.drawText(preset.shortBadge, x1, y1 + textPaint.textSize * 0.34f, textPaint)
                        val lbl = a.text.ifBlank { preset.label }
                        textPaint.textSize = 20f
                        val lw = textPaint.measureText(lbl) + 18f
                        fillPaint.color = Color.argb(200, 6, 16, 28)
                        canvas.drawRoundRect(RectF(x1 - lw / 2, y1 + r + 8f, x1 + lw / 2, y1 + r + 38f), 8f, 8f, fillPaint)
                        textPaint.color = Color.WHITE
                        canvas.drawText(lbl, x1, y1 + r + 30f, textPaint)
                    }
                }
            }

            // Bottom-left Bangla Master watermark badge
            val wmText = "BANGLA MASTER • ${title.take(28).uppercase()}"
            textPaint.textSize = 22f
            textPaint.textAlign = Paint.Align.LEFT
            val wmW = textPaint.measureText(wmText) + 34f
            fillPaint.color = Color.argb(205, 7, 17, 28)
            canvas.drawRoundRect(RectF(24f, size - 68f, 24f + wmW, size - 22f), 14f, 14f, fillPaint)
            textPaint.color = Color.parseColor("#00D1FF")
            canvas.drawText(wmText, 41f, size - 37f, textPaint)

            val exportDir = File(context.cacheDir, "rotation_exports").apply { mkdirs() }
            val safeFileName = title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32).ifBlank { "rotation_plan" }
            val file = File(exportDir, "${safeFileName}_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                outBitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            outBitmap.recycle()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "$title (${map.displayName}) — Planned on Bangla Master")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            withContext(Dispatchers.Main) {
                context.startActivity(Intent.createChooser(shareIntent, "Share Rotation Plan"))
            }
        }
    }
}
