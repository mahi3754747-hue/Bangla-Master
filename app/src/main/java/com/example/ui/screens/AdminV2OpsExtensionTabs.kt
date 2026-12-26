package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppRuleItem
import com.example.data.AppSettings
import com.example.data.MatchRegistration
import com.example.data.MediaStorageRepository
import com.example.data.MissionDoc
import com.example.data.PlayerTitle
import com.example.data.RulesConfig
import com.example.data.SpinSegment
import com.example.data.TournamentDoc
import com.example.data.UserProfile
import com.example.data.WalletTransaction
import com.example.ui.components.ModeImage
import com.example.ui.components.PlayerIdentityLine
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import kotlinx.coroutines.launch

/**
 * Modular Admin Panel v2.0 extension tabs:
 * 1) Banner & Rules Editor (direct Photo Picker upload for top banner + editable App/Match rules)
 * 2) Notify & Rewards (targeted/broadcast notification sender, XP/Prize Missions, Gift Box, Custom Spin, Titles)
 * 3) Roster & Scoring (nested Duo/Squad teammates, serial #, slot #, inline Kill/Pos/Prize/XP scoring + expired cleanup)
 * 4) Withdraw History Search (filter by username/email/method + date)
 */
@Composable
fun AdminBannerAndRulesTab(
    currentSettings: AppSettings,
    currentRules: RulesConfig,
    onSaveSettings: (AppSettings) -> Unit,
    onSaveRules: (RulesConfig) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var bannerUrl by remember(currentSettings.topBannerUrl) { mutableStateOf(currentSettings.topBannerUrl) }
    var bannerLink by remember(currentSettings.topBannerLink) { mutableStateOf(currentSettings.topBannerLink) }
    var uploadingBanner by remember { mutableStateOf(false) }

    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                uploadingBanner = true
                MediaStorageRepository.uploadImage(context, uri, folder = "admin/banners", maxDimension = 1280)
                    .onSuccess { url ->
                        bannerUrl = url
                        onToast("ব্যানার ছবি আপলোড হয়েছে! Save চাপুন।")
                    }
                    .onFailure { err -> onToast(err.message ?: "ব্যানার আপলোড হয়নি") }
                uploadingBanner = false
            }
        }
    }

    val appRulesDraft = remember(currentRules.appRules) {
        mutableStateListOf<AppRuleItem>().apply { addAll(currentRules.appRules.ifEmpty { RulesConfig.defaultAppRules() }) }
    }
    val matchRulesDraft = remember(currentRules.matchRules) {
        mutableStateListOf<AppRuleItem>().apply { addAll(currentRules.matchRules.ifEmpty { RulesConfig.defaultMatchRules() }) }
    }
    val roomRulesDraft = remember(currentRules.roomRules) {
        mutableStateListOf<AppRuleItem>().apply { addAll(currentRules.roomRules.ifEmpty { RulesConfig.defaultRoomRules() }) }
    }
    val fairPlayRulesDraft = remember(currentRules.fairPlayRules) {
        mutableStateListOf<AppRuleItem>().apply { addAll(currentRules.fairPlayRules.ifEmpty { RulesConfig.defaultFairPlayRules() }) }
    }
    val withdrawRulesDraft = remember(currentRules.withdrawRules) {
        mutableStateListOf<AppRuleItem>().apply { addAll(currentRules.withdrawRules.ifEmpty { RulesConfig.defaultWithdrawRules() }) }
    }

    fun saveAllDrafts() {
        onSaveRules(
            currentRules.copy(
                appRules = appRulesDraft.toList(),
                matchRules = matchRulesDraft.toList(),
                roomRules = roomRulesDraft.toList(),
                fairPlayRules = fairPlayRulesDraft.toList(),
                withdrawRules = withdrawRulesDraft.toList()
            )
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("হোম টপ ব্যানার ও লিংক (ডাইরেক্ট ফটো আপলোড)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BrandBlue.copy(alpha = 0.1f))
                            .clickable {
                                bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            .testTag("admin_pick_top_banner"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (bannerUrl.isNotBlank()) {
                            ModeImage(
                                imageData = bannerUrl,
                                presetKey = "br",
                                contentDescription = "Top Banner Preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = BrandBlue)
                                Spacer(Modifier.width(6.dp))
                                Text(if (uploadingBanner) "আপলোড হচ্ছে..." else "ব্যানার ছবি আপলোড করুন", color = BrandBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = bannerLink,
                        onValueChange = { bannerLink = it },
                        label = { Text("ক্লিক করলে যে লিংকে যাবে (https://...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onSaveSettings(currentSettings.copy(topBannerUrl = bannerUrl, topBannerLink = bannerLink.trim()))
                            },
                            enabled = !uploadingBanner,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("ব্যানার সেভ করুন", fontWeight = FontWeight.Bold)
                        }
                        if (bannerUrl.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    bannerUrl = ""
                                    bannerLink = ""
                                    onSaveSettings(currentSettings.copy(topBannerUrl = "", topBannerLink = ""))
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("রিমুভ", color = BrandRed)
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrandTeal.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth().border(1.dp, BrandTeal.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("সব রুলস কন্ট্রোল সেন্টার (v${currentRules.rulesVersion})", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = BrandTeal)
                        Text("যেকোনো রুলস পরিবর্তন করে সেভ করলেই নতুন ভার্সন চালু হবে — সব প্লেয়ারকে আবার অ্যাপ রুলস সাইন করতে বলা হবে এবং স্পিকার ঠিক আপনার লেখাটাই পড়বে।", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { saveAllDrafts() },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                        modifier = Modifier.height(48.dp).testTag("admin_save_all_rules_top")
                    ) {
                        Text("সব সেভ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            RulesListEditorCard(
                header = "১. অ্যাপের নিয়মাবলী (লগইন স্ক্রিন • স্পিকার পড়বে)",
                rules = appRulesDraft,
                onResetDefaults = {
                    appRulesDraft.clear()
                    appRulesDraft.addAll(RulesConfig.defaultAppRules())
                },
                onSave = { saveAllDrafts() }
            )
        }

        item {
            RulesListEditorCard(
                header = "২. ম্যাচের নিয়মাবলী (Match Rules)",
                rules = matchRulesDraft,
                onResetDefaults = {
                    matchRulesDraft.clear()
                    matchRulesDraft.addAll(RulesConfig.defaultMatchRules())
                },
                onSave = { saveAllDrafts() }
            )
        }

        item {
            RulesListEditorCard(
                header = "৩. Room ID ও Password নিয়মাবলী (স্পিকারসহ)",
                rules = roomRulesDraft,
                onResetDefaults = {
                    roomRulesDraft.clear()
                    roomRulesDraft.addAll(RulesConfig.defaultRoomRules())
                },
                onSave = { saveAllDrafts() }
            )
        }

        item {
            RulesListEditorCard(
                header = "৪. ফেয়ার প্লে নিয়মাবলী (Fair Play)",
                rules = fairPlayRulesDraft,
                onResetDefaults = {
                    fairPlayRulesDraft.clear()
                    fairPlayRulesDraft.addAll(RulesConfig.defaultFairPlayRules())
                },
                onSave = { saveAllDrafts() }
            )
        }

        item {
            RulesListEditorCard(
                header = "৫. উইথড্র ও পেমেন্ট নিয়মাবলী (Withdraw Rules)",
                rules = withdrawRulesDraft,
                onResetDefaults = {
                    withdrawRulesDraft.clear()
                    withdrawRulesDraft.addAll(RulesConfig.defaultWithdrawRules())
                },
                onSave = { saveAllDrafts() }
            )
        }
    }
}

@Composable
private fun RulesListEditorCard(
    header: String,
    rules: MutableList<AppRuleItem>,
    onResetDefaults: () -> Unit,
    onSave: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Gavel, contentDescription = null, tint = BrandTeal)
                    Spacer(Modifier.width(6.dp))
                    Text(header, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                com.example.ui.components.RulesSpeakerButton(
                    rules = rules.toList(),
                    accentColor = BrandTeal,
                    testTag = "admin_preview_rules_speaker"
                )
                TextButton(onClick = onResetDefaults) {
                    Text("ডিফল্ট", fontSize = 12.sp, color = BrandBlue)
                }
            }
            rules.forEachIndexed { idx, item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = item.title,
                            onValueChange = { rules[idx] = item.copy(title = it) },
                            label = { Text("নিয়ম #${idx + 1} শিরোনাম") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { rules.removeAt(idx) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove rule", tint = BrandRed)
                        }
                    }
                    OutlinedTextField(
                        value = item.body,
                        onValueChange = { rules[idx] = item.copy(body = it) },
                        label = { Text("বিস্তারিত") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { rules.add(AppRuleItem("নতুন নিয়ম", "")) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("+ নিয়ম যোগ")
                }
                Button(
                    onClick = onSave,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Save Rules", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AdminNotifyAndRewardsTab(
    users: List<UserProfile>,
    tournaments: List<TournamentDoc>,
    missions: List<MissionDoc>,
    onSendNotification: (targets: List<UserProfile>, title: String, body: String, category: String) -> Unit,
    onSaveMission: (MissionDoc) -> Unit,
    onDeleteMission: (String) -> Unit,
    onGrantGiftBox: (uid: String, title: String, type: String, amount: Long, matchId: String, matchTitle: String, titleId: String) -> Unit,
    onCreateCustomSpin: (title: String, targetUid: String, segments: List<SpinSegment>) -> Unit,
    onGrantTitles: (UserProfile, List<String>) -> Unit
) {
    // Notification Set state
    var targetSearch by remember { mutableStateOf("") }
    var selectedTargetUid by remember { mutableStateOf("ALL") }
    var notifTitle by remember { mutableStateOf("") }
    var notifBody by remember { mutableStateOf("") }

    // Mission Builder state
    var mTitle by remember { mutableStateOf("") }
    var mDesc by remember { mutableStateOf("") }
    var mType by remember { mutableStateOf("XP") }
    var mXp by remember { mutableStateOf("100") }
    var mBdt by remember { mutableStateOf("0") }
    var mMatches by remember { mutableStateOf("1") }
    var mKills by remember { mutableStateOf("2") }
    var mTargetLevel by remember { mutableStateOf("0") }
    var mTargetXp by remember { mutableStateOf("0") }

    // Gift Box state
    var giftType by remember { mutableStateOf("CASH") }
    var giftTitle by remember { mutableStateOf("Mystery Gift Box") }
    var giftAmount by remember { mutableStateOf("50") }
    var giftTitleId by remember { mutableStateOf(PlayerTitle.WINNING_TITLE.id) }
    var giftMatchId by remember { mutableStateOf(tournaments.firstOrNull()?.id.orEmpty()) }

    val matchingUsers = remember(users, targetSearch) {
        val q = targetSearch.trim().lowercase()
        if (q.isBlank()) users.take(6)
        else users.filter {
            it.displayName.lowercase().contains(q) ||
                it.username.lowercase().contains(q) ||
                it.userId.lowercase().contains(q) ||
                it.email.lowercase().contains(q)
        }.take(6)
    }

    val chosenUser = users.firstOrNull { (it.userId.ifBlank { it.id }) == selectedTargetUid }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Targeted / Broadcast Notification Sender ("Notification Set")
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = BrandBlue)
                        Spacer(Modifier.width(6.dp))
                        Text("Notification Set (নির্দিষ্ট বা সব প্লেয়ার)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    OutlinedTextField(
                        value = targetSearch,
                        onValueChange = { targetSearch = it },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        placeholder = { Text("প্লেয়ার সার্চ করুন (নাম / @username / ID)...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedTargetUid == "ALL",
                            onClick = { selectedTargetUid = "ALL" },
                            label = { Text("সবাই (${users.size})") }
                        )
                        matchingUsers.forEach { u ->
                            val uid = u.userId.ifBlank { u.id }
                            FilterChip(
                                selected = selectedTargetUid == uid,
                                onClick = { selectedTargetUid = uid },
                                label = { Text(u.ign.ifBlank { u.displayName }.take(14)) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = notifTitle,
                        onValueChange = { notifTitle = it },
                        label = { Text("নোটিফিকেশন শিরোনাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notifBody,
                        onValueChange = { notifBody = it },
                        label = { Text("মেসেজ") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val targets = if (selectedTargetUid == "ALL") users else listOfNotNull(chosenUser)
                            onSendNotification(targets, notifTitle, notifBody, "PROMO")
                            notifTitle = ""
                            notifBody = ""
                        },
                        enabled = notifTitle.isNotBlank() && notifBody.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(if (selectedTargetUid == "ALL") "সবাইকে পাঠান" else "সিলেক্টেড প্লেয়ারকে পাঠান", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Gift Box, Free Ticket & Title Sender (uses selected player above)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = BrandGold)
                        Spacer(Modifier.width(6.dp))
                        Text("Gift Box / Free Match Ticket / Title", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Text(
                        text = if (chosenUser != null) "টার্গেট: ${chosenUser.displayName} (@${chosenUser.username})" else "উপরে থেকে একজন নির্দিষ্ট প্লেয়ার সিলেক্ট করুন",
                        fontSize = 12.sp,
                        color = if (chosenUser != null) BrandTeal else BrandRed
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CASH" to "টাকা", "FREE_TICKET" to "Free Ticket", "TITLE" to "Title").forEach { (k, label) ->
                            FilterChip(selected = giftType == k, onClick = { giftType = k }, label = { Text(label) })
                        }
                    }
                    OutlinedTextField(
                        value = giftTitle,
                        onValueChange = { giftTitle = it },
                        label = { Text("গিফট বক্স শিরোনাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    when (giftType) {
                        "CASH" -> OutlinedTextField(
                            value = giftAmount,
                            onValueChange = { giftAmount = it.filter(Char::isDigit) },
                            label = { Text("বোনাস টাকা (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        "FREE_TICKET" -> Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            tournaments.take(8).forEach { t ->
                                FilterChip(
                                    selected = giftMatchId == t.id,
                                    onClick = { giftMatchId = t.id },
                                    label = { Text(t.title.take(18)) }
                                )
                            }
                        }
                        "TITLE" -> Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PlayerTitle.entries.forEach { pt ->
                                FilterChip(
                                    selected = giftTitleId == pt.id,
                                    onClick = { giftTitleId = pt.id },
                                    label = { Text(pt.label) }
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val u = chosenUser ?: return@Button
                                val matchDoc = tournaments.firstOrNull { it.id == giftMatchId }
                                onGrantGiftBox(
                                    u.userId.ifBlank { u.id },
                                    giftTitle,
                                    giftType,
                                    giftAmount.toLongOrNull() ?: 0L,
                                    matchDoc?.id.orEmpty(),
                                    matchDoc?.title.orEmpty(),
                                    giftTitleId
                                )
                            },
                            enabled = chosenUser != null,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGold, contentColor = Color(0xFF1F1300)),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("গিফট পাঠান", fontWeight = FontWeight.Bold)
                        }
                        if (chosenUser != null && giftType == "TITLE") {
                            OutlinedButton(
                                onClick = {
                                    val updated = (chosenUser.earnedTitles + giftTitleId).distinct()
                                    onGrantTitles(chosenUser, updated)
                                },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("সরাসরি Title দিন")
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val targetId = if (selectedTargetUid == "ALL") "ALL" else selectedTargetUid
                            onCreateCustomSpin(
                                "Admin Bonus Spin",
                                targetId,
                                listOf(
                                    SpinSegment("৳10", 10L, 0L, 30L),
                                    SpinSegment("৳25", 25L, 1L, 25L),
                                    SpinSegment("৳50", 50L, 2L, 15L),
                                    SpinSegment("Free Ticket", 0L, 3L, 15L, rewardType = "FREE_TICKET", targetMatchId = giftMatchId),
                                    SpinSegment("৳100", 100L, 4L, 10L),
                                    SpinSegment("Retry", 0L, 5L, 5L)
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("কাস্টম স্পিন পাঠান (${if (selectedTargetUid == "ALL") "ALL" else "Selected"})")
                    }
                }
            }
        }

        // 3. Separate XP vs Prize Mission Builder
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("নতুন মিশন তৈরি করুন (XP / Prize)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = mType == "XP", onClick = { mType = "XP" }, label = { Text("XP Mission") })
                        FilterChip(selected = mType == "PRIZE", onClick = { mType = "PRIZE" }, label = { Text("Prize Mission") })
                    }
                    OutlinedTextField(value = mTitle, onValueChange = { mTitle = it }, label = { Text("মিশন শিরোনাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mDesc, onValueChange = { mDesc = it }, label = { Text("বিবরণ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = mMatches, onValueChange = { mMatches = it.filter(Char::isDigit) }, label = { Text("ম্যাচ") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = mKills, onValueChange = { mKills = it.filter(Char::isDigit) }, label = { Text("কিল") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = mTargetLevel, onValueChange = { mTargetLevel = it.filter(Char::isDigit) }, label = { Text("লেভেল") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = mTargetXp, onValueChange = { mTargetXp = it.filter(Char::isDigit) }, label = { Text("লক্ষ্য XP") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = mXp, onValueChange = { mXp = it.filter(Char::isDigit) }, label = { Text("রিওয়ার্ড XP") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = mBdt, onValueChange = { mBdt = it.filter(Char::isDigit) }, label = { Text("রিওয়ার্ড ৳") }, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            onSaveMission(
                                MissionDoc(
                                    title = mTitle,
                                    description = mDesc,
                                    missionType = mType,
                                    rewardXp = mXp.toLongOrNull() ?: 50L,
                                    rewardBdt = mBdt.toLongOrNull() ?: 0L,
                                    targetMatches = mMatches.toLongOrNull() ?: 0L,
                                    targetKills = mKills.toLongOrNull() ?: 0L,
                                    targetLevel = mTargetLevel.toLongOrNull() ?: 0L,
                                    targetXp = mTargetXp.toLongOrNull() ?: 0L
                                )
                            )
                            mTitle = ""
                            mDesc = ""
                        },
                        enabled = mTitle.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("মিশন যোগ করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(missions, key = { it.id.ifBlank { it.title } }) { m ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("[${m.missionType}] ${m.title}", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        val reqParts = buildList {
                            if (m.targetMatches > 0) add("${m.targetMatches} ম্যাচ")
                            if (m.targetKills > 0) add("${m.targetKills} কিল")
                            if (m.targetLevel > 0) add("LVL ${m.targetLevel}")
                            if (m.targetXp > 0) add("${m.targetXp} XP")
                        }.ifEmpty { listOf("ফ্রি ক্লেইম") }.joinToString(", ")
                        Text("$reqParts → +${m.rewardXp} XP, ৳${m.rewardBdt}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteMission(m.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete mission", tint = BrandRed)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminRosterAndScoringTab(
    tournaments: List<TournamentDoc>,
    registrations: List<MatchRegistration>,
    settings: AppSettings,
    onScoreRegistration: (MatchRegistration, Long, Long, Long, Long, AppSettings) -> Unit,
    onCleanupExpiredMatches: (Long) -> Unit
) {
    var selectedMatchId by remember(tournaments) { mutableStateOf(tournaments.firstOrNull()?.id.orEmpty()) }
    val matchRegs = remember(registrations, selectedMatchId) {
        registrations.filter { it.tournamentId == selectedMatchId }.sortedBy { it.slotNumber }
    }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tournaments.forEach { t ->
                        FilterChip(
                            selected = selectedMatchId == t.id,
                            onClick = { selectedMatchId = t.id },
                            label = { Text(t.title.take(18)) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = { onCleanupExpiredMatches(settings.matchAutoDeleteMinutes) },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.CleaningServices, contentDescription = "Cleanup expired matches", modifier = Modifier.size(16.dp), tint = BrandRed)
                }
            }
        }

        if (matchRegs.isEmpty()) {
            item {
                Text("এই ম্যাচে এখনো কোনো প্লেয়ার জয়েন করেননি।", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(14.dp))
            }
        }

        items(matchRegs.withIndex().toList(), key = { (_, r) -> "${r.userId}_${r.tournamentId}_${r.slotNumber}" }) { (idx, reg) ->
            var killsText by remember(reg.id) { mutableStateOf(reg.killsAwarded.toString()) }
            var posText by remember(reg.id) { mutableStateOf(if (reg.positionAwarded > 0L) reg.positionAwarded.toString() else "1") }
            var prizeText by remember(reg.id) { mutableStateOf(reg.prizeAwarded.toString()) }
            var xpText by remember(reg.id) { mutableStateOf("40") }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(18.dp))
                        Text("#${idx + 1} • Slot #${reg.slotNumber} • ${reg.teamMode}", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = BrandBlue)
                        Spacer(Modifier.weight(1f))
                        if (reg.status == "COMPLETED") {
                            Text("SCORED", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = BrandTeal)
                        }
                    }
                    PlayerIdentityLine(
                        name = "${reg.ign} (Payer: @${reg.payerUsername.ifBlank { "player" }})",
                        badges = reg.userBadges,
                        equippedTitle = reg.equippedTitle
                    )
                    Text("FF UID: ${reg.ffUid}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (reg.teammatesSummary.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BrandViolet.copy(alpha = 0.08f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Teammates (${reg.teamMode}): ${reg.teammatesSummary}",
                                fontSize = 11.5.sp,
                                color = BrandViolet,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = killsText, onValueChange = { killsText = it.filter(Char::isDigit) }, label = { Text("Kills") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = posText, onValueChange = { posText = it.filter(Char::isDigit) }, label = { Text("Pos #") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = prizeText, onValueChange = { prizeText = it.filter(Char::isDigit) }, label = { Text("৳ Prize") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = xpText, onValueChange = { xpText = it.filter(Char::isDigit) }, label = { Text("XP") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            onScoreRegistration(
                                reg,
                                killsText.toLongOrNull() ?: 0L,
                                posText.toLongOrNull() ?: 1L,
                                prizeText.toLongOrNull() ?: 0L,
                                xpText.toLongOrNull() ?: 0L,
                                settings
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("স্কোর ও প্রাইজ পাঠান (Live Leaderboard Update)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminWithdrawHistorySearchTab(
    transactions: List<WalletTransaction>,
    users: List<UserProfile>
) {
    var query by remember { mutableStateOf("") }
    var dateQuery by remember { mutableStateOf("") }
    val userMap = remember(users) { users.associateBy { it.userId.ifBlank { it.id } } }

    val withdraws = remember(transactions, query, dateQuery, userMap) {
        val q = query.trim().lowercase()
        val dq = dateQuery.trim().lowercase()
        transactions.filter { it.type == "WITHDRAW" }.filter { tx ->
            val u = userMap[tx.userId]
            val dateStr = formatTimestamp(tx.createdAt).lowercase()
            val matchUser = q.isBlank() ||
                tx.userId.lowercase().contains(q) ||
                tx.accountNumber.lowercase().contains(q) ||
                tx.method.lowercase().contains(q) ||
                u?.displayName?.lowercase()?.contains(q) == true ||
                u?.username?.lowercase()?.contains(q) == true
            val matchDate = dq.isBlank() || dateStr.contains(dq)
            matchUser && matchDate
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    label = { Text("ইউজারনেম, নাম, নম্বর বা মেথড দিয়ে খুঁজুন") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateQuery,
                    onValueChange = { dateQuery = it },
                    label = { Text("তারিখ ফিল্টার (যেমন: 21 Dec / 2026)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        items(withdraws, key = { "${it.userId}_${it.id}" }) { tx ->
            val u = userMap[tx.userId]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${u?.displayName ?: tx.userId.take(10)} • ৳${tx.amount}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            tx.status,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = when (tx.status) {
                                "COMPLETED" -> BrandTeal
                                "REJECTED" -> BrandRed
                                else -> BrandGold
                            }
                        )
                    }
                    Text("@${u?.username.orEmpty()} • ${tx.method} (${tx.accountNumber})", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatTimestamp(tx.createdAt), fontSize = 11.sp, color = BrandBlue)
                }
            }
        }
    }
}
