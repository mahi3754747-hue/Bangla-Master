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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TournamentCatalog
import com.example.data.VideoPromoSubmission
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkCard
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.LightBg
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.MagentaPromo
import com.example.ui.theme.StatusLive
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TextPrimary

@Composable
fun VideoPromoScreen(
    submissions: List<VideoPromoSubmission>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitUrl: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var videoUrl by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current
    val remaining = (3 - submissions.size.coerceAtMost(3)).coerceAtLeast(0)
    val payoutRows = remember { TournamentCatalog.videoPromoPayouts.chunked(2) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBg)
            .navigationBarsPadding()
    ) {
        // Dark header matching screenshot
        Surface(color = DarkCard, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("video_promo_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Text(
                    text = "অ্যাপ প্রমোশন অফার",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Dark Navy Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF151936), Color(0xFF282052))
                            ),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = AmberGold,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "সর্বোচ্চ ৳১,০০০ আয় করুন",
                                color = Color(0xFF1A1400),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "Bangla Master নিয়ে TikTok / YouTube / Reels ভিডিও বানিয়ে টাকা আয় করুন!",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, tint = MagentaPromo, modifier = Modifier.size(18.dp))
                            Text(
                                text = "আজকে বাকি: $remaining/3",
                                color = Color(0xFFFFD54F),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // White Link Input + Paste + Magenta Submit CTA
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("ভিডিও লিংক জমা দিন", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = videoUrl,
                                onValueChange = { videoUrl = it; errorMsg = null },
                                placeholder = { Text("https://vt.tiktok.com/...") },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null, tint = MagentaPromo) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = LightTextPrimary,
                                    unfocusedTextColor = LightTextPrimary,
                                    focusedBorderColor = MagentaPromo,
                                    unfocusedBorderColor = LightBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("video_promo_url_input")
                            )
                            OutlinedButton(
                                onClick = {
                                    val pasted = clipboard.getText()?.text.orEmpty()
                                    if (pasted.isNotBlank()) {
                                        videoUrl = pasted.trim()
                                        errorMsg = null
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp),
                                modifier = Modifier.testTag("video_promo_paste_button")
                            ) {
                                Icon(Icons.Filled.ContentPaste, contentDescription = "Paste", tint = MagentaPromo, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Paste", color = MagentaPromo, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (errorMsg != null) {
                            Text(errorMsg.orEmpty(), color = StatusLive, fontSize = 12.sp)
                        }
                        Button(
                            onClick = {
                                val trimmed = videoUrl.trim()
                                if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
                                    errorMsg = "অনুগ্রহ করে http:// বা https:// দিয়ে শুরু হওয়া সঠিক লিংক দিন।"
                                } else {
                                    onSubmitUrl(trimmed)
                                    videoUrl = ""
                                }
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = MagentaPromo, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("video_promo_submit_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Text("ভিডিও লিংক জমা দিন", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }

            // 2-Column পেমেন্ট লিস্ট (ভিউ অনুযায়ী)
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "পেমেন্ট লিস্ট (ভিউ অনুযায়ী)",
                            color = LightTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        payoutRows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { (views, payout) ->
                                    Surface(
                                        color = Color(0xFFF9F5F9),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, MagentaPromo.copy(alpha = 0.2f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("$views ভিউ", color = LightTextSecondary, fontSize = 12.sp)
                                            Text(payout, color = MagentaPromo, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Numbered Bengali Rules
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("নিয়মাবলী:", color = LightTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        PromoRule("১. ভিডিওতে অবশ্যই Bangla Master অ্যাপের নাম ও ব্যবহার দেখাতে হবে।")
                        PromoRule("২. কমপক্ষে ১,০০০ আসল ভিউ হলে পেমেন্টের জন্য যোগ্য হবেন।")
                        PromoRule("৩. ফেক ভিউ বা বুস্ট করা ভিডিও গ্রহণযোগ্য হবে না।")
                        PromoRule("৪. প্রতিদিন সর্বোচ্চ ৩টি ভিডিও লিংক জমা দিতে পারবেন।")
                    }
                }
            }

            if (submissions.isNotEmpty()) {
                item {
                    Text(
                        text = "আপনার জমাকৃত ভিডিওসমূহ",
                        color = LightTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                items(submissions, key = { it.id.ifBlank { it.videoUrl } }) { item ->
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.videoUrl,
                                    color = LightTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.platform} • ${formatTimestamp(item.createdAt)}",
                                    color = LightTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = if (item.status == "APPROVED") EmeraldAction.copy(alpha = 0.14f) else SunsetOrange.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = item.status,
                                    color = if (item.status == "APPROVED") EmeraldAction else SunsetOrange,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PromoRule(text: String) {
    Text(text = text, color = LightTextSecondary, fontSize = 13.sp)
}
