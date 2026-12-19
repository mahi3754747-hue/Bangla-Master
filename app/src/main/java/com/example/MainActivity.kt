package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.AdminConfig
import com.example.data.AdminRepository
import com.example.data.BanglaMasterRepository
import com.example.data.UiState
import com.example.ui.AdminViewModel
import com.example.ui.AppTab
import com.example.ui.BanglaMasterViewModel
import com.example.ui.SubScreen
import com.example.ui.components.BanglaMasterBottomBar
import com.example.ui.components.BanglaMasterNavRail
import com.example.ui.components.BanglaMasterTopBar
import com.example.ui.components.BonusAnnouncementDialog
import com.example.ui.components.SupportFloatingButton
import com.example.ui.components.SupportGuideSheet
import com.example.ui.screens.AddMoneyScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CategoryMatchesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.MyProfileScreen
import com.example.ui.screens.NotificationsSheet
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.TopUpScreen
import com.example.ui.screens.VideoPromoScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.BanglaMasterTheme
import com.example.ui.theme.DarkShell
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            BanglaMasterTheme {
                BanglaMasterRoot()
            }
        }
    }
}

@Composable
private fun BanglaMasterRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedArenaApp(
                currentUserId = user.uid,
                currentUserEmail = user.email
            )
        }
    }
}

@Composable
private fun AuthenticatedArenaApp(
    currentUserId: String,
    currentUserEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: BanglaMasterViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                BanglaMasterViewModel(
                    repository = BanglaMasterRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val subScreen by viewModel.subScreen.collectAsStateWithLifecycle()
    val showBonusPopup by viewModel.showBonusPopup.collectAsStateWithLifecycle()
    val showNotifications by viewModel.showNotifications.collectAsStateWithLifecycle()
    val showSupportSheet by viewModel.showSupportSheet.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val registrationsState by viewModel.registrationsState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val topUpOrdersState by viewModel.topUpOrdersState.collectAsStateWithLifecycle()
    val videoPromosState by viewModel.videoPromosState.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    val isAdmin = remember(currentUserEmail) { AdminConfig.isAdminEmail(currentUserEmail) }

    val profile = (profileState as? UiState.Success)?.data
    val registrations = (registrationsState as? UiState.Success)?.data.orEmpty()
    val transactions = (transactionsState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val topUpOrders = (topUpOrdersState as? UiState.Success)?.data.orEmpty()
    val videoPromos = (videoPromosState as? UiState.Success)?.data.orEmpty()
    val unreadCount = notifications.count { it.unread }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Sub-screen routing with Snackbars
    if (subScreen != SubScreen.None) {
        Box(modifier = Modifier.fillMaxSize().background(DarkShell)) {
            when (val screen = subScreen) {
                SubScreen.Wallet -> WalletScreen(
                    profile = profile,
                    onBack = viewModel::closeSubScreen,
                    onAddMoneyClick = { viewModel.openSubScreen(SubScreen.AddMoney) },
                    onWithdrawClick = { viewModel.openSubScreen(SubScreen.Withdraw) },
                    onHistoryClick = { viewModel.openSubScreen(SubScreen.History) },
                    onSupportGuideClick = { viewModel.setSupportVisible(true) }
                )
                SubScreen.AddMoney -> AddMoneyScreen(
                    profile = profile,
                    sendMoneyNumber = appSettings.sendMoneyNumber,
                    isBusy = isBusy,
                    onBack = { viewModel.openSubScreen(SubScreen.Wallet) },
                    onHelpClick = { viewModel.setSupportVisible(true) },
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
                    onBack = viewModel::closeSubScreen
                )
                SubScreen.MyProfile -> MyProfileScreen(
                    profile = profile,
                    isBusy = isBusy,
                    onBack = viewModel::closeSubScreen,
                    onSave = { name, ign, uid, mobile, team ->
                        viewModel.updateProfile(name, ign, uid, mobile, team) {
                            viewModel.closeSubScreen()
                        }
                    }
                )
                SubScreen.AdminPanel -> {
                    if (isAdmin) {
                        val adminViewModel: AdminViewModel = viewModel(
                            key = "admin_$currentUserId",
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY])
                                    val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                                    AdminViewModel(AdminRepository(db))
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
                            currentSettings = appSettings,
                            onBack = viewModel::closeSubScreen,
                            onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                    } else {
                        LaunchedEffect(Unit) { viewModel.closeSubScreen() }
                    }
                }
                is SubScreen.CategoryMatches -> CategoryMatchesScreen(
                    category = screen.category,
                    registrations = registrations,
                    onBack = viewModel::closeSubScreen,
                    onTournamentClick = { tournament ->
                        viewModel.openSubScreen(SubScreen.MatchDetail(tournament))
                    }
                )
                is SubScreen.MatchDetail -> MatchDetailScreen(
                    tournament = screen.tournament,
                    registration = registrations.firstOrNull { it.tournamentId == screen.tournament.id },
                    profile = profile,
                    isBusy = isBusy,
                    onBack = viewModel::closeSubScreen,
                    onJoinConfirm = { ign, ffUid, slot ->
                        viewModel.joinTournament(screen.tournament, ign, ffUid, slot) {}
                    },
                    onGoToWallet = { viewModel.openSubScreen(SubScreen.AddMoney) },
                    onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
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
        // Main 5-Tab Shell with white bottom bar, raised center Topup button, and Support FAB
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkShell)
        ) {
            val useNavRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = DarkShell,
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
                            if (selectedTab == AppTab.PLAY || selectedTab == AppTab.TOPUP) {
                                BanglaMasterTopBar(
                                    walletBalance = profile?.walletBalance ?: 0L,
                                    unreadCount = unreadCount,
                                    onWalletClick = { viewModel.openSubScreen(SubScreen.Wallet) },
                                    onNotificationsClick = { viewModel.setNotificationsVisible(true) },
                                    onSupportClick = { viewModel.setSupportVisible(true) }
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                when (selectedTab) {
                                    AppTab.PLAY -> HomeScreen(
                                        registrations = registrations,
                                        marqueeText = appSettings.marqueeText,
                                        onCategoryClick = { category ->
                                            viewModel.openSubScreen(SubScreen.CategoryMatches(category))
                                        },
                                        onTournamentClick = { tournament ->
                                            viewModel.openSubScreen(SubScreen.MatchDetail(tournament))
                                        },
                                        onOpenTopUp = { viewModel.selectTab(AppTab.TOPUP) },
                                        onOpenVideoPromo = { viewModel.openSubScreen(SubScreen.VideoPromo) },
                                        onOpenLeaderboard = { viewModel.openSubScreen(SubScreen.Leaderboard) }
                                    )
                                    AppTab.MY_MATCHES -> MyMatchesScreen(
                                        registrations = registrations,
                                        onTournamentClick = { tournament ->
                                            viewModel.openSubScreen(SubScreen.MatchDetail(tournament))
                                        },
                                        onCopyMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                                    )
                                    AppTab.TOPUP -> TopUpScreen(
                                        profile = profile,
                                        topUpOrders = topUpOrders,
                                        onOrderTopUp = { pkg, uid, method ->
                                            viewModel.orderTopUp(pkg, uid, method)
                                        },
                                        onAddMoneyClick = { viewModel.openSubScreen(SubScreen.AddMoney) }
                                    )
                                    AppTab.RESULTS -> ResultsScreen(
                                        onEmptyChipTap = { msg -> viewModel.showToast(msg) }
                                    )
                                    AppTab.PROFILE -> ProfileScreen(
                                        profile = profile,
                                        isAdmin = isAdmin,
                                        onAdminPanelClick = { viewModel.openSubScreen(SubScreen.AdminPanel) },
                                        onWalletClick = { viewModel.openSubScreen(SubScreen.Wallet) },
                                        onWithdrawClick = { viewModel.openSubScreen(SubScreen.Withdraw) },
                                        onHistoryClick = { viewModel.openSubScreen(SubScreen.History) },
                                        onVideoPromoClick = { viewModel.openSubScreen(SubScreen.VideoPromo) },
                                        onMyProfileClick = { viewModel.openSubScreen(SubScreen.MyProfile) },
                                        onLeaderboardClick = { viewModel.openSubScreen(SubScreen.Leaderboard) },
                                        onRulesClick = { viewModel.setSupportVisible(true) },
                                        onSignOut = { signOutUser(credentialManager, scope) }
                                    )
                                }
                            }
                        }

                        // Floating purple/yellow headset Support FAB matching screenshots
                        SupportFloatingButton(
                            onClick = { viewModel.setSupportVisible(true) },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(
                                    end = 14.dp,
                                    bottom = if (useNavRail) 20.dp else innerPadding.calculateBottomPadding() + 26.dp
                                )
                        )
                    }
                }
            }
        }
    }

    if (showBonusPopup && appSettings.popupEnabled && subScreen == SubScreen.None && selectedTab == AppTab.PLAY) {
        BonusAnnouncementDialog(
            title = appSettings.popupTitle,
            bodyText = appSettings.popupBody,
            onDismiss = viewModel::dismissBonusPopup
        )
    }

    if (showNotifications) {
        NotificationsSheet(
            notifications = notifications,
            onDismiss = { viewModel.setNotificationsVisible(false) },
            onNotificationClick = { notif ->
                if (notif.unread) viewModel.markNotificationRead(notif.id)
            }
        )
    }

    if (showSupportSheet) {
        SupportGuideSheet(onDismiss = { viewModel.setSupportVisible(false) })
    }
}
