package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppRuleItem
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.util.RulesTtsSpeaker

/**
 * Reusable zero-timeout device TTS speaker icon button for reading any Admin-written rule list aloud.
 */
@Composable
fun RulesSpeakerButton(
    rules: List<AppRuleItem>,
    accentColor: Color = BrandBlue,
    activeColor: Color = BrandGold,
    testTag: String = "rules_speaker_button",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val latestRules by androidx.compose.runtime.rememberUpdatedState(rules)
    var isSpeaking by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val tts = remember(context) {
        RulesTtsSpeaker(
            context = context,
            onSpeakingChanged = { speaking -> isSpeaking = speaking },
            onLoadingChanged = { loading -> isLoading = loading }
        )
    }
    DisposableEffect(tts) {
        onDispose { tts.shutdown() }
    }

    IconButton(
        onClick = {
            if (isSpeaking || isLoading) {
                tts.stop()
            } else {
                tts.speakRules(latestRules)
            }
        },
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(
                if (isSpeaking || isLoading) activeColor.copy(alpha = 0.22f)
                else accentColor.copy(alpha = 0.14f)
            )
            .testTag(testTag)
    ) {
        if (isLoading) {
            androidx.compose.material3.CircularProgressIndicator(
                color = activeColor,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
        } else {
            Icon(
                imageVector = if (isSpeaking) Icons.Rounded.StopCircle else Icons.Rounded.VolumeUp,
                contentDescription = if (isSpeaking) "নিয়ম পড়া বন্ধ করুন" else "নিয়মাবলী বাংলায় পড়ে শোনান",
                tint = if (isSpeaking) activeColor else accentColor,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Universal Admin-controlled Rules card with built-in instant device TTS read-aloud speaker.
 */
@Composable
fun RulesVoiceCard(
    title: String,
    rules: List<AppRuleItem>,
    accentColor: Color = BrandBlue,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    mutedColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    testTagPrefix: String = "rules_card",
    modifier: Modifier = Modifier
) {
    val activeRules = remember(rules) {
        rules.filter { it.title.isNotBlank() || it.body.isNotBlank() }
    }
    if (activeRules.isEmpty()) return

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Gavel,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = textColor
                        )
                        Text(
                            text = "শুনতে স্পিকার আইকনে চাপুন",
                            fontSize = 10.5.sp,
                            color = mutedColor
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                RulesSpeakerButton(
                    rules = activeRules,
                    accentColor = accentColor,
                    testTag = "${testTagPrefix}_speaker_btn"
                )
            }

            activeRules.forEachIndexed { idx, item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.05f))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    if (item.title.isNotBlank()) {
                        Text(
                            text = "${idx + 1}. ${item.title}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    }
                    if (item.body.isNotBlank()) {
                        if (item.title.isNotBlank()) Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.body,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = mutedColor
                        )
                    }
                }
            }
        }
    }
}
