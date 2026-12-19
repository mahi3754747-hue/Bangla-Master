package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkAuthHeader
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.StatusLive
import com.example.ui.theme.SunsetOrange

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSignUpMode by remember { mutableStateOf(false) }
    var agreedTerms by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkAuthHeader)
    ) {
        // Dark Header matching screenshot 1 & 3
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = if (isSignUpMode) Alignment.CenterHorizontally else Alignment.Start
        ) {
            if (isSignUpMode) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = { isSignUpMode = false },
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to sign in",
                            tint = Color.White
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bangla_master_icon_1797635256879),
                        contentDescription = "Bangla Master",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "Bangla Master",
                        color = AmberGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Spacer(Modifier.height(18.dp))
            }

            Text(
                text = if (isSignUpMode) "Let's Start" else "Welcome Back",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp
                ),
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isSignUpMode) "Create an account" else "Sign in to your account",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD0D4DE)
            )
            Spacer(Modifier.height(if (isSignUpMode) 24.dp else 44.dp))
        }

        // White rounded bottom sheet matching screenshots 1 & 3
        Surface(
            color = CardWhite,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isSignUpMode) "Sign Up" else "Sign In",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = LightTextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isSignUpMode) {
                        "Continue with your Google account to create your Bangla Master gamer profile instantly."
                    } else {
                        "Secure tournament access powered by Google Sign-In. No extra password needed."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = LightTextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(22.dp))

                // Feature assurance rows matching clean card feel
                InfoFeaturePill(
                    icon = Icons.Filled.Security,
                    text = "Safe Cloud Wallet & Room ID Sync"
                )
                Spacer(Modifier.height(10.dp))
                InfoFeaturePill(
                    icon = Icons.Filled.CheckCircle,
                    text = "Edit Username, Mobile & FF UID inside My Profile"
                )
                Spacer(Modifier.height(18.dp))

                if (isSignUpMode) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { agreedTerms = !agreedTerms }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = agreedTerms,
                            onCheckedChange = { agreedTerms = it },
                            colors = CheckboxDefaults.colors(checkedColor = DarkAuthHeader)
                        )
                        Text(
                            text = "I agree to the Terms and Conditions and Privacy Policy",
                            style = MaterialTheme.typography.bodySmall,
                            color = LightTextPrimary
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }

                if (errorMessage != null) {
                    Surface(
                        color = StatusLive.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = StatusLive,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }

                // Dark pill primary button matching screenshots 1 & 3
                Button(
                    onClick = {
                        if (isSignUpMode && !agreedTerms) {
                            errorMessage = "Please agree to the Terms and Conditions first."
                            return@Button
                        }
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkAuthHeader,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (isSignUpMode) "Create Account with Google" else "Sign In with Google",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                if (!isSignUpMode) {
                    Spacer(Modifier.height(16.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "পাসওয়ার্ড ভুলে গেলে এখানে ক্লিক করুন",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = SunsetOrange,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .clickable { showForgotDialog = true }
                                .padding(vertical = 6.dp)
                                .testTag("forgot_password_bengali_link")
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
                Text(
                    text = if (isSignUpMode) "Already have an account? Sign In" else "I'm a new user. Register",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = LightTextPrimary,
                    modifier = Modifier
                        .clickable {
                            errorMessage = null
                            isSignUpMode = !isSignUpMode
                        }
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                        .testTag("auth_mode_toggle")
                )
            }
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            containerColor = CardWhite,
            icon = {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = SunsetOrange)
            },
            title = {
                Text(
                    text = "পাসওয়ার্ড সহায়তা",
                    color = LightTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Bangla Master অ্যাপে নিরাপদ Google Sign-In ব্যবহার করা হয়। আপনার পাসওয়ার্ড Google অ্যাকাউন্ট দ্বারা পরিচালিত হয় — আলাদা পাসওয়ার্ডের প্রয়োজন নেই। প্রয়োজনে Google অ্যাকাউন্ট সেটিংস থেকে পাসওয়ার্ড রিসেট করুন।",
                    color = LightTextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("ঠিক আছে", color = SunsetOrange, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun InfoFeaturePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Surface(
        color = Color(0xFFF5F6FA),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, LightBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = SunsetOrange, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(text, style = MaterialTheme.typography.bodySmall, color = LightTextPrimary)
        }
    }
}
