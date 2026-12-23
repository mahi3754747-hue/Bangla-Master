package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CallRoomDoc
import com.example.data.ChatMessageDoc
import com.example.data.DirectChatThreadDoc
import com.example.data.FriendDoc
import com.example.data.FriendRequestDoc
import com.example.data.GroupChatDoc
import com.example.data.GroupReportDoc
import com.example.data.MediaStorageRepository
import com.example.data.PublicLeaderboardDoc
import com.example.data.SocialIds
import com.example.data.SocialRepository
import com.example.data.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

sealed interface ActiveConversation {
    val title: String
    val subtitle: String

    data class Direct(
        val chatId: String,
        val peerUid: String,
        val peerName: String,
        val peerPhotoUrl: String
    ) : ActiveConversation {
        override val title: String get() = peerName.ifBlank { "Player" }
        override val subtitle: String get() = "১-অন-১ চ্যাট"
    }

    data class Group(
        val group: GroupChatDoc
    ) : ActiveConversation {
        override val title: String get() = group.name
        override val subtitle: String get() = "${group.memberUids.size} জন সদস্য"
    }

    data class AdminRoom(
        val roomId: String,
        val roomTitle: String,
        val participantUids: List<String>,
        val isHq: Boolean
    ) : ActiveConversation {
        override val title: String get() = roomTitle
        override val subtitle: String get() = if (isHq) "Admin HQ • শুধুমাত্র অ্যাডমিন" else "অ্যাডমিন প্রাইভেট চ্যাট"
    }
}

class SocialViewModel(
    val socialRepository: SocialRepository,
    val currentUserId: String
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val events = _events.asSharedFlow()

    private val _isUploading = MutableStateFlow(false)
    val isUploading: StateFlow<Boolean> = _isUploading.asStateFlow()

    private val _activeConversation = MutableStateFlow<ActiveConversation?>(null)
    val activeConversation: StateFlow<ActiveConversation?> = _activeConversation.asStateFlow()

    private val _activeCallRoom = MutableStateFlow<CallRoomDoc?>(null)
    val activeCallRoom: StateFlow<CallRoomDoc?> = _activeCallRoom.asStateFlow()

    val friends: StateFlow<List<FriendDoc>> = socialRepository.observeMyFriends(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val incomingRequests: StateFlow<List<FriendRequestDoc>> = socialRepository.observeIncomingRequests(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val outgoingRequests: StateFlow<List<FriendRequestDoc>> = socialRepository.observeOutgoingRequests(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val directChats: StateFlow<List<DirectChatThreadDoc>> = socialRepository.observeMyDirectChats(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val groups: StateFlow<List<GroupChatDoc>> = socialRepository.observeMyGroups(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val incomingCalls: StateFlow<List<CallRoomDoc>> = socialRepository.observeIncomingCalls(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val unreadBadgeCount: StateFlow<Int> = combine(incomingRequests, directChats) { reqs, chats ->
        reqs.size + chats.count { currentUserId in it.unreadFor }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    fun observeAllGroupReports(): Flow<List<GroupReportDoc>> = socialRepository.observeAllGroupReports()

    fun observeMessages(conv: ActiveConversation): Flow<List<ChatMessageDoc>> = when (conv) {
        is ActiveConversation.Direct -> socialRepository.observeDirectMessages(conv.chatId)
        is ActiveConversation.Group -> socialRepository.observeGroupMessages(conv.group.id)
        is ActiveConversation.AdminRoom -> socialRepository.observeAdminMessages(conv.roomId)
    }

    fun openConversation(conv: ActiveConversation) {
        _activeConversation.value = conv
        if (conv is ActiveConversation.Direct) {
            viewModelScope.launch { socialRepository.markDirectChatRead(conv.chatId, currentUserId) }
        }
    }

    fun openDirectWith(peerUid: String, peerName: String, peerPhotoUrl: String) {
        if (peerUid.isBlank() || peerUid == currentUserId) return
        val chatId = SocialIds.pairId(currentUserId, peerUid)
        openConversation(ActiveConversation.Direct(chatId, peerUid, peerName, peerPhotoUrl))
    }

    fun closeConversation() {
        _activeConversation.value = null
    }

    // --- Quick Profile Updates (Direct on Main Profile Tab) ---
    fun uploadProfilePhoto(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isUploading.value = true
            val res = MediaStorageRepository.uploadImage(context, uri, "profile_photos/$currentUserId", maxDimension = 720)
            res.onSuccess { url ->
                socialRepository.updateProfilePhoto(currentUserId, url)
                    .onSuccess { _events.tryEmit("প্রোফাইল ছবি আপডেট হয়েছে!") }
                    .onFailure { _events.tryEmit(it.message ?: "ছবি সেভ হয়নি।") }
            }.onFailure { _events.tryEmit(it.message ?: "ছবি আপলোড হয়নি।") }
            _isUploading.value = false
        }
    }

    fun uploadProfileBanner(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isUploading.value = true
            val res = MediaStorageRepository.uploadImage(context, uri, "profile_banners/$currentUserId", maxDimension = 1080)
            res.onSuccess { url ->
                socialRepository.updateProfileBanner(currentUserId, url)
                    .onSuccess { _events.tryEmit("প্রোফাইল ব্যানার আপডেট হয়েছে!") }
                    .onFailure { _events.tryEmit(it.message ?: "ব্যানার সেভ হয়নি।") }
            }.onFailure { _events.tryEmit(it.message ?: "ব্যানার আপলোড হয়নি।") }
            _isUploading.value = false
        }
    }

    fun updateStatus(status: String) {
        viewModelScope.launch {
            socialRepository.updateProfileStatus(currentUserId, status)
                .onSuccess { _events.tryEmit("স্ট্যাটাস আপডেট: $status") }
                .onFailure { _events.tryEmit(it.message ?: "স্ট্যাটাস আপডেট হয়নি।") }
        }
    }

    fun updateBio(bio: String) {
        viewModelScope.launch {
            socialRepository.updateProfileBio(currentUserId, bio)
                .onSuccess { _events.tryEmit("বায়ো সেভ হয়েছে!") }
                .onFailure { _events.tryEmit(it.message ?: "বায়ো সেভ হয়নি।") }
        }
    }

    // --- Friend Actions ---
    fun sendFriendRequest(me: UserProfile, target: PublicLeaderboardDoc) {
        viewModelScope.launch {
            socialRepository.sendFriendRequest(me, target)
                .onSuccess { _events.tryEmit("ফ্রেন্ড রিকোয়েস্ট পাঠানো হয়েছে!") }
                .onFailure { _events.tryEmit(it.message ?: "রিকোয়েস্ট পাঠানো যায়নি।") }
        }
    }

    fun acceptFriendRequest(req: FriendRequestDoc, me: UserProfile) {
        viewModelScope.launch {
            socialRepository.acceptFriendRequest(req, me)
                .onSuccess { _events.tryEmit("${req.fromName} এখন আপনার বন্ধু!") }
                .onFailure { _events.tryEmit(it.message ?: "রিকোয়েস্ট গ্রহণ হয়নি।") }
        }
    }

    fun declineFriendRequest(reqId: String) {
        viewModelScope.launch {
            socialRepository.declineFriendRequest(reqId)
                .onSuccess { _events.tryEmit("রিকোয়েস্ট বাতিল হয়েছে।") }
                .onFailure { _events.tryEmit(it.message ?: "বাতিল করা যায়নি।") }
        }
    }

    fun removeFriend(friendUid: String) {
        viewModelScope.launch {
            socialRepository.removeFriend(currentUserId, friendUid)
                .onSuccess { _events.tryEmit("ফ্রেন্ড লিস্ট থেকে সরানো হয়েছে।") }
                .onFailure { _events.tryEmit(it.message ?: "সরানো যায়নি।") }
        }
    }

    // --- Groups ---
    fun createGroup(me: UserProfile, name: String, description: String, members: List<FriendDoc>, onCreated: (GroupChatDoc) -> Unit = {}) {
        viewModelScope.launch {
            socialRepository.createGroupChat(me, name, description, members)
                .onSuccess { grp ->
                    _events.tryEmit("গ্রুপ '${grp.name}' তৈরি হয়েছে!")
                    onCreated(grp)
                }
                .onFailure { _events.tryEmit(it.message ?: "গ্রুপ তৈরি হয়নি।") }
        }
    }

    fun addMemberToGroup(groupId: String, uid: String, name: String) {
        viewModelScope.launch {
            socialRepository.addMemberToGroup(groupId, uid, name)
                .onSuccess { _events.tryEmit("$name-কে গ্রুপে যুক্ত করা হয়েছে!") }
                .onFailure { _events.tryEmit(it.message ?: "সদস্য যুক্ত করা যায়নি।") }
        }
    }

    fun leaveGroup(groupId: String) {
        viewModelScope.launch {
            socialRepository.leaveGroup(groupId, currentUserId)
                .onSuccess {
                    _events.tryEmit("আপনি গ্রুপ থেকে বের হয়ে গেছেন।")
                    if ((_activeConversation.value as? ActiveConversation.Group)?.group?.id == groupId) {
                        _activeConversation.value = null
                    }
                }
                .onFailure { _events.tryEmit(it.message ?: "গ্রুপ ছাড়া যায়নি।") }
        }
    }

    // --- Sending Messages (Text, Photo, Video, Voice, Document) ---
    fun sendTextMessage(conv: ActiveConversation, me: UserProfile, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            dispatchMessage(conv, me, text, "TEXT", "", "", 0L, 0L)
        }
    }

    fun sendPhotoMessage(context: Context, conv: ActiveConversation, me: UserProfile, uri: Uri) {
        viewModelScope.launch {
            _isUploading.value = true
            val folder = storageFolderFor(conv)
            val res = MediaStorageRepository.uploadImage(context, uri, folder, maxDimension = 1024)
            res.onSuccess { url -> dispatchMessage(conv, me, "", "PHOTO", url, "", 0L, 0L) }
                .onFailure { _events.tryEmit(it.message ?: "ছবি পাঠানো যায়নি।") }
            _isUploading.value = false
        }
    }

    fun sendVideoMessage(context: Context, conv: ActiveConversation, me: UserProfile, uri: Uri) {
        viewModelScope.launch {
            _isUploading.value = true
            val res = MediaStorageRepository.uploadVideo(context, uri, storageFolderFor(conv))
            res.onSuccess { url -> dispatchMessage(conv, me, "", "VIDEO", url, "", 0L, 0L) }
                .onFailure { _events.tryEmit(it.message ?: "ভিডিও পাঠানো যায়নি।") }
            _isUploading.value = false
        }
    }

    fun sendVoiceMessage(conv: ActiveConversation, me: UserProfile, file: File, durationSec: Long) {
        viewModelScope.launch {
            _isUploading.value = true
            val res = MediaStorageRepository.uploadVoiceFile(file, storageFolderFor(conv))
            res.onSuccess { url -> dispatchMessage(conv, me, "", "VOICE", url, file.name, file.length(), durationSec) }
                .onFailure { _events.tryEmit(it.message ?: "ভয়েস মেসেজ পাঠানো যায়নি।") }
            runCatching { file.delete() }
            _isUploading.value = false
        }
    }

    fun sendDocumentMessage(context: Context, conv: ActiveConversation, me: UserProfile, uri: Uri) {
        viewModelScope.launch {
            _isUploading.value = true
            val res = MediaStorageRepository.uploadDocument(context, uri, storageFolderFor(conv))
            res.onSuccess { doc -> dispatchMessage(conv, me, "", "DOCUMENT", doc.url, doc.fileName, doc.sizeBytes, 0L) }
                .onFailure { _events.tryEmit(it.message ?: "ডকুমেন্ট পাঠানো যায়নি।") }
            _isUploading.value = false
        }
    }

    private suspend fun dispatchMessage(
        conv: ActiveConversation,
        me: UserProfile,
        text: String,
        mediaType: String,
        mediaUrl: String,
        fileName: String,
        fileSizeBytes: Long,
        durationSec: Long
    ) {
        val result = when (conv) {
            is ActiveConversation.Direct -> socialRepository.sendDirectMessage(
                me, conv.peerUid, conv.peerName, conv.peerPhotoUrl, text, mediaType, mediaUrl, fileName, fileSizeBytes, durationSec
            ).map { Unit }
            is ActiveConversation.Group -> socialRepository.sendGroupMessage(
                conv.group.id, me, text, mediaType, mediaUrl, fileName, fileSizeBytes, durationSec
            )
            is ActiveConversation.AdminRoom -> socialRepository.sendAdminMessage(
                conv.roomId, me, text, mediaType, mediaUrl, fileName, fileSizeBytes, durationSec
            )
        }
        result.onFailure { _events.tryEmit(it.message ?: "মেসেজ পাঠানো যায়নি।") }
    }

    private fun storageFolderFor(conv: ActiveConversation): String = when (conv) {
        is ActiveConversation.Direct -> "direct_chats/${conv.chatId}"
        is ActiveConversation.Group -> "group_chats/${conv.group.id}"
        is ActiveConversation.AdminRoom -> "admin_chats/${conv.roomId}"
    }

    // --- Group Reports ---
    fun submitGroupReport(report: GroupReportDoc) {
        viewModelScope.launch {
            socialRepository.submitGroupReport(report)
                .onSuccess { _events.tryEmit("রিপোর্ট অ্যাডমিনের কাছে পাঠানো হয়েছে।") }
                .onFailure { _events.tryEmit(it.message ?: "রিপোর্ট পাঠানো যায়নি।") }
        }
    }

    fun updateGroupReport(reportId: String, status: String, adminNote: String) {
        viewModelScope.launch {
            socialRepository.updateGroupReport(reportId, status, adminNote)
                .onSuccess { _events.tryEmit("গ্রুপ রিপোর্ট আপডেট: $status") }
                .onFailure { _events.tryEmit(it.message ?: "আপডেট হয়নি।") }
        }
    }

    // --- WebRTC Call Room Controls ---
    fun startCall(
        me: UserProfile,
        callType: String,
        scope: String,
        title: String,
        targetUids: List<String>
    ) {
        if (targetUids.none { it.isNotBlank() && it != currentUserId }) {
            _events.tryEmit("কল করার মতো কোনো সদস্য নেই।")
            return
        }
        viewModelScope.launch {
            socialRepository.createCallRoom(callType, scope, title, me, targetUids)
                .onSuccess { room -> _activeCallRoom.value = room }
                .onFailure { _events.tryEmit(it.message ?: "কল শুরু করা যায়নি।") }
        }
    }

    fun acceptIncomingCall(call: CallRoomDoc) {
        viewModelScope.launch {
            socialRepository.acceptCall(call.id, currentUserId)
                .onSuccess { _activeCallRoom.value = call.copy(status = "ACTIVE") }
                .onFailure { _events.tryEmit(it.message ?: "কল রিসিভ করা যায়নি।") }
        }
    }

    fun declineIncomingCall(call: CallRoomDoc) {
        viewModelScope.launch {
            val shouldEnd = call.scope == "DIRECT"
            socialRepository.endOrDeclineCall(call.id, currentUserId, isDecline = true, endForAll = shouldEnd)
        }
    }

    fun leaveOrEndActiveCall() {
        val room = _activeCallRoom.value ?: return
        _activeCallRoom.value = null
        viewModelScope.launch {
            val endForAll = room.scope == "DIRECT" || room.callerUid == currentUserId
            socialRepository.endOrDeclineCall(room.id, currentUserId, isDecline = false, endForAll = endForAll)
        }
    }

    fun setActiveCallEndedLocally() {
        _activeCallRoom.value = null
    }

    /**
     * Records & sends a quick voice note directly from inside an active WebRTC call
     * into the corresponding Direct, Group, or Admin chat thread.
     */
    fun sendVoiceMessageForCall(
        callRoom: CallRoomDoc,
        me: UserProfile,
        file: File,
        durationSec: Long
    ) {
        viewModelScope.launch {
            _isUploading.value = true
            val conv: ActiveConversation? = when (callRoom.scope.uppercase()) {
                "DIRECT" -> {
                    val peerUid = callRoom.participantUids.firstOrNull { it.isNotBlank() && it != currentUserId }
                        ?: callRoom.callerUid.takeIf { it.isNotBlank() && it != currentUserId }
                    if (peerUid != null) {
                        val peerName = if (callRoom.callerUid == peerUid) callRoom.callerName else callRoom.title
                        ActiveConversation.Direct(
                            chatId = SocialIds.pairId(currentUserId, peerUid),
                            peerUid = peerUid,
                            peerName = peerName,
                            peerPhotoUrl = if (callRoom.callerUid == peerUid) callRoom.callerPhotoUrl else ""
                        )
                    } else null
                }
                "ADMIN" -> ActiveConversation.AdminRoom(
                    roomId = SocialIds.ADMIN_HQ_ROOM_ID,
                    roomTitle = callRoom.title.ifBlank { "Admin HQ" },
                    participantUids = callRoom.participantUids,
                    isHq = true
                )
                "GROUP" -> {
                    val matched = groups.value.firstOrNull { it.name.equals(callRoom.title, ignoreCase = true) }
                        ?: groups.value.firstOrNull { grp ->
                            callRoom.participantUids.any { it != currentUserId && it in grp.memberUids }
                        }
                    matched?.let { ActiveConversation.Group(it) }
                }
                else -> _activeConversation.value
            }
            val targetConv = conv ?: _activeConversation.value
            if (targetConv == null) {
                _events.tryEmit("ভয়েস নোট পাঠানোর জন্য চ্যাট থ্রেড পাওয়া যায়নি।")
                runCatching { file.delete() }
                _isUploading.value = false
                return@launch
            }
            val res = MediaStorageRepository.uploadVoiceFile(file, storageFolderFor(targetConv))
            res.onSuccess { url ->
                dispatchMessage(targetConv, me, "", "VOICE", url, file.name, file.length(), durationSec)
                _events.tryEmit("কলের ভেতর থেকে ভয়েস নোট পাঠানো হয়েছে (${durationSec}s)!")
            }.onFailure {
                _events.tryEmit(it.message ?: "ভয়েস মেসেজ পাঠানো যায়নি।")
            }
            runCatching { file.delete() }
            _isUploading.value = false
        }
    }
}
