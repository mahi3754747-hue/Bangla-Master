package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.AppLanguage
import com.example.ui.AppTab
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalBmIsDark
import com.example.ui.theme.LocalBmLanguage
import com.example.ui.theme.SupportFabBrush

/**
 * Light-first Top Bar matching reference screenshots:
 * "BANGLA MASTER" + Moon/Sun Theme Toggle + Gold Trophy + Wallet Chip (৳0)
 */
@Composable
fun BanglaMasterTopBar(
    walletBalance: Long,
    onToggleTheme: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onWalletClick: () -> Unit,
    unreadNotificationsCount: Int = 0,
    onNotificationsClick: () -> Unit = {},
    onOpenSkyEditor: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = LocalBmIsDark.current

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.80f else 0.84f),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f).padding(start = 4.dp)
            ) {
                Text(
                    text = "BANGLA",
                    fontFamily = DisplayFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandBlue,
                    letterSpacing = 0.6.sp,
                    maxLines = 1
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "MASTER",
                    fontFamily = DisplayFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.onSurface,
                    letterSpacing = 1.sp,
                    maxLines = 1
                )
            }

            IconButton(
                onClick = onOpenSkyEditor,
                modifier = Modifier.testTag("sky_editor_header_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "Customize Day/Night Sky",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = "Toggle Light or Dark Theme",
                    tint = if (isDark) BrandGold else BrandBlue,
                    modifier = Modifier.size(21.dp)
                )
            }

            IconButton(
                onClick = onLeaderboardClick,
                modifier = Modifier.testTag("topbar_leaderboard_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.EmojiEvents,
                    contentDescription = "Leaderboard",
                    tint = BrandGold,
                    modifier = Modifier.size(22.dp)
                )
            }

            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier.testTag("topbar_notifications_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications Box",
                        tint = if (unreadNotificationsCount > 0) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    if (unreadNotificationsCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444))
                                .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (unreadNotificationsCount > 9) "9+" else unreadNotificationsCount.toString(),
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(999.dp))
                    .clickable(onClick = onWalletClick)
                    .testTag("topbar_wallet_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = "Wallet",
                        tint = BrandGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "৳$walletBalance",
                        fontFamily = DisplayFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

/**
 * 5-Tab Floating Bounce-Bubble Bottom Bar matching Video 3 (0:14–0:20, "3 • BOUNCE"):
 * Dark/frosted translucent pill bar with a spring-animated floating glowing circular bubble
 * lifting above the selected tab icon while labels sit cleanly inside the pill.
 */
@Composable
fun BanglaMasterBottomBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    unreadChatCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val isDark = LocalBmIsDark.current
    val lang = LocalBmLanguage.current
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    val pillBg = if (isDark) {
        Color(0xFF0C1527).copy(alpha = 0.92f)
    } else {
        Color(0xFF111C33).copy(alpha = 0.92f)
    }
    val bubbleGlow = Color(0xFF00E5FF)
    val bubbleGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF00E5FF), Color(0xFF2563EB))
    )

    // Bounce pulse triggered whenever the active tab changes
    val bubbleBounce = remember { Animatable(1f) }
    LaunchedEffect(selectedIndex) {
        bubbleBounce.snapTo(0.72f)
        bubbleBounce.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        val barWidth = maxWidth
        val tabWidth = barWidth / tabs.size.toFloat()
        val bubbleSize = 50.dp
        val targetBubbleX = tabWidth * selectedIndex + (tabWidth - bubbleSize) / 2f
        val animatedBubbleX by animateDpAsState(
            targetValue = targetBubbleX,
            animationSpec = spring(
                dampingRatio = 0.66f,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "nav_bubble_x"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Pill bar container
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = pillBg,
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = if (isDark) 0.14f else 0.18f),
                        shape = RoundedCornerShape(28.dp)
                    )
            ) {}

            // Floating glowing circular bubble indicator riding above active tab
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = animatedBubbleX, y = 2.dp + ((1f - bubbleBounce.value) * 14f).dp)
                    .size(bubbleSize)
                    .scale(0.92f + 0.08f * bubbleBounce.value)
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = bubbleGlow,
                        spotColor = bubbleGlow
                    )
                    .clip(CircleShape)
                    .background(bubbleGradient)
                    .border(3.dp, pillBg, CircleShape)
            )

            // Tab items row sitting cleanly across bar + lifted bubble
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                tabs.forEach { tab ->
                    val active = tab == selectedTab
                    val icon = when (tab) {
                        AppTab.HOME -> if (active) Icons.Rounded.Home else Icons.Outlined.Home
                        AppTab.MY_MATCHES -> if (active) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
                        AppTab.CHAT -> if (active) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline
                        AppTab.RESULTS -> if (active) Icons.Rounded.BarChart else Icons.Outlined.BarChart
                        AppTab.PROFILE -> if (active) Icons.Rounded.Person else Icons.Outlined.Person
                    }
                    val iconOffsetY by animateDpAsState(
                        targetValue = if (active) (-22).dp else 0.dp,
                        animationSpec = spring(
                            dampingRatio = 0.62f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "nav_icon_y_${tab.name}"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (active) 1.14f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "nav_icon_scale_${tab.name}"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (active) bubbleGlow else Color(0xFF94A3B8),
                        label = "nav_label_${tab.name}"
                    )
                    val iconColor by animateColorAsState(
                        targetValue = if (active) Color.White else Color(0xFFCBD5E1),
                        label = "nav_icon_${tab.name}"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(82.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectTab(tab) }
                            .testTag("bottom_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .offset(y = iconOffsetY)
                                    .scale(iconScale)
                                    .size(28.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = iconColor,
                                    modifier = Modifier.size(22.dp)
                                )
                                if (tab == AppTab.CHAT && unreadChatCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 5.dp, y = (-4).dp)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEF4444))
                                            .border(1.dp, pillBg, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (unreadChatCount > 9) "9+" else unreadChatCount.toString(),
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(1.dp))
                            Text(
                                text = if (lang == AppLanguage.BANGLA) tab.labelBn else tab.label,
                                fontSize = if (active) 9.5.sp else 9.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                color = labelColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BanglaMasterNavRail(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    unreadChatCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val lang = LocalBmLanguage.current
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Spacer(Modifier.height(16.dp))
        AppTab.entries.forEach { tab ->
            val active = tab == selectedTab
            val icon = when (tab) {
                AppTab.HOME -> if (active) Icons.Rounded.Home else Icons.Outlined.Home
                AppTab.MY_MATCHES -> if (active) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
                AppTab.CHAT -> if (active) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline
                AppTab.RESULTS -> if (active) Icons.Rounded.BarChart else Icons.Outlined.BarChart
                AppTab.PROFILE -> if (active) Icons.Rounded.Person else Icons.Outlined.Person
            }
            NavigationRailItem(
                selected = active,
                onClick = { onSelectTab(tab) },
                icon = {
                    Box {
                        Icon(icon, contentDescription = tab.label)
                        if (tab == AppTab.CHAT && unreadChatCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444))
                            )
                        }
                    }
                },
                label = { Text(if (lang == AppLanguage.BANGLA) tab.labelBn else tab.label, fontSize = 10.sp) }
            )
        }
    }
}

/**
 * Glowing cyan-to-violet circular Floating SUPPORT Button matching reference screenshots.
 */
@Composable
fun SupportFloatingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("floating_support_button"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(10.dp, CircleShape, ambientColor = Color(0xFF38BDF8), spotColor = Color(0xFF6366F1))
                .clip(CircleShape)
                .background(SupportFabBrush)
                .border(2.5.dp, Color.White.copy(alpha = 0.85f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.HeadsetMic,
                contentDescription = "Live Support Chat",
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.height(3.dp))
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            shadowElevation = 2.dp
        ) {
            Text(
                text = "SUPPORT",
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
fun BonusAnnouncementDialog(
    title: String,
    bodyText: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontFamily = DisplayFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandBlue
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(BrandBlue.copy(alpha = 0.08f), Color(0xFF10B981).copy(alpha = 0.08f))
                            )
                        )
                        .padding(14.dp)
                ) {
                    Text(
                        text = bodyText,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
