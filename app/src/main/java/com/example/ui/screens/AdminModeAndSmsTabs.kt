package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.AddModerator
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.RemoveModerator
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.AdminConfig
import com.example.data.AdminRoleDoc
import com.example.data.PaymentSmsRecord
import com.example.data.UserProfile
import com.example.service.PaymentNotificationListenerService
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal

@Composable
fun AdminSmsAutoVerifyTab(
    records: List<PaymentSmsRecord>,
    onUploadRawSms: (String) -> Unit,
    onUploadManual: (trxId: String, method: String, amount: Long, sender: String) -> Unit,
    onDelete: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasNotifAccess by remember {
        mutableStateOf(PaymentNotificationListenerService.isPermissionEnabled(context))
    }
    var autoSyncEnabled by remember {
        mutableStateOf(PaymentNotificationListenerService.isAutoSyncEnabled(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifAccess = PaymentNotificationListenerService.isPermissionEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var rawSms by remember { mutableStateOf("") }
    var manualTrx by remember { mutableStateOf("") }
    var manualMethod by remember { mutableStateOf("bKash") }
    var manualAmount by remember { mutableStateOf("") }
    var manualSender by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Notification Auto-Sync Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (hasNotifAccess) BrandTeal.copy(alpha = 0.5f) else BrandGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (hasNotifAccess) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                            contentDescription = null,
                            tint = if (hasNotifAccess) BrandTeal else BrandGold
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto Payment SMS Sync", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                if (hasNotifAccess) "চালু আছে — bKash/Nagad/Rocket মেসেজ এলেই TrxID অটো ফায়ারবেজে যাবে"
                                else "বন্ধ আছে — নিচের বাটনে চাপ দিয়ে Notification Access চালু করুন",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Auto-Upload Incoming Payments", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = autoSyncEnabled,
                            onCheckedChange = {
                                autoSyncEnabled = it
                                PaymentNotificationListenerService.setAutoSyncEnabled(context, it)
                            }
                        )
                    }

                    Button(
                        onClick = {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (hasNotifAccess) BrandTeal else BrandBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("open_notif_listener_settings")
                    ) {
                        Text(
                            if (hasNotifAccess) "Notification Access সেটিংস দেখুন (Connected)"
                            else "Notification Access চালু করুন",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Paste raw SMS auto-parser
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, tint = BrandBlue)
                        Spacer(Modifier.width(8.dp))
                        Text("Paste Payment SMS (Auto Parse)", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                    }
                    OutlinedTextField(
                        value = rawSms,
                        onValueChange = { rawSms = it },
                        label = { Text("bKash / Nagad / Rocket SMS পেস্ট করুন") },
                        placeholder = { Text("You have received Tk 200.00 from 017... TrxID BL74K92MPX") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("admin_paste_sms_input")
                    )
                    Button(
                        onClick = {
                            if (rawSms.isNotBlank()) {
                                onUploadRawSms(rawSms)
                                rawSms = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_upload_raw_sms_button")
                    ) {
                        Text("পার্স করে Firebase-এ আপলোড করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Manual TrxID quick-entry
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Manual TrxID Entry", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("bKash", "Nagad", "Rocket").forEach { m ->
                            FilterChip(
                                selected = manualMethod == m,
                                onClick = { manualMethod = m },
                                label = { Text(m, fontSize = 12.sp) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = manualTrx,
                            onValueChange = { manualTrx = it.trim().uppercase() },
                            label = { Text("TrxID") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = manualAmount,
                            onValueChange = { manualAmount = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Amount ৳") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = manualSender,
                        onValueChange = { manualSender = it.filter { ch -> ch.isDigit() }.take(11) },
                        label = { Text("Sender Number (Optional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            val amt = manualAmount.toLongOrNull() ?: 0L
                            if (manualTrx.length >= 6 && amt >= 1L) {
                                onUploadManual(manualTrx, manualMethod, amt, manualSender)
                                manualTrx = ""
                                manualAmount = ""
                                manualSender = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("TrxID অ্যাড করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = "Uploaded Payment SMS (${records.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (records.isEmpty()) {
            item {
                Text(
                    "এখনো কোনো পেমেন্ট মেসেজ আপলোড হয়নি।",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }
        } else {
            items(records, key = { it.trxId.ifBlank { it.docId } }) { rec ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (rec.claimed) BrandTeal.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${rec.method} • ৳${rec.amount} • ${rec.trxId}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                if (rec.claimed) "CLAIMED (Verified)" else "AVAILABLE (Waiting for player)",
                                fontSize = 11.5.sp,
                                color = if (rec.claimed) BrandTeal else BrandGold,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (rec.senderNumber.isNotBlank()) {
                                Text("From: ${rec.senderNumber}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { onDelete(rec.trxId.ifBlank { rec.docId }) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete TrxID", tint = BrandRed)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Owner-only Admin Mode tab.
 * Strictly hidden from delegated admins and guarded by Firestore rules (isOwnerAdmin()).
 */
@Composable
fun AdminRoleModeTab(
    adminRoles: List<AdminRoleDoc>,
    users: List<UserProfile>,
    onGrantAdmin: (email: String, displayName: String) -> Unit,
    onRevokeAdmin: (email: String) -> Unit
) {
    var emailInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }

    val activeEmails = remember(adminRoles) {
        adminRoles.filter { it.active }.map { AdminConfig.normalizeEmail(it.email) }.toSet()
    }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = BrandBlue.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, BrandBlue.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Owner Admin Mode", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrandBlue)
                        Text(
                            "শুধুমাত্র মেইন ওনার (${AdminConfig.OWNER_EMAILS.first()}) অন্য কাউকে অ্যাডমিন প্যানেল দিতে বা রিমুভ করতে পারবেন। অন্য অ্যাডমিনরা কাউকে অ্যাডমিন বানাতে পারবে না।",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("নতুন অ্যাডমিন যোগ করুন (By Gmail)", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it.trim() },
                        label = { Text("Gmail / Email Address") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth().testTag("admin_mode_email_input")
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Admin Name (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (emailInput.contains("@")) {
                                onGrantAdmin(emailInput, nameInput)
                                emailInput = ""
                                nameInput = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("grant_admin_button")
                    ) {
                        Icon(Icons.Rounded.AddModerator, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("অ্যাডমিন প্যানেল দিন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("বর্তমান অ্যাডমিনরা (${adminRoles.count { it.active }})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        if (adminRoles.isEmpty()) {
            item {
                Text(
                    "এখনো কাউকে অ্যাডমিন অ্যাক্সেস দেওয়া হয়নি।",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }
        } else {
            items(adminRoles, key = { it.email.ifBlank { it.docId } }) { role ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, BrandTeal.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandTeal, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(role.displayName.ifBlank { "Admin" }, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(role.email, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(
                            onClick = { onRevokeAdmin(role.email) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandRed),
                            border = BorderStroke(1.dp, BrandRed)
                        ) {
                            Icon(Icons.Rounded.RemoveModerator, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Remove", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text("প্লেয়ার তালিকা থেকে দ্রুত অ্যাডমিন করুন", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
        }

        items(users.filter { !AdminConfig.isOwnerEmail(it.email) && it.email.isNotBlank() }, key = { it.userId }) { u ->
            val email = AdminConfig.normalizeEmail(u.email)
            val alreadyAdmin = email in activeEmails
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(u.displayName.ifBlank { "Player" }, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(email, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (alreadyAdmin) {
                        OutlinedButton(
                            onClick = { onRevokeAdmin(email) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandRed),
                            border = BorderStroke(1.dp, BrandRed)
                        ) {
                            Text("Remove", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { onGrantAdmin(email, u.displayName) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Give Admin", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
