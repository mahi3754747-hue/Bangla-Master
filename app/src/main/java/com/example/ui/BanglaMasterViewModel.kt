package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotification
import com.example.data.AppSettings
import com.example.data.BanglaMasterRepository
import com.example.data.CustomSpinGrantDoc
import com.example.data.DefaultPresets
import com.example.data.FairPlayReportDoc
import com.example.data.TopUpPackageDoc
import com.example.data.FreeMatchTicketDoc
import com.example.data.GameCategory
import com.example.data.GameModeDoc
import com.example.data.GiftBoxDoc
import com.example.data.MatchRegistration
import com.example.data.MissionClaimDoc
import com.example.data.MissionDoc
import com.example.data.PublicLeaderboardDoc
import com.example.data.PlanAnnotation
import com.example.data.RotationPlanDoc
import com.example.data.RotationPlanRepository
import com.example.data.RulesConfig
import com.example.data.SpinConfig
import com.example.data.TacticalMap
import com.example.data.SpinSegment
import com.example.data.SquadTeamDoc
import com.example.data.SupportMessage
import com.example.data.SupportTicketDoc
import com.example.data.TopUpOrder
import com.example.data.TopUpPackage
import com.example.data.Tournament
import com.example.data.TournamentDoc
import com.example.data.TutorialsConfig
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.V2Repository
import com.example.data.VideoPromoSubmission
import com.example.data.WalletTransaction
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// 5-tab frosted bottom bar: HOME | MY MATCHES | CHAT | RESULT | PROFILE
enum class AppTab(val label: String, val labelBn: String) {
    HOME("HOME", "হোম"),
    MY_MATCHES("MATCHES", "ম্যাচ"),
    CHAT("CHAT", "চ্যাট"),
    RESULTS("RESULT", "রেজাল্ট"),
    PROFILE("PROFILE", "প্রোফাইল")
}

sealed interface SubScreen {
    data object None : SubScreen
    data object Wallet : SubScreen
    data object AddMoney : SubScreen
    data object Withdraw : SubScreen
    data object History : SubScreen
    data object VideoPromo : SubScreen
    data object Leaderboard : SubScreen
    data object Achievements : SubScreen
    data object DailySpin : SubScreen
    data object InviteFriends : SubScreen
    data object AiHub : SubScreen
    data class AiChat(val persona: AiCoachPersona) : SubScreen
    data object SupportChat : SubScreen
    data object MyProfile : SubScreen
    data object TopUp : SubScreen
    data object DeveloperInfo : SubScreen
    data object AdminPanel : SubScreen
    data object SeasonalRanking : SubScreen
    data object TeamRecruitment : SubScreen
    data object ProProfile : SubScreen
    data object FairPlayReport : SubScreen
    data object SupportTickets : SubScreen
    data object BackupCredentials : SubScreen
    data object MissionsAndGifts : SubScreen
    data object Gifts : SubScreen
    data object Rewards : SubScreen
    data object AppRules : SubScreen
    data object RotationPlanHub : SubScreen
    data class RotationPlanEditor(
        val planId: String,
        val map: TacticalMap,
        val initialTitle: String,
        val initialAnnotations: List<PlanAnnotation>,
        val isNew: Boolean
    ) : SubScreen
    data class ModeMatches(val mode: GameModeDoc) : SubScreen
    data class CategoryMatches(val category: GameCategory) : SubScreen
    data class MatchDetail(val tournament: Tournament) : SubScreen
}

class BanglaMasterViewModel(
    private val repository: BanglaMasterRepository,
    private val v2Repo: V2Repository,
    val currentUserId: String,
    private val rotationPlanRepo: RotationPlanRepository? = null
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _subScreen = MutableStateFlow<SubScreen>(SubScreen.None)
    val subScreen: StateFlow<SubScreen> = _subScreen.asStateFlow()

    private val _showBonusPopup = MutableStateFlow(false) // Disabled on first paint for clean Light Home
    val showBonusPopup: StateFlow<Boolean> = _showBonusPopup.asStateFlow()

    private val _showNotifications = MutableStateFlow(false)
    val showNotifications: StateFlow<Boolean> = _showNotifications.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private val _refreshTick = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val profileState: StateFlow<UiState<UserProfile?>> = _refreshTick
        .flatMapLatest {
            repository.observeProfile(currentUserId)
                .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
                .catch { error -> handleStreamError(error, "profile") { emit(it) } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    fun observeIsDelegatedAdmin(email: String?) = repository.observeIsDelegatedAdmin(email)

    val registrationsState: StateFlow<UiState<List<MatchRegistration>>> =
        repository.observeRegistrations(currentUserId)
            .map<List<MatchRegistration>, UiState<List<MatchRegistration>>> { UiState.Success(it) }
            .catch { error -> handleStreamError(error, "registrations") { emit(it) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val transactionsState: StateFlow<UiState<List<WalletTransaction>>> =
        repository.observeTransactions(currentUserId)
            .map<List<WalletTransaction>, UiState<List<WalletTransaction>>> { UiState.Success(it) }
            .catch { error -> handleStreamError(error, "transactions") { emit(it) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        repository.observeNotifications(currentUserId)
            .map<List<AppNotification>, UiState<List<AppNotification>>> { UiState.Success(it) }
            .catch { error -> handleStreamError(error, "notifications") { emit(it) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val topUpOrdersState: StateFlow<UiState<List<TopUpOrder>>> =
        repository.observeTopUpOrders(currentUserId)
            .map<List<TopUpOrder>, UiState<List<TopUpOrder>>> { UiState.Success(it) }
            .catch { error -> handleStreamError(error, "topupOrders") { emit(it) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val videoPromosState: StateFlow<UiState<List<VideoPromoSubmission>>> =
        repository.observeVideoPromos(currentUserId)
            .map<List<VideoPromoSubmission>, UiState<List<VideoPromoSubmission>>> { UiState.Success(it) }
            .catch { error -> handleStreamError(error, "videoPromos") { emit(it) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val appSettings: StateFlow<AppSettings> =
        repository.observeAppSettings()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettings())

    val spinConfig: StateFlow<SpinConfig> =
        repository.observeSpinConfig()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SpinConfig())

    val tutorialsConfig: StateFlow<TutorialsConfig> =
        repository.observeTutorialsConfig()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), TutorialsConfig())

    val gameModes: StateFlow<List<GameModeDoc>> =
        repository.observeGameModes()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DefaultPresets.defaultModes)

    val tournaments: StateFlow<List<TournamentDoc>> =
        repository.observeTournaments()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DefaultPresets.defaultTournaments)

    val topUpPackages: StateFlow<List<TopUpPackageDoc>> =
        repository.observeTopUpPackages()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val publicLeaderboard: StateFlow<List<PublicLeaderboardDoc>> =
        repository.observePublicLeaderboard()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val teams: StateFlow<List<SquadTeamDoc>> =
        repository.observeTeams()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myFairPlayReports: StateFlow<List<FairPlayReportDoc>> =
        repository.observeMyFairPlayReports(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val mySupportTickets: StateFlow<List<SupportTicketDoc>> =
        repository.observeMySupportTickets(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val supportMessages: StateFlow<List<SupportMessage>> =
        repository.observeSupportMessages(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val rulesConfig: StateFlow<RulesConfig> =
        v2Repo.observeRulesConfig()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), RulesConfig())

    val missions: StateFlow<List<MissionDoc>> =
        v2Repo.observeMissions()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myMissionClaims: StateFlow<List<MissionClaimDoc>> =
        v2Repo.observeMyMissionClaims(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customSpins: StateFlow<List<CustomSpinGrantDoc>> =
        v2Repo.observeCustomSpins()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myGiftBoxes: StateFlow<List<GiftBoxDoc>> =
        v2Repo.observeMyGiftBoxes(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myFreeTickets: StateFlow<List<FreeMatchTicketDoc>> =
        v2Repo.observeMyTickets(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val rotationPlans: StateFlow<List<RotationPlanDoc>> =
        (rotationPlanRepo?.observePlans(currentUserId) ?: kotlinx.coroutines.flow.flowOf(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _isSavingRotationPlan = MutableStateFlow(false)
    val isSavingRotationPlan: StateFlow<Boolean> = _isSavingRotationPlan.asStateFlow()

    fun observeMatchRoster(tournamentId: String) = v2Repo.observeMatchRoster(tournamentId)

    init {
        viewModelScope.launch {
            repository.ensureProfileInitialized().onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Failed to initialize profile")
            }
        }
    }

    fun retrySync() {
        _refreshTick.value += 1
        viewModelScope.launch {
            repository.ensureProfileInitialized().onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "ডাটাবেজের সাথে সংযোগ করা যায়নি।")
            }
        }
    }

    fun todayKey(): String = repository.todayDateKey()

    private suspend fun <T> handleStreamError(
        error: Throwable,
        streamName: String,
        emit: suspend (UiState<T>) -> Unit
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $streamName", rootError)
        emit(UiState.Error(rootError.localizedMessage ?: "Unable to load $streamName"))
    }

    fun selectTab(tab: AppTab) {
        _subScreen.value = SubScreen.None
        _selectedTab.value = tab
    }

    fun openSubScreen(screen: SubScreen) {
        _subScreen.value = screen
    }

    fun closeSubScreen() {
        _subScreen.value = SubScreen.None
    }

    fun dismissBonusPopup() {
        _showBonusPopup.value = false
    }

    fun setNotificationsVisible(visible: Boolean) {
        _showNotifications.value = visible
    }

    fun showToast(message: String) {
        _events.tryEmit(message)
    }

    fun acceptRulesWithSignature(signatureText: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val currentVersion = rulesConfig.value.rulesVersion.coerceAtLeast(1L)
            val res = repository.acceptRulesWithSignature(signatureText, currentVersion)
            _isBusy.value = false
            res.onSuccess {
                _events.tryEmit("নিয়মাবলী ও স্বাক্ষর সংরক্ষিত হয়েছে! স্বাগতম।")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "স্বাক্ষর সেভ করা যায়নি")
            }
        }
    }

    fun claimDailySpin(segment: SpinSegment, onDone: (Long) -> Unit = {}) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.claimDailySpin(segment, profile)
            _isBusy.value = false
            res.onSuccess {
                if (segment.amount > 0L) {
                    _events.tryEmit("অভিনন্দন! আপনি স্পিন করে ৳${segment.amount} জিতেছেন!")
                } else {
                    _events.tryEmit("আজকের জন্য ধন্যবাদ! আগামীকাল আবার চেষ্টা করুন।")
                }
                onDone(segment.amount)
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "স্পিন ক্লেইম করা যায়নি")
            }
        }
    }

    fun applyReferralCode(code: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val bonus = appSettings.value.referralBonus
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.applyReferralCode(code, profile, bonus)
            _isBusy.value = false
            res.onSuccess {
                _events.tryEmit("রেফারেল কোড সফল! ৳$bonus বোনাস ওয়ালেটে যোগ হয়েছে।")
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "রেফারেল কোড কাজ করেনি")
            }
        }
    }

    fun sendSupportMessage(text: String) {
        val profile = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            val res = repository.sendSupportMessage(text, profile)
            res.onFailure { err ->
                _events.tryEmit(err.message ?: "মেসেজ পাঠানো যায়নি")
            }
        }
    }

    fun joinTournament(
        tournament: Tournament,
        ign: String,
        ffUid: String,
        slotNumber: Int,
        teamMode: String = "SOLO",
        teammates: List<Pair<String, String>> = emptyList(),
        freeTicketId: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        if (profile == null) {
            _events.tryEmit("Profile still loading, please try again.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.joinTournament(
                tournament = tournament,
                ign = ign,
                ffUid = ffUid,
                slotNumber = slotNumber,
                profile = profile,
                teamMode = teamMode,
                teammates = teammates,
                freeTicketId = freeTicketId
            )
            _isBusy.value = false
            result.onSuccess { assignedSlot ->
                val ticketNote = if (!freeTicketId.isNullOrBlank()) " (Free Ticket Used)" else ""
                _events.tryEmit("ম্যাচে জয়েন সফল ($teamMode)$ticketNote! Slot #$assignedSlot — Room ID নোটিফিকেশন ও My Matches-এ দেখুন।")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Could not join match")
            }
        }
    }

    fun updatePresenceHeartbeat() {
        viewModelScope.launch {
            v2Repo.updatePresenceHeartbeat(currentUserId)
        }
    }

    suspend fun checkUsernameAvailable(rawUsername: String): Boolean =
        v2Repo.isUsernameAvailable(rawUsername)

    fun saveBackupCredentials(
        username: String,
        password: String,
        confirmPassword: String,
        phone: String,
        recoveryEmail: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = v2Repo.saveBackupCredentials(username, password, confirmPassword, phone, recoveryEmail)
            _isBusy.value = false
            res.onSuccess {
                _events.tryEmit("ইউজারনেম ও রিকভারি ব্যাকআপ সফলভাবে সেভ হয়েছে!")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "ব্যাকআপ তথ্য সেভ করা যায়নি")
            }
        }
    }

    fun updateExtendedProfile(
        displayName: String,
        ign: String,
        ffUid: String,
        mobileNumber: String,
        teamName: String,
        bio: String,
        profileStatus: String,
        photoUrl: String,
        bannerUrl: String,
        equippedTitle: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = v2Repo.updateExtendedProfile(
                displayName = displayName,
                ign = ign,
                ffUid = ffUid,
                mobileNumber = mobileNumber,
                teamName = teamName,
                bio = bio,
                profileStatus = profileStatus,
                photoUrl = photoUrl,
                bannerUrl = bannerUrl,
                equippedTitle = equippedTitle
            )
            _isBusy.value = false
            res.onSuccess {
                _events.tryEmit("প্রোফাইল আপডেট হয়েছে!")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "প্রোফাইল আপডেট করা যায়নি")
            }
        }
    }

    fun claimMission(mission: MissionDoc) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = v2Repo.claimMission(mission, profile, appSettings.value)
            _isBusy.value = false
            res.onSuccess { msg -> _events.tryEmit(msg) }
                .onFailure { err -> _events.tryEmit(err.message ?: "মিশন ক্লেইম করা যায়নি") }
        }
    }

    fun openGiftBox(box: GiftBoxDoc, onOpened: (String) -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = v2Repo.openGiftBox(box, appSettings.value)
            _isBusy.value = false
            res.onSuccess { summary ->
                _events.tryEmit(summary)
                onOpened(summary)
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "গিফট বক্স খোলা যায়নি")
            }
        }
    }

    fun sendSupportMediaMessage(
        mediaType: String,
        mediaUrl: String,
        caption: String = "",
        durationSec: Long = 0L
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        val senderName = profile?.ign?.ifBlank { profile.displayName } ?: "Player"
        viewModelScope.launch {
            val res = v2Repo.sendSupportMediaMessage(
                chatUserId = currentUserId,
                senderName = senderName,
                senderRole = "PLAYER",
                mediaType = mediaType,
                mediaUrl = mediaUrl,
                caption = caption,
                durationSec = durationSec
            )
            res.onFailure { err -> _events.tryEmit(err.message ?: "মিডিয়া পাঠানো যায়নি") }
        }
    }

    fun createSquadTeam(name: String, tag: String, bio: String, onSuccess: () -> Unit = {}) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createSquadTeam(name, tag, bio, profile)
            _isBusy.value = false
            res.onSuccess {
                _events.tryEmit("নতুন স্কোয়াড '$name' তৈরি হয়েছে!")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "স্কোয়াড তৈরি করা যায়নি")
            }
        }
    }

    fun joinSquadTeam(team: SquadTeamDoc) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.joinSquadTeam(team, profile)
            _isBusy.value = false
            res.onSuccess {
                _events.tryEmit("আপনি '${team.name}' স্কোয়াডে জয়েন করেছেন!")
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "স্কোয়াডে জয়েন করা যায়নি")
            }
        }
    }

    fun leaveSquadTeam(team: SquadTeamDoc) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.leaveSquadTeam(team, profile)
            _isBusy.value = false
            res.onSuccess {
                _events.tryEmit("স্কোয়াড থেকে বের হওয়া হয়েছে।")
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "বের হওয়া যায়নি")
            }
        }
    }

    fun toggleTeamRecruiting(teamId: String, recruiting: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleTeamRecruiting(teamId, recruiting)
            res.onSuccess {
                _events.tryEmit(if (recruiting) "রিক্রুটিং চালু হয়েছে!" else "রিক্রুটিং বন্ধ করা হয়েছে।")
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "আপডেট করা যায়নি")
            }
        }
    }

    fun submitFairPlayReport(
        suspectUid: String,
        suspectIgn: String,
        matchTitle: String,
        category: String,
        description: String,
        matchFee: String = "",
        matchTime: String = "",
        matchDate: String = "",
        evidenceUrl: String = "",
        onSuccess: () -> Unit = {}
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitFairPlayReport(
                suspectUid = suspectUid,
                suspectIgn = suspectIgn,
                matchTitle = matchTitle,
                category = category,
                description = description,
                profile = profile,
                matchFee = matchFee,
                matchTime = matchTime,
                matchDate = matchDate,
                evidenceUrl = evidenceUrl
            )
            _isBusy.value = false
            res.onSuccess {
                _events.tryEmit("Fair Play রিপোর্ট অ্যাডমিনের কাছে পাঠানো হয়েছে!")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "রিপোর্ট পাঠানো যায়নি")
            }
        }
    }

    fun submitSupportTicket(
        category: String,
        subject: String,
        message: String,
        onSuccess: () -> Unit = {}
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitSupportTicket(category, subject, message, profile)
            _isBusy.value = false
            res.onSuccess {
                _events.tryEmit("Support Ticket সফলভাবে জমা হয়েছে!")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "টিকেট জমা করা যায়নি")
            }
        }
    }

    fun updateProfile(
        displayName: String,
        ign: String,
        ffUid: String,
        mobileNumber: String,
        teamName: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updatePlayerIdentity(displayName, ign, ffUid, mobileNumber, teamName)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("প্রোফাইল আপডেট হয়েছে!")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Failed to update profile")
            }
        }
    }

    fun submitDeposit(
        amount: Int,
        method: String,
        invoiceId: String,
        senderNumber: String,
        trxId: String,
        onSuccess: () -> Unit
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        val autoEnabled = appSettings.value.autoDepositEnabled
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitDepositRequest(
                amount, method, invoiceId, senderNumber, trxId, profile, autoEnabled
            )
            _isBusy.value = false
            result.onSuccess { wasAuto ->
                if (wasAuto) {
                    _events.tryEmit("অটো ডিপোজিট সফল! ৳$amount আপনার ওয়ালেটে যোগ হয়েছে।")
                } else {
                    _events.tryEmit("৳$amount ($method) অ্যাডমিন ভেরিফিকেশনের জন্য জমা হয়েছে!")
                }
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Deposit request failed")
            }
        }
    }

    fun verifyRupantorPayDeposit(
        transactionId: String,
        invoiceId: String,
        onSuccess: () -> Unit
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        val gatewayBase = appSettings.value.gatewayApiUrl.trim().takeIf { it.startsWith("https://") }
        viewModelScope.launch {
            _isBusy.value = true
            val verifiedResult = com.example.data.RupantorPayClient.verifyPayment(
                transactionId = transactionId,
                invoiceId = invoiceId,
                backendBaseUrl = gatewayBase
            )
            if (verifiedResult.isFailure) {
                _isBusy.value = false
                _events.tryEmit(verifiedResult.exceptionOrNull()?.message ?: "RupantorPay যাচাই ব্যর্থ হয়েছে।")
                return@launch
            }
            val verified = verifiedResult.getOrThrow()
            if (verified.alreadyCreditedByServer) {
                _isBusy.value = false
                _events.tryEmit("RupantorPay পেমেন্ট সফল! ৳${verified.amountBdt} আপনার ওয়ালেটে যোগ হয়েছে।")
                onSuccess()
                return@launch
            }
            val creditResult = repository.creditRupantorPayDeposit(verified, invoiceId, profile)
            _isBusy.value = false
            creditResult.onSuccess { creditedAmount ->
                _events.tryEmit("RupantorPay পেমেন্ট সফল! ৳$creditedAmount আপনার ওয়ালেটে যোগ হয়েছে।")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "ওয়ালেটে টাকা যোগ করতে সমস্যা হয়েছে।")
            }
        }
    }

    fun submitWithdraw(
        amount: Int,
        method: String,
        accountNumber: String,
        onSuccess: () -> Unit
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        if (profile == null) {
            _events.tryEmit("Profile still loading, please try again.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitWithdrawRequest(amount, method, accountNumber, profile)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("৳$amount উইথড্র রিকোয়েস্ট ($method) জমা হয়েছে!")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Withdraw request failed")
            }
        }
    }

    fun orderTopUp(
        pkg: TopUpPackage,
        playerUid: String,
        method: String,
        trxId: String = "",
        onSuccess: () -> Unit = {}
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        if (profile == null) {
            _events.tryEmit("Profile still loading, please try again.")
            return
        }
        val recentOrders = (topUpOrdersState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.orderTopUpPackage(pkg, playerUid, method, trxId, profile, recentOrders)
            _isBusy.value = false
            result.onSuccess { decision ->
                val aiTag = if (decision.aiPowered) "AI যাচাইকৃত" else "অটো যাচাইকৃত"
                _events.tryEmit("${pkg.name} ($aiTag): ${decision.summaryBn}")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Top-Up order failed")
            }
        }
    }

    fun submitVideoPromo(videoUrl: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitVideoPromo(videoUrl)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("ভিডিও লিংক সফলভাবে জমা হয়েছে!")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "ভিডিও লিংক জমা করা যায়নি")
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        if (notificationId.isBlank()) return
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun deleteNotification(notificationId: String) {
        if (notificationId.isBlank()) return
        viewModelScope.launch {
            v2Repo.deleteNotification(notificationId)
                .onSuccess { _events.tryEmit("নোটিফিকেশন ডিলিট হয়েছে।") }
                .onFailure { err -> _events.tryEmit(err.message ?: "ডিলিট করা যায়নি") }
        }
    }

    fun saveRotationPlan(
        planId: String,
        mapId: String,
        title: String,
        annotations: List<PlanAnnotation>,
        isNew: Boolean,
        isAuto: Boolean
    ) {
        val repo = rotationPlanRepo ?: return
        viewModelScope.launch {
            _isSavingRotationPlan.value = true
            val result = repo.savePlan(currentUserId, planId, mapId, title, annotations, isNew)
            _isSavingRotationPlan.value = false
            result.onSuccess {
                if (!isAuto) _events.tryEmit("Rotation Plan সেভ হয়েছে!")
            }.onFailure { err ->
                if (!isAuto) _events.tryEmit(err.message ?: "Rotation Plan সেভ করা যায়নি।")
            }
        }
    }

    fun deleteRotationPlan(planId: String) {
        val repo = rotationPlanRepo ?: return
        viewModelScope.launch {
            repo.deletePlan(currentUserId, planId)
                .onSuccess { _events.tryEmit("Rotation Plan ডিলিট হয়েছে।") }
                .onFailure { err -> _events.tryEmit(err.message ?: "ডিলিট করা যায়নি।") }
        }
    }

    private companion object {
        const val TAG = "BanglaMasterVM"
    }
}
