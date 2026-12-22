package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PublicLeaderboardDoc
import com.example.data.SquadTeamDoc
import com.example.data.UserProfile
import com.example.ui.components.AnimatedBadgeRow
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- 1. Seasonal Ranking (Players & Team Ranking) ---
@Composable
fun SeasonalRankingScreen(
    profile: UserProfile?,
    publicPlayers: List<PublicLeaderboardDoc>,
    teams: List<SquadTeamDoc>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Players, 1 = Teams
    val seasonLabel = remember { SimpleDateFormat("MMMM yyyy", Locale.US).format(Date()) }

    val sortedPlayers = remember(publicPlayers) {
        publicPlayers.sortedWith(
            compareByDescending<PublicLeaderboardDoc> { it.totalWins }
                .thenByDescending { it.totalKills }
                .thenByDescending { it.totalEarnings }
        )
    }
    val sortedTeams = remember(teams) {
        teams.sortedWith(
            compareByDescending<SquadTeamDoc> { it.seasonPoints }
                .thenByDescending { it.totalWins }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleSubHeader(title = "Seasonal & Team Ranking", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF7B42F6))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(BrandGold.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = BrandGold, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SEASON: $seasonLabel", color = BrandGold, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, letterSpacing = 0.8.sp)
                            Text("সেরা প্লেয়ার ও স্কোয়াড র‍্যাঙ্কিং", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(
                                "আপনার বর্তমান র‍্যাঙ্ক: ${profile?.bestRank ?: "Bronze I"} • সিজন পয়েন্ট: ${profile?.seasonPoints ?: 0}",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Top Players (${sortedPlayers.size})", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f).testTag("season_players_tab")
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        leadingIcon = { Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Team Ranking (${sortedTeams.size})", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f).testTag("season_teams_tab")
                    )
                }
            }

            if (selectedTab == 0) {
                if (sortedPlayers.isEmpty()) {
                    item { EmptyRankingCard("এখনো কোনো সিজনাল প্লেয়ার ডেটা নেই।") }
                } else {
                    itemsIndexed(sortedPlayers, key = { idx, p -> "${p.userId}_$idx" }) { idx, player ->
                        val rank = idx + 1
                        val rankTint = when (rank) {
                            1 -> BrandGold
                            2 -> Color(0xFF94A3B8)
                            3 -> Color(0xFFCD7F32)
                            else -> BrandBlue
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (rank <= 3) 1.5.dp else 1.dp,
                                    color = if (rank <= 3) rankTint.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(rankTint.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("#$rank", fontWeight = FontWeight.ExtraBold, color = rankTint, fontSize = 13.sp)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            player.ign.ifBlank { player.displayName.ifBlank { "Player" } },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (player.badges.isNotEmpty()) {
                                            Spacer(Modifier.width(4.dp))
                                            AnimatedBadgeRow(player.badges)
                                        }
                                    }
                                    Text(
                                        "Matches: ${player.totalMatches} • Kills: ${player.totalKills} • Wins: ${player.totalWins}",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    "৳${player.totalEarnings}",
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = BrandTeal
                                )
                            }
                        }
                    }
                }
            } else {
                if (sortedTeams.isEmpty()) {
                    item { EmptyRankingCard("এখনো কোনো স্কোয়াড তৈরি হয়নি। Team Recruitment থেকে প্রথম স্কোয়াড তৈরি করুন!") }
                } else {
                    itemsIndexed(sortedTeams, key = { idx, t -> "${t.id}_$idx" }) { idx, team ->
                        val rank = idx + 1
                        val rankTint = when (rank) {
                            1 -> BrandGold
                            2 -> Color(0xFF94A3B8)
                            3 -> Color(0xFFCD7F32)
                            else -> BrandViolet
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (rank <= 3) 1.5.dp else 1.dp,
                                    color = if (rank <= 3) rankTint.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(rankTint.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("#$rank", fontWeight = FontWeight.ExtraBold, color = rankTint, fontSize = 13.sp)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("[${team.tag}] ${team.name}", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                    Text(
                                        "Captain: ${team.captainName} • ${team.memberUids.size}/${team.maxMembers} সদস্য • Wins: ${team.totalWins}",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${team.seasonPoints}", fontFamily = DisplayFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = BrandViolet)
                                    Text("PTS", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
private fun EmptyRankingCard(message: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = BrandGold, modifier = Modifier.size(34.dp))
            Spacer(Modifier.height(8.dp))
            Text(message, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// --- 2. Team Recruitment & Squad Management ---
@Composable
fun TeamRecruitmentScreen(
    profile: UserProfile?,
    teams: List<SquadTeamDoc>,
    isBusy: Boolean,
    onCreateTeam: (name: String, tag: String, bio: String) -> Unit,
    onJoinTeam: (SquadTeamDoc) -> Unit,
    onLeaveTeam: (SquadTeamDoc) -> Unit,
    onToggleRecruiting: (String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val myUid = profile?.userId.orEmpty()
    val myTeam = teams.firstOrNull { myUid.isNotBlank() && it.memberUids.contains(myUid) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleSubHeader(title = "Squad & Recruitment", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero / My Squad Card
            item {
                if (myTeam != null) {
                    val isCaptain = myTeam.captainUid == myUid
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF0D9488))),
                                shape = RoundedCornerShape(20.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    Text("MY ACTIVE SQUAD", color = BrandCyan, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
                                    Text("[${myTeam.tag}] ${myTeam.name}", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Surface(shape = RoundedCornerShape(999.dp), color = BrandGold) {
                                    Text(
                                        "${myTeam.memberUids.size}/${myTeam.maxMembers}",
                                        color = Color(0xFF1F1300),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(myTeam.bio, color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp)
                            Text(
                                "Members: ${myTeam.memberNames.joinToString(" • ")}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (isCaptain) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("নতুন সদস্য রিক্রুটিং চালু", color = Color.White, fontSize = 12.5.sp)
                                    Switch(
                                        checked = myTeam.recruiting,
                                        onCheckedChange = { onToggleRecruiting(myTeam.id, it) }
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { onLeaveTeam(myTeam) },
                                enabled = !isBusy,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Logout, contentDescription = null, tint = Color(0xFFFDA4AF), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isCaptain && myTeam.memberUids.size <= 1) "Delete Squad" else "Leave Squad", color = Color(0xFFFDA4AF))
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = BrandViolet, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("নিজের Squad তৈরি করুন", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("সর্বোচ্চ ৪ জন প্লেয়ার নিয়ে টুর্নামেন্টে খেলুন ও নতুন সদস্য খুঁজুন।", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Button(
                                onClick = { showCreateDialog = true },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_squad_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Create New Squad", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Recruiting Squads (${teams.count { it.recruiting }})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            val recruitingTeams = teams.filter { it.id != myTeam?.id }
            if (recruitingTeams.isEmpty()) {
                item { EmptyRankingCard("এখন কোনো রিক্রুটিং স্কোয়াড পাওয়া যায়নি।") }
            } else {
                items(recruitingTeams, key = { it.id }) { team ->
                    val isFull = team.memberUids.size >= team.maxMembers
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("[${team.tag}] ${team.name}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("Captain: ${team.captainName} • ${team.memberUids.size}/${team.maxMembers} সদস্য", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (team.recruiting && !isFull) BrandTeal.copy(alpha = 0.16f) else BrandRed.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        if (isFull) "FULL" else if (team.recruiting) "OPEN" else "CLOSED",
                                        color = if (team.recruiting && !isFull) BrandTeal else BrandRed,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(team.bio, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(
                                onClick = { onJoinTeam(team) },
                                enabled = !isBusy && myTeam == null && team.recruiting && !isFull,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    when {
                                        myTeam != null -> "Already in a Squad"
                                        isFull -> "Squad Full"
                                        !team.recruiting -> "Recruitment Closed"
                                        else -> "Join Squad"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var tag by remember { mutableStateOf("") }
        var bio by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("নতুন Squad তৈরি করুন") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Squad Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tag, onValueChange = { tag = it.take(5).uppercase() }, label = { Text("Tag (e.g. BM)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Squad Bio / Requirements") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateTeam(name, tag, bio)
                        showCreateDialog = false
                    },
                    enabled = name.trim().length >= 2
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}
