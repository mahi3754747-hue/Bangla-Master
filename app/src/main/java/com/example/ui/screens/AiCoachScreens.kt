package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AiChatBubble
import com.example.ui.AiCoachPersona
import com.example.ui.AiCoachViewModel
import com.example.ui.AiGenState
import com.example.ui.components.primeShimmerSweep
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import com.example.util.RulesTtsSpeaker
import kotlinx.coroutines.delay

private fun iconForPersona(persona: AiCoachPersona): ImageVector = when (persona) {
    AiCoachPersona.HEADSHOT_GUIDE -> Icons.Rounded.TrackChanges
    AiCoachPersona.MAP_STRATEGY -> Icons.Rounded.Map
    AiCoachPersona.LAG_FIX -> Icons.Rounded.Speed
    AiCoachPersona.LOADOUT -> Icons.Rounded.MilitaryTech
    AiCoachPersona.RULES_SUPPORT -> Icons.Rounded.SupportAgent
    AiCoachPersona.CONTENT_SCRIPT -> Icons.Rounded.VideoLibrary
}

@Composable
fun AiHubScreen(
    onSelectPersona: (AiCoachPersona) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("ai_hub_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "6 Specialized AI Coaches",
                        fontFamily = DisplayFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "রিয়েল Gemini AI দ্বারা পরিচালিত হেডশট, ল্যাগ ফিক্স ও গাইড",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.linearGradient(listOf(BrandBlue, BrandViolet)))
                            .primeShimmerSweep(durationMillis = 2700, shimmerAlpha = 0.30f, cornerRadius = 20.dp)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "আপনার ব্যক্তিগত ইস্পোর্টস AI টিম",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "যেকোনো একটি AI বেছে নিয়ে বাংলায় বা ইংরেজিতে সরাসরি প্রশ্ন করুন!",
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            items(AiCoachPersona.entries.toList()) { persona ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectPersona(persona) }
                        .testTag("ai_persona_${persona.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(persona.accentHex.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                iconForPersona(persona),
                                contentDescription = null,
                                tint = persona.accentHex,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = persona.titleBn,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = persona.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = persona.accentHex
                            )
                            Text(
                                text = persona.subtitle,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = persona.accentHex
                        ) {
                            Text(
                                text = "CHAT",
                                fontFamily = DisplayFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiChatScreen(
    persona: AiCoachPersona,
    aiViewModel: AiCoachViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    LaunchedEffect(persona) {
        aiViewModel.selectPersona(persona)
        aiViewModel.warmUpAppCheck()
    }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var speakingBubbleId by remember { mutableStateOf<String?>(null) }
    var loadingBubbleId by remember { mutableStateOf<String?>(null) }
    val ttsSpeaker = remember(context) {
        RulesTtsSpeaker(
            context = context,
            onSpeakingChanged = { speaking -> if (!speaking) speakingBubbleId = null },
            onLoadingChanged = { loading -> if (!loading) loadingBubbleId = null }
        )
    }
    DisposableEffect(ttsSpeaker) { onDispose { ttsSpeaker.shutdown() } }

    val allMessages by aiViewModel.messagesByPersona.collectAsStateWithLifecycle()
    val genState by aiViewModel.genState.collectAsStateWithLifecycle()
    val messages = allMessages[persona.id].orEmpty()
    val isBusy = genState is AiGenState.Loading || genState is AiGenState.Streaming
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Smooth animate only on new completed message counts; avoid cancelling scroll animations every token.
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }
    LaunchedEffect(genState is AiGenState.Loading, genState is AiGenState.Streaming) {
        if (genState is AiGenState.Loading || genState is AiGenState.Streaming) {
            val target = (messages.size).coerceAtLeast(0)
            listState.scrollToItem(target)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Header
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("ai_chat_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(persona.accentHex.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(iconForPersona(persona), contentDescription = null, tint = persona.accentHex)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = persona.titleBn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Bangla Master AI • বাংলা/English",
                        fontSize = 11.sp,
                        color = persona.accentHex,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(onClick = {
                    ttsSpeaker.stop()
                    aiViewModel.clearChat(persona)
                }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear Chat")
                }
            }
        }

        // Messages
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = persona.accentHex.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "হ্যালো! আমি আপনার ${persona.titleBn}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = persona.subtitle + " — নিচের যেকোনো প্রশ্ন ট্যাপ করুন অথবা নিজে লিখুন।",
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { bubble ->
                AiChatMessageRow(
                    bubble = bubble,
                    accent = persona.accentHex,
                    isSpeaking = speakingBubbleId == bubble.id,
                    isLoadingAudio = loadingBubbleId == bubble.id,
                    onCopy = {
                        clipboard.setText(AnnotatedString(cleanAiMarkdown(bubble.text)))
                        android.widget.Toast.makeText(context, "কপি হয়েছে!", android.widget.Toast.LENGTH_SHORT).show()
                    },
                    onSpeakToggle = {
                        if (speakingBubbleId == bubble.id || loadingBubbleId == bubble.id) {
                            ttsSpeaker.stop()
                            speakingBubbleId = null
                            loadingBubbleId = null
                        } else {
                            speakingBubbleId = bubble.id
                            loadingBubbleId = bubble.id
                            ttsSpeaker.speak(cleanAiMarkdown(bubble.text))
                        }
                    }
                )
            }

            when (val st = genState) {
                is AiGenState.Loading -> item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(6.dp)) {
                        CircularProgressIndicator(
                            color = persona.accentHex,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(st.statusText, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                is AiGenState.Streaming -> item {
                    AiChatMessageRow(
                        bubble = AiChatBubble("streaming", false, st.text + " ▌"),
                        accent = persona.accentHex,
                        showActions = false
                    )
                }
                is AiGenState.Error -> item {
                    var remaining by remember(st) { mutableIntStateOf(st.retryAfterSec.coerceAtLeast(0)) }
                    LaunchedEffect(st) {
                        while (remaining > 0) {
                            delay(1000L)
                            remaining--
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = st.message,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.5.sp
                            )
                            val canRetry = !st.isRateLimited || remaining <= 0
                            Button(
                                onClick = { aiViewModel.retryLastPrompt() },
                                enabled = canRetry,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = persona.accentHex),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("ai_retry_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (canRetry) "আবার চেষ্টা করুন" else "অপেক্ষা করুন (${remaining}s)",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                AiGenState.Idle -> Unit
            }
        }

        // Quick Prompt Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            persona.quickPrompts.forEach { qp ->
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = if (isBusy) 0.55f else 1f),
                    modifier = Modifier
                        .border(
                            1.dp,
                            persona.accentHex.copy(alpha = if (isBusy) 0.25f else 0.5f),
                            RoundedCornerShape(999.dp)
                        )
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(enabled = !isBusy) { aiViewModel.sendPrompt(qp) }
                ) {
                    Text(
                        text = qp,
                        fontSize = 11.5.sp,
                        color = persona.accentHex.copy(alpha = if (isBusy) 0.45f else 1f),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Input Composer
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("প্রশ্ন লিখুন...") },
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )
                Spacer(Modifier.width(8.dp))
                val canSend = inputText.isNotBlank() && !isBusy
                if (isBusy) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error)
                            .clickable { aiViewModel.cancelGeneration() }
                            .testTag("ai_chat_stop"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.StopCircle,
                            contentDescription = "উত্তর বন্ধ করুন",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (canSend) persona.accentHex else MaterialTheme.colorScheme.outline)
                            .clickable(enabled = canSend) {
                                val toSend = inputText
                                inputText = ""
                                aiViewModel.sendPrompt(toSend)
                            }
                            .testTag("ai_chat_send"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun cleanAiMarkdown(raw: String): String {
    return raw
        .replace(Regex("(?m)^#{1,6}\\s+"), "")
        .replace("**", "")
        .replace("__", "")
        .replace("`", "")
        .trim()
}

@Composable
private fun AiChatMessageRow(
    bubble: AiChatBubble,
    accent: Color,
    isSpeaking: Boolean = false,
    isLoadingAudio: Boolean = false,
    showActions: Boolean = !bubble.isUser,
    onCopy: () -> Unit = {},
    onSpeakToggle: () -> Unit = {}
) {
    val displayText = remember(bubble.text, bubble.isUser) {
        if (bubble.isUser) bubble.text else cleanAiMarkdown(bubble.text)
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (bubble.isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (bubble.isUser) 18.dp else 4.dp,
                bottomEnd = if (bubble.isUser) 4.dp else 18.dp
            ),
            color = if (bubble.isUser) accent else MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            modifier = Modifier
                .widthIn(max = 310.dp)
                .border(
                    width = if (bubble.isUser) 0.dp else 1.dp,
                    color = if (bubble.isUser) Color.Transparent else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(18.dp)
                )
        ) {
            Text(
                text = displayText,
                color = if (bubble.isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
        if (showActions && !bubble.isUser) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(start = 2.dp, top = 2.dp)
            ) {
                IconButton(
                    onClick = onSpeakToggle,
                    modifier = Modifier.size(48.dp)
                ) {
                    if (isLoadingAudio) {
                        CircularProgressIndicator(
                            color = accent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.StopCircle else Icons.Rounded.VolumeUp,
                            contentDescription = if (isSpeaking) "পড়া বন্ধ করুন" else "বাংলায় শুনুন",
                            tint = if (isSpeaking) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "কপি করুন",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
