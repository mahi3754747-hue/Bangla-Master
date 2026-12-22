package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FriendRequestDoc(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val fromUsername: String = "",
    val fromPhotoUrl: String = "",
    val fromBadges: List<String> = emptyList(),
    val fromTitle: String = "",
    val toUid: String = "",
    val toName: String = "",
    val toUsername: String = "",
    val toPhotoUrl: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, DECLINED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendDoc(
    @DocumentId val friendUid: String = "",
    val userId: String = "",
    val displayName: String = "",
    val ign: String = "",
    val username: String = "",
    val photoUrl: String = "",
    val badges: List<String> = emptyList(),
    val equippedTitle: String = "",
    @ServerTimestamp val addedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectChatThreadDoc(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val memberPhotos: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderUid: String = "",
    val lastMessageType: String = "TEXT",
    val unreadFor: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GroupChatDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val iconUrl: String = "",
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageDoc(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderPhotoUrl: String = "",
    val senderBadges: List<String> = emptyList(),
    val senderTitle: String = "",
    val senderRole: String = "PLAYER", // PLAYER or ADMIN
    val text: String = "",
    val mediaType: String = "TEXT", // TEXT, PHOTO, VIDEO, VOICE, DOCUMENT
    val mediaUrl: String = "",
    val fileName: String = "",
    val fileSizeBytes: Long = 0L,
    val mediaDurationSec: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GroupReportDoc(
    @DocumentId val id: String = "",
    val groupId: String = "",
    val groupName: String = "",
    val reporterUid: String = "",
    val reporterName: String = "",
    val reportedUid: String = "",
    val reportedName: String = "",
    val messageId: String = "",
    val messageExcerpt: String = "",
    val reason: String = "Spam / Abuse",
    val status: String = "OPEN", // OPEN, RESOLVED, DISMISSED
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CallRoomDoc(
    @DocumentId val id: String = "",
    val callType: String = "AUDIO", // AUDIO or VIDEO
    val scope: String = "DIRECT", // DIRECT, GROUP, ADMIN
    val title: String = "",
    val callerUid: String = "",
    val callerName: String = "",
    val callerPhotoUrl: String = "",
    val participantUids: List<String> = emptyList(),
    val acceptedUids: List<String> = emptyList(),
    val declinedUids: List<String> = emptyList(),
    val status: String = "RINGING", // RINGING, ACTIVE, ENDED
    val screenSharingUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CallIceCandidateDoc(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val toUid: String = "",
    val sdpMid: String = "",
    val sdpMLineIndex: Int = 0,
    val candidate: String = ""
)

data class AdminDirectoryMember(
    val userId: String,
    val displayName: String,
    val email: String,
    val photoUrl: String,
    val isOwner: Boolean,
    val online: Boolean,
    val profileStatus: String
)

object SocialIds {
    fun pairId(uidA: String, uidB: String): String =
        listOf(uidA.trim(), uidB.trim()).sorted().joinToString("__")

    fun adminRoomId(uidA: String, uidB: String): String =
        "adm_" + pairId(uidA, uidB)

    const val ADMIN_HQ_ROOM_ID = "hq_admins"

    fun formatFileSize(bytes: Long): String = when {
        bytes <= 0L -> ""
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
        else -> String.format(java.util.Locale.US, "%.1f MB", bytes.toFloat() / (1024f * 1024f))
    }

    fun isRecentlyOnline(lastActiveAtMillis: Long): Boolean {
        if (lastActiveAtMillis <= 0L) return false
        return (System.currentTimeMillis() - lastActiveAtMillis) <= 3 * 60_000L
    }
}
