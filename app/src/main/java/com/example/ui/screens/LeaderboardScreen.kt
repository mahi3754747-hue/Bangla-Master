package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PublicLeaderboardDoc
import com.example.data.TournamentCatalog
import com.example.data.UserProfile
import com.example.ui.components.AnimatedBadgeRow
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.DisplayFontFamily

private data class PodiumRow(
    val name: String,
    val earnings: Long,
    val matches: Long,
    val badges: List<String>
)

@Composable
fun LeaderboardScreen(
    profile: UserProfile?,
    publicPlayers: List<PublicLeaderboardDoc>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val combined = remember(publicPlayers, profile) {
        val live = publicPlayers.map {
            PodiumRow(
                name = it.ign.ifBlank { it.displayName },
                earnings = it.totalEarnings,
                matches = it.totalMatches,
                badges = it.badges
            )
        }
        val baseline = TournamentCatalog.leaderboardFor(0).mapIndexed { idx, entry ->
            PodiumRow(
                name = entry.name,
                earnings = entry.winningsBdt.toLong(),
                matches = entry.paidMatches.toLong(),
                badges = when (idx) {
                    0 -> listOf("V_BADGE", "CHAMPION")
                    1 -> listOf("PRO_BADGE")
                    2 -> listOf("TOP_FRAGGER")
                    else -> emptyList()
                }
            )
        }
        (live + baseline)
            .distinctBy { it.name.lowercase() }
            .sortedByDescending { it.earnings }
            .take(15)
    }

    val podiumAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        podiumAnim.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleSubHeader(title = "Top Champions Leaderboard", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (combined.size >= 3) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF0F172A), Color(0xFF1E3A8A))
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "BANGLA MASTER SEASON PODIUM",
                                fontFamily = DisplayFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFDE68A),
                                letterSpacing = 1.5.sp
                            )
                            Spacer(Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // 2nd Place
                                PodiumColumn(
                                    rank = 2,
                                    row = combined[1],
                                    maxBarHeight = 96f * podiumAnim.value,
                                    color = Color(0xFF94A3B8),
                                    modifier = Modifier.weight(1f)
                                )
                                // 1st Place
                                PodiumColumn(
                                    rank = 1,
                                    row = combined[0],
                                    maxBarHeight = 132f * podiumAnim.value,
                                    color = BrandGold,
                                    modifier = Modifier.weight(1f)
                                )
                                // 3rd Place
                                PodiumColumn(
                                    rank = 3,
                                    row = combined[2],
                                    maxBarHeight = 76f * podiumAnim.value,
                                    color = Color(0xFFCD7F32),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            itemsIndexed(combined) { idx, row ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = if (idx == 0) BrandGold else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    when (idx) {
                                        0 -> BrandGold
                                        1 -> Color(0xFF94A3B8)
                                        2 -> Color(0xFFCD7F32)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                fontFamily = DisplayFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (idx < 3) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = row.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (row.badges.isNotEmpty()) {
                                Spacer(Modifier.height(3.dp))
                                AnimatedBadgeRow(badges = row.badges, compact = true)
                            }
                            Text(
                                text = "${row.matches} matches played",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "৳${row.earnings}",
                            fontFamily = DisplayFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandTeal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumColumn(
    rank: Int,
    row: PodiumRow,
    maxBarHeight: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (rank == 1) {
            Icon(
                Icons.Rounded.WorkspacePremium,
                contentDescription = "Champion",
                tint = BrandGold,
                modifier = Modifier.size(28.dp)
            )
        }
        Box(
            modifier = Modifier
                .size(if (rank == 1) 52.dp else 44.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.25f))
                .border(2.5.dp, color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = row.name.take(2).uppercase(),
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                fontSize = if (rank == 1) 18.sp else 15.sp
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = row.name,
            color = Color.White,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "৳${row.earnings}",
            color = color,
            fontFamily = DisplayFontFamily,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(maxBarHeight.dp.coerceAtLeast(16.dp))
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(
                    Brush.verticalGradient(listOf(color, color.copy(alpha = 0.45f)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$rank",
                fontFamily = DisplayFontFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
    }
}
