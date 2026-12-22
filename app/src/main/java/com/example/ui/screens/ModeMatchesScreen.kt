package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.DefaultPresets
import com.example.data.GameModeDoc
import com.example.data.MatchRegistration
import com.example.data.Tournament
import com.example.data.TournamentDoc
import com.example.data.toLegacyTournament
import com.example.ui.components.AnimatedMatchCountdown
import com.example.ui.components.ModeImage
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily

/**
 * Displays all dynamic Admin-managed matches filtered under a selected Game Mode card.
 */
@Composable
fun ModeMatchesScreen(
    mode: GameModeDoc,
    allTournaments: List<TournamentDoc>,
    registrations: List<MatchRegistration>,
    onTournamentClick: (Tournament) -> Unit,
    onBack: () -> Unit,
    matchAutoDeleteMinutes: Long = 5L
) {
    BackHandler(onBack = onBack)
    val nowMillis = System.currentTimeMillis()
    val filtered = allTournaments.filter { doc ->
        doc.modeId == mode.id &&
            (doc.startAtMillis <= 0L || nowMillis <= doc.startAtMillis + matchAutoDeleteMinutes.coerceAtLeast(1L) * 60_000L)
    }
    val joinedIds = registrations.map { it.tournamentId }.toSet()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleSubHeader(title = mode.title, onBack = onBack)

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = BrandGold, modifier = Modifier.size(42.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("এই মোডে এখনো কোনো ম্যাচ নেই", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "অ্যাডমিন নতুন ম্যাচ যোগ করলে এখানে সাথে সাথে দেখা যাবে।",
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id.ifBlank { it.docId } }) { doc ->
                    val joined = doc.id in joinedIds
                    val pct = if (doc.totalSlots > 0) (doc.filledSlots.toFloat() / doc.totalSlots).coerceIn(0f, 1f) else 0f

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                onTournamentClick(doc.toLegacyTournament(modeImageData = mode.imageUrl, modePresetKey = mode.presetKey))
                            }
                    ) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth().height(136.dp)) {
                                // Always inherit parent Game Mode's uploaded photo (4th screenshot requirement)
                                ModeImage(
                                    imageData = mode.imageUrl,
                                    presetKey = mode.presetKey.ifBlank { doc.presetKey },
                                    contentDescription = doc.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (doc.isLive) BrandTeal else BrandBlue
                                    ) {
                                        Text(
                                            text = if (doc.isLive) "LIVE" else doc.status.ifBlank { "UPCOMING" },
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = BrandViolet
                                    ) {
                                        Text(
                                            text = doc.matchType.ifBlank { "SQUAD" }.uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (joined) {
                                        Surface(shape = RoundedCornerShape(999.dp), color = BrandGold) {
                                            Text(
                                                text = "JOINED",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1A1200),
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = doc.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "${doc.scheduleLabel} • ${doc.mapName} • ${doc.matchType}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    MatchMetric("PRIZE", "৳${doc.prizePool}", BrandGold)
                                    MatchMetric("PER KILL", "৳${doc.perKill}", BrandTeal)
                                    MatchMetric("ENTRY", if (doc.entryFee == 0L) "FREE" else "৳${doc.entryFee}", BrandBlue)
                                }
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { pct },
                                    color = BrandBlue,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp))
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${doc.filledSlots} / ${doc.totalSlots} slots filled",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                AnimatedMatchCountdown(
                                    startAtMillis = doc.startAtMillis,
                                    fallbackSchedule = doc.scheduleLabel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchMetric(label: String, value: String, tint: Color) {
    Column {
        Text(label, fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 0.6.sp)
        Text(value, fontFamily = DisplayFontFamily, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = tint)
    }
}
