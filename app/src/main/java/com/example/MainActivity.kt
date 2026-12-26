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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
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
import com.example.data.PreferencesManager
import com.example.data.PublicLeaderboardDoc
import com.example.data.RotationPlanRepository
import com.example.data.SkyPalette
import com.example.data.SkySettings
import com.example.data.SocialIds
import com.example.data.SocialRepository
import com.example.data.UiState
import com.example.data.V2Repository
import com.example.ui.ActiveConversation
import com.example.ui.AdminViewModel
import com.example.ui.AiCoachPersona
import com.example.ui.AiCoachViewModel
import com.example.ui.AppTab
import com.example.ui.BanglaMasterViewModel
import com.example.ui.SocialViewModel
import com.example.ui.SubScreen
import com.example.ui.components.AnimatedSuspendCountdownCard
import com.example.ui.components.BanglaMasterBottomBar
import com.example.ui.components.BanglaMasterNavRail
import com.example.ui.components.BanglaMasterTopBar
import com.example.ui.components.LiquidGlassSkyBackground
import com.example.ui.components.LiquidGlassSkyEditorDialog
import com.example.ui.components.SupportFloatingButton
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.ActiveCallScreen
import com.example.ui.screens.AddMoneyScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.AiHubScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BackupCredentialsScreen
import com.example.ui.screens.CategoryMatchesScreen
import com.example.ui.screens.ChatHubScreen
import com.example.ui.screens.DailySpinScreen
import com.example.ui.screens.DeveloperInfoScreen
import com.example.ui.screens.FairPlayReportScreen
import com.example.ui.screens.FirebaseSetupScreen
import com.example.ui.screens.GiftsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IncomingCallOverlay
import com.example.ui.screens.InviteFriendsScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.MissionsAndGiftBoxScreen
import com.example.ui.screens.ModeMatchesScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.MyProfileScreen
import com.example.ui.screens.NotificationsSheet
import com.example.ui.screens.ProPlayerProfileScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PublicProfileSheet
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.RotationPlanEditorScreen
import com.example.ui.screens.RotationPlanHubScreen
import com.example.ui.screens.RulesAgreementScreen
import com.example.ui.screens.SeasonalRankingScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SupportChatScreen
import com.example.ui.screens.SupportTicketsScreen
import com.example.ui.screens.TeamRecruitmentScreen
import com.example.ui.screens.TopUpScreen
import com.example.ui.screens.UnifiedConversationScreen
import com.example.ui.screens.VideoPromoScreen
import com.example.ui.screens.VisitFriendState
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.BanglaMasterTheme
import com.example.util.RoomNotificationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val _pendingPaymentTxnId = MutableStateFlow<String?>(null)
    private val pendingPaymentTxnId: StateFlow<String?> = _pendingPaymentTxnId.asStateFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent BEFORE Compose UI, ViewModels, or Firebase ops.
        configureAppCheck(this, intent)
        capturePaymentDeepLink(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        setContent {
            val context = LocalContext.current
            val prefs = remember(context) { PreferencesManager(context.applicationContext) }
            val isDark by prefs.isDarkTheme.collectAsStateWithLifecycle(initialValue = false)
            val language by prefs.language.collectAsStateWithLifecycle(initialValue = AppLanguage.ENGLISH)
            val skyDuneCount by prefs.skyDuneCount.collectAsStateWithLifecycle(initialValue = 4)
            val skySunAngle by prefs.skySunAngle.collectAsStateWithLifecycle(initialValue = 42f)
            val skyPalette by prefs.skyPalette.collectAsStateWithLifecycle(initialValue = SkyPalette.TEAL)
            val skySettings = remember(isDark, skyDuneCount, skySunAngle, skyPalette) {
                SkySettings(
                    isDark = isDark,
                    duneCount = skyDuneCount,
                    sunAngle = skySunAngle,
                    palette = skyPalette
                )
            }
            val scope = rememberCoroutineScope()
            val deepLinkTxnId by pendingPaymentTxnId.collectAsStateWithLifecycle()

            BanglaMasterTheme(darkTheme = isDark, language = language, skySettings = skySettings) {
                BanglaMasterRoot(
                    isDark = isDark,
                    language = language,
                    skySettings = skySettings,
                    pendingPaymentTxnId = deepLinkTxnId,
                    onConsumePaymentTxnId = { _pendingPaymentTxnId.value = null },
                    onSetDarkTheme = { enabled -> scope.launch { prefs.setDarkTheme(enabled) } },
                    onSetSkyDuneCount = { count -> scope.launch { prefs.setSkyDuneCount(count) } },
                    onSetSkySunAngle = { angle -> scope.launch { prefs.setSkySunAngle(angle) } },
                    onSetSkyPalette = { palette -> scope.launch { prefs.setSkyPalette(palette) } },
                    onToggleLanguage = {
                        val next = if (language == AppLanguage.ENGLISH) AppLanguage.BANGLA else AppLanguage.ENGLISH
                        scope.launch { prefs.setLanguage(next) }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        capturePaymentDeepLink(intent)
    }

    private fun capturePaymentDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme?.equals("banglamaster", ignoreCase = true) != true) return
        if (data.host?.equals("payment", ignoreCase = true) != true) return
        val candidate = listOf("transaction_id", "transactionId", "trx_id")
            .firstNotNullOfOrNull { key -> data.getQueryParameter(key)?.trim()?.takeIf { it.isNotEmpty() } }
            ?: return
        if (Regex("^[A-Za-z0-9_-]{4,64}$").matches(candidate)) {
            _pendingPaymentTxnId.value = candidate
        }
    }
}

@Composable
private fun BanglaMasterRoot(
    isDark: Boolean,
    language: AppLanguage,
    skySettings: SkySettings,
    pendingPaymentTxnId: String?,
    onConsumePaymentTxnId: () -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetSkyDuneCount: (Int) -> Unit,
    onSetSkySunAngle: (Float) -> Unit,
    onSetSkyPalette: (SkyPalette) -> Unit,
    onToggleLanguage: () -> Unit
) {
    val context = LocalContext.current
    var showSplash by remember { mutableStateOf(true) }
    var firebaseReady by remember(context) { mutableStateOf(isFirebaseReady(context)) }

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    if (!firebaseReady) {
        FirebaseSetupScreen(onRetry = { firebaseReady = isFirebaseReady(context) })
        return
    }

    FirebaseAuthGate(
        isDark = isDark,
        skySettings = skySettings,
        pendingPaymentTxnId = pendingPaymentTxnId,
        onConsumePaymentTxnId = onConsumePaymentTxnId,
        onSetDarkTheme = onSetDarkTheme,
        onSetSkyDuneCount = onSetSkyDuneCount,
        onSetSkySunAngle = onSetSkySunAngle,
        onSetSkyPalette = onSetSkyPalette,
        onToggleLanguage = onToggleLanguage
    )
}

@Composable
private fun FirebaseAuthGate(
    isDark: Boolean,
    skySettings: SkySettings,
    pendingPaymentTxnId: String?,
    onConsumePaymentTxnId: () -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetSkyDuneCount: (Int) -> Unit,
    onSetSkySunAngle: (Float) -> Unit,
    onSetSkyPalette: (SkyPalette) -> Unit,
    onToggleLanguage: () -> Unit
) {
    var currentUser by remember {
        mutableStateOf(
            try {
                Firebase.auth.currentUser
            } catch (_: Exception) {
                null
            }
        )
    }

    DisposableEffect(Unit) {
        val auth = try {
            Firebase.auth
        } catch (_: Exception) {
            null
        }
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth?.addAuthStateListener(listener)
        onDispose { auth?.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = try {
                    Firebase.auth.currentUser
                } catch (_: Exception) {
                    null
                }
            }
        )
    } else {
        key(user.uid) {
            AuthenticatedArenaApp(
                currentUserId = user.uid,
                currentUserEmail = user.email,
                isDark = isDark,
                skySettings = skySettings,
                pendingPaymentTxnId = pendingPaymentTxnId,
                onConsumePaymentTxnId = onConsumePaymentTxnId,
                onSetDarkTheme = onSetDarkTheme,
                onSetSkyDuneCount = onSetSkyDuneCount,
                onSetSkySunAngle = onSetSkySunAngle,
                onSetSkyPalette = onSetSkyPalette,
                onToggleLanguage = onToggleLanguage
            )
        }
    }
}

@Composable
private fun AuthenticatedArenaApp(
    currentUserId: String,
    currentUserEmail: String?,
    isDark: Boolean,
    skySettings: SkySettings,
    pendingPaymentTxnId: String?,
    onConsumePaymentTxnId: () -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetSkyDuneCount: (Int) -> Unit,
    onSetSkySunAngle: (Float) -> Unit,
    onSetSkyPalette: (SkyPalette) -> Unit,
    onToggleLanguage: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: BanglaMasterViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                BanglaMasterViewModel(
                    repository = BanglaMasterRepository(db),
                    v2Repo = V2Repository(db),
                    currentUserId = currentUserId,
                    rotationPlanRepo = RotationPlanRepository(db)
                )
            }
        }
    )

    val socialViewModel: SocialViewModel = viewModel(
        key = "social_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                SocialViewModel(SocialRepository(db), currentUserId)
            }
        }
    )

    val aiViewModel: AiCoachViewModel = viewModel(key = "ai_$currentUserId")

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val subScreen by viewModel.subScreen.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val showNotifications by viewModel.showNotifications.collectAsStateWithLifecycle()

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val registrationsState by viewModel.registrationsState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val topUpOrdersState by viewModel.topUpOrdersState.collectAsStateWithLifecycle()
    val videoPromosState by viewModel.videoPromosState.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val spinConfig by viewModel.spinConfig.collectAsStateWithLifecycle()
    val tutorialsConfig by viewModel.tutorialsConfig.collectAsStateWithLifecycle()
    val rulesConfig by viewModel.rulesConfig.collectAsStateWithLifecycle()
    LaunchedEffect(rulesConfig) {
        aiViewModel.updateLiveRulesContext(rulesConfig)
    }
    val gameModes by viewModel.gameModes.collectAsStateWithLifecycle()
    val tournaments by viewModel.tournaments.collectAsStateWithLifecycle()
    val topUpPackages by viewModel.topUpPackages.collectAsStateWithLifecycle()
    val publicLeaderboard by viewModel.publicLeaderboard.collectAsStateWithLifecycle()
    val teams by viewModel.teams.collectAsStateWithLifecycle()
    val myFairPlayReports by viewModel.myFairPlayReports.collectAsStateWithLifecycle()
    val mySupportTickets by viewModel.mySupportTickets.collectAsStateWithLifecycle()
    val supportMessages by viewModel.supportMessages.collectAsStateWithLifecycle()
    val missions by viewModel.missions.collectAsStateWithLifecycle()
    val myMissionClaims by viewModel.myMissionClaims.collectAsStateWithLifecycle()
    val myGiftBoxes by viewModel.myGiftBoxes.collectAsStateWithLifecycle()
    val myFreeTickets by viewModel.myFreeTickets.collectAsStateWithLifecycle()
    val rotationPlans by viewModel.rotationPlans.collectAsStateWithLifecycle()
    val isSavingRotationPlan by viewModel.isSavingRotationPlan.collectAsStateWithLifecycle()

    val isOwner = remember(currentUserEmail) { AdminConfig.isOwnerEmail(currentUserEmail) }
    val isAdmin by remember(viewModel, currentUserEmail) {
        viewModel.observeIsDelegatedAdmin(currentUserEmail)
    }.collectAsStateWithLifecycle(initialValue = isOwner)
    LaunchedEffect(isAdmin, context) {
        runCatching {
            if (isAdmin) {
                val shortcut = ShortcutInfoCompat.Builder(context, "bm_admin_portal")
                    .setShortLabel("BM Admin")
                    .setLongLabel("Bangla Master Admin App")
                    .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher))
                    .setIntent(
                        Intent(context, AdminPortalActivity::class.java).apply {
                            action = Intent.ACTION_VIEW
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        }
                    )
                    .build()
                ShortcutManagerCompat.pushDynamicShortcut(context, shortcut)
            } else {
                ShortcutManagerCompat.removeDynamicShortcuts(context, listOf("bm_admin_portal"))
            }
        }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    var inspectedPlayer by remember { mutableStateOf<PublicLeaderboardDoc?>(null) }
    var showSkyEditor by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val copyText: (String, String) -> Unit = { label, value ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
        scope.launch { snackbarHostState.showSnackbar("$label কপি হয়েছে: $value") }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val friends by socialViewModel.friends.collectAsStateWithLifecycle()
    val incomingRequests by socialViewModel.incomingRequests.collectAsStateWithLifecycle()
    val outgoingRequests by socialViewModel.outgoingRequests.collectAsStateWithLifecycle()
    val directChats by socialViewModel.directChats.collectAsStateWithLifecycle()
    val groupChats by socialViewModel.groups.collectAsStateWithLifecycle()
    val unreadChatCount by socialViewModel.unreadBadgeCount.collectAsStateWithLifecycle()
    val activeConversation by socialViewModel.activeConversation.collectAsStateWithLifecycle()
    val isUploadingSocial by socialViewModel.isUploading.collectAsStateWithLifecycle()
    val incomingCalls by socialViewModel.incomingCalls.collectAsStateWithLifecycle()
    val activeCallRoom by socialViewModel.activeCallRoom.collectAsStateWithLifecycle()
    var pendingCallAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val micOk = grants[Manifest.permission.RECORD_AUDIO] == true
        if (micOk) {
            pendingCallAction?.invoke()
        } else {
            scope.launch { snackbarHostState.showSnackbar("কলের জন্য মাইক্রোফোন অনুমতি প্রয়োজন।") }
        }
        pendingCallAction = null
    }

    val launchWithCallPermissions: (Boolean, () -> Unit) -> Unit = { needCamera, action ->
        val perms = buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (needCamera) add(Manifest.permission.CAMERA)
        }
        val allGranted = perms.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (allGranted) {
            action()
        } else {
            pendingCallAction = action
            callPermissionLauncher.launch(perms.toTypedArray())
        }
    }

    LaunchedEffect(currentUserId) {
        while (true) {
            viewModel.updatePresenceHeartbeat()
            socialViewModel.socialRepository.syncPublicPresence(currentUserId)
            nowMillis = System.currentTimeMillis()
            delay(60_000L)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(socialViewModel) {
        socialViewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val unreadNotificationsCount = remember(notifications) { notifications.count { it.unread } }
    var seededNotifStream by remember { mutableStateOf(false) }
    var seenNotifIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(notificationsState) {
        val loaded = (notificationsState as? UiState.Success)?.data ?: return@LaunchedEffect
        val currentIds = loaded.mapNotNull { it.id.takeIf { id -> id.isNotBlank() } }.toSet()
        if (!seededNotifStream) {
            seenNotifIds = currentIds
            seededNotifStream = true
        } else {
            loaded.forEach { n ->
                if (n.id.isNotBlank() && n.id !in seenNotifIds && n.unread) {
                    RoomNotificationHelper.showAdminOrRoomAlert(
                        context = context,
                        notifId = n.id.hashCode(),
                        title = n.title,
                        body = n.body,
                        category = n.category,
                        roomId = n.roomId,
                        roomPassword = n.roomPassword
                    )
                }
            }
            seenNotifIds = seenNotifIds + currentIds
        }
    }

    // Loading state while initial profile snapshot resolves
    if (profileState is UiState.Loading) {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    // Clear retry/offline state if Firestore profile fails to sync
    if (profileState is UiState.Error) {
        val errMsg = (profileState as UiState.Error).message
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "অনলাইন ডাটাবেজ সংযোগ সমস্যা",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "ইন্টারনেট সংযোগ চালু আছে কিনা দেখে আবার চেষ্টা করুন।\n($errMsg)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { viewModel.retrySync() },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("retry_sync_button")
                    ) {
                        Text("আবার চেষ্টা করুন (Retry)")
                    }
                    OutlinedButton(
                        onClick = { signOutUser(credentialManager, scope) },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("error_sign_out_button")
                    ) {
                        Text("লগআউট করুন (Sign Out)")
                    }
                }
            }
        }
        return
    }

    val profile = (profileState as? UiState.Success)?.data
    val registrations = (registrationsState as? UiState.Success)?.data.orEmpty()
    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    val topUpOrders = (topUpOrdersState as? UiState.Success)?.data.orEmpty()
    val videoPromos = (videoPromosState as? UiState.Success)?.data.orEmpty()

    // Server-backed Account Suspension / Ban Gate (non-admin players only)
    val acctStatus = profile?.accountStatus?.ifBlank { "ACTIVE" }?.uppercase() ?: "ACTIVE"
    val isTempSuspendActive = acctStatus == "SUSPENDED" &&
        (profile?.suspendedUntil == 0L || nowMillis < (profile?.suspendedUntil ?: 0L))
    if (profile != null && !isAdmin && (acctStatus == "BANNED" || isTempSuspendActive)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AnimatedSuspendCountdownCard(
                    status = acctStatus,
                    reason = profile.statusReason,
                    suspendedUntil = profile.suspendedUntil,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "User ID: ${profile.userId.ifBlank { profile.id }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { signOutUser(credentialManager, scope) },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("blocked_sign_out_button")
                ) {
                    Text("লগআউট করুন (Sign Out)", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    // Mandatory Post-Google Account Backup & Recovery Setup Gate
    if (profile != null && !profile.backupSetupDone) {
        BackupCredentialsScreen(
            profile = profile,
            isMandatoryGate = true,
            isBusy = isBusy,
            onCheckUsername = viewModel::checkUsernameAvailable,
            onSave = { username, pass, confirm, phone, email ->
                viewModel.saveBackupCredentials(username, pass, confirm, phone, email)
            }
        )
        return
    }

    // Mandatory Rules Signature Agreement Gate (re-appears whenever Admin updates rulesVersion)
    if (profile != null && (!profile.rulesAccepted || profile.acceptedRulesVersion < rulesConfig.rulesVersion)) {
        RulesAgreementScreen(
            defaultName = profile.displayName,
            isBusy = isBusy,
            rulesList = rulesConfig.appRules,
            rulesVersion = rulesConfig.rulesVersion,
            onAccept = { sig -> viewModel.acceptRulesWithSignature(sig) }
        )
        return
    }

    // Auto-verify RupantorPay deposit when returning via banglamaster://payment?transaction_id=...
    LaunchedEffect(pendingPaymentTxnId, profile?.userId) {
        val txnId = pendingPaymentTxnId?.trim().orEmpty()
        if (txnId.isNotEmpty() && profile != null) {
            onConsumePaymentTxnId()
            viewModel.verifyRupantorPayDeposit(txnId, "AUTO_RETURN") {
                viewModel.openSubScreen(SubScreen.History)
            }
        }
    }

    // Sub-screen routing
    if (subScreen != SubScreen.None) {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            when (val screen = subScreen) {
                SubScreen.Wallet -> WalletScreen(
                    profile = profile,
                    onBack = viewModel::closeSubScreen,
                    onAddMoneyClick = { viewModel.openSubScreen(SubScreen.AddMoney) },
                    onWithdrawClick = { viewModel.openSubScreen(SubScreen.Withdraw) },
                    onHistoryClick = { viewModel.openSubScreen(SubScreen.History) },
                    onSupportGuideClick = { viewModel.openSubScreen(SubScreen.SupportChat) }
                )
                SubScreen.AddMoney -> AddMoneyScreen(
                    profile = profile,
                    sendMoneyNumber = appSettings.sendMoneyNumber,
                    bkashNumber = appSettings.bkashNumber,
                    nagadNumber = appSettings.nagadNumber,
                    rocketNumber = appSettings.rocketNumber,
                    upayNumber = appSettings.upayNumber,
                    bkashEnabled = appSettings.bkashEnabled,
                    nagadEnabled = appSettings.nagadEnabled,
                    rocketEnabled = appSettings.rocketEnabled,
                    upayEnabled = appSettings.upayEnabled,
                    gatewayBaseUrl = appSettings.gatewayApiUrl,
                    isBusy = isBusy,
                    onBack = { viewModel.openSubScreen(SubScreen.Wallet) },
                    onHelpClick = { viewModel.openSubScreen(SubScreen.SupportChat) },
                    onSubmitDeposit = { amount, method, invoiceId, senderNumber, trxId ->
                        viewModel.submitDeposit(amount, method, invoiceId, senderNumber, trxId) {
                            viewModel.openSubScreen(SubScreen.History)
                        }
                    },
                    onVerifyRupantorPay = { txnId, invoiceId ->
                        viewModel.verifyRupantorPayDeposit(txnId, invoiceId) {
                            viewModel.openSubScreen(SubScreen.History)
                        }
                    },
                    onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
                SubScreen.Withdraw -> WithdrawScreen(
                    profile = profile,
                    minWithdraw = appSettings.minWithdraw,
                    bkashEnabled = appSettings.bkashEnabled,
                    nagadEnabled = appSettings.nagadEnabled,
                    rocketEnabled = appSettings.rocketEnabled,
                    upayEnabled = appSettings.upayEnabled,
                    isBusy = isBusy,
                    withdrawRules = rulesConfig.withdrawRules,
                    onBack = { viewModel.openSubScreen(SubScreen.Wallet) },
                    onSubmitWithdraw = { amount, method, accountNumber ->
                        viewModel.submitWithdraw(amount, method, accountNumber) {
                            viewModel.openSubScreen(SubScreen.History)
                        }
                    }
                )
                SubScreen.History -> HistoryScreen(
                    transactions = transactions,
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.VideoPromo -> VideoPromoScreen(
                    submissions = videoPromos,
                    isBusy = isBusy,
                    onBack = viewModel::closeSubScreen,
                    onSubmitUrl = { url -> viewModel.submitVideoPromo(url) }
                )
                SubScreen.Leaderboard -> LeaderboardScreen(
                    profile = profile,
                    publicPlayers = publicLeaderboard,
                    onBack = viewModel::closeSubScreen,
                    onPlayerClick = { inspectedPlayer = it }
                )
                SubScreen.Achievements -> AchievementsScreen(
                    profile = profile,
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.DailySpin -> DailySpinScreen(
                    spinConfig = spinConfig,
                    lastSpinDate = profile?.lastSpinDate.orEmpty(),
                    todayKey = viewModel.todayKey(),
                    isBusy = isBusy,
                    onClaimPrize = { seg -> viewModel.claimDailySpin(seg) },
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.InviteFriends -> InviteFriendsScreen(
                    profile = profile,
                    referralBonus = appSettings.referralBonus,
                    isBusy = isBusy,
                    onApplyCode = viewModel::applyReferralCode,
                    onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.AiHub -> AiHubScreen(
                    onSelectPersona = { p -> viewModel.openSubScreen(SubScreen.AiChat(p)) },
                    onBack = viewModel::closeSubScreen
                )
                is SubScreen.AiChat -> AiChatScreen(
                    persona = screen.persona,
                    aiViewModel = aiViewModel,
                    onBack = { viewModel.openSubScreen(SubScreen.AiHub) }
                )
                SubScreen.SupportChat -> SupportChatScreen(
                    messages = supportMessages,
                    onSendMessage = viewModel::sendSupportMessage,
                    onSendMedia = viewModel::sendSupportMediaMessage,
                    onToast = viewModel::showToast,
                    onOpenAiSupport = { viewModel.openSubScreen(SubScreen.AiChat(AiCoachPersona.RULES_SUPPORT)) },
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.TopUp -> TopUpScreen(
                    profile = profile,
                    topUpOrders = topUpOrders,
                    dynamicPackages = topUpPackages,
                    bkashNumber = appSettings.bkashNumber.ifBlank { appSettings.sendMoneyNumber },
                    nagadNumber = appSettings.nagadNumber.ifBlank { appSettings.sendMoneyNumber },
                    rocketNumber = appSettings.rocketNumber.ifBlank { appSettings.sendMoneyNumber },
                    upayNumber = appSettings.upayNumber.ifBlank { appSettings.sendMoneyNumber },
                    bkashEnabled = appSettings.bkashEnabled,
                    nagadEnabled = appSettings.nagadEnabled,
                    rocketEnabled = appSettings.rocketEnabled,
                    upayEnabled = appSettings.upayEnabled,
                    isBusy = isBusy,
                    onBack = viewModel::closeSubScreen,
                    onOrderTopUp = { pkg, uid, method, trxId ->
                        viewModel.orderTopUp(pkg, uid, method, trxId)
                    },
                    onAddMoneyClick = { viewModel.openSubScreen(SubScreen.AddMoney) },
                    onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
                SubScreen.DeveloperInfo -> DeveloperInfoScreen(onBack = viewModel::closeSubScreen)
                SubScreen.MyProfile -> MyProfileScreen(
                    profile = profile,
                    isBusy = isBusy,
                    onBack = viewModel::closeSubScreen,
                    onSaveExtended = { name, ign, uid, mobile, team, bio, status, photoUrl, bannerUrl, equippedTitle ->
                        viewModel.updateExtendedProfile(
                            displayName = name,
                            ign = ign,
                            ffUid = uid,
                            mobileNumber = mobile,
                            teamName = team,
                            bio = bio,
                            profileStatus = status,
                            photoUrl = photoUrl,
                            bannerUrl = bannerUrl,
                            equippedTitle = equippedTitle
                        ) {
                            viewModel.closeSubScreen()
                        }
                    },
                    onOpenBackupCredentials = { viewModel.openSubScreen(SubScreen.BackupCredentials) },
                    onToast = viewModel::showToast
                )
                SubScreen.BackupCredentials -> BackupCredentialsScreen(
                    profile = profile,
                    isMandatoryGate = false,
                    isBusy = isBusy,
                    onCheckUsername = viewModel::checkUsernameAvailable,
                    onSave = { username, pass, confirm, phone, email ->
                        viewModel.saveBackupCredentials(username, pass, confirm, phone, email) {
                            viewModel.closeSubScreen()
                        }
                    },
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.Gifts -> GiftsScreen(
                    giftBoxes = myGiftBoxes,
                    freeTickets = myFreeTickets,
                    isBusy = isBusy,
                    onOpenGiftBox = viewModel::openGiftBox,
                    onOpenRewards = { viewModel.openSubScreen(SubScreen.Rewards) },
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.Rewards -> RewardsScreen(
                    profile = profile,
                    settings = appSettings,
                    missions = missions,
                    claims = myMissionClaims,
                    unopenedGiftCount = myGiftBoxes.count { !it.opened },
                    isBusy = isBusy,
                    onClaimMission = viewModel::claimMission,
                    onOpenGifts = { viewModel.openSubScreen(SubScreen.Gifts) },
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.AppRules -> RulesAgreementScreen(
                    defaultName = profile?.displayName.orEmpty(),
                    isBusy = false,
                    rulesList = rulesConfig.appRules,
                    rulesVersion = rulesConfig.rulesVersion,
                    isViewOnly = true,
                    onBack = viewModel::closeSubScreen,
                    onAccept = {}
                )
                SubScreen.RotationPlanHub -> RotationPlanHubScreen(
                    savedPlans = rotationPlans,
                    onStartNewPlan = { map ->
                        val existingCount = rotationPlans.count { it.mapId.equals(map.id, ignoreCase = true) } + 1
                        viewModel.openSubScreen(
                            SubScreen.RotationPlanEditor(
                                planId = "${map.id}_${System.currentTimeMillis()}",
                                map = map,
                                initialTitle = "${map.displayName} PLAN #$existingCount",
                                initialAnnotations = emptyList(),
                                isNew = true
                            )
                        )
                    },
                    onOpenSavedPlan = { plan ->
                        viewModel.openSubScreen(
                            SubScreen.RotationPlanEditor(
                                planId = plan.planId,
                                map = plan.map,
                                initialTitle = plan.title,
                                initialAnnotations = plan.decodedAnnotations(),
                                isNew = false
                            )
                        )
                    },
                    onDeletePlan = viewModel::deleteRotationPlan,
                    onBack = viewModel::closeSubScreen
                )
                is SubScreen.RotationPlanEditor -> {
                    var createdOnServer by remember(screen.planId) { mutableStateOf(!screen.isNew) }
                    RotationPlanEditorScreen(
                        planId = screen.planId,
                        map = screen.map,
                        initialTitle = screen.initialTitle,
                        initialAnnotations = screen.initialAnnotations,
                        isSaving = isSavingRotationPlan,
                        onSavePlan = { title, items, isAuto ->
                            val isNewFlag = !createdOnServer
                            createdOnServer = true
                            viewModel.saveRotationPlan(
                                planId = screen.planId,
                                mapId = screen.map.id,
                                title = title,
                                annotations = items,
                                isNew = isNewFlag,
                                isAuto = isAuto
                            )
                        },
                        onToast = viewModel::showToast,
                        onBack = { viewModel.openSubScreen(SubScreen.RotationPlanHub) }
                    )
                }
                SubScreen.MissionsAndGifts -> MissionsAndGiftBoxScreen(
                    profile = profile,
                    settings = appSettings,
                    missions = missions,
                    claims = myMissionClaims,
                    giftBoxes = myGiftBoxes,
                    freeTickets = myFreeTickets,
                    isBusy = isBusy,
                    onClaimMission = viewModel::claimMission,
                    onOpenGiftBox = viewModel::openGiftBox,
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.AdminPanel -> {
                    LaunchedEffect(isAdmin) {
                        viewModel.closeSubScreen()
                        if (isAdmin) {
                            context.startActivity(
                                Intent(context, AdminPortalActivity::class.java).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                }
                            )
                        }
                    }
                }
                SubScreen.SeasonalRanking -> SeasonalRankingScreen(
                    profile = profile,
                    publicPlayers = publicLeaderboard,
                    teams = teams,
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.TeamRecruitment -> TeamRecruitmentScreen(
                    profile = profile,
                    teams = teams,
                    isBusy = isBusy,
                    onCreateTeam = { name, tag, bio -> viewModel.createSquadTeam(name, tag, bio) },
                    onJoinTeam = { team -> viewModel.joinSquadTeam(team) },
                    onLeaveTeam = { team -> viewModel.leaveSquadTeam(team) },
                    onToggleRecruiting = { id, rec -> viewModel.toggleTeamRecruiting(id, rec) },
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.ProProfile -> ProPlayerProfileScreen(
                    profile = profile,
                    registrations = registrations,
                    xpPerLevel = appSettings.xpPerLevel,
                    levelUpRewardBdt = appSettings.levelUpRewardBdt,
                    onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    onOpenAchievements = { viewModel.openSubScreen(SubScreen.Achievements) },
                    onOpenFairPlay = { viewModel.openSubScreen(SubScreen.FairPlayReport) },
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.FairPlayReport -> FairPlayReportScreen(
                    profile = profile,
                    reports = myFairPlayReports,
                    isBusy = isBusy,
                    fairPlayRules = rulesConfig.fairPlayRules,
                    onSubmit = { sUid, sIgn, mTitle, cat, desc, mFee, mTime, mDate, proofUrl ->
                        viewModel.submitFairPlayReport(
                            suspectUid = sUid,
                            suspectIgn = sIgn,
                            matchTitle = mTitle,
                            category = cat,
                            description = desc,
                            matchFee = mFee,
                            matchTime = mTime,
                            matchDate = mDate,
                            evidenceUrl = proofUrl
                        )
                    },
                    onToast = viewModel::showToast,
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.SupportTickets -> SupportTicketsScreen(
                    tickets = mySupportTickets,
                    isBusy = isBusy,
                    onSubmit = { cat, subject, msg -> viewModel.submitSupportTicket(cat, subject, msg) },
                    onBack = viewModel::closeSubScreen
                )
                is SubScreen.ModeMatches -> ModeMatchesScreen(
                    mode = screen.mode,
                    allTournaments = tournaments,
                    registrations = registrations,
                    onTournamentClick = { t -> viewModel.openSubScreen(SubScreen.MatchDetail(t)) },
                    onBack = viewModel::closeSubScreen,
                    matchAutoDeleteMinutes = appSettings.matchAutoDeleteMinutes,
                    rulesConfig = rulesConfig
                )
                is SubScreen.CategoryMatches -> CategoryMatchesScreen(
                    category = screen.category,
                    registrations = registrations,
                    onBack = viewModel::closeSubScreen,
                    onTournamentClick = { tournament ->
                        viewModel.openSubScreen(SubScreen.MatchDetail(tournament))
                    }
                )
                is SubScreen.MatchDetail -> {
                    val roster by remember(screen.tournament.id) {
                        viewModel.observeMatchRoster(screen.tournament.id)
                    }.collectAsStateWithLifecycle(initialValue = emptyList())
                    MatchDetailScreen(
                        tournament = screen.tournament,
                        registration = registrations.firstOrNull { it.tournamentId == screen.tournament.id },
                        profile = profile,
                        isBusy = isBusy,
                        onBack = viewModel::closeSubScreen,
                        onJoinConfirm = { ign, ffUid, slot, teamMode, teammates, freeTicketId ->
                            viewModel.joinTournament(
                                tournament = screen.tournament,
                                ign = ign,
                                ffUid = ffUid,
                                slotNumber = slot,
                                teamMode = teamMode,
                                teammates = teammates,
                                freeTicketId = freeTicketId
                            )
                        },
                        onGoToWallet = { viewModel.openSubScreen(SubScreen.AddMoney) },
                        onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        roster = roster,
                        freeTickets = myFreeTickets,
                        rulesConfig = rulesConfig,
                        onPlayerClick = { inspectedPlayer = it }
                    )
                }
                SubScreen.None -> Unit
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            )
        }
    } else {
        // Main 5-Tab Frosted Shell + Live Liquid Glass Day/Night Desert Sky Background
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 700.dp

            LiquidGlassSkyBackground(
                sky = skySettings,
                modifier = Modifier.fillMaxSize()
            )

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useNavRail) {
                        BanglaMasterBottomBar(
                            selectedTab = selectedTab,
                            onSelectTab = viewModel::selectTab,
                            unreadChatCount = unreadChatCount
                        )
                    }
                }
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail) {
                        BanglaMasterNavRail(
                            selectedTab = selectedTab,
                            onSelectTab = viewModel::selectTab,
                            unreadChatCount = unreadChatCount
                        )
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            BanglaMasterTopBar(
                                walletBalance = profile?.walletBalance ?: 0L,
                                unreadNotificationsCount = unreadNotificationsCount,
                                onNotificationsClick = { viewModel.setNotificationsVisible(true) },
                                onToggleTheme = { onSetDarkTheme(!isDark) },
                                onLeaderboardClick = { viewModel.openSubScreen(SubScreen.Leaderboard) },
                                onWalletClick = { viewModel.openSubScreen(SubScreen.Wallet) },
                                onOpenSkyEditor = { showSkyEditor = true }
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                when (selectedTab) {
                                    AppTab.HOME -> HomeScreen(
                                        modes = gameModes,
                                        tournaments = tournaments,
                                        tutorials = tutorialsConfig.items,
                                        winnersTickerText = appSettings.winnersTickerText,
                                        spinReady = profile?.lastSpinDate != viewModel.todayKey(),
                                        spinEnabled = spinConfig.enabled,
                                        bottomPadding = innerPadding,
                                        onModeClick = { mode -> viewModel.openSubScreen(SubScreen.ModeMatches(mode)) },
                                        onDailySpinClick = { viewModel.openSubScreen(SubScreen.DailySpin) },
                                        onAiHubClick = { viewModel.openSubScreen(SubScreen.AiHub) },
                                        onTopUpClick = { viewModel.openSubScreen(SubScreen.TopUp) },
                                        onSeasonalRankingClick = { viewModel.openSubScreen(SubScreen.SeasonalRanking) },
                                        onSquadsClick = { viewModel.openSubScreen(SubScreen.TeamRecruitment) },
                                        onProProfileClick = { viewModel.openSubScreen(SubScreen.ProProfile) },
                                        onFairPlayClick = { viewModel.openSubScreen(SubScreen.FairPlayReport) },
                                        onTicketsClick = { viewModel.openSubScreen(SubScreen.SupportTickets) },
                                        onMissionsClick = { viewModel.openSubScreen(SubScreen.Rewards) },
                                        onGiftsClick = { viewModel.openSubScreen(SubScreen.Gifts) },
                                        onRewardsClick = { viewModel.openSubScreen(SubScreen.Rewards) },
                                        onRotationPlanClick = { viewModel.openSubScreen(SubScreen.RotationPlanHub) },
                                        unopenedGiftCount = myGiftBoxes.count { !it.opened },
                                        topBannerUrl = appSettings.topBannerUrl,
                                        topBannerLink = appSettings.topBannerLink,
                                        matchAutoDeleteMinutes = appSettings.matchAutoDeleteMinutes
                                    )
                                    AppTab.MY_MATCHES -> MyMatchesScreen(
                                        registrations = registrations,
                                        onTournamentClick = { tournament ->
                                            viewModel.openSubScreen(SubScreen.MatchDetail(tournament))
                                        },
                                        onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                                    )
                                    AppTab.CHAT -> ChatHubScreen(
                                        currentUserId = currentUserId,
                                        myProfile = profile,
                                        allPlayers = publicLeaderboard,
                                        directChats = directChats,
                                        friends = friends,
                                        incomingRequests = incomingRequests,
                                        outgoingRequests = outgoingRequests,
                                        groups = groupChats,
                                        bottomPadding = innerPadding,
                                        onOpenDirect = { peerUid, peerName, peerPhoto ->
                                            socialViewModel.openDirectWith(peerUid, peerName, peerPhoto)
                                        },
                                        onOpenGroup = { grp ->
                                            socialViewModel.openConversation(ActiveConversation.Group(grp))
                                        },
                                        onVisitPlayer = { inspectedPlayer = it },
                                        onSendFriendRequest = { target ->
                                            profile?.let { socialViewModel.sendFriendRequest(it, target) }
                                        },
                                        onAcceptRequest = { req ->
                                            profile?.let { socialViewModel.acceptFriendRequest(req, it) }
                                        },
                                        onDeclineRequest = { reqId -> socialViewModel.declineFriendRequest(reqId) },
                                        onRemoveFriend = { fUid -> socialViewModel.removeFriend(fUid) },
                                        onCreateGroup = { name, desc, members ->
                                            profile?.let {
                                                socialViewModel.createGroup(it, name, desc, members) { created ->
                                                    socialViewModel.openConversation(ActiveConversation.Group(created))
                                                }
                                            }
                                        },
                                        onStartDirectCall = { peerUid, peerName, callType ->
                                            val me = profile ?: return@ChatHubScreen
                                            launchWithCallPermissions(callType == "VIDEO") {
                                                socialViewModel.startCall(me, callType, "DIRECT", peerName, listOf(peerUid))
                                            }
                                        },
                                        onStartGroupCall = { grp, callType ->
                                            val me = profile ?: return@ChatHubScreen
                                            launchWithCallPermissions(callType == "VIDEO") {
                                                socialViewModel.startCall(me, callType, "GROUP", grp.name, grp.memberUids)
                                            }
                                        }
                                    )
                                    AppTab.RESULTS -> ResultsScreen(
                                        onEmptyChipTap = { msg -> viewModel.showToast(msg) },
                                        onOpenSeasonalRanking = { viewModel.openSubScreen(SubScreen.SeasonalRanking) }
                                    )
                                    AppTab.PROFILE -> ProfileScreen(
                                        profile = profile,
                                        isAdmin = isAdmin,
                                        referralBonus = appSettings.referralBonus,
                                        xpPerLevel = appSettings.xpPerLevel,
                                        levelUpRewardBdt = appSettings.levelUpRewardBdt,
                                        unopenedGiftCount = myGiftBoxes.count { !it.opened },
                                        allPlayers = publicLeaderboard,
                                        isUploadingMedia = isUploadingSocial,
                                        bottomPadding = innerPadding,
                                        onToggleTheme = onSetDarkTheme,
                                        onToggleLanguage = onToggleLanguage,
                                        onAdminPanelClick = {
                                            context.startActivity(
                                                Intent(context, AdminPortalActivity::class.java).apply {
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                                }
                                            )
                                        },
                                        onWalletClick = { viewModel.openSubScreen(SubScreen.Wallet) },
                                        onAddMoneyClick = { viewModel.openSubScreen(SubScreen.AddMoney) },
                                        onWithdrawClick = { viewModel.openSubScreen(SubScreen.Withdraw) },
                                        onHistoryClick = { viewModel.openSubScreen(SubScreen.History) },
                                        onMyProfileClick = { viewModel.openSubScreen(SubScreen.MyProfile) },
                                        onInviteClick = { viewModel.openSubScreen(SubScreen.InviteFriends) },
                                        onVideoPromoClick = { viewModel.openSubScreen(SubScreen.VideoPromo) },
                                        onDailySpinClick = { viewModel.openSubScreen(SubScreen.DailySpin) },
                                        onAiHubClick = { viewModel.openSubScreen(SubScreen.AiHub) },
                                        onTopUpClick = { viewModel.openSubScreen(SubScreen.TopUp) },
                                        onLeaderboardClick = { viewModel.openSubScreen(SubScreen.Leaderboard) },
                                        onAchievementsClick = { viewModel.openSubScreen(SubScreen.Achievements) },
                                        onDeveloperClick = { viewModel.openSubScreen(SubScreen.DeveloperInfo) },
                                        onSignOut = { signOutUser(credentialManager, scope) },
                                        onProProfileClick = { viewModel.openSubScreen(SubScreen.ProProfile) },
                                        onSquadsClick = { viewModel.openSubScreen(SubScreen.TeamRecruitment) },
                                        onSeasonalRankingClick = { viewModel.openSubScreen(SubScreen.SeasonalRanking) },
                                        onFairPlayClick = { viewModel.openSubScreen(SubScreen.FairPlayReport) },
                                        onTicketsClick = { viewModel.openSubScreen(SubScreen.SupportTickets) },
                                        onGiftsClick = { viewModel.openSubScreen(SubScreen.Gifts) },
                                        onRewardsClick = { viewModel.openSubScreen(SubScreen.Rewards) },
                                        onUploadPhoto = { uri -> socialViewModel.uploadProfilePhoto(context, uri) },
                                        onUploadBanner = { uri -> socialViewModel.uploadProfileBanner(context, uri) },
                                        onUpdateStatus = { st -> socialViewModel.updateStatus(st) },
                                        onUpdateBio = { bio -> socialViewModel.updateBio(bio) },
                                        onCopyUserId = { id -> copyText("User ID", id) },
                                        onVisitPlayer = { target -> inspectedPlayer = target },
                                        onOpenSkyEditor = { showSkyEditor = true },
                                        onOpenAppRules = { viewModel.openSubScreen(SubScreen.AppRules) },
                                        onRotationPlanClick = { viewModel.openSubScreen(SubScreen.RotationPlanHub) }
                                    )
                                }
                            }
                        }

                        // Glowing Floating SUPPORT Button synced to live SupportChatScreen
                        SupportFloatingButton(
                            onClick = { viewModel.openSubScreen(SubScreen.SupportChat) },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(
                                    end = 14.dp,
                                    bottom = if (useNavRail) 20.dp else innerPadding.calculateBottomPadding() + 18.dp
                                )
                        )
                    }
                }
            }
        }
    }

    if (showSkyEditor) {
        LiquidGlassSkyEditorDialog(
            sky = skySettings,
            onUpdateDark = onSetDarkTheme,
            onUpdateDuneCount = onSetSkyDuneCount,
            onUpdateSunAngle = onSetSkySunAngle,
            onUpdatePalette = onSetSkyPalette,
            onDismiss = { showSkyEditor = false }
        )
    }

    if (showNotifications) {
        NotificationsSheet(
            notifications = notifications,
            onDismiss = { viewModel.setNotificationsVisible(false) },
            onNotificationClick = { notif ->
                viewModel.markNotificationRead(notif.id)
                when {
                    notif.category.equals("GIFT", ignoreCase = true) ||
                        notif.title.contains("গিফট", ignoreCase = true) ||
                        notif.body.contains("গিফট বক্স", ignoreCase = true) -> {
                        viewModel.setNotificationsVisible(false)
                        viewModel.openSubScreen(SubScreen.Gifts)
                    }
                    notif.category.equals("REWARD", ignoreCase = true) ||
                        notif.category.equals("BADGE", ignoreCase = true) -> {
                        viewModel.setNotificationsVisible(false)
                        viewModel.openSubScreen(SubScreen.Rewards)
                    }
                    notif.category.equals("SPIN", ignoreCase = true) -> {
                        viewModel.setNotificationsVisible(false)
                        viewModel.openSubScreen(SubScreen.DailySpin)
                    }
                    notif.category == "ROOM" || notif.tournamentId.isNotBlank() -> {
                        viewModel.setNotificationsVisible(false)
                        viewModel.selectTab(AppTab.MY_MATCHES)
                    }
                }
            },
            onOpenGifts = {
                viewModel.setNotificationsVisible(false)
                viewModel.openSubScreen(SubScreen.Gifts)
            },
            onOpenRewards = {
                viewModel.setNotificationsVisible(false)
                viewModel.openSubScreen(SubScreen.Rewards)
            },
            onDeleteNotification = { notif -> viewModel.deleteNotification(notif.id) },
            onCopyText = copyText
        )
    }

    inspectedPlayer?.let { target ->
        val fState = when {
            target.userId == currentUserId -> VisitFriendState.SELF
            friends.any { (it.friendUid.ifBlank { it.userId }) == target.userId } -> VisitFriendState.FRIEND
            incomingRequests.any { it.fromUid == target.userId } -> VisitFriendState.INCOMING_PENDING
            outgoingRequests.any { it.toUid == target.userId } -> VisitFriendState.OUTGOING_PENDING
            else -> VisitFriendState.NONE
        }
        val targetName = target.ign.ifBlank { target.displayName.ifBlank { "Player" } }
        PublicProfileSheet(
            player = target,
            friendState = fState,
            xpPerLevel = appSettings.xpPerLevel,
            levelUpRewardBdt = appSettings.levelUpRewardBdt,
            onDismiss = { inspectedPlayer = null },
            onAddFriend = {
                profile?.let { socialViewModel.sendFriendRequest(it, target) }
            },
            onAcceptFriend = {
                val req = incomingRequests.firstOrNull { it.fromUid == target.userId }
                if (req != null && profile != null) socialViewModel.acceptFriendRequest(req, profile)
            },
            onMessage = {
                inspectedPlayer = null
                socialViewModel.openDirectWith(target.userId, targetName, target.photoUrl)
            },
            onAudioCall = {
                val me = profile ?: return@PublicProfileSheet
                inspectedPlayer = null
                launchWithCallPermissions(false) {
                    socialViewModel.startCall(me, "AUDIO", "DIRECT", targetName, listOf(target.userId))
                }
            },
            onVideoCall = {
                val me = profile ?: return@PublicProfileSheet
                inspectedPlayer = null
                launchWithCallPermissions(true) {
                    socialViewModel.startCall(me, "VIDEO", "DIRECT", targetName, listOf(target.userId))
                }
            },
            onReport = {
                inspectedPlayer = null
                viewModel.openSubScreen(SubScreen.FairPlayReport)
            },
            onCopyId = { id -> copyText("User ID", id) }
        )
    }

    // Active 1-on-1 / Group / Admin HQ Conversation Overlay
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

    // Global Incoming Call Overlay (when no active call is open)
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

    // Full-Bleed Active WebRTC Call Screen (with Video Grid & Screen Sharing)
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
