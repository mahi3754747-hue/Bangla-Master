package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FairPlayReportDoc
import com.example.data.MatchRegistration
import com.example.data.SupportTicketDoc
import com.example.data.TournamentDoc
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet

// --- Dedicated Room ID & Password Publisher Tab ---
@Composable
fun AdminRoomPublishTab(
    tournaments: List<TournamentDoc>,
    registrations: List<MatchRegistration>,
    onPublishRoom: (TournamentDoc, String, String, String) -> Unit
) {
    var selectedId by remember(tournaments) { mutableStateOf(tournaments.firstOrNull()?.id.orEmpty()) }
    val selectedMatch = tournaments.firstOrNull { it.id == selectedId } ?: tournaments.firstOrNull()
    var roomId by remember(selectedMatch?.id) { mutableStateOf(selectedMatch?.roomId.orEmpty()) }
    var roomPass by remember(selectedMatch?.id) { mutableStateOf(selectedMatch?.roomPassword.orEmpty()) }
    var status by remember(selectedMatch?.id) { mutableStateOf(selectedMatch?.status?.ifBlank { "LIVE" } ?: "LIVE") }

    val joinedCountByMatch = remember(registrations) {
        registrations.groupingBy { it.tournamentId }.eachCount()
    }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Key, contentDescription = null, tint = BrandGold)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Room ID & Password Publish", fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                            Text("পাবলিশ করলে ম্যাচের সব রেজিস্টার্ড প্লেয়ার সাথে সাথে Room ID ও নোটিফিকেশন পাবে।", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (selectedMatch == null) {
                        Text("প্রথমে Matches ট্যাব থেকে একটি ম্যাচ তৈরি করুন।", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        val playerCount = joinedCountByMatch[selectedMatch.id] ?: 0
                        Text("ম্যাচ সিলেক্ট করুন:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            tournaments.forEach { m ->
                                FilterChip(
                                    selected = m.id == selectedMatch.id,
                                    onClick = { selectedId = m.id },
                                    label = { Text("${m.title} (${joinedCountByMatch[m.id] ?: 0})") }
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandBlue.copy(alpha = 0.08f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${selectedMatch.title} • ${selectedMatch.modeTitle} (${selectedMatch.matchType})", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                Text("Time: ${selectedMatch.scheduleLabel} • Registered Accounts: $playerCount", fontSize = 11.5.sp, color = BrandBlue)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = roomId,
                                onValueChange = { roomId = it },
                                label = { Text("Room ID") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("admin_room_id_input")
                            )
                            OutlinedTextField(
                                value = roomPass,
                                onValueChange = { roomPass = it },
                                label = { Text("Password") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("admin_room_pass_input")
                            )
                        }

                        Text("ম্যাচ স্ট্যাটাস:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("UPCOMING", "LIVE", "COMPLETED").forEach { st ->
                                FilterChip(
                                    selected = status == st,
                                    onClick = { status = st },
                                    label = { Text(st, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Button(
                            onClick = { onPublishRoom(selectedMatch, roomId, roomPass, status) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_publish_room_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Publish Room ID & Notify All ($playerCount)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(tournaments, key = { "room_${it.id.ifBlank { it.docId }}" }) { m ->
            val joined = joinedCountByMatch[m.id] ?: 0
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(m.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "ID: ${m.roomId.ifBlank { "Not Set" }} • Pass: ${m.roomPassword.ifBlank { "—" }} • Joined: $joined",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = when (m.status) {
                            "LIVE" -> BrandTeal.copy(alpha = 0.16f)
                            "COMPLETED" -> BrandViolet.copy(alpha = 0.16f)
                            else -> BrandGold.copy(alpha = 0.16f)
                        }
                    ) {
                        Text(
                            m.status,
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

// --- Fair Play Reports, Support Tickets & Group Spam Reports Admin Queue ---
@Composable
fun AdminReportsAndTicketsTab(
    reports: List<FairPlayReportDoc>,
    tickets: List<SupportTicketDoc>,
    groupReports: List<com.example.data.GroupReportDoc> = emptyList(),
    onUpdateReport: (FairPlayReportDoc, String, String) -> Unit,
    onReplyTicket: (SupportTicketDoc, String, String) -> Unit,
    onUpdateGroupReport: (com.example.data.GroupReportDoc, String, String) -> Unit = { _, _, _ -> },
    onSuspendReportedPlayer: (uid: String, reason: String) -> Unit = { _, _ -> }
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Fair Play, 1 = Support Tickets, 2 = Group Spam

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = mode == 0,
                onClick = { mode = 0 },
                leadingIcon = { Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(15.dp)) },
                label = { Text("Fair (${reports.count { it.status == "OPEN" }})", fontSize = 11.5.sp, maxLines = 1) },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = mode == 1,
                onClick = { mode = 1 },
                leadingIcon = { Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(15.dp)) },
                label = { Text("Ticket (${tickets.count { it.status == "OPEN" }})", fontSize = 11.5.sp, maxLines = 1) },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = mode == 2,
                onClick = { mode = 2 },
                leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(15.dp)) },
                label = { Text("Group (${groupReports.count { it.status == "OPEN" }})", fontSize = 11.5.sp, maxLines = 1) },
                modifier = Modifier.weight(1f)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (mode == 0) {
                if (reports.isEmpty()) {
                    item { Text("কোনো Fair Play রিপোর্ট নেই।", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                items(reports, key = { it.id }) { report ->
                    var note by remember(report.id) { mutableStateOf(report.adminNote) }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Suspect: ${report.suspectIgn.ifBlank { report.suspectUid }}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    report.status,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (report.status == "RESOLVED") BrandTeal else BrandRed
                                )
                            }
                            Text("UID: ${report.suspectUid} • Type: ${report.category} • Match: ${report.matchTitle.ifBlank { "General" }}", fontSize = 11.5.sp, color = BrandBlue)
                            Text("Reporter: ${report.reporterName} • \"${report.description}\"", fontSize = 12.sp)
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = { Text("Admin Action Note") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onUpdateReport(report, "RESOLVED", note.ifBlank { "তদন্ত সম্পন্ন, ব্যবস্থা নেওয়া হয়েছে।" }) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) { Text("Resolve", fontSize = 12.sp) }
                                Button(
                                    onClick = { onUpdateReport(report, "DISMISSED", note.ifBlank { "পর্যাপ্ত প্রমাণ মেলেনি।" }) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandRed),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) { Text("Dismiss", fontSize = 12.sp) }
                            }
                        }
                    }
                }
            } else if (mode == 1) {
                if (tickets.isEmpty()) {
                    item { Text("কোনো Support Ticket নেই।", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                items(tickets, key = { it.id }) { ticket ->
                    var reply by remember(ticket.id) { mutableStateOf(ticket.adminReply) }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(ticket.subject, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                Text(
                                    ticket.status,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (ticket.status == "RESOLVED") BrandTeal else BrandGold
                                )
                            }
                            Text("${ticket.userName} • ${ticket.category}", fontSize = 11.5.sp, color = BrandBlue)
                            Text(ticket.message, fontSize = 12.sp)
                            OutlinedTextField(
                                value = reply,
                                onValueChange = { reply = it },
                                label = { Text("Reply to player") },
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 3
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onReplyTicket(ticket, "IN_PROGRESS", reply.ifBlank { "আপনার অভিযোগটি দেখা হচ্ছে।" }) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) { Text("In Progress", fontSize = 12.sp) }
                                Button(
                                    onClick = { onReplyTicket(ticket, "RESOLVED", reply.ifBlank { "সমস্যা সমাধান করা হয়েছে।" }) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) { Text("Resolve & Send", fontSize = 12.sp) }
                            }
                        }
                    }
                }
            } else if (mode == 2) {
                if (groupReports.isEmpty()) {
                    item { Text("কোনো গ্রুপ স্প্যাম রিপোর্ট নেই।", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                items(groupReports, key = { it.id }) { report ->
                    var note by remember(report.id) { mutableStateOf(report.adminNote) }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Group: ${report.groupName}", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                Text(
                                    report.status,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (report.status == "RESOLVED") BrandTeal else BrandRed
                                )
                            }
                            Text("Reported: ${report.reportedName} • Reason: ${report.reason}", fontSize = 11.5.sp, color = BrandBlue)
                            Text("By: ${report.reporterName} • \"${report.messageExcerpt}\"", fontSize = 12.sp)
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = { Text("Admin Action Note") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = {
                                        onSuspendReportedPlayer(report.reportedUid, "Group spam/abuse: ${report.reason}")
                                        onUpdateGroupReport(report, "RESOLVED", note.ifBlank { "২৪ ঘণ্টার জন্য সাসপেন্ড করা হয়েছে।" })
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandRed),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) { Text("Suspend 24h", fontSize = 11.sp) }
                                Button(
                                    onClick = { onUpdateGroupReport(report, "RESOLVED", note.ifBlank { "ব্যবস্থা নেওয়া হয়েছে।" }) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                                    modifier = Modifier.weight(0.9f).height(44.dp)
                                ) { Text("Resolve", fontSize = 11.sp) }
                                OutlinedButton(
                                    onClick = { onUpdateGroupReport(report, "DISMISSED", note.ifBlank { "বাতিল করা হয়েছে।" }) },
                                    modifier = Modifier.weight(0.8f).height(44.dp)
                                ) { Text("Dismiss", fontSize = 11.sp) }
                            }
                        }
                    }
                }
            }
        }
    }
}
