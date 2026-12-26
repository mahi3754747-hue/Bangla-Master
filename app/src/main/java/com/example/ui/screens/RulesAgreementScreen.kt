package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppRuleItem
import com.example.data.RulesConfig
import com.example.ui.components.AnimatedRevealText
import com.example.ui.components.AnimatedTypingCaption
import com.example.ui.components.animatedTypingGlow
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.DisplayFontFamily
import com.example.util.RulesTtsSpeaker

/**
 * First-launch mandatory App Rules Signature Agreement Gate.
 * Users read OR listen (top-right TTS speaker) to dynamic Admin-controlled rules,
 * sign via live touch canvas or typed name, and agree to unlock the app.
 */
@Composable
fun RulesAgreementScreen(
    defaultName: String,
    isBusy: Boolean,
    rulesList: List<AppRuleItem> = RulesConfig.defaultAppRules(),
    rulesVersion: Long = 1L,
    isViewOnly: Boolean = false,
    onBack: (() -> Unit)? = null,
    onAccept: (signatureText: String) -> Unit
) {
    if (isViewOnly && onBack != null) {
        androidx.activity.compose.BackHandler(onBack = onBack)
    }
    val context = LocalContext.current
    val rules = remember(rulesList) {
        val active = rulesList.filter { it.title.isNotBlank() || it.body.isNotBlank() }
        if (active.isEmpty()) RulesConfig.defaultAppRules() else active
    }
    val latestRules by androidx.compose.runtime.rememberUpdatedState(rules)
    var isSpeaking by remember { mutableStateOf(false) }
    var isLoadingTts by remember { mutableStateOf(false) }
    val ttsSpeaker = remember(context) {
        RulesTtsSpeaker(
            context = context,
            onSpeakingChanged = { speaking -> isSpeaking = speaking },
            onLoadingChanged = { loading -> isLoadingTts = loading }
        )
    }
    DisposableEffect(ttsSpeaker) {
        onDispose { ttsSpeaker.shutdown() }
    }

    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var typedName by remember(defaultName) { mutableStateOf(defaultName) }
    var agreedChecked by remember { mutableStateOf(false) }

    val hasSignature = strokes.isNotEmpty() || typedName.trim().length >= 2

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            // Header Card with official BM logo
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bm_official_logo),
                        contentDescription = "Bangla Master Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .border(2.dp, BrandBlue, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Gavel,
                                contentDescription = null,
                                tint = BrandBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "অ্যাপের নিয়মাবলী (v$rulesVersion)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "বাংলায় শুনতে ডানপাশের স্পিকার আইকনে চাপুন",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            if (isSpeaking || isLoadingTts) {
                                ttsSpeaker.stop()
                                isSpeaking = false
                                isLoadingTts = false
                            } else {
                                isSpeaking = true
                                ttsSpeaker.speakRules(latestRules)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isSpeaking || isLoadingTts) BrandTeal.copy(alpha = 0.16f) else BrandBlue.copy(alpha = 0.12f))
                            .testTag("rules_tts_speaker_button")
                    ) {
                        if (isLoadingTts) {
                            CircularProgressIndicator(
                                color = BrandTeal,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.StopCircle else Icons.Rounded.VolumeUp,
                                contentDescription = if (isSpeaking) "নিয়ম পড়া বন্ধ করুন" else "নিয়মাবলী বাংলায় পড়ে শোনান",
                                tint = if (isSpeaking) BrandTeal else BrandBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Rules List
            rules.forEach { item ->
                val title = item.title
                val body = item.body
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(BrandBlue.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = BrandBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = body,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (isViewOnly && onBack != null) {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("rules_view_close_btn")
                ) {
                    Text("ফিরে যান", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(Modifier.height(18.dp))
                return@Column
            }

            // Digital Signature Pad
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Draw,
                                contentDescription = null,
                                tint = BrandTeal,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "আপনার স্বাক্ষর দিন (Signature Pad)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        TextButton(
                            onClick = {
                                strokes.clear()
                                currentStroke = emptyList()
                            },
                            modifier = Modifier.testTag("clear_signature_button")
                        ) {
                            Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("মুছুন")
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(
                                width = 1.5.dp,
                                color = if (strokes.isNotEmpty()) BrandTeal else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        currentStroke = listOf(offset)
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        currentStroke = currentStroke + change.position
                                    },
                                    onDragEnd = {
                                        if (currentStroke.size > 1) {
                                            strokes.add(currentStroke)
                                        }
                                        currentStroke = emptyList()
                                    }
                                )
                            }
                    ) {
                        if (strokes.isEmpty() && currentStroke.isEmpty()) {
                            Text(
                                text = "এখানে আঙুল দিয়ে স্বাক্ষর আঁকুন",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8),
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val drawStroke: (List<Offset>) -> Unit = { pts ->
                                if (pts.size > 1) {
                                    val path = Path().apply {
                                        moveTo(pts.first().x, pts.first().y)
                                        for (i in 1 until pts.size) {
                                            lineTo(pts[i].x, pts[i].y)
                                        }
                                    }
                                    drawPath(
                                        path = path,
                                        color = Color(0xFF0F172A),
                                        style = Stroke(
                                            width = 5f,
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                }
                            }
                            strokes.forEach(drawStroke)
                            drawStroke(currentStroke)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = typedName,
                        onValueChange = { typedName = it },
                        label = { Text("পূর্ণ নাম (Digital Signature Name)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animatedTypingGlow(
                                text = typedName,
                                accentColor = BrandBlue,
                                secondaryColor = BrandTeal,
                                cornerRadius = 14.dp
                            )
                            .testTag("signature_name_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    AnimatedTypingCaption(
                        text = typedName,
                        label = "স্বাক্ষর",
                        accentColor = BrandTeal
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = agreedChecked,
                    onCheckedChange = { agreedChecked = it },
                    modifier = Modifier.testTag("rules_agree_checkbox")
                )
                Text(
                    text = "আমি Bangla Master-এর সব নিয়ম পড়েছি এবং মেনে নিতে সম্মত আছি।",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    val sig = typedName.trim().ifBlank { "Signed Digitally" }
                    onAccept(sig)
                },
                enabled = agreedChecked && hasSignature && !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("accept_rules_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "স্বাক্ষর জমা দিন ও শুরু করুন",
                        fontFamily = DisplayFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
