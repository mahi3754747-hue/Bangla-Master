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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppSettings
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

@Composable
fun AdminPanelScreen(
    adminViewModel: AdminViewModel,
    adminProfile: UserProfile?,
    isOwner: Boolean,
    currentSettings: AppSettings,
    currentSpin: SpinConfig,
    currentTutorials: TutorialsConfig,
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

    val openTopUps = remember(topUps) { topUps.count { it.status == "PENDING" || it.status == "PROCESSING" } }
    val tabs = remember(users.size, openTopUps, supportThreads, isOwner, paymentSmsInbox) {
        buildList {
            add("Settings & Auto")
            add("Users (${users.size})")
            add("Top-Ups ($openTopUps)")
            add("SMS Auto (${paymentSmsInbox.count { !it.claimed }})")
            add("Modes")
            add("Matches")
            add("Deposits")
            add("Withdraws")
            add("Badges & Prize")
            add("Spin Wheel")
            add("Tutorials")
            add("Support (${supportThreads.count { it.unreadByAdmin }})")
            if (isOwner) add("Admin Mode")
        }
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    val safeSelectedTab = selectedTab.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))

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
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = safeSelectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, fontWeight = FontWeight.Bold, fontSize = 12.5.sp) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (safeSelectedTab) {
                0 -> AdminOverviewAndSettingsTab(
                    usersCount = users.size,
                    pendingDeposits = transactions.count { it.type == "DEPOSIT" && it.status == "PENDING" },
                    pendingWithdraws = transactions.count { it.type == "WITHDRAW" && it.status == "PENDING" },
                    pendingOrders = openTopUps + promos.count { it.status == "PENDING" },
                    currentSettings = currentSettings,
                    onSaveSettings = adminViewModel::saveSettings
                )
                1 -> AdminUsersManagementTab(
                    adminProfile = adminProfile,
                    users = users,
                    onAdjustBucket = adminViewModel::adjustUserWalletBucket,
                    onUpdateStatus = adminViewModel::updatePlayerAccountStatus,
                    onCopyMessage = onCopyMessage
                )
                2 -> AdminTopUpOrdersTab(
                    orders = topUps,
                    onDeliver = adminViewModel::deliverTopUp,
                    onReject = { order -> adminViewModel.rejectTopUp(order) },
                    onCopyMessage = onCopyMessage
                )
                3 -> AdminSmsAutoVerifyTab(
                    records = paymentSmsInbox,
                    onUploadRawSms = adminViewModel::uploadPaymentSmsRaw,
                    onUploadManual = adminViewModel::uploadManualPaymentSms,
                    onDelete = adminViewModel::deletePaymentSms
                )
                4 -> AdminModesTab(
                    modes = modes,
                    onSave = adminViewModel::saveGameMode,
                    onDelete = adminViewModel::deleteGameMode
                )
                5 -> AdminMatchesCrudTab(
                    modes = modes,
                    tournaments = tournaments,
                    onSave = adminViewModel::saveTournament,
                    onDelete = adminViewModel::deleteTournament
                )
                6 -> AdminTxQueueTab(
                    items = transactions.filter { it.type == "DEPOSIT" },
                    isDeposit = true,
                    onApprove = adminViewModel::approveDeposit,
                    onReject = adminViewModel::rejectDeposit
                )
                7 -> AdminTxQueueTab(
                    items = transactions.filter { it.type == "WITHDRAW" },
                    isDeposit = false,
                    onApprove = adminViewModel::completeWithdraw,
                    onReject = adminViewModel::rejectWithdraw
                )
                8 -> AdminBadgesAndPrizesTab(
                    users = users,
                    onAssignBadges = adminViewModel::assignPlayerBadges,
                    onAwardPrize = adminViewModel::awardWinningPrize
                )
                9 -> AdminSpinControlTab(
                    currentSpin = currentSpin,
                    onSave = adminViewModel::saveSpinConfig
                )
                10 -> AdminTutorialsTab(
                    currentTutorials = currentTutorials,
                    onSave = adminViewModel::saveTutorialsConfig
                )
                11 -> AdminSupportInboxTab(
                    adminViewModel = adminViewModel,
                    threads = supportThreads
                )
                12 -> if (isOwner) {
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
    pendingDeposits: Int,
    pendingWithdraws: Int,
    pendingOrders: Int,
    currentSettings: AppSettings,
    onSaveSettings: (AppSettings) -> Unit
) {
    var autoDeposit by remember(currentSettings) { mutableStateOf(currentSettings.autoDepositEnabled) }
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
    var minWithdraw by remember(currentSettings) { mutableStateOf(currentSettings.minWithdraw.toString()) }
    var winnersTicker by remember(currentSettings) { mutableStateOf(currentSettings.winnersTickerText) }
    var refBonus by remember(currentSettings) { mutableStateOf(currentSettings.referralBonus.toString()) }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminKpiCard("Players", "$usersCount", BrandBlue, Modifier.weight(1f))
                AdminKpiCard("Deposits", "$pendingDeposits", BrandGold, Modifier.weight(1f))
                AdminKpiCard("Withdraws", "$pendingWithdraws", BrandRed, Modifier.weight(1f))
                AdminKpiCard("Orders", "$pendingOrders", BrandTeal, Modifier.weight(1f))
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
                    OutlinedTextField(
                        value = bkashNumber,
                        onValueChange = { bkashNumber = it },
                        label = { Text("bKash Send Money Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nagadNumber,
                        onValueChange = { nagadNumber = it },
                        label = { Text("Nagad Send Money Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = rocketNumber,
                        onValueChange = { rocketNumber = it },
                        label = { Text("Rocket Send Money Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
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
                            onSaveSettings(
                                currentSettings.copy(
                                    autoDepositEnabled = autoDeposit,
                                    gatewayApiUrl = gatewayUrl.trim(),
                                    sendMoneyNumber = bkash.ifBlank { nagad }.ifBlank { rocket },
                                    bkashNumber = bkash,
                                    nagadNumber = nagad,
                                    rocketNumber = rocket,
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
