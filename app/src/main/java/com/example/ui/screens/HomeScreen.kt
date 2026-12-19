package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameCategory
import com.example.data.MatchRegistration
import com.example.data.Tournament
import com.example.data.TournamentCatalog
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.TournamentCard
import com.example.ui.components.formatBdt
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkElevated
import com.example.ui.theme.DarkShell
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    registrations: List<MatchRegistration>,
    marqueeText: String,
    onCategoryClick: (GameCategory) -> Unit,
    onTournamentClick: (Tournament) -> Unit,
    onOpenTopUp: () -> Unit,
    onOpenVideoPromo: () -> Unit,
    onOpenLeaderboard: () -> Unit
) {
    var showIdBuySaleSheet by remember { mutableStateOf(false) }
    val joinedIds = remember(registrations) { registrations.map { it.tournamentId }.toSet() }
    val heroSlides = remember {
        listOf(
            Triple("Bangla Master Grand Cup", "ডেইলি কাস্টম টুর্নামেন্টে অংশ নিন • ৳5,000 প্রাইজ পুল", R.drawable.img_hero_arena_1797635257376),
            Triple("কম দামে ডায়মন্ড টপ আপ", "BD UID-তে ইনস্ট্যান্ট ডেলিভারি ও নিরাপদ পেমেন্ট", R.drawable.img_trophy_banner_1797635258529),
            Triple("ভিডিও প্রমোশন অফার", "ভিডিও বানিয়ে সর্বোচ্চ ৳১,০০০ পর্যন্ত আয় করুন!", R.drawable.img_mode_cs_1797635257069)
        )
    }
    val pagerState = rememberPagerState(pageCount = { heroSlides.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4200L)
            val next = (pagerState.currentPage + 1) % heroSlides.size
            pagerState.animateScrollToPage(next)
        }
    }

    val modeRows = remember { GameCategory.entries.chunked(2) }
    val featuredMatches = remember { TournamentCatalog.tournaments.filter { it.isFeatured } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkShell),
        contentPadding = PaddingValues(bottom = 92.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Auto-scrolling Hero Carousel + orange indicator dots
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    pageSpacing = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val (title, subtitle, imageRes) = heroSlides[page]
                    Surface(
                        onClick = {
                            when (page) {
                                1 -> onOpenTopUp()
                                2 -> onOpenVideoPromo()
                                else -> onOpenLeaderboard()
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = imageRes),
                                contentDescription = title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Black.copy(alpha = 0.78f),
                                                Color.Black.copy(alpha = 0.25f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(16.dp)
                            ) {
                                Surface(
                                    color = SunsetOrange,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = when (page) {
                                            1 -> "TOP UP"
                                            2 -> "NEW OFFER"
                                            else -> "LIVE CUP"
                                        },
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = title,
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = subtitle,
                                    color = Color(0xFFE0E4F0),
                                    fontSize = 12.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(heroSlides.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 20.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) SunsetOrange else TextMuted.copy(alpha = 0.5f))
                        )
                    }
                }
            }
        }

        // Scrolling Orange Bengali Marquee Ticker
        item {
            Surface(
                color = Color(0xFF281A10),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SunsetOrange.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clickable { onOpenTopUp() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = "Announcement",
                        tint = FlameOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "$marqueeText   •   $marqueeText   •   ",
                        color = Color(0xFFFFB74D),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        modifier = Modifier
                            .weight(1f)
                            .basicMarquee()
                    )
                }
            }
        }

        // FF ID Buy & Sale Promo Banner Card
        item {
            Surface(
                onClick = { showIdBuySaleSheet = true },
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, DeepIndigo.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .testTag("ff_id_buy_sale_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF261E4A), Color(0xFF3E1C47))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AmberGold.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = "FF ID Buy & Sale",
                            tint = AmberGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FF ID Buy & Sale",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "নিরাপদ অ্যাডমিন ডিলের মাধ্যমে আইডি কেনা-বেচা",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD5DAF0),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = SunsetOrange,
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Click Here",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2-Column Game Mode Grid with White Footer Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Free Fire Matches",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "Leaderboard >",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = AmberGold,
                    modifier = Modifier
                        .clickable { onOpenLeaderboard() }
                        .padding(vertical = 4.dp, horizontal = 6.dp)
                        .testTag("home_leaderboard_link")
                )
            }
        }

        items(modeRows) { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { category ->
                    GameModeCard(
                        category = category,
                        onClick = { onCategoryClick(category) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        // Featured Live Matches Preview
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hot Matches",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                LivePulseBadge("OPEN NOW")
            }
        }

        items(featuredMatches, key = { it.id }) { match ->
            Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                TournamentCard(
                    tournament = match,
                    isJoined = joinedIds.contains(match.id),
                    onClick = { onTournamentClick(match) }
                )
            }
        }
    }

    if (showIdBuySaleSheet) {
        FfIdBuySaleSheet(onDismiss = { showIdBuySaleSheet = false })
    }
}

@Composable
private fun GameModeCard(
    category: GameCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageRes = TournamentCatalog.bannerResFor(category)
    val badgeColor = when (category) {
        GameCategory.BR_MATCH -> SunsetOrange
        GameCategory.CLASH_SQUAD -> DeepIndigo
        GameCategory.CS_2V2 -> Color(0xFF00897B)
        GameCategory.CS_1V1 -> Color(0xFFD81B60)
        GameCategory.LONE_WOLF -> Color(0xFF8E24AA)
        GameCategory.FREE_MATCH -> Color(0xFF2E7D32)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = CardWhite,
        shadowElevation = 4.dp,
        modifier = modifier.testTag("mode_card_${category.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = category.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                            )
                        )
                )
                Surface(
                    color = badgeColor,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = category.title.uppercase(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardWhite)
                    .padding(horizontal = 10.dp, vertical = 9.dp)
            ) {
                Text(
                    text = category.title,
                    color = LightTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.matchesCountLabel,
                    color = LightTextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FfIdBuySaleSheet(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "FF ID Buy & Sale",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = AmberGold
            )
            Text(
                text = "নিরাপদভাবে Free Fire অ্যাকাউন্ট কেনা বা বিক্রি করার জন্য সবসময় ভেরিফায়েড অ্যাডমিন মিডলম্যান ব্যবহার করুন।",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Surface(
                color = DarkElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("১. কখনোই অ্যাডমিন ছাড়া সরাসরি টাকা পাঠাবেন না।", color = TextPrimary, fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("২. আইডির স্ক্রিনশট, লেভেল এবং বাইন্ডিং (FB/Google) যাচাই করুন।", color = TextPrimary, fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Storefront, contentDescription = null, tint = SunsetOrange, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("৩. ভেরিফায়েড লিস্ট ও ডিলের জন্য সাপোর্ট টিমে মেসেজ দিন।", color = TextPrimary, fontSize = 13.sp)
                    }
                }
            }
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = SunsetOrange, contentColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("ঠিক আছে", fontWeight = FontWeight.Bold)
            }
        }
    }
}
