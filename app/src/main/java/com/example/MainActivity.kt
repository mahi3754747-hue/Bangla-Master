package com.example

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
import com.example.data.PreferencesManager
import com.example.data.PublicLeaderboardDoc
import com.example.data.UiState
import com.example.data.V2Repository
import com.example.ui.AdminViewModel
import com.example.ui.AiCoachPersona
import com.example.ui.AiCoachViewModel
import com.example.ui.AppTab
import com.example.ui.BanglaMasterViewModel
import com.example.ui.SubScreen
import com.example.ui.components.AnimatedSuspendCountdownCard
import com.example.ui.components.BanglaMasterBottomBar
import com.example.ui.components.BanglaMasterNavRail
import com.example.ui.components.BanglaMasterTopBar
import com.example.ui.components.SupportFloatingButton
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AddMoneyScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.AiHubScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BackupCredentialsScreen
import com.example.ui.screens.CategoryMatchesScreen
import com.example.ui.screens.DailySpinScreen
import com.example.ui.screens.DeveloperInfoScreen
import com.example.ui.screens.FairPlayReportScreen
import com.example.ui.screens.FirebaseSetupScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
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
import com.example.ui.screens.RulesAgreementScreen
import com.example.ui.screens.SeasonalRankingScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SupportChatScreen
import com.example.ui.screens.SupportTicketsScreen
import com.example.ui.screens.TeamRecruitmentScreen
import com.example.ui.screens.TopUpScreen
import com.example.ui.screens.VideoPromoScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.BanglaMasterTheme
import com.example.util.RoomNotificationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent BEFORE Compose UI, ViewModels, or Firebase ops.
        configureAppCheck(this, intent)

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
            val scope = rememberCoroutineScope()

            BanglaMasterTheme(darkTheme = isDark, language = language) {
                BanglaMasterRoot(
                    isDark = isDark,
                    language = language,
                    onSetDarkTheme = { enabled -> scope.launch { prefs.setDarkTheme(enabled) } },
                    onToggleLanguage = {
                        val next = if (language == AppLanguage.ENGLISH) AppLanguage.BANGLA else AppLanguage.ENGLISH
                        scope.launch { prefs.setLanguage(next) }
                    }
                )
            }
        }
    }
}

@Composable
private fun BanglaMasterRoot(
    isDark: Boolean,
    language: AppLanguage,
    onSetDarkTheme: (Boolean) -> Unit,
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
        onSetDarkTheme = onSetDarkTheme,
        onToggleLanguage = onToggleLanguage
    )
}

@Composable
private fun FirebaseAuthGate(
    isDark: Boolean,
    onSetDarkTheme: (Boolean) -> Unit,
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
                onSetDarkTheme = onSetDarkTheme,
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
    onSetDarkTheme: (Boolean) -> Unit,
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
                    currentUserId = currentUserId
                )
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
    val gameModes by viewModel.gameModes.collectAsStateWithLifecycle()
    val tournaments by viewModel.tournaments.collectAsStateWithLifecycle()
    val publicLeaderboard by viewModel.publicLeaderboard.collectAsStateWithLifecycle()
    val teams by viewModel.teams.collectAsStateWithLifecycle()
    val myFairPlayReports by viewModel.myFairPlayReports.collectAsStateWithLifecycle()
    val mySupportTickets by viewModel.mySupportTickets.collectAsStateWithLifecycle()
    val supportMessages by viewModel.supportMessages.collectAsStateWithLifecycle()
    val missions by viewModel.missions.collectAsStateWithLifecycle()
    val myMissionClaims by viewModel.myMissionClaims.collectAsStateWithLifecycle()
    val myGiftBoxes by viewModel.myGiftBoxes.collectAsStateWithLifecycle()
    val myFreeTickets by viewModel.myFreeTickets.collectAsStateWithLifecycle()

    val isOwner = remember(currentUserEmail) { AdminConfig.isOwnerEmail(currentUserEmail) }
    val isAdmin by remember(viewModel, currentUserEmail) {
        viewModel.observeIsDelegatedAdmin(currentUserEmail)
    }.collectAsStateWithLifecycle(initialValue = isOwner)
    val snackbarHostState = remember { SnackbarHostState() }
    var inspectedPlayer by remember { mutableStateOf<PublicLeaderboardDoc?>(null) }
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

    LaunchedEffect(currentUserId) {
        while (true) {
            viewModel.updatePresenceHeartbeat()
            nowMillis = System.currentTimeMillis()
            delay(60_000L)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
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
                    if (n.category == "ROOM" || n.roomId.isNotBlank() || n.roomPassword.isNotBlank()) {
                        RoomNotificationHelper.showRoomAlert(
                            context = context,
                            notifId = n.id.hashCode(),
                            title = n.title,
                            body = n.body,
                            roomId = n.roomId,
                            roomPassword = n.roomPassword
                        )
                    }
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

    // Mandatory First-Launch Rules Signature Agreement Gate (with Bengali/English TTS)
    if (profile != null && !profile.rulesAccepted) {
        RulesAgreementScreen(
            defaultName = profile.displayName,
            isBusy = isBusy,
            rulesList = rulesConfig.appRules,
            onAccept = { sig -> viewModel.acceptRulesWithSignature(sig) }
        )
        return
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
                    isBusy = isBusy,
                    onBack = { viewModel.openSubScreen(SubScreen.Wallet) },
                    onHelpClick = { viewModel.openSubScreen(SubScreen.SupportChat) },
                    onSubmitDeposit = { amount, method, invoiceId, senderNumber, trxId ->
                        viewModel.submitDeposit(amount, method, invoiceId, senderNumber, trxId) {
                            viewModel.openSubScreen(SubScreen.History)
                        }
                    },
                    onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
                SubScreen.Withdraw -> WithdrawScreen(
                    profile = profile,
                    minWithdraw = appSettings.minWithdraw,
                    isBusy = isBusy,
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
                    bkashNumber = appSettings.bkashNumber.ifBlank { appSettings.sendMoneyNumber },
                    nagadNumber = appSettings.nagadNumber.ifBlank { appSettings.sendMoneyNumber },
                    rocketNumber = appSettings.rocketNumber.ifBlank { appSettings.sendMoneyNumber },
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
                    if (isAdmin) {
                        val adminViewModel: AdminViewModel = viewModel(
                            key = "admin_$currentUserId",
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY])
                                    val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                                    AdminViewModel(AdminRepository(db), V2Repository(db))
                                }
                            }
                        )
                        LaunchedEffect(adminViewModel) {
                            adminViewModel.events.collect { msg ->
                                snackbarHostState.showSnackbar(msg)
                            }
                        }
                        AdminPanelScreen(
                            adminViewModel = adminViewModel,
                            adminProfile = profile,
                            isOwner = isOwner,
                            currentSettings = appSettings,
                            currentSpin = spinConfig,
                            currentTutorials = tutorialsConfig,
                            onBack = viewModel::closeSubScreen,
                            onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                    } else {
                        LaunchedEffect(Unit) { viewModel.closeSubScreen() }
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
                    onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    onOpenAchievements = { viewModel.openSubScreen(SubScreen.Achievements) },
                    onOpenFairPlay = { viewModel.openSubScreen(SubScreen.FairPlayReport) },
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.FairPlayReport -> FairPlayReportScreen(
                    reports = myFairPlayReports,
                    isBusy = isBusy,
                    onSubmit = { sUid, sIgn, mTitle, cat, desc ->
                        viewModel.submitFairPlayReport(sUid, sIgn, mTitle, cat, desc)
                    },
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
                    matchAutoDeleteMinutes = appSettings.matchAutoDeleteMinutes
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
        // Main 4-Tab Frosted Shell + Glowing Floating SUPPORT Button
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val useNavRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useNavRail) {
                        BanglaMasterBottomBar(
                            selectedTab = selectedTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail) {
                        BanglaMasterNavRail(
                            selectedTab = selectedTab,
                            onSelectTab = viewModel::selectTab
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
                                onWalletClick = { viewModel.openSubScreen(SubScreen.Wallet) }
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
                                        onMissionsClick = { viewModel.openSubScreen(SubScreen.MissionsAndGifts) },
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
                                    AppTab.RESULTS -> ResultsScreen(
                                        onEmptyChipTap = { msg -> viewModel.showToast(msg) },
                                        onOpenSeasonalRanking = { viewModel.openSubScreen(SubScreen.SeasonalRanking) }
                                    )
                                    AppTab.PROFILE -> ProfileScreen(
                                        profile = profile,
                                        isAdmin = isAdmin,
                                        referralBonus = appSettings.referralBonus,
                                        bottomPadding = innerPadding,
                                        onToggleTheme = onSetDarkTheme,
                                        onToggleLanguage = onToggleLanguage,
                                        onAdminPanelClick = { viewModel.openSubScreen(SubScreen.AdminPanel) },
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
                                        onTicketsClick = { viewModel.openSubScreen(SubScreen.SupportTickets) }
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

    if (showNotifications) {
        NotificationsSheet(
            notifications = notifications,
            onDismiss = { viewModel.setNotificationsVisible(false) },
            onNotificationClick = { notif ->
                viewModel.markNotificationRead(notif.id)
                if (notif.category == "ROOM" || notif.tournamentId.isNotBlank()) {
                    viewModel.setNotificationsVisible(false)
                    viewModel.selectTab(AppTab.MY_MATCHES)
                }
            },
            onDeleteNotification = { notif -> viewModel.deleteNotification(notif.id) },
            onCopyText = copyText
        )
    }

    inspectedPlayer?.let { target ->
        PublicProfileSheet(
            player = target,
            onDismiss = { inspectedPlayer = null }
        )
    }
}
