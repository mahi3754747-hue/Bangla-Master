package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TournamentCatalog
import com.example.data.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSoftBg
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkCard
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.LightBg
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.StatusBronze
import com.example.ui.theme.StatusSilver
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LeaderboardScreen(
    profile: UserProfile?,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tabs = listOf("এই মাস", "বিজয়ী ইতিহাস", "সর্বকালের")
    var selectedTab by remember { mutableIntStateOf(0) }
    var howItWorksExpanded by remember { mutableStateOf(false) }

    val entries = remember(selectedTab) { TournamentCatalog.leaderboardFor(selectedTab) }
    val prizeChunks = remember { TournamentCatalog.prizeTiers.chunked(5) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBg)
            .navigationBarsPadding()
    ) {
        // Dark Header + 3 Orange-Underlined Tabs
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkCard)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("leaderboard_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text(
                    text = "লিডারবোর্ড",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { index, title ->
                    val active = selectedTab == index
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = index }
                            .padding(top = 8.dp)
                            .testTag("leaderboard_tab_$index"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = title,
                            color = if (active) SunsetOrange else TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(if (active) SunsetOrange else Color.Transparent)
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Orange-red gradient prize banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(SunsetOrange, FlameOrange, Color(0xFFD84315))
                            ),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(color = Color.White.copy(alpha = 0.22f), shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = "চলতি মাস • বাকি ১৩ দিন",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text("ডিসেম্বর ২০২৬", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("মোট পুরস্কার ৳1,000", color = Color(0xFFFFF3E0), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFFE082),
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }
            }

            // User status card
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = profile?.displayName?.ifBlank { "Your Rank" } ?: "Your Rank",
                                color = LightTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "পেইড ম্যাচ খেলে টপ ১০-এ জায়গা করে নিন",
                                color = LightTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Surface(color = AmberSoftBg, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = "${profile?.totalMatches ?: 0L} ম্যাচ",
                                color = SunsetOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Expandable "লিডারবোর্ড কিভাবে কাজ করে?" accordion
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { howItWorksExpanded = !howItWorksExpanded }
                        .testTag("leaderboard_how_it_works")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "লিডারবোর্ড কিভাবে কাজ করে?",
                                color = LightTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Icon(
                                imageVector = if (howItWorksExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = LightTextSecondary
                            )
                        }
                        AnimatedVisibility(visible = howItWorksExpanded) {
                            Text(
                                text = "প্রতি মাসে সবচেয়ে বেশি পেইড ম্যাচ খেলা শীর্ষ ১০ জন খেলোয়াড় স্বয়ংক্রিয়ভাবে বোনাস প্রাইজ পান। ফ্রি ম্যাচ লিডারবোর্ডে গণনা করা হয় না।",
                                color = LightTextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }

            // 5x2 পুরস্কার তালিকা grid
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "পুরস্কার তালিকা",
                            color = LightTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        prizeChunks.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                row.forEach { (rankLabel, prize) ->
                                    Surface(
                                        color = AmberSoftBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(rankLabel, color = LightTextSecondary, fontSize = 10.sp, textAlign = TextAlign.Center)
                                            Text(prize, color = SunsetOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Ranked Player Cards
            items(entries, key = { "${selectedTab}_${it.rank}" }) { entry ->
                val medalColor = when (entry.rank) {
                    1 -> AmberGold
                    2 -> StatusSilver
                    3 -> StatusBronze
                    else -> Color(0xFFECEFF6)
                }
                val medalTextColor = if (entry.rank <= 3) Color.White else LightTextPrimary

                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(medalColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = entry.rank.toString(),
                                color = medalTextColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.name, color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "${entry.paidMatches} ম্যাচ • ৳${entry.winningsBdt} জিতেছে",
                                color = LightTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Surface(
                            color = AmberSoftBg,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "৳${entry.rewardPrizeBdt}",
                                color = Color(0xFFB45309),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
