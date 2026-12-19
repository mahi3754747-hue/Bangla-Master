package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.AppSettings
import com.example.data.MatchRegistration
import com.example.data.UserProfile
import com.example.ui.components.formatBdt
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.SunsetOrange

@Composable
fun AdminRoomsTab(
    registrations: List<MatchRegistration>,
    isBusy: Boolean,
    onUpdateRoom: (MatchRegistration, String, String, String) -> Unit
) {
    var editingReg by remember { mutableStateOf<MatchRegistration?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (registrations.isEmpty()) {
            item { AdminEmptyState("কোনো ম্যাচ রেজিস্ট্রেশন পাওয়া যায়নি") }
        } else {
            items(registrations, key = { "${it.userId}_${it.id.ifBlank { it.tournamentId }}" }) { reg ->
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(reg.tournamentTitle, color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            AdminStatusBadge(reg.status)
                        }
                        Text("Player: ${reg.ign} (UID: ${reg.ffUid}) • Slot #${reg.slotNumber}", color = LightTextSecondary, fontSize = 12.sp)
                        Text("Room ID: ${reg.roomId}   |   Pass: ${reg.roomPassword}", color = DeepIndigo, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Button(
                            onClick = { editingReg = reg },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepIndigo, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Update Room ID & Pass", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }

    val target = editingReg
    if (target != null) {
        var roomId by remember(target) { mutableStateOf(target.roomId) }
        var roomPass by remember(target) { mutableStateOf(target.roomPassword) }
        var status by remember(target) { mutableStateOf(target.status) }
        AlertDialog(
            onDismissRequest = { editingReg = null },
            containerColor = CardWhite,
            title = { Text("Room ID আপডেট", color = LightTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${target.tournamentTitle} (${target.ign})", color = LightTextSecondary, fontSize = 12.sp)
                    OutlinedTextField(value = roomId, onValueChange = { roomId = it }, label = { Text("Room ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = roomPass, onValueChange = { roomPass = it }, label = { Text("Room Password") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("REGISTERED", "LIVE", "COMPLETED").forEach { st ->
                            FilterChip(
                                selected = status == st,
                                onClick = { status = st },
                                label = { Text(st, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepIndigo, selectedLabelColor = Color.White)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        editingReg = null
                        onUpdateRoom(target, roomId, roomPass, status)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction, contentColor = Color.White)
                ) {
                    Text("Save & Notify", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { editingReg = null }) { Text("Cancel", color = LightTextSecondary) } }
        )
    }
}

@Composable
fun AdminUsersTab(
    users: List<UserProfile>,
    isBusy: Boolean,
    onAdjustBalance: (UserProfile, Long, Long, String) -> Unit
) {
    var editingUser by remember { mutableStateOf<UserProfile?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (users.isEmpty()) {
            item { AdminEmptyState("কোনো ইউজার পাওয়া যায়নি") }
        } else {
            items(users, key = { it.userId.ifBlank { it.email } }) { user ->
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.displayName.ifBlank { "Player" }, color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(user.email, color = LightTextSecondary, fontSize = 12.sp)
                            }
                            Text(formatBdt(user.walletBalance), color = EmeraldAction, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Text(
                            text = "IGN: ${user.ign.ifBlank { "-" }} • UID: ${user.ffUid.ifBlank { "-" }} • Mob: ${user.mobileNumber.ifBlank { "-" }}",
                            color = LightTextSecondary,
                            fontSize = 11.sp
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Dep: ৳${user.depositBalance}  |  Win: ৳${user.winningBalance}", color = DeepIndigo, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            TextButton(
                                onClick = { editingUser = user },
                                enabled = !isBusy
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = SunsetOrange)
                                Spacer(Modifier.width(4.dp))
                                Text("Edit Balance", color = SunsetOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    val target = editingUser
    if (target != null) {
        var depText by remember(target) { mutableStateOf(target.depositBalance.toString()) }
        var winText by remember(target) { mutableStateOf(target.winningBalance.toString()) }
        var note by remember(target) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { editingUser = null },
            containerColor = CardWhite,
            title = { Text("Edit Balance (${target.displayName})", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = depText,
                        onValueChange = { depText = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Deposit Balance (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = winText,
                        onValueChange = { winText = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Winning Balance (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        editingUser = null
                        onAdjustBalance(
                            target,
                            depText.toLongOrNull() ?: target.depositBalance,
                            winText.toLongOrNull() ?: target.winningBalance,
                            note
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange, contentColor = Color.White)
                ) {
                    Text("Save Balance", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { editingUser = null }) { Text("Cancel", color = LightTextSecondary) } }
        )
    }
}

@Composable
fun AdminSettingsTab(
    currentSettings: AppSettings,
    isBusy: Boolean,
    onSaveSettings: (AppSettings) -> Unit
) {
    var sendMoneyNumber by remember(currentSettings.sendMoneyNumber) { mutableStateOf(currentSettings.sendMoneyNumber) }
    var marqueeText by remember(currentSettings.marqueeText) { mutableStateOf(currentSettings.marqueeText) }
    var popupTitle by remember(currentSettings.popupTitle) { mutableStateOf(currentSettings.popupTitle) }
    var popupBody by remember(currentSettings.popupBody) { mutableStateOf(currentSettings.popupBody) }
    var popupEnabled by remember(currentSettings.popupEnabled) { mutableStateOf(currentSettings.popupEnabled) }
    var minWithdraw by remember(currentSettings.minWithdraw) { mutableStateOf(currentSettings.minWithdraw.toString()) }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, LightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("পেমেন্ট ও হোম সেটিংস (Live)", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    SettingsField("Send Money Number (bKash/Nagad/Rocket/Upay)", sendMoneyNumber, { sendMoneyNumber = it.filter { ch -> ch.isDigit() }.take(15) }, KeyboardType.Phone)
                    SettingsField("Minimum Withdraw (৳)", minWithdraw, { minWithdraw = it.filter { ch -> ch.isDigit() }.take(5) }, KeyboardType.Number)
                    SettingsField("Home Ticker Notice (Marquee)", marqueeText, { marqueeText = it }, KeyboardType.Text, singleLine = false)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Startup Bonus Popup চালু রাখুন", color = LightTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("বন্ধ করলে হোমে পপআপ দেখাবে না", color = LightTextSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = popupEnabled,
                            onCheckedChange = { popupEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SunsetOrange)
                        )
                    }
                    SettingsField("Popup Title", popupTitle, { popupTitle = it }, KeyboardType.Text)
                    SettingsField("Popup Notice Lines (এক লাইনে একটি অফার)", popupBody, { popupBody = it }, KeyboardType.Text, singleLine = false)
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            onSaveSettings(
                                AppSettings(
                                    sendMoneyNumber = sendMoneyNumber.ifBlank { currentSettings.sendMoneyNumber },
                                    marqueeText = marqueeText.ifBlank { currentSettings.marqueeText },
                                    popupTitle = popupTitle.ifBlank { "Bangla Master Notice" },
                                    popupBody = popupBody.ifBlank { currentSettings.popupBody },
                                    popupEnabled = popupEnabled,
                                    minWithdraw = (minWithdraw.toLongOrNull() ?: 100L).coerceIn(10L, 10000L)
                                )
                            )
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_save_settings_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save Settings", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = LightTextPrimary,
            unfocusedTextColor = LightTextPrimary,
            focusedBorderColor = SunsetOrange,
            unfocusedBorderColor = LightBorder
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
