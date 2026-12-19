package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppSettings
import com.example.data.TransactionType
import com.example.data.VideoPromoSubmission
import com.example.ui.AdminViewModel
import com.example.ui.components.formatBdt
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.LightBg
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.MagentaPromo
import com.example.ui.theme.StatusLive
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdminPanelScreen(
    adminViewModel: AdminViewModel,
    currentSettings: AppSettings,
    onBack: () -> Unit,
    onCopyMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val users by adminViewModel.users.collectAsStateWithLifecycle()
    val transactions by adminViewModel.transactions.collectAsStateWithLifecycle()
    val topUpOrders by adminViewModel.topUpOrders.collectAsStateWithLifecycle()
    val videoPromos by adminViewModel.videoPromos.collectAsStateWithLifecycle()
    val registrations by adminViewModel.registrations.collectAsStateWithLifecycle()
    val isBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()

    val deposits = remember(transactions) { transactions.filter { it.type == TransactionType.DEPOSIT.name } }
    val withdraws = remember(transactions) { transactions.filter { it.type == TransactionType.WITHDRAW.name } }

    val pendingDeposits = deposits.count { it.status == "PENDING" }
    val pendingWithdraws = withdraws.count { it.status == "PENDING" }
    val pendingTopUps = topUpOrders.count { it.status == "PENDING" }
    val pendingVideos = videoPromos.count { it.status == "PENDING" }

    val tabs = remember {
        listOf("ড্যাশবোর্ড", "ডিপোজিট", "উইথড্র", "টপ-আপ", "ভিডিও", "রুম আইডি", "ইউজার", "সেটিংস")
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var approveVideoTarget by remember { mutableStateOf<VideoPromoSubmission?>(null) }
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBg)
            .navigationBarsPadding()
    ) {
        // Dark Admin Header + Tab Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkCard)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_panel_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = AmberGold, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Admin Panel",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = SunsetOrange,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(end = 10.dp)
                ) {
                    Text(
                        text = "ADMIN",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (isBusy) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = AmberGold,
                    trackColor = DarkCard
                )
            }
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                itemsIndexed(tabs) { idx, title ->
                    val active = selectedTab == idx
                    val badgeCount = when (idx) {
                        1 -> pendingDeposits
                        2 -> pendingWithdraws
                        3 -> pendingTopUps
                        4 -> pendingVideos
                        else -> 0
                    }
                    Column(
                        modifier = Modifier
                            .clickable { selectedTab = idx }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("admin_tab_$idx"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = title,
                                color = if (active) AmberGold else TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                            if (badgeCount > 0) {
                                Spacer(Modifier.width(5.dp))
                                Surface(color = StatusLive, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = badgeCount.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(3.dp)
                                .background(if (active) SunsetOrange else Color.Transparent)
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            // 0. Dashboard Overview
            0 -> LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(listOf(DeepIndigo, Color(0xFF1E88E5))),
                                RoundedCornerShape(18.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Bangla Master Control", color = AmberGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("মোট ইউজার: ${users.size} জন", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "মোট ওয়ালেট ব্যালেন্স: ${formatBdt(users.sumOf { it.walletBalance })}",
                                color = Color(0xFFE3ECFF),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminKpiCard(
                            title = "পেন্ডিং ডিপোজিট",
                            value = "$pendingDeposits",
                            icon = Icons.Filled.AccountBalanceWallet,
                            accent = SunsetOrange,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            title = "পেন্ডিং উইথড্র",
                            value = "$pendingWithdraws",
                            icon = Icons.Filled.Payments,
                            accent = EmeraldAction,
                            onClick = { selectedTab = 2 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminKpiCard(
                            title = "পেন্ডিং টপ-আপ",
                            value = "$pendingTopUps",
                            icon = Icons.Filled.Diamond,
                            accent = Color(0xFF1E88E5),
                            onClick = { selectedTab = 3 },
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            title = "পেন্ডিং ভিডিও",
                            value = "$pendingVideos",
                            icon = Icons.Filled.Videocam,
                            accent = MagentaPromo,
                            onClick = { selectedTab = 4 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminKpiCard(
                            title = "রুম রেজিস্ট্রেশন",
                            value = "${registrations.size}",
                            icon = Icons.Filled.Key,
                            accent = AmberGold,
                            onClick = { selectedTab = 5 },
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            title = "অ্যাপ সেটিংস",
                            value = currentSettings.sendMoneyNumber,
                            icon = Icons.Filled.Settings,
                            accent = DeepIndigo,
                            onClick = { selectedTab = 7 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Surface(
                        color = CardWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, LightBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Group, contentDescription = null, tint = DeepIndigo, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Quick Admin Guide", color = LightTextPrimary, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "• 'ডিপোজিট' ট্যাব থেকে TrxID যাচাই করে Approve চাপলেই ইউজারের ওয়ালেটে টাকা যোগ হবে।\n• 'উইথড্র' ট্যাব থেকে Paid বা Reject & Refund করতে পারবেন।\n• 'রুম আইডি' ট্যাব থেকে ম্যাচের Room ID ও Password প্লেয়ারদের পাঠাতে পারবেন।\n• 'সেটিংস' ট্যাব থেকে Send Money নম্বর, হোম টিকার ও বোনাস পপআপ সাথে সাথে বদলাতে পারবেন।",
                                color = LightTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // 1. Deposits Queue
            1 -> LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (deposits.isEmpty()) {
                    item { AdminEmptyState("কোনো ডিপোজিট রিকোয়েস্ট নেই") }
                } else {
                    items(deposits, key = { "${it.userId}_${it.id}" }) { tx ->
                        val pending = tx.status == "PENDING"
                        Surface(
                            color = CardWhite,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (pending) SunsetOrange.copy(alpha = 0.5f) else LightBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${tx.method} • ${formatBdt(tx.amount)}", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    AdminStatusBadge(tx.status)
                                }
                                Text("TrxID: ${tx.trxId.ifBlank { "N/A" }}  |  Invoice: ${tx.invoiceId.ifBlank { "N/A" }}", color = LightTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text("Number: ${tx.accountNumber.ifBlank { "N/A" }}  •  UID: ${tx.userId.take(10)}...  •  ${formatTimestamp(tx.createdAt)}", color = LightTextSecondary, fontSize = 11.sp)
                                if (pending) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = { adminViewModel.approveDeposit(tx) },
                                            enabled = !isBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction, contentColor = Color.White),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).testTag("admin_approve_dep_${tx.id}")
                                        ) {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Approve", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { adminViewModel.rejectDeposit(tx) },
                                            enabled = !isBusy,
                                            border = BorderStroke(1.dp, StatusLive),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = null, tint = StatusLive, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Reject", color = StatusLive, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Withdraws Queue
            2 -> LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (withdraws.isEmpty()) {
                    item { AdminEmptyState("কোনো উইথড্র রিকোয়েস্ট নেই") }
                } else {
                    items(withdraws, key = { "${it.userId}_${it.id}" }) { tx ->
                        val pending = tx.status == "PENDING"
                        Surface(
                            color = CardWhite,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (pending) EmeraldAction.copy(alpha = 0.5f) else LightBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${tx.method} • ${formatBdt(tx.amount)}", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    AdminStatusBadge(tx.status)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Number: ${tx.accountNumber}", color = LightTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(tx.accountNumber))
                                            onCopyMessage("নম্বর কপি হয়েছে!")
                                        }
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy number", tint = DeepIndigo, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text("UID: ${tx.userId.take(10)}... • ${formatTimestamp(tx.createdAt)}", color = LightTextSecondary, fontSize = 11.sp)
                                if (pending) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = { adminViewModel.completeWithdraw(tx) },
                                            enabled = !isBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction, contentColor = Color.White),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Mark Paid", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { adminViewModel.rejectWithdraw(tx) },
                                            enabled = !isBusy,
                                            border = BorderStroke(1.dp, StatusLive),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Reject & Refund", color = StatusLive, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Top-Up Orders Queue
            3 -> LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (topUpOrders.isEmpty()) {
                    item { AdminEmptyState("কোনো টপ-আপ অর্ডার নেই") }
                } else {
                    items(topUpOrders, key = { "${it.userId}_${it.id}" }) { order ->
                        val pending = order.status == "PENDING"
                        Surface(
                            color = CardWhite,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (pending) Color(0xFF1E88E5).copy(alpha = 0.5f) else LightBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(order.packageName, color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    AdminStatusBadge(order.status)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("FF UID: ${order.playerUid} • ${formatBdt(order.price)}", color = LightTextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(order.playerUid))
                                            onCopyMessage("UID কপি হয়েছে!")
                                        }
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy UID", tint = DeepIndigo, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text("${order.method} • ${formatTimestamp(order.createdAt)}", color = LightTextSecondary, fontSize = 11.sp)
                                if (pending) {
                                    Button(
                                        onClick = { adminViewModel.deliverTopUp(order) },
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5), contentColor = Color.White),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Mark Delivered", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Video Promo Submissions Queue
            4 -> LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (videoPromos.isEmpty()) {
                    item { AdminEmptyState("কোনো ভিডিও প্রমোশন জমা নেই") }
                } else {
                    items(videoPromos, key = { "${it.userId}_${it.id}" }) { promo ->
                        val pending = promo.status == "PENDING"
                        Surface(
                            color = CardWhite,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (pending) MagentaPromo.copy(alpha = 0.45f) else LightBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${promo.platform} Video", color = MagentaPromo, fontWeight = FontWeight.Bold)
                                    AdminStatusBadge(promo.status)
                                }
                                Text(promo.videoUrl, color = LightTextPrimary, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "UID: ${promo.userId.take(10)}... • Reward: ৳${promo.rewardAmount} • ${formatTimestamp(promo.createdAt)}",
                                    color = LightTextSecondary,
                                    fontSize = 11.sp
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(promo.videoUrl))
                                            onCopyMessage("লিংক কপি হয়েছে!")
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Copy", fontSize = 12.sp)
                                    }
                                    if (pending) {
                                        Button(
                                            onClick = { approveVideoTarget = promo },
                                            enabled = !isBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = MagentaPromo, contentColor = Color.White),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Approve + Reward", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                        OutlinedButton(
                                            onClick = { adminViewModel.rejectVideoPromo(promo) },
                                            enabled = !isBusy,
                                            border = BorderStroke(1.dp, StatusLive),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Reject", color = StatusLive, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Match Room IDs
            5 -> AdminRoomsTab(
                registrations = registrations,
                isBusy = isBusy,
                onUpdateRoom = adminViewModel::updateRoom
            )

            // 6. Users Management
            6 -> AdminUsersTab(
                users = users,
                isBusy = isBusy,
                onAdjustBalance = adminViewModel::adjustUserBalance
            )

            // 7. Global App Settings
            7 -> AdminSettingsTab(
                currentSettings = currentSettings,
                isBusy = isBusy,
                onSaveSettings = adminViewModel::saveSettings
            )
        }
    }

    val target = approveVideoTarget
    if (target != null) {
        VideoRewardDialog(
            promo = target,
            onDismiss = { approveVideoTarget = null },
            onConfirm = { reward ->
                approveVideoTarget = null
                adminViewModel.approveVideoPromo(target, reward)
            }
        )
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = CardWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, LightBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Text(value, color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(title, color = LightTextSecondary, fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
fun AdminStatusBadge(status: String) {
    val (bg, fg) = when (status) {
        "COMPLETED", "DELIVERED", "APPROVED", "LIVE" -> EmeraldAction.copy(alpha = 0.14f) to EmeraldAction
        "REJECTED" -> StatusLive.copy(alpha = 0.14f) to StatusLive
        else -> SunsetOrange.copy(alpha = 0.14f) to SunsetOrange
    }
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = status,
            color = fg,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun AdminEmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(message, color = LightTextSecondary, fontSize = 14.sp)
    }
}

@Composable
private fun VideoRewardDialog(
    promo: VideoPromoSubmission,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val presets = listOf(30L, 60L, 90L, 150L, 300L, 500L, 1000L)
    var rewardText by remember { mutableStateOf("60") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = { Text("রিওয়ার্ড নির্ধারণ করুন", color = LightTextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${promo.platform}: ${promo.videoUrl}", color = LightTextSecondary, fontSize = 12.sp, maxLines = 2)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presets) { amount ->
                        FilterChip(
                            selected = rewardText == amount.toString(),
                            onClick = { rewardText = amount.toString() },
                            label = { Text("৳$amount") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MagentaPromo,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = rewardText,
                    onValueChange = { rewardText = it.filter { ch -> ch.isDigit() }.take(5) },
                    label = { Text("Custom Reward (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm((rewardText.toLongOrNull() ?: 0L).coerceIn(0L, 10000L)) },
                colors = ButtonDefaults.buttonColors(containerColor = MagentaPromo, contentColor = Color.White)
            ) {
                Text("Approve & Pay", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল", color = LightTextSecondary) }
        }
    )
}
