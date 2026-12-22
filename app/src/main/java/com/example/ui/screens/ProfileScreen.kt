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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.UserProfile
import com.example.ui.components.AnimatedBadgeRow
import com.example.ui.components.GlowingRingAvatar
import com.example.ui.theme.AddMoneyBrush
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalBmIsDark
import com.example.ui.theme.LocalBmLanguage
import com.example.ui.theme.WalletCardBrush
import com.example.ui.theme.WithdrawBrush
import com.example.ui.theme.tr

/**
 * Light-first Profile Screen closely matching reference screenshots 1 & 2:
 * Glowing ring avatar, email pill, dark gradient Debit Card Wallet, teal Add Money / pink Withdraw,
 * and clean rounded menu list with Theme & Language toggles + animated badges.
 */
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    referralBonus: Long,
    bottomPadding: PaddingValues,
    onToggleTheme: (Boolean) -> Unit,
    onToggleLanguage: () -> Unit,
    onAdminPanelClick: () -> Unit,
    onWalletClick: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onMyProfileClick: () -> Unit,
    onInviteClick: () -> Unit,
    onVideoPromoClick: () -> Unit,
    onDailySpinClick: () -> Unit,
    onAiHubClick: () -> Unit,
    onTopUpClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onDeveloperClick: () -> Unit,
    onSignOut: () -> Unit,
    onProProfileClick: () -> Unit = {},
    onSquadsClick: () -> Unit = {},
    onSeasonalRankingClick: () -> Unit = {},
    onFairPlayClick: () -> Unit = {},
    onTicketsClick: () -> Unit = {}
) {
    val isDark = LocalBmIsDark.current
    val lang = LocalBmLanguage.current

    val displayName = profile?.displayName?.ifBlank { "Player" } ?: "Player"
    val email = profile?.email ?: ""
    val walletBal = profile?.walletBalance ?: 0L
    val depositBal = profile?.depositBalance ?: 0L
    val winningBal = profile?.winningBalance ?: 0L
    val initials = displayName.split(" ").mapNotNull { it.firstOrNull() }.joinToString("").take(2).ifBlank { "BM" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 92.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Glowing Avatar + Username + Animated Badges + Email Pill
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        GlowingRingAvatar(
                            initials = initials,
                            photoUrl = profile?.photoUrl.orEmpty(),
                            size = 104.dp
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BrandBlue)
                                .border(2.5.dp, Color.White, CircleShape)
                                .clickable(onClick = onMyProfileClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.CameraAlt,
                                contentDescription = "Edit Profile",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = displayName,
                        fontFamily = DisplayFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!profile?.badges.isNullOrEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        AnimatedBadgeRow(badges = profile?.badges.orEmpty(), compact = false)
                    }
                    Spacer(Modifier.height(8.dp))
                    if (email.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Email,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = email,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Dark Gradient Debit Card Wallet matching screenshot 2
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onWalletClick)
                    .testTag("profile_wallet_card")
            ) {
                Column(
                    modifier = Modifier
                        .background(WalletCardBrush)
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFF7DD3FC),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "WALLET",
                                    fontSize = 10.sp,
                                    letterSpacing = 1.6.sp,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                Text(
                                    text = "BANGLA MASTER",
                                    fontFamily = DisplayFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF7DD3FC)
                                )
                            }
                        }
                        Icon(
                            Icons.Rounded.Contactless,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "TOTAL BALANCE",
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Gold EMV Chip
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(26.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFF59E0B))
                                .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(6.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "৳$walletBal",
                            fontFamily = DisplayFontFamily,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WalletSubStatPill(
                            label = "DEPOSIT",
                            value = "৳$depositBal",
                            tint = Color(0xFF38BDF8),
                            icon = Icons.Rounded.AccountBalanceWallet,
                            modifier = Modifier.weight(1f)
                        )
                        WalletSubStatPill(
                            label = "WINNING",
                            value = "৳$winningBal",
                            tint = BrandGold,
                            icon = Icons.Rounded.EmojiEvents,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "CARD HOLDER",
                        fontSize = 9.sp,
                        letterSpacing = 1.2.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Text(
                        text = displayName.uppercase(),
                        fontFamily = DisplayFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }

        // 3. Vibrant Teal "+ Add Money" & Pink-Magenta "− Withdraw" Gradient Action Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(92.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onAddMoneyClick)
                        .testTag("profile_add_money_button")
                ) {
                    Column(
                        modifier = Modifier
                            .background(AddMoneyBrush)
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tr(lang, "Add Money", "অ্যাড মানি"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(92.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onWithdrawClick)
                        .testTag("profile_withdraw_button")
                ) {
                    Column(
                        modifier = Modifier
                            .background(WithdrawBrush)
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = tr(lang, "Withdraw", "উইথড্র"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // 4. Admin Panel Shortcut (Authorized Verified Admin Email ONLY)
        if (isAdmin) {
            item {
                ProfileMenuRow(
                    icon = Icons.Rounded.AdminPanelSettings,
                    iconBg = Color(0xFF0F172A),
                    title = "Admin Panel (Control Center)",
                    subtitle = "Modes, Matches, Spin, Badges, Auto-Deposit & Support",
                    onClick = onAdminPanelClick,
                    testTag = "profile_admin_panel_row"
                )
            }
        }

        // 5. Clean Menu List matching screenshot 1
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.History,
                iconBg = Color(0xFF4F46E5),
                title = tr(lang, "Transaction History", "লেনদেন ইতিহাস"),
                subtitle = tr(lang, "View your wallet credits and debits.", "সব ডিপোজিট, উইথড্র ও বোনাস"),
                onClick = onHistoryClick
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.ManageAccounts,
                iconBg = BrandViolet,
                title = tr(lang, "Edit Profile", "প্রোফাইল এডিট"),
                subtitle = tr(lang, "Keep your account accurate and verified.", "IGN, FF UID ও মোবাইল আপডেট"),
                onClick = onMyProfileClick
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.CardGiftcard,
                iconBg = BrandTeal,
                title = tr(lang, "Invite Friends", "বন্ধুদের ইনভাইট করুন"),
                subtitle = tr(lang, "Earn ৳$referralBonus for each invite.", "প্রতি রেফারে ৳$referralBonus বোনাস"),
                onClick = onInviteClick,
                testTag = "profile_invite_row"
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.MusicNote,
                iconBg = BrandPink,
                title = "ভিডিও বানিয়ে ইনকাম",
                subtitle = "টিকটকে ভিডিও বানিয়ে আয় করুন।",
                onClick = onVideoPromoClick
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.Casino,
                iconBg = Color(0xFF0891B2),
                title = tr(lang, "Daily Free Spin", "ডেইলি ফ্রি স্পিন"),
                subtitle = tr(lang, "Spin daily for instant bonus cash.", "প্রতিদিন স্পিন করে বোনাস জিতুন"),
                onClick = onDailySpinClick
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.AutoAwesome,
                iconBg = BrandBlue,
                title = tr(lang, "6 AI Coaching Assistants", "৬টি AI কোচিং অ্যাসিস্ট্যান্ট"),
                subtitle = tr(lang, "Headshot, Sensitivity, Lag Fix & Scripts.", "হেডশট, ল্যাগ ফিক্স ও স্ক্রিপ্ট AI"),
                onClick = onAiHubClick,
                testTag = "profile_ai_hub_row"
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.Diamond,
                iconBg = Color(0xFF0284C7),
                title = tr(lang, "Diamond Top-Up", "ডায়মন্ড টপ-আপ"),
                subtitle = tr(lang, "Instant Free Fire BD UID top-up.", "কম দামে দ্রুত ডায়মন্ড"),
                onClick = onTopUpClick
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.EmojiEvents,
                iconBg = BrandGold,
                title = tr(lang, "Leaderboard", "লিডারবোর্ড"),
                subtitle = tr(lang, "Animated podium & top players.", "সেরা প্লেয়ারদের র‍্যাংকিং"),
                onClick = onLeaderboardClick
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.WorkspacePremium,
                iconBg = Color(0xFFEA580C),
                title = tr(lang, "Achievements & Badges", "অ্যাচিভমেন্ট ও ব্যাজ"),
                subtitle = tr(lang, "View V-Badge, Pro Badge & milestones.", "V-Badge, Pro Badge ও মাইলস্টোন"),
                onClick = onAchievementsClick
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.Insights,
                iconBg = Color(0xFF0F172A),
                title = tr(lang, "Pro Player Profile & Stats", "প্রো প্লেয়ার প্রোফাইল ও স্ট্যাটস"),
                subtitle = tr(lang, "UID, Matches, Kills, Win Rate & History.", "মোট ম্যাচ, কিল, উইন রেট ও ইতিহাস"),
                onClick = onProProfileClick,
                testTag = "profile_pro_stats_row"
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.Groups,
                iconBg = BrandViolet,
                title = tr(lang, "Team Recruitment (Squad)", "স্কোয়াড তৈরি ও রিক্রুটমেন্ট"),
                subtitle = tr(lang, "Create squad & recruit teammates.", "নিজের স্কোয়াড বানান ও সদস্য নিন"),
                onClick = onSquadsClick,
                testTag = "profile_squads_row"
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.EmojiEvents,
                iconBg = Color(0xFFB45309),
                title = tr(lang, "Seasonal & Team Ranking", "সিজনাল ও টিম র‍্যাঙ্কিং"),
                subtitle = tr(lang, "Top monthly players & squads.", "মাসিক সেরা প্লেয়ার ও স্কোয়াড"),
                onClick = onSeasonalRankingClick,
                testTag = "profile_seasonal_rank_row"
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.Shield,
                iconBg = BrandRed,
                title = tr(lang, "Fair Play Report", "ফেয়ার প্লে রিপোর্ট"),
                subtitle = tr(lang, "Report suspicious players or hackers.", "সন্দেহজনক প্লেয়ার রিপোর্ট করুন"),
                onClick = onFairPlayClick,
                testTag = "profile_fairplay_row"
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.ConfirmationNumber,
                iconBg = BrandTeal,
                title = tr(lang, "Support Tickets", "সাপোর্ট টিকেট"),
                subtitle = tr(lang, "Submit formal complaints to Admin.", "অ্যাডমিনের কাছে অভিযোগ জানান"),
                onClick = onTicketsClick,
                testTag = "profile_tickets_row"
            )
        }
        item {
            // Light / Dark Theme Toggle Row
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0EA5E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(lang, "Theme", "থিম"),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isDark) "Dark Mode Active" else "Switch Light/Dark",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isDark,
                        onCheckedChange = onToggleTheme,
                        colors = SwitchDefaults.colors(checkedTrackColor = BrandBlue),
                        modifier = Modifier.testTag("profile_theme_switch")
                    )
                }
            }
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.Code,
                iconBg = Color(0xFF6366F1),
                title = tr(lang, "App Developer", "অ্যাপ ডেভেলপার"),
                subtitle = tr(lang, "View developer & platform info", "প্ল্যাটফর্ম ও ভার্সন তথ্য"),
                onClick = onDeveloperClick
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.Language,
                iconBg = Color(0xFF0D9488),
                title = tr(lang, "Language", "ভাষা"),
                subtitle = if (lang == AppLanguage.BANGLA) "বাংলা (English-এ পরিবর্তন করুন)" else "English (বাংলায় পরিবর্তন করুন)",
                onClick = onToggleLanguage,
                testTag = "profile_language_row"
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.AutoMirrored.Rounded.Logout,
                iconBg = BrandRed,
                title = tr(lang, "Logout", "লগআউট"),
                subtitle = tr(lang, "Sign out of your account.", "অ্যাকাউন্ট থেকে বের হন"),
                titleColor = BrandRed,
                showChevron = false,
                onClick = onSignOut,
                testTag = "profile_logout_row"
            )
        }
    }
}

@Composable
private fun WalletSubStatPill(
    label: String,
    value: String,
    tint: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                fontSize = 9.sp,
                letterSpacing = 0.8.sp,
                color = Color.White.copy(alpha = 0.68f)
            )
            Text(
                text = value,
                fontFamily = DisplayFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    showChevron: Boolean = true,
    testTag: String? = null
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (showChevron) {
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
