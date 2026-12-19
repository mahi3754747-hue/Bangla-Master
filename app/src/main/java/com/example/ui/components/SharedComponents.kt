package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.Tournament
import com.example.ui.AppTab
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkElevated
import com.example.ui.theme.DarkShell
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.StatusLive
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.SupportFabPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

fun formatBdt(amount: Long): String {
    val formatter = NumberFormat.getIntegerInstance(Locale.US)
    return "৳${formatter.format(amount)}"
}

fun formatTimestamp(timestamp: Timestamp?): String {
    if (timestamp == null) return "Just now"
    return SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(timestamp.toDate())
}

@Composable
fun BanglaMasterTopBar(
    walletBalance: Long,
    unreadCount: Int,
    onWalletClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSupportClick: () -> Unit
) {
    Surface(
        color = DarkShell,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.bangla_master_icon_1797635256879),
                contentDescription = "Bangla Master Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, AmberGold, CircleShape)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bangla Master",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "ESPORTS & TOP UP",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp),
                    color = AmberGold
                )
            }
            IconButton(
                onClick = onSupportClick,
                modifier = Modifier.testTag("top_bar_support_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.ChatBubbleOutline,
                    contentDescription = "Support chat",
                    tint = TextPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
            Box(contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier.testTag("top_bar_notifications_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = "Notifications",
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (unreadCount > 0) {
                    val label = if (unreadCount > 9) "9+" else unreadCount.toString()
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(StatusLive)
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(Modifier.width(4.dp))
            Surface(
                onClick = onWalletClick,
                color = DarkElevated,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .height(36.dp)
                    .testTag("top_bar_wallet_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = "Wallet balance",
                        tint = AmberGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = formatBdt(walletBalance),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun BanglaMasterBottomBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
    ) {
        Surface(
            color = CardWhite,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    tab = AppTab.PLAY,
                    selected = selectedTab == AppTab.PLAY,
                    activeTint = Color(0xFF8B7EF8),
                    icon = { active ->
                        Icon(
                            imageVector = if (active) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports,
                            contentDescription = "Play",
                            tint = if (active) Color(0xFF8B7EF8) else Color(0xFF7B81D8),
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    onClick = { onSelectTab(AppTab.PLAY) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    tab = AppTab.MY_MATCHES,
                    selected = selectedTab == AppTab.MY_MATCHES,
                    activeTint = FlameOrange,
                    icon = { active ->
                        Icon(
                            imageVector = if (active) Icons.Filled.FormatListBulleted else Icons.Outlined.FormatListBulleted,
                            contentDescription = "My Matches",
                            tint = FlameOrange,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    onClick = { onSelectTab(AppTab.MY_MATCHES) },
                    modifier = Modifier.weight(1f)
                )
                // Center placeholder slot under the raised Topup button
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .clickable { onSelectTab(AppTab.TOPUP) }
                        .testTag("nav_tab_topup"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = AppTab.TOPUP.label,
                        fontSize = 11.sp,
                        fontWeight = if (selectedTab == AppTab.TOPUP) FontWeight.Bold else FontWeight.Medium,
                        color = if (selectedTab == AppTab.TOPUP) LightTextPrimary else LightTextSecondary,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
                BottomNavItem(
                    tab = AppTab.RESULTS,
                    selected = selectedTab == AppTab.RESULTS,
                    activeTint = EmeraldAction,
                    icon = { _ ->
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ShowChart,
                            contentDescription = "Results",
                            tint = EmeraldAction,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    onClick = { onSelectTab(AppTab.RESULTS) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    tab = AppTab.PROFILE,
                    selected = selectedTab == AppTab.PROFILE,
                    activeTint = DeepIndigo,
                    icon = { active ->
                        Icon(
                            imageVector = if (active) Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = "Profile",
                            tint = Color(0xFF7B81D8),
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    onClick = { onSelectTab(AppTab.PROFILE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Raised circular center Topup button extending above bar edge
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-18).dp)
                .navigationBarsPadding()
                .size(58.dp)
                .shadow(elevation = 8.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(CardWhite)
                .border(
                    width = if (selectedTab == AppTab.TOPUP) 3.dp else 2.dp,
                    color = if (selectedTab == AppTab.TOPUP) SunsetOrange else CardWhite,
                    shape = CircleShape
                )
                .clickable { onSelectTab(AppTab.TOPUP) }
                .testTag("nav_center_topup_logo"),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.bangla_master_icon_1797635256879),
                contentDescription = "Diamond Topup",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: AppTab,
    selected: Boolean,
    activeTint: Color,
    icon: @Composable (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(58.dp)
            .clickable(onClick = onClick)
            .testTag("nav_tab_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (selected) Color(0xFF2B283C) else Color.Transparent)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            icon(selected)
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = tab.label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) LightTextPrimary else LightTextSecondary,
            maxLines = 1
        )
    }
}

@Composable
fun BanglaMasterNavRail(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationRail(containerColor = CardWhite) {
        Spacer(Modifier.height(16.dp))
        AppTab.entries.forEach { tab ->
            val icon = when (tab) {
                AppTab.PLAY -> Icons.Filled.SportsEsports
                AppTab.MY_MATCHES -> Icons.Filled.FormatListBulleted
                AppTab.TOPUP -> Icons.Filled.Storefront
                AppTab.RESULTS -> Icons.AutoMirrored.Filled.ShowChart
                AppTab.PROFILE -> Icons.Filled.Person
            }
            NavigationRailItem(
                selected = selectedTab == tab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(icon, contentDescription = tab.label) },
                label = { Text(tab.label, fontSize = 11.sp) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = CardWhite,
                    selectedTextColor = LightTextPrimary,
                    indicatorColor = Color(0xFF2B283C),
                    unselectedIconColor = LightTextSecondary,
                    unselectedTextColor = LightTextSecondary
                )
            )
        }
    }
}

@Composable
fun SupportFloatingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = SupportFabPurple,
        shadowElevation = 6.dp,
        modifier = modifier
            .size(50.dp)
            .testTag("floating_support_button")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Filled.HeadsetMic,
                contentDescription = "Customer Support",
                tint = Color(0xFFFFE57F),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun BonusAnnouncementDialog(
    title: String = "Bangla Master Notice",
    bodyText: String = "Deposit 299 Tk = 50 Tk Extra Bonus\nDeposit 499 Tk = 100 Tk Extra Bonus\nDeposit 999 Tk = 250 Tk Extra Bonus",
    onDismiss: () -> Unit
) {
    val lines = bodyText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2B2D3A), Color(0xFF1D1F29))
                    )
                )
                .border(1.dp, AmberGold.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                .padding(20.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = AmberGold
                )
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "অফার শুধু আজকের জন্য প্রযোজ্য!",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFFF8A65),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    lines.forEach { line ->
                        BonusLine(line)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "সতর্কতা: একই ব্যক্তি একাধিক আইডি খুললে অথবা ফেক ট্রানজেকশন আইডি সাবমিট করলে অ্যাকাউন্ট স্থায়ীভাবে ব্যান করা হবে।",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SunsetOrange,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(48.dp)
                        .testTag("bonus_popup_okay_button")
                ) {
                    Text(
                        text = "Okay",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun BonusLine(text: String) {
    Surface(
        color = DarkElevated.copy(alpha = 0.85f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "★  $text",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportGuideSheet(
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Learn & Support Center",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            GuideCard(
                title = "কিভাবে টাকা অ্যাড করবেন (Add Money)",
                body = "Wallet -> Add Money -> পরিমাণ নির্বাচন করুন -> bKash/Nagad/Rocket/Upay বেছে নিন -> Send Money করে Transaction ID জমা দিন।"
            )
            GuideCard(
                title = "কিভাবে ম্যাচে জয়েন করবেন (Join Match)",
                body = "Play ট্যাব থেকে BR Match, Clash Squad বা Lone Wolf বেছে নিন, আপনার IGN ও Free Fire UID দিয়ে Slot বুক করুন।"
            )
            GuideCard(
                title = "কিভাবে রুমে জয়েন করবেন (Room ID)",
                body = "ম্যাচ শুরুর ১৫ মিনিট আগে My Matches ট্যাবে Room ID ও Password আনলক হবে। কপি করে Custom Room-এ প্রবেশ করুন।"
            )
            GuideCard(
                title = "২৪/৭ সাপোর্ট",
                body = "যেকোনো পেমেন্ট বা ম্যাচ সমস্যার জন্য আপনার Transaction ID বা Match Name সংরক্ষণ করে সাপোর্ট টিমে যোগাযোগ করুন।"
            )
        }
    }
}

@Composable
private fun GuideCard(title: String, body: String) {
    Surface(
        color = DarkElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(SunsetOrange.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = SunsetOrange,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Spacer(Modifier.height(3.dp))
                Text(body, style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp), color = TextSecondary)
            }
        }
    }
}

@Composable
fun LivePulseBadge(label: String = "LIVE") {
    val infinite = rememberInfiniteTransition(label = "live_pulse")
    val alpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(StatusLive.copy(alpha = 0.18f))
            .border(1.dp, StatusLive.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(StatusLive.copy(alpha = alpha))
        )
        Spacer(Modifier.width(5.dp))
        Text(label, color = Color(0xFFFF8A80), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun TournamentCard(
    tournament: Tournament,
    isJoined: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = (tournament.filledSlots.toFloat() / tournament.totalSlots.toFloat()).coerceIn(0f, 1f)
    Surface(
        onClick = onClick,
        color = DarkCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isJoined) EmeraldAction.copy(alpha = 0.65f) else DarkBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                Image(
                    painter = painterResource(id = tournament.bannerRes),
                    contentDescription = tournament.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.2f), DarkCard)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (tournament.isLive) {
                        LivePulseBadge("ROOM LIVE")
                    } else {
                        Surface(
                            color = DarkShell.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = tournament.category.title.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmberGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (isJoined) {
                        Surface(
                            color = EmeraldAction,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "JOINED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = AmberGold, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${tournament.scheduleLabel} • ${tournament.mapName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MiniStat("PRIZE POOL", formatBdt(tournament.prizePool.toLong()), AmberGold)
                    MiniStat("PER KILL", if (tournament.perKill > 0) formatBdt(tournament.perKill.toLong()) else "Match Win", TextPrimary)
                    MiniStat(
                        "ENTRY FEE",
                        if (tournament.entryFee == 0) "FREE" else formatBdt(tournament.entryFee.toLong()),
                        if (tournament.entryFee == 0) EmeraldAction else FlameOrange
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = SunsetOrange,
                            trackColor = DarkElevated,
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${tournament.filledSlots}/${tournament.totalSlots} slots filled",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        color = if (isJoined) DarkElevated else SunsetOrange,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isJoined) "ROOM ID" else "JOIN",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, valueColor: Color) {
    Column {
        Text(label, fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 14.sp, color = valueColor, fontWeight = FontWeight.Bold)
    }
}
