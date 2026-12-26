package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Interactive Free Fire battleground definitions used by the Rotation Plan tactical board.
 */
enum class TacticalMap(
    val id: String,
    val displayName: String,
    val locationCount: Int,
    val summary: String,
    val accentHex: Long,
    @DrawableRes val drawableRes: Int
) {
    BERMUDA(
        id = "bermuda",
        displayName = "BERMUDA",
        locationCount = 20,
        summary = "Classic battleground for balanced drops, center pressure, and edge rotations.",
        accentHex = 0xFF00C2FF,
        drawableRes = R.drawable.map_bermuda
    ),
    PURGATORY(
        id = "purgatory",
        displayName = "PURGATORY",
        locationCount = 14,
        summary = "River-divided map with bridge control, island timing, and long rotations.",
        accentHex = 0xFF14B8A6,
        drawableRes = R.drawable.map_purgatory
    ),
    KALAHARI(
        id = "kalahari",
        displayName = "KALAHARI",
        locationCount = 13,
        summary = "Open desert terrain built for sniper angles, ridge holds, and vehicle timing.",
        accentHex = 0xFFF97316,
        drawableRes = R.drawable.map_kalahari
    ),
    NEXTERRA(
        id = "nexterra",
        displayName = "NEXTERRA",
        locationCount = 13,
        summary = "High-tech compounds and vertical fights make tempo and regroup routes critical.",
        accentHex = 0xFF38BDF8,
        drawableRes = R.drawable.map_nexterra
    ),
    SOLARA(
        id = "solara",
        displayName = "SOLARA",
        locationCount = 14,
        summary = "Modern arena for fast flanks, compact fights, and decisive third-party calls.",
        accentHex = 0xFFEAB308,
        drawableRes = R.drawable.map_solara
    ),
    ALPINE(
        id = "alpine",
        displayName = "ALPINE",
        locationCount = 16,
        summary = "Snow and rail lanes reward high-ground control and clean crossing plans.",
        accentHex = 0xFF60A5FA,
        drawableRes = R.drawable.map_alpine
    );

    companion object {
        fun fromId(id: String?): TacticalMap =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: BERMUDA
    }
}

enum class PlanTool(val id: String, val label: String, val hint: String) {
    SELECT("SELECT", "Select", "Tap an item to select it. Drag anywhere on the map to reposition."),
    LINE("LINE", "Line", "Drag between two points to draw a rotation lane."),
    ARROW("ARROW", "Arrow", "Drag to draw a directional push or rotation arrow."),
    CIRCLE("CIRCLE", "Circle", "Drag from center outward to mark a fight or hold ring."),
    ZONE("ZONE", "Zone", "Drag from center to place a safe zone phase ring (Z1–Z6)."),
    RECTANGLE("RECTANGLE", "Rectangle", "Drag to outline a compound, ridge, or control box."),
    TEXT("TEXT", "Text", "Enter a callout below, then tap the map to place it."),
    MARKER("MARKER", "Marker", "Choose a tactical, squad, or role pin and tap the map."),
    ERASER("ERASER", "Eraser", "Tap any drawing, zone, text, or marker to delete it.")
}

enum class MarkerCategory(val label: String) {
    TACTICAL("Tactical"),
    SQUAD("Squad 1–4"),
    ROLES("Roles")
}

data class MarkerPreset(
    val key: String,
    val label: String,
    val shortBadge: String,
    val category: MarkerCategory,
    val defaultColorHex: Long
)

object RotationPresets {
    val paletteColors: List<Long> = listOf(
        0xFF00D1FF, // Tactical Cyan
        0xFFFF4D6D, // Danger Red
        0xFFFACC15, // Gold Yellow
        0xFF22C55E, // Emerald Green
        0xFFFFFFFF  // Crisp White
    )

    val markers: List<MarkerPreset> = listOf(
        // Tactical
        MarkerPreset("DROP", "Drop", "D", MarkerCategory.TACTICAL, 0xFF00D1FF),
        MarkerPreset("ENEMY", "Enemy", "E", MarkerCategory.TACTICAL, 0xFFFF4D6D),
        MarkerPreset("LOOT", "Loot", "L", MarkerCategory.TACTICAL, 0xFFFACC15),
        MarkerPreset("VEHICLE", "Vehicle", "V", MarkerCategory.TACTICAL, 0xFF22C55E),
        MarkerPreset("RALLY", "Rally", "R", MarkerCategory.TACTICAL, 0xFF38BDF8),
        MarkerPreset("DANGER", "Danger", "!", MarkerCategory.TACTICAL, 0xFFEF4444),
        MarkerPreset("ATTACK", "Attack", "A", MarkerCategory.TACTICAL, 0xFFF97316),
        MarkerPreset("DEFEND", "Defend", "S", MarkerCategory.TACTICAL, 0xFF10B981),
        // Squad 1–4
        MarkerPreset("P1", "Player 1", "1", MarkerCategory.SQUAD, 0xFF00D1FF),
        MarkerPreset("P2", "Player 2", "2", MarkerCategory.SQUAD, 0xFF22C55E),
        MarkerPreset("P3", "Player 3", "3", MarkerCategory.SQUAD, 0xFFFACC15),
        MarkerPreset("P4", "Player 4", "4", MarkerCategory.SQUAD, 0xFFFF4D6D),
        // Esports Roles
        MarkerPreset("IGL", "IGL", "IG", MarkerCategory.ROLES, 0xFFFACC15),
        MarkerPreset("RUSHER", "Rusher", "RU", MarkerCategory.ROLES, 0xFFFF4D6D),
        MarkerPreset("SNIPER", "Sniper", "SN", MarkerCategory.ROLES, 0xFF00D1FF),
        MarkerPreset("SUPPORT", "Support", "SP", MarkerCategory.ROLES, 0xFF22C55E)
    )

    fun findMarker(key: String): MarkerPreset =
        markers.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: markers.first()
}

/**
 * Vector annotation stored in normalized map coordinates (0f..1f) so plans align identically
 * across phone/tablet displays, zoom states, and PNG exports.
 */
data class PlanAnnotation(
    val id: String = UUID.randomUUID().toString().take(12),
    val type: String, // LINE, ARROW, CIRCLE, ZONE, RECTANGLE, TEXT, MARKER
    val x1: Float,
    val y1: Float,
    val x2: Float = x1,
    val y2: Float = y1,
    val colorHex: Long = 0xFF00D1FF,
    val strokeWidth: Float = 4f,
    val text: String = "",
    val textSize: Float = 18f,
    val markerKey: String = "DROP",
    val markerScale: Float = 1f, // 0.8 = Small, 1.0 = Med, 1.25 = Large
    val zonePhase: Int = 1 // 1..6 for ZONE
) {
    val composeColor: Color get() = Color(colorHex)

    fun movedBy(dx: Float, dy: Float): PlanAnnotation = copy(
        x1 = (x1 + dx).coerceIn(0.02f, 0.98f),
        y1 = (y1 + dy).coerceIn(0.02f, 0.98f),
        x2 = (x2 + dx).coerceIn(0.02f, 0.98f),
        y2 = (y2 + dy).coerceIn(0.02f, 0.98f)
    )

    fun hitTest(px: Float, py: Float, tolerance: Float = 0.055f): Boolean {
        return when (type) {
            "MARKER", "TEXT" -> hypot(px - x1, py - y1) <= max(tolerance, 0.065f)
            "CIRCLE", "ZONE" -> {
                val r = hypot(x2 - x1, y2 - y1)
                val d = hypot(px - x1, py - y1)
                abs(d - r) <= tolerance || d <= tolerance * 0.9f
            }
            "RECTANGLE" -> {
                val minX = min(x1, x2) - tolerance * 0.7f
                val maxX = max(x1, x2) + tolerance * 0.7f
                val minY = min(y1, y2) - tolerance * 0.7f
                val maxY = max(y1, y2) + tolerance * 0.7f
                val inOuter = px in minX..maxX && py in minY..maxY
                val innerMinX = min(x1, x2) + tolerance * 0.6f
                val innerMaxX = max(x1, x2) - tolerance * 0.6f
                val innerMinY = min(y1, y2) + tolerance * 0.6f
                val innerMaxY = max(y1, y2) - tolerance * 0.6f
                val inInner = innerMinX < innerMaxX && innerMinY < innerMaxY &&
                    px in innerMinX..innerMaxX && py in innerMinY..innerMaxY
                inOuter && !inInner
            }
            else -> distanceToSegment(px, py, x1, y1, x2, y2) <= tolerance
        }
    }

    private fun distanceToSegment(
        px: Float, py: Float,
        ax: Float, ay: Float,
        bx: Float, by: Float
    ): Float {
        val abx = bx - ax
        val aby = by - ay
        val lenSq = abx * abx + aby * aby
        if (lenSq <= 0.000001f) return hypot(px - ax, py - ay)
        val t = (((px - ax) * abx + (py - ay) * aby) / lenSq).coerceIn(0f, 1f)
        val cx = ax + t * abx
        val cy = ay + t * aby
        return hypot(px - cx, py - cy)
    }
}

object RotationJsonCodec {
    fun encode(items: List<PlanAnnotation>): String {
        val arr = JSONArray()
        items.take(400).forEach { a ->
            val obj = JSONObject()
                .put("id", a.id)
                .put("type", a.type)
                .put("x1", a.x1.toDouble())
                .put("y1", a.y1.toDouble())
                .put("x2", a.x2.toDouble())
                .put("y2", a.y2.toDouble())
                .put("c", a.colorHex)
                .put("sw", a.strokeWidth.toDouble())
                .put("t", a.text)
                .put("ts", a.textSize.toDouble())
                .put("mk", a.markerKey)
                .put("ms", a.markerScale.toDouble())
                .put("zp", a.zonePhase)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decode(json: String?): List<PlanAnnotation> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        PlanAnnotation(
                            id = o.optString("id", UUID.randomUUID().toString().take(12)),
                            type = o.optString("type", "LINE"),
                            x1 = o.optDouble("x1", 0.5).toFloat().coerceIn(0f, 1f),
                            y1 = o.optDouble("y1", 0.5).toFloat().coerceIn(0f, 1f),
                            x2 = o.optDouble("x2", 0.5).toFloat().coerceIn(0f, 1f),
                            y2 = o.optDouble("y2", 0.5).toFloat().coerceIn(0f, 1f),
                            colorHex = o.optLong("c", 0xFF00D1FF),
                            strokeWidth = o.optDouble("sw", 4.0).toFloat().coerceIn(1f, 16f),
                            text = o.optString("t", ""),
                            textSize = o.optDouble("ts", 18.0).toFloat().coerceIn(10f, 40f),
                            markerKey = o.optString("mk", "DROP"),
                            markerScale = o.optDouble("ms", 1.0).toFloat().coerceIn(0.6f, 1.8f),
                            zonePhase = o.optInt("zp", 1).coerceIn(1, 6)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

data class RotationPlanDoc(
    val planId: String = "",
    val userId: String = "",
    val mapId: String = TacticalMap.BERMUDA.id,
    val title: String = "BERMUDA PLAN #1",
    val annotationsJson: String = "[]",
    val annotationCount: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    val map: TacticalMap get() = TacticalMap.fromId(mapId)
    fun decodedAnnotations(): List<PlanAnnotation> = RotationJsonCodec.decode(annotationsJson)
}
