package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminRepository
import com.example.data.AppSettings
import com.example.data.MatchRegistration
import com.example.data.TopUpOrder
import com.example.data.UserProfile
import com.example.data.VideoPromoSubmission
import com.example.data.WalletTransaction
import kotlinx.coroutines.CancellationException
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
    private val adminRepo: AdminRepository
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 6)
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

    private fun handleErr(name: String, e: Throwable) {
        if (e is CancellationException) throw e
        Log.w("AdminVM", "Admin stream error ($name)", e)
        _events.tryEmit("লোড করতে সমস্যা ($name): ${e.localizedMessage ?: "Permission denied"}")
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

    fun saveSettings(settings: AppSettings) = runAction("অ্যাপ সেটিংস সেভ হয়েছে!") {
        adminRepo.saveAppSettings(settings)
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
