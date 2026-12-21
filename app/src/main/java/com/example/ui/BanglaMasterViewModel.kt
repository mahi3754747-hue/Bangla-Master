package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotification
import com.example.data.AppSettings
import com.example.data.BanglaMasterRepository
import com.example.data.DefaultPresets
import com.example.data.GameCategory
import com.example.data.GameModeDoc
import com.example.data.MatchRegistration
import com.example.data.PublicLeaderboardDoc
import com.example.data.SpinConfig
import com.example.data.SpinSegment
import com.example.data.SupportMessage
import com.example.data.TopUpOrder
import com.example.data.TopUpPackage
import com.example.data.Tournament
import com.example.data.TournamentDoc
import com.example.data.TutorialsConfig
import com.example.data.UiState
import com.example.data.UserProfile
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

// 4-tab frosted bottom bar matching the light-first XEB TOUR reference design
enum class AppTab(val label: String, val labelBn: String) {
    HOME("HOME", "হোম"),
    MY_MATCHES("MY MATCHES", "ম্যাচ"),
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
    data class ModeMatches(val mode: GameModeDoc) : SubScreen
    data class CategoryMatches(val category: GameCategory) : SubScreen
    data class MatchDetail(val tournament: Tournament) : SubScreen
}

class BanglaMasterViewModel(
    private val repository: BanglaMasterRepository,
    val currentUserId: String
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

    val publicLeaderboard: StateFlow<List<PublicLeaderboardDoc>> =
        repository.observePublicLeaderboard()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val supportMessages: StateFlow<List<SupportMessage>> =
        repository.observeSupportMessages(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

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
            val res = repository.acceptRulesWithSignature(signatureText)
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
        onSuccess: () -> Unit
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        if (profile == null) {
            _events.tryEmit("Profile still loading, please try again.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.joinTournament(tournament, ign, ffUid, slotNumber, profile)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("ম্যাচে জয়েন সফল! Slot #$slotNumber — Room ID My Matches-এ দেখুন।")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Could not join match")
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

    private companion object {
        const val TAG = "BanglaMasterVM"
    }
}
