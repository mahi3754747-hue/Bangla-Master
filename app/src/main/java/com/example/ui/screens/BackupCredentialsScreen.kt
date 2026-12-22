package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.DisplayFontFamily
import kotlinx.coroutines.launch

/**
 * Mandatory/editable post-Google backup & recovery setup screen:
 * - Globally unique username (live availability check so no two users share a username)
 * - Password & Confirm Password (stored securely as salted PBKDF2 hash)
 * - Phone number & Recovery Email (both Firebase link/OTP guidance + backup credentials)
 */
@Composable
fun BackupCredentialsScreen(
    profile: UserProfile?,
    isMandatoryGate: Boolean,
    isBusy: Boolean,
    onCheckUsername: suspend (String) -> Boolean,
    onSave: (username: String, password: String, confirm: String, phone: String, recoveryEmail: String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()
    var username by remember(profile?.username) { mutableStateOf(profile?.username.orEmpty()) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var phone by remember(profile?.mobileNumber) { mutableStateOf(profile?.mobileNumber.orEmpty()) }
    var recoveryEmail by remember(profile?.recoveryEmail, profile?.email) {
        mutableStateOf(profile?.recoveryEmail?.ifBlank { profile.email }.orEmpty())
    }
    var showPass by remember { mutableStateOf(false) }
    var usernameStatus by remember { mutableStateOf<String?>(null) }
    var usernameAvailable by remember { mutableStateOf<Boolean?>(null) }
    var checking by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (onBack != null && !isMandatoryGate) {
                SimpleSubHeader(title = "Account Backup & Recovery", onBack = onBack)
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "অ্যাকাউন্ট ব্যাকআপ ও রিকভারি সেটআপ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "ফোন রিসেট বা Gmail হারালেও ইউজারনেম, পাসওয়ার্ড, ফোন ও রিকভারি ইমেইল দিয়ে অ্যাকাউন্ট ফেরত পাবেন।",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = {
                                username = it.lowercase().filter { c -> c.isLetterOrDigit() || c == '.' || c == '_' }.take(24)
                                usernameAvailable = null
                                usernameStatus = null
                            },
                            label = { Text("ইউনিক ইউজারনেম (Unique Username)") },
                            leadingIcon = { Icon(Icons.Rounded.AlternateEmail, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("backup_username_input")
                        )
                        OutlinedButton(
                            onClick = {
                                val u = username.trim()
                                if (u.length < 3) {
                                    usernameAvailable = false
                                    usernameStatus = "কমপক্ষে ৩ অক্ষর লিখুন।"
                                    return@OutlinedButton
                                }
                                checking = true
                                scope.launch {
                                    val avail = onCheckUsername(u)
                                    checking = false
                                    usernameAvailable = avail
                                    usernameStatus = if (avail) "@$u পাওয়া যাবে ✓" else "@$u আগেই নেওয়া হয়েছে!"
                                }
                            },
                            enabled = !checking,
                            modifier = Modifier.height(52.dp).testTag("backup_check_username_btn")
                        ) {
                            if (checking) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Check", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (!usernameStatus.isNullOrBlank()) {
                        Text(
                            text = usernameStatus.orEmpty(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (usernameAvailable == true) BrandTeal else BrandRed
                        )
                    }

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; localError = null },
                        label = { Text("পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর)") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(if (showPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = "Toggle password")
                            }
                        },
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("backup_password_input")
                    )

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; localError = null },
                        label = { Text("কনফার্ম পাসওয়ার্ড") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("backup_confirm_password_input")
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' }.take(15); localError = null },
                        label = { Text("রিকভারি ফোন নাম্বার (Phone / OTP Backup)") },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("backup_phone_input")
                    )

                    OutlinedTextField(
                        value = recoveryEmail,
                        onValueChange = { recoveryEmail = it.trim(); localError = null },
                        label = { Text("রিকভারি ইমেইল (Recovery Email Link)") },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("backup_email_input")
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrandBlue.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "নিরাপত্তা নোট: পাসওয়ার্ড এনক্রিপ্টেড (PBKDF2 হ্যাশ) অবস্থায় সংরক্ষিত থাকে। ফোন OTP ও ইমেইল ভেরিফিকেশন লিংক উভয়ই Firebase Console-এ চালু করা থাকলে অটো ভেরিফাই হবে।",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    if (!localError.isNullOrBlank()) {
                        Text(localError.orEmpty(), color = BrandRed, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            when {
                                username.trim().length < 3 -> localError = "কমপক্ষে ৩ অক্ষরের ইউজারনেম দিন।"
                                password.length < 6 -> localError = "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।"
                                password != confirmPassword -> localError = "পাসওয়ার্ড ও কনফার্ম পাসওয়ার্ড মেলেনি!"
                                phone.filter { it.isDigit() }.length < 10 -> localError = "সঠিক ফোন নাম্বার লিখুন।"
                                !recoveryEmail.contains("@") || !recoveryEmail.contains(".") -> localError = "সঠিক রিকভারি ইমেইল লিখুন।"
                                else -> onSave(username.trim(), password, confirmPassword, phone.trim(), recoveryEmail.trim())
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("backup_save_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ব্যাকআপ সেভ করে এগিয়ে যান",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }

                    if (!isMandatoryGate && onBack != null) {
                        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                            Text("পরে করবো")
                        }
                    }
                }
            }
        }
    }
}
