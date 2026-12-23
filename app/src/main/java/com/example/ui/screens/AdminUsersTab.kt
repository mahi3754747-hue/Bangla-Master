package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdminConfig
import com.example.data.TopUpOrder
import com.example.data.UserProfile
import com.example.ui.components.PlayerIdentityLine
import com.example.ui.components.formatBdt
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.DisplayFontFamily

@Composable
fun AdminUsersManagementTab(
    adminProfile: UserProfile?,
    users: List<UserProfile>,
    onAdjustBucket: (user: UserProfile, bucket: String, isAdd: Boolean, amount: Long, note: String) -> Unit,
    onUpdateStatus: (user: UserProfile, newStatus: String, reason: String) -> Unit,
    onCopyMessage: (String) -> Unit,
    onSuspendWithDuration: (user: UserProfile, newStatus: String, reason: String, durationHours: Long) -> Unit = { u, s, r, _ -> onUpdateStatus(u, s, r) }
) {
    val clipboard = LocalClipboardManager.current
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") }
    var balanceTarget by remember { mutableStateOf<UserProfile?>(null) }
    var statusTarget by remember { mutableStateOf<UserProfile?>(null) }

    val activeCount = remember(users) { users.count { it.accountStatus.ifBlank { "ACTIVE" } == "ACTIVE" } }
    val suspendedCount = remember(users) { users.count { it.accountStatus == "SUSPENDED" } }
    val bannedCount = remember(users) { users.count { it.accountStatus == "BANNED" } }

    val filteredUsers = remember(users, searchQuery, statusFilter) {
        val q = searchQuery.trim().lowercase()
        users.filter { user ->
            val st = user.accountStatus.ifBlank { "ACTIVE" }.uppercase()
            val matchesFilter = statusFilter == "ALL" || st == statusFilter
            val uid = user.userId.ifBlank { user.id }.lowercase()
            val matchesQuery = q.isEmpty() ||
                user.displayName.lowercase().contains(q) ||
                user.email.lowercase().contains(q) ||
                uid.contains(q) ||
                user.ffUid.lowercase().contains(q) ||
                user.ign.lowercase().contains(q) ||
                user.mobileNumber.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    fun copyValue(label: String, value: String) {
        if (value.isBlank()) return
        clipboard.setText(AnnotatedString(value))
        onCopyMessage("$label কপি হয়েছে: $value")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Admin's Own Wallet Balance Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(BrandBlue, Color(0xFF0F294A))
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = BrandGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "আমার অ্যাডমিন অ্যাকাউন্ট ব্যালেন্স",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        if (adminProfile != null) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    "ADMIN",
                                    color = BrandGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = formatBdt(adminProfile?.walletBalance ?: 0L),
                        fontFamily = DisplayFontFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminMiniStatPill("Deposit", formatBdt(adminProfile?.depositBalance ?: 0L), BrandTeal, Modifier.weight(1f))
                        AdminMiniStatPill("Winning", formatBdt(adminProfile?.winningBalance ?: 0L), BrandGold, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AdminMiniStatPill("মোট প্লেয়ার", "${users.size}", Color.White, Modifier.weight(1f))
                        AdminMiniStatPill("Active", "$activeCount", BrandTeal, Modifier.weight(1f))
                        AdminMiniStatPill("Suspend", "$suspendedCount", BrandGold, Modifier.weight(1f))
                        AdminMiniStatPill("Banned", "$bannedCount", BrandRed, Modifier.weight(1f))
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("নাম, Email, App ID, FF UID বা IGN লিখুন...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_user_search_input")
            )
        }

        // Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf(
                    "ALL" to "All (${users.size})",
                    "ACTIVE" to "Active ($activeCount)",
                    "SUSPENDED" to "Suspended ($suspendedCount)",
                    "BANNED" to "Banned ($bannedCount)"
                )
                items(filters) { (key, label) ->
                    FilterChip(
                        selected = statusFilter == key,
                        onClick = { statusFilter = key },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandBlue.copy(alpha = 0.16f),
                            selectedLabelColor = BrandBlue
                        ),
                        modifier = Modifier.testTag("admin_user_filter_${key.lowercase()}")
                    )
                }
            }
        }

        if (filteredUsers.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) "কোনো প্লেয়ার পাওয়া যায়নি।" else "'$searchQuery' দিয়ে কোনো ইউজার মেলেনি।",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        }

        items(filteredUsers, key = { it.userId.ifBlank { it.id } }) { user ->
            val appUid = user.userId.ifBlank { user.id }
            val status = user.accountStatus.ifBlank { "ACTIVE" }.uppercase()
            val isOwnerAccount = AdminConfig.isOwnerEmail(user.email)
            val statusColor = when (status) {
                "BANNED" -> BrandRed
                "SUSPENDED" -> BrandGold
                else -> BrandTeal
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (status != "ACTIVE") statusColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_user_card_$appUid")
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            PlayerIdentityLine(
                                name = user.displayName.ifBlank { "Player" } + if (isOwnerAccount) " (OWNER)" else "",
                                badges = user.badges,
                                equippedTitle = user.equippedTitle,
                                fontSize = 14.5.sp
                            )
                            Text(
                                text = user.email.ifBlank { "No email" },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = statusColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = status,
                                color = statusColor,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Copyable ID Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(10.dp))
                            .clickable { copyValue("User ID", appUid) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ID: $appUid", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = BrandBlue, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "FF UID: ${user.ffUid.ifBlank { "—" }} • IGN: ${user.ign.ifBlank { "—" }}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            Icons.Rounded.ContentCopy,
                            contentDescription = "Copy User ID",
                            tint = BrandBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    if (status != "ACTIVE" && user.statusReason.isNotBlank()) {
                        Text(
                            text = "কারণ: ${user.statusReason}",
                            fontSize = 11.5.sp,
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Wallet Pills
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        UserWalletPill("মোট", formatBdt(user.walletBalance), BrandBlue, Modifier.weight(1f))
                        UserWalletPill("Deposit", formatBdt(user.depositBalance), BrandTeal, Modifier.weight(1f))
                        UserWalletPill("Winning", formatBdt(user.winningBalance), BrandGold, Modifier.weight(1f))
                    }

                    // Action Buttons
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { balanceTarget = user },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_user_balance_btn_$appUid")
                        ) {
                            Text("Add / Cut ৳", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                        OutlinedButton(
                            onClick = { statusTarget = user },
                            enabled = !isOwnerAccount,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (status == "ACTIVE") BrandRed else BrandTeal),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_user_status_btn_$appUid")
                        ) {
                            Icon(
                                imageVector = when (status) {
                                    "ACTIVE" -> Icons.Rounded.PauseCircle
                                    else -> Icons.Rounded.VerifiedUser
                                },
                                contentDescription = null,
                                tint = if (isOwnerAccount) Color.Gray else if (status == "ACTIVE") BrandRed else BrandTeal,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = when {
                                    isOwnerAccount -> "Protected"
                                    status == "ACTIVE" -> "Suspend/Ban"
                                    else -> "Restore"
                                },
                                color = if (isOwnerAccount) Color.Gray else if (status == "ACTIVE") BrandRed else BrandTeal,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    balanceTarget?.let { target ->
        AdjustWalletBucketDialog(
            user = target,
            onDismiss = { balanceTarget = null },
            onConfirm = { bucket, isAdd, amount, note ->
                balanceTarget = null
                onAdjustBucket(target, bucket, isAdd, amount, note)
            }
        )
    }

    statusTarget?.let { target ->
        UpdateAccountStatusDialog(
            user = target,
            onDismiss = { statusTarget = null },
            onConfirm = { newStatus, reason, hours ->
                statusTarget = null
                onSuspendWithDuration(target, newStatus, reason, hours)
            }
        )
    }
}

@Composable
private fun AdminMiniStatPill(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = valueColor, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, maxLines = 1)
            Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
private fun UserWalletPill(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = tint.copy(alpha = 0.1f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = tint, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, maxLines = 1)
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
private fun AdjustWalletBucketDialog(
    user: UserProfile,
    onDismiss: () -> Unit,
    onConfirm: (bucket: String, isAdd: Boolean, amount: Long, note: String) -> Unit
) {
    var isAdd by remember { mutableStateOf(true) }
    var bucket by remember { mutableStateOf("DEPOSIT") }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val parsedAmount = amountText.toLongOrNull() ?: 0L
    val currentDeposit = user.depositBalance
    val currentWinning = user.winningBalance
    val previewDeposit = if (bucket == "DEPOSIT") {
        (currentDeposit + if (isAdd) parsedAmount else -parsedAmount).coerceAtLeast(0L)
    } else currentDeposit
    val previewWinning = if (bucket == "WINNING") {
        (currentWinning + if (isAdd) parsedAmount else -parsedAmount).coerceAtLeast(0L)
    } else currentWinning

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add / Cut ৳ • ${user.displayName}", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("বর্তমান: Deposit ${formatBdt(currentDeposit)} | Winning ${formatBdt(currentWinning)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isAdd,
                        onClick = { isAdd = true },
                        label = { Text("+ Add Money", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !isAdd,
                        onClick = { isAdd = false },
                        label = { Text("- Cut Money", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = bucket == "DEPOSIT",
                        onClick = { bucket = "DEPOSIT" },
                        label = { Text("Deposit", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = bucket == "WINNING",
                        onClick = { bucket = "WINNING" },
                        label = { Text("Winning", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; error = null },
                    label = { Text("টাকার পরিমাণ (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("নোট / কারণ (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = (if (isAdd) BrandTeal else BrandRed).copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "আপডেটের পর:\nDeposit ${formatBdt(previewDeposit)} • Winning ${formatBdt(previewWinning)} • মোট ${formatBdt(previewDeposit + previewWinning)}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                if (error != null) {
                    Text(error.orEmpty(), color = BrandRed, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    if (amt <= 0L) error = "সঠিক টাকার পরিমাণ লিখুন।" else onConfirm(bucket, isAdd, amt, note)
                },
                colors = ButtonDefaults.buttonColors(containerColor = if (isAdd) BrandTeal else BrandRed)
            ) {
                Text(if (isAdd) "টাকা যোগ করুন" else "টাকা কাটুন", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun UpdateAccountStatusDialog(
    user: UserProfile,
    onDismiss: () -> Unit,
    onConfirm: (newStatus: String, reason: String, durationHours: Long) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(user.accountStatus.ifBlank { "ACTIVE" }.uppercase()) }
    var reason by remember { mutableStateOf(user.statusReason) }
    var durationHours by remember { mutableStateOf(24L) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Player Status • ${user.displayName}", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("অ্যাকাউন্ট স্ট্যাটাস নির্বাচন করুন:", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ACTIVE" to "Active", "SUSPENDED" to "Suspend", "BANNED" to "Ban").forEach { (key, label) ->
                        FilterChip(
                            selected = selectedStatus == key,
                            onClick = { selectedStatus = key },
                            label = { Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (selectedStatus == "SUSPENDED") {
                    Text("সাসপেন্ডের মেয়াদ (কাউন্টডাউন সহ):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(1L to "1h", 24L to "24h", 72L to "3d", 168L to "7d", 720L to "30d")) { (hrs, lbl) ->
                            FilterChip(
                                selected = durationHours == hrs,
                                onClick = { durationHours = hrs },
                                label = { Text(lbl, fontSize = 11.5.sp) }
                            )
                        }
                    }
                }
                if (selectedStatus != "ACTIVE") {
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("সাসপেন্ড / ব্যানের কারণ") },
                        placeholder = { Text("যেমন: হ্যাক ব্যবহার / ফেক TrxID") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedStatus, reason, if (selectedStatus == "SUSPENDED") durationHours else 0L) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (selectedStatus) {
                        "BANNED" -> BrandRed
                        "SUSPENDED" -> BrandGold
                        else -> BrandTeal
                    }
                )
            ) {
                Text("আপডেট করুন", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
fun AdminTopUpOrdersTab(
    orders: List<TopUpOrder>,
    packages: List<com.example.data.TopUpPackageDoc> = emptyList(),
    onDeliver: (TopUpOrder) -> Unit,
    onReject: (TopUpOrder) -> Unit,
    onSavePackage: (com.example.data.TopUpPackageDoc) -> Unit = {},
    onDeletePackage: (String) -> Unit = {},
    onCopyMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val openCount = remember(orders) { orders.count { it.status in setOf("PENDING", "PROCESSING") } }
    var editingPkg by remember { mutableStateOf<com.example.data.TopUpPackageDoc?>(null) }
    var showPkgDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // --- Manage Diamond Top-Up Packages (Admin CRUD) ---
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Diamond Top-Up Packages (${packages.size})", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Text(
                                "নতুন ডায়মন্ড অ্যামাউন্ট ও প্রাইস যোগ/এডিট করুন (খালি থাকলে ডিফল্ট প্যাকেজ দেখাবে)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = {
                                editingPkg = com.example.data.TopUpPackageDoc(active = true, sortOrder = packages.size)
                                showPkgDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.height(48.dp).testTag("admin_add_topup_pkg_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (packages.isEmpty()) {
                        Text(
                            "কাস্টম প্যাকেজ যোগ করা হয়নি। '+ Add' চেপে ডায়মন্ড ও দাম সেট করুন।",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        packages.forEach { pkg ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.background, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${pkg.diamonds} • ${formatBdt(pkg.priceBdt)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        buildString {
                                            append(pkg.bonusLabel.ifBlank { "Direct UID" })
                                            if (pkg.badge.isNotBlank()) append(" • ${pkg.badge}")
                                            if (!pkg.active) append(" • HIDDEN")
                                        },
                                        fontSize = 11.sp,
                                        color = if (pkg.active) MaterialTheme.colorScheme.onSurfaceVariant else BrandRed
                                    )
                                }
                                IconButton(
                                    onClick = { editingPkg = pkg; showPkgDialog = true },
                                    modifier = Modifier.testTag("admin_edit_pkg_${pkg.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit package", tint = BrandBlue)
                                }
                                IconButton(
                                    onClick = { onDeletePackage(pkg.id) },
                                    modifier = Modifier.testTag("admin_delete_pkg_${pkg.id}")
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete package", tint = BrandRed)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrandBlue.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Diamond, contentDescription = null, tint = BrandBlue)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AI-Verified Top-Up Queue ($openCount open)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        Text(
                            "পেমেন্ট ভেরিফাই ও AI UID চেক সম্পন্ন অর্ডারগুলো এখানে আসে। ডায়মন্ড পাঠিয়ে Mark Delivered চাপুন।",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (orders.isEmpty()) {
            item {
                Text("এখনো কোনো টপ-আপ অর্ডার নেই।", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        items(orders, key = { "${it.userId}_${it.id}" }) { order ->
            val st = order.status.uppercase()
            val statusColor = when (st) {
                "DELIVERED" -> BrandTeal
                "REJECTED" -> BrandRed
                "PROCESSING" -> BrandViolet
                else -> BrandGold
            }
            val canAct = st == "PENDING" || st == "PROCESSING"

            Surface(
                shape = RoundedCornerShape(15.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(15.dp))
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${order.packageName} • ${formatBdt(order.price)}", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = statusColor.copy(alpha = 0.16f)
                        ) {
                            Text(
                                st,
                                color = statusColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                            .clickable {
                                clipboard.setText(AnnotatedString(order.playerUid))
                                onCopyMessage("FF UID কপি হয়েছে: ${order.playerUid}")
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("FF UID: ${order.playerUid}", color = BrandBlue, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy UID", tint = BrandBlue, modifier = Modifier.size(16.dp))
                    }

                    Text(
                        text = buildString {
                            append("Method: ${order.method}")
                            if (order.trxId.isNotBlank()) append(" • TrxID: ${order.trxId}")
                            append(" • ${formatTimestamp(order.createdAt)}")
                        },
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (order.aiNote.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BrandViolet.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandViolet, modifier = Modifier.size(14.dp))
                            Text(order.aiNote, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    if (canAct) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onDeliver(order) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Mark Delivered", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onReject(order) },
                                border = BorderStroke(1.dp, BrandRed),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Block, contentDescription = null, tint = BrandRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reject & Refund", color = BrandRed, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPkgDialog) {
        val base = editingPkg ?: com.example.data.TopUpPackageDoc(active = true)
        var diamondsText by remember(base) { mutableStateOf(base.diamonds) }
        var nameText by remember(base) { mutableStateOf(base.name) }
        var priceText by remember(base) { mutableStateOf(if (base.priceBdt > 0L) base.priceBdt.toString() else "") }
        var bonusText by remember(base) { mutableStateOf(base.bonusLabel) }
        var badgeText by remember(base) { mutableStateOf(base.badge) }
        var activeFlag by remember(base) { mutableStateOf(base.active) }

        AlertDialog(
            onDismissRequest = { showPkgDialog = false },
            title = { Text(if (base.id.isBlank()) "নতুন টপ-আপ প্যাকেজ" else "প্যাকেজ এডিট", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = diamondsText,
                        onValueChange = { diamondsText = it },
                        label = { Text("Diamond Amount (e.g. 115 Diamonds)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_pkg_diamonds_input")
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter(Char::isDigit) },
                        label = { Text("Diamond Price (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_pkg_price_input")
                    )
                    OutlinedTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        label = { Text("Display Title (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bonusText,
                        onValueChange = { bonusText = it },
                        label = { Text("Subtitle / Bonus (e.g. +10 Bonus)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = badgeText,
                        onValueChange = { badgeText = it },
                        label = { Text("Tag Badge (e.g. HOT, BEST)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Visible to Players (ON/OFF)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Switch(checked = activeFlag, onCheckedChange = { activeFlag = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = priceText.toLongOrNull() ?: 0L
                        if (diamondsText.isNotBlank() && price > 0L) {
                            onSavePackage(
                                base.copy(
                                    diamonds = diamondsText.trim(),
                                    name = nameText.trim().ifBlank { diamondsText.trim() },
                                    priceBdt = price,
                                    bonusLabel = bonusText.trim().ifBlank { "Direct UID" },
                                    badge = badgeText.trim(),
                                    active = activeFlag
                                )
                            )
                            showPkgDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    modifier = Modifier.testTag("admin_pkg_save_btn")
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPkgDialog = false }) { Text("বাতিল") }
            }
        )
    }
}
