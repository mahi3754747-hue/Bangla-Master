package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdminConfig
import com.example.data.AdminDirectoryMember
import com.example.data.AdminRoleDoc
import com.example.data.SocialIds
import com.example.data.UserProfile
import com.example.ui.components.GlowingRingAvatar
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily

/**
 * Dedicated "Admins" tab in Admin Panel (STRICTLY separate from owner-only "Admin Mode").
 * Displays ONLY Owner + active delegated admin profiles (never regular players),
 * with Admin HQ Private Group Chat, Group Audio/Video Calls, and 1-on-1 Admin DM/Calls.
 */
@Composable
fun AdminDirectoryAndChatTab(
    currentUid: String,
    users: List<UserProfile>,
    adminRoles: List<AdminRoleDoc>,
    onOpenHqChat: (participantUids: List<String>) -> Unit,
    onStartHqCall: (participantUids: List<String>, callType: String) -> Unit,
    onOpenAdminDm: (AdminDirectoryMember) -> Unit,
    onStartAdminCall: (AdminDirectoryMember, String) -> Unit
) {
    val activeRoleEmails = remember(adminRoles) {
        adminRoles.filter { it.active }.map { AdminConfig.normalizeEmail(it.email) }.toSet()
    }
    val adminMembers = remember(users, activeRoleEmails) {
        users.filter { u ->
            val email = AdminConfig.normalizeEmail(u.email)
            AdminConfig.isOwnerEmail(email) || email in activeRoleEmails
        }.map { u ->
            val email = AdminConfig.normalizeEmail(u.email)
            AdminDirectoryMember(
                userId = u.userId.ifBlank { u.id },
                displayName = u.displayName.ifBlank { u.ign.ifBlank { email.substringBefore("@") } },
                email = email,
                photoUrl = u.photoUrl,
                isOwner = AdminConfig.isOwnerEmail(email),
                online = SocialIds.isRecentlyOnline(u.lastActiveAtMillis),
                profileStatus = u.profileStatus.ifBlank { "Online" }
            )
        }.sortedWith(compareByDescending<AdminDirectoryMember> { it.isOwner }.thenByDescending { it.online })
    }
    val allAdminUids = remember(adminMembers) { adminMembers.map { it.userId }.filter { it.isNotBlank() } }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Admin HQ Group Chat & Call Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E3A8A))))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(BrandGold.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = BrandGold, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Admin HQ Private Room", fontFamily = DisplayFontFamily, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("শুধুমাত্র অ্যাডমিনদের জন্য • ${adminMembers.size} জন অ্যাডমিন", fontSize = 12.sp, color = Color(0xFF93C5FD))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onOpenHqChat(allAdminUids) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.3f).height(48.dp).testTag("admin_hq_chat_btn")
                        ) {
                            Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("HQ Chat", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Button(
                            onClick = { onStartHqCall(allAdminUids, "AUDIO") },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_hq_audio_btn")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = "Admin Group Audio Call", modifier = Modifier.size(18.dp))
                        }
                        Button(
                            onClick = { onStartHqCall(allAdminUids, "VIDEO") },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_hq_video_btn")
                        ) {
                            Icon(Icons.Rounded.Videocam, contentDescription = "Admin Group Video Call", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Active Admins Directory (${adminMembers.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(adminMembers, key = { it.userId }) { member ->
            val isMe = member.userId == currentUid
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (member.isOwner) BrandGold.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable(enabled = !isMe) { onOpenAdminDm(member) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        GlowingRingAvatar(member.displayName.take(2).uppercase().ifBlank { "AD" }, member.photoUrl, size = 46.dp)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(if (member.online) BrandTeal else Color(0xFF94A3B8))
                                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = member.displayName + if (isMe) " (You)" else "",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            )
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = (if (member.isOwner) BrandGold else BrandBlue).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (member.isOwner) "OWNER" else "ADMIN",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (member.isOwner) Color(0xFFB45309) else BrandBlue,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(member.email, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (member.online) "Online • ${member.profileStatus}" else "Offline",
                            fontSize = 11.sp,
                            color = if (member.online) BrandTeal else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!isMe) {
                        IconButton(onClick = { onOpenAdminDm(member) }) {
                            Icon(Icons.Rounded.ChatBubble, contentDescription = "Admin DM", tint = BrandBlue)
                        }
                        IconButton(onClick = { onStartAdminCall(member, "AUDIO") }) {
                            Icon(Icons.Rounded.Call, contentDescription = "Audio Call", tint = BrandTeal)
                        }
                        IconButton(onClick = { onStartAdminCall(member, "VIDEO") }) {
                            Icon(Icons.Rounded.Videocam, contentDescription = "Video Call", tint = BrandViolet)
                        }
                    }
                }
            }
        }
    }
}
