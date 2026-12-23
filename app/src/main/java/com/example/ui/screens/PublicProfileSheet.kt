package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgressionUtils
import com.example.data.PublicLeaderboardDoc
import com.example.data.SocialIds
import com.example.ui.components.AnimatedBadgeRow
import com.example.ui.components.FreeFireLevelBadge
import com.example.ui.components.ModeImage
import com.example.ui.components.PlayerIdentityLine
import com.example.ui.components.primeGlowBorder
import com.example.ui.components.primeShimmerSweep
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily
import java.util.Locale

enum class VisitFriendState {
    SELF, NONE, OUTGOING_PENDING, INCOMING_PENDING, FRIEND
}

/**
 * Full-Featured Public Player Profile Visit Sheet (accessible from Profile Search, Leaderboard,
 * Seasonal Ranking, Match Roster, Friends, and Group Chat).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicProfileSheet(
    player: PublicLeaderboardDoc,
    friendState: VisitFriendState = VisitFriendState.NONE,
    xpPerLevel: Long = 250L,
    levelUpRewardBdt: Long = 10L,
    onDismiss: () -> Unit,
    onAddFriend: () -> Unit = {},
    onAcceptFriend: () -> Unit = {},
    onMessage: () -> Unit = {},
    onAudioCall: () -> Unit = {},
    onVideoCall: () -> Unit = {},
    onReport: () -> Unit = {},
    onCopyId: (String) -> Unit = {}
) {
    val computedRating = if (player.rating > 100.0) {
        player.rating
    } else {
        PlayerProgressionUtils.computeRating(
            totalKills = player.totalKills,
            totalWins = player.totalWins,
            totalEarnings = player.totalEarnings,
            totalMatches = player.totalMatches
        )
    }
    val winRate = if (player.totalMatches > 0L) {
        String.format(Locale.US, "%.1f%%", player.totalWins.toDouble() * 100.0 / player.totalMatches.toDouble())
    } else "0.0%"
    val online = SocialIds.isRecentlyOnline(player.lastActiveAtMillis)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0F172A)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Banner + Status + Online Dot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(BrandBlue, BrandViolet)))
                    .primeShimmerSweep(durationMillis = 2900, pauseFraction = 0.38f, shimmerAlpha = 0.28f, cornerRadius = 20.dp)
            ) {
                if (player.bannerUrl.isNotBlank()) {
                    ModeImage(
                        imageData = player.bannerUrl,
                        presetKey = "hero",
                        contentDescription = "Profile banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(132.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = (if (online) BrandTeal else Color(0xFF334155)).copy(alpha = 0.92f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (online) Color(0xFF86EFAC) else Color(0xFF94A3B8))
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = player.profileStatus.ifBlank { if (online) "Online" else "Offline" },
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Avatar + Title/Badges + Name + Level/Rating
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(BrandBlue.copy(alpha = 0.25f))
                        .primeGlowBorder(borderWidth = 2.6.dp, cornerRadius = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (player.photoUrl.isNotBlank()) {
                        ModeImage(
                            imageData = player.photoUrl,
                            presetKey = "br",
                            contentDescription = player.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(72.dp).clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = player.ign.ifBlank { player.displayName }.take(2).uppercase().ifBlank { "BM" },
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    PlayerIdentityLine(
                        name = player.ign.ifBlank { player.displayName.ifBlank { "Player" } },
                        badges = player.badges,
                        equippedTitle = player.equippedTitle,
                        fontSize = 18.sp,
                        textColor = Color.White
                    )
                    if (player.username.isNotBlank()) {
                        Text("@${player.username}", fontSize = 12.sp, color = Color(0xFF7DD3FC))
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FreeFireLevelBadge(
                            level = player.level.coerceAtLeast(1L),
                            xp = 0L,
                            xpPerLevel = xpPerLevel,
                            levelUpRewardBdt = levelUpRewardBdt
                        )
                        Text(
                            text = "Rating ${computedRating.toInt()} • Win $winRate",
                            fontFamily = DisplayFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandGold
                        )
                    }
                }
            }

            if (player.badges.isNotEmpty()) {
                AnimatedBadgeRow(badges = player.badges, compact = false)
            }

            if (player.bio.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF1E293B),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = player.bio,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Stats Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileStatBox("Matches", "${player.totalMatches}", Color(0xFF38BDF8), Modifier.weight(1f))
                ProfileStatBox("Kills", "${player.totalKills}", Color(0xFFF43F5E), Modifier.weight(1f))
                ProfileStatBox("Wins", "${player.totalWins}", BrandGold, Modifier.weight(1f))
                ProfileStatBox("Won", "৳${player.totalEarnings}", BrandTeal, Modifier.weight(1f))
            }

            // Social & Calling Action Buttons (only when visiting another player)
            if (friendState != VisitFriendState.SELF) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (friendState) {
                        VisitFriendState.NONE -> Button(
                            onClick = onAddFriend,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1.2f).height(48.dp).testTag("visit_add_friend_btn")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Add Friend", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                        VisitFriendState.OUTGOING_PENDING -> OutlinedButton(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1.2f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.HourglassTop, contentDescription = null, tint = BrandGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Pending", color = BrandGold, fontSize = 12.5.sp)
                        }
                        VisitFriendState.INCOMING_PENDING -> Button(
                            onClick = onAcceptFriend,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1.2f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Accept", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                        VisitFriendState.FRIEND -> Button(
                            onClick = onMessage,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1.2f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Friends", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                        VisitFriendState.SELF -> Unit
                    }

                    Button(
                        onClick = onMessage,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("visit_message_btn")
                    ) {
                        Icon(Icons.Rounded.ChatBubble, contentDescription = "Message", modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Message", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onAudioCall,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("visit_audio_call_btn")
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = "Audio Call", tint = BrandTeal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Audio", color = Color.White, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onVideoCall,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("visit_video_call_btn")
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = "Video Call", tint = BrandBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Video", color = Color.White, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onReport,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("visit_report_btn")
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = "Fair Play Report", tint = BrandRed, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Report", color = BrandRed, fontSize = 12.sp)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onCopyId(player.userId) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "User ID: ${player.userId}",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8),
                    style = MaterialTheme.typography.bodySmall
                )
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy User ID", tint = Color(0xFF7DD3FC), modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun ProfileStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF1E293B),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontFamily = DisplayFontFamily, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = color, maxLines = 1)
            Text(label, fontSize = 10.5.sp, color = Color(0xFF94A3B8))
        }
    }
}
