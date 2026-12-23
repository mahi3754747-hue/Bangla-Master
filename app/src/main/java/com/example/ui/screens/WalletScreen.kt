package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import com.example.ui.components.premiumCardEntrance
import com.example.data.UserProfile
import com.example.ui.components.formatBdt
import com.example.ui.components.primeGlowBorder
import com.example.ui.components.primeShimmerSweep
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.SunsetOrange

@Composable
fun WalletScreen(
    profile: UserProfile?,
    onBack: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSupportGuideClick: () -> Unit
) {
    BackHandler(onBack = onBack)

    val availableBalance = profile?.walletBalance ?: 0L
    val depositedBalance = profile?.depositBalance ?: 0L
    val winningBalance = profile?.winningBalance ?: 0L

    val animAvailable by animateIntAsState(
        targetValue = availableBalance.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "wallet_anim_total"
    )
    val animDeposited by animateIntAsState(
        targetValue = depositedBalance.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "wallet_anim_dep"
    )
    val animWinning by animateIntAsState(
        targetValue = winningBalance.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
        animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing),
        label = "wallet_anim_win"
    )

    val walletInf = rememberInfiniteTransition(label = "wallet_holo")
    val auroraShift by walletInf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
        label = "aurora_shift"
    )
    val orbDrift by walletInf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "orb_drift"
    )

    val bg = MaterialTheme.colorScheme.background
    val cardColor = MaterialTheme.colorScheme.surface
    val onCard = MaterialTheme.colorScheme.onSurface
    val onCardMuted = MaterialTheme.colorScheme.onSurfaceVariant
    val dividerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("wallet_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = onCard)
            }
            Text(
                text = "My Wallet",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = onCard
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Ultra-Premium Holographic Animated Gaming Debit Card (Zero Bounce — Pure Fluid Glow)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(206.dp)
                        .premiumCardEntrance(delayMillis = 0, durationMillis = 480)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF0F172A),
                                    Color(0xFF312E81),
                                    Color(0xFF5B21B6),
                                    Color(0xFF065F46)
                                ),
                                start = Offset(auroraShift * 260f, 0f),
                                end = Offset(900f - auroraShift * 220f, 520f)
                            )
                        )
                        .primeShimmerSweep(
                            durationMillis = 2500,
                            pauseFraction = 0.25f,
                            shimmerAlpha = 0.42f,
                            cornerRadius = 24.dp
                        )
                        .primeGlowBorder(
                            borderWidth = 1.9.dp,
                            cornerRadius = 24.dp,
                            colors = listOf(Color(0xFFFDE047), Color(0xFF34D399), Color(0xFFA78BFA), Color(0xFF38BDF8), Color(0xFFFDE047))
                        )
                ) {
                    // Ambient drifting holographic light orbs inside the card
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF34D399).copy(alpha = 0.34f), Color.Transparent),
                                center = Offset(size.width * (0.18f + 0.55f * orbDrift), size.height * 0.25f),
                                radius = size.width * 0.45f
                            ),
                            center = Offset(size.width * (0.18f + 0.55f * orbDrift), size.height * 0.25f),
                            radius = size.width * 0.45f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFA78BFA).copy(alpha = 0.36f), Color.Transparent),
                                center = Offset(size.width * (0.85f - 0.5f * orbDrift), size.height * 0.85f),
                                radius = size.width * 0.42f
                            ),
                            center = Offset(size.width * (0.85f - 0.5f * orbDrift), size.height * 0.85f),
                            radius = size.width * 0.42f
                        )
                        // Subtle geometric credit-card sheen curves
                        drawCircle(
                            color = Color.White.copy(alpha = 0.05f),
                            radius = size.height * 0.9f,
                            center = Offset(size.width * 0.92f, size.height * 0.05f)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .width(40.dp)
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(
                                            Brush.linearGradient(listOf(Color(0xFFFEF08A), AmberGold, Color(0xFFD97706)))
                                        )
                                        .primeShimmerSweep(durationMillis = 1900, shimmerAlpha = 0.65f, cornerRadius = 7.dp)
                                        .border(0.8.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(7.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Icon(
                                    imageVector = Icons.Filled.Wifi,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Bangla Master", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp)
                                Text("PRO WALLET", color = Color(0xFFFDE68A), fontSize = 10.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Column {
                            Text("Available Balance", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            Text(
                                text = formatBdt(animAvailable.toLong()),
                                color = Color.White,
                                fontSize = 35.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("••••   ••••   ••••   2026", color = Color.White.copy(alpha = 0.85f), fontSize = 13.5.sp, letterSpacing = 1.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("VALID THRU", color = Color.White.copy(alpha = 0.68f), fontSize = 8.sp)
                                    Text("12/30", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Surface(
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.border(0.8.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                ) {
                                    Text(
                                        text = "ELITE",
                                        color = Color(0xFFFDE047),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Theme-aware Split DEPOSITED | WINNING card with animated balance counters
            item {
                val totalForRatio = (depositedBalance + winningBalance).coerceAtLeast(1L).toFloat()
                val winRatio = (winningBalance / totalForRatio).coerceIn(0f, 1f)
                Surface(
                    color = cardColor,
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .premiumCardEntrance(delayMillis = 80)
                        .clip(RoundedCornerShape(20.dp))
                        .primeShimmerSweep(durationMillis = 3400, pauseFraction = 0.52f, shimmerAlpha = 0.22f, cornerRadius = 20.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("DEPOSITED", color = onCardMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(formatBdt(animDeposited.toLong()), color = onCard, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(44.dp)
                                    .background(dividerColor)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("WINNING", color = onCardMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(formatBdt(animWinning.toLong()), color = EmeraldAction, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        // Sleek bottom balance ratio shimmer bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(DeepIndigo.copy(alpha = 0.2f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(winRatio.coerceAtLeast(0.06f))
                                    .height(4.dp)
                                    .align(Alignment.CenterEnd)
                                    .background(Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF34D399))))
                            )
                        }
                    }
                }
            }

            // Shimmering Indigo + Add Money and Emerald Withdraw buttons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premiumCardEntrance(delayMillis = 140),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onAddMoneyClick,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepIndigo, contentColor = Color.White),
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .primeShimmerSweep(durationMillis = 2400, pauseFraction = 0.30f, shimmerAlpha = 0.42f, cornerRadius = 26.dp)
                            .primeGlowBorder(borderWidth = 1.dp, cornerRadius = 26.dp, colors = listOf(Color(0xFF818CF8), Color(0xFFC084FC), Color(0xFF818CF8)))
                            .testTag("wallet_add_money_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Money", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onWithdrawClick,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction, contentColor = Color.White),
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .primeShimmerSweep(durationMillis = 2600, pauseFraction = 0.32f, shimmerAlpha = 0.40f, cornerRadius = 26.dp)
                            .primeGlowBorder(borderWidth = 1.dp, cornerRadius = 26.dp, colors = listOf(Color(0xFF34D399), Color(0xFFA7F3D0), Color(0xFF34D399)))
                            .testTag("wallet_withdraw_button")
                    ) {
                        Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Withdraw", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Theme-aware Quick Actions card
            item {
                Surface(
                    color = cardColor,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .premiumCardEntrance(delayMillis = 200)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Quick Actions", color = onCard, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onHistoryClick() }
                                .padding(vertical = 8.dp)
                                .testTag("wallet_history_action"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(DeepIndigo.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Transaction History", color = onCard, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("View all deposits, entries & payouts", color = onCardMuted, fontSize = 12.sp)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = onCardMuted)
                        }
                    }
                }
            }

            // Theme-aware Learn and Support card
            item {
                Surface(
                    color = cardColor,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .premiumCardEntrance(delayMillis = 260)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Learn and Support", color = onCard, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(8.dp))
                        SupportRow(
                            title = "How to Add Money",
                            subtitle = "কিভাবে টাকা অ্যাড করবেন",
                            onClick = onSupportGuideClick
                        )
                        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(vertical = 6.dp))
                        SupportRow(
                            title = "How to Join a Match",
                            subtitle = "কিভাবে ম্যাচে জয়েন করবেন",
                            onClick = onSupportGuideClick
                        )
                        HorizontalDivider(color = dividerColor, modifier = Modifier.padding(vertical = 6.dp))
                        SupportRow(
                            title = "How to Join a Room",
                            subtitle = "কিভাবে রুমে জয়েন করবেন",
                            onClick = onSupportGuideClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val onCard = MaterialTheme.colorScheme.onSurface
    val onCardMuted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(SunsetOrange.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.PlayCircleOutline, contentDescription = null, tint = SunsetOrange, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = onCard, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = onCardMuted, fontSize = 12.sp)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = onCardMuted)
    }
}
