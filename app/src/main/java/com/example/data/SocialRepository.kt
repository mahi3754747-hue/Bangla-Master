package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Firestore repository for v2.1 Social, Direct/Group Chat, Admin HQ Chat,
 * Group Spam Reports, Quick Profile Updates, and WebRTC Call Signaling.
 */
class SocialRepository(private val db: FirebaseFirestore) {

    private val auth = Firebase.auth

    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("অনুগ্রহ করে আগে লগইন করুন।")

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun lbDoc(uid: String) = db.collection("publicLeaderboard").document(uid)

    // --- Quick Profile Updates (Synced to both /users and /publicLeaderboard) ---
    suspend fun updateProfilePhoto(uid: String, photoUrl: String): Result<Unit> = runCatching {
        val batch = db.batch()
        batch.update(userDoc(uid), mapOf(
            "photoUrl" to photoUrl.trim().take(250_000),
            "updatedAt" to FieldValue.serverTimestamp()
        ))
        batch.set(lbDoc(uid), mapOf(
            "userId" to uid,
            "photoUrl" to photoUrl.trim().take(250_000),
            "updatedAt" to FieldValue.serverTimestamp()
        ), SetOptions.merge())
        batch.commit().await()
    }

    suspend fun updateProfileBanner(uid: String, bannerUrl: String): Result<Unit> = runCatching {
        val batch = db.batch()
        batch.update(userDoc(uid), mapOf(
            "bannerUrl" to bannerUrl.trim().take(250_000),
            "updatedAt" to FieldValue.serverTimestamp()
        ))
        batch.set(lbDoc(uid), mapOf(
            "userId" to uid,
            "bannerUrl" to bannerUrl.trim().take(250_000),
            "updatedAt" to FieldValue.serverTimestamp()
        ), SetOptions.merge())
        batch.commit().await()
    }

    suspend fun updateProfileStatus(uid: String, status: String): Result<Unit> = runCatching {
        val clean = status.trim().take(40).ifBlank { "Online" }
        val now = System.currentTimeMillis()
        val batch = db.batch()
        batch.update(userDoc(uid), mapOf(
            "profileStatus" to clean,
            "lastActiveAtMillis" to now,
            "updatedAt" to FieldValue.serverTimestamp()
        ))
        batch.set(lbDoc(uid), mapOf(
            "userId" to uid,
            "profileStatus" to clean,
            "lastActiveAtMillis" to now,
            "updatedAt" to FieldValue.serverTimestamp()
        ), SetOptions.merge())
        batch.commit().await()
    }

    suspend fun updateProfileBio(uid: String, bio: String): Result<Unit> = runCatching {
        val clean = bio.trim().take(220)
        val batch = db.batch()
        batch.update(userDoc(uid), mapOf(
            "bio" to clean,
            "updatedAt" to FieldValue.serverTimestamp()
        ))
        batch.set(lbDoc(uid), mapOf(
            "userId" to uid,
            "bio" to clean,
            "updatedAt" to FieldValue.serverTimestamp()
        ), SetOptions.merge())
        batch.commit().await()
    }

    suspend fun syncPublicPresence(uid: String) {
        if (uid.isBlank()) return
        val now = System.currentTimeMillis()
        runCatching {
            lbDoc(uid).set(
                mapOf(
                    "userId" to uid,
                    "lastActiveAtMillis" to now,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
        }
    }

    // --- Friends & Requests ---
    fun observeMyFriends(uid: String): Flow<List<FriendDoc>> = flow {
        emitAll(
            userDoc(uid).collection("friends")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FriendDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayName.lowercase() }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeIncomingRequests(uid: String): Flow<List<FriendRequestDoc>> = flow {
        emitAll(
            db.collection("friendRequests")
                .whereEqualTo("toUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FriendRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == "PENDING" }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeOutgoingRequests(uid: String): Flow<List<FriendRequestDoc>> = flow {
        emitAll(
            db.collection("friendRequests")
                .whereEqualTo("fromUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FriendRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == "PENDING" }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun sendFriendRequest(me: UserProfile, target: PublicLeaderboardDoc): Result<Unit> = runCatching {
        val uid = requireUid()
        require(target.userId.isNotBlank() && target.userId != uid) { "নিজেকে ফ্রেন্ড রিকোয়েস্ট পাঠানো যাবে না।" }
        val reqId = SocialIds.pairId(uid, target.userId)
        val reqRef = db.collection("friendRequests").document(reqId)
        val payload = mapOf(
            "fromUid" to uid,
            "fromName" to me.ign.ifBlank { me.displayName.ifBlank { "Player" } }.take(60),
            "fromUsername" to me.username.take(30),
            "fromPhotoUrl" to me.photoUrl.take(250_000),
            "fromBadges" to me.badges.take(25),
            "fromTitle" to me.equippedTitle.take(40),
            "toUid" to target.userId,
            "toName" to target.ign.ifBlank { target.displayName.ifBlank { "Player" } }.take(60),
            "toUsername" to target.username.take(30),
            "toPhotoUrl" to target.photoUrl.take(250_000),
            "status" to "PENDING",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        reqRef.set(payload).await()
    }

    suspend fun acceptFriendRequest(req: FriendRequestDoc, me: UserProfile): Result<Unit> = runCatching {
        val uid = requireUid()
        require(req.toUid == uid) { "অননুমোদিত রিকোয়েস্ট।" }
        val reqRef = db.collection("friendRequests").document(req.id.ifBlank { SocialIds.pairId(req.fromUid, req.toUid) })
        val myFriendRef = userDoc(uid).collection("friends").document(req.fromUid)
        val otherFriendRef = userDoc(req.fromUid).collection("friends").document(uid)

        val batch = db.batch()
        batch.update(reqRef, mapOf(
            "status" to "ACCEPTED",
            "updatedAt" to FieldValue.serverTimestamp()
        ))
        batch.set(myFriendRef, mapOf(
            "userId" to req.fromUid,
            "displayName" to req.fromName.ifBlank { "Player" },
            "ign" to req.fromName,
            "username" to req.fromUsername,
            "photoUrl" to req.fromPhotoUrl.take(250_000),
            "badges" to req.fromBadges.take(25),
            "equippedTitle" to req.fromTitle.take(40),
            "addedAt" to FieldValue.serverTimestamp()
        ))
        batch.set(otherFriendRef, mapOf(
            "userId" to uid,
            "displayName" to me.ign.ifBlank { me.displayName.ifBlank { "Player" } },
            "ign" to me.ign,
            "username" to me.username,
            "photoUrl" to me.photoUrl.take(250_000),
            "badges" to me.badges.take(25),
            "equippedTitle" to me.equippedTitle.take(40),
            "addedAt" to FieldValue.serverTimestamp()
        ))
        batch.commit().await()
    }

    suspend fun declineFriendRequest(reqId: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("friendRequests").document(reqId).delete().await()
    }

    suspend fun removeFriend(myUid: String, friendUid: String): Result<Unit> = runCatching {
        requireUid()
        val batch = db.batch()
        batch.delete(userDoc(myUid).collection("friends").document(friendUid))
        batch.delete(userDoc(friendUid).collection("friends").document(myUid))
        batch.commit().await()
    }

    // --- 1-on-1 Direct Chats ---
    fun observeMyDirectChats(uid: String): Flow<List<DirectChatThreadDoc>> = flow {
        emitAll(
            db.collection("directChats")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DirectChatThreadDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeDirectMessages(chatId: String): Flow<List<ChatMessageDoc>> = flow {
        emitAll(
            db.collection("directChats").document(chatId).collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun sendDirectMessage(
        me: UserProfile,
        targetUid: String,
        targetName: String,
        targetPhoto: String,
        text: String,
        mediaType: String = "TEXT",
        mediaUrl: String = "",
        fileName: String = "",
        fileSizeBytes: Long = 0L,
        mediaDurationSec: Long = 0L
    ): Result<String> = runCatching {
        val uid = requireUid()
        val chatId = SocialIds.pairId(uid, targetUid)
        val preview = buildMessagePreview(text, mediaType, fileName)
        val chatRef = db.collection("directChats").document(chatId)
        val msgRef = chatRef.collection("messages").document()
        val myName = me.ign.ifBlank { me.displayName.ifBlank { "Player" } }.take(60)
        val cleanTargetName = targetName.ifBlank { "Player" }.take(60)

        val batch = db.batch()
        batch.set(chatRef, mapOf(
            "memberUids" to listOf(uid, targetUid).sorted(),
            "memberNames" to mapOf(uid to myName, targetUid to cleanTargetName),
            "memberPhotos" to mapOf(uid to me.photoUrl.take(250_000), targetUid to targetPhoto.take(250_000)),
            "lastMessage" to preview.take(200),
            "lastSenderUid" to uid,
            "lastMessageType" to mediaType,
            "unreadFor" to listOf(targetUid),
            "updatedAt" to FieldValue.serverTimestamp()
        ), SetOptions.merge())

        batch.set(msgRef, buildMessagePayload(me, uid, myName, "PLAYER", text, mediaType, mediaUrl, fileName, fileSizeBytes, mediaDurationSec))
        batch.commit().await()
        chatId
    }

    suspend fun markDirectChatRead(chatId: String, uid: String) {
        if (chatId.isBlank() || uid.isBlank()) return
        runCatching {
            db.collection("directChats").document(chatId).update(
                mapOf(
                    "unreadFor" to FieldValue.arrayRemove(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    // --- Squad / Group Chats ---
    fun observeMyGroups(uid: String): Flow<List<GroupChatDoc>> = flow {
        emitAll(
            db.collection("groupChats")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GroupChatDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeGroupMessages(groupId: String): Flow<List<ChatMessageDoc>> = flow {
        emitAll(
            db.collection("groupChats").document(groupId).collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun createGroupChat(
        me: UserProfile,
        name: String,
        description: String,
        selectedFriends: List<FriendDoc>
    ): Result<GroupChatDoc> = runCatching {
        val uid = requireUid()
        val cleanName = name.trim().take(60)
        require(cleanName.length >= 2) { "গ্রুপের নাম কমপক্ষে ২ অক্ষরের দিন।" }
        val groupRef = db.collection("groupChats").document()
        val myName = me.ign.ifBlank { me.displayName.ifBlank { "Player" } }.take(60)
        val memberUids = (listOf(uid) + selectedFriends.map { it.friendUid.ifBlank { it.userId } })
            .filter { it.isNotBlank() }.distinct().take(50)
        val memberNames = buildMap {
            put(uid, myName)
            selectedFriends.forEach { f ->
                val fUid = f.friendUid.ifBlank { f.userId }
                if (fUid.isNotBlank()) put(fUid, f.ign.ifBlank { f.displayName.ifBlank { "Player" } }.take(40))
            }
        }
        val payload = mapOf(
            "name" to cleanName,
            "description" to description.trim().take(200),
            "ownerUid" to uid,
            "ownerName" to myName,
            "iconUrl" to "",
            "memberUids" to memberUids,
            "memberNames" to memberNames,
            "lastMessage" to "$myName গ্রুপটি তৈরি করেছেন",
            "lastSenderName" to myName,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        groupRef.set(payload).await()
        GroupChatDoc(
            id = groupRef.id,
            name = cleanName,
            description = description.trim().take(200),
            ownerUid = uid,
            ownerName = myName,
            memberUids = memberUids,
            memberNames = memberNames,
            lastMessage = "$myName গ্রুপটি তৈরি করেছেন",
            lastSenderName = myName
        )
    }

    suspend fun addMemberToGroup(groupId: String, memberUid: String, memberName: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("groupChats").document(groupId).update(
            mapOf(
                "memberUids" to FieldValue.arrayUnion(memberUid),
                "memberNames.$memberUid" to memberName.ifBlank { "Player" }.take(40),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun leaveGroup(groupId: String, uid: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("groupChats").document(groupId).update(
            mapOf(
                "memberUids" to FieldValue.arrayRemove(uid),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun sendGroupMessage(
        groupId: String,
        me: UserProfile,
        text: String,
        mediaType: String = "TEXT",
        mediaUrl: String = "",
        fileName: String = "",
        fileSizeBytes: Long = 0L,
        mediaDurationSec: Long = 0L
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val myName = me.ign.ifBlank { me.displayName.ifBlank { "Player" } }.take(60)
        val preview = buildMessagePreview(text, mediaType, fileName)
        val groupRef = db.collection("groupChats").document(groupId)
        val msgRef = groupRef.collection("messages").document()
        val batch = db.batch()
        batch.set(msgRef, buildMessagePayload(me, uid, myName, "PLAYER", text, mediaType, mediaUrl, fileName, fileSizeBytes, mediaDurationSec))
        batch.update(groupRef, mapOf(
            "lastMessage" to preview.take(200),
            "lastSenderName" to myName,
            "updatedAt" to FieldValue.serverTimestamp()
        ))
        batch.commit().await()
    }

    // --- Group Spam / Abuse Reports (Admin Queue) ---
    suspend fun submitGroupReport(report: GroupReportDoc): Result<Unit> = runCatching {
        val uid = requireUid()
        val ref = db.collection("groupReports").document()
        ref.set(mapOf(
            "groupId" to report.groupId,
            "groupName" to report.groupName.take(80),
            "reporterUid" to uid,
            "reporterName" to report.reporterName.ifBlank { "Player" }.take(60),
            "reportedUid" to report.reportedUid,
            "reportedName" to report.reportedName.ifBlank { "Player" }.take(60),
            "messageId" to report.messageId,
            "messageExcerpt" to report.messageExcerpt.take(300),
            "reason" to report.reason.ifBlank { "Spam / Abuse" }.take(120),
            "status" to "OPEN",
            "adminNote" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )).await()
    }

    fun observeAllGroupReports(): Flow<List<GroupReportDoc>> = flow {
        emitAll(
            db.collection("groupReports")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GroupReportDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun updateGroupReport(reportId: String, status: String, adminNote: String): Result<Unit> = runCatching {
        requireUid()
        db.collection("groupReports").document(reportId).update(
            mapOf(
                "status" to status,
                "adminNote" to adminNote.trim().take(240),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- Admin-Only Private HQ Chat & 1-on-1 Admin DMs ---
    fun observeAdminMessages(roomId: String): Flow<List<ChatMessageDoc>> = flow {
        emitAll(
            db.collection("adminChats").document(roomId).collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun sendAdminMessage(
        roomId: String,
        me: UserProfile,
        text: String,
        mediaType: String = "TEXT",
        mediaUrl: String = "",
        fileName: String = "",
        fileSizeBytes: Long = 0L,
        mediaDurationSec: Long = 0L
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val myName = me.displayName.ifBlank { me.ign.ifBlank { "Admin" } }.take(60)
        val preview = buildMessagePreview(text, mediaType, fileName)
        val roomRef = db.collection("adminChats").document(roomId)
        val msgRef = roomRef.collection("messages").document()
        val batch = db.batch()
        batch.set(roomRef, mapOf(
            "lastMessage" to preview.take(200),
            "lastSenderName" to myName,
            "updatedAt" to FieldValue.serverTimestamp()
        ), SetOptions.merge())
        batch.set(msgRef, buildMessagePayload(me, uid, myName, "ADMIN", text, mediaType, mediaUrl, fileName, fileSizeBytes, mediaDurationSec))
        batch.commit().await()
    }

    // --- WebRTC Call Rooms & Signaling via Firestore ---
    fun observeIncomingCalls(uid: String): Flow<List<CallRoomDoc>> = flow {
        emitAll(
            db.collection("callRooms")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CallRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { call ->
                            call.status == "RINGING" &&
                                call.callerUid != uid &&
                                uid !in call.acceptedUids &&
                                uid !in call.declinedUids
                        }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeCallRoom(callId: String): Flow<CallRoomDoc?> = flow {
        emitAll(
            db.collection("callRooms").document(callId)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(CallRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { emit(null) }
        )
    }

    suspend fun createCallRoom(
        callType: String,
        scope: String,
        title: String,
        caller: UserProfile,
        targetParticipantUids: List<String>
    ): Result<CallRoomDoc> = runCatching {
        val uid = requireUid()
        val participants = (listOf(uid) + targetParticipantUids).filter { it.isNotBlank() }.distinct().take(12)
        val callerName = caller.ign.ifBlank { caller.displayName.ifBlank { "Player" } }.take(60)
        val ref = db.collection("callRooms").document()
        val payload = mapOf(
            "callType" to if (callType == "VIDEO") "VIDEO" else "AUDIO",
            "scope" to scope,
            "title" to title.ifBlank { callerName }.take(80),
            "callerUid" to uid,
            "callerName" to callerName,
            "callerPhotoUrl" to caller.photoUrl.take(250_000),
            "participantUids" to participants,
            "acceptedUids" to listOf(uid),
            "declinedUids" to emptyList<String>(),
            "status" to "RINGING",
            "screenSharingUid" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        ref.set(payload).await()
        CallRoomDoc(
            id = ref.id,
            callType = if (callType == "VIDEO") "VIDEO" else "AUDIO",
            scope = scope,
            title = title.ifBlank { callerName }.take(80),
            callerUid = uid,
            callerName = callerName,
            callerPhotoUrl = caller.photoUrl,
            participantUids = participants,
            acceptedUids = listOf(uid),
            status = "RINGING"
        )
    }

    suspend fun acceptCall(callId: String, uid: String): Result<Unit> = runCatching {
        db.collection("callRooms").document(callId).update(
            mapOf(
                "acceptedUids" to FieldValue.arrayUnion(uid),
                "status" to "ACTIVE",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun endOrDeclineCall(callId: String, uid: String, isDecline: Boolean, endForAll: Boolean = false): Result<Unit> = runCatching {
        val updates = mutableMapOf<String, Any>(
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isDecline) {
            updates["declinedUids"] = FieldValue.arrayUnion(uid)
        }
        if (endForAll || !isDecline) {
            updates["status"] = "ENDED"
            updates["screenSharingUid"] = ""
        }
        db.collection("callRooms").document(callId).update(updates).await()
    }

    suspend fun setScreenSharingUid(callId: String, sharingUid: String): Result<Unit> = runCatching {
        db.collection("callRooms").document(callId).update(
            mapOf(
                "screenSharingUid" to sharingUid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun writeOffer(callId: String, fromUid: String, toUid: String, sdp: String) {
        runCatching {
            db.collection("callRooms").document(callId).collection("offers").document("${fromUid}__${toUid}")
                .set(mapOf("fromUid" to fromUid, "toUid" to toUid, "sdp" to sdp, "createdAt" to FieldValue.serverTimestamp()))
                .await()
        }
    }

    fun observeOffersFor(callId: String, myUid: String): Flow<List<Triple<String, String, String>>> = flow {
        emitAll(
            db.collection("callRooms").document(callId).collection("offers")
                .whereEqualTo("toUid", myUid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { d ->
                        val from = d.getString("fromUid") ?: return@mapNotNull null
                        val sdp = d.getString("sdp") ?: return@mapNotNull null
                        Triple(d.id, from, sdp)
                    }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun writeAnswer(callId: String, fromUid: String, toUid: String, sdp: String) {
        runCatching {
            db.collection("callRooms").document(callId).collection("answers").document("${fromUid}__${toUid}")
                .set(mapOf("fromUid" to fromUid, "toUid" to toUid, "sdp" to sdp, "createdAt" to FieldValue.serverTimestamp()))
                .await()
        }
    }

    fun observeAnswersFor(callId: String, myUid: String): Flow<List<Triple<String, String, String>>> = flow {
        emitAll(
            db.collection("callRooms").document(callId).collection("answers")
                .whereEqualTo("toUid", myUid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { d ->
                        val from = d.getString("fromUid") ?: return@mapNotNull null
                        val sdp = d.getString("sdp") ?: return@mapNotNull null
                        Triple(d.id, from, sdp)
                    }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun addIceCandidate(callId: String, fromUid: String, toUid: String, sdpMid: String, sdpMLineIndex: Int, candidate: String) {
        runCatching {
            db.collection("callRooms").document(callId).collection("iceCandidates")
                .add(mapOf(
                    "fromUid" to fromUid,
                    "toUid" to toUid,
                    "sdpMid" to sdpMid,
                    "sdpMLineIndex" to sdpMLineIndex,
                    "candidate" to candidate,
                    "createdAt" to FieldValue.serverTimestamp()
                ))
                .await()
        }
    }

    fun observeIceCandidatesFor(callId: String, myUid: String): Flow<List<CallIceCandidateDoc>> = flow {
        emitAll(
            db.collection("callRooms").document(callId).collection("iceCandidates")
                .whereEqualTo("toUid", myUid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CallIceCandidateDoc::class.java)
                }
                .catch { emit(emptyList()) }
        )
    }

    // --- Helpers ---
    private fun buildMessagePreview(text: String, mediaType: String, fileName: String): String =
        text.trim().ifBlank {
            when (mediaType) {
                "PHOTO" -> "📷 ছবি পাঠিয়েছেন"
                "VIDEO" -> "🎥 ভিডিও পাঠিয়েছেন"
                "VOICE" -> "🎤 ভয়েস মেসেজ"
                "DOCUMENT" -> "📄 ${fileName.ifBlank { "ডকুমেন্ট" }}"
                else -> "বার্তা"
            }
        }

    private fun buildMessagePayload(
        me: UserProfile,
        uid: String,
        senderName: String,
        senderRole: String,
        text: String,
        mediaType: String,
        mediaUrl: String,
        fileName: String,
        fileSizeBytes: Long,
        mediaDurationSec: Long
    ): Map<String, Any> = mapOf(
        "senderUid" to uid,
        "senderName" to senderName,
        "senderPhotoUrl" to me.photoUrl.take(250_000),
        "senderBadges" to me.badges.take(25),
        "senderTitle" to me.equippedTitle.take(40),
        "senderRole" to senderRole,
        "text" to buildMessagePreview(text, mediaType, fileName).take(1000),
        "mediaType" to mediaType,
        "mediaUrl" to mediaUrl.take(250_000),
        "fileName" to fileName.take(100),
        "fileSizeBytes" to fileSizeBytes.coerceAtLeast(0L),
        "mediaDurationSec" to mediaDurationSec.coerceIn(0L, 600L),
        "createdAt" to FieldValue.serverTimestamp()
    )
}
