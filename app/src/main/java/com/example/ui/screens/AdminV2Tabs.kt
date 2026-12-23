package com.example.ui.screens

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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DefaultPresets
import com.example.data.GameModeDoc
import com.example.data.PlayerBadge
import com.example.data.SpinConfig
import com.example.data.SpinSegment
import com.example.data.SupportThread
import com.example.data.TournamentDoc
import com.example.data.TutorialVideoItem
import com.example.data.TutorialsConfig
import com.example.data.UserProfile
import com.example.ui.AdminViewModel
import com.example.ui.components.AnimatedBadgeRow
import com.example.ui.components.ModeImage
import com.example.ui.components.encodeImageUriToDataUrl
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import kotlinx.coroutines.launch

// --- 1. Admin Game Modes CRUD (Direct Photo Upload — NO URL Field!) ---
@Composable
fun AdminModesTab(
    modes: List<GameModeDoc>,
    onSave: (GameModeDoc) -> Unit,
    onDelete: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val list = modes.ifEmpty { DefaultPresets.defaultModes }
    var editingId by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var imageData by remember { mutableStateOf("") }
    var isEncoding by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf("") }
    var presetKey by remember { mutableStateOf("br") }
    var accentIndex by remember { mutableLongStateOf(0L) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            uploadError = ""
            isEncoding = true
            scope.launch {
                val encoded = encodeImageUriToDataUrl(context, uri)
                isEncoding = false
                if (!encoded.isNullOrBlank()) {
                    imageData = encoded
                } else {
                    uploadError = "ছবি প্রসেস করা যায়নি, অন্য ছবি চেষ্টা করুন।"
                }
            }
        }
    }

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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (editingId.isBlank()) "Create New Game Mode" else "Edit Mode: $editingId",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        "এখানে যে ছবি আপলোড করবেন, সেটিই সব ইউজারের ফোনে মোড কার্ডে এবং এই মোডের সব ম্যাচে দেখাবে।",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Mode Name (e.g. BR Match)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                    // Direct Photo Preview Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                            .clickable(enabled = !isEncoding) {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        ModeImage(
                            imageData = imageData,
                            presetKey = presetKey,
                            contentDescription = "Mode preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(140.dp)
                        )
                        if (isEncoding) {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(140.dp).background(Color.Black.copy(alpha = 0.55f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
                                    Spacer(Modifier.height(6.dp))
                                    Text("ছবি অপটিমাইজ হচ্ছে...", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else if (imageData.isNotBlank()) {
                            IconButton(
                                onClick = { imageData = "" },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.55f))
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = Color.White)
                            }
                        }
                    }

                    if (uploadError.isNotBlank()) {
                        Text(uploadError, fontSize = 11.5.sp, color = BrandRed)
                    }

                    OutlinedButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        enabled = !isEncoding,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (imageData.startsWith("data:image")) "নতুন ছবি পরিবর্তন করুন" else "গ্যালারি থেকে ছবি আপলোড করুন")
                    }

                    Text("ডিফল্ট থিম ব্যাকআপ:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DefaultPresets.modePresetOptions.forEach { (key, label) ->
                            FilterChip(
                                selected = presetKey == key,
                                onClick = { presetKey = key },
                                label = { Text(label) }
                            )
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (0L..5L).forEach { idx ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(DefaultPresets.lightCardTint(idx))
                                    .border(
                                        width = if (accentIndex == idx) 2.5.dp else 1.dp,
                                        color = if (accentIndex == idx) BrandBlue else Color.Gray.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { accentIndex = idx }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (title.isNotBlank()) {
                                    val safeId = editingId.ifBlank { title.lowercase().replace(" ", "_") }
                                    onSave(
                                        GameModeDoc(
                                            id = safeId,
                                            title = title.trim(),
                                            subtitle = subtitle.trim(),
                                            imageUrl = imageData.trim(),
                                            presetKey = presetKey,
                                            accentIndex = accentIndex,
                                            sortOrder = list.size.toLong(),
                                            active = true
                                        )
                                    )
                                    editingId = ""; title = ""; subtitle = ""; imageData = ""; uploadError = ""
                                }
                            },
                            enabled = !isEncoding && title.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (editingId.isBlank()) "Save Mode" else "Update Mode")
                        }
                        if (editingId.isNotBlank()) {
                            OutlinedButton(
                                onClick = { editingId = ""; title = ""; subtitle = ""; imageData = ""; uploadError = "" },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Cancel")
                            }
                        }
                    }
                }
            }
        }

        items(list, key = { it.id.ifBlank { it.docId } }) { mode ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ModeImage(
                        imageData = mode.imageUrl,
                        presetKey = mode.presetKey,
                        contentDescription = mode.title,
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mode.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                        Text(
                            "${mode.subtitle} • ${if (mode.imageUrl.startsWith("data:image")) "Uploaded Photo" else "Preset: ${mode.presetKey}"}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(onClick = {
                        editingId = mode.id
                        title = mode.title
                        subtitle = mode.subtitle
                        imageData = mode.imageUrl
                        presetKey = mode.presetKey
                        accentIndex = mode.accentIndex
                    }) {
                        Text("Edit")
                    }
                    IconButton(onClick = { onDelete(mode.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = BrandRed)
                    }
                }
            }
        }
    }
}

// --- 2. Admin Matches / Tournaments CRUD (Mandatory Solo/Duo/Squad + Inherits Mode Photo) ---
@Composable
fun AdminMatchesCrudTab(
    modes: List<GameModeDoc>,
    tournaments: List<TournamentDoc>,
    onSave: (TournamentDoc) -> Unit,
    onDelete: (String) -> Unit
) {
    val availableModes = modes.ifEmpty { DefaultPresets.defaultModes }
    var title by remember { mutableStateOf("") }
    var selectedMode by remember(availableModes) { mutableStateOf(availableModes.first()) }
    var selectedFormat by remember { mutableStateOf("Squad") }
    var mapName by remember { mutableStateOf("Bermuda") }
    var schedule by remember { mutableStateOf("Today • 09:00 PM") }
    var entryFee by remember { mutableStateOf("30") }
    var prizePool by remember { mutableStateOf("2000") }
    var perKill by remember { mutableStateOf("20") }
    var totalSlots by remember { mutableStateOf("48") }

    val formatOptions = listOf("Solo", "Duo", "Squad")
    val modeById = remember(availableModes) { availableModes.associateBy { it.id } }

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
                    Text("Create / Publish New Match", fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                    Text(
                        "ম্যাচের আলাদা ছবি দেওয়া লাগবে না — সিলেক্ট করা মোডের ছবিই অটোমেটিক দেখাবে। Room ID দেওয়ার জন্য আলাদা 'Room ID' ট্যাব ব্যবহার করুন।",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Live Mode Banner Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        ModeImage(
                            imageData = selectedMode.imageUrl,
                            presetKey = selectedMode.presetKey,
                            contentDescription = selectedMode.title,
                            modifier = Modifier.fillMaxWidth().height(100.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Black.copy(alpha = 0.65f),
                            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                        ) {
                            Text(
                                "Inherited Photo: ${selectedMode.title}",
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Match Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                    Text("গেম মোড সিলেক্ট করুন:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        availableModes.forEach { m ->
                            FilterChip(selected = selectedMode.id == m.id, onClick = { selectedMode = m }, label = { Text(m.title) })
                        }
                    }

                    Text("ম্যাচ ফরম্যাট (বাধ্যতামূলক):", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        formatOptions.forEach { fmt ->
                            FilterChip(
                                selected = selectedFormat == fmt,
                                onClick = { selectedFormat = fmt },
                                label = { Text(fmt, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BrandBlue.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when (selectedFormat) {
                                "Solo" -> "Solo: ১টি অ্যাকাউন্টে ১ জন রেজিস্ট্রেশন করতে পারবে (১x এন্ট্রি ফি)।"
                                "Duo" -> "Duo: প্লেয়াররা Solo (১x ফি) অথবা Duo (২x ফি) হিসেবে জয়েন করতে পারবে।"
                                else -> "Squad: প্লেয়াররা Solo (১x), Duo (২x) অথবা Squad (৪x ফি) হিসেবে জয়েন করতে পারবে।"
                            },
                            fontSize = 11.5.sp,
                            color = BrandBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = mapName, onValueChange = { mapName = it }, label = { Text("Map") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Time") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = entryFee, onValueChange = { entryFee = it }, label = { Text("1 Player Fee ৳") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = prizePool, onValueChange = { prizePool = it }, label = { Text("Prize ৳") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = perKill, onValueChange = { perKill = it }, label = { Text("Kill ৳") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                    }
                    OutlinedTextField(value = totalSlots, onValueChange = { totalSlots = it }, label = { Text("Total Slots") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)

                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(
                                    TournamentDoc(
                                        id = "bm_${System.currentTimeMillis()}",
                                        title = title.trim(),
                                        modeId = selectedMode.id,
                                        modeTitle = selectedMode.title,
                                        matchType = selectedFormat,
                                        mapName = mapName.trim(),
                                        scheduleLabel = schedule.trim(),
                                        entryFee = entryFee.toLongOrNull() ?: 20L,
                                        prizePool = prizePool.toLongOrNull() ?: 1000L,
                                        perKill = perKill.toLongOrNull() ?: 10L,
                                        totalSlots = totalSlots.toLongOrNull() ?: 48L,
                                        roomId = "",
                                        roomPassword = "",
                                        isLive = false,
                                        status = "UPCOMING",
                                        bannerUrl = "",
                                        presetKey = selectedMode.presetKey
                                    )
                                )
                                title = ""
                            }
                        },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Publish $selectedFormat Match", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(tournaments, key = { it.id.ifBlank { it.docId } }) { doc ->
            val parentMode = modeById[doc.modeId]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    ModeImage(
                        imageData = parentMode?.imageUrl.orEmpty(),
                        presetKey = parentMode?.presetKey ?: doc.presetKey,
                        contentDescription = doc.title,
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(doc.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "${doc.modeTitle} • ${doc.matchType.uppercase()} • Prize ৳${doc.prizePool} • Fee ৳${doc.entryFee}",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Status: ${doc.status} • Slots: ${doc.filledSlots}/${doc.totalSlots}",
                            fontSize = 11.sp,
                            color = if (doc.status == "LIVE") BrandTeal else BrandBlue
                        )
                    }
                    IconButton(onClick = { onDelete(doc.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = BrandRed)
                    }
                }
            }
        }
    }
}

// --- 3. Admin Badges (V-Badge, Pro Badge, etc.) & Winning Prize Awards ---
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminBadgesAndPrizesTab(
    users: List<UserProfile>,
    onAssignBadges: (UserProfile, List<String>) -> Unit,
    onAwardPrize: (UserProfile, Long, String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = users.filter {
        search.isBlank() ||
            it.displayName.contains(search, true) ||
            it.ign.contains(search, true) ||
            it.email.contains(search, true)
    }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search player by name, IGN, or email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
        }
        items(filtered, key = { it.userId }) { user ->
            var prizeInput by remember(user.userId) { mutableStateOf("100") }
            val currentBadges = user.badges.toMutableSet()

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(user.displayName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("${user.email} • Balance: ৳${user.walletBalance}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (user.badges.isNotEmpty()) {
                        AnimatedBadgeRow(badges = user.badges, compact = true)
                    }
                    Text("Tap to Award / Remove Animated Badge:", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    com.example.data.BadgeCategory.entries.forEach { cat ->
                        val catBadges = PlayerBadge.entries.filter { it.category == cat }
                        if (catBadges.isNotEmpty()) {
                            Text(
                                text = cat.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandGold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                catBadges.forEach { b ->
                                    val selected = b.id in currentBadges
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            val next = if (selected) user.badges - b.id else user.badges + b.id
                                            onAssignBadges(user, next)
                                        },
                                        leadingIcon = {
                                            com.example.ui.components.Pic2BadgeEmblem(
                                                badge = b,
                                                size = 18.dp,
                                                withShimmer = selected
                                            )
                                        },
                                        label = { Text(b.shortLabel, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) }
                                    )
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = prizeInput,
                            onValueChange = { prizeInput = it },
                            label = { Text("Win Prize ৳") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val amt = prizeInput.toLongOrNull() ?: 0L
                                if (amt > 0L) onAwardPrize(user, amt, "Tournament Winning Prize")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandTeal)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Credit")
                        }
                    }
                }
            }
        }
    }
}

// --- 4. Admin Spin Wheel Control ---
@Composable
fun AdminSpinControlTab(
    currentSpin: SpinConfig,
    onSave: (SpinConfig) -> Unit
) {
    var enabled by remember(currentSpin) { mutableStateOf(currentSpin.enabled) }
    val segments = remember(currentSpin) {
        mutableStateListOf<SpinSegment>().apply {
            addAll(currentSpin.segments.ifEmpty { SpinConfig.defaultSegments() })
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily Free Spin ON/OFF", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Toggle visibility & playability for all players", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
            }
        }

        items(segments.size) { idx ->
            val seg = segments[idx]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = seg.label,
                        onValueChange = { segments[idx] = seg.copy(label = it) },
                        label = { Text("Label #${idx + 1}") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = seg.amount.toString(),
                        onValueChange = { segments[idx] = seg.copy(amount = it.toLongOrNull() ?: 0L) },
                        label = { Text("৳ Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = seg.weight.toString(),
                        onValueChange = { segments[idx] = seg.copy(weight = it.toLongOrNull() ?: 10L) },
                        label = { Text("Weight") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }
            }
        }

        item {
            Button(
                onClick = { onSave(SpinConfig(enabled = enabled, segments = segments.toList())) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save Spin Wheel Config", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- 5. Admin Tutorial Video Links Manager ---
@Composable
fun AdminTutorialsTab(
    currentTutorials: TutorialsConfig,
    onSave: (TutorialsConfig) -> Unit
) {
    val items = remember(currentTutorials) {
        mutableStateListOf<TutorialVideoItem>().apply {
            addAll(currentTutorials.items.ifEmpty { TutorialsConfig.defaultItems() })
        }
    }
    var newTitle by remember { mutableStateOf("") }
    var newSub by remember { mutableStateOf("") }
    var newUrl by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add Tutorial Video Link (Home Carousel)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Title (Bengali/English)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = newSub, onValueChange = { newSub = it }, label = { Text("Subtitle") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = newUrl, onValueChange = { newUrl = it }, label = { Text("YouTube / Video URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Button(
                        onClick = {
                            if (newTitle.isNotBlank() && newUrl.isNotBlank()) {
                                items.add(
                                    TutorialVideoItem(
                                        id = "tut_${System.currentTimeMillis()}",
                                        title = newTitle.trim(),
                                        subtitle = newSub.trim(),
                                        videoUrl = newUrl.trim(),
                                        presetKey = "hero"
                                    )
                                )
                                newTitle = ""; newSub = ""; newUrl = ""
                                onSave(TutorialsConfig(items = items.toList()))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add & Save Video Link")
                    }
                }
            }
        }
        items(items, key = { it.id }) { tut ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tut.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(tut.videoUrl, fontSize = 11.sp, color = BrandBlue, maxLines = 1)
                    }
                    IconButton(onClick = {
                        items.remove(tut)
                        onSave(TutorialsConfig(items = items.toList()))
                    }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = BrandRed)
                    }
                }
            }
        }
    }
}

// --- 6. Admin Live Support Chat Inbox ---
@Composable
fun AdminSupportInboxTab(
    adminViewModel: AdminViewModel,
    threads: List<SupportThread>
) {
    var activeThread by remember { mutableStateOf<SupportThread?>(null) }
    var replyDraft by remember { mutableStateOf("") }

    if (activeThread == null) {
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (threads.isEmpty()) {
                item {
                    Text(
                        "No support messages yet. When players message from the floating SUPPORT button, they appear here in real time.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            items(threads, key = { it.userId.ifBlank { it.docId } }) { t ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (t.unreadByAdmin) BrandGold else MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                        .clickable { activeThread = t }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(t.userName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            if (t.unreadByAdmin) {
                                Surface(shape = RoundedCornerShape(999.dp), color = BrandGold) {
                                    Text("NEW", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(t.lastMessage, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                }
            }
        }
    } else {
        val thread = activeThread!!
        val msgs by adminViewModel.observeThreadMessages(thread.userId).collectAsState(initial = emptyList())
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Chat: ${thread.userName}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                OutlinedButton(onClick = { activeThread = null }) { Text("All Chats") }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(msgs, key = { it.id.ifBlank { "${it.senderRole}_${it.text.hashCode()}" } }) { m ->
                    val isAdminMsg = m.senderRole == "ADMIN"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isAdminMsg) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isAdminMsg) BrandTeal else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = m.text,
                                color = if (isAdminMsg) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = replyDraft,
                    onValueChange = { replyDraft = it },
                    placeholder = { Text("Type admin reply...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (replyDraft.isNotBlank()) {
                            adminViewModel.replyToSupportChat(thread.userId, thread.userName, replyDraft)
                            replyDraft = ""
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Reply", tint = BrandBlue)
                }
            }
        }
    }
}
