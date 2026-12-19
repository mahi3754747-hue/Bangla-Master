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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.UserProfile
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkShell
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.SkyBlueBottom
import com.example.ui.theme.TextPrimary

@Composable
fun MyProfileScreen(
    profile: UserProfile?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSave: (displayName: String, ign: String, ffUid: String, mobileNumber: String, teamName: String) -> Unit
) {
    BackHandler(onBack = onBack)

    var displayName by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }
    var mobileNumber by remember(profile?.mobileNumber) { mutableStateOf(profile?.mobileNumber.orEmpty()) }
    var ign by remember(profile?.ign) { mutableStateOf(profile?.ign.orEmpty()) }
    var ffUid by remember(profile?.ffUid) { mutableStateOf(profile?.ffUid.orEmpty()) }
    var teamName by remember(profile?.teamName) { mutableStateOf(profile?.teamName.orEmpty()) }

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
                text = "My Profile",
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
            // Avatar / Email Card
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(SkyBlueBottom.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            val photo = profile?.photoUrl.orEmpty()
                            if (photo.isNotBlank()) {
                                AsyncImage(
                                    model = photo,
                                    contentDescription = "Avatar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = SkyBlueBottom, modifier = Modifier.size(32.dp))
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = profile?.displayName?.ifBlank { "Player" } ?: "Player",
                                color = LightTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = profile?.email.orEmpty(),
                                color = LightTextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // Basic Details editable form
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
                        Text("Basic Details", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        LightProfileField("Username / Display Name", displayName, { displayName = it }, "my_profile_name_input")
                        LightProfileField(
                            "Mobile Number",
                            mobileNumber,
                            { mobileNumber = it.filter { ch -> ch.isDigit() }.take(11) },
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
                        Button(
                            onClick = { onSave(displayName.trim(), ign.trim(), ffUid.trim(), mobileNumber.trim(), teamName.trim()) },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepIndigo, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("my_profile_save_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("Save Profile", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Security / Password Info card
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = SkyBlueBottom, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Account Security", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "আপনার অ্যাকাউন্টটি Google Sign-In দিয়ে সুরক্ষিত। পাসওয়ার্ড পরিবর্তন বা রিকভারি সরাসরি আপনার Google অ্যাকাউন্ট থেকে পরিচালিত হয়।",
                                color = LightTextSecondary,
                                fontSize = 12.sp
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
