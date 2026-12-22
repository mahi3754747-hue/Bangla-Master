package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DirectChatThreadDoc
import com.example.data.FriendDoc
import com.example.data.FriendRequestDoc
import com.example.data.GroupChatDoc
import com.example.data.PublicLeaderboardDoc
import com.example.data.SocialIds
import com.example.data.UserProfile
import com.example.ui.components.GlowingRingAvatar
import com.example.ui.components.PlayerIdentityLine
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalBmLanguage
import com.example.ui.theme.tr
import java.util.Locale

/**
 * 5th Bottom Tab — Social & Chat Hub:
 * Chats (1-on-1), Friends, Requests (with badge), and Groups/Squads + Player Search & Create Group.
 */
@Composable
fun ChatHubScreen(
    currentUserId: String,
    myProfile: UserProfile?,
    allPlayers: List<PublicLeaderboardDoc>,
    directChats: List<DirectChatThreadDoc>,
    friends: List<FriendDoc>,
    incomingRequests: List<FriendRequestDoc>,
    outgoingRequests: List<FriendRequestDoc>,
    groups: List<GroupChatDoc>,
    bottomPadding: PaddingValues,
    onOpenDirect: (peerUid: String, peerName: String, peerPhoto: String) -> Unit,
    onOpenGroup: (GroupChatDoc) -> Unit,
    onVisitPlayer: (PublicLeaderboardDoc) -> Unit,
    onSendFriendRequest: (PublicLeaderboardDoc) -> Unit,
    onAcceptRequest: (FriendRequestDoc) -> Unit,
    onDeclineRequest: (String) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onCreateGroup: (name: String, desc: String, members: List<FriendDoc>) -> Unit,
    onStartDirectCall: (peerUid: String, peerName: String, callType: String) -> Unit,
    onStartGroupCall: (group: GroupChatDoc, callType: String) -> Unit
) {
    val lang = LocalBmLanguage.current
    var selectedSegment by remember { mutableIntStateOf(0) } // 0=Chats, 1=Friends, 2=Requests, 3=Groups
    var searchQuery by remember { mutableStateOf("") }
    var showCreateGroupDialog by remember { mutableStateOf(false) }

    val playersById = remember(allPlayers) { allPlayers.associateBy { it.userId } }
    val friendIds = remember(friends) { friends.map { it.friendUid.ifBlank { it.userId } }.toSet() }
    val outgoingIds = remember(outgoingRequests) { outgoingRequests.map { it.toUid }.toSet() }
    val incomingIds = remember(incomingRequests) { incomingRequests.map { it.fromUid }.toSet() }

    val searchResults = remember(searchQuery, allPlayers, currentUserId) {
        val q = searchQuery.trim().lowercase(Locale.US).removePrefix("@")
        if (q.length < 2) emptyList()
        else allPlayers.filter { p ->
            p.userId != currentUserId && (
                p.userId.lowercase(Locale.US).contains(q) ||
                    p.username.lowercase(Locale.US).contains(q) ||
                    p.ign.lowercase(Locale.US).contains(q) ||
                    p.displayName.lowercase(Locale.US).contains(q)
                )
        }.take(8)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 8.dp)
    ) {
        // Player Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    tr(lang, "Search players (ID, @username, IGN)...", "প্লেয়ার খুঁজুন (ID, @username, IGN)..."),
                    fontSize = 13.sp
                )
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = BrandBlue) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .testTag("chat_search_input")
        )

        Spacer(Modifier.height(8.dp))

        // Segmented Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val pills = listOf(
                tr(lang, "Chats", "চ্যাট"),
                tr(lang, "Friends", "বন্ধু"),
                tr(lang, "Req", "রিকো.") + if (incomingRequests.isNotEmpty()) " (${incomingRequests.size})" else "",
                tr(lang, "Groups", "গ্রুপ")
            )
            pills.forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedSegment == idx,
                    onClick = { selectedSegment = idx },
                    label = {
                        Text(
                            label,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.weight(1f).testTag("chat_segment_$idx")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                top = 8.dp,
                bottom = bottomPadding.calculateBottomPadding() + 92.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Instant Player Search Results
            if (searchQuery.trim().length >= 2) {
                item {
                    Text(
                        text = tr(lang, "Search Results", "খুঁজে পাওয়া প্লেয়ার"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = BrandBlue
                    )
                }
                if (searchResults.isEmpty()) {
                    item {
                        Text(
                            text = tr(lang, "No players matched.", "কোনো প্লেয়ার পাওয়া যায়নি।"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
                items(searchResults, key = { "sr_${it.userId}" }) { p ->
                    val name = p.ign.ifBlank { p.displayName.ifBlank { "Player" } }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .clickable { onVisitPlayer(p) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlowingRingAvatar(name.take(2).uppercase(), p.photoUrl, size = 44.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                PlayerIdentityLine(
                                    name = name,
                                    badges = p.badges,
                                    equippedTitle = p.equippedTitle,
                                    fontSize = 14.sp,
                                    textColor = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = buildString {
                                        if (p.username.isNotBlank()) append("@${p.username} • ")
                                        append("LVL ${p.level.coerceAtLeast(1L)}")
                                    },
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            when {
                                p.userId in friendIds -> IconButton(
                                    onClick = { onOpenDirect(p.userId, name, p.photoUrl) }
                                ) { Icon(Icons.Rounded.ChatBubble, contentDescription = "Message", tint = BrandTeal) }
                                p.userId in outgoingIds -> Text("Pending", fontSize = 11.sp, color = BrandGold, fontWeight = FontWeight.Bold)
                                p.userId in incomingIds -> {
                                    val req = incomingRequests.firstOrNull { it.fromUid == p.userId }
                                    if (req != null) {
                                        IconButton(onClick = { onAcceptRequest(req) }) {
                                            Icon(Icons.Rounded.Check, contentDescription = "Accept", tint = BrandTeal)
                                        }
                                    }
                                }
                                else -> IconButton(onClick = { onSendFriendRequest(p) }) {
                                    Icon(Icons.Rounded.PersonAdd, contentDescription = "Add Friend", tint = BrandBlue)
                                }
                            }
                        }
                    }
                }
            }

            when (selectedSegment) {
                // 0: 1-on-1 Chats
                0 -> {
                    if (directChats.isEmpty()) {
                        item {
                            EmptySocialCard(
                                title = tr(lang, "No chats yet", "এখনো কোনো চ্যাট নেই"),
                                body = tr(lang, "Search a player above or pick a friend to start chatting & calling.", "উপরে প্লেয়ার খুঁজে বা ফ্রেন্ড লিস্ট থেকে চ্যাট ও কল শুরু করুন।")
                            )
                        }
                    }
                    items(directChats, key = { it.id }) { thread ->
                        val peerUid = thread.memberUids.firstOrNull { it != currentUserId }.orEmpty()
                        val peerDoc = playersById[peerUid]
                        val peerName = thread.memberNames[peerUid]?.ifBlank { null }
                            ?: peerDoc?.ign?.ifBlank { peerDoc.displayName } ?: "Player"
                        val peerPhoto = thread.memberPhotos[peerUid]?.ifBlank { null } ?: peerDoc?.photoUrl.orEmpty()
                        val online = SocialIds.isRecentlyOnline(peerDoc?.lastActiveAtMillis ?: 0L)
                        val unread = currentUserId in thread.unreadFor

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (unread) BrandBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenDirect(peerUid, peerName, peerPhoto) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    GlowingRingAvatar(peerName.take(2).uppercase(), peerPhoto, size = 48.dp)
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(13.dp)
                                            .clip(CircleShape)
                                            .background(if (online) BrandTeal else Color(0xFF94A3B8))
                                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(peerName, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                    Text(
                                        text = thread.lastMessage.ifBlank { "চ্যাট শুরু করুন..." },
                                        fontSize = 12.sp,
                                        color = if (unread) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (unread) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (unread) {
                                    Box(
                                        modifier = Modifier.size(10.dp).clip(CircleShape).background(BrandBlue)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                }
                                IconButton(onClick = { onStartDirectCall(peerUid, peerName, "AUDIO") }) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Audio Call", tint = BrandTeal, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                // 1: Friends List
                1 -> {
                    if (friends.isEmpty()) {
                        item {
                            EmptySocialCard(
                                title = tr(lang, "No friends yet", "কোনো বন্ধু নেই"),
                                body = tr(lang, "Search players by User ID, @username, or IGN to send friend requests.", "উপরে সার্চ করে প্লেয়ারদের ফ্রেন্ড রিকোয়েস্ট পাঠান।")
                            )
                        }
                    }
                    items(friends, key = { it.friendUid.ifBlank { it.userId } }) { friend ->
                        val fUid = friend.friendUid.ifBlank { friend.userId }
                        val live = playersById[fUid]
                        val name = live?.ign?.ifBlank { live.displayName } ?: friend.ign.ifBlank { friend.displayName.ifBlank { "Player" } }
                        val photo = live?.photoUrl?.ifBlank { null } ?: friend.photoUrl
                        val online = SocialIds.isRecentlyOnline(live?.lastActiveAtMillis ?: 0L)
                        val statusText = live?.profileStatus?.ifBlank { null } ?: if (online) "Online" else "Offline"

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                                .clickable {
                                    if (live != null) onVisitPlayer(live)
                                    else onOpenDirect(fUid, name, photo)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    GlowingRingAvatar(name.take(2).uppercase(), photo, size = 46.dp)
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(if (online) BrandTeal else Color(0xFF94A3B8))
                                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    PlayerIdentityLine(
                                        name = name,
                                        badges = live?.badges ?: friend.badges,
                                        equippedTitle = live?.equippedTitle ?: friend.equippedTitle,
                                        fontSize = 14.sp,
                                        textColor = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(statusText, fontSize = 11.5.sp, color = if (online) BrandTeal else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onOpenDirect(fUid, name, photo) }) {
                                    Icon(Icons.Rounded.ChatBubble, contentDescription = "Message", tint = BrandBlue, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { onStartDirectCall(fUid, name, "VIDEO") }) {
                                    Icon(Icons.Rounded.Videocam, contentDescription = "Video Call", tint = BrandViolet, modifier = Modifier.size(21.dp))
                                }
                                IconButton(onClick = { onRemoveFriend(fUid) }) {
                                    Icon(Icons.Rounded.PersonRemove, contentDescription = "Remove Friend", tint = BrandRed, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                }

                // 2: Incoming & Outgoing Friend Requests
                2 -> {
                    item {
                        Text(
                            tr(lang, "Incoming Requests (${incomingRequests.size})", "আগত রিকোয়েস্ট (${incomingRequests.size})"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = BrandBlue
                        )
                    }
                    if (incomingRequests.isEmpty()) {
                        item {
                            Text(
                                tr(lang, "No pending incoming requests.", "কোনো নতুন ফ্রেন্ড রিকোয়েস্ট নেই।"),
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    items(incomingRequests, key = { it.id.ifBlank { it.fromUid } }) { req ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BrandBlue.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                GlowingRingAvatar(req.fromName.take(2).uppercase().ifBlank { "BM" }, req.fromPhotoUrl, size = 44.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    PlayerIdentityLine(
                                        name = req.fromName.ifBlank { "Player" },
                                        badges = req.fromBadges,
                                        equippedTitle = req.fromTitle,
                                        fontSize = 14.sp,
                                        textColor = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (req.fromUsername.isNotBlank()) {
                                        Text("@${req.fromUsername}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Button(
                                    onClick = { onAcceptRequest(req) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) { Text("Accept", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                IconButton(onClick = { onDeclineRequest(req.id.ifBlank { SocialIds.pairId(req.fromUid, req.toUid) }) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Decline", tint = BrandRed)
                                }
                            }
                        }
                    }
                    if (outgoingRequests.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                tr(lang, "Sent Requests (${outgoingRequests.size})", "পাঠানো রিকোয়েস্ট (${outgoingRequests.size})"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = BrandGold
                            )
                        }
                        items(outgoingRequests, key = { "out_${it.id}" }) { req ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    GlowingRingAvatar(req.toName.take(2).uppercase().ifBlank { "BM" }, req.toPhotoUrl, size = 38.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(req.toName.ifBlank { "Player" }, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { onDeclineRequest(req.id.ifBlank { SocialIds.pairId(req.fromUid, req.toUid) }) }) {
                                        Text("Cancel", color = BrandRed, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // 3: Groups & Squad Chats
                3 -> {
                    item {
                        Button(
                            onClick = { showCreateGroupDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("chat_create_group_btn")
                        ) {
                            Icon(Icons.Rounded.GroupAdd, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(tr(lang, "Create New Group / Squad Chat", "নতুন গ্রুপ / স্কোয়াড চ্যাট তৈরি করুন"), fontWeight = FontWeight.Bold)
                        }
                    }
                    if (groups.isEmpty()) {
                        item {
                            EmptySocialCard(
                                title = tr(lang, "No groups yet", "কোনো গ্রুপ নেই"),
                                body = tr(lang, "Create a squad group to chat, share photos/videos/docs, and start group audio or video calls.", "গ্রুপ বানিয়ে বন্ধুদের সাথে চ্যাট, ফাইল শেয়ার এবং গ্রুপ অডিও/ভিডিও কল করুন।")
                            )
                        }
                    }
                    items(groups, key = { it.id }) { grp ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenGroup(grp) }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(48.dp).clip(CircleShape).background(BrandViolet.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = BrandViolet, modifier = Modifier.size(26.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(grp.name, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                    Text(
                                        text = "${grp.memberUids.size} সদস্য • ${grp.lastMessage}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onStartGroupCall(grp, "AUDIO") }) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Group Audio Call", tint = BrandTeal, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { onStartGroupCall(grp, "VIDEO") }) {
                                    Icon(Icons.Rounded.Videocam, contentDescription = "Group Video Call", tint = BrandBlue, modifier = Modifier.size(21.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateGroupDialog) {
        CreateGroupDialog(
            friends = friends,
            onDismiss = { showCreateGroupDialog = false },
            onCreate = { name, desc, members ->
                onCreateGroup(name, desc, members)
                showCreateGroupDialog = false
            }
        )
    }
}

@Composable
private fun CreateGroupDialog(
    friends: List<FriendDoc>,
    onDismiss: () -> Unit,
    onCreate: (String, String, List<FriendDoc>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    val selected = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Group Chat", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Group / Squad Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (friends.isNotEmpty()) {
                    Text("Select Friends to Add:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    friends.take(12).forEach { f ->
                        val fUid = f.friendUid.ifBlank { f.userId }
                        val checked = fUid in selected
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { if (checked) selected.remove(fUid) else selected.add(fUid) }
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { if (it) selected.add(fUid) else selected.remove(fUid) }
                            )
                            Text(f.ign.ifBlank { f.displayName.ifBlank { "Player" } }, fontSize = 13.sp)
                        }
                    }
                } else {
                    Text("You can add friends later once they accept your request.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val chosen = friends.filter { (it.friendUid.ifBlank { it.userId }) in selected }
                    onCreate(name, desc, chosen)
                },
                enabled = name.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Create")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EmptySocialCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Groups, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(34.dp))
            Spacer(Modifier.height(6.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(4.dp))
            Text(body, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
