package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.MediaStorageRepository
import com.example.data.SupportMessage
import com.example.ui.components.ModeImage
import com.example.ui.components.animatedTypingGlow
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.SupportFabBrush
import com.example.util.VoiceMessageController
import kotlinx.coroutines.launch

/**
 * Real-time in-app Support Chat synced live with the Admin Panel Support Inbox.
 * Supports text, direct Photo Picker images, Videos, and recorded Voice Messages.
 */
@Composable
fun SupportChatScreen(
    messages: List<SupportMessage>,
    onSendMessage: (String) -> Unit,
    onSendMedia: (mediaType: String, mediaUrl: String, caption: String, durationSec: Long) -> Unit = { _, _, _, _ -> },
    onToast: (String) -> Unit = {},
    onOpenAiSupport: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var draft by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var playingUrl by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val voiceController = remember(context) { VoiceMessageController(context) }
    DisposableEffect(voiceController) {
        onDispose { voiceController.release() }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isUploading = true
                MediaStorageRepository.uploadImage(context, uri, folder = "support/photos")
                    .onSuccess { url -> onSendMedia("PHOTO", url, "📷 ছবি", 0L) }
                    .onFailure { err -> onToast(err.message ?: "ছবি আপলোড হয়নি") }
                isUploading = false
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isUploading = true
                MediaStorageRepository.uploadVideo(context, uri, folder = "support/videos")
                    .onSuccess { url -> onSendMedia("VIDEO", url, "🎥 ভিডিও", 0L) }
                    .onFailure { err -> onToast(err.message ?: "ভিডিও আপলোড হয়নি") }
                isUploading = false
            }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val started = voiceController.startRecording() != null
            isRecording = started
            if (!started) onToast("রেকর্ডিং শুরু করা যায়নি")
        } else {
            onToast("ভয়েস মেসেজ পাঠাতে মাইক্রোফোন অনুমতি দিন")
        }
    }

    val quickTopics = listOf(
        "ডিপোজিট পেন্ডিং আছে",
        "উইথড্র আপডেট চাই",
        "Room ID পাচ্ছি না",
        "V-Badge / Pro Badge আবেদন"
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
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
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("support_chat_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SupportFabBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.HeadsetMic, contentDescription = null, tint = Color.White)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bangla Master Live Support", fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                    Text(
                        text = if (isUploading) "মিডিয়া আপলোড হচ্ছে..." else "ছবি, ভিডিও ও ভয়েস সাপোর্ট চালু আছে",
                        fontSize = 11.5.sp,
                        color = BrandTeal,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BrandBlue.copy(alpha = 0.12f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onOpenAiSupport)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("AI Help", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("স্বাগতম লাইভ সাপোর্টে!", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "যেকোনো সমস্যা লিখে, ছবি/ভিডিও দিয়ে অথবা ভয়েস মেসেজ রেকর্ড করে পাঠান।",
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id.ifBlank { "${it.senderRole}_${it.text.hashCode()}_${it.mediaUrl.hashCode()}" } }) { msg ->
                val isPlayer = msg.senderRole == "PLAYER"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isPlayer) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isPlayer) 18.dp else 4.dp,
                            bottomEnd = if (isPlayer) 4.dp else 18.dp
                        ),
                        color = if (isPlayer) BrandBlue else MaterialTheme.colorScheme.surface,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .widthIn(max = 290.dp)
                            .border(
                                width = if (isPlayer) 0.dp else 1.dp,
                                color = if (isPlayer) Color.Transparent else BrandTeal.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(18.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                            if (!isPlayer) {
                                Text("Admin Support", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BrandTeal)
                                Spacer(Modifier.height(2.dp))
                            }
                            when {
                                msg.mediaType == "PHOTO" && msg.mediaUrl.isNotBlank() -> {
                                    ModeImage(
                                        imageData = msg.mediaUrl,
                                        presetKey = "br",
                                        contentDescription = "Support photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(170.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(Modifier.height(4.dp))
                                }
                                msg.mediaType == "VIDEO" && msg.mediaUrl.isNotBlank() -> {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.Black.copy(alpha = 0.2f))
                                            .clickable {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(msg.mediaUrl)))
                                                }
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play Video", tint = if (isPlayer) Color.White else BrandBlue)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            "ভিডিও দেখুন",
                                            color = if (isPlayer) Color.White else BrandBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                }
                                msg.mediaType == "VOICE" && msg.mediaUrl.isNotBlank() -> {
                                    val isThisPlaying = playingUrl == msg.mediaUrl
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.Black.copy(alpha = 0.18f))
                                            .clickable {
                                                if (isThisPlaying) {
                                                    voiceController.stopPlayback()
                                                    playingUrl = null
                                                } else {
                                                    playingUrl = msg.mediaUrl
                                                    voiceController.playUrl(
                                                        url = msg.mediaUrl,
                                                        onFinished = { playingUrl = null },
                                                        onError = { errMsg ->
                                                            playingUrl = null
                                                            onToast(errMsg)
                                                        }
                                                    )
                                                }
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isThisPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play voice message",
                                            tint = if (isPlayer) Color.White else BrandTeal
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (isThisPlaying) "বাজছে..." else "ভয়েস মেসেজ (${msg.mediaDurationSec}s)",
                                            color = if (isPlayer) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                }
                            }
                            Text(
                                text = msg.text,
                                color = if (isPlayer) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickTopics.forEach { topic ->
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(999.dp))
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onSendMessage(topic) }
                ) {
                    Text(topic, fontSize = 11.5.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = !isUploading && !isRecording,
                    modifier = Modifier.testTag("support_attach_photo")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = "ছবি পাঠান", tint = BrandBlue)
                }
                IconButton(
                    onClick = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                    enabled = !isUploading && !isRecording,
                    modifier = Modifier.testTag("support_attach_video")
                ) {
                    Icon(Icons.Rounded.Videocam, contentDescription = "ভিডিও পাঠান", tint = BrandTeal)
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(if (isRecording) "রেকর্ডিং চলছে..." else "মেসেজ লিখুন...") },
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 3,
                    enabled = !isRecording,
                    modifier = Modifier
                        .weight(1f)
                        .animatedTypingGlow(
                            text = draft,
                            accentColor = BrandBlue,
                            secondaryColor = BrandTeal,
                            cornerRadius = 24.dp
                        )
                        .testTag("support_chat_input")
                )
                Spacer(Modifier.width(6.dp))
                if (draft.isBlank()) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isRecording) BrandRed else BrandTeal)
                            .clickable(enabled = !isUploading) {
                                if (isRecording) {
                                    isRecording = false
                                    val result = voiceController.stopRecording()
                                    if (result != null) {
                                        val (file, sec) = result
                                        scope.launch {
                                            isUploading = true
                                            MediaStorageRepository.uploadVoiceFile(file, "support/voices")
                                                .onSuccess { url -> onSendMedia("VOICE", url, "🎤 ভয়েস মেসেজ (${sec}s)", sec) }
                                                .onFailure { err -> onToast(err.message ?: "ভয়েস আপলোড হয়নি") }
                                            isUploading = false
                                        }
                                    }
                                } else {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        val started = voiceController.startRecording() != null
                                        isRecording = started
                                        if (!started) onToast("রেকর্ডিং শুরু করা যায়নি")
                                    } else {
                                        micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                            .testTag("support_voice_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isUploading) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Icon(
                                imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (isRecording) "Stop and send voice" else "Record voice message",
                                tint = Color.White
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(BrandBlue)
                            .clickable {
                                val t = draft
                                draft = ""
                                onSendMessage(t)
                            }
                            .testTag("support_chat_send"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    }
}
