package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotification
import com.example.data.AppSettings
import com.example.data.BanglaMasterRepository
import com.example.data.GameCategory
import com.example.data.MatchRegistration
import com.example.data.TopUpOrder
import com.example.data.TopUpPackage
import com.example.data.Tournament
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VideoPromoSubmission
import com.example.data.WalletTransaction
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    PLAY("Play"),
    MY_MATCHES("My Matches"),
    TOPUP("Topup"),
    RESULTS("Results"),
    PROFILE("Profile")
}

sealed interface SubScreen {
    data object None : SubScreen
    data object Wallet : SubScreen
    data object AddMoney : SubScreen
    data object Withdraw : SubScreen
    data object History : SubScreen
    data object VideoPromo : SubScreen
    data object Leaderboard : SubScreen
    data object MyProfile : SubScreen
    data object AdminPanel : SubScreen
    data class CategoryMatches(val category: GameCategory) : SubScreen
    data class MatchDetail(val tournament: Tournament) : SubScreen
}

class BanglaMasterViewModel(
    private val repository: BanglaMasterRepository,
    val currentUserId: String
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(AppTab.PLAY)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _subScreen = MutableStateFlow<SubScreen>(SubScreen.None)
    val subScreen: StateFlow<SubScreen> = _subScreen.asStateFlow()

    private val _showBonusPopup = MutableStateFlow(true)
    val showBonusPopup: StateFlow<Boolean> = _showBonusPopup.asStateFlow()

    private val _showNotifications = MutableStateFlow(false)
    val showNotifications: StateFlow<Boolean> = _showNotifications.asStateFlow()

    private val _showSupportSheet = MutableStateFlow(false)
    val showSupportSheet: StateFlow<Boolean> = _showSupportSheet.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val events = _events.asSharedFlow()

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> handleStreamError(error, "profile") { emit(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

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

    init {
        viewModelScope.launch {
            repository.ensureProfileInitialized().onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Failed to initialize profile")
            }
        }
    }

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

    fun setSupportVisible(visible: Boolean) {
        _showSupportSheet.value = visible
    }

    fun showToast(message: String) {
        _events.tryEmit(message)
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
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitDepositRequest(amount, method, invoiceId, senderNumber, trxId)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("৳$amount ($method) পেমেন্ট ভেরিফিকেশনের জন্য জমা হয়েছে!")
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
        onSuccess: () -> Unit = {}
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        if (profile == null) {
            _events.tryEmit("Profile still loading, please try again.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.orderTopUpPackage(pkg, playerUid, method, profile)
            _isBusy.value = false
            result.onSuccess {
                _events.tryEmit("${pkg.name} অর্ডার সফল!")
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
