package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Smooth vertical reveal animation whenever displayed text changes
 * (ideal for Room ID, Password, headers, rules titles, and status labels).
 */
@Composable
fun AnimatedRevealText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (slideInVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.78f),
                initialOffsetY = { it / 2 }
            ) + fadeIn(tween(180)) + scaleIn(initialScale = 0.96f, animationSpec = tween(180)))
                .togetherWith(
                    slideOutVertically(
                        animationSpec = tween(140),
                        targetOffsetY = { -it / 2 }
                    ) + fadeOut(tween(120))
                )
        },
        modifier = modifier,
        label = "animated_reveal_text"
    ) { value ->
        Text(
            text = value,
            color = color,
            style = style,
            fontWeight = fontWeight,
            maxLines = maxLines,
            overflow = overflow
        )
    }
}

/**
 * Adds a subtle pulsing gradient ring and soft elevation glow around a text input
 * while the user is actively typing, without interfering with Bengali IME composition or cursor.
 */
fun Modifier.animatedTypingGlow(
    text: String,
    accentColor: Color = Color(0xFF7C3AED),
    secondaryColor: Color = Color(0xFF06B6D4),
    cornerRadius: Dp = 14.dp,
    shape: Shape = RoundedCornerShape(cornerRadius)
): Modifier = composed {
    var lastChangeMs by remember { mutableLongStateOf(0L) }
    val isTyping = lastChangeMs > 0L && (System.currentTimeMillis() - lastChangeMs) < 900L

    LaunchedEffect(text) {
        if (text.isNotEmpty()) {
            lastChangeMs = System.currentTimeMillis()
            delay(950L)
            lastChangeMs = 0L
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "typing_glow_pulse")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "typing_glow_alpha"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isTyping) 2.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "typing_glow_width"
    )

    this
        .then(
            if (isTyping) {
                Modifier
                    .shadow(
                        elevation = 6.dp,
                        shape = shape,
                        ambientColor = accentColor.copy(alpha = 0.25f),
                        spotColor = secondaryColor.copy(alpha = 0.30f)
                    )
                    .border(
                        width = borderWidth,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = glowAlpha),
                                secondaryColor.copy(alpha = glowAlpha)
                            )
                        ),
                        shape = shape
                    )
            } else {
                Modifier
            }
        )
}

/**
 * Animated caption pill displayed beneath inputs while the user types,
 * rising smoothly as each character is entered (safe for Bengali conjuncts).
 */
@Composable
fun AnimatedTypingCaption(
    text: String,
    label: String,
    accentColor: Color = Color(0xFF7C3AED),
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = text.isNotBlank(),
        enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) +
            fadeIn(tween(180)) +
            slideInVertically(initialOffsetY = { it / 2 }),
        exit = shrinkVertically(tween(140)) + fadeOut(tween(120)),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = accentColor.copy(alpha = 0.10f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "$label:",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor
                )
                AnimatedRevealText(
                    text = text.take(28),
                    color = accentColor,
                    style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = "(${text.length})",
                    fontSize = 10.sp,
                    color = accentColor.copy(alpha = 0.72f)
                )
            }
        }
    }
}
