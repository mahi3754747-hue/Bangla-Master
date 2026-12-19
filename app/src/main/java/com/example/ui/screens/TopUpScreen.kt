package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkElevated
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
    onOrderTopUp: (TopUpPackage, String, String) -> Unit,
    onAddMoneyClick: () -> Unit
) {
    var selectedPkg by remember { mutableStateOf<TopUpPackage?>(null) }
    val packageRows = remember { TournamentCatalog.topUpPackages.chunked(2) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkShell),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(DeepIndigo, Color(0xFF1E88E5))
                            )
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Diamond Top Up",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "BD সার্ভার UID-তে ইনস্ট্যান্ট ডায়মন্ড ডেলিভারি",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE3ECFF)
                        )
                        Spacer(Modifier.height(8.dp))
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
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("+ Add", fontWeight = FontWeight.Bold)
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
            items(topUpOrders.take(6), key = { it.id.ifBlank { "${it.packageName}_${it.playerUid}" } }) { order ->
                Surface(
                    color = DarkCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(order.packageName, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("UID: ${order.playerUid} • ${formatTimestamp(order.createdAt)}", color = TextMuted, fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatBdt(order.price), color = AmberGold, fontWeight = FontWeight.Bold)
                            Text(order.status, color = if (order.status == "COMPLETED") EmeraldAction else SunsetOrange, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
            onDismiss = { selectedPkg = null },
            onConfirm = { uid ->
                selectedPkg = null
                onOrderTopUp(activePkg, uid, "Wallet")
            },
            onAddMoneyClick = {
                selectedPkg = null
                onAddMoneyClick()
            }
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
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    onAddMoneyClick: () -> Unit
) {
    var uid by remember { mutableStateOf(defaultUid) }
    var error by remember { mutableStateOf<String?>(null) }
    val canAfford = walletBalance >= pkg.priceBdt

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkCard,
        title = { Text(pkg.name, color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "মূল্য: ${formatBdt(pkg.priceBdt.toLong())} • ব্যালেন্স: ${formatBdt(walletBalance)}",
                    color = AmberGold,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = uid,
                    onValueChange = { uid = it.filter { ch -> ch.isDigit() }; error = null },
                    label = { Text("Free Fire UID") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("topup_uid_input")
                )
                if (!canAfford) {
                    Text("অপর্যাপ্ত ব্যালেন্স! প্রথমে টাকা অ্যাড করুন।", color = StatusLive, fontSize = 12.sp)
                }
                if (error != null) {
                    Text(error.orEmpty(), color = StatusLive, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            if (canAfford) {
                Button(
                    onClick = {
                        if (uid.length < 5) error = "সঠিক Free Fire UID দিন" else onConfirm(uid)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange, contentColor = Color.White),
                    modifier = Modifier.testTag("topup_confirm_button")
                ) {
                    Text("অর্ডার করুন", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onAddMoneyClick,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepIndigo, contentColor = Color.White)
                ) {
                    Text("Add Money")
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
