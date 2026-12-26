package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixNormal
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MarkerCategory
import com.example.data.PlanAnnotation
import com.example.data.PlanTool
import com.example.data.RotationPlanExporter
import com.example.data.RotationPresets
import com.example.data.TacticalMap
import com.example.ui.theme.DisplayFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private val EdBg = Color(0xFF06101B)
private val EdSurface = Color(0xFF0C1A2A)
private val EdBorder = Color(0xFF1A314A)
private val EdCyan = Color(0xFF00B8FF)
private val EdCyanBright = Color(0xFF00E5FF)
private val EdMuted = Color(0xFF8EA7C2)

/**
 * Interactive Free Fire Tactical Map Canvas Editor matching the reference video:
 * - Pinch zoom + pan + toolbar zoom controls + PNG export share
 * - 9 Tools: Select, Line, Arrow, Circle, Zone (Z1-Z6), Rectangle, Text, Marker, Eraser
 * - 5 Colors, Thickness slider, Grid toggle, Safe Zone outer danger shade toggle
 * - Undo/Redo, cloud auto-save, rename plan, and Clear confirmation
 */
@Composable
fun RotationPlanEditorScreen(
    planId: String,
    map: TacticalMap,
    initialTitle: String,
    initialAnnotations: List<PlanAnnotation>,
    isSaving: Boolean,
    onSavePlan: (title: String, annotations: List<PlanAnnotation>, isAuto: Boolean) -> Unit,
    onToast: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember(planId) { mutableStateOf(initialTitle) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var saveDirty by remember { mutableStateOf(false) }

    val annotations = remember(planId) {
        mutableStateListOf<PlanAnnotation>().apply { addAll(initialAnnotations) }
    }
    val undoStack = remember(planId) { mutableStateListOf<List<PlanAnnotation>>() }
    val redoStack = remember(planId) { mutableStateListOf<List<PlanAnnotation>>() }

    var activeTool by remember { mutableStateOf(PlanTool.LINE) }
    var selectedColorHex by remember { mutableStateOf(RotationPresets.paletteColors.first()) }
    var strokeWidth by remember { mutableFloatStateOf(4f) }
    var zonePhase by remember { mutableIntStateOf(1) }
    var shadeOutsideZones by remember { mutableStateOf(false) }
    var showGrid by remember { mutableStateOf(true) }

    var calloutText by remember { mutableStateOf("") }
    var calloutSize by remember { mutableFloatStateOf(18f) }

    var markerCategory by remember { mutableStateOf(MarkerCategory.TACTICAL) }
    var selectedMarkerKey by remember { mutableStateOf("DROP") }
    var markerScale by remember { mutableFloatStateOf(1f) }
    var markerCustomLabel by remember { mutableStateOf("") }

    // Canvas zoom & pan state
    var zoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var isExporting by remember { mutableStateOf(false) }

    // Live drag/select state
    var draftAnnotation by remember { mutableStateOf<PlanAnnotation?>(null) }
    var selectedId by remember { mutableStateOf<String?>(null) }

    fun pushUndoSnapshot() {
        undoStack.add(annotations.toList())
        if (undoStack.size > 30) undoStack.removeAt(0)
        redoStack.clear()
        saveDirty = true
    }

    // Gentle debounced auto-save whenever annotations change
    LaunchedEffect(saveDirty, annotations.size) {
        if (saveDirty) {
            delay(2200L)
            onSavePlan(title, annotations.toList(), true)
            saveDirty = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EdBg)
            .navigationBarsPadding()
    ) {
        // Top Header Bar
        Surface(color = Color(0xFF081421), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("rotation_editor_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showRenameDialog = true }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = title,
                            fontFamily = DisplayFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(5.dp))
                        Icon(Icons.Rounded.Edit, contentDescription = "Rename", tint = EdCyanBright, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = "${map.displayName} • ${annotations.size} items",
                        fontSize = 11.sp,
                        color = EdMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isSaving || saveDirty) Color(0xFF332700) else Color(0xFF06291D),
                    border = BorderStroke(
                        1.dp,
                        if (isSaving || saveDirty) Color(0xFFFACC15) else Color(0xFF22C55E)
                    ),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isSaving && !saveDirty) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(3.dp))
                        }
                        Text(
                            text = if (isSaving) "SAVING..." else if (saveDirty) "UNSAVED" else "SAVED",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSaving || saveDirty) Color(0xFFFACC15) else Color(0xFF22C55E)
                        )
                    }
                }
            }
        }

        // Map Interactive Viewport (Square)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(Color(0xFF040A12))
                .clipToBounds()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationX = panOffset.x
                        translationY = panOffset.y
                    }
                    // Pinch-zoom & pan only active in SELECT mode when no item is selected, or with 2+ fingers
                    .pointerInput(activeTool) {
                        if (activeTool == PlanTool.SELECT) {
                            detectTransformGestures { _, pan, gestureZoom, _ ->
                                val nextZoom = (zoom * gestureZoom).coerceIn(1f, 5f)
                                val maxPan = (size.width * (nextZoom - 1f)) * 0.52f
                                zoom = nextZoom
                                panOffset = if (nextZoom <= 1.01f) {
                                    Offset.Zero
                                } else {
                                    Offset(
                                        (panOffset.x + pan.x).coerceIn(-maxPan, maxPan),
                                        (panOffset.y + pan.y).coerceIn(-maxPan, maxPan)
                                    )
                                }
                            }
                        }
                    }
                    .pointerInput(
                        activeTool, selectedColorHex, strokeWidth, zonePhase,
                        calloutText, calloutSize, selectedMarkerKey, markerScale, markerCustomLabel
                    ) {
                        detectTapGestures { pos ->
                            val nx = (pos.x / size.width).coerceIn(0.02f, 0.98f)
                            val ny = (pos.y / size.height).coerceIn(0.02f, 0.98f)
                            when (activeTool) {
                                PlanTool.TEXT -> {
                                    val txt = calloutText.trim().ifBlank { "HOLD HERE" }
                                    pushUndoSnapshot()
                                    annotations.add(
                                        PlanAnnotation(
                                            type = "TEXT",
                                            x1 = nx, y1 = ny,
                                            colorHex = selectedColorHex,
                                            text = txt.take(28),
                                            textSize = calloutSize
                                        )
                                    )
                                    calloutText = ""
                                }
                                PlanTool.MARKER -> {
                                    val preset = RotationPresets.findMarker(selectedMarkerKey)
                                    pushUndoSnapshot()
                                    annotations.add(
                                        PlanAnnotation(
                                            type = "MARKER",
                                            x1 = nx, y1 = ny,
                                            colorHex = selectedColorHex,
                                            markerKey = preset.key,
                                            markerScale = markerScale,
                                            text = markerCustomLabel.trim().take(18)
                                        )
                                    )
                                }
                                PlanTool.ERASER -> {
                                    val hitIdx = annotations.indexOfLast { it.hitTest(nx, ny, 0.06f / zoom.coerceAtLeast(1f)) }
                                    if (hitIdx >= 0) {
                                        pushUndoSnapshot()
                                        annotations.removeAt(hitIdx)
                                    }
                                }
                                PlanTool.SELECT -> {
                                    val hit = annotations.lastOrNull { it.hitTest(nx, ny, 0.06f / zoom.coerceAtLeast(1f)) }
                                    selectedId = hit?.id
                                }
                                else -> Unit
                            }
                        }
                    }
                    .pointerInput(activeTool, selectedColorHex, strokeWidth, zonePhase) {
                        if (activeTool in setOf(PlanTool.LINE, PlanTool.ARROW, PlanTool.CIRCLE, PlanTool.ZONE, PlanTool.RECTANGLE, PlanTool.SELECT)) {
                            var startNorm = Offset.Zero
                            var lastNorm = Offset.Zero
                            var draggingItemIdx = -1
                            var pushedSnapshotForMove = false

                            detectDragGestures(
                                onDragStart = { start ->
                                    val nx = (start.x / size.width).coerceIn(0f, 1f)
                                    val ny = (start.y / size.height).coerceIn(0f, 1f)
                                    startNorm = Offset(nx, ny)
                                    lastNorm = startNorm
                                    pushedSnapshotForMove = false

                                    if (activeTool == PlanTool.SELECT) {
                                        draggingItemIdx = annotations.indexOfLast {
                                            it.hitTest(nx, ny, 0.065f / zoom.coerceAtLeast(1f))
                                        }
                                        selectedId = if (draggingItemIdx >= 0) annotations[draggingItemIdx].id else null
                                    } else {
                                        draftAnnotation = PlanAnnotation(
                                            type = activeTool.id,
                                            x1 = nx, y1 = ny,
                                            x2 = nx, y2 = ny,
                                            colorHex = selectedColorHex,
                                            strokeWidth = strokeWidth,
                                            zonePhase = zonePhase
                                        )
                                    }
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val nx = (change.position.x / size.width).coerceIn(0f, 1f)
                                    val ny = (change.position.y / size.height).coerceIn(0f, 1f)
                                    if (activeTool == PlanTool.SELECT) {
                                        if (draggingItemIdx in annotations.indices) {
                                            if (!pushedSnapshotForMove) {
                                                pushUndoSnapshot()
                                                pushedSnapshotForMove = true
                                            }
                                            val dx = nx - lastNorm.x
                                            val dy = ny - lastNorm.y
                                            annotations[draggingItemIdx] = annotations[draggingItemIdx].movedBy(dx, dy)
                                            lastNorm = Offset(nx, ny)
                                        } else if (zoom > 1.01f) {
                                            val maxPan = (size.width * (zoom - 1f)) * 0.52f
                                            val dxPx = (nx - lastNorm.x) * size.width * zoom
                                            val dyPx = (ny - lastNorm.y) * size.height * zoom
                                            panOffset = Offset(
                                                (panOffset.x + dxPx).coerceIn(-maxPan, maxPan),
                                                (panOffset.y + dyPx).coerceIn(-maxPan, maxPan)
                                            )
                                        }
                                    } else {
                                        draftAnnotation = draftAnnotation?.copy(x2 = nx, y2 = ny)
                                    }
                                },
                                onDragEnd = {
                                    draggingItemIdx = -1
                                    val d = draftAnnotation
                                    if (d != null) {
                                        val dist = hypot(d.x2 - d.x1, d.y2 - d.y1)
                                        if (dist >= 0.02f) {
                                            pushUndoSnapshot()
                                            annotations.add(d)
                                        }
                                        draftAnnotation = null
                                    }
                                },
                                onDragCancel = {
                                    draggingItemIdx = -1
                                    draftAnnotation = null
                                }
                            )
                        }
                    }
            ) {
                Image(
                    painter = painterResource(map.drawableRes),
                    contentDescription = map.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (showGrid) drawTacticalGrid()

                    val zones = annotations.filter { it.type == "ZONE" }
                    if (shadeOutsideZones && zones.isNotEmpty()) {
                        drawSafeZoneOuterShade(zones)
                    }

                    annotations.forEach { a ->
                        drawPlanAnnotation(a, isSelected = (a.id == selectedId))
                    }
                    draftAnnotation?.let { drawPlanAnnotation(it, isSelected = false) }
                }
            }

            // Floating Map Top Toolbar (matches Video 00:25)
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xD9071320))
                    .border(1.dp, EdBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniMapIconBtn(Icons.Rounded.ZoomIn, "Zoom In") {
                    zoom = (zoom + 0.35f).coerceAtMost(5f)
                }
                MiniMapIconBtn(Icons.Rounded.ZoomOut, "Zoom Out") {
                    val next = (zoom - 0.35f).coerceAtLeast(1f)
                    zoom = next
                    if (next <= 1.01f) panOffset = Offset.Zero
                }
                MiniMapIconBtn(Icons.Rounded.CenterFocusStrong, "Reset View") {
                    zoom = 1f
                    panOffset = Offset.Zero
                }
                MiniMapIconBtn(Icons.AutoMirrored.Rounded.Undo, "Undo", enabled = undoStack.isNotEmpty()) {
                    if (undoStack.isNotEmpty()) {
                        redoStack.add(annotations.toList())
                        val prev = undoStack.removeAt(undoStack.lastIndex)
                        annotations.clear()
                        annotations.addAll(prev)
                        saveDirty = true
                    }
                }
                MiniMapIconBtn(Icons.AutoMirrored.Rounded.Redo, "Redo", enabled = redoStack.isNotEmpty()) {
                    if (redoStack.isNotEmpty()) {
                        undoStack.add(annotations.toList())
                        val next = redoStack.removeAt(redoStack.lastIndex)
                        annotations.clear()
                        annotations.addAll(next)
                        saveDirty = true
                    }
                }
            }

            // Top-right quick utility pills (Grid + Share PNG)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xD9071320))
                    .border(1.dp, EdBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniMapIconBtn(
                    icon = Icons.Rounded.GridOn,
                    desc = "Toggle Grid",
                    tint = if (showGrid) EdCyanBright else EdMuted
                ) { showGrid = !showGrid }
                MiniMapIconBtn(
                    icon = Icons.Rounded.Share,
                    desc = "Export & Share PNG",
                    tint = if (isExporting) EdMuted else EdCyanBright,
                    enabled = !isExporting
                ) {
                    isExporting = true
                    scope.launch {
                        val res = RotationPlanExporter.exportAndSharePng(
                            context = context,
                            map = map,
                            title = title,
                            annotations = annotations.toList(),
                            showGrid = showGrid,
                            shadeOutsideZones = shadeOutsideZones
                        )
                        isExporting = false
                        res.onFailure { err ->
                            onToast(err.message ?: "Failed to export image.")
                        }
                    }
                }
            }

            // Bottom-left active mode pill
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xD9071320),
                border = BorderStroke(1.dp, EdCyan.copy(alpha = 0.45f)),
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
            ) {
                Text(
                    text = activeTool.id,
                    fontFamily = DisplayFontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = EdCyanBright,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Bottom-right Zoom % indicator
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xD9071320),
                border = BorderStroke(1.dp, EdBorder),
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
            ) {
                Text(
                    text = "${(zoom * 100).toInt()}%",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }

            // Quick Delete pill for selected annotation in SELECT mode
            if (activeTool == PlanTool.SELECT && selectedId != null) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xEE3A0B16),
                    border = BorderStroke(1.dp, Color(0xFFFF4D6D)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            val idx = annotations.indexOfFirst { it.id == selectedId }
                            if (idx >= 0) {
                                pushUndoSnapshot()
                                annotations.removeAt(idx)
                            }
                            selectedId = null
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = Color(0xFFFF6B81), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Remove Selected", color = Color(0xFFFFCCD5), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Scrollable Tactical Controls Panel (matches Video bottom panel)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 9-Tool Grid (2 rows of 5 / 4)
            val toolPairs = listOf(
                listOf(
                    PlanTool.SELECT to Icons.Rounded.NearMe,
                    PlanTool.LINE to Icons.Rounded.Remove,
                    PlanTool.ARROW to Icons.Rounded.NorthEast,
                    PlanTool.CIRCLE to Icons.Rounded.Circle,
                    PlanTool.ZONE to Icons.Rounded.RadioButtonChecked
                ),
                listOf(
                    PlanTool.RECTANGLE to Icons.Rounded.CropSquare,
                    PlanTool.TEXT to Icons.Rounded.TextFields,
                    PlanTool.MARKER to Icons.Rounded.Place,
                    PlanTool.ERASER to Icons.Rounded.AutoFixNormal
                )
            )
            toolPairs.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { (tool, icon) ->
                        val active = activeTool == tool
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) EdCyan else EdSurface,
                            border = BorderStroke(1.dp, if (active) EdCyanBright else EdBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    activeTool = tool
                                    if (tool != PlanTool.SELECT) selectedId = null
                                }
                                .testTag("rotation_tool_${tool.id.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tool.label,
                                    tint = if (active) Color(0xFF04111C) else Color(0xFFD5E6FA),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    if (row.size == 4) Spacer(Modifier.weight(1f))
                }
            }

            // Color Palette Row
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "COLOR",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = EdMuted,
                    letterSpacing = 0.8.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    RotationPresets.paletteColors.forEach { hex ->
                        val selected = hex == selectedColorHex
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = hex }
                        )
                    }
                }
            }

            // Context-sensitive tool settings
            when (activeTool) {
                PlanTool.LINE, PlanTool.ARROW, PlanTool.CIRCLE, PlanTool.RECTANGLE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("THICKNESS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EdMuted)
                        Spacer(Modifier.weight(1f))
                        Text("${strokeWidth.toInt()}PX", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = EdCyanBright)
                    }
                    Slider(
                        value = strokeWidth,
                        onValueChange = { strokeWidth = it },
                        valueRange = 2f..10f,
                        colors = SliderDefaults.colors(
                            thumbColor = EdCyanBright,
                            activeTrackColor = EdCyan
                        )
                    )
                }
                PlanTool.ZONE -> {
                    Text("SAFE ZONE PHASE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EdMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..6).forEach { ph ->
                            val selected = ph == zonePhase
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = if (selected) EdCyan else EdSurface,
                                border = BorderStroke(1.dp, if (selected) EdCyanBright else EdBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable { zonePhase = ph }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "Z$ph",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (selected) Color(0xFF04111C) else Color.White,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { shadeOutsideZones = !shadeOutsideZones }
                            .padding(vertical = 2.dp)
                    ) {
                        Checkbox(
                            checked = shadeOutsideZones,
                            onCheckedChange = { shadeOutsideZones = it },
                            colors = CheckboxDefaults.colors(checkedColor = EdCyan, checkmarkColor = Color.Black)
                        )
                        Text(
                            text = "Shade outside (danger)",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                PlanTool.TEXT -> {
                    OutlinedTextField(
                        value = calloutText,
                        onValueChange = { calloutText = it.take(28) },
                        label = { Text("Enter a map callout") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EdCyan,
                            unfocusedBorderColor = EdBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = EdCyanBright,
                            unfocusedLabelColor = EdMuted
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("SIZE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EdMuted)
                        Spacer(Modifier.weight(1f))
                        Text("${calloutSize.toInt()}PX", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = EdCyanBright)
                    }
                    Slider(
                        value = calloutSize,
                        onValueChange = { calloutSize = it },
                        valueRange = 12f..28f,
                        colors = SliderDefaults.colors(thumbColor = EdCyanBright, activeTrackColor = EdCyan)
                    )
                }
                PlanTool.MARKER -> {
                    Text("MARKER CATEGORY", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EdMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MarkerCategory.entries.forEach { cat ->
                            val selected = markerCategory == cat
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = if (selected) EdCyan.copy(alpha = 0.22f) else EdSurface,
                                border = BorderStroke(1.dp, if (selected) EdCyanBright else EdBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable {
                                        markerCategory = cat
                                        val first = RotationPresets.markers.first { it.category == cat }
                                        selectedMarkerKey = first.key
                                        selectedColorHex = first.defaultColorHex
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = cat.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) EdCyanBright else EdMuted
                                    )
                                }
                            }
                        }
                    }

                    val catMarkers = RotationPresets.markers.filter { it.category == markerCategory }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        catMarkers.forEach { m ->
                            val active = m.key == selectedMarkerKey
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) EdCyan else EdSurface,
                                border = BorderStroke(1.dp, if (active) EdCyanBright else EdBorder),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedMarkerKey = m.key
                                        selectedColorHex = m.defaultColorHex
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = m.shortBadge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (active) Color(0xFF04111C) else Color(m.defaultColorHex),
                                        fontSize = 12.sp
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = m.label,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color(0xFF04111C) else Color.White,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0.8f to "Small", 1.0f to "Med", 1.3f to "Large").forEach { (sc, lbl) ->
                            val active = kotlin.math.abs(markerScale - sc) < 0.05f
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = if (active) EdCyan else EdSurface,
                                border = BorderStroke(1.dp, if (active) EdCyanBright else EdBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable { markerScale = sc }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = lbl,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (active) Color(0xFF04111C) else Color.White
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = markerCustomLabel,
                        onValueChange = { markerCustomLabel = it.take(18) },
                        label = { Text("Custom marker label (optional)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EdCyan,
                            unfocusedBorderColor = EdBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = EdCyanBright,
                            unfocusedLabelColor = EdMuted
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                else -> Unit
            }

            // Helpful mode tip card (matches Video bottom tip)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EdSurface,
                border = BorderStroke(1.dp, EdBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "${activeTool.label.uppercase()} MODE",
                        fontFamily = DisplayFontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EdCyanBright,
                        letterSpacing = 0.7.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = activeTool.hint,
                        fontSize = 11.5.sp,
                        color = EdMuted,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Fixed Bottom Action Bar (Clear | Save | Exit)
        Surface(color = Color(0xFF081421), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { if (annotations.isNotEmpty()) showClearDialog = true },
                    border = BorderStroke(1.dp, Color(0xFFFF4D6D).copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF6B81)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("rotation_clear_btn")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Clear", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        saveDirty = false
                        onSavePlan(title, annotations.toList(), false)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EdCyan,
                        contentColor = Color(0xFF03101B)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.2f).height(48.dp).testTag("rotation_save_btn")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Save", fontFamily = DisplayFontFamily, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }

                OutlinedButton(
                    onClick = {
                        if (saveDirty) onSavePlan(title, annotations.toList(), true)
                        onBack()
                    },
                    border = BorderStroke(1.dp, EdBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(0.9f).height(48.dp).testTag("rotation_exit_btn")
                ) {
                    Text("Exit", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showRenameDialog) {
        var draftTitle by remember { mutableStateOf(title) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Rotation Plan") },
            text = {
                OutlinedTextField(
                    value = draftTitle,
                    onValueChange = { draftTitle = it.take(60) },
                    label = { Text("Plan Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val clean = draftTitle.trim()
                    if (clean.isNotEmpty()) {
                        title = clean
                        onSavePlan(clean, annotations.toList(), true)
                    }
                    showRenameDialog = false
                }) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear all drawings?") },
            text = { Text("This removes every line, arrow, zone, text, and marker on this board. You can still Undo right after.") },
            confirmButton = {
                Button(
                    onClick = {
                        pushUndoSnapshot()
                        annotations.clear()
                        selectedId = null
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4D6D))
                ) { Text("Clear All", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MiniMapIconBtn(
    icon: ImageVector,
    desc: String,
    tint: Color = Color.White,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = if (enabled) tint else tint.copy(alpha = 0.35f),
            modifier = Modifier.size(18.dp)
        )
    }
}

private fun DrawScope.drawTacticalGrid() {
    val gridColor = Color(0x4000D1FF)
    val stepX = size.width / 8f
    val stepY = size.height / 8f
    for (i in 1..7) {
        drawLine(gridColor, Offset(stepX * i, 0f), Offset(stepX * i, size.height), strokeWidth = 1f)
        drawLine(gridColor, Offset(0f, stepY * i), Offset(size.width, stepY * i), strokeWidth = 1f)
    }
}

private fun DrawScope.drawSafeZoneOuterShade(zones: List<PlanAnnotation>) {
    // Soft translucent vignette overlay showing outside zone danger without blocking map view
    val largest = zones.maxByOrNull { hypot(it.x2 - it.x1, it.y2 - it.y1) } ?: return
    val cx = largest.x1 * size.width
    val cy = largest.y1 * size.height
    val r = max(14f, hypot(largest.x2 - largest.x1, largest.y2 - largest.y1) * size.width)
    val outerPath = Path().apply {
        fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
        addRect(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
        addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
    }
    drawPath(outerPath, color = Color(0x7A04101C))
}

private fun DrawScope.drawPlanAnnotation(a: PlanAnnotation, isSelected: Boolean) {
    val w = size.width
    val h = size.height
    val x1 = a.x1 * w
    val y1 = a.y1 * h
    val x2 = a.x2 * w
    val y2 = a.y2 * h
    val color = a.composeColor
    val sw = a.strokeWidth * density * 0.85f

    if (isSelected) {
        drawCircle(
            color = Color.White.copy(alpha = 0.25f),
            radius = 22f * density,
            center = Offset(x1, y1),
            style = Stroke(width = 2f * density)
        )
    }

    when (a.type) {
        "LINE" -> {
            drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = sw, cap = StrokeCap.Round)
        }
        "ARROW" -> {
            drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = sw, cap = StrokeCap.Round)
            val angle = atan2(y2 - y1, x2 - x1)
            val headLen = max(14f * density, sw * 4.2f)
            val path = Path().apply {
                moveTo(x2, y2)
                lineTo(x2 - headLen * cos(angle - 0.5f), y2 - headLen * sin(angle - 0.5f))
                lineTo(x2 - headLen * cos(angle + 0.5f), y2 - headLen * sin(angle + 0.5f))
                close()
            }
            drawPath(path, color = color)
        }
        "CIRCLE" -> {
            val r = max(6f, hypot(x2 - x1, y2 - y1))
            drawCircle(color = color, radius = r, center = Offset(x1, y1), style = Stroke(width = sw))
        }
        "ZONE" -> {
            val r = max(12f, hypot(x2 - x1, y2 - y1))
            drawCircle(
                color = color,
                radius = r,
                center = Offset(x1, y1),
                style = Stroke(
                    width = sw,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f * density, 8f * density))
                )
            )
            // Z1..Z6 Phase Badge
            val badgeW = 28f * density
            val badgeH = 18f * density
            val bx = (x1 + r * 0.7f).coerceIn(badgeW, w - badgeW)
            val by = (y1 - r * 0.7f).coerceIn(badgeH, h - badgeH)
            drawRoundRect(
                color = color,
                topLeft = Offset(bx - badgeW / 2, by - badgeH / 2),
                size = Size(badgeW, badgeH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f * density, 6f * density)
            )
            drawContext.canvas.nativeCanvas.drawText(
                "Z${a.zonePhase}",
                bx,
                by + 4.5f * density,
                android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = android.graphics.Color.parseColor("#04101C")
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 11f * density
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }
            )
        }
        "RECTANGLE" -> {
            val left = min(x1, x2)
            val top = min(y1, y2)
            val rectW = max(2f, kotlin.math.abs(x2 - x1))
            val rectH = max(2f, kotlin.math.abs(y2 - y1))
            drawRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(rectW, rectH),
                style = Stroke(width = sw, join = StrokeJoin.Round)
            )
        }
        "TEXT" -> {
            val msg = a.text.ifBlank { return }
            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                this.color = a.colorHex.toInt()
                textAlign = android.graphics.Paint.Align.CENTER
                textSize = a.textSize * density * 0.72f
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }
            val tw = paint.measureText(msg) + 14f * density
            val th = paint.textSize + 10f * density
            drawRoundRect(
                color = Color(0xCC06101C),
                topLeft = Offset(x1 - tw / 2, y1 - th / 2),
                size = Size(tw, th),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f * density, 6f * density)
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(x1 - tw / 2, y1 - th / 2),
                size = Size(tw, th),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f * density, 6f * density),
                style = Stroke(width = 1.3f * density)
            )
            drawContext.canvas.nativeCanvas.drawText(msg, x1, y1 + paint.textSize * 0.34f, paint)
        }
        "MARKER" -> {
            val preset = RotationPresets.findMarker(a.markerKey)
            val r = 13f * density * a.markerScale
            drawCircle(color = Color(0xFF061322), radius = r + 2.4f * density, center = Offset(x1, y1))
            drawCircle(color = color, radius = r, center = Offset(x1, y1))
            val isLight = a.colorHex == 0xFFFFFFFF || a.colorHex == 0xFFFACC15
            drawContext.canvas.nativeCanvas.drawText(
                preset.shortBadge,
                x1,
                y1 + r * 0.34f,
                android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = if (isLight) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = if (preset.shortBadge.length > 1) r * 0.72f else r * 0.92f
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }
            )
            val lbl = a.text.ifBlank { preset.label }
            val lblPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                this.color = android.graphics.Color.WHITE
                textAlign = android.graphics.Paint.Align.CENTER
                textSize = 9.5f * density
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }
            val lw = lblPaint.measureText(lbl) + 10f * density
            drawRoundRect(
                color = Color(0xCC06101C),
                topLeft = Offset(x1 - lw / 2, y1 + r + 3f * density),
                size = Size(lw, 14f * density),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f * density, 4f * density)
            )
            drawContext.canvas.nativeCanvas.drawText(lbl, x1, y1 + r + 13f * density, lblPaint)
        }
    }
}
