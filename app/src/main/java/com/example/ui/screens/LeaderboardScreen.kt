package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgressionUtils
import com.example.data.PublicLeaderboardDoc
import com.example.data.TournamentCatalog
import com.example.data.UserProfile
import com.example.ui.components.ModeImage
import com.example.ui.components.PlayerIdentityLine
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.DisplayFontFamily

private data class PodiumRow(
    val key: String,
    val name: String,
    val earnings: Long,
    val matches: Long,
    val kills: Long,
    val rating: Double,
    val badges: List<String>,
    val equippedTitle: String,
    val photoUrl: String,
    val publicDoc: PublicLeaderboardDoc
)

@Composable
fun LeaderboardScreen(
    profile: UserProfile?,
    publicPlayers: List<PublicLeaderboardDoc>,
    onBack: () -> Unit,
    onPlayerClick: (PublicLeaderboardDoc) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }

    val combined = remember(publicPlayers, profile) {
        val live = publicPlayers.map { doc ->
            val r = if (doc.rating > 100.0) doc.rating
            else PlayerProgressionUtils.computeRating(doc.totalKills, doc.totalWins, doc.totalEarnings, doc.totalMatches)
            PodiumRow(
                key = doc.userId.ifBlank { doc.docId }.ifBlank { doc.displayName },
                name = doc.ign.ifBlank { doc.displayName },
                earnings = doc.totalEarnings,
                matches = doc.totalMatches,
                kills = doc.totalKills,
                rating = r,
                badges = doc.badges,
                equippedTitle = doc.equippedTitle,
                photoUrl = doc.photoUrl,
                publicDoc = doc.copy(rating = r)
            )
        }
        val baseline = TournamentCatalog.leaderboardFor(0).mapIndexed { idx, entry ->
            val b = when (idx) {
                0 -> listOf("PRIME_8", "CHAMPION")
                1 -> listOf("ESPORTS_PRO", "PRO_BADGE")
                2 -> listOf("CREATOR_V3", "TOP_FRAGGER")
                3 -> listOf("MODERATOR")
                4 -> listOf("PRIME_7")
                else -> emptyList()
            }
            val t = when (idx) {
                0 -> "LEADERBOARD_TITLE"
                1 -> "WINNING_TITLE"
                2 -> "KILL_TITLE"
                else -> ""
            }
            val fakeDoc = PublicLeaderboardDoc(
                userId = "top_${entry.name}",
                displayName = entry.name,
                ign = entry.name,
                username = entry.name.lowercase(),
                badges = b,
                equippedTitle = t,
                earnedTitles = if (t.isNotBlank()) listOf(t) else emptyList(),
                totalMatches = entry.paidMatches.toLong(),
                totalEarnings = entry.winningsBdt.toLong(),
                totalKills = (entry.paidMatches * 3).toLong(),
                totalWins = (entry.paidMatches / 4).toLong(),
                level = (12 - idx).coerceAtLeast(1).toLong()
            )
            PodiumRow(
                key = "base_${entry.name}",
                name = entry.name,
                earnings = entry.winningsBdt.toLong(),
                matches = entry.paidMatches.toLong(),
                kills = fakeDoc.totalKills,
                rating = PlayerProgressionUtils.computeRating(fakeDoc.totalKills, fakeDoc.totalWins, fakeDoc.totalEarnings, fakeDoc.totalMatches),
                badges = b,
                equippedTitle = t,
                photoUrl = "",
                publicDoc = fakeDoc
            )
        }
        (live + baseline)
            .distinctBy { it.name.lowercase() }
            .sortedWith(compareByDescending<PodiumRow> { it.earnings }.thenByDescending { it.rating })
            .take(30)
    }

    val filtered = remember(combined, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) combined
        else combined.filter { row ->
            row.name.lowercase().contains(q) ||
                row.publicDoc.username.lowercase().contains(q) ||
                row.publicDoc.userId.lowercase().contains(q)
        }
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

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("ইউজারনেম, নাম বা User ID দিয়ে খুঁজুন...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .testTag("leaderboard_search_input")
        )

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (searchQuery.isBlank() && combined.size >= 3) {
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
                                text = "BANGLA MASTER LIVE PODIUM",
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
                                PodiumColumn(
                                    rank = 2,
                                    row = combined[1],
                                    maxBarHeight = 96f * podiumAnim.value,
                                    color = Color(0xFF94A3B8),
                                    onClick = { onPlayerClick(combined[1].publicDoc) },
                                    modifier = Modifier.weight(1f)
                                )
                                PodiumColumn(
                                    rank = 1,
                                    row = combined[0],
                                    maxBarHeight = 132f * podiumAnim.value,
                                    color = BrandGold,
                                    onClick = { onPlayerClick(combined[0].publicDoc) },
                                    modifier = Modifier.weight(1f)
                                )
                                PodiumColumn(
                                    rank = 3,
                                    row = combined[2],
                                    maxBarHeight = 76f * podiumAnim.value,
                                    color = Color(0xFFCD7F32),
                                    onClick = { onPlayerClick(combined[2].publicDoc) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            itemsIndexed(filtered, key = { _, item -> item.key }) { idx, row ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                        .border(
                            width = 1.dp,
                            color = if (idx == 0) BrandGold else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onPlayerClick(row.publicDoc) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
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
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (idx < 3) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(BrandBlue.copy(alpha = 0.14f))
                                .border(1.5.dp, if (idx < 3) BrandGold else BrandBlue.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (row.photoUrl.isNotBlank()) {
                                ModeImage(
                                    imageData = row.photoUrl,
                                    presetKey = "br",
                                    contentDescription = row.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            } else {
                                Text(
                                    text = row.name.take(2).uppercase(),
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = BrandBlue
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            PlayerIdentityLine(
                                name = row.name,
                                badges = row.badges,
                                equippedTitle = row.equippedTitle,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${row.matches} matches • ${row.kills} kills • ★ ${row.rating.toInt()}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "৳${row.earnings}",
                            fontFamily = DisplayFontFamily,
                            fontSize = 16.sp,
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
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
