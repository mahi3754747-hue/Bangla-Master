package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.DefaultPresets
import com.example.data.GameModeDoc
import com.example.data.TournamentDoc
import com.example.data.TutorialVideoItem
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalBmIsDark
import com.example.ui.theme.LocalBmLanguage
import com.example.ui.theme.tr
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    modes: List<GameModeDoc>,
    tournaments: List<TournamentDoc>,
    tutorials: List<TutorialVideoItem>,
    winnersTickerText: String,
    spinReady: Boolean,
    spinEnabled: Boolean,
    bottomPadding: PaddingValues,
    onModeClick: (GameModeDoc) -> Unit,
    onDailySpinClick: () -> Unit,
    onAiHubClick: () -> Unit,
    onTopUpClick: () -> Unit
) {
    val context = LocalContext.current
    val isDark = LocalBmIsDark.current
    val lang = LocalBmLanguage.current

    val pagerItems = tutorials.ifEmpty { com.example.data.TutorialsConfig.defaultItems() }
    val pagerState = rememberPagerState(pageCount = { pagerItems.size })

    LaunchedEffect(pagerItems.size) {
        if (pagerItems.size > 1) {
            while (true) {
                delay(4200)
                val next = (pagerState.currentPage + 1) % pagerItems.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 92.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Hero Tutorial Video Carousel matching screenshot 3
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(186.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) { page ->
                    val item = pagerItems[page]
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable {
                                if (item.videoUrl.startsWith("http")) {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(item.videoUrl))
                                        )
                                    }
                                }
                            }
                            .testTag("hero_tutorial_card_$page")
                    ) {
                        if (item.thumbnailUrl.isNotBlank()) {
                            AsyncImage(
                                model = item.thumbnailUrl,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = DefaultPresets.drawableForPreset(item.presetKey)),
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Rich cinematic scrim for Bengali readability
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF0A0F1E).copy(alpha = 0.85f),
                                            Color(0xFF0A0F1E).copy(alpha = 0.45f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(18.dp)
                                .fillMaxWidth(0.78f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BrandGold,
                            ) {
                                Text(
                                    text = "BANGLA MASTER",
                                    fontFamily = DisplayFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1A1200),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = item.title,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 25.sp,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.subtitle,
                                fontSize = 11.5.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFFE53935),
                                shadowElevation = 4.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "WATCH NOW",
                                        fontFamily = DisplayFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        letterSpacing = 0.8.sp
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(pagerItems.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 22.dp else 6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (active) BrandBlue
                                    else MaterialTheme.colorScheme.outline
                                )
                        )
                    }
                }
            }
        }

        // 2. Live WINNERS Marquee Ticker matching screenshot 3
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BrandBlue.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(BrandBlue)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "WINNERS",
                                fontFamily = DisplayFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrandBlue,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = winnersTickerText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier
                            .weight(1f)
                            .basicMarquee(iterations = Int.MAX_VALUE)
                    )
                }
            }
        }

        // 3. Compact Feature Launch Row: Daily Free Spin + 6 AI Coaches + Diamond Top-Up
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickFeatureCard(
                    title = tr(lang, "6 AI Coaches", "৬টি AI কোচ"),
                    subtitle = tr(lang, "Headshot & Lag", "সেটিংস ও গাইড"),
                    icon = Icons.Rounded.AutoAwesome,
                    brush = Brush.linearGradient(listOf(BrandViolet, BrandBlue)),
                    onClick = onAiHubClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_ai_hub_card")
                )
                if (spinEnabled) {
                    QuickFeatureCard(
                        title = tr(lang, "Free Spin", "ফ্রি স্পিন"),
                        subtitle = if (spinReady) tr(lang, "Ready!", "স্পিন করুন!") else tr(lang, "Claimed", "শেষ আজ"),
                        icon = Icons.Rounded.Casino,
                        brush = Brush.linearGradient(listOf(BrandTeal, Color(0xFF06B6D4))),
                        onClick = onDailySpinClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_spin_card")
                    )
                } else {
                    QuickFeatureCard(
                        title = tr(lang, "Top-Up", "ডায়মন্ড টপআপ"),
                        subtitle = tr(lang, "BD UID Instant", "ফাস্ট ডেলিভারি"),
                        icon = Icons.Rounded.Diamond,
                        brush = Brush.linearGradient(listOf(BrandGold, Color(0xFFF97316))),
                        onClick = onTopUpClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. 2-Column Tinted Game Mode Grid matching screenshot 3
        val rows = modes.chunked(2)
        items(rows.size) { rowIdx ->
            val pair = rows[rowIdx]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { mode ->
                    val matchCount = tournaments.count { it.modeId == mode.id }
                    GameModeCard(
                        mode = mode,
                        matchCount = matchCount,
                        isDark = isDark,
                        onClick = { onModeClick(mode) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun QuickFeatureCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    brush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 3.dp,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .background(brush)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun GameModeCard(
    mode: GameModeDoc,
    matchCount: Int,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val footerBg = if (isDark) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        DefaultPresets.lightCardTint(mode.accentIndex)
    }
    val countColor = if (isDark) {
        BrandBlue
    } else {
        DefaultPresets.lightCountColor(mode.accentIndex)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("mode_card_${mode.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .background(Color(0xFF0F172A))
            ) {
                if (mode.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = mode.imageUrl,
                        contentDescription = mode.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = DefaultPresets.drawableForPreset(mode.presetKey)),
                        contentDescription = mode.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(footerBg)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = mode.title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$matchCount matches found",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = countColor,
                    maxLines = 1
                )
            }
        }
    }
}
