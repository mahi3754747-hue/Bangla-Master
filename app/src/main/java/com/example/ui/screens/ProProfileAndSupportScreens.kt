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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import com.example.data.MediaStorageRepository
import kotlinx.coroutines.launch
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

// --- 4. Fair Play Report Screen (Dark Emerald-Obsidian Redesign matching Screenshot 3) ---
@Composable
fun FairPlayReportScreen(
    profile: UserProfile? = null,
    reports: List<FairPlayReportDoc>,
    fairPlayRules: List<com.example.data.AppRuleItem> = com.example.data.RulesConfig.defaultFairPlayRules(),
    isBusy: Boolean,
    onSubmit: (
        suspectUid: String,
        suspectIgn: String,
        matchTitle: String,
        category: String,
        description: String,
        matchFee: String,
        matchTime: String,
        matchDate: String,
        evidenceUrl: String
    ) -> Unit,
    onToast: (String) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val reporterIdLabel = profile?.ign?.ifBlank { profile.displayName }?.ifBlank { profile.userId.take(10) } ?: "PLAYER"
    var matchTitle by remember { mutableStateOf("") }
    var matchFee by remember { mutableStateOf("") }
    var matchTime by remember { mutableStateOf("") }
    var matchDate by remember { mutableStateOf("") }
    var suspectIgn by remember { mutableStateOf("") }
    var suspectUid by remember { mutableStateOf("") }
    val reasons = remember {
        listOf("হ্যাক / চিট ব্যবহার", "অবৈধ টিমিং", "ম্যাচের নিয়ম লঙ্ঘন", "অন্যান্য")
    }
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var description by remember { mutableStateOf("") }
    var evidenceUrl by remember { mutableStateOf("") }
    var evidenceLabel by remember { mutableStateOf("") }
    var isUploadingProof by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }

    val proofPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isUploadingProof = true
                val mime = context.contentResolver.getType(uri).orEmpty()
                val res = if (mime.startsWith("video/")) {
                    MediaStorageRepository.uploadVideo(context, uri, "fairplay_proofs")
                } else {
                    MediaStorageRepository.uploadImage(context, uri, "fairplay_proofs", maxDimension = 960, allowFirestoreFallback = true)
                }
                isUploadingProof = false
                res.onSuccess { url ->
                    evidenceUrl = url
                    evidenceLabel = if (mime.startsWith("video/")) "ভিডিও প্রমাণ যুক্ত হয়েছে ✓" else "স্ক্রিনশট যুক্ত হয়েছে ✓"
                    onToast("প্রমাণ সফলভাবে আপলোড হয়েছে!")
                }.onFailure { err ->
                    onToast(err.message ?: "ফাইল আপলোড করা যায়নি।")
                }
            }
        }
    }

    // Exact dark emerald-obsidian palette matching Screenshot 3
    val rpBg = Color(0xFF07110D)
    val rpCard = Color(0xFF0D1C16)
    val rpFieldBg = Color(0xFF081410)
    val rpBorder = Color(0xFF1D352B)
    val rpEmerald = Color(0xFF22C55E)
    val rpEmeraldDark = Color(0xFF16A34A)
    val rpText = Color(0xFFF1F5F9)
    val rpMuted = Color(0xFF94A3B8)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = rpFieldBg,
        unfocusedContainerColor = rpFieldBg,
        focusedBorderColor = rpEmerald,
        unfocusedBorderColor = rpBorder,
        focusedTextColor = rpText,
        unfocusedTextColor = rpText,
        focusedPlaceholderColor = rpMuted.copy(alpha = 0.7f),
        unfocusedPlaceholderColor = rpMuted.copy(alpha = 0.6f),
        cursorColor = rpEmerald
    )

    val canSubmit = !isBusy && !isUploadingProof &&
        (suspectUid.trim().length >= 4 || suspectIgn.trim().length >= 2) &&
        description.trim().length >= 5

    val triggerSubmit = {
        if (canSubmit) {
            onSubmit(
                suspectUid.trim(),
                suspectIgn.trim(),
                matchTitle.trim(),
                selectedReason,
                description.trim(),
                matchFee.trim(),
                matchTime.trim(),
                matchDate.trim(),
                evidenceUrl
            )
            suspectUid = ""; suspectIgn = ""; matchTitle = ""; matchFee = ""
            matchTime = ""; matchDate = ""; description = ""; evidenceUrl = ""; evidenceLabel = ""
        } else {
            onToast("অভিযুক্ত প্লেয়ারের IGN/UID ও ঘটনার বিবরণ লিখুন (কমপক্ষে ৫ অক্ষর)।")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(rpBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar: Back | REPORT PLAYER | Circular Emerald Check
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("report_player_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = rpText)
            }
            Text(
                text = "REPORT PLAYER",
                color = rpText,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.5.sp,
                letterSpacing = 1.2.sp,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            IconButton(
                onClick = triggerSubmit,
                enabled = canSubmit,
                modifier = Modifier.size(48.dp).testTag("report_player_check_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (canSubmit) rpEmeraldDark else rpBorder),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = "Submit", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // FAIR PLAY Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = rpCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, rpEmerald.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("FAIR PLAY", color = rpEmerald, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
                        Text("হ্যাকার রিপোর্ট করুন", color = rpText, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "আপনার সহযোগিতায় গড়ে উঠুক হ্যাকমুক্ত গেমিং কমিউনিটি।",
                            color = rpMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Admin-editable Fair Play Rules with instant TTS Speaker
            item {
                com.example.ui.components.RulesVoiceCard(
                    title = "ফেয়ার প্লে নিয়মাবলী (Fair Play Rules)",
                    rules = fairPlayRules.ifEmpty { com.example.data.RulesConfig.defaultFairPlayRules() },
                    accentColor = rpEmerald,
                    containerColor = rpCard,
                    textColor = rpText,
                    mutedColor = rpMuted,
                    borderColor = rpBorder,
                    testTagPrefix = "fairplay_rules"
                )
            }

            // Section 1: রিপোর্টকারীর তথ্য
            item {
                ReportSectionHeader("রিপোর্টকারীর তথ্য", rpEmerald, rpText)
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = rpCard,
                    modifier = Modifier.fillMaxWidth().border(1.dp, rpBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("১. আপনার User ID", color = rpMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = rpFieldBg,
                            modifier = Modifier.fillMaxWidth().border(1.dp, rpBorder, RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                text = reporterIdLabel.uppercase(),
                                color = rpText,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                        Text("✓ অ্যাকাউন্ট থেকে স্বয়ংক্রিয়ভাবে যুক্ত হবে।", color = rpEmerald, fontSize = 11.sp)
                    }
                }
            }

            // Section 2: ম্যাচের তথ্য
            item {
                ReportSectionHeader("ম্যাচের তথ্য", rpEmerald, rpText)
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = rpCard,
                    modifier = Modifier.fillMaxWidth().border(1.dp, rpBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("২. ম্যাচের নাম", color = rpMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = matchTitle,
                            onValueChange = { matchTitle = it },
                            placeholder = { Text("ম্যাচের নাম লিখুন") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("৩. কত টাকার ম্যাচ?", color = rpMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = matchFee,
                            onValueChange = { matchFee = it },
                            placeholder = { Text("৳ টাকার পরিমাণ লিখুন") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("৪. ম্যাচের সময়", color = rpMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = matchTime,
                                    onValueChange = { matchTime = it },
                                    placeholder = { Text("00:00 PM") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("৫. ম্যাচের তারিখ", color = rpMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = matchDate,
                                    onValueChange = { matchDate = it },
                                    placeholder = { Text("তারিখ") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // Section 3: অভিযুক্ত প্লেয়ারের তথ্য
            item {
                ReportSectionHeader("অভিযুক্ত প্লেয়ারের তথ্য", rpEmerald, rpText)
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = rpCard,
                    modifier = Modifier.fillMaxWidth().border(1.dp, rpBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("৬. অভিযুক্ত প্লেয়ারের গেম আইডির নাম", color = rpMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = suspectIgn,
                            onValueChange = { suspectIgn = it },
                            placeholder = { Text("গেম আইডির নাম লিখুন") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("৭. অভিযুক্ত প্লেয়ারের Free Fire UID", color = rpMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = suspectUid,
                            onValueChange = { suspectUid = it.filter { ch -> ch.isDigit() } },
                            placeholder = { Text("UID লিখুন (যদি জানা থাকে)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("৮. অভিযোগের কারণ", color = rpMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        reasons.forEach { reason ->
                            val selected = selectedReason == reason
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) rpEmeraldDark.copy(alpha = 0.22f) else rpFieldBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (selected) 1.6.dp else 1.dp,
                                        color = if (selected) rpEmerald else rpBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedReason = reason }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (selected) "$reason  ✓" else reason,
                                        color = if (selected) rpText else rpMuted,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.5.sp
                                    )
                                }
                            }
                        }
                        Text("৯. অভিযোগের বিস্তারিত", color = rpMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = { Text("ঘটনাটি বিস্তারিত লিখুন...") },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Section 4: অভিযোগের প্রমাণ (Dashed Upload Card)
            item {
                ReportSectionHeader("অভিযোগের প্রমাণ", rpEmerald, rpText)
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(rpCard)
                        .clickable {
                            if (!isUploadingProof) {
                                proofPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            }
                        }
                        .padding(4.dp)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = rpBorder,
                            style = Stroke(
                                width = 3f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                            ),
                            cornerRadius = CornerRadius(32f, 32f)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isUploadingProof) {
                            CircularProgressIndicator(color = rpEmerald, modifier = Modifier.size(32.dp), strokeWidth = 2.5.dp)
                            Text("আপলোড হচ্ছে...", color = rpEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = "Upload proof", tint = rpText, modifier = Modifier.size(38.dp))
                            Text(
                                text = if (evidenceLabel.isNotBlank()) evidenceLabel else "ভিডিও অথবা স্ক্রিনশট যুক্ত করুন",
                                color = if (evidenceLabel.isNotBlank()) rpEmerald else rpText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text("MP4 · JPG · PNG · ≤1 GB", color = rpMuted, fontSize = 11.sp)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = rpEmeraldDark.copy(alpha = 0.25f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .border(1.dp, rpEmerald.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (evidenceLabel.isNotBlank()) "✓ CHANGE FILE" else "+ SELECT FILE",
                                        color = rpEmerald,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.5.sp,
                                        letterSpacing = 0.6.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Warning Box
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF2B1212),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF7F1D1D), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                            Text("বিশেষ সতর্কতা", color = Color(0xFFF87171), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Text(
                            "ইচ্ছাকৃতভাবে মিথ্যা রিপোর্ট করবেন না। যথাযথ প্রমাণ যাচাই করে অ্যাডমিন সিদ্ধান্ত গ্রহণ করবেন।",
                            color = Color(0xFFFCA5A5).copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Big Emerald Submit CTA Button
            item {
                Button(
                    onClick = triggerSubmit,
                    enabled = canSubmit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = rpEmeraldDark,
                        contentColor = Color.White,
                        disabledContainerColor = rpEmeraldDark.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("submit_fairplay_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("রিপোর্ট জমা দিন", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        Text("SUBMIT REPORT", fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.8.sp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "🔒 রিপোর্টকারীর পরিচয় গোপন রাখা হবে।",
                    color = rpMuted,
                    fontSize = 11.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Collapsible MY REPORT HISTORY button + list
            item {
                TextButton(
                    onClick = { showHistory = !showHistory },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        text = if (showHistory) "HIDE REPORT HISTORY (${reports.size})" else "MY REPORT HISTORY (${reports.size})",
                        color = rpEmerald,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            if (showHistory) {
                items(reports, key = { it.id }) { report ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = rpCard,
                        modifier = Modifier.fillMaxWidth().border(1.dp, rpBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    "${report.suspectIgn.ifBlank { report.suspectUid }} • ${report.category}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = rpText
                                )
                                Text(
                                    report.status,
                                    color = if (report.status == "RESOLVED") rpEmerald else BrandGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(report.description, fontSize = 12.sp, color = rpMuted)
                            if (report.adminNote.isNotBlank()) {
                                Text("Admin: ${report.adminNote}", fontSize = 11.5.sp, color = rpEmerald, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportSectionHeader(title: String, dotColor: Color, textColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(dotColor))
        Text(title, color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
