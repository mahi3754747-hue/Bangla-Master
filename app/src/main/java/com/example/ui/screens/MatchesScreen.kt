package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCategory
import com.example.data.MatchRegistration
import com.example.data.Tournament
import com.example.data.TournamentCatalog
import com.example.ui.components.TournamentCard
import com.example.ui.components.formatBdt
import com.example.ui.components.primeShimmerSweep
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.SunsetOrange

@Composable
fun MyMatchesScreen(
    registrations: List<MatchRegistration>,
    onTournamentClick: (Tournament) -> Unit,
    onCopyMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val bg = MaterialTheme.colorScheme.background
    val cardColor = MaterialTheme.colorScheme.surface
    val elevatedColor = MaterialTheme.colorScheme.surfaceVariant
    val onCard = MaterialTheme.colorScheme.onSurface
    val onMuted = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "MY MATCHES",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = onCard
            )
        }

        if (registrations.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 90.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No Matches Found",
                    color = onMuted,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(registrations, key = { it.id.ifBlank { it.tournamentId } }) { reg ->
                    val matchedTournament = TournamentCatalog.tournaments.firstOrNull { it.id == reg.tournamentId }
                    val roomReady = reg.roomId.isNotBlank() && reg.roomId != "TBD"
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (roomReady) {
                            Surface(
                                color = EmeraldAction.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, EmeraldAction),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .primeShimmerSweep(
                                        durationMillis = 2400,
                                        pauseFraction = 0.30f,
                                        shimmerAlpha = 0.32f,
                                        tint = EmeraldAction,
                                        cornerRadius = 14.dp
                                    )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "ROOM LIVE • ${reg.tournamentTitle}",
                                            color = EmeraldAction,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = "ID: ${reg.roomId}  •  PASS: ${reg.roomPassword}",
                                            color = onCard,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(reg.roomId))
                                            onCopyMessage("Room ID copied!")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(48.dp).testTag("banner_copy_id_${reg.tournamentId}")
                                    ) {
                                        Text("Copy ID", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                    Button(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(reg.roomPassword))
                                            onCopyMessage("Password copied!")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(48.dp).testTag("banner_copy_pass_${reg.tournamentId}")
                                    ) {
                                        Text("Pass", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1F1300))
                                    }
                                }
                            }
                        }

                        Surface(
                            onClick = { if (matchedTournament != null) onTournamentClick(matchedTournament) },
                            color = cardColor,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = reg.tournamentTitle,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = onCard
                                        )
                                        Text(
                                            text = "${reg.scheduleLabel} • ${reg.mapName} • Slot #${reg.slotNumber} (${reg.teamMode})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = onMuted
                                        )
                                    }
                                    Surface(
                                        color = if (reg.status == "COMPLETED") AmberGold else EmeraldAction,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = if (reg.status == "COMPLETED") "SCORED" else "JOINED",
                                            color = if (reg.status == "COMPLETED") Color(0xFF1F1300) else Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(elevatedColor)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Key, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "ID: ${reg.roomId}",
                                                color = onCard,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = "PASS: ${reg.roomPassword}",
                                                color = AmberGold,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString("ID: ${reg.roomId} | Pass: ${reg.roomPassword}"))
                                            onCopyMessage("Room ID & Password copied!")
                                        },
                                        modifier = Modifier.testTag("copy_room_${reg.tournamentId}")
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Room ID", tint = onCard)
                                    }
                                }
                                if (reg.teammatesSummary.isNotBlank()) {
                                    Text(
                                        text = "Teammates: ${reg.teammatesSummary}",
                                        color = onMuted,
                                        fontSize = 11.5.sp
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("IGN: ${reg.ign}", color = onMuted, fontSize = 12.sp)
                                    Text(
                                        if (reg.freeTicketUsed) "FREE TICKET" else "Entry: ${if (reg.entryFee == 0L) "FREE" else formatBdt(reg.entryFee)}",
                                        color = if (reg.freeTicketUsed) EmeraldAction else SunsetOrange,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (reg.killsAwarded > 0L || reg.prizeAwarded > 0L) {
                                    Text(
                                        text = "Result: Pos #${reg.positionAwarded} • ${reg.killsAwarded} Kills • Won ৳${reg.prizeAwarded}",
                                        color = AmberGold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryMatchesScreen(
    category: GameCategory,
    registrations: List<MatchRegistration>,
    onBack: () -> Unit,
    onTournamentClick: (Tournament) -> Unit
) {
    BackHandler(onBack = onBack)

    val joinedIds = registrations.map { it.tournamentId }.toSet()
    val filtered = TournamentCatalog.tournaments.filter { it.category == category }
    val bg = MaterialTheme.colorScheme.background
    val cardColor = MaterialTheme.colorScheme.surface
    val onCard = MaterialTheme.colorScheme.onSurface
    val onMuted = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
    ) {
        Surface(color = cardColor, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("category_matches_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = onCard)
                }
                Column {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = onCard
                    )
                    Text(
                        text = "${filtered.size} active rooms • ${category.subtitle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberGold
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No Matches Found", color = onMuted, fontSize = 16.sp)
                    }
                }
            } else {
                items(filtered, key = { it.id }) { match ->
                    TournamentCard(
                        tournament = match,
                        isJoined = joinedIds.contains(match.id),
                        onClick = { onTournamentClick(match) }
                    )
                }
            }
        }
    }
}
