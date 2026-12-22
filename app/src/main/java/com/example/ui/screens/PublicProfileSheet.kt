package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgressionUtils
import com.example.data.PublicLeaderboardDoc
import com.example.ui.components.AnimatedBadgeRow
import com.example.ui.components.ModeImage
import com.example.ui.components.PlayerIdentityLine
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.DisplayFontFamily

/**
 * Public Player Profile Bottom Sheet — visit any player by tapping them on the Leaderboard,
 * Match Player Roster, or searching their User ID / Username.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicProfileSheet(
    player: PublicLeaderboardDoc,
    onDismiss: () -> Unit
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(BrandBlue, Color(0xFF312E81))))
            ) {
                if (player.bannerUrl.isNotBlank()) {
                    ModeImage(
                        imageData = player.bannerUrl,
                        presetKey = "hero",
                        contentDescription = "Profile banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(112.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BrandTeal.copy(alpha = 0.88f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                ) {
                    Text(
                        text = player.profileStatus.ifBlank { "Online" },
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(BrandBlue.copy(alpha = 0.2f))
                        .border(2.dp, BrandGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (player.photoUrl.isNotBlank()) {
                        ModeImage(
                            imageData = player.photoUrl,
                            presetKey = "br",
                            contentDescription = player.displayName,
                            modifier = Modifier.size(64.dp).clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = player.ign.ifBlank { player.displayName }.take(2).uppercase().ifBlank { "BM" },
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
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
                        Text("@${player.username}", fontSize = 12.sp, color = Color(0xFF94A3B8))
                    }
                    Text(
                        text = "LVL ${player.level.coerceAtLeast(1L)} • Rating ${computedRating.toInt()}",
                        fontFamily = DisplayFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandGold
                    )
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
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileStatBox("Matches", "${player.totalMatches}", Color(0xFF38BDF8), Modifier.weight(1f))
                ProfileStatBox("Kills", "${player.totalKills}", Color(0xFFF43F5E), Modifier.weight(1f))
                ProfileStatBox("Wins", "${player.totalWins}", BrandGold, Modifier.weight(1f))
                ProfileStatBox("Won", "৳${player.totalEarnings}", BrandTeal, Modifier.weight(1f))
            }
            Text(
                text = "User ID: ${player.userId}",
                fontSize = 11.sp,
                color = Color(0xFF64748B),
                style = MaterialTheme.typography.bodySmall
            )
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
            Text(value, fontFamily = DisplayFontFamily, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(label, fontSize = 10.5.sp, color = Color(0xFF94A3B8))
        }
    }
}
