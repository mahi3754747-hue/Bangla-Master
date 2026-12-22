package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppNotification
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EsportsCyan
import com.example.ui.theme.EsportsEmerald
import com.example.ui.theme.EsportsGold
import com.example.ui.theme.EsportsCrimson
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit,
    onNotificationClick: (AppNotification) -> Unit,
    onDeleteNotification: (AppNotification) -> Unit = {},
    onCopyText: (label: String, value: String) -> Unit = { _, _ -> }
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NOTIFICATIONS (${notifications.size})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }
            Spacer(Modifier.height(12.dp))
            if (notifications.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.NotificationsNone, contentDescription = null, tint = TextMuted, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("কোনো নোটিফিকেশন নেই", color = TextSecondary)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(notifications, key = { it.id.ifBlank { "${it.title}_${it.body}" } }) { notif ->
                        val (icon, tint) = when (notif.category) {
                            "ROOM" -> Icons.Filled.Key to EsportsEmerald
                            "WALLET" -> Icons.Filled.AccountBalanceWallet to EsportsGold
                            "PROMO", "SPIN" -> Icons.Filled.Campaign to EsportsCyan
                            else -> Icons.Filled.SportsEsports to EsportsEmerald
                        }
                        Surface(
                            onClick = { onNotificationClick(notif) },
                            color = if (notif.unread) SurfaceElevated else SurfaceCard,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (notif.unread) EsportsEmerald.copy(alpha = 0.45f) else BorderSubtle
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(tint.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                notif.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = TextPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (notif.unread) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(EsportsEmerald)
                                                )
                                            }
                                        }
                                        Text(notif.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Spacer(Modifier.height(4.dp))
                                        Text(formatTimestamp(notif.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    }
                                    IconButton(
                                        onClick = { onDeleteNotification(notif) },
                                        modifier = Modifier.testTag("delete_notification_${notif.id}")
                                    ) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete notification",
                                            tint = EsportsCrimson.copy(alpha = 0.85f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (notif.roomId.isNotBlank() || notif.roomPassword.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (notif.roomId.isNotBlank()) {
                                            OutlinedButton(
                                                onClick = { onCopyText("Room ID", notif.roomId) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("notif_copy_id_${notif.id}")
                                            ) {
                                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp), tint = EsportsEmerald)
                                                Spacer(Modifier.width(4.dp))
                                                Text("ID: ${notif.roomId}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EsportsEmerald, maxLines = 1)
                                            }
                                        }
                                        if (notif.roomPassword.isNotBlank()) {
                                            OutlinedButton(
                                                onClick = { onCopyText("Password", notif.roomPassword) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("notif_copy_pass_${notif.id}")
                                            ) {
                                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp), tint = EsportsGold)
                                                Spacer(Modifier.width(4.dp))
                                                Text("Pass: ${notif.roomPassword}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EsportsGold, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
