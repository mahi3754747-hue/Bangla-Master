package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.FreeMatchTicketDoc
import com.example.data.GiftBoxDoc
import com.example.ui.components.primeShimmerSweep
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dedicated User Panel "Gift" screen — collects ALL incoming Mystery Gift Boxes & Free Match Tickets
 * with rich shake/glow/burst opening animations.
 */
@Composable
fun GiftsScreen(
    giftBoxes: List<GiftBoxDoc>,
    freeTickets: List<FreeMatchTicketDoc>,
    isBusy: Boolean,
    onOpenGiftBox: (GiftBoxDoc, (String) -> Unit) -> Unit,
    onOpenRewards: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var revealDialogText by remember { mutableStateOf<String?>(null) }
    var revealDialogTitle by remember { mutableStateOf("অভিনন্দন!") }
    val unopenedBoxes = remember(giftBoxes) { giftBoxes.filter { !it.opened } }
    val openedBoxes = remember(giftBoxes) { giftBoxes.filter { it.opened } }
    val activeTickets = remember(freeTickets) { freeTickets.filter { !it.used } }
    val usedTickets = remember(freeTickets) { freeTickets.filter { it.used } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleSubHeader(title = "Gift (গিফট বক্স ও টিকেট)", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Animated Gift Hero Summary Banner
            item {
                val pulse by rememberInfiniteTransition(label = "gift_hero_pulse").animateFloat(
                    initialValue = 0.97f,
                    targetValue = 1.03f,
                    animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                    label = "hero_scale"
                )
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF4C1D95), BrandPink, Color(0xFFF59E0B))
                                )
                            )
                            .primeShimmerSweep(durationMillis = 2400, pauseFraction = 0.28f, shimmerAlpha = 0.36f, cornerRadius = 24.dp)
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .scale(if (unopenedBoxes.isNotEmpty()) pulse else 1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(1.5.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.CardGiftcard,
                                contentDescription = "Gift Box",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GIFT VAULT",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFDE68A),
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                text = "${unopenedBoxes.size}টি নতুন গিফট",
                                fontFamily = DisplayFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "${activeTickets.size}টি ফ্রি ম্যাচ টিকেট ব্যবহারযোগ্য",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            // Unopened Mystery Gift Boxes
            item {
                SectionBadgeRow("খোলার অপেক্ষায় গিফট (${unopenedBoxes.size})", BrandPink)
            }
            if (unopenedBoxes.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(6.dp))
                            Text("কোনো নতুন গিফট বক্স নেই", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text("অ্যাডমিন গিফট পাঠালে সাথে সাথে এখানে জমা হবে!", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                        }
                    }
                }
            } else {
                items(unopenedBoxes, key = { "u_${it.id}" }) { box ->
                    AnimatedGiftVaultCard(
                        box = box,
                        isBusy = isBusy,
                        onOpen = {
                            onOpenGiftBox(box) { summary ->
                                revealDialogTitle = box.title.ifBlank { "গিফট বক্স খোলা হয়েছে!" }
                                revealDialogText = summary
                            }
                        }
                    )
                }
            }

            // Active Free Match Tickets
            item {
                Spacer(Modifier.height(4.dp))
                SectionBadgeRow("ফ্রি ম্যাচ টিকেট (${activeTickets.size})", BrandTeal)
            }
            if (activeTickets.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    ) {
                        Text(
                            "কোনো অ্যাক্টিভ ফ্রি ম্যাচ টিকেট নেই। টিকেট পেলে নির্দিষ্ট ম্যাচে জয়েন করার সময় এন্ট্রি ফি ৳0 হবে!",
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(activeTickets, key = { "at_${it.id}" }) { ticket ->
                    FreeTicketVaultCard(ticket)
                }
            }

            // Opened Gift History
            if (openedBoxes.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    SectionBadgeRow("আগে খোলা গিফট (${openedBoxes.size})", MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(openedBoxes.take(15), key = { "o_${it.id}" }) { box ->
                    AnimatedGiftVaultCard(box = box, isBusy = false, onOpen = {})
                }
            }

            if (usedTickets.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    SectionBadgeRow("ব্যবহৃত টিকেট (${usedTickets.size})", MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(usedTickets.take(10), key = { "ut_${it.id}" }) { ticket ->
                    FreeTicketVaultCard(ticket)
                }
            }

            // Cross link to Rewards Screen
            item {
                Spacer(Modifier.height(4.dp))
                Surface(
                    onClick = onOpenRewards,
                    shape = RoundedCornerShape(16.dp),
                    color = BrandViolet.copy(alpha = 0.1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BrandViolet.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        .testTag("gifts_to_rewards_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = BrandViolet, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("রিওয়ার্ড ও মিশন দেখুন (Rewards)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("XP Mission ও Prize Mission ক্লেইম করতে ট্যাপ করুন।", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandGold)
                    }
                }
            }
        }
    }

    if (revealDialogText != null) {
        GiftRevealCelebrationDialog(
            title = revealDialogTitle,
            message = revealDialogText.orEmpty(),
            onDismiss = { revealDialogText = null }
        )
    }
}

@Composable
private fun SectionBadgeRow(text: String, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accent))
        Text(text, fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun AnimatedGiftVaultCard(
    box: GiftBoxDoc,
    isBusy: Boolean,
    onOpen: () -> Unit
) {
    val inf = rememberInfiniteTransition(label = "gift_card_${box.id}")
    val tilt by inf.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "gift_tilt"
    )
    val pulse by inf.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "gift_pulse"
    )
    val cardScale by animateFloatAsState(
        targetValue = if (box.opened) 1f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "gift_card_scale"
    )

    val typeLabel = when (box.rewardType.uppercase()) {
        "FREE_TICKET" -> "ফ্রি ম্যাচ টিকেট"
        "TITLE" -> "স্পেশাল টাইটেল"
        "XP" -> "+${box.amountBdt} XP বোনাস"
        else -> "ক্যাশ বোনাস গিফট"
    }
    val typeIcon = when (box.rewardType.uppercase()) {
        "FREE_TICKET" -> Icons.Rounded.ConfirmationNumber
        "TITLE" -> Icons.Rounded.WorkspacePremium
        "XP" -> Icons.Rounded.AutoAwesome
        else -> Icons.Rounded.CardGiftcard
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        shadowElevation = if (box.opened) 1.dp else 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .scale(cardScale)
    ) {
        Row(
            modifier = Modifier
                .background(
                    if (box.opened) {
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(Color(0xFFF59E0B), BrandPink, Color(0xFF7C3AED))
                        )
                    }
                )
                .border(
                    width = if (box.opened) 1.dp else 1.5.dp,
                    color = if (box.opened) MaterialTheme.colorScheme.outline.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .scale(if (box.opened) 1f else pulse)
                    .rotate(if (box.opened) 0f else tilt)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (box.opened) Color.Gray.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.24f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = typeIcon,
                    contentDescription = typeLabel,
                    tint = if (box.opened) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = box.title.ifBlank { "Mystery Gift Box" },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp,
                    color = if (box.opened) MaterialTheme.colorScheme.onSurface else Color.White
                )
                Text(
                    text = if (box.opened) "খোলা হয়েছে ✓ ($typeLabel)" else "ট্যাপ করে খুলুন • $typeLabel",
                    fontSize = 12.sp,
                    color = if (box.opened) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.92f)
                )
            }
            if (!box.opened) {
                Button(
                    onClick = onOpen,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BrandBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("open_gift_${box.id}")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = BrandBlue)
                    } else {
                        Text("Open", fontWeight = FontWeight.ExtraBold)
                    }
                }
            } else {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Opened", tint = BrandTeal, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun FreeTicketVaultCard(ticket: FreeMatchTicketDoc) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (ticket.used) 1.dp else 1.5.dp,
                color = if (ticket.used) MaterialTheme.colorScheme.outline else BrandTeal,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background((if (ticket.used) Color.Gray else BrandTeal).copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.ConfirmationNumber,
                    contentDescription = "Match Ticket",
                    tint = if (ticket.used) Color.Gray else BrandTeal,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ticket.matchTitle.ifBlank { "All Matches Free Ticket" },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (ticket.used) "ব্যবহৃত (Used)" else "ম্যাচে জয়েন করলে এন্ট্রি ফি ফ্রি (৳0)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (ticket.used) MaterialTheme.colorScheme.onSurfaceVariant else BrandTeal
                )
            }
            if (!ticket.used) {
                Surface(shape = RoundedCornerShape(999.dp), color = BrandGold.copy(alpha = 0.2f)) {
                    Text(
                        "৳0",
                        fontFamily = DisplayFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GiftRevealCelebrationDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit
) {
    val burst by rememberInfiniteTransition(label = "burst").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "burst_anim"
    )
    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy))) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, BrandGold, RoundedCornerShape(26.dp))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Radial burst particles
                    Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                        val cx = size.width / 2f
                        val cy = 72.dp.toPx()
                        val colors = listOf(BrandGold, BrandPink, BrandTeal, BrandBlue, BrandViolet)
                        for (i in 0 until 12) {
                            val angle = (i * 30.0 + burst * 45.0) * Math.PI / 180.0
                            val r = (36f + burst * 54f).dp.toPx()
                            val px = cx + (cos(angle) * r).toFloat()
                            val py = cy + (sin(angle) * r).toFloat()
                            drawCircle(
                                color = colors[i % colors.size].copy(alpha = (1f - burst).coerceIn(0.15f, 0.85f)),
                                radius = (5.dp.toPx() * (1f - burst * 0.4f)),
                                center = Offset(px, py)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(BrandGold, BrandPink))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = title,
                            fontFamily = DisplayFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = message,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandTeal,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("gift_reveal_ok_btn")
                        ) {
                            Text("দারুণ! (Awesome)", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}
