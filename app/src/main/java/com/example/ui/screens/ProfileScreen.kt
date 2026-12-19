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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CreamNewBadge
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkShell
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.MagentaPromo
import com.example.ui.theme.SkyBlueBottom
import com.example.ui.theme.SkyBlueTop
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    onAdminPanelClick: () -> Unit,
    onWalletClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onVideoPromoClick: () -> Unit,
    onMyProfileClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onRulesClick: () -> Unit,
    onSignOut: () -> Unit
) {
    var showDeveloperDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkShell),
        contentPadding = PaddingValues(bottom = 98.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Sky-blue gradient header matching Profile screenshot
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(SkyBlueTop, SkyBlueBottom)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f))
                                .border(3.dp, Color.White, CircleShape)
                                .clickable { onMyProfileClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            val photo = profile?.photoUrl.orEmpty()
                            if (photo.isNotBlank()) {
                                AsyncImage(
                                    model = photo,
                                    contentDescription = "Profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "Player avatar",
                                    tint = Color.White,
                                    modifier = Modifier.size(46.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(SunsetOrange)
                                .border(2.dp, Color.White, CircleShape)
                                .clickable { onMyProfileClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = "Edit profile",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = profile?.displayName?.ifBlank { "Player" } ?: "Player",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (!profile?.ign.isNullOrBlank()) {
                        Text(
                            text = "IGN: ${profile?.ign}",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // 3-Column Bengali Stats Row
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProfileStatColumn(
                                value = "${profile?.totalMatches ?: 0L}",
                                label = "ম্যাচ জয়েন করেছেন",
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(34.dp)
                                    .background(Color.White.copy(alpha = 0.35f))
                            )
                            ProfileStatColumn(
                                value = "BDT ${profile?.walletBalance ?: 0L}",
                                label = "ব্যালেন্স",
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(34.dp)
                                    .background(Color.White.copy(alpha = 0.35f))
                            )
                            ProfileStatColumn(
                                value = "BDT ${profile?.totalEarnings ?: 0L}",
                                label = "এখন পর্যন্ত জিতেছেন",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // High-contrast WHITE menu rows on dark cards (fixing screenshot's dark-on-dark bug!)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isAdmin) {
                    ProfileMenuRow(
                        icon = Icons.Filled.AdminPanelSettings,
                        iconTint = AmberGold,
                        title = "Admin Panel",
                        subtitle = "Manage deposits, withdraws, rooms & settings",
                        badgeText = "ADMIN",
                        onClick = onAdminPanelClick,
                        tag = "profile_menu_admin_panel"
                    )
                }
                ProfileMenuRow(
                    icon = Icons.Filled.AccountBalanceWallet,
                    iconTint = DeepIndigo,
                    title = "Wallet",
                    subtitle = "Balance & deposits",
                    onClick = onWalletClick,
                    tag = "profile_menu_wallet"
                )
                ProfileMenuRow(
                    icon = Icons.Filled.Payments,
                    iconTint = EmeraldAction,
                    title = "Withdraw",
                    subtitle = "bKash • Nagad • Rocket",
                    onClick = onWithdrawClick,
                    tag = "profile_menu_withdraw"
                )
                ProfileMenuRow(
                    icon = Icons.Filled.History,
                    iconTint = SkyBlueTop,
                    title = "Transaction History",
                    subtitle = "All payments & match entries",
                    onClick = onHistoryClick,
                    tag = "profile_menu_history"
                )
                ProfileMenuRow(
                    icon = Icons.Filled.Videocam,
                    iconTint = MagentaPromo,
                    title = "Video Promotion Offer",
                    subtitle = "ভিডিও বানিয়ে টাকা আয় করুন",
                    badgeText = "NEW",
                    onClick = onVideoPromoClick,
                    tag = "profile_menu_video_promo"
                )
                ProfileMenuRow(
                    icon = Icons.Filled.Person,
                    iconTint = SunsetOrange,
                    title = "My Profile",
                    subtitle = "Edit username, mobile & FF UID",
                    onClick = onMyProfileClick,
                    tag = "profile_menu_my_profile"
                )
                ProfileMenuRow(
                    icon = Icons.Filled.Gavel,
                    iconTint = AmberGold,
                    title = "All Rules",
                    subtitle = "Tournament fair-play policy",
                    onClick = onRulesClick,
                    tag = "profile_menu_rules"
                )
                ProfileMenuRow(
                    icon = Icons.Filled.EmojiEvents,
                    iconTint = AmberGold,
                    title = "Top Players",
                    subtitle = "Monthly prize leaderboard",
                    onClick = onLeaderboardClick,
                    tag = "profile_menu_top_players"
                )
                ProfileMenuRow(
                    icon = Icons.Filled.Code,
                    iconTint = SkyBlueTop,
                    title = "Developer Profile",
                    subtitle = "Bangla Master v1.0",
                    onClick = { showDeveloperDialog = true },
                    tag = "profile_menu_developer"
                )

                Spacer(Modifier.height(6.dp))

                // Full-width blue Logout pill
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkyBlueBottom,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("profile_logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Logout", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }

    if (showDeveloperDialog) {
        AlertDialog(
            onDismissRequest = { showDeveloperDialog = false },
            containerColor = DarkCard,
            title = { Text("Bangla Master", color = AmberGold, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Bangla Master Esports & Top-Up App v1.0\n\nনিরাপদ কাস্টম টুর্নামেন্ট, রুম আইডি সিস্টেম এবং দ্রুত ডায়মন্ড টপ-আপের জন্য তৈরি।",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showDeveloperDialog = false }) {
                    Text("Close", color = SunsetOrange, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        onClick = onClick,
        color = DarkCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (badgeText != null) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = CreamNewBadge,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = badgeText,
                                color = Color(0xFFB45309),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
}
