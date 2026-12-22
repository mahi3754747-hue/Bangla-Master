package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaStorageRepository
import com.example.data.PlayerTitle
import com.example.data.UserProfile
import com.example.ui.components.ModeImage
import com.example.ui.components.PlayerIdentityLine
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkShell
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.SkyBlueBottom
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.launch

@Composable
fun MyProfileScreen(
    profile: UserProfile?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSaveExtended: (
        displayName: String,
        ign: String,
        ffUid: String,
        mobileNumber: String,
        teamName: String,
        bio: String,
        profileStatus: String,
        photoUrl: String,
        bannerUrl: String,
        equippedTitle: String
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onOpenBackupCredentials: () -> Unit = {},
    onToast: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var displayName by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }
    var mobileNumber by remember(profile?.mobileNumber) { mutableStateOf(profile?.mobileNumber.orEmpty()) }
    var ign by remember(profile?.ign) { mutableStateOf(profile?.ign.orEmpty()) }
    var ffUid by remember(profile?.ffUid) { mutableStateOf(profile?.ffUid.orEmpty()) }
    var teamName by remember(profile?.teamName) { mutableStateOf(profile?.teamName.orEmpty()) }
    var bio by remember(profile?.bio) { mutableStateOf(profile?.bio.orEmpty()) }
    var profileStatus by remember(profile?.profileStatus) { mutableStateOf(profile?.profileStatus?.ifBlank { "Online" } ?: "Online") }
    var photoUrl by remember(profile?.photoUrl) { mutableStateOf(profile?.photoUrl.orEmpty()) }
    var bannerUrl by remember(profile?.bannerUrl) { mutableStateOf(profile?.bannerUrl.orEmpty()) }
    var equippedTitle by remember(profile?.equippedTitle) { mutableStateOf(profile?.equippedTitle.orEmpty()) }
    var uploadingMedia by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                uploadingMedia = true
                MediaStorageRepository.uploadImage(context, uri, folder = "profiles/avatars")
                    .onSuccess { uploaded ->
                        photoUrl = uploaded
                        onToast("প্রোফাইল ছবি আপলোড হয়েছে! Save চাপুন।")
                    }
                    .onFailure { err -> onToast(err.message ?: "ছবি আপলোড হয়নি") }
                uploadingMedia = false
            }
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                uploadingMedia = true
                MediaStorageRepository.uploadImage(context, uri, folder = "profiles/banners", maxDimension = 1200)
                    .onSuccess { uploaded ->
                        bannerUrl = uploaded
                        onToast("ব্যানার ছবি আপলোড হয়েছে! Save চাপুন।")
                    }
                    .onFailure { err -> onToast(err.message ?: "ব্যানার আপলোড হয়নি") }
                uploadingMedia = false
            }
        }
    }

    val statusOptions = listOf("Online", "In Match", "Looking for Squad", "AFK", "Busy")
    val earnedTitles = profile?.earnedTitles.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkShell)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("my_profile_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text(
                text = "My Profile & Edit",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Banner + Avatar Direct Upload Card
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .background(Brush.linearGradient(listOf(BrandBlue, DeepIndigo)))
                                .clickable {
                                    bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                                .testTag("upload_profile_banner_button")
                        ) {
                            if (bannerUrl.isNotBlank()) {
                                ModeImage(
                                    imageData = bannerUrl,
                                    presetKey = "br",
                                    contentDescription = "Profile Banner",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Surface(
                                color = Color.Black.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("ব্যানার বদলান", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(CircleShape)
                                    .background(SkyBlueBottom.copy(alpha = 0.16f))
                                    .border(2.dp, DeepIndigo, CircleShape)
                                    .clickable {
                                        avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                    .testTag("upload_profile_avatar_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (photoUrl.isNotBlank()) {
                                    ModeImage(
                                        imageData = photoUrl,
                                        presetKey = "br",
                                        contentDescription = "Avatar",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = SkyBlueBottom, modifier = Modifier.size(34.dp))
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                PlayerIdentityLine(
                                    name = displayName.ifBlank { "Player" },
                                    badges = profile?.badges.orEmpty(),
                                    equippedTitle = equippedTitle,
                                    textColor = LightTextPrimary
                                )
                                Text(
                                    text = if (!profile?.username.isNullOrBlank()) "@${profile?.username} • $profileStatus" else profileStatus,
                                    color = LightTextSecondary,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = if (uploadingMedia) "আপলোড হচ্ছে..." else "ছবি বদলাতে প্রোফাইল আইকনে চাপুন",
                                    color = DeepIndigo,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Editable Details Form
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Basic Details & Bio", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        LightProfileField("Display Name", displayName, { displayName = it }, "my_profile_name_input")
                        LightProfileField(
                            "Mobile Number",
                            mobileNumber,
                            { mobileNumber = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15) },
                            "my_profile_mobile_input",
                            KeyboardType.Phone
                        )
                        LightProfileField("In-Game Name (IGN)", ign, { ign = it }, "my_profile_ign_input")
                        LightProfileField(
                            "Free Fire UID",
                            ffUid,
                            { ffUid = it.filter { ch -> ch.isDigit() }.take(14) },
                            "my_profile_uid_input",
                            KeyboardType.Number
                        )
                        LightProfileField("Squad / Team Name", teamName, { teamName = it }, "my_profile_team_input")
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it.take(220) },
                            label = { Text("Bio (নিজের সম্পর্কে লিখুন)") },
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = LightTextPrimary,
                                unfocusedTextColor = LightTextPrimary,
                                focusedBorderColor = DeepIndigo,
                                unfocusedBorderColor = LightBorder
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("my_profile_bio_input")
                        )

                        Text("স্ট্যাটাস নির্বাচন করুন", color = LightTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            statusOptions.forEach { st ->
                                FilterChip(
                                    selected = profileStatus == st,
                                    onClick = { profileStatus = st },
                                    label = { Text(st, fontSize = 12.sp) }
                                )
                            }
                        }

                        if (earnedTitles.isNotEmpty()) {
                            Text("অর্জিত টাইটেল লাগান (নামের সামনে দেখাবে)", color = LightTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = equippedTitle.isBlank(),
                                    onClick = { equippedTitle = "" },
                                    label = { Text("None") }
                                )
                                earnedTitles.forEach { tid ->
                                    val tLabel = PlayerTitle.fromId(tid)?.label ?: tid
                                    FilterChip(
                                        selected = equippedTitle == tid,
                                        onClick = { equippedTitle = tid },
                                        label = { Text(tLabel) }
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                onSaveExtended(
                                    displayName.trim(),
                                    ign.trim(),
                                    ffUid.trim(),
                                    mobileNumber.trim(),
                                    teamName.trim(),
                                    bio.trim(),
                                    profileStatus.trim(),
                                    photoUrl.trim(),
                                    bannerUrl.trim(),
                                    equippedTitle.trim()
                                )
                            },
                            enabled = !isBusy && !uploadingMedia,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepIndigo, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("my_profile_save_button")
                        ) {
                            if (isBusy || uploadingMedia) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("Save Profile", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Account Recovery & Backup Credentials card
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = SkyBlueBottom, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Account Recovery & Backup", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (profile?.backupSetupDone == true) {
                                        "সেটআপ সম্পন্ন (@${profile.username})। রিকভারি ইমেইল: ${profile.recoveryEmail}"
                                    } else {
                                        "ফোন রিসেট হলে অ্যাকাউন্ট ফিরিয়ে আনতে ইউজারনেম, পাসওয়ার্ড ও রিকভারি ইমেইল সেট করুন।"
                                    },
                                    color = LightTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenBackupCredentials,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_backup_credentials_button")
                        ) {
                            Text(
                                if (profile?.backupSetupDone == true) "রিকভারি তথ্য আপডেট করুন" else "রিকভারি ব্যাকআপ সেটআপ করুন",
                                color = DeepIndigo,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LightProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    tag: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = LightTextPrimary,
            unfocusedTextColor = LightTextPrimary,
            focusedBorderColor = DeepIndigo,
            unfocusedBorderColor = LightBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    )
}
