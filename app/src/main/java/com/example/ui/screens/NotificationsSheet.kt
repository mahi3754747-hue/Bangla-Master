package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppNotification
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily

private fun AppNotification.isGiftNotification(): Boolean {
    return category.equals("GIFT", ignoreCase = true) ||
        title.contains("গিফট", ignoreCase = true) ||
        title.contains("gift", ignoreCase = true) ||
        body.contains("গিফট বক্স", ignoreCase = true) ||
        body.contains("gift box", ignoreCase = true)
}

private fun AppNotification.isRewardNotification(): Boolean {
    return category.equals("REWARD", ignoreCase = true) ||
        category.equals("BADGE", ignoreCase = true) ||
        title.contains("রিওয়ার্ড", ignoreCase = true) ||
        title.contains("reward", ignoreCase = true)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit,
    onNotificationClick: (AppNotification) -> Unit,
    onOpenGifts: () -> Unit = {},
    onOpenRewards: () -> Unit = {},
    onDeleteNotification: (AppNotification) -> Unit = {},
    onCopyText: (label: String, value: String) -> Unit = { _, _ -> }
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val unreadCount = notifications.count { it.unread }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "NOTIFICATIONS",
                        fontFamily = DisplayFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (unreadCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = BrandRed
                        ) {
                            Text(
                                text = "$unreadCount নতুন",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                TextButton(
                    onClick = {
                        onDismiss()
                        onOpenGifts()
                    },
                    modifier = Modifier.testTag("notif_header_gifts_btn")
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = BrandPink, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Gift", color = BrandPink, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(10.dp))

            if (notifications.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(46.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "কোনো নোটিফিকেশন নেই",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "ম্যাচ রুম আইডি, গিফট বক্স বা রিওয়ার্ড এলে এখানে দেখাবে।",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    itemsIndexed(
                        items = notifications,
                        key = { idx, n -> n.id.ifBlank { "${idx}_${n.title}_${n.body}" } }
                    ) { _, notif ->
                        val isGift = notif.isGiftNotification()
                        val isReward = !isGift && notif.isRewardNotification()
                        val (icon, tint, tagLabel) = when {
                            isGift -> Triple(Icons.Rounded.CardGiftcard, BrandPink, "GIFT")
                            isReward -> Triple(Icons.Rounded.EmojiEvents, BrandGold, "REWARD")
                            notif.category == "ROOM" -> Triple(Icons.Rounded.Key, BrandTeal, "ROOM ID")
                            notif.category == "WALLET" -> Triple(Icons.Rounded.AccountBalanceWallet, BrandGold, "WALLET")
                            notif.category == "SPIN" -> Triple(Icons.Rounded.Casino, BrandViolet, "SPIN")
                            notif.category == "BADGE" -> Triple(Icons.Rounded.WorkspacePremium, BrandViolet, "BADGE")
                            notif.category == "SUPPORT" -> Triple(Icons.Rounded.SupportAgent, BrandBlue, "SUPPORT")
                            notif.category == "PROMO" -> Triple(Icons.Rounded.Campaign, BrandBlue, "UPDATE")
                            else -> Triple(Icons.Rounded.SportsEsports, BrandTeal, "MATCH")
                        }

                        val cardBg = if (notif.unread) {
                            tint.copy(alpha = 0.08f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                        }
                        val cardBorder = if (notif.unread) {
                            tint.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                        }

                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically { it / 4 }
                        ) {
                            Surface(
                                onClick = {
                                    onNotificationClick(notif)
                                    if (isGift) onOpenGifts() else if (isReward) onOpenRewards()
                                },
                                color = cardBg,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(if (notif.unread) 1.5.dp else 1.dp, cardBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("notification_card_${notif.id}")
                            ) {
                                Column(modifier = Modifier.padding(13.dp)) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(tint.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(icon, contentDescription = tagLabel, tint = tint, modifier = Modifier.size(22.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = tint.copy(alpha = 0.16f)
                                                ) {
                                                    Text(
                                                        text = tagLabel,
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = tint,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                if (notif.unread) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(tint)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = notif.title,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(Modifier.height(3.dp))
                                            Text(
                                                text = notif.body,
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                            )
                                            Spacer(Modifier.height(5.dp))
                                            Text(
                                                text = formatTimestamp(notif.createdAt),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteNotification(notif) },
                                            modifier = Modifier.testTag("delete_notification_${notif.id}")
                                        ) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete notification",
                                                tint = BrandRed.copy(alpha = 0.85f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    // Direct CTA for Gift notifications
                                    if (isGift) {
                                        Spacer(Modifier.height(10.dp))
                                        Button(
                                            onClick = {
                                                onNotificationClick(notif)
                                                onOpenGifts()
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color.Transparent,
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(0.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    Brush.linearGradient(listOf(BrandPink, BrandGold))
                                                )
                                                .testTag("notif_open_gift_${notif.id}")
                                        ) {
                                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("গিফট ওপেন করুন (Open Gift)", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                                        }
                                    } else if (isReward) {
                                        Spacer(Modifier.height(10.dp))
                                        Button(
                                            onClick = {
                                                onNotificationClick(notif)
                                                onOpenRewards()
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = BrandViolet,
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("notif_open_reward_${notif.id}")
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("রিওয়ার্ড ক্লেইম করুন (Claim Reward)", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                                        }
                                    }

                                    // Room ID / Password copy buttons
                                    if (notif.roomId.isNotBlank() || notif.roomPassword.isNotBlank()) {
                                        Spacer(Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (notif.roomId.isNotBlank()) {
                                                OutlinedButton(
                                                    onClick = { onCopyText("Room ID", notif.roomId) },
                                                    border = BorderStroke(1.dp, BrandTeal.copy(alpha = 0.6f)),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .testTag("notif_copy_id_${notif.id}")
                                                ) {
                                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp), tint = BrandTeal)
                                                    Spacer(Modifier.width(5.dp))
                                                    Text("ID: ${notif.roomId}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandTeal, maxLines = 1)
                                                }
                                            }
                                            if (notif.roomPassword.isNotBlank()) {
                                                OutlinedButton(
                                                    onClick = { onCopyText("Password", notif.roomPassword) },
                                                    border = BorderStroke(1.dp, Color(0xFFB45309).copy(alpha = 0.6f)),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .testTag("notif_copy_pass_${notif.id}")
                                                ) {
                                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp), tint = Color(0xFFB45309))
                                                    Spacer(Modifier.width(5.dp))
                                                    Text("Pass: ${notif.roomPassword}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309), maxLines = 1)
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
}
