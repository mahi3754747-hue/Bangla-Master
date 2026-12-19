package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Tournament
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.DisplayFontFamily
import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

fun formatBdt(amount: Long): String {
    val nf = NumberFormat.getNumberInstance(Locale.US)
    return "৳${nf.format(amount)}"
}

fun formatBdt(amount: Int): String = formatBdt(amount.toLong())

fun formatTimestamp(timestamp: Timestamp?): String {
    if (timestamp == null) return "Just now"
    return SimpleDateFormat("dd MMM • hh:mm a", Locale.US).format(timestamp.toDate())
}

@Composable
fun LivePulseBadge(label: String = "LIVE", modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = BrandTeal,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun TournamentCard(
    tournament: Tournament,
    isJoined: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pct = if (tournament.totalSlots > 0) {
        (tournament.filledSlots.toFloat() / tournament.totalSlots).coerceIn(0f, 1f)
    } else 0f

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                Image(
                    painter = painterResource(id = tournament.bannerRes),
                    contentDescription = tournament.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(120.dp)
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (tournament.isLive) LivePulseBadge()
                    if (isJoined) {
                        Surface(shape = RoundedCornerShape(999.dp), color = BrandGold) {
                            Text(
                                text = "JOINED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A1200),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = tournament.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${tournament.scheduleLabel} • ${tournament.mapName} • ${tournament.matchType}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("PRIZE", fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatBdt(tournament.prizePool), fontFamily = DisplayFontFamily, fontWeight = FontWeight.ExtraBold, color = BrandGold, fontSize = 15.sp)
                    }
                    Column {
                        Text("PER KILL", fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatBdt(tournament.perKill), fontFamily = DisplayFontFamily, fontWeight = FontWeight.ExtraBold, color = BrandTeal, fontSize = 15.sp)
                    }
                    Column {
                        Text("ENTRY", fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(if (tournament.entryFee == 0) "FREE" else formatBdt(tournament.entryFee), fontFamily = DisplayFontFamily, fontWeight = FontWeight.ExtraBold, color = BrandBlue, fontSize = 15.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { pct },
                    color = BrandBlue,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp))
                )
            }
        }
    }
}
