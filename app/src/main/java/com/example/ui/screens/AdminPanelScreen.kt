package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AdminDirectoryMember
import com.example.data.AppSettings
import com.example.data.GroupReportDoc
import com.example.data.SpinConfig
import com.example.data.TutorialsConfig
import com.example.data.UserProfile
import com.example.data.WalletTransaction
import com.example.ui.AdminViewModel
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.DisplayFontFamily

private enum class AdminTab {
    SETTINGS,
    USERS,
    TOPUPS,
    SMS_AUTO,
    MODES,
    MATCHES,
    ROOM_ID,
    ROSTER_SCORE,
    BANNER_RULES,
    NOTIFY,
    SEND_GIFT,
    MISSIONS,
    CUSTOM_SPIN,
    TITLES,
    REPORTS,
    DEPOSITS,
    WITHDRAWS,
    WITHDRAW_HIST,
    BADGES_PRIZE,
    SPIN_WHEEL,
    TUTORIALS,
    SUPPORT,
    ADMINS,
    ADMIN_MODE
}

@Composable
fun AdminPanelScreen(
    adminViewModel: AdminViewModel,
    adminProfile: UserProfile?,
    isOwner: Boolean,
    currentSettings: AppSettings,
    currentSpin: SpinConfig,
    currentTutorials: TutorialsConfig,
    groupReports: List<GroupReportDoc> = emptyList(),
    onUpdateGroupReport: (GroupReportDoc, String, String) -> Unit = { _, _, _ -> },
    onOpenAdminHqChat: (List<String>) -> Unit = {},
    onStartAdminHqCall: (List<String>, String) -> Unit = { _, _ -> },
    onOpenAdminDm: (AdminDirectoryMember) -> Unit = {},
    onStartAdminCall: (AdminDirectoryMember, String) -> Unit = { _, _ -> },
    onBack: () -> Unit,
    onCopyMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val isBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()
    val users by adminViewModel.users.collectAsStateWithLifecycle()
    val transactions by adminViewModel.transactions.collectAsStateWithLifecycle()
    val topUps by adminViewModel.topUpOrders.collectAsStateWithLifecycle()
    val promos by adminViewModel.videoPromos.collectAsStateWithLifecycle()
    val modes by adminViewModel.gameModes.collectAsStateWithLifecycle()
    val tournaments by adminViewModel.tournaments.collectAsStateWithLifecycle()
    val supportThreads by adminViewModel.supportThreads.collectAsStateWithLifecycle()
    val adminRoles by adminViewModel.adminRoles.collectAsStateWithLifecycle()
    val paymentSmsInbox by adminViewModel.paymentSmsInbox.collectAsStateWithLifecycle()
    val registrations by adminViewModel.registrations.collectAsStateWithLifecycle()
    val fairPlayReports by adminViewModel.fairPlayReports.collectAsStateWithLifecycle()
    val supportTickets by adminViewModel.supportTickets.collectAsStateWithLifecycle()
    val rulesConfig by adminViewModel.rulesConfig.collectAsStateWithLifecycle()
    val missions by adminViewModel.missions.collectAsStateWithLifecycle()
    val topUpPackages by adminViewModel.topUpPackages.collectAsStateWithLifecycle()

    val nowMillis = System.currentTimeMillis()
    val liveActiveCount = remember(users, nowMillis) {
        users.count { it.lastActiveAtMillis > 0L && (nowMillis - it.lastActiveAtMillis) <= 3 * 60_000L }
    }
    val openTopUps = remember(topUps) { topUps.count { it.status == "PENDING" || it.status == "PROCESSING" } }
    val openReportsAndTickets = remember(fairPlayReports, supportTickets, groupReports) {
        fairPlayReports.count { it.status == "OPEN" } +
            supportTickets.count { it.status == "OPEN" } +
            groupReports.count { it.status == "OPEN" }
    }
    val tabEntries = remember(users.size, openTopUps, supportThreads, isOwner, paymentSmsInbox, openReportsAndTickets, missions.size) {
        buildList<Pair<AdminTab, String>> {
            add(AdminTab.SETTINGS to "Settings & Auto")
            add(AdminTab.USERS to "Users (${users.size})")
            add(AdminTab.TOPUPS to "Top-Ups ($openTopUps)")
            add(AdminTab.SMS_AUTO to "SMS Auto (${paymentSmsInbox.count { !it.claimed }})")
            add(AdminTab.MODES to "Modes")
            add(AdminTab.MATCHES to "Matches")
            add(AdminTab.ROOM_ID to "Room ID")
            add(AdminTab.ROSTER_SCORE to "Roster & Score")
            add(AdminTab.BANNER_RULES to "Banner & Rules")
            add(AdminTab.NOTIFY to "Notify")
            add(AdminTab.SEND_GIFT to "Send Gift")
            add(AdminTab.MISSIONS to "XP Missions (${missions.size})")
            add(AdminTab.CUSTOM_SPIN to "Custom Spin")
            add(AdminTab.TITLES to "Titles")
            add(AdminTab.REPORTS to "Reports ($openReportsAndTickets)")
            add(AdminTab.DEPOSITS to "Deposits")
            add(AdminTab.WITHDRAWS to "Withdraws")
            add(AdminTab.WITHDRAW_HIST to "Withdraw Hist")
            add(AdminTab.BADGES_PRIZE to "Badges & Prize")
            add(AdminTab.SPIN_WHEEL to "Spin Wheel")
            add(AdminTab.TUTORIALS to "Tutorials")
            add(AdminTab.SUPPORT to "Support (${supportThreads.count { it.unreadByAdmin }})")
            add(AdminTab.ADMINS to "Admins")
            if (isOwner) add(AdminTab.ADMIN_MODE to "Admin Mode")
        }
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    val safeSelectedTab = selectedTab.coerceIn(0, (tabEntries.size - 1).coerceAtLeast(0))
    val activeTab = tabEntries[safeSelectedTab].first

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleSubHeader(title = "Admin Control Center", onBack = onBack)
        if (isBusy) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = BrandBlue)
        }

        ScrollableTabRow(
            selectedTabIndex = safeSelectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 10.dp
        ) {
            tabEntries.forEachIndexed { idx, (_, label) ->
                Tab(
                    selected = safeSelectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, fontWeight = FontWeight.Bold, fontSize = 12.5.sp) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                AdminTab.SETTINGS -> AdminOverviewAndSettingsTab(
                    usersCount = users.size,
                    liveActiveCount = liveActiveCount,
                    pendingDeposits = transactions.count { it.type == "DEPOSIT" && it.status == "PENDING" },
                    pendingWithdraws = transactions.count { it.type == "WITHDRAW" && it.status == "PENDING" },
                    pendingOrders = openTopUps + promos.count { it.status == "PENDING" },
                    currentSettings = currentSettings,
                    onSaveSettings = adminViewModel::saveSettings
                )
                AdminTab.USERS -> AdminUsersManagementTab(
                    adminProfile = adminProfile,
                    users = users,
                    onAdjustBucket = adminViewModel::adjustUserWalletBucket,
                    onUpdateStatus = adminViewModel::updatePlayerAccountStatus,
                    onCopyMessage = onCopyMessage,
                    onSuspendWithDuration = adminViewModel::suspendPlayerWithDuration
                )
                AdminTab.TOPUPS -> AdminTopUpOrdersTab(
                    orders = topUps,
                    packages = topUpPackages,
                    onDeliver = adminViewModel::deliverTopUp,
                    onReject = { order -> adminViewModel.rejectTopUp(order) },
                    onSavePackage = adminViewModel::saveTopUpPackage,
                    onDeletePackage = adminViewModel::deleteTopUpPackage,
                    onCopyMessage = onCopyMessage
                )
                AdminTab.SMS_AUTO -> AdminSmsAutoVerifyTab(
                    records = paymentSmsInbox,
                    onUploadRawSms = adminViewModel::uploadPaymentSmsRaw,
                    onUploadManual = adminViewModel::uploadManualPaymentSms,
                    onDelete = adminViewModel::deletePaymentSms
                )
                AdminTab.MODES -> AdminModesTab(
                    modes = modes,
                    onSave = adminViewModel::saveGameMode,
                    onDelete = adminViewModel::deleteGameMode
                )
                AdminTab.MATCHES -> AdminMatchesCrudTab(
                    modes = modes,
                    tournaments = tournaments,
                    onSave = adminViewModel::saveTournament,
                    onDelete = adminViewModel::deleteTournament
                )
                AdminTab.ROOM_ID -> AdminRoomPublishTab(
                    tournaments = tournaments,
                    registrations = registrations,
                    onPublishRoom = adminViewModel::publishMatchRoom
                )
                AdminTab.ROSTER_SCORE -> AdminRosterAndScoringTab(
                    tournaments = tournaments,
                    registrations = registrations,
                    settings = currentSettings,
                    onScoreRegistration = adminViewModel::scoreMatchRegistration,
                    onCleanupExpiredMatches = adminViewModel::cleanupExpiredMatches
                )
                AdminTab.BANNER_RULES -> AdminBannerAndRulesTab(
                    currentSettings = currentSettings,
                    currentRules = rulesConfig,
                    onSaveSettings = adminViewModel::saveSettings,
                    onSaveRules = adminViewModel::saveRulesConfig,
                    onToast = onCopyMessage
                )
                AdminTab.NOTIFY -> AdminNotifyOnlyTab(
                    users = users,
                    onSendNotification = adminViewModel::sendAdminNotification
                )
                AdminTab.SEND_GIFT -> AdminSendGiftTab(
                    users = users,
                    tournaments = tournaments,
                    onGrantGiftBox = adminViewModel::grantGiftBox
                )
                AdminTab.MISSIONS -> AdminMissionsOnlyTab(
                    missions = missions,
                    onSaveMission = adminViewModel::saveMission,
                    onDeleteMission = adminViewModel::deleteMission
                )
                AdminTab.CUSTOM_SPIN -> AdminCustomSpinTab(
                    users = users,
                    tournaments = tournaments,
                    onCreateCustomSpin = adminViewModel::createCustomSpinGrant
                )
                AdminTab.TITLES -> AdminTitlesOnlyTab(
                    users = users,
                    onGrantTitles = adminViewModel::grantPlayerTitles
                )
                AdminTab.REPORTS -> AdminReportsAndTicketsTab(
                    reports = fairPlayReports,
                    tickets = supportTickets,
                    groupReports = groupReports,
                    onUpdateReport = adminViewModel::updateFairPlayReport,
                    onReplyTicket = adminViewModel::replySupportTicket,
                    onUpdateGroupReport = onUpdateGroupReport,
                    onSuspendReportedPlayer = { uid, reason ->
                        val target = users.firstOrNull { it.userId == uid || it.id == uid }
                        if (target != null) {
                            adminViewModel.suspendPlayerWithDuration(target, "SUSPENDED", reason, 24L)
                        }
                    }
                )
                AdminTab.DEPOSITS -> AdminTxQueueTab(
                    items = transactions.filter { it.type == "DEPOSIT" },
                    isDeposit = true,
                    onApprove = adminViewModel::approveDeposit,
                    onReject = adminViewModel::rejectDeposit
                )
                AdminTab.WITHDRAWS -> AdminTxQueueTab(
                    items = transactions.filter { it.type == "WITHDRAW" },
                    isDeposit = false,
                    onApprove = adminViewModel::completeWithdraw,
                    onReject = adminViewModel::rejectWithdraw
                )
                AdminTab.WITHDRAW_HIST -> AdminWithdrawHistorySearchTab(
                    transactions = transactions,
                    users = users
                )
                AdminTab.BADGES_PRIZE -> AdminBadgesAndPrizesTab(
                    users = users,
                    onAssignBadges = adminViewModel::assignPlayerBadges,
                    onAwardPrize = adminViewModel::awardWinningPrize
                )
                AdminTab.SPIN_WHEEL -> AdminSpinControlTab(
                    currentSpin = currentSpin,
                    onSave = adminViewModel::saveSpinConfig
                )
                AdminTab.TUTORIALS -> AdminTutorialsTab(
                    currentTutorials = currentTutorials,
                    onSave = adminViewModel::saveTutorialsConfig
                )
                AdminTab.SUPPORT -> AdminSupportInboxTab(
                    adminViewModel = adminViewModel,
                    threads = supportThreads
                )
                AdminTab.ADMINS -> AdminDirectoryAndChatTab(
                    currentUid = adminProfile?.userId.orEmpty(),
                    users = users,
                    adminRoles = adminRoles,
                    onOpenHqChat = onOpenAdminHqChat,
                    onStartHqCall = onStartAdminHqCall,
                    onOpenAdminDm = onOpenAdminDm,
                    onStartAdminCall = onStartAdminCall
                )
                AdminTab.ADMIN_MODE -> if (isOwner) {
                    AdminRoleModeTab(
                        adminRoles = adminRoles,
                        users = users,
                        onGrantAdmin = adminViewModel::grantAdminRole,
                        onRevokeAdmin = adminViewModel::revokeAdminRole
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminOverviewAndSettingsTab(
    usersCount: Int,
    liveActiveCount: Int,
    pendingDeposits: Int,
    pendingWithdraws: Int,
    pendingOrders: Int,
    currentSettings: AppSettings,
    onSaveSettings: (AppSettings) -> Unit
) {
    var autoDeposit by remember(currentSettings) { mutableStateOf(currentSettings.autoDepositEnabled) }
    var welcomeBonusOn by remember(currentSettings) { mutableStateOf(currentSettings.welcomeBonusEnabled) }
    var welcomeBonusAmt by remember(currentSettings) { mutableStateOf(currentSettings.welcomeBonusAmount.toString()) }
    var xpPerLevel by remember(currentSettings) { mutableStateOf(currentSettings.xpPerLevel.toString()) }
    var levelUpReward by remember(currentSettings) { mutableStateOf(currentSettings.levelUpRewardBdt.toString()) }
    var autoDeleteMins by remember(currentSettings) { mutableStateOf(currentSettings.matchAutoDeleteMinutes.toString()) }
    var gatewayUrl by remember(currentSettings) { mutableStateOf(currentSettings.gatewayApiUrl) }
    var bkashNumber by remember(currentSettings) {
        mutableStateOf(currentSettings.bkashNumber.ifBlank { currentSettings.sendMoneyNumber })
    }
    var nagadNumber by remember(currentSettings) {
        mutableStateOf(currentSettings.nagadNumber.ifBlank { currentSettings.sendMoneyNumber })
    }
    var rocketNumber by remember(currentSettings) {
        mutableStateOf(currentSettings.rocketNumber.ifBlank { currentSettings.sendMoneyNumber })
    }
    var upayNumber by remember(currentSettings) {
        mutableStateOf(currentSettings.upayNumber.ifBlank { currentSettings.sendMoneyNumber })
    }
    var bkashEnabled by remember(currentSettings) { mutableStateOf(currentSettings.bkashEnabled) }
    var nagadEnabled by remember(currentSettings) { mutableStateOf(currentSettings.nagadEnabled) }
    var rocketEnabled by remember(currentSettings) { mutableStateOf(currentSettings.rocketEnabled) }
    var upayEnabled by remember(currentSettings) { mutableStateOf(currentSettings.upayEnabled) }
    var minWithdraw by remember(currentSettings) { mutableStateOf(currentSettings.minWithdraw.toString()) }
    var winnersTicker by remember(currentSettings) { mutableStateOf(currentSettings.winnersTickerText) }
    var refBonus by remember(currentSettings) { mutableStateOf(currentSettings.referralBonus.toString()) }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminKpiCard("Live Now", "$liveActiveCount", BrandTeal, Modifier.weight(1f))
                AdminKpiCard("Players", "$usersCount", BrandBlue, Modifier.weight(1f))
                AdminKpiCard("Deposits", "$pendingDeposits", BrandGold, Modifier.weight(1f))
                AdminKpiCard("Withdraws", "$pendingWithdraws", BrandRed, Modifier.weight(1f))
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = BrandBlue)
                        Spacer(Modifier.width(8.dp))
                        Text("Hybrid Auto Deposit & App Config", fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Verify Deposit Credit", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                            Text("Valid TrxID credits instantly; Admin can always audit/reject.", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = autoDeposit, onCheckedChange = { autoDeposit = it })
                    }
                    OutlinedTextField(
                        value = gatewayUrl,
                        onValueChange = { gatewayUrl = it },
                        label = { Text("Payment Gateway API Endpoint (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = bkashNumber,
                            onValueChange = { bkashNumber = it },
                            label = { Text("bKash Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (bkashEnabled) "ON" else "OFF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (bkashEnabled) BrandTeal else BrandRed)
                            Switch(checked = bkashEnabled, onCheckedChange = { bkashEnabled = it }, modifier = Modifier.testTag("admin_toggle_bkash"))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = nagadNumber,
                            onValueChange = { nagadNumber = it },
                            label = { Text("Nagad Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (nagadEnabled) "ON" else "OFF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (nagadEnabled) BrandTeal else BrandRed)
                            Switch(checked = nagadEnabled, onCheckedChange = { nagadEnabled = it }, modifier = Modifier.testTag("admin_toggle_nagad"))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = rocketNumber,
                            onValueChange = { rocketNumber = it },
                            label = { Text("Rocket Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (rocketEnabled) "ON" else "OFF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (rocketEnabled) BrandTeal else BrandRed)
                            Switch(checked = rocketEnabled, onCheckedChange = { rocketEnabled = it }, modifier = Modifier.testTag("admin_toggle_rocket"))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = upayNumber,
                            onValueChange = { upayNumber = it },
                            label = { Text("Upay Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_upay_number_input")
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (upayEnabled) "ON" else "OFF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (upayEnabled) BrandTeal else BrandRed)
                            Switch(checked = upayEnabled, onCheckedChange = { upayEnabled = it }, modifier = Modifier.testTag("admin_toggle_upay"))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minWithdraw,
                            onValueChange = { minWithdraw = it },
                            label = { Text("Min Withdraw ৳") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = refBonus,
                            onValueChange = { refBonus = it },
                            label = { Text("Referral Bonus ৳") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("৳100 ওয়েলকাম বোনাস (ON/OFF)", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                            Text("নতুন রেজিস্ট্রেশনে বোনাস দেবেন কিনা নিয়ন্ত্রণ করুন।", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = welcomeBonusOn, onCheckedChange = { welcomeBonusOn = it })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = welcomeBonusAmt,
                            onValueChange = { welcomeBonusAmt = it.filter(Char::isDigit) },
                            label = { Text("Bonus ৳") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = xpPerLevel,
                            onValueChange = { xpPerLevel = it.filter(Char::isDigit) },
                            label = { Text("XP/Lvl") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = levelUpReward,
                            onValueChange = { levelUpReward = it.filter(Char::isDigit) },
                            label = { Text("Lvl ৳") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = autoDeleteMins,
                            onValueChange = { autoDeleteMins = it.filter(Char::isDigit) },
                            label = { Text("Del Min") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = winnersTicker,
                        onValueChange = { winnersTicker = it },
                        label = { Text("Home WINNERS Ticker Text") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2
                    )
                    Button(
                        onClick = {
                            val bkash = bkashNumber.trim()
                            val nagad = nagadNumber.trim()
                            val rocket = rocketNumber.trim()
                            val upay = upayNumber.trim()
                            onSaveSettings(
                                currentSettings.copy(
                                    autoDepositEnabled = autoDeposit,
                                    welcomeBonusEnabled = welcomeBonusOn,
                                    welcomeBonusAmount = welcomeBonusAmt.toLongOrNull() ?: 100L,
                                    xpPerLevel = xpPerLevel.toLongOrNull() ?: 250L,
                                    levelUpRewardBdt = levelUpReward.toLongOrNull() ?: 10L,
                                    matchAutoDeleteMinutes = autoDeleteMins.toLongOrNull() ?: 5L,
                                    gatewayApiUrl = gatewayUrl.trim(),
                                    sendMoneyNumber = bkash.ifBlank { nagad }.ifBlank { rocket }.ifBlank { upay },
                                    bkashNumber = bkash,
                                    nagadNumber = nagad,
                                    rocketNumber = rocket,
                                    upayNumber = upay,
                                    bkashEnabled = bkashEnabled,
                                    nagadEnabled = nagadEnabled,
                                    rocketEnabled = rocketEnabled,
                                    upayEnabled = upayEnabled,
                                    minWithdraw = minWithdraw.toLongOrNull() ?: 100L,
                                    referralBonus = refBonus.toLongOrNull() ?: 5L,
                                    winnersTickerText = winnersTicker.trim()
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Save Settings", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontFamily = DisplayFontFamily, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = tint)
            Text(label, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AdminTxQueueTab(
    items: List<WalletTransaction>,
    isDeposit: Boolean,
    onApprove: (WalletTransaction) -> Unit,
    onReject: (WalletTransaction) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (items.isEmpty()) {
            item {
                Text("No records yet.", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(items, key = { "${it.userId}_${it.id}" }) { tx ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("৳${tx.amount} • ${tx.method}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = when (tx.status) {
                                "COMPLETED" -> BrandTeal.copy(alpha = 0.16f)
                                "REJECTED" -> BrandRed.copy(alpha = 0.16f)
                                else -> BrandGold.copy(alpha = 0.18f)
                            }
                        ) {
                            Text(
                                text = "${tx.status} (${tx.verifyMode})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (tx.trxId.isNotBlank()) Text("TrxID: ${tx.trxId}", fontSize = 12.sp, color = BrandBlue, fontWeight = FontWeight.SemiBold)
                    if (tx.accountNumber.isNotBlank()) Text("Number: ${tx.accountNumber}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (tx.status == "PENDING") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onApprove(tx) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isDeposit) "Approve" else "Mark Paid")
                            }
                            OutlinedButton(
                                onClick = { onReject(tx) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = null, tint = BrandRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reject", color = BrandRed)
                            }
                        }
                    }
                }
            }
        }
    }
}
