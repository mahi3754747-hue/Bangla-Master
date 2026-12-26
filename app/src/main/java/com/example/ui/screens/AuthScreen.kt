package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.checkPendingGoogleAuthResult
import com.example.auth.onGoogleBrowserSignInClicked
import com.example.auth.onGoogleSignInClicked
import com.example.ui.components.LiquidGlassSkyBackground
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalBmSkySettings

/**
 * Auth Screen matching Video 2 (0:03–0:13):
 * Glowing electric-cyan bordered dark slate card with an animated diagonal cyan/teal shutter
 * sweeping smoothly between Login ("WELCOME BACK!") and Register ("WELCOME!").
 * Keeps mandatory Google Sign-In via CredentialManager + browser fallback, plus animated
 * backup credential setup & recovery preview on the Register panel.
 */
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val skySettings = LocalBmSkySettings.current

    var selectedMode by remember { mutableIntStateOf(0) } // 0 = Login, 1 = Register
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val cyan = Color(0xFF00F5FF)
    val tealDark = Color(0xFF044E5E)
    val tealBright = Color(0xFF0891B2)
    val cardDark = Color(0xFF0B1424)

    // 0f = Login shutter position, 1f = Register shutter position (sweeps diagonally)
    val shutterSweep by animateFloatAsState(
        targetValue = if (selectedMode == 0) 0f else 1f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessLow),
        label = "auth_diagonal_shutter"
    )

    LaunchedEffect(Unit) {
        checkPendingGoogleAuthResult(
            onAuthSuccess = onAuthSuccess,
            onAuthError = { msg -> errorMessage = msg }
        )
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Subtle live night/day sky behind auth with dark cinematic veil
        LiquidGlassSkyBackground(sky = skySettings.copy(isDark = true))
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF040916).copy(alpha = 0.72f),
                            Color(0xFF071124).copy(alpha = 0.82f),
                            Color(0xFF040812).copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Official glowing BM emblem above the card
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .shadow(16.dp, RoundedCornerShape(16.dp), ambientColor = cyan, spotColor = cyan)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.8.dp, cyan, RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bm_official_logo),
                        contentDescription = "Bangla Master Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "BANGLA",
                            fontFamily = DisplayFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "MASTER",
                            fontFamily = DisplayFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Light,
                            color = cyan,
                            letterSpacing = 1.2.sp
                        )
                    }
                    Text(
                        text = "Free Fire টুর্নামেন্ট ও AI কোচিং",
                        fontSize = 11.5.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            // Neon Cyan Diagonal-Split Auth Card (Video 2 centerpiece)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = cyan.copy(alpha = 0.55f),
                        spotColor = cyan.copy(alpha = 0.55f)
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .background(cardDark)
                    .border(
                        width = 1.8.dp,
                        brush = Brush.linearGradient(
                            listOf(cyan, Color(0xFF0EA5E9), cyan.copy(alpha = 0.65f))
                        ),
                        shape = RoundedCornerShape(26.dp)
                    )
            ) {
                // Animated sweeping diagonal cyan/teal shutter header
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                ) {
                    val w = size.width
                    val h = size.height
                    val leftCut = h * (0.31f - shutterSweep * 0.14f)
                    val rightCut = h * (0.17f + shutterSweep * 0.14f)

                    val shutterPath = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, rightCut)
                        lineTo(0f, leftCut)
                        close()
                    }
                    drawPath(
                        path = shutterPath,
                        brush = Brush.linearGradient(
                            colors = listOf(tealDark, tealBright, cyan.copy(alpha = 0.85f)),
                            start = androidx.compose.ui.geometry.Offset(if (shutterSweep < 0.5f) 0f else w, 0f),
                            end = androidx.compose.ui.geometry.Offset(if (shutterSweep < 0.5f) w else 0f, h * 0.34f)
                        )
                    )

                    // Subtle glowing diagonal laser divider
                    drawLine(
                        color = cyan.copy(alpha = 0.8f),
                        start = androidx.compose.ui.geometry.Offset(0f, leftCut),
                        end = androidx.compose.ui.geometry.Offset(w, rightCut),
                        strokeWidth = 3f
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Shutter Headline animated swap (WELCOME BACK! <-> WELCOME!)
                    AnimatedContent(
                        targetState = selectedMode,
                        transitionSpec = {
                            val dir = if (targetState > initialState) 1 else -1
                            (fadeIn(tween(260)) + slideInHorizontally(tween(320)) { dir * it / 3 }) togetherWith
                                (fadeOut(tween(180)) + slideOutHorizontally(tween(240)) { -dir * it / 3 })
                        },
                        label = "auth_headline"
                    ) { mode ->
                        Column(
                            horizontalAlignment = if (mode == 0) Alignment.Start else Alignment.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 18.dp, top = 4.dp)
                        ) {
                            Text(
                                text = if (mode == 0) "WELCOME\nBACK!" else "WELCOME!",
                                fontFamily = DisplayFontFamily,
                                fontSize = 26.sp,
                                lineHeight = 29.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 1.sp,
                                textAlign = if (mode == 0) TextAlign.Start else TextAlign.End
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (mode == 0) {
                                    "আপনার Google অ্যাকাউন্টে লগইন করুন"
                                } else {
                                    "নতুন অ্যাকাউন্ট খুলে ৳100 বোনাস পান!"
                                },
                                fontSize = 12.sp,
                                color = Color(0xFFE0F2FE),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    // Login / Register Segmented Toggle inside card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(1.dp, cyan.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .padding(4.dp)
                    ) {
                        AuthModeTab(
                            label = "Login / লগইন",
                            selected = selectedMode == 0,
                            accent = cyan,
                            onClick = { selectedMode = 0; errorMessage = null },
                            modifier = Modifier.weight(1f).testTag("auth_tab_login")
                        )
                        AuthModeTab(
                            label = "Register / নতুন",
                            selected = selectedMode == 1,
                            accent = cyan,
                            onClick = { selectedMode = 1; errorMessage = null },
                            modifier = Modifier.weight(1f).testTag("auth_tab_register")
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // Animated panel body switching between Login & Register + Backup Setup Preview
                    AnimatedContent(
                        targetState = selectedMode,
                        transitionSpec = {
                            val dir = if (targetState > initialState) 1 else -1
                            (fadeIn(tween(260)) + slideInHorizontally(tween(320)) { dir * it / 2 }) togetherWith
                                (fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -dir * it / 2 }) using
                                SizeTransform(clip = false)
                        },
                        label = "auth_body_panel"
                    ) { mode ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (mode == 0) {
                                // LOGIN PANEL: Feature chips + secure Google login guidance
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AuthDarkChip(Icons.Rounded.AutoAwesome, "6 AI Coaches", cyan, Modifier.weight(1f))
                                    AuthDarkChip(Icons.Rounded.Casino, "Daily Spin", Color(0xFF34D399), Modifier.weight(1f))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AuthDarkChip(Icons.Rounded.Verified, "Pro Badges", Color(0xFFFBBF24), Modifier.weight(1f))
                                    AuthDarkChip(Icons.Rounded.HeadsetMic, "Live Support", Color(0xFFF472B6), Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(2.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = cyan.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, cyan.copy(alpha = 0.2f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Security, contentDescription = null, tint = cyan, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Google অ্যাকাউন্ট দিয়ে নিরাপদে লগইন করুন। পাসওয়ার্ড কখনো শেয়ার করবেন না।",
                                            fontSize = 11.5.sp,
                                            color = Color(0xFFCBD5E1),
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            } else {
                                // REGISTER PANEL: Animated Backup & Recovery setup preview
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(1.dp, cyan.copy(alpha = 0.28f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Text(
                                            text = "Google সাইন-ইনের পরের ধাপে সেটআপ করুন:",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = cyan
                                        )
                                        BackupStepRow(Icons.Rounded.AlternateEmail, "ইউনিক ইউজারনেম (Live availability check)")
                                        BackupStepRow(Icons.Rounded.Lock, "ব্যাকআপ পাসওয়ার্ড (PBKDF2 এনক্রিপ্টেড)")
                                        BackupStepRow(Icons.Rounded.Phone, "রিকভারি ফোন নাম্বার ও ইমেইল ভেরিফিকেশন")
                                    }
                                }
                                Text(
                                    text = "নিরাপত্তার জন্য নতুন অ্যাকাউন্ট Google Sign-In দিয়ে যাচাই হবে; এরপর ইউজারনেম, ব্যাকআপ লগইন তথ্য ও অ্যাপ রুলস স্বাক্ষর সম্পন্ন করবেন।",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF94A3B8),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFEF4444).copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = Color(0xFFFCA5A5),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Primary Neon Cyan Google Sign-In Button
                    Button(
                        onClick = {
                            if (isLoading) return@Button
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
                                onAuthCancelled = {
                                    isLoading = false
                                },
                                scope = scope
                            )
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cyan,
                            contentColor = Color(0xFF04131E)
                        ),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color(0xFF04131E),
                                strokeWidth = 2.4.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF04131E)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "G",
                                    color = cyan,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (selectedMode == 0) {
                                    "Login with Google"
                                } else {
                                    "Sign Up with Google"
                                },
                                fontFamily = DisplayFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = {
                            if (isLoading) return@OutlinedButton
                            errorMessage = null
                            isLoading = true
                            onGoogleBrowserSignInClicked(
                                context = context,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                }
                            )
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, cyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("google_browser_sign_in_button")
                    ) {
                        Text(
                            text = "Browser দিয়ে Google Login (বিকল্প)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = cyan
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = if (selectedMode == 0) {
                            "নতুন অ্যাকাউন্ট খুলতে চান? Register ট্যাবে চাপুন"
                        } else {
                            "আগে থেকেই অ্যাকাউন্ট আছে? Login ট্যাবে চাপুন"
                        },
                        fontSize = 11.5.sp,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedMode = if (selectedMode == 0) 1 else 0; errorMessage = null }
                            .padding(horizontal = 10.dp, vertical = 12.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "v${BuildConfig.VERSION_NAME} • Secured by Google Sign-In",
                fontSize = 11.sp,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.18f) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) accent.copy(alpha = 0.7f) else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (selected) accent else Color(0xFF94A3B8),
            maxLines = 1
        )
    }
}

@Composable
private fun AuthDarkChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(7.dp))
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFE2E8F0),
            maxLines = 1
        )
    }
}

@Composable
private fun BackupStepRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 11.5.sp, color = Color(0xFFE2E8F0))
    }
}
