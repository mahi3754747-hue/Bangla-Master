package com.example

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.AdminConfig
import com.example.data.AdminRepository
import com.example.data.AppLanguage
import com.example.data.BanglaMasterRepository
import com.example.data.SocialIds
import com.example.data.SocialRepository
import com.example.data.UiState
import com.example.data.V2Repository
import com.example.ui.ActiveConversation
import com.example.ui.AdminViewModel
import com.example.ui.BanglaMasterViewModel
import com.example.ui.SocialViewModel
import com.example.ui.components.primeGlowBorder
import com.example.ui.components.primeShimmerSweep
import com.example.ui.screens.ActiveCallScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.IncomingCallOverlay
import com.example.ui.screens.UnifiedConversationScreen
import com.example.ui.theme.BanglaMasterTheme
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.DisplayFontFamily
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

/**
 * Standalone Executive Admin Portal Activity (`BM Admin`).
 * Completely separated from the player-facing MainActivity with its own taskAffinity,
 * dark-navy & gold executive chrome, independent Firebase Auth + Admin/Owner gate,
 * full Admin Control Center, HQ Chat, and WebRTC Admin Calls.
 */
class AdminPortalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            BanglaMasterTheme(darkTheme = true, language = AppLanguage.ENGLISH) {
                AdminPortalRoot(
                    onSwitchToPlayerApp = { launchPlayerApp() },
                    onClosePortal = { finish() }
                )
            }
        }
    }

    private fun launchPlayerApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivity(intent)
        finish()
    }
}

@Composable
private fun AdminPortalRoot(
    onSwitchToPlayerApp: () -> Unit,
    onClosePortal: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val auth = remember {
        try {
            Firebase.auth
        } catch (_: Exception) {
            null
        }
    }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(auth?.currentUser) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth?.addAuthStateListener(listener)
        onDispose { auth?.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070D1A))
        ) {
            Surface(
                color = Color(0xFF0F172A),
                modifier = Modifier.fillMaxWidth().statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(BrandGold.copy(alpha = 0.2f))
                                .border(1.5.dp, BrandGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = BrandGold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "BM ADMIN PORTAL",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrandGold,
                                fontSize = 15.sp,
                                letterSpacing = 1.sp
                            )
                            Text("Authorized Admins Only", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
                        }
                    }
                    OutlinedButton(onClick = onSwitchToPlayerApp, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("User App", fontSize = 11.5.sp)
                    }
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                AuthScreen(
                    onAuthSuccess = {
                        currentUser = try { Firebase.auth.currentUser } catch (_: Exception) { null }
                    }
                )
            }
        }
        return
    }

    key(user.uid) {
        AdminPortalAuthenticatedHost(
            currentUserId = user.uid,
            currentUserEmail = user.email,
            onSwitchToPlayerApp = onSwitchToPlayerApp,
            onClosePortal = onClosePortal,
            onSignOut = { signOutUser(credentialManager, scope) }
        )
    }
}

@Composable
private fun AdminPortalAuthenticatedHost(
    currentUserId: String,
    currentUserEmail: String?,
    onSwitchToPlayerApp: () -> Unit,
    onClosePortal: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: BanglaMasterViewModel = viewModel(
        key = "portal_bm_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                BanglaMasterViewModel(BanglaMasterRepository(db), V2Repository(db), currentUserId)
            }
        }
    )
    val adminViewModel: AdminViewModel = viewModel(
        key = "portal_admin_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                AdminViewModel(AdminRepository(db), V2Repository(db))
            }
        }
    )
    val socialViewModel: SocialViewModel = viewModel(
        key = "portal_social_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                SocialViewModel(SocialRepository(db), currentUserId)
            }
        }
    )

    val isOwner = remember(currentUserEmail) { AdminConfig.isOwnerEmail(currentUserEmail) }
    var roleLoaded by remember(currentUserEmail) { mutableStateOf(isOwner) }
    var isDelegatedAdmin by remember(currentUserEmail) { mutableStateOf(isOwner) }
    LaunchedEffect(viewModel, currentUserEmail) {
        if (isOwner) {
            roleLoaded = true
            isDelegatedAdmin = true
        } else {
            viewModel.observeIsDelegatedAdmin(currentUserEmail).collect { allowed ->
                isDelegatedAdmin = allowed
                roleLoaded = true
            }
        }
    }

    val isAdmin = isOwner || isDelegatedAdmin

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val spinConfig by viewModel.spinConfig.collectAsStateWithLifecycle()
    val tutorialsConfig by viewModel.tutorialsConfig.collectAsStateWithLifecycle()

    val friends by socialViewModel.friends.collectAsStateWithLifecycle()
    val activeConversation by socialViewModel.activeConversation.collectAsStateWithLifecycle()
    val activeCallRoom by socialViewModel.activeCallRoom.collectAsStateWithLifecycle()
    val incomingCalls by socialViewModel.incomingCalls.collectAsStateWithLifecycle()
    val isUploadingSocial by socialViewModel.isUploading.collectAsStateWithLifecycle()
    val groupReports by remember(socialViewModel) {
        socialViewModel.observeAllGroupReports()
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    LaunchedEffect(adminViewModel) {
        adminViewModel.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }
    LaunchedEffect(socialViewModel) {
        socialViewModel.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    var pendingCallAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val callPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val micOk = result[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (micOk) {
            pendingCallAction?.invoke()
        } else {
            scope.launch { snackbarHostState.showSnackbar("কলের জন্য Microphone পারমিশন দিন।") }
        }
        pendingCallAction = null
    }
    fun launchWithCallPermissions(isVideo: Boolean, block: () -> Unit) {
        val needed = buildList {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.RECORD_AUDIO)
            }
            if (isVideo && ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.CAMERA)
            }
        }
        if (needed.isEmpty()) block() else {
            pendingCallAction = block
            callPermLauncher.launch(needed.toTypedArray())
        }
    }

    val copyText: (String) -> Unit = { msg ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("BM Admin", msg))
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    if (!roleLoaded) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color(0xFF070D1A)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(color = BrandGold)
                Text("Verifying Admin credentials...", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            }
        }
        return
    }

    if (!isAdmin) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF070D1A), Color(0xFF1F1220))))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0F172A),
                modifier = Modifier
                    .fillMaxWidth()
                    .primeGlowBorder(borderWidth = 1.6.dp, cornerRadius = 24.dp, colors = listOf(BrandRed, BrandGold, BrandRed))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = BrandRed, modifier = Modifier.size(54.dp))
                    Text(
                        "Access Denied",
                        fontFamily = DisplayFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "${currentUserEmail.orEmpty()}\nএই অ্যাকাউন্টটি অ্যাডমিন হিসেবে অনুমোদিত নয়। দয়া করে অ্যাডমিন জিমেইল দিয়ে লগইন করুন অথবা ইউজার অ্যাপে ফিরে যান।",
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = onSwitchToPlayerApp,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_denied_user_app")
                    ) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Switch to User App", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_denied_sign_out")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sign Out", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    Scaffold(
        containerColor = Color(0xFF070D1A),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = Color(0xFF0B1222),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .primeShimmerSweep(durationMillis = 3600, pauseFraction = 0.55f, shimmerAlpha = 0.16f, tint = BrandGold)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BrandGold.copy(alpha = 0.2f))
                                .border(1.2.dp, BrandGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = BrandGold, modifier = Modifier.size(19.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "BM ADMIN STANDALONE",
                                fontFamily = DisplayFontFamily,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrandGold,
                                letterSpacing = 0.7.sp
                            )
                            Text(
                                text = if (isOwner) "Owner HQ • ${currentUserEmail.orEmpty()}" else "Admin • ${currentUserEmail.orEmpty()}",
                                fontSize = 10.sp,
                                color = BrandTeal
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = {
                                val ok = com.example.util.RoomNotificationHelper.pinAdminPortalShortcut(context)
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (ok) "হোম স্ক্রিনে 'BM Admin' আলাদা আইকন পিন করার রিকোয়েস্ট পাঠানো হয়েছে!"
                                        else "এই লঞ্চারে পিন শর্টকাট সাপোর্ট নেই; অ্যাপ আইকনে লং-প্রেস করে BM Admin ওপেন করুন।"
                                    )
                                }
                            },
                            modifier = Modifier.testTag("admin_pin_shortcut_button")
                        ) {
                            Icon(
                                Icons.Rounded.AddToHomeScreen,
                                contentDescription = "Pin BM Admin icon",
                                tint = BrandGold
                            )
                        }
                        OutlinedButton(
                            onClick = onSwitchToPlayerApp,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp).testTag("admin_switch_to_player_app")
                        ) {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(Modifier.width(4.dp))
                            Text("User App", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            AdminPanelScreen(
                adminViewModel = adminViewModel,
                adminProfile = profile,
                isOwner = isOwner,
                currentSettings = appSettings,
                currentSpin = spinConfig,
                currentTutorials = tutorialsConfig,
                groupReports = groupReports,
                onUpdateGroupReport = { report, status, note ->
                    socialViewModel.updateGroupReport(report.id, status, note)
                },
                onOpenAdminHqChat = { memberUids ->
                    socialViewModel.openConversation(
                        ActiveConversation.AdminRoom(
                            roomId = SocialIds.ADMIN_HQ_ROOM_ID,
                            roomTitle = "Admin HQ Group",
                            participantUids = memberUids,
                            isHq = true
                        )
                    )
                },
                onStartAdminHqCall = { memberUids, callType ->
                    val me = profile ?: return@AdminPanelScreen
                    launchWithCallPermissions(callType == "VIDEO") {
                        socialViewModel.startCall(
                            me = me,
                            callType = callType,
                            scope = "ADMIN",
                            title = "Admin HQ Call",
                            targetUids = memberUids
                        )
                    }
                },
                onOpenAdminDm = { adminMember ->
                    socialViewModel.openConversation(
                        ActiveConversation.AdminRoom(
                            roomId = SocialIds.adminRoomId(currentUserId, adminMember.userId),
                            roomTitle = adminMember.displayName,
                            participantUids = listOf(currentUserId, adminMember.userId),
                            isHq = false
                        )
                    )
                },
                onStartAdminCall = { adminMember, callType ->
                    val me = profile ?: return@AdminPanelScreen
                    launchWithCallPermissions(callType == "VIDEO") {
                        socialViewModel.startCall(
                            me = me,
                            callType = callType,
                            scope = "ADMIN",
                            title = adminMember.displayName,
                            targetUids = listOf(adminMember.userId)
                        )
                    }
                },
                onBack = onClosePortal,
                onCopyMessage = copyText
            )
        }
    }

    // Admin HQ / DM Conversation Overlay
    val currentConv = activeConversation
    if (currentConv != null && profile != null) {
        val convMessages by remember(currentConv) {
            socialViewModel.observeMessages(currentConv)
        }.collectAsStateWithLifecycle(initialValue = emptyList())
        UnifiedConversationScreen(
            conversation = currentConv,
            messages = convMessages,
            myProfile = profile,
            friends = friends,
            isUploading = isUploadingSocial,
            onBack = socialViewModel::closeConversation,
            onSendText = { txt -> socialViewModel.sendTextMessage(currentConv, profile, txt) },
            onSendPhoto = { uri -> socialViewModel.sendPhotoMessage(context, currentConv, profile, uri) },
            onSendVideo = { uri -> socialViewModel.sendVideoMessage(context, currentConv, profile, uri) },
            onSendVoice = { file, dur -> socialViewModel.sendVoiceMessage(currentConv, profile, file, dur) },
            onSendDocument = { uri -> socialViewModel.sendDocumentMessage(context, currentConv, profile, uri) },
            onStartAudioCall = {
                val targetUids = when (currentConv) {
                    is ActiveConversation.Direct -> listOf(currentConv.peerUid)
                    is ActiveConversation.Group -> currentConv.group.memberUids
                    is ActiveConversation.AdminRoom -> currentConv.participantUids
                }
                val callScope = when (currentConv) {
                    is ActiveConversation.Direct -> "DIRECT"
                    is ActiveConversation.Group -> "GROUP"
                    is ActiveConversation.AdminRoom -> "ADMIN"
                }
                launchWithCallPermissions(false) {
                    socialViewModel.startCall(profile, "AUDIO", callScope, currentConv.title, targetUids)
                }
            },
            onStartVideoCall = {
                val targetUids = when (currentConv) {
                    is ActiveConversation.Direct -> listOf(currentConv.peerUid)
                    is ActiveConversation.Group -> currentConv.group.memberUids
                    is ActiveConversation.AdminRoom -> currentConv.participantUids
                }
                val callScope = when (currentConv) {
                    is ActiveConversation.Direct -> "DIRECT"
                    is ActiveConversation.Group -> "GROUP"
                    is ActiveConversation.AdminRoom -> "ADMIN"
                }
                launchWithCallPermissions(true) {
                    socialViewModel.startCall(profile, "VIDEO", callScope, currentConv.title, targetUids)
                }
            },
            onReportGroupMessage = { report -> socialViewModel.submitGroupReport(report) },
            onAddMemberToGroup = { uid, name ->
                if (currentConv is ActiveConversation.Group) {
                    socialViewModel.addMemberToGroup(currentConv.group.id, uid, name)
                }
            },
            onLeaveGroup = {
                if (currentConv is ActiveConversation.Group) {
                    socialViewModel.leaveGroup(currentConv.group.id)
                }
            },
            onToast = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
        )
    }

    // Incoming Call Overlay inside Admin Portal
    val nextIncoming = incomingCalls.firstOrNull()
    if (activeCallRoom == null && nextIncoming != null) {
        IncomingCallOverlay(
            call = nextIncoming,
            onAccept = {
                launchWithCallPermissions(nextIncoming.callType == "VIDEO") {
                    socialViewModel.acceptIncomingCall(nextIncoming)
                }
            },
            onDecline = { socialViewModel.declineIncomingCall(nextIncoming) }
        )
    }

    // Active WebRTC Call Screen inside Admin Portal (with in-call voice send!)
    activeCallRoom?.let { room ->
        ActiveCallScreen(
            callRoom = room,
            myUid = currentUserId,
            socialRepository = socialViewModel.socialRepository,
            onSendVoiceNote = if (profile != null) {
                { file, dur -> socialViewModel.sendVoiceMessageForCall(room, profile, file, dur) }
            } else null,
            onHangUp = socialViewModel::leaveOrEndActiveCall,
            onRemoteEnded = socialViewModel::setActiveCallEndedLocally
        )
    }
}
