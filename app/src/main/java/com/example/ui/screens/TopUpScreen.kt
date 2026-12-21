package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TopUpOrder
import com.example.data.TopUpPackage
import com.example.data.TournamentCatalog
import com.example.data.UserProfile
import com.example.ui.components.formatBdt
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandRed
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkShell
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.SkyBlueTop
import com.example.ui.theme.StatusLive
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TopUpScreen(
    profile: UserProfile?,
    topUpOrders: List<TopUpOrder>,
    bkashNumber: String,
    nagadNumber: String,
    rocketNumber: String,
    isBusy: Boolean,
    onBack: () -> Unit,
    onOrderTopUp: (TopUpPackage, String, String, String) -> Unit,
    onAddMoneyClick: () -> Unit,
    onCopyMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedPkg by remember { mutableStateOf<TopUpPackage?>(null) }
    val packageRows = remember { TournamentCatalog.topUpPackages.chunked(2) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkShell)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleSubHeader(title = "Diamond Top Up", onBack = onBack)
        if (isBusy) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = AmberGold
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                                Brush.horizontalGradient(
                                    listOf(DeepIndigo, Color(0xFF1E88E5))
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI-Verified Auto Top-Up",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Wallet অথবা bKash/Nagad/Rocket SMS TrxID দিয়ে অটো পেমেন্ট ও AI UID যাচাই",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE3ECFF)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Balance: ${formatBdt(profile?.walletBalance ?: 0L)}",
                                    color = AmberGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Button(
                                onClick = onAddMoneyClick,
                                colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange, contentColor = Color.White),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("+ Add", fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "পেমেন্ট ভেরিফাই ও AI UID চেক শেষে অর্ডার PROCESSING হিসেবে কিউতে থাকে — অ্যাডমিন ১ ক্লিকে ডেলিভার করেন।",
                                    color = Color.White,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            items(packageRows) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { pkg ->
                        TopUpPackageCard(
                            pkg = pkg,
                            onClick = { selectedPkg = pkg },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            if (topUpOrders.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Recent Top-Up Orders",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                items(topUpOrders.take(10), key = { it.id.ifBlank { "${it.packageName}_${it.playerUid}_${it.createdAt}" } }) { order ->
                    val statusUpper = order.status.uppercase()
                    val statusColor = when (statusUpper) {
                        "DELIVERED", "COMPLETED" -> EmeraldAction
                        "REJECTED" -> BrandRed
                        "PROCESSING" -> Color(0xFFA78BFA)
                        else -> SunsetOrange
                    }
                    val statusLabel = when (statusUpper) {
                        "DELIVERED", "COMPLETED" -> "Delivered"
                        "REJECTED" -> "Rejected"
                        "PROCESSING" -> "পেমেন্ট ভেরিফায়েড • ডেলিভারির অপেক্ষায়"
                        else -> "Pending"
                    }

                    Surface(
                        color = DarkCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(order.packageName, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = buildString {
                                            append("UID: ${order.playerUid} • ${order.method}")
                                            if (order.trxId.isNotBlank()) append(" (${order.trxId})")
                                            append(" • ${formatTimestamp(order.createdAt)}")
                                        },
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(formatBdt(order.price), color = AmberGold, fontWeight = FontWeight.Bold)
                            }
                            Surface(
                                color = statusColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = statusLabel,
                                    color = statusColor,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                            if (order.aiNote.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandViolet, modifier = Modifier.size(13.dp))
                                    Text(order.aiNote, color = TextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val activePkg = selectedPkg
    if (activePkg != null) {
        TopUpOrderDialog(
            pkg = activePkg,
            defaultUid = profile?.ffUid.orEmpty(),
            walletBalance = profile?.walletBalance ?: 0L,
            bkashNumber = bkashNumber,
            nagadNumber = nagadNumber,
            rocketNumber = rocketNumber,
            onDismiss = { selectedPkg = null },
            onConfirm = { uid, method, trxId ->
                selectedPkg = null
                onOrderTopUp(activePkg, uid, method, trxId)
            },
            onAddMoneyClick = {
                selectedPkg = null
                onAddMoneyClick()
            },
            onCopyMessage = onCopyMessage
        )
    }
}

@Composable
private fun TopUpPackageCard(
    pkg: TopUpPackage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = DarkCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (pkg.badge != null) AmberGold.copy(alpha = 0.5f) else DarkBorder),
        modifier = modifier.testTag("topup_pkg_${pkg.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Diamond, contentDescription = null, tint = SkyBlueTop, modifier = Modifier.size(22.dp))
                if (pkg.badge != null) {
                    Surface(color = SunsetOrange, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = pkg.badge,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(pkg.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
            Text(pkg.bonusLabel, color = TextSecondary, fontSize = 11.sp, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(formatBdt(pkg.priceBdt.toLong()), color = AmberGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.FlashOn, contentDescription = null, tint = EmeraldAction, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun TopUpOrderDialog(
    pkg: TopUpPackage,
    defaultUid: String,
    walletBalance: Long,
    bkashNumber: String,
    nagadNumber: String,
    rocketNumber: String,
    onDismiss: () -> Unit,
    onConfirm: (uid: String, method: String, trxId: String) -> Unit,
    onAddMoneyClick: () -> Unit,
    onCopyMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var uid by remember { mutableStateOf(defaultUid) }
    var method by remember { mutableStateOf(if (walletBalance >= pkg.priceBdt) "Wallet" else "bKash") }
    var trxId by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val isWallet = method == "Wallet"
    val canAffordWallet = walletBalance >= pkg.priceBdt
    val targetNumber = when (method) {
        "bKash" -> bkashNumber
        "Nagad" -> nagadNumber
        "Rocket" -> rocketNumber
        else -> ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkCard,
        title = { Text(pkg.name, color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "মূল্য: ${formatBdt(pkg.priceBdt.toLong())} • ওয়ালেট: ${formatBdt(walletBalance)}",
                    color = AmberGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Wallet", "bKash", "Nagad", "Rocket")) { option ->
                        FilterChip(
                            selected = method == option,
                            onClick = { method = option; error = null },
                            label = { Text(option, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlue.copy(alpha = 0.25f),
                                selectedLabelColor = Color.White,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = uid,
                    onValueChange = { uid = it.filter { ch -> ch.isDigit() }; error = null },
                    label = { Text("Free Fire UID") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("topup_uid_input")
                )

                if (isWallet) {
                    if (!canAffordWallet) {
                        Text("ওয়ালেটে পর্যাপ্ত টাকা নেই! Add Money করুন অথবা bKash/Nagad/Rocket নির্বাচন করুন।", color = StatusLive, fontSize = 11.5.sp)
                    }
                } else {
                    if (targetNumber.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DeepIndigo.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .clickable {
                                    clipboard.setText(AnnotatedString(targetNumber))
                                    onCopyMessage("$method নম্বর কপি হয়েছে: $targetNumber")
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Send Money ($method): $targetNumber", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("ঠিক ৳${pkg.priceBdt} পাঠিয়ে TrxID নিচে লিখুন", color = AmberGold, fontSize = 10.5.sp)
                            }
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy number", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                    OutlinedTextField(
                        value = trxId,
                        onValueChange = { trxId = it.uppercase().filter { ch -> ch.isLetterOrDigit() || ch == '_' || ch == '-' }; error = null },
                        label = { Text("$method TrxID (অটো SMS ভেরিফাই)") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("topup_trx_input")
                    )
                }

                if (error != null) {
                    Text(error.orEmpty(), color = StatusLive, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            if (isWallet && !canAffordWallet) {
                Button(
                    onClick = onAddMoneyClick,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepIndigo, contentColor = Color.White)
                ) {
                    Text("Add Money")
                }
            } else {
                Button(
                    onClick = {
                        when {
                            uid.length < 5 -> error = "সঠিক Free Fire UID দিন (কমপক্ষে ৫ সংখ্যা)"
                            !isWallet && trxId.length < 6 -> error = "সঠিক $method TrxID লিখুন"
                            else -> onConfirm(uid, method, trxId)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange, contentColor = Color.White),
                    modifier = Modifier.testTag("topup_confirm_button")
                ) {
                    Text("AI Verify ও অর্ডার", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = TextSecondary)
            }
        }
    )
}
