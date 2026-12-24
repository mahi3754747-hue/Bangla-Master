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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.ChatMessageDoc
import com.example.data.FriendDoc
import com.example.data.GroupReportDoc
import com.example.data.SocialIds
import com.example.data.UserProfile
import com.example.ui.ActiveConversation
import com.example.ui.components.ModeImage
import com.example.ui.components.PlayerIdentityLine
import com.example.ui.components.animatedTypingGlow
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.util.VoiceMessageController
import java.io.File

/**
 * Reusable rich conversation screen for 1-on-1 Direct Chats, Squad/Group Chats,
 * and Admin HQ / 1-on-1 Admin DMs.
 * Supports Text, Photo (Photo Picker), Video (Photo Picker), Voice Note, Document (SAF <=15MB),
 * Audio/Video Call triggers, and Group Spam/Abuse Reports.
 */
@Composable
fun UnifiedConversationScreen(
    conversation: ActiveConversation,
    messages: List<ChatMessageDoc>,
    myProfile: UserProfile,
    friends: List<FriendDoc> = emptyList(),
    isUploading: Boolean,
    onBack: () -> Unit,
    onSendText: (String) -> Unit,
    onSendPhoto: (Uri) -> Unit,
    onSendVideo: (Uri) -> Unit,
    onSendVoice: (File, Long) -> Unit,
    onSendDocument: (Uri) -> Unit,
    onStartAudioCall: () -> Unit,
    onStartVideoCall: () -> Unit,
    onReportGroupMessage: (GroupReportDoc) -> Unit = {},
    onAddMemberToGroup: (String, String) -> Unit = { _, _ -> },
    onLeaveGroup: () -> Unit = {},
    onToast: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val listState = rememberLazyListState()
    val voiceController = remember(context) { VoiceMessageController(context) }
    DisposableEffect(Unit) { onDispose { voiceController.release() } }

    var draft by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var playingMsgId by remember { mutableStateOf<String?>(null) }
    var showAttachMenu by remember { mutableStateOf(false) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var reportTargetMsg by remember { mutableStateOf<ChatMessageDoc?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onSendPhoto(uri)
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onSendVideo(uri)
    }
    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onSendDocument(uri)
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            if (voiceController.startRecording() != null) isRecording = true
            else onToast("রেকর্ডিং শুরু করা যায়নি।")
        } else {
            onToast("ভয়েস মেসেজের জন্য মাইক্রোফোন অনুমতি দিন।")
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    val isGroup = conversation is ActiveConversation.Group
    val isAdminRoom = conversation is ActiveConversation.AdminRoom

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Conversation Top Bar with Audio/Video Call & Group actions
        Surface(
            color = if (isAdminRoom) Color(0xFF0F172A) else MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("conv_back_btn")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = if (isAdminRoom) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = conversation.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isAdminRoom) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = conversation.subtitle,
                        fontSize = 11.sp,
                        color = if (isAdminRoom) BrandGold else BrandTeal
                    )
                }
                IconButton(onClick = onStartAudioCall, modifier = Modifier.testTag("conv_audio_call_btn")) {
                    Icon(Icons.Rounded.Call, contentDescription = "Audio Call", tint = BrandTeal)
                }
                IconButton(onClick = onStartVideoCall, modifier = Modifier.testTag("conv_video_call_btn")) {
                    Icon(Icons.Rounded.Videocam, contentDescription = "Video Call", tint = BrandBlue)
                }
                if (isGroup) {
                    IconButton(onClick = { showAddMemberDialog = true }) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = "Add Member", tint = BrandViolet)
                    }
                    IconButton(onClick = onLeaveGroup) {
                        Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = "Leave Group", tint = BrandRed)
                    }
                }
            }
        }

        if (isUploading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = BrandBlue)
        }

        // Message List
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "কথোপকথন শুরু করুন — টেক্সট, ছবি, ভিডিও, ভয়েস বা ডকুমেন্ট পাঠাতে পারবেন।",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            items(messages, key = { it.id.ifBlank { "${it.senderUid}_${it.createdAt?.nanoseconds}" } }) { msg ->
                val isMine = msg.senderUid == myProfile.userId
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                ) {
                    if (!isMine && (isGroup || isAdminRoom)) {
                        PlayerIdentityLine(
                            name = msg.senderName.ifBlank { "Member" },
                            badges = msg.senderBadges,
                            equippedTitle = msg.senderTitle,
                            fontSize = 11.5.sp,
                            textColor = if (msg.senderRole == "ADMIN") BrandGold else BrandBlue
                        )
                        Spacer(Modifier.height(2.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isMine) 16.dp else 4.dp,
                            bottomEnd = if (isMine) 4.dp else 16.dp
                        ),
                        color = if (isMine) BrandBlue else MaterialTheme.colorScheme.surface,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .border(
                                1.dp,
                                if (isMine) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            when (msg.mediaType) {
                                "PHOTO" -> if (msg.mediaUrl.isNotBlank()) {
                                    ModeImage(
                                        imageData = msg.mediaUrl,
                                        presetKey = "hero",
                                        contentDescription = "Photo attachment",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(msg.mediaUrl)))
                                                }
                                            }
                                    )
                                }
                                "VIDEO" -> Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF0F172A),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(msg.mediaUrl)))
                                            }.onFailure { onToast("ভিডিও খোলা যায়নি।") }
                                        }
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play Video", tint = BrandTeal)
                                        Spacer(Modifier.width(8.dp))
                                        Text("ভিডিও প্লে করুন", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                                "VOICE" -> Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isMine) Color.White.copy(alpha = 0.16f) else BrandBlue.copy(alpha = 0.1f))
                                        .clickable {
                                            if (playingMsgId == msg.id) {
                                                voiceController.stopPlayback()
                                                playingMsgId = null
                                            } else {
                                                playingMsgId = msg.id
                                                voiceController.playUrl(
                                                    url = msg.mediaUrl,
                                                    onFinished = { playingMsgId = null },
                                                    onError = { errMsg ->
                                                        playingMsgId = null
                                                        onToast(errMsg)
                                                    }
                                                )
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (playingMsgId == msg.id) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play Voice Note",
                                        tint = if (isMine) Color.White else BrandBlue
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "ভয়েস মেসেজ • ${msg.mediaDurationSec.coerceAtLeast(1L)}s",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                "DOCUMENT" -> Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isMine) Color.White.copy(alpha = 0.16f) else BrandViolet.copy(alpha = 0.12f))
                                        .clickable {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(msg.mediaUrl)))
                                            }.onFailure { onToast("ডকুমেন্ট ওপেন করা যায়নি।") }
                                        }
                                        .padding(10.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Description,
                                        contentDescription = "Open Document",
                                        tint = if (isMine) Color.White else BrandViolet
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = msg.fileName.ifBlank { "Document" },
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (msg.fileSizeBytes > 0L) {
                                            Text(
                                                text = SocialIds.formatFileSize(msg.fileSizeBytes),
                                                fontSize = 10.5.sp,
                                                color = if (isMine) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                            if (msg.mediaType == "TEXT" || msg.text.isNotBlank()) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = msg.text,
                                        fontSize = 13.5.sp,
                                        color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (!isMine && isGroup) {
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            Icons.Rounded.Flag,
                                            contentDescription = "Report Spam",
                                            tint = BrandRed.copy(alpha = 0.75f),
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { reportTargetMsg = msg }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Composer Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    IconButton(onClick = { showAttachMenu = true }, modifier = Modifier.testTag("conv_attach_btn")) {
                        Icon(Icons.Rounded.AttachFile, contentDescription = "Attach Media or Document", tint = BrandBlue)
                    }
                    DropdownMenu(expanded = showAttachMenu, onDismissRequest = { showAttachMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Photo (Gallery)") },
                            leadingIcon = { Icon(Icons.Rounded.Image, contentDescription = null, tint = BrandTeal) },
                            onClick = {
                                showAttachMenu = false
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Video (≤1 GB)") },
                            leadingIcon = { Icon(Icons.Rounded.Videocam, contentDescription = null, tint = BrandBlue) },
                            onClick = {
                                showAttachMenu = false
                                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Document (PDF/DOC/ZIP ≤1 GB)") },
                            leadingIcon = { Icon(Icons.Rounded.Description, contentDescription = null, tint = BrandViolet) },
                            onClick = {
                                showAttachMenu = false
                                docPicker.launch(
                                    arrayOf(
                                        "application/pdf",
                                        "application/msword",
                                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                        "text/plain",
                                        "application/zip"
                                    )
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(if (isRecording) "রেকর্ডিং চলছে..." else "মেসেজ লিখুন...", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .animatedTypingGlow(
                            text = draft,
                            accentColor = BrandBlue,
                            secondaryColor = BrandTeal,
                            cornerRadius = 24.dp
                        )
                        .testTag("conv_message_input")
                )

                Spacer(Modifier.width(6.dp))

                if (draft.isNotBlank()) {
                    IconButton(
                        onClick = {
                            onSendText(draft.trim())
                            draft = ""
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(BrandBlue)
                            .testTag("conv_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White)
                    }
                } else {
                    IconButton(
                        onClick = {
                            if (isRecording) {
                                val recorded = voiceController.stopRecording()
                                isRecording = false
                                if (recorded != null) onSendVoice(recorded.first, recorded.second)
                                else onToast("রেকর্ডিং খুব ছোট ছিল — অন্তত ১ সেকেন্ড ধরে বলুন।")
                            } else {
                                val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                if (ok) {
                                    if (voiceController.startRecording() != null) isRecording = true
                                    else onToast("রেকর্ডিং শুরু করা যায়নি।")
                                } else {
                                    micPermission.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isRecording) BrandRed else BrandTeal)
                            .testTag("conv_voice_btn")
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isRecording) "Stop & Send Voice" else "Record Voice Note",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }

    // Group Spam/Abuse Report Dialog
    val msgToReport = reportTargetMsg
    if (msgToReport != null && conversation is ActiveConversation.Group) {
        var reason by remember { mutableStateOf("Spam / Abuse") }
        AlertDialog(
            onDismissRequest = { reportTargetMsg = null },
            title = { Text("Report Group Message") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Reported: ${msgToReport.senderName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("\"${msgToReport.text.take(160)}\"", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportGroupMessage(
                            GroupReportDoc(
                                groupId = conversation.group.id,
                                groupName = conversation.group.name,
                                reporterUid = myProfile.userId,
                                reporterName = myProfile.ign.ifBlank { myProfile.displayName },
                                reportedUid = msgToReport.senderUid,
                                reportedName = msgToReport.senderName,
                                messageId = msgToReport.id,
                                messageExcerpt = msgToReport.text.take(240),
                                reason = reason.ifBlank { "Spam / Abuse" }
                            )
                        )
                        reportTargetMsg = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandRed)
                ) { Text("Send Report") }
            },
            dismissButton = { OutlinedButton(onClick = { reportTargetMsg = null }) { Text("Cancel") } }
        )
    }

    // Add Friend to Group Dialog
    if (showAddMemberDialog && conversation is ActiveConversation.Group) {
        val candidates = friends.filter { (it.friendUid.ifBlank { it.userId }) !in conversation.group.memberUids }
        AlertDialog(
            onDismissRequest = { showAddMemberDialog = false },
            title = { Text("Add Member to Group") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (candidates.isEmpty()) {
                        Text("All your friends are already in this group.", fontSize = 13.sp)
                    } else {
                        candidates.forEach { f ->
                            val fUid = f.friendUid.ifBlank { f.userId }
                            val fName = f.ign.ifBlank { f.displayName.ifBlank { "Player" } }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(fName, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Button(
                                    onClick = {
                                        onAddMemberToGroup(fUid, fName)
                                        showAddMemberDialog = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal)
                                ) { Text("Add", fontSize = 12.sp) }
                            }
                        }
                    }
                }
            },
            confirmButton = { OutlinedButton(onClick = { showAddMemberDialog = false }) { Text("Close") } }
        )
    }
}
