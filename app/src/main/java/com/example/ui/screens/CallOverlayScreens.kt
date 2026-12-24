package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.ScreenShare
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.StopScreenShare
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CallRoomDoc
import com.example.data.SocialRepository
import com.example.rtc.CallForegroundService
import com.example.rtc.WebRtcCallEngine
import com.example.ui.components.GlowingRingAvatar
import com.example.ui.components.primeShimmerSweep
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily
import com.example.util.VoiceMessageController
import kotlinx.coroutines.delay
import org.webrtc.EglBase
import org.webrtc.RendererCommon
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoTrack
import java.io.File
import java.util.Locale

/**
 * Global incoming call banner/overlay visible on any screen when someone calls this user.
 */
@Composable
fun IncomingCallOverlay(
    call: CallRoomDoc,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val pulse by rememberInfiniteTransition(label = "ring_pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "ring_scale"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE60B1120))
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = if (call.callType == "VIDEO") "ইনকামিং ভিডিও কল" else "ইনকামিং অডিও কল",
                color = BrandTeal,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Box(modifier = Modifier.scale(pulse)) {
                GlowingRingAvatar(
                    initials = call.callerName.take(2).uppercase().ifBlank { "BM" },
                    photoUrl = call.callerPhotoUrl,
                    size = 112.dp
                )
            }
            Text(
                text = call.title.ifBlank { call.callerName },
                fontFamily = DisplayFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            if (call.scope != "DIRECT") {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BrandViolet.copy(alpha = 0.35f),
                    modifier = Modifier.primeShimmerSweep(durationMillis = 2200, shimmerAlpha = 0.4f, cornerRadius = 999.dp)
                ) {
                    Text(
                        text = if (call.scope == "ADMIN") "Admin HQ Call" else "Group Call",
                        color = BrandGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onDecline,
                        modifier = Modifier.size(64.dp).clip(CircleShape).background(BrandRed).testTag("incoming_call_decline")
                    ) {
                        Icon(Icons.Rounded.CallEnd, contentDescription = "Decline", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Decline", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onAccept,
                        modifier = Modifier.size(64.dp).clip(CircleShape).background(BrandTeal).testTag("incoming_call_accept")
                    ) {
                        Icon(
                            imageVector = if (call.callType == "VIDEO") Icons.Rounded.Videocam else Icons.Rounded.Call,
                            contentDescription = "Accept",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Accept", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * Full-bleed Active WebRTC Call Screen with:
 * - Fixed remote video/screen share grid (proper sink swap + SCALE_ASPECT_FIT for screen share)
 * - Fixed local PiP preview (zOrderMediaOverlay = true, front/back mirror aware)
 * - In-call Voice Send button (records & sends quick voice note straight to the chat thread!)
 * - Mute, Speaker, Camera (with runtime permission), Flip, Screen Share & Hang Up.
 */
@Composable
fun ActiveCallScreen(
    callRoom: CallRoomDoc,
    myUid: String,
    socialRepository: SocialRepository,
    onSendVoiceNote: ((File, Long) -> Unit)? = null,
    onHangUp: () -> Unit,
    onRemoteEnded: () -> Unit
) {
    BackHandler { /* keep call active or user hangs up explicitly */ }

    val context = LocalContext.current
    val isVideo = callRoom.callType == "VIDEO"
    val engine = remember(callRoom.id) {
        WebRtcCallEngine(context, socialRepository, callRoom.id, myUid, isVideo)
    }

    val liveRoom by socialRepository.observeCallRoom(callRoom.id)
        .collectAsStateWithLifecycle(initialValue = callRoom)
    val localTrack by engine.localVideoTrack.collectAsStateWithLifecycle()
    val remoteTracks by engine.remoteVideoTracks.collectAsStateWithLifecycle()
    val isMuted by engine.isMuted.collectAsStateWithLifecycle()
    val isSpeaker by engine.isSpeakerOn.collectAsStateWithLifecycle()
    val isCameraOn by engine.isCameraOn.collectAsStateWithLifecycle()
    val isFrontCamera by engine.isFrontCamera.collectAsStateWithLifecycle()
    val isScreenSharing by engine.isScreenSharing.collectAsStateWithLifecycle()
    val connLabel by engine.connectionLabel.collectAsStateWithLifecycle()

    var isRecordingVoice by remember { mutableStateOf(false) }
    var voiceRecordSec by remember { mutableLongStateOf(0L) }
    val voiceController = remember(context) { VoiceMessageController(context) }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var callEngineStarted by remember { mutableStateOf(false) }

    val startupPermissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val micOk = grants[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        hasMicPermission = micOk
        if (!callEngineStarted) {
            callEngineStarted = true
            CallForegroundService.start(context, callRoom.title, isVideo = isVideo, isScreenShare = false)
            engine.start(callRoom.participantUids)
        }
    }

    var elapsedSec by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val needed = buildList {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.RECORD_AUDIO)
            }
            if (isVideo && ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.CAMERA)
            }
        }
        if (needed.isEmpty()) {
            hasMicPermission = true
            callEngineStarted = true
            CallForegroundService.start(context, callRoom.title, isVideo = isVideo, isScreenShare = false)
            engine.start(callRoom.participantUids)
        } else {
            startupPermissionsLauncher.launch(needed.toTypedArray())
        }
        while (true) {
            delay(1000L)
            elapsedSec += 1L
        }
    }
    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            voiceRecordSec = 0L
            while (isRecordingVoice) {
                delay(1000L)
                voiceRecordSec += 1L
            }
        }
    }
    LaunchedEffect(liveRoom?.participantUids, liveRoom?.status, callEngineStarted) {
        val current = liveRoom ?: return@LaunchedEffect
        if (current.status == "ENDED") {
            onRemoteEnded()
        } else if (callEngineStarted) {
            engine.connectToPeers(current.participantUids)
        }
    }
    DisposableEffect(callRoom.id) {
        onDispose {
            runCatching { voiceController.release() }
            engine.release()
            CallForegroundService.stop(context)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) engine.toggleCamera()
    }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val startedFile = voiceController.startRecording()
            if (startedFile != null) isRecordingVoice = true
        }
    }
    val screenCaptureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            engine.startScreenShare(result.resultCode, result.data!!)
        }
    }

    val formattedTime = remember(elapsedSec) {
        String.format(Locale.US, "%02d:%02d", elapsedSec / 60L, elapsedSec % 60L)
    }
    val activeShareUid = liveRoom?.screenSharingUid.orEmpty()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF020617))))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Remote Video Grid or Audio Avatar
        val remoteList = remoteTracks.entries.toList()
        if (remoteList.isNotEmpty()) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                remoteList.chunked(2).forEach { rowItems ->
                    Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        rowItems.forEach { (peerUid, track) ->
                            val isRemoteScreen = activeShareUid.isNotBlank() && activeShareUid == peerUid
                            WebRtcVideoRenderer(
                                videoTrack = track,
                                eglBase = engine.eglBase,
                                mirror = false,
                                zOrderMediaOverlay = false,
                                fitMode = isRemoteScreen,
                                modifier = Modifier.weight(1f).fillMaxSize()
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlowingRingAvatar(
                    initials = callRoom.title.take(2).uppercase().ifBlank { "BM" },
                    photoUrl = callRoom.callerPhotoUrl,
                    size = 116.dp
                )
                Text(
                    text = callRoom.title,
                    fontFamily = DisplayFontFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(text = "$connLabel • $formattedTime", color = BrandTeal, fontSize = 14.sp)
            }
        }

        // Top Call Header
        Surface(
            color = Color.Black.copy(alpha = 0.52f),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .primeShimmerSweep(durationMillis = 3200, pauseFraction = 0.5f, shimmerAlpha = 0.22f, cornerRadius = 999.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${callRoom.title} • $formattedTime",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                if (activeShareUid.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Text("SCREEN", color = BrandGold, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Microphone Permission Warning Banner
        if (!hasMicPermission) {
            Surface(
                onClick = {
                    startupPermissionsLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                },
                color = BrandRed.copy(alpha = 0.94f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.MicOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text(
                        text = "মাইক্রোফোন অনুমতি দিন — নাহলে কথা যাবে না",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else if (isRecordingVoice) {
            Surface(
                color = BrandRed.copy(alpha = 0.92f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text(
                        text = "ভয়েস রেকর্ড চলছে • ${voiceRecordSec}s (থামিয়ে পাঠাতে ট্যাপ করুন)",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Local PiP Preview (zOrderMediaOverlay = true ensures it stays ABOVE remote surface!)
        val activeLocalTrack = localTrack
        if (activeLocalTrack != null && isCameraOn) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 64.dp, end = 14.dp)
                    .size(width = 108.dp, height = 152.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, if (isScreenSharing) BrandGold else BrandBlue, RoundedCornerShape(16.dp))
            ) {
                WebRtcVideoRenderer(
                    videoTrack = activeLocalTrack,
                    eglBase = engine.eglBase,
                    mirror = !isScreenSharing && isFrontCamera,
                    zOrderMediaOverlay = true,
                    fitMode = isScreenSharing,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Bottom Controls Dock (includes In-Call Voice Send!)
        Surface(
            color = Color(0xD90F172A),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 18.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    CallControlButton(
                        icon = if (isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        label = if (isMuted) "Unmute" else "Mute",
                        active = isMuted,
                        onClick = engine::toggleMute
                    )
                    CallControlButton(
                        icon = Icons.Rounded.VolumeUp,
                        label = "Speaker",
                        active = isSpeaker,
                        onClick = engine::toggleSpeaker
                    )
                    CallControlButton(
                        icon = if (isCameraOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        label = "Camera",
                        active = isCameraOn,
                        onClick = {
                            val hasCam = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (!isCameraOn && !hasCam) {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            } else {
                                engine.toggleCamera()
                            }
                        }
                    )
                    CallControlButton(
                        icon = Icons.Rounded.Cameraswitch,
                        label = "Flip",
                        active = false,
                        onClick = engine::flipCamera
                    )
                    CallControlButton(
                        icon = if (isScreenSharing) Icons.Rounded.StopScreenShare else Icons.Rounded.ScreenShare,
                        label = if (isScreenSharing) "Stop" else "Share",
                        active = isScreenSharing,
                        activeColor = BrandGold,
                        onClick = {
                            if (isScreenSharing) {
                                engine.stopScreenShare()
                            } else {
                                val mgr = context.getSystemService(MediaProjectionManager::class.java)
                                if (mgr != null) screenCaptureLauncher.launch(mgr.createScreenCaptureIntent())
                            }
                        }
                    )
                    if (onSendVoiceNote != null) {
                        CallControlButton(
                            icon = if (isRecordingVoice) Icons.Rounded.Stop else Icons.Rounded.RecordVoiceOver,
                            label = if (isRecordingVoice) "Send" else "Voice",
                            active = isRecordingVoice,
                            activeColor = BrandRed,
                            testTag = "active_call_voice_send",
                            onClick = {
                                if (isRecordingVoice) {
                                    isRecordingVoice = false
                                    val pair = voiceController.stopRecording()
                                    if (pair != null && pair.first.exists()) {
                                        onSendVoiceNote(pair.first, pair.second.coerceAtLeast(1L))
                                    }
                                } else {
                                    val hasMic = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasMic) {
                                        val file = voiceController.startRecording()
                                        if (file != null) isRecordingVoice = true
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                        )
                    }
                }
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    IconButton(
                        onClick = onHangUp,
                        modifier = Modifier.size(60.dp).clip(CircleShape).background(BrandRed).testTag("active_call_hangup")
                    ) {
                        Icon(Icons.Rounded.CallEnd, contentDescription = "Hang Up", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CallControlButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color = BrandBlue,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (active) activeColor else Color.White.copy(alpha = 0.14f))
                .let { if (testTag != null) it.testTag(testTag) else it }
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.height(3.dp))
        Text(label, fontSize = 9.5.sp, color = Color.White.copy(alpha = 0.85f))
    }
}

@Composable
private fun WebRtcVideoRenderer(
    videoTrack: VideoTrack,
    eglBase: EglBase,
    mirror: Boolean,
    zOrderMediaOverlay: Boolean,
    fitMode: Boolean,
    modifier: Modifier = Modifier
) {
    var rendererRef by remember { mutableStateOf<SurfaceViewRenderer?>(null) }

    DisposableEffect(videoTrack, rendererRef) {
        val view = rendererRef
        if (view != null) {
            runCatching { videoTrack.addSink(view) }
        }
        onDispose {
            if (view != null) {
                runCatching { videoTrack.removeSink(view) }
            }
        }
    }

    AndroidView(
        factory = { ctx ->
            SurfaceViewRenderer(ctx).apply {
                init(eglBase.eglBaseContext, null)
                setEnableHardwareScaler(true)
                setZOrderMediaOverlay(zOrderMediaOverlay)
                setScalingType(
                    if (fitMode) RendererCommon.ScalingType.SCALE_ASPECT_FIT
                    else RendererCommon.ScalingType.SCALE_ASPECT_FILL
                )
                setMirror(mirror)
                rendererRef = this
            }
        },
        update = { view ->
            view.setMirror(mirror)
            view.setScalingType(
                if (fitMode) RendererCommon.ScalingType.SCALE_ASPECT_FIT
                else RendererCommon.ScalingType.SCALE_ASPECT_FILL
            )
        },
        onRelease = { view ->
            rendererRef = null
            runCatching { view.release() }
        },
        modifier = modifier
    )
}
