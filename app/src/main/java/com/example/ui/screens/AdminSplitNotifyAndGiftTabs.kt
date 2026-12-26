package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MissionDoc
import com.example.data.PlayerTitle
import com.example.data.SpinSegment
import com.example.data.TournamentDoc
import com.example.data.UserProfile
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet

@Composable
private fun AdminUserPickerCard(
    users: List<UserProfile>,
    selectedUid: String,
    allowAll: Boolean,
    onSelect: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val matching = remember(users, search) {
        val q = search.trim().lowercase()
        if (q.isBlank()) users.take(10)
        else users.filter {
            it.displayName.lowercase().contains(q) ||
                it.username.lowercase().contains(q) ||
                it.ign.lowercase().contains(q) ||
                it.userId.lowercase().contains(q) ||
                it.email.lowercase().contains(q)
        }.take(10)
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("প্লেয়ার সার্চ (নাম / @username / ID)...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (allowAll) {
                FilterChip(
                    selected = selectedUid == "ALL",
                    onClick = { onSelect("ALL") },
                    label = { Text("সবাই (${users.size})") }
                )
            }
            matching.forEach { u ->
                val uid = u.userId.ifBlank { u.id }
                FilterChip(
                    selected = selectedUid == uid,
                    onClick = { onSelect(uid) },
                    label = { Text(u.ign.ifBlank { u.displayName }.take(15)) }
                )
            }
        }
    }
}

/** 1. Separate Admin Tab: Notify (Broadcast or Single Player) */
@Composable
fun AdminNotifyOnlyTab(
    users: List<UserProfile>,
    onSendNotification: (targets: List<UserProfile>, title: String, body: String, category: String) -> Unit
) {
    var selectedTargetUid by remember { mutableStateOf("ALL") }
    var category by remember { mutableStateOf("PROMO") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    val chosenUser = users.firstOrNull { (it.userId.ifBlank { it.id }) == selectedTargetUid }

    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = BrandBlue)
                        Spacer(Modifier.width(8.dp))
                        Text("নোটিফিকেশন পাঠান (Notify)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    AdminUserPickerCard(users, selectedTargetUid, allowAll = true) { selectedTargetUid = it }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("PROMO" to "Update", "MATCH" to "Match", "GIFT" to "Gift", "REWARD" to "Reward", "SUPPORT" to "Support").forEach { (k, lbl) ->
                            FilterChip(selected = category == k, onClick = { category = k }, label = { Text(lbl) })
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("নোটিফিকেশন শিরোনাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_notify_title_input")
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("মেসেজ") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("admin_notify_body_input")
                    )
                    Button(
                        onClick = {
                            val targets = if (selectedTargetUid == "ALL") users else listOfNotNull(chosenUser)
                            if (targets.isNotEmpty()) {
                                onSendNotification(targets, title, body, category)
                                title = ""
                                body = ""
                            }
                        },
                        enabled = title.isNotBlank() && body.isNotBlank() && (selectedTargetUid == "ALL" || chosenUser != null),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_notify_send_btn")
                    ) {
                        Text(
                            if (selectedTargetUid == "ALL") "সব প্লেয়ারকে পাঠান (${users.size})" else "সিলেক্টেড প্লেয়ারকে পাঠান",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/** 2. Separate Admin Tab: Send Gift (Cash / XP / Free Match Ticket / Title) */
@Composable
fun AdminSendGiftTab(
    users: List<UserProfile>,
    tournaments: List<TournamentDoc>,
    onGrantGiftBox: (uid: String, title: String, type: String, amount: Long, matchId: String, matchTitle: String, titleId: String) -> Unit
) {
    var selectedTargetUid by remember { mutableStateOf(users.firstOrNull()?.let { it.userId.ifBlank { it.id } }.orEmpty()) }
    var giftType by remember { mutableStateOf("CASH") }
    var giftTitle by remember { mutableStateOf("Mystery Gift Box") }
    var giftAmount by remember { mutableStateOf("50") }
    var giftTitleId by remember { mutableStateOf(PlayerTitle.WINNING_TITLE.id) }
    var giftMatchId by remember(tournaments) { mutableStateOf(tournaments.firstOrNull()?.id.orEmpty()) }
    val chosenUser = users.firstOrNull { (it.userId.ifBlank { it.id }) == selectedTargetUid }

    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, BrandPink.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = BrandPink)
                        Spacer(Modifier.width(8.dp))
                        Text("গিফট বক্স পাঠান (Send Gift)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    AdminUserPickerCard(users, selectedTargetUid, allowAll = false) { selectedTargetUid = it }
                    Text(
                        text = if (chosenUser != null) "টার্গেট: ${chosenUser.displayName} (@${chosenUser.username})" else "একজন প্লেয়ার সিলেক্ট করুন",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (chosenUser != null) BrandTeal else BrandRed
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("CASH" to "টাকা (৳)", "XP" to "XP বোনাস", "FREE_TICKET" to "Free Match Ticket", "TITLE" to "Special Title").forEach { (k, label) ->
                            FilterChip(selected = giftType == k, onClick = { giftType = k }, label = { Text(label) })
                        }
                    }
                    OutlinedTextField(
                        value = giftTitle,
                        onValueChange = { giftTitle = it },
                        label = { Text("গিফট বক্সের নাম") },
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
                        "XP" -> OutlinedTextField(
                            value = giftAmount,
                            onValueChange = { giftAmount = it.filter(Char::isDigit) },
                            label = { Text("কত XP দেবেন?") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        "FREE_TICKET" -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("কোন ম্যাচটি ফ্রি (৳0) করতে চান?", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandTeal)
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = giftMatchId.isBlank(),
                                    onClick = { giftMatchId = "" },
                                    label = { Text("যে কোনো ম্যাচ (Any)") }
                                )
                                tournaments.forEach { t ->
                                    FilterChip(
                                        selected = giftMatchId == t.id,
                                        onClick = { giftMatchId = t.id },
                                        label = { Text("${t.title.take(18)} (৳${t.entryFee})") }
                                    )
                                }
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
                                matchDoc?.title ?: "Any Match Free Ticket",
                                giftTitleId
                            )
                        },
                        enabled = chosenUser != null,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPink, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_send_gift_btn")
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("গিফট বক্স পাঠান", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

/** 3. Separate Admin Tab: XP & Prize Missions */
@Composable
fun AdminMissionsOnlyTab(
    missions: List<MissionDoc>,
    onSaveMission: (MissionDoc) -> Unit,
    onDeleteMission: (String) -> Unit
) {
    var mTitle by remember { mutableStateOf("") }
    var mDesc by remember { mutableStateOf("") }
    var mType by remember { mutableStateOf("XP") }
    var mXp by remember { mutableStateOf("100") }
    var mBdt by remember { mutableStateOf("0") }
    var mMatches by remember { mutableStateOf("1") }
    var mKills by remember { mutableStateOf("2") }
    var mTargetLevel by remember { mutableStateOf("0") }
    var mTargetXp by remember { mutableStateOf("0") }

    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, BrandViolet.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = BrandViolet)
                        Spacer(Modifier.width(8.dp))
                        Text("নতুন XP / Prize মিশন তৈরি করুন", fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp)
                    }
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
                        Text("মিশন সেভ করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        items(missions, key = { it.id.ifBlank { it.title } }) { m ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("[${m.missionType}] ${m.title}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        val reqParts = buildList {
                            if (m.targetMatches > 0) add("${m.targetMatches} ম্যাচ")
                            if (m.targetKills > 0) add("${m.targetKills} কিল")
                            if (m.targetLevel > 0) add("LVL ${m.targetLevel}")
                            if (m.targetXp > 0) add("${m.targetXp} XP")
                        }.ifEmpty { listOf("ফ্রি ক্লেইম") }.joinToString(", ")
                        Text("$reqParts → +${m.rewardXp} XP, ৳${m.rewardBdt}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteMission(m.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete mission", tint = BrandRed)
                    }
                }
            }
        }
    }
}

/** 4. Separate Admin Tab: Custom Spin Grant */
@Composable
fun AdminCustomSpinTab(
    users: List<UserProfile>,
    tournaments: List<TournamentDoc>,
    onCreateCustomSpin: (title: String, targetUid: String, segments: List<SpinSegment>) -> Unit
) {
    var selectedTargetUid by remember { mutableStateOf("ALL") }
    var spinTitle by remember { mutableStateOf("Admin Bonus Spin") }
    var ticketMatchId by remember(tournaments) { mutableStateOf(tournaments.firstOrNull()?.id.orEmpty()) }
    val matchDoc = tournaments.firstOrNull { it.id == ticketMatchId }

    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, BrandGold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Casino, contentDescription = null, tint = BrandGold)
                        Spacer(Modifier.width(8.dp))
                        Text("কাস্টম স্পিন হুইল পাঠান", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    AdminUserPickerCard(users, selectedTargetUid, allowAll = true) { selectedTargetUid = it }
                    OutlinedTextField(
                        value = spinTitle,
                        onValueChange = { spinTitle = it },
                        label = { Text("স্পিন শিরোনাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("ফ্রি টিকেট সেগমেন্টের জন্য ম্যাচ সিলেক্ট করুন:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandTeal)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tournaments.take(8).forEach { t ->
                            FilterChip(
                                selected = ticketMatchId == t.id,
                                onClick = { ticketMatchId = t.id },
                                label = { Text(t.title.take(18)) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            onCreateCustomSpin(
                                spinTitle,
                                if (selectedTargetUid == "ALL") "ALL" else selectedTargetUid,
                                listOf(
                                    SpinSegment("৳10", 10L, 0L, 30L),
                                    SpinSegment("৳25", 25L, 1L, 25L),
                                    SpinSegment("৳50", 50L, 2L, 15L),
                                    SpinSegment(
                                        "Free Ticket",
                                        0L,
                                        3L,
                                        15L,
                                        rewardType = "FREE_TICKET",
                                        targetMatchId = matchDoc?.id.orEmpty(),
                                        targetMatchTitle = matchDoc?.title.orEmpty()
                                    ),
                                    SpinSegment("৳100", 100L, 4L, 10L),
                                    SpinSegment("Retry", 0L, 5L, 5L)
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGold, contentColor = Color(0xFF1F1300)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("কাস্টম স্পিন পাঠান (${if (selectedTargetUid == "ALL") "ALL" else "Selected"})", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

/** 5. Separate Admin Tab: Animated Player Titles */
@Composable
fun AdminTitlesOnlyTab(
    users: List<UserProfile>,
    onGrantTitles: (UserProfile, List<String>) -> Unit
) {
    var selectedTargetUid by remember { mutableStateOf(users.firstOrNull()?.let { it.userId.ifBlank { it.id } }.orEmpty()) }
    var selectedTitleId by remember { mutableStateOf(PlayerTitle.WINNING_TITLE.id) }
    val chosenUser = users.firstOrNull { (it.userId.ifBlank { it.id }) == selectedTargetUid }

    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, BrandTeal.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = BrandTeal)
                        Spacer(Modifier.width(8.dp))
                        Text("প্লেয়ার টাইটেল দিন (Titles)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                    AdminUserPickerCard(users, selectedTargetUid, allowAll = false) { selectedTargetUid = it }
                    Text(
                        text = if (chosenUser != null) "টার্গেট: ${chosenUser.displayName} • বর্তমান: ${chosenUser.earnedTitles.joinToString().ifBlank { "কোনোটি নেই" }}" else "একজন প্লেয়ার সিলেক্ট করুন",
                        fontSize = 12.sp,
                        color = if (chosenUser != null) BrandTeal else BrandRed
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlayerTitle.entries.forEach { pt ->
                            FilterChip(
                                selected = selectedTitleId == pt.id,
                                onClick = { selectedTitleId = pt.id },
                                label = { Text(pt.label) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            val u = chosenUser ?: return@Button
                            onGrantTitles(u, (u.earnedTitles + selectedTitleId).distinct())
                        },
                        enabled = chosenUser != null,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("সরাসরি Title দিন", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
