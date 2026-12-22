package com.example.ui.screens

import androidx.activity.compose.BackHandler
import java.util.Locale
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FairPlayReportDoc
import com.example.data.MatchRegistration
import com.example.data.SupportTicketDoc
import com.example.data.UserProfile
import com.example.ui.components.AnimatedBadgeRow
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily

// --- 3. Pro Player Profile & Stats (Dark Esports Card + Circular Gauges inspired by Pic 3) ---
@Composable
fun ProPlayerProfileScreen(
    profile: UserProfile?,
    registrations: List<MatchRegistration>,
    xpPerLevel: Long = 250L,
    levelUpRewardBdt: Long = 10L,
    onCopyMessage: (String) -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenFairPlay: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val clipboard = LocalClipboardManager.current

    val matches = (profile?.totalMatches ?: 0L).coerceAtLeast(registrations.size.toLong())
    val kills = profile?.totalKills ?: 0L
    val wins = profile?.totalWins ?: 0L
    val winRate = if (matches > 0L) ((wins.toFloat() / matches.toFloat()) * 100f).coerceIn(0f, 100f) else 0f
    val kd = if (matches > 0L) kills.toFloat() / matches.toFloat() else 0f
    val bestRank = profile?.bestRank?.ifBlank { "Bronze I" } ?: "Bronze I"
    val playerUid = profile?.ffUid?.ifBlank { profile.userId.take(10).uppercase() } ?: "Not Set"

    val animWinRate by animateFloatAsState(
        targetValue = winRate / 100f,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "win_rate_arc"
    )
    val animKd by animateFloatAsState(
        targetValue = (kd / 6f).coerceIn(0f, 1f),
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "kd_arc"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0D14))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("PRO PLAYER PROFILE", color = Color.White, fontFamily = DisplayFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Identity Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF131823),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(BrandCyan, BrandViolet))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        profile?.ign?.ifBlank { profile.displayName } ?: "Bangla Gamer",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp
                                    )
                                    if (!profile?.badges.isNullOrEmpty()) {
                                        Spacer(Modifier.width(6.dp))
                                        AnimatedBadgeRow(profile?.badges.orEmpty())
                                    }
                                }
                                Text(
                                    "Team: ${profile?.teamName?.ifBlank { "Team Bangla" } ?: "Team Bangla"} • Rank: $bestRank",
                                    color = BrandGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(6.dp))
                                com.example.ui.components.FreeFireLevelBadge(
                                    level = (profile?.level ?: 1L).coerceAtLeast(1L),
                                    xp = profile?.xp ?: 0L,
                                    xpPerLevel = xpPerLevel,
                                    levelUpRewardBdt = levelUpRewardBdt,
                                    showXpHint = true
                                )
                            }
                        }

                        // Copyable Player UID Pill
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1C2333),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("PLAYER UID", color = Color(0xFF94A3B8), fontSize = 9.5.sp, letterSpacing = 0.8.sp)
                                    Text(playerUid, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(playerUid))
                                        onCopyMessage("Player UID কপি করা হয়েছে!")
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy UID", tint = BrandCyan)
                                }
                            }
                        }
                    }
                }
            }

            // Player League Data — Circular Ring Gauges (inspired by 3rd attached screenshot)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF131823),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Player League Data", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            CircularStatGauge(
                                valueText = String.format(Locale.US, "%.1f%%", winRate),
                                subtitleText = "${wins}W / ${(matches - wins).coerceAtLeast(0L)}L",
                                label = "Win Rate",
                                progress = animWinRate,
                                colors = listOf(Color(0xFF38BDF8), BrandBlue, BrandViolet)
                            )
                            CircularStatGauge(
                                valueText = String.format(Locale.US, "%.2f", kd),
                                subtitleText = "$kills Kills",
                                label = "Kill / Match",
                                progress = animKd,
                                colors = listOf(BrandTeal, BrandCyan, BrandGold)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ProDarkStatTile("Matches", "$matches", Color.White, Modifier.weight(1f))
                            ProDarkStatTile("Kills", "$kills", BrandCyan, Modifier.weight(1f))
                            ProDarkStatTile("Best Rank", bestRank, BrandGold, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Achievement Badges & Quick Actions
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onOpenAchievements,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Badges", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onOpenFairPlay,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = BrandRed, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Report", color = BrandRed, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Match Win History
            item {
                Text("ম্যাচ ও জয়ের ইতিহাস (${registrations.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(top = 4.dp))
            }

            if (registrations.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF131823), modifier = Modifier.fillMaxWidth()) {
                        Text("এখনো কোনো ম্যাচ খেলেননি। টুর্নামেন্টে জয়েন করুন!", color = Color(0xFF94A3B8), modifier = Modifier.padding(18.dp), fontSize = 12.5.sp)
                    }
                }
            } else {
                items(registrations, key = { it.id.ifBlank { it.tournamentId } }) { reg ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF131823),
                        modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(14.dp))
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(reg.tournamentTitle, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    "${reg.teamMode} (${reg.playerCount}p) • Slot #${reg.slotNumber} • ${reg.scheduleLabel}",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.5.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = when (reg.status) {
                                    "LIVE" -> BrandTeal.copy(alpha = 0.2f)
                                    "COMPLETED" -> BrandGold.copy(alpha = 0.2f)
                                    else -> BrandBlue.copy(alpha = 0.2f)
                                }
                            ) {
                                Text(
                                    reg.status,
                                    color = when (reg.status) {
                                        "LIVE" -> BrandTeal
                                        "COMPLETED" -> BrandGold
                                        else -> BrandCyan
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
private fun CircularStatGauge(
    valueText: String,
    subtitleText: String,
    label: String,
    progress: Float,
    colors: List<Color>
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(128.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                drawArc(
                    color = Color.White.copy(alpha = 0.10f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 14f, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(colors),
                    startAngle = -90f,
                    sweepAngle = (progress * 360f).coerceAtLeast(8f),
                    useCenter = false,
                    style = Stroke(width = 14f, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(valueText, color = Color.White, fontFamily = DisplayFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Text(subtitleText, color = Color(0xFF94A3B8), fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color(0xFFCBD5E1), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ProDarkStatTile(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF1C2333), modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = tint, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, maxLines = 1)
            Text(label, color = Color(0xFF94A3B8), fontSize = 10.5.sp)
        }
    }
}

// --- 4. Fair Play Report Screen ---
@Composable
fun FairPlayReportScreen(
    reports: List<FairPlayReportDoc>,
    isBusy: Boolean,
    onSubmit: (suspectUid: String, suspectIgn: String, matchTitle: String, category: String, description: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var suspectUid by remember { mutableStateOf("") }
    var suspectIgn by remember { mutableStateOf("") }
    var matchTitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("HACK") }
    var description by remember { mutableStateOf("") }
    val categories = listOf("HACK", "TEAMING", "TOXIC", "BUG_ABUSE")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleSubHeader(title = "Fair Play Report", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = BrandRed)
                            Spacer(Modifier.width(8.dp))
                            Text("সন্দেহজনক প্লেয়ার রিপোর্ট করুন", fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                        }
                        OutlinedTextField(
                            value = suspectUid,
                            onValueChange = { suspectUid = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Suspect Free Fire UID") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(value = suspectIgn, onValueChange = { suspectIgn = it }, label = { Text("Suspect In-Game Name (IGN)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = matchTitle, onValueChange = { matchTitle = it }, label = { Text("Match Name / Time (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            categories.forEach { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                            }
                        }
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("বিস্তারিত ঘটনা লিখুন (প্রমাণ/সময়)") },
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSubmit(suspectUid, suspectIgn, matchTitle, category, description)
                                suspectUid = ""; suspectIgn = ""; matchTitle = ""; description = ""
                            },
                            enabled = !isBusy && (suspectUid.length >= 4 || suspectIgn.length >= 2) && description.trim().length >= 10,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandRed),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_fairplay_button")
                        ) { Text("Submit Report to Admin", fontWeight = FontWeight.Bold) }
                    }
                }
            }

            item { Text("আমার রিপোর্টসমূহ (${reports.size})", fontWeight = FontWeight.Bold, fontSize = 14.5.sp) }
            items(reports, key = { it.id }) { report ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${report.suspectIgn.ifBlank { report.suspectUid }} • ${report.category}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(report.status, color = if (report.status == "RESOLVED") BrandTeal else BrandGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(report.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (report.adminNote.isNotBlank()) {
                            Text("Admin: ${report.adminNote}", fontSize = 11.5.sp, color = BrandBlue, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

// --- 5. Support Ticket Screen ---
@Composable
fun SupportTicketsScreen(
    tickets: List<SupportTicketDoc>,
    isBusy: Boolean,
    onSubmit: (category: String, subject: String, message: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var category by remember { mutableStateOf("PAYMENT") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val categories = listOf("PAYMENT", "MATCH", "PRIZE", "ACCOUNT", "GENERAL")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleSubHeader(title = "Support Tickets", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = BrandBlue)
                            Spacer(Modifier.width(8.dp))
                            Text("অ্যাডমিনের কাছে অভিযোগ/টিকেট পাঠান", fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                        }
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            categories.forEach { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                            }
                        }
                        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject / শিরোনাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("বিস্তারিত অভিযোগ বা সমস্যা লিখুন") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                onSubmit(category, subject, message)
                                subject = ""; message = ""
                            },
                            enabled = !isBusy && subject.trim().length >= 3 && message.trim().length >= 8,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_ticket_button")
                        ) { Text("Create Support Ticket", fontWeight = FontWeight.Bold) }
                    }
                }
            }

            item { Text("আমার টিকেটসমূহ (${tickets.size})", fontWeight = FontWeight.Bold, fontSize = 14.5.sp) }
            items(tickets, key = { it.id }) { ticket ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(ticket.subject, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            Text(ticket.status, color = if (ticket.status == "RESOLVED") BrandTeal else BrandGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(ticket.category, fontSize = 11.sp, color = BrandBlue)
                        Text(ticket.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (ticket.adminReply.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandTeal.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            ) {
                                Text(
                                    "Admin Reply: ${ticket.adminReply}",
                                    fontSize = 12.sp,
                                    color = BrandTeal,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
