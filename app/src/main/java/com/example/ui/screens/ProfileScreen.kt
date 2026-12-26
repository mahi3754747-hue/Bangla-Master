package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.PlayerProgressionUtils
import com.example.data.PublicLeaderboardDoc
import com.example.data.UserProfile
import com.example.ui.components.AnimatedBadgeRow
import com.example.ui.components.FreeFireLevelBadge
import com.example.ui.components.GlowingRingAvatar
import com.example.ui.components.ModeImage
import com.example.ui.components.PlayerIdentityLine
import com.example.ui.components.primeGlowBorder
import com.example.ui.components.primeShimmerSweep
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
import java.util.Locale

private val PLAYER_STATUS_OPTIONS = listOf("Online", "In Match", "Squad Up", "AFK", "Busy")

/**
 * Overhauled v2.1 Main Profile Tab:
 * Banner upload, Profile Photo upload, Player Status chips, inline Bio editor,
 * Animated Title + Badges in front of name, Level/XP bar, Auto-Rating, 4-card Player Stats,
 * and Visit Player / Search ID right on the main tab above Wallet & Menu rows.
 */
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    referralBonus: Long,
    xpPerLevel: Long = 200L,
    levelUpRewardBdt: Long = 10L,
    unopenedGiftCount: Int = 0,
    allPlayers: List<PublicLeaderboardDoc> = emptyList(),
    isUploadingMedia: Boolean = false,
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
    onTicketsClick: () -> Unit = {},
    onGiftsClick: () -> Unit = {},
    onRewardsClick: () -> Unit = {},
    onUploadPhoto: (Uri) -> Unit = {},
    onUploadBanner: (Uri) -> Unit = {},
    onUpdateStatus: (String) -> Unit = {},
    onUpdateBio: (String) -> Unit = {},
    onCopyUserId: (String) -> Unit = {},
    onVisitPlayer: (PublicLeaderboardDoc) -> Unit = {},
    onOpenSkyEditor: () -> Unit = {},
    onOpenAppRules: () -> Unit = {},
    onRotationPlanClick: () -> Unit = {}
) {
    val isDark = LocalBmIsDark.current
    val lang = LocalBmLanguage.current

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onUploadPhoto(uri)
    }
    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onUploadBanner(uri)
    }

    val displayName = profile?.ign?.ifBlank { profile.displayName }?.ifBlank { "Player" } ?: "Player"
    val userId = profile?.userId.orEmpty()
    val username = profile?.username.orEmpty()
    val walletBal = profile?.walletBalance ?: 0L
    val depositBal = profile?.depositBalance ?: 0L
    val winningBal = profile?.winningBalance ?: 0L
    val initials = displayName.split(" ").mapNotNull { it.firstOrNull() }.joinToString("").take(2).ifBlank { "BM" }

    val totalMatches = profile?.totalMatches ?: 0L
    val totalKills = profile?.totalKills ?: 0L
    val totalWins = profile?.totalWins ?: 0L
    val totalEarnings = profile?.totalEarnings ?: 0L
    val winRate = if (totalMatches > 0L) (totalWins.toDouble() * 100.0 / totalMatches.toDouble()) else 0.0
    val winRateText = String.format(Locale.US, "%.1f%%", winRate)
    val level = (profile?.level ?: 1L).coerceAtLeast(1L)
    val xp = profile?.xp ?: 0L
    val safeXpPerLevel = xpPerLevel.coerceAtLeast(50L)
    val xpProgress = ((xp % safeXpPerLevel).toFloat() / safeXpPerLevel.toFloat()).coerceIn(0f, 1f)
    val rating = profile?.rating?.takeIf { it > 100.0 } ?: PlayerProgressionUtils.computeRating(
        totalKills = totalKills,
        totalWins = totalWins,
        totalEarnings = totalEarnings,
        totalMatches = totalMatches
    )

    var editingBio by remember { mutableStateOf(false) }
    var bioDraft by remember(profile?.bio) { mutableStateOf(profile?.bio.orEmpty()) }
    var searchQuery by remember { mutableStateOf("") }
    val matchingPlayers = remember(searchQuery, allPlayers, userId) {
        val q = searchQuery.trim().lowercase(Locale.US).removePrefix("@")
        if (q.length < 2) emptyList()
        else allPlayers.filter { p ->
            p.userId != userId && (
                p.userId.lowercase(Locale.US).contains(q) ||
                    p.username.lowercase(Locale.US).contains(q) ||
                    p.ign.lowercase(Locale.US).contains(q) ||
                    p.displayName.lowercase(Locale.US).contains(q)
                )
        }.take(5)
    }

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
        // 1. Full Profile Hero Card: Banner Upload, Avatar Upload, Title+Badges, Status Chips, Bio, XP/Level & Stats
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isUploadingMedia) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = BrandBlue
                        )
                    }
                    // Banner + Overlapping Avatar
                    Box(modifier = Modifier.fillMaxWidth().height(186.dp)) {
                        val bannerUrl = profile?.bannerUrl.orEmpty()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFF0F172A), BrandBlue, BrandViolet))
                                )
                                .primeShimmerSweep(durationMillis = 3000, pauseFraction = 0.42f, shimmerAlpha = 0.28f)
                                .clickable {
                                    bannerPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("profile_banner_upload")
                        ) {
                            if (bannerUrl.isNotBlank()) {
                                ModeImage(
                                    imageData = bannerUrl,
                                    presetKey = "hero",
                                    contentDescription = "Profile Banner",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                                        )
                                    )
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Black.copy(alpha = 0.58f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.CameraAlt,
                                        contentDescription = "Upload Banner",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = tr(lang, "Banner", "ব্যানার"),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            // Free Fire-style Level Badge positioned top-left on the player banner
                            FreeFireLevelBadge(
                                level = level,
                                xp = xp,
                                xpPerLevel = safeXpPerLevel,
                                levelUpRewardBdt = levelUpRewardBdt,
                                showXpHint = true,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                            )
                        }

                        // Avatar overlapping bottom of banner
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 0.dp),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            GlowingRingAvatar(
                                initials = initials,
                                photoUrl = profile?.photoUrl.orEmpty(),
                                size = 96.dp
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(BrandBlue)
                                    .border(2.5.dp, Color.White, CircleShape)
                                    .clickable {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .testTag("profile_photo_upload"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.CameraAlt,
                                    contentDescription = "Upload Profile Photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PlayerIdentityLine(
                            name = displayName,
                            badges = profile?.badges.orEmpty(),
                            equippedTitle = profile?.equippedTitle.orEmpty(),
                            fontSize = 21.sp,
                            textColor = MaterialTheme.colorScheme.onSurface
                        )
                        if (username.isNotBlank()) {
                            Text(
                                text = "@$username",
                                fontSize = 12.5.sp,
                                color = BrandBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (userId.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onCopyUserId(userId) }
                                    .testTag("profile_copy_uid")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ID: ${userId.take(12)}...",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Icon(
                                        Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy User ID",
                                        tint = BrandBlue,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }

                        val playerBadges = profile?.badges.orEmpty()
                        if (playerBadges.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            AnimatedBadgeRow(badges = playerBadges, compact = false)
                        }

                        // Level / XP / Rating Bar
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FreeFireLevelBadge(
                                        level = level,
                                        xp = xp,
                                        xpPerLevel = safeXpPerLevel,
                                        levelUpRewardBdt = levelUpRewardBdt
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = BrandGold.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "Rating ${rating.toInt()}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB45309),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { xpProgress },
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                                    color = BrandBlue,
                                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                            }
                        }

                        // Live Player Status Selector Chips
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = tr(lang, "Player Status", "প্লেয়ার স্ট্যাটাস"),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val currentStatus = profile?.profileStatus?.ifBlank { "Online" } ?: "Online"
                            PLAYER_STATUS_OPTIONS.forEach { st ->
                                val selected = currentStatus.equals(st, ignoreCase = true)
                                FilterChip(
                                    selected = selected,
                                    onClick = { onUpdateStatus(st) },
                                    label = { Text(st, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold) },
                                    leadingIcon = if (selected) {
                                        {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when (st) {
                                                            "Online" -> BrandTeal
                                                            "In Match" -> BrandGold
                                                            "Squad Up" -> BrandViolet
                                                            "Busy" -> BrandRed
                                                            else -> Color(0xFF94A3B8)
                                                        }
                                                    )
                                            )
                                        }
                                    } else null
                                )
                            }
                        }

                        // Inline Bio Editor
                        Spacer(Modifier.height(6.dp))
                        if (editingBio) {
                            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = bioDraft,
                                    onValueChange = { if (it.length <= 220) bioDraft = it },
                                    label = { Text(tr(lang, "Player Bio", "আপনার বায়ো লিখুন")) },
                                    maxLines = 3,
                                    modifier = Modifier.fillMaxWidth().testTag("profile_bio_input")
                                )
                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    TextButton(onClick = {
                                        editingBio = false
                                        bioDraft = profile?.bio.orEmpty()
                                    }) {
                                        Text(tr(lang, "Cancel", "বাতিল"))
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Button(
                                        onClick = {
                                            onUpdateBio(bioDraft)
                                            editingBio = false
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                        modifier = Modifier.testTag("profile_bio_save")
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(tr(lang, "Save", "সেভ"))
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { editingBio = true }
                                    .testTag("profile_bio_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = profile?.bio?.ifBlank {
                                            tr(lang, "Tap to add your esports bio...", "বায়ো লিখতে এখানে ট্যাপ করুন...")
                                        } ?: tr(lang, "Tap to add your esports bio...", "বায়ো লিখতে এখানে ট্যাপ করুন..."),
                                        fontSize = 12.5.sp,
                                        color = if (profile?.bio.isNullOrBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                                        else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = "Edit Bio",
                                        tint = BrandBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // 4-Card Player Stats Grid directly on Profile tab
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MainProfileStatTile(
                                label = tr(lang, "Matches", "ম্যাচ"),
                                value = "$totalMatches",
                                tint = BrandBlue,
                                modifier = Modifier.weight(1f)
                            )
                            MainProfileStatTile(
                                label = tr(lang, "Kills", "কিল"),
                                value = "$totalKills",
                                tint = BrandRed,
                                modifier = Modifier.weight(1f)
                            )
                            MainProfileStatTile(
                                label = tr(lang, "Win Rate", "উইন রেট"),
                                value = winRateText,
                                tint = BrandGold,
                                modifier = Modifier.weight(1f)
                            )
                            MainProfileStatTile(
                                label = tr(lang, "Won", "আয়"),
                                value = "৳$totalEarnings",
                                tint = BrandTeal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }

        // 2. Visit Player / Search ID directly on Profile tab
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PersonSearch, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tr(lang, "Visit Player Profile", "অন্য প্লেয়ারের আইডি ভিজিট করুন"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(tr(lang, "Search by ID, @username or IGN...", "User ID, @username বা IGN লিখুন..."), fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = BrandBlue) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("profile_search_player_input")
                    )
                    matchingPlayers.forEach { target ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onVisitPlayer(target) }
                                .testTag("profile_visit_result_${target.userId}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GlowingRingAvatar(
                                    initials = target.ign.ifBlank { target.displayName }.take(2).uppercase().ifBlank { "BM" },
                                    photoUrl = target.photoUrl,
                                    size = 42.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    PlayerIdentityLine(
                                        name = target.ign.ifBlank { target.displayName.ifBlank { "Player" } },
                                        badges = target.badges,
                                        equippedTitle = target.equippedTitle,
                                        fontSize = 13.5.sp,
                                        textColor = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = buildString {
                                            if (target.username.isNotBlank()) append("@${target.username} • ")
                                            append("LVL ${target.level.coerceAtLeast(1L)} • ${target.profileStatus.ifBlank { "Online" }}")
                                        },
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = tr(lang, "Visit", "দেখুন"),
                                    color = BrandBlue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (searchQuery.trim().length >= 2 && matchingPlayers.isEmpty()) {
                        Text(
                            text = tr(lang, "No player found.", "কোনো প্লেয়ার পাওয়া যায়নি।"),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. Dark Gradient Debit Card Wallet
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
                        .primeShimmerSweep(durationMillis = 2800, pauseFraction = 0.35f, shimmerAlpha = 0.30f, cornerRadius = 22.dp)
                        .primeGlowBorder(borderWidth = 1.4.dp, cornerRadius = 22.dp)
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
                                Text("WALLET", fontSize = 10.sp, letterSpacing = 1.6.sp, color = Color.White.copy(alpha = 0.72f))
                                Text(
                                    text = "BANGLA MASTER",
                                    fontFamily = DisplayFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF7DD3FC)
                                )
                            }
                        }
                        Icon(Icons.Rounded.Contactless, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("TOTAL BALANCE", fontSize = 10.sp, letterSpacing = 1.2.sp, color = Color.White.copy(alpha = 0.7f))
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        WalletSubStatPill("DEPOSIT", "৳$depositBal", Color(0xFF38BDF8), Icons.Rounded.AccountBalanceWallet, Modifier.weight(1f))
                        WalletSubStatPill("WINNING", "৳$winningBal", BrandGold, Icons.Rounded.EmojiEvents, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("CARD HOLDER", fontSize = 9.sp, letterSpacing = 1.2.sp, color = Color.White.copy(alpha = 0.6f))
                    Text(
                        text = (profile?.displayName ?: displayName).uppercase(),
                        fontFamily = DisplayFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }

        // 4. Add Money / Withdraw Action Tiles
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(88.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onAddMoneyClick)
                        .testTag("profile_add_money_button")
                ) {
                    Column(
                        modifier = Modifier
                            .background(AddMoneyBrush)
                            .primeShimmerSweep(durationMillis = 2600, pauseFraction = 0.38f, shimmerAlpha = 0.36f, cornerRadius = 18.dp)
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White) }
                        Spacer(Modifier.height(5.dp))
                        Text(tr(lang, "Add Money", "অ্যাড মানি"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(88.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onWithdrawClick)
                        .testTag("profile_withdraw_button")
                ) {
                    Column(
                        modifier = Modifier
                            .background(WithdrawBrush)
                            .primeShimmerSweep(durationMillis = 2900, pauseFraction = 0.40f, shimmerAlpha = 0.34f, cornerRadius = 18.dp)
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Rounded.Remove, contentDescription = null, tint = Color.White) }
                        Spacer(Modifier.height(5.dp))
                        Text(tr(lang, "Withdraw", "উইথড্র"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        // 5. Admin Panel Shortcut
        if (isAdmin) {
            item {
                ProfileMenuRow(
                    icon = Icons.Rounded.AdminPanelSettings,
                    iconBg = Color(0xFF0F172A),
                    title = "Open Admin App (Standalone)",
                    subtitle = "Launch dedicated BM Admin control center",
                    onClick = onAdminPanelClick,
                    testTag = "profile_admin_panel_row"
                )
            }
        }

        // 5b. Dedicated Separate Gift & Reward User Panel Options
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.CardGiftcard,
                iconBg = BrandPink,
                title = if (unopenedGiftCount > 0) {
                    tr(lang, "Gift ($unopenedGiftCount New)", "গিফট ($unopenedGiftCount টি নতুন)")
                } else {
                    tr(lang, "Gift", "গিফট")
                },
                subtitle = tr(
                    lang,
                    "Open all Mystery Gift Boxes & Free Match Tickets.",
                    "অ্যাডমিনের পাঠানো সব গিফট বক্স ও ফ্রি টিকেট এখানে জমা হয়"
                ),
                onClick = onGiftsClick,
                testTag = "profile_gifts_row"
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.AutoAwesome,
                iconBg = BrandViolet,
                title = tr(lang, "Reward", "রিওয়ার্ড"),
                subtitle = tr(
                    lang,
                    "Claim XP Missions, Prize Rewards & Level-Up bonuses.",
                    "সব XP মিশন, প্রাইজ রিওয়ার্ড ও লেভেল বোনাস ক্লেইম করুন"
                ),
                onClick = onRewardsClick,
                testTag = "profile_rewards_row"
            )
        }
        item {
            ProfileMenuRow(
                icon = Icons.Rounded.Map,
                iconBg = Color(0xFF0284C7),
                title = tr(lang, "Rotation Mode (Tactical Maps)", "রোটেশন মোড (ট্যাকটিক্যাল ম্যাপ)"),
                subtitle = tr(
                    lang,
                    "Draw rotation lanes, safe zones & markers on 6 FF maps.",
                    "৬টি ফ্রি ফায়ার ম্যাপে রোটেশন প্ল্যান ও জোন আঁকুন"
                ),
                onClick = onRotationPlanClick,
                testTag = "profile_rotation_plan_row"
            )
        }

        // 6. Clean Menu Rows
        item {
            ProfileMenuRow(
                Icons.Rounded.History, Color(0xFF4F46E5),
                tr(lang, "Transaction History", "লেনদেন ইতিহাস"),
                tr(lang, "View your wallet credits and debits.", "সব ডিপোজিট, উইথড্র ও বোনাস"),
                onHistoryClick
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.ManageAccounts, BrandViolet,
                tr(lang, "Edit Account Details", "অ্যাকাউন্ট তথ্য এডিট"),
                tr(lang, "Update IGN, FF UID, Mobile & Title.", "IGN, FF UID, মোবাইল ও টাইটেল আপডেট"),
                onMyProfileClick
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.CardGiftcard, BrandTeal,
                tr(lang, "Invite Friends", "বন্ধুদের ইনভাইট করুন"),
                tr(lang, "Earn ৳$referralBonus for each invite.", "প্রতি রেফারে ৳$referralBonus বোনাস"),
                onInviteClick, testTag = "profile_invite_row"
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.MusicNote, BrandPink,
                "ভিডিও বানিয়ে ইনকাম", "টিকটকে ভিডিও বানিয়ে আয় করুন।", onVideoPromoClick
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.Casino, Color(0xFF0891B2),
                tr(lang, "Daily Free Spin", "ডেইলি ফ্রি স্পিন"),
                tr(lang, "Spin daily for instant bonus cash.", "প্রতিদিন স্পিন করে বোনাস জিতুন"),
                onDailySpinClick
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.AutoAwesome, BrandBlue,
                tr(lang, "6 AI Coaching Assistants", "৬টি AI কোচিং অ্যাসিস্ট্যান্ট"),
                tr(lang, "Headshot, Sensitivity, Lag Fix & Scripts.", "হেডশট, ল্যাগ ফিক্স ও স্ক্রিপ্ট AI"),
                onAiHubClick, testTag = "profile_ai_hub_row"
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.Diamond, Color(0xFF0284C7),
                tr(lang, "Diamond Top-Up", "ডায়মন্ড টপ-আপ"),
                tr(lang, "Instant Free Fire BD UID top-up.", "কম দামে দ্রুত ডায়মন্ড"),
                onTopUpClick
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.EmojiEvents, BrandGold,
                tr(lang, "Leaderboard", "লিডারবোর্ড"),
                tr(lang, "Animated podium & top players.", "সেরা প্লেয়ারদের র‍্যাংকিং"),
                onLeaderboardClick
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.WorkspacePremium, Color(0xFFEA580C),
                tr(lang, "Achievements & Badges", "অ্যাচিভমেন্ট ও ব্যাজ"),
                tr(lang, "View V-Badge, Pro Badge & milestones.", "V-Badge, Pro Badge ও মাইলস্টোন"),
                onAchievementsClick
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.Insights, Color(0xFF0F172A),
                tr(lang, "Match History & Pro Stats", "ম্যাচ ইতিহাস ও বিস্তারিত স্ট্যাটস"),
                tr(lang, "Full kill log, win history & titles.", "বিস্তারিত ম্যাচ ইতিহাস ও টাইটেল"),
                onProProfileClick, testTag = "profile_pro_stats_row"
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.Groups, BrandViolet,
                tr(lang, "Team Recruitment (Squad)", "স্কোয়াড তৈরি ও রিক্রুটমেন্ট"),
                tr(lang, "Create squad & recruit teammates.", "নিজের স্কোয়াড বানান ও সদস্য নিন"),
                onSquadsClick, testTag = "profile_squads_row"
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.EmojiEvents, Color(0xFFB45309),
                tr(lang, "Seasonal & Team Ranking", "সিজনাল ও টিম র‍্যাঙ্কিং"),
                tr(lang, "Top monthly players & squads.", "মাসিক সেরা প্লেয়ার ও স্কোয়াড"),
                onSeasonalRankingClick, testTag = "profile_seasonal_rank_row"
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.Shield, BrandRed,
                tr(lang, "Fair Play Report", "ফেয়ার প্লে রিপোর্ট"),
                tr(lang, "Report suspicious players or hackers.", "সন্দেহজনক প্লেয়ার রিপোর্ট করুন"),
                onFairPlayClick, testTag = "profile_fairplay_row"
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.ConfirmationNumber, BrandTeal,
                tr(lang, "Support Tickets", "সাপোর্ট টিকেট"),
                tr(lang, "Submit formal complaints to Admin.", "অ্যাডমিনের কাছে অভিযোগ জানান"),
                onTicketsClick, testTag = "profile_tickets_row"
            )
        }
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF0EA5E9)),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = Color.White) }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr(lang, "Theme", "থিম"), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (isDark) "Dark Mode Active" else "Switch Light/Dark",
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
                Icons.Rounded.AutoAwesome, Color(0xFF0284C7),
                tr(lang, "Sky & Theme Studio", "স্কাই ও থিম স্টুডিও"),
                tr(lang, "Customize sun/moon, dunes, angle & mood", "দিন/রাত, টিলা, সূর্য/চাঁদের কোণ ও রঙ এডিট করুন"),
                onOpenSkyEditor,
                testTag = "profile_sky_editor_row"
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.Shield, Color(0xFF10B981),
                tr(lang, "App Rules (Voice)", "অ্যাপের নিয়মাবলী (TTS সহ)"),
                tr(lang, "Read or listen to all official rules", "সব অফিশিয়াল নিয়ম পড়ুন বা শুনে নিন"),
                onOpenAppRules,
                testTag = "profile_app_rules_row"
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.Code, Color(0xFF6366F1),
                tr(lang, "App Developer", "অ্যাপ ডেভেলপার"),
                tr(lang, "View developer & platform info", "প্ল্যাটফর্ম ও ভার্সন তথ্য"),
                onDeveloperClick
            )
        }
        item {
            ProfileMenuRow(
                Icons.Rounded.Language, Color(0xFF0D9488),
                tr(lang, "Language", "ভাষা"),
                if (lang == AppLanguage.BANGLA) "বাংলা (English-এ পরিবর্তন করুন)" else "English (বাংলায় পরিবর্তন করুন)",
                onToggleLanguage, testTag = "profile_language_row"
            )
        }
        item {
            ProfileMenuRow(
                Icons.AutoMirrored.Rounded.Logout, BrandRed,
                tr(lang, "Logout", "লগআউট"),
                tr(lang, "Sign out of your account.", "অ্যাকাউন্ট থেকে বের হন"),
                onSignOut, titleColor = BrandRed, showChevron = false, testTag = "profile_logout_row"
            )
        }
    }
}

@Composable
private fun MainProfileStatTile(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = 0.1f),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .primeShimmerSweep(durationMillis = 3400, pauseFraction = 0.55f, shimmerAlpha = 0.22f, tint = tint, cornerRadius = 14.dp)
            .border(1.dp, tint.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = DisplayFontFamily,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tint,
                maxLines = 1
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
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
            modifier = Modifier.size(30.dp).clip(CircleShape).background(tint.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp)) }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, fontSize = 9.sp, letterSpacing = 0.8.sp, color = Color.White.copy(alpha = 0.68f))
            Text(value, fontFamily = DisplayFontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(iconBg),
                contentAlignment = Alignment.Center
            ) { Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = titleColor)
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (showChevron) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
