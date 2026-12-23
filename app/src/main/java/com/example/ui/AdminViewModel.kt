package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminRepository
import com.example.data.AdminRoleDoc
import com.example.data.AppSettings
import com.example.data.FairPlayReportDoc
import com.example.data.TopUpPackageDoc
import com.example.data.GameModeDoc
import com.example.data.MatchRegistration
import com.example.data.MissionDoc
import com.example.data.ParsedPaymentSms
import com.example.data.PaymentSmsRecord
import com.example.data.RulesConfig
import com.example.data.SpinConfig
import com.example.data.SpinSegment
import com.example.data.SupportMessage
import com.example.data.SupportThread
import com.example.data.SupportTicketDoc
import com.example.data.TopUpOrder
import com.example.data.TournamentDoc
import com.example.data.TutorialsConfig
import com.example.data.UserProfile
import com.example.data.V2Repository
import com.example.data.VideoPromoSubmission
import com.example.data.WalletTransaction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val adminRepo: AdminRepository,
    private val v2Repo: V2Repository
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    val users: StateFlow<List<UserProfile>> = adminRepo.observeAllUsers()
        .catch { e -> handleErr("users", e); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val transactions: StateFlow<List<WalletTransaction>> = adminRepo.observeAllTransactions()
        .catch { e -> handleErr("transactions", e); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val topUpOrders: StateFlow<List<TopUpOrder>> = adminRepo.observeAllTopUpOrders()
        .catch { e -> handleErr("topupOrders", e); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val videoPromos: StateFlow<List<VideoPromoSubmission>> = adminRepo.observeAllVideoPromos()
        .catch { e -> handleErr("videoPromos", e); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val registrations: StateFlow<List<MatchRegistration>> = adminRepo.observeAllRegistrations()
        .catch { e -> handleErr("registrations", e); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val supportThreads: StateFlow<List<SupportThread>> = adminRepo.observeAllSupportThreads()
        .catch { e -> handleErr("supportChats", e); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val gameModes: StateFlow<List<GameModeDoc>> = adminRepo.observeAllGameModes()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val tournaments: StateFlow<List<TournamentDoc>> = adminRepo.observeAllTournaments()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminRoles: StateFlow<List<AdminRoleDoc>> = adminRepo.observeAdminRoles()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val paymentSmsInbox: StateFlow<List<PaymentSmsRecord>> = adminRepo.observePaymentSmsInbox()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val fairPlayReports: StateFlow<List<FairPlayReportDoc>> = adminRepo.observeAllFairPlayReports()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val supportTickets: StateFlow<List<SupportTicketDoc>> = adminRepo.observeAllSupportTickets()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val rulesConfig: StateFlow<RulesConfig> = v2Repo.observeRulesConfig()
        .catch { emit(RulesConfig()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), RulesConfig())

    val missions: StateFlow<List<MissionDoc>> = v2Repo.observeMissions()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val topUpPackages: StateFlow<List<TopUpPackageDoc>> = adminRepo.observeAllTopUpPackages()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun observeThreadMessages(userId: String): Flow<List<SupportMessage>> =
        adminRepo.observeThreadMessages(userId)

    private fun handleErr(name: String, e: Throwable) {
        if (e is CancellationException) throw e
        Log.w("AdminVM", "Admin stream error ($name)", e)
        _events.tryEmit("লোড করতে সমস্যা ($name): ${e.localizedMessage ?: "Permission denied"}")
    }

    fun saveGameMode(mode: GameModeDoc) = runAction("গেম মোড '${mode.title}' সেভ হয়েছে!") {
        adminRepo.saveGameMode(mode)
    }

    fun deleteGameMode(modeId: String) = runAction("গেম মোড ডিলিট করা হয়েছে।") {
        adminRepo.deleteGameMode(modeId)
    }

    fun saveTournament(doc: TournamentDoc) = runAction("ম্যাচ '${doc.title}' সেভ হয়েছে!") {
        adminRepo.saveTournament(doc)
    }

    fun deleteTournament(id: String) = runAction("ম্যাচ ডিলিট করা হয়েছে।") {
        adminRepo.deleteTournament(id)
    }

    fun publishMatchRoom(
        tournament: TournamentDoc,
        roomId: String,
        roomPassword: String,
        status: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepo.publishMatchRoom(
                tournament = tournament,
                roomId = roomId,
                roomPassword = roomPassword,
                status = status,
                regsForMatch = registrations.value
            )
            _isBusy.value = false
            res.onSuccess { count ->
                _events.tryEmit("Room ID পাবলিশ সফল! $count জন প্লেয়ারকে নোটিফিকেশন পাঠানো হয়েছে।")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Room ID পাবলিশ করা যায়নি")
            }
        }
    }

    fun updateFairPlayReport(report: FairPlayReportDoc, status: String, note: String) =
        runAction("Fair Play রিপোর্ট স্ট্যাটাস '$status' করা হয়েছে!") {
            adminRepo.updateFairPlayReport(report, status, note)
        }

    fun replySupportTicket(ticket: SupportTicketDoc, status: String, reply: String) =
        runAction("Support Ticket আপডেট ও রিপ্লাই পাঠানো হয়েছে!") {
            adminRepo.replySupportTicket(ticket, status, reply)
        }

    fun assignPlayerBadges(user: UserProfile, badges: List<String>) =
        runAction("${user.displayName}-এর ব্যাজ আপডেট হয়েছে!") {
            adminRepo.assignPlayerBadges(user, badges)
        }

    fun awardWinningPrize(user: UserProfile, amount: Long, note: String) =
        runAction("${user.displayName}-কে ৳$amount উইনিং প্রাইজ পাঠানো হয়েছে!") {
            adminRepo.awardWinningPrize(user, amount, note)
        }

    fun replyToSupportChat(userId: String, playerName: String, text: String) =
        runAction("সাপোর্ট রিপ্লাই পাঠানো হয়েছে!") {
            adminRepo.replyToSupportChat(userId, playerName, text)
        }

    fun saveSpinConfig(config: SpinConfig) = runAction("ডেইলি স্পিন সেটিংস সেভ হয়েছে!") {
        adminRepo.saveSpinConfig(config)
    }

    fun saveTutorialsConfig(config: TutorialsConfig) = runAction("টিউটোরিয়াল ভিডিও লিংক সেভ হয়েছে!") {
        adminRepo.saveTutorialsConfig(config)
    }

    fun approveDeposit(tx: WalletTransaction) = runAction("৳${tx.amount} ডিপোজিট অ্যাপ্রুভ হয়েছে!") {
        adminRepo.approveDeposit(tx)
    }

    fun rejectDeposit(tx: WalletTransaction) = runAction("ডিপোজিট বাতিল করা হয়েছে।") {
        adminRepo.rejectDeposit(tx)
    }

    fun completeWithdraw(tx: WalletTransaction) = runAction("৳${tx.amount} উইথড্র Paid মার্ক করা হয়েছে!") {
        adminRepo.completeWithdraw(tx)
    }

    fun rejectWithdraw(tx: WalletTransaction) = runAction("উইথড্র বাতিল করে ৳${tx.amount} রিফান্ড করা হয়েছে।") {
        adminRepo.rejectWithdraw(tx)
    }

    fun deliverTopUp(order: TopUpOrder) = runAction("${order.packageName} ডেলিভার্ড মার্ক হয়েছে!") {
        adminRepo.deliverTopUpOrder(order)
    }

    fun rejectTopUp(order: TopUpOrder, reason: String = "") =
        runAction("${order.packageName} বাতিল ও রিফান্ড প্রসেস হয়েছে!") {
            adminRepo.rejectTopUpOrder(order, reason)
        }

    fun saveTopUpPackage(pkg: TopUpPackageDoc) =
        runAction("টপ-আপ প্যাকেজ '${pkg.diamonds}' সেভ হয়েছে!") {
            adminRepo.saveTopUpPackage(pkg)
        }

    fun deleteTopUpPackage(id: String) =
        runAction("টপ-আপ প্যাকেজ ডিলিট করা হয়েছে।") {
            adminRepo.deleteTopUpPackage(id)
        }

    fun approveVideoPromo(promo: VideoPromoSubmission, reward: Long) =
        runAction("ভিডিও অ্যাপ্রুভ ও ৳$reward বোনাস পাঠানো হয়েছে!") {
            adminRepo.approveVideoPromo(promo, reward)
        }

    fun rejectVideoPromo(promo: VideoPromoSubmission) = runAction("ভিডিও লিংক বাতিল করা হয়েছে।") {
        adminRepo.rejectVideoPromo(promo)
    }

    fun updateRoom(reg: MatchRegistration, roomId: String, roomPass: String, status: String) =
        runAction("Room ID আপডেট হয়েছে ও প্লেয়ারকে জানানো হয়েছে!") {
            adminRepo.updateMatchRoom(reg, roomId, roomPass, status)
        }

    fun adjustUserBalance(user: UserProfile, newDeposit: Long, newWinning: Long, note: String) =
        runAction("${user.displayName}-এর ব্যালেন্স আপডেট হয়েছে!") {
            adminRepo.adjustUserBalance(user, newDeposit, newWinning, note)
        }

    fun adjustUserWalletBucket(
        user: UserProfile,
        bucket: String,
        isAdd: Boolean,
        amount: Long,
        note: String
    ) {
        val actionWord = if (isAdd) "যোগ" else "কাটা"
        runAction("${user.displayName}-এর $bucket ব্যালেন্সে ৳$amount $actionWord হয়েছে!") {
            adminRepo.adjustUserWalletBucket(user, bucket, isAdd, amount, note)
        }
    }

    fun updatePlayerAccountStatus(user: UserProfile, newStatus: String, reason: String) {
        val label = when (newStatus.uppercase()) {
            "SUSPENDED" -> "সাসপেন্ড"
            "BANNED" -> "ব্যান"
            else -> "Active"
        }
        runAction("${user.displayName}-এর অ্যাকাউন্ট '$label' করা হয়েছে!") {
            adminRepo.updatePlayerAccountStatus(user, newStatus, reason)
        }
    }

    fun saveSettings(settings: AppSettings) = runAction("অ্যাপ সেটিংস ও অটো ডিপোজিট সেভ হয়েছে!") {
        adminRepo.saveAppSettings(settings)
    }

    fun grantAdminRole(email: String, displayName: String) =
        runAction("$email-কে অ্যাডমিন প্যানেল দেওয়া হয়েছে!") {
            adminRepo.grantAdminRole(email, displayName)
        }

    fun revokeAdminRole(email: String) =
        runAction("$email-এর অ্যাডমিন অ্যাক্সেস রিমুভ করা হয়েছে।") {
            adminRepo.revokeAdminRole(email)
        }

    fun uploadPaymentSmsRaw(rawSms: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = adminRepo.uploadPaymentSmsRaw(rawSms)
            _isBusy.value = false
            res.onSuccess { p ->
                _events.tryEmit("আপলোড সফল: ${p.method} ৳${p.amount} (${p.trxId})")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "SMS পার্স করতে পারেনি")
            }
        }
    }

    fun uploadManualPaymentSms(trxId: String, method: String, amount: Long, sender: String) =
        runAction("TrxID ${trxId.uppercase()} (৳$amount) আপলোড হয়েছে!") {
            adminRepo.uploadParsedPaymentSms(
                ParsedPaymentSms(
                    trxId = trxId.trim().uppercase(),
                    method = method,
                    amount = amount,
                    senderNumber = sender.trim(),
                    rawMessage = "Manual Admin Entry: $method ৳$amount $trxId"
                )
            )
        }

    fun deletePaymentSms(trxId: String) = runAction("TrxID $trxId ডিলিট করা হয়েছে।") {
        adminRepo.deletePaymentSms(trxId)
    }

    fun saveRulesConfig(config: RulesConfig) = runAction("অ্যাপ ও ম্যাচ রুলস আপডেট হয়েছে!") {
        v2Repo.saveRulesConfig(config)
    }

    fun saveMission(mission: MissionDoc) = runAction("মিশন '${mission.title}' সেভ হয়েছে!") {
        v2Repo.saveMission(mission)
    }

    fun deleteMission(missionId: String) = runAction("মিশন ডিলিট হয়েছে।") {
        v2Repo.deleteMission(missionId)
    }

    fun grantGiftBox(
        targetUserId: String,
        title: String,
        rewardType: String,
        amountBdt: Long,
        matchId: String = "",
        matchTitle: String = "",
        titleId: String = ""
    ) = runAction("গিফট বক্স সফলভাবে পাঠানো হয়েছে!") {
        v2Repo.grantGiftBox(targetUserId, title, rewardType, amountBdt, matchId, matchTitle, titleId)
    }

    fun createCustomSpinGrant(
        title: String,
        targetUserId: String,
        segments: List<SpinSegment>
    ) = runAction("কাস্টম স্পিন সফলভাবে তৈরি ও পাঠানো হয়েছে!") {
        v2Repo.createCustomSpinGrant(title, targetUserId, segments)
    }

    fun sendAdminNotification(
        targetUsers: List<UserProfile>,
        title: String,
        body: String,
        category: String = "PROMO"
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = v2Repo.sendAdminNotification(targetUsers, title, body, category)
            _isBusy.value = false
            res.onSuccess { count ->
                _events.tryEmit("$count জন প্লেয়ারের ফোনে নোটিফিকেশন পাঠানো হয়েছে!")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "নোটিফিকেশন পাঠানো যায়নি")
            }
        }
    }

    fun scoreMatchRegistration(
        reg: MatchRegistration,
        kills: Long,
        position: Long,
        prizeBdt: Long,
        xpGain: Long,
        settings: AppSettings
    ) = runAction("${reg.ign}-এর রেজাল্ট ও প্রাইজ (৳$prizeBdt, +$xpGain XP) যোগ হয়েছে!") {
        v2Repo.scoreMatchRegistration(reg, kills, position, prizeBdt, xpGain, settings)
    }

    fun suspendPlayerWithDuration(
        user: UserProfile,
        newStatus: String,
        reason: String,
        durationHours: Long
    ) = runAction("${user.displayName}-এর স্ট্যাটাস আপডেট হয়েছে!") {
        v2Repo.suspendPlayerWithDuration(user, newStatus, reason, durationHours)
    }

    fun grantPlayerTitles(user: UserProfile, titleIds: List<String>) =
        runAction("${user.displayName}-এর টাইটেল আপডেট হয়েছে!") {
            v2Repo.grantPlayerTitles(user, titleIds)
        }

    fun cleanupExpiredMatches(minutesAfterStart: Long) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = v2Repo.cleanupExpiredMatches(tournaments.value, minutesAfterStart)
            _isBusy.value = false
            res.onSuccess { count ->
                _events.tryEmit("$count টি মেয়াদোত্তীর্ণ ম্যাচ পরিষ্কার করা হয়েছে।")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "ক্লিনআপ করা যায়নি")
            }
        }
    }

    fun sendAdminSupportMedia(
        chatUserId: String,
        playerName: String,
        mediaType: String,
        mediaUrl: String,
        caption: String = "",
        durationSec: Long = 0L
    ) = runAction("সাপোর্ট মিডিয়া পাঠানো হয়েছে!") {
        v2Repo.sendSupportMediaMessage(
            chatUserId = chatUserId,
            senderName = playerName,
            senderRole = "ADMIN",
            mediaType = mediaType,
            mediaUrl = mediaUrl,
            caption = caption,
            durationSec = durationSec
        )
    }

    private fun runAction(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = block()
            _isBusy.value = false
            res.onSuccess {
                _events.tryEmit(successMsg)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Action failed")
            }
        }
    }
}
