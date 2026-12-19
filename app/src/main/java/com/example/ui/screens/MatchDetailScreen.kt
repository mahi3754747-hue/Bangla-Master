package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.MatchRegistration
import com.example.data.Tournament
import com.example.data.UserProfile
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.formatBdt
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EsportsCrimson
import com.example.ui.theme.EsportsEmerald
import com.example.ui.theme.EsportsEmeraldDark
import com.example.ui.theme.EsportsGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MatchDetailScreen(
    tournament: Tournament,
    registration: MatchRegistration?,
    profile: UserProfile?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onJoinConfirm: (ign: String, ffUid: String, slotNumber: Int) -> Unit,
    onGoToWallet: () -> Unit,
    onCopyMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableIntStateOf(0) }
    var showJoinDialog by remember { mutableStateOf(false) }
    val tabs = listOf("Overview", "Prize", "Rules", "Room ID")
    val isJoined = registration != null
    val filled = if (isJoined) (tournament.filledSlots + 1).coerceAtMost(tournament.totalSlots) else tournament.filledSlots
    val progress = (filled.toFloat() / tournament.totalSlots.toFloat()).coerceIn(0f, 1f)
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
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
                            listOf(
                                Color.Black.copy(alpha = 0.55f),
                                Color.Black.copy(alpha = 0.25f),
                                BgObsidian
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(BgObsidian.copy(alpha = 0.65f))
                        .testTag("match_detail_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                if (tournament.isLive) {
                    LivePulseBadge("ROOM LIVE")
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = tournament.category.title.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = EsportsEmerald
                )
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = EsportsGold, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = tournament.scheduleLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        TabRow(
            selectedTabIndex = activeTab,
            containerColor = BgObsidian,
            contentColor = EsportsEmerald,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                    color = EsportsEmerald
                )
            }
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == idx) EsportsEmerald else TextMuted
                        )
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                0 -> {
                    item {
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                InfoPairRow("Game", tournament.gameName, "Mode", tournament.matchType)
                                InfoPairRow("Map", tournament.mapName, "Version", tournament.version)
                                InfoPairRow(
                                    "Prize Pool",
                                    formatBdt(tournament.prizePool.toLong()),
                                    "Per Kill",
                                    if (tournament.perKill > 0) formatBdt(tournament.perKill.toLong()) else "Match Win"
                                )
                                InfoPairRow(
                                    "Entry Fee",
                                    if (tournament.entryFee == 0) "FREE" else formatBdt(tournament.entryFee.toLong()),
                                    "Your Balance",
                                    formatBdt(profile?.walletBalance ?: 0L)
                                )
                            }
                        }
                    }
                    item {
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("SLOT STATUS", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                    Text(
                                        "$filled / ${tournament.totalSlots} Joined",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EsportsEmerald
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = EsportsEmerald,
                                    trackColor = SurfaceElevated,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
                1 -> {
                    items(tournament.prizeBreakdown) { (place, reward) ->
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(place, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(reward, style = MaterialTheme.typography.titleLarge, color = EsportsGold)
                            }
                        }
                    }
                }
                2 -> {
                    items(tournament.rules.withIndex().toList()) { (index, rule) ->
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${index + 1}.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EsportsEmerald
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = rule,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
                3 -> {
                    item {
                        if (registration != null) {
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, EsportsEmerald),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EsportsEmerald)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "SLOT #${registration.slotNumber} CONFIRMED (${registration.ign})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = EsportsEmerald
                                        )
                                    }
                                    CredentialCopyRow(
                                        label = "ROOM ID",
                                        value = registration.roomId,
                                        accent = EsportsEmerald,
                                        onCopy = {
                                            clipboard.setText(AnnotatedString(registration.roomId))
                                            onCopyMessage("Room ID copied!")
                                        }
                                    )
                                    CredentialCopyRow(
                                        label = "ROOM PASSWORD",
                                        value = registration.roomPassword,
                                        accent = EsportsGold,
                                        onCopy = {
                                            clipboard.setText(AnnotatedString(registration.roomPassword))
                                            onCopyMessage("Password copied!")
                                        }
                                    )
                                }
                            }
                        } else {
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = EsportsGold, modifier = Modifier.size(44.dp))
                                    Spacer(Modifier.height(10.dp))
                                    Text("Room ID Locked", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Join this match to unlock your assigned Slot number, Room ID & Password.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Sticky CTA Bar
        Surface(
            color = SurfaceCard,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(0.5.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("ENTRY FEE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(
                        text = if (tournament.entryFee == 0) "FREE" else formatBdt(tournament.entryFee.toLong()),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (tournament.entryFee == 0) EsportsEmerald else EsportsGold
                    )
                }
                if (isJoined) {
                    Button(
                        onClick = { activeTab = 3 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurfaceElevated,
                            contentColor = EsportsEmerald
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("VIEW ROOM ID", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Button(
                        onClick = {
                            val balance = profile?.walletBalance ?: 0L
                            if (balance < tournament.entryFee) {
                                onGoToWallet()
                            } else {
                                showJoinDialog = true
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EsportsEmerald,
                            contentColor = EsportsEmeraldDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("detail_join_now_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = EsportsEmeraldDark, strokeWidth = 2.dp)
                        } else {
                            val canAfford = (profile?.walletBalance ?: 0L) >= tournament.entryFee
                            Text(
                                text = if (canAfford) "JOIN MATCH NOW" else "ADD MONEY TO JOIN",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }

    if (showJoinDialog) {
        JoinTournamentDialog(
            tournament = tournament,
            defaultIgn = profile?.ign.orEmpty(),
            defaultUid = profile?.ffUid.orEmpty(),
            onDismiss = { showJoinDialog = false },
            onConfirm = { ign, uid, slot ->
                showJoinDialog = false
                onJoinConfirm(ign, uid, slot)
            }
        )
    }
}

@Composable
private fun InfoPairRow(l1: String, v1: String, l2: String, v2: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceElevated)
                .padding(10.dp)
        ) {
            Text(l1, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(v1, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceElevated)
                .padding(10.dp)
        ) {
            Text(l2, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(v2, style = MaterialTheme.typography.titleMedium, color = EsportsGold)
        }
    }
}

@Composable
private fun CredentialCopyRow(
    label: String,
    value: String,
    accent: Color,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
        }
        IconButton(onClick = onCopy) {
            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $label", tint = TextPrimary)
        }
    }
}

@Composable
private fun JoinTournamentDialog(
    tournament: Tournament,
    defaultIgn: String,
    defaultUid: String,
    onDismiss: () -> Unit,
    onConfirm: (ign: String, ffUid: String, slot: Int) -> Unit
) {
    var ign by remember { mutableStateOf(defaultIgn) }
    var ffUid by remember { mutableStateOf(defaultUid) }
    var selectedSlot by remember { mutableIntStateOf(((tournament.filledSlots + 1).coerceAtMost(tournament.totalSlots)).coerceAtLeast(1)) }
    var validationError by remember { mutableStateOf<String?>(null) }
    val slotOptions = (1..tournament.totalSlots).take(12)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Text("Join ${tournament.category.title}", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${tournament.title} • Entry: ${if (tournament.entryFee == 0) "FREE" else formatBdt(tournament.entryFee.toLong())}",
                    style = MaterialTheme.typography.bodySmall,
                    color = EsportsGold
                )
                OutlinedTextField(
                    value = ign,
                    onValueChange = { ign = it; validationError = null },
                    label = { Text("In-Game Name (IGN)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("join_ign_input")
                )
                OutlinedTextField(
                    value = ffUid,
                    onValueChange = { ffUid = it.filter { ch -> ch.isDigit() }; validationError = null },
                    label = { Text("Free Fire UID") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("join_uid_input")
                )
                Text("Select Slot", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(slotOptions) { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text("#$slot") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EsportsEmerald,
                                selectedLabelColor = EsportsEmeraldDark
                            )
                        )
                    }
                }
                if (validationError != null) {
                    Text(validationError ?: "", color = EsportsCrimson, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        ign.trim().length < 2 -> validationError = "Enter your In-Game Name (min 2 chars)"
                        ffUid.trim().length < 5 -> validationError = "Enter a valid Free Fire UID (min 5 digits)"
                        else -> onConfirm(ign.trim(), ffUid.trim(), selectedSlot)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EsportsEmerald, contentColor = EsportsEmeraldDark),
                modifier = Modifier.testTag("confirm_join_button")
            ) {
                Text("CONFIRM JOIN", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
