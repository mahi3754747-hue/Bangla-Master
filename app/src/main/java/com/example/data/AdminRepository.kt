package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AdminRepository(private val db: FirebaseFirestore) {

    private val auth = Firebase.auth

    private fun requireAdmin(): String {
        val user = auth.currentUser ?: throw IllegalStateException("Please sign in first.")
        if (!AdminConfig.isAdminEmail(user.email)) {
            throw SecurityException("Admin access denied.")
        }
        return user.uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.walletBalance }
                }
                .catch { e -> rethrowAdminError(e, OperationType.LIST, "users") }
        )
    }

    fun observeAllTransactions(): Flow<List<WalletTransaction>> = flow {
        emitAll(
            db.collectionGroup("transactions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { e -> rethrowAdminError(e, OperationType.LIST, "collectionGroup/transactions") }
        )
    }

    fun observeAllTopUpOrders(): Flow<List<TopUpOrder>> = flow {
        emitAll(
            db.collectionGroup("topupOrders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TopUpOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { e -> rethrowAdminError(e, OperationType.LIST, "collectionGroup/topupOrders") }
        )
    }

    fun observeAllVideoPromos(): Flow<List<VideoPromoSubmission>> = flow {
        emitAll(
            db.collectionGroup("videoPromos")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VideoPromoSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { e -> rethrowAdminError(e, OperationType.LIST, "collectionGroup/videoPromos") }
        )
    }

    fun observeAllRegistrations(): Flow<List<MatchRegistration>> = flow {
        emitAll(
            db.collectionGroup("registrations")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MatchRegistration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { e -> rethrowAdminError(e, OperationType.LIST, "collectionGroup/registrations") }
        )
    }

    private fun rethrowAdminError(error: Throwable, op: OperationType, path: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    suspend fun approveDeposit(tx: WalletTransaction): Result<Unit> = runCatching {
        requireAdmin()
        require(tx.userId.isNotBlank() && tx.id.isNotBlank()) { "Invalid transaction" }
        val profileSnap = userDoc(tx.userId).get().await()
        val profile = profileSnap.toObject(UserProfile::class.java)
            ?: error("User profile not found")

        val newDeposit = (profile.depositBalance + tx.amount).coerceAtMost(1_000_000L)
        val newWallet = (newDeposit + profile.winningBalance).coerceAtMost(1_000_000L)

        val batch = db.batch()
        batch.update(
            userDoc(tx.userId).collection("transactions").document(tx.id),
            mapOf(
                "status" to "COMPLETED",
                "note" to "${tx.note} • Approved".take(160),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            userDoc(tx.userId),
            mapOf(
                "depositBalance" to newDeposit,
                "walletBalance" to newWallet,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            userDoc(tx.userId).collection("notifications").document(),
            mapOf(
                "userId" to tx.userId,
                "title" to "অ্যাড মানি সফল!",
                "body" to "৳${tx.amount} (${tx.method}) আপনার ওয়ালেটে যোগ করা হয়েছে।",
                "category" to "WALLET",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun rejectDeposit(tx: WalletTransaction): Result<Unit> = runCatching {
        requireAdmin()
        require(tx.userId.isNotBlank() && tx.id.isNotBlank()) { "Invalid transaction" }
        val batch = db.batch()
        batch.update(
            userDoc(tx.userId).collection("transactions").document(tx.id),
            mapOf(
                "status" to "REJECTED",
                "note" to "${tx.note} • Rejected".take(160),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            userDoc(tx.userId).collection("notifications").document(),
            mapOf(
                "userId" to tx.userId,
                "title" to "অ্যাড মানি বাতিল হয়েছে",
                "body" to "৳${tx.amount} (${tx.method}) ট্রানজেকশনটি যাচাইয়ে মেলেনি। সাপোর্টে যোগাযোগ করুন।",
                "category" to "WALLET",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun completeWithdraw(tx: WalletTransaction): Result<Unit> = runCatching {
        requireAdmin()
        require(tx.userId.isNotBlank() && tx.id.isNotBlank()) { "Invalid transaction" }
        val batch = db.batch()
        batch.update(
            userDoc(tx.userId).collection("transactions").document(tx.id),
            mapOf(
                "status" to "COMPLETED",
                "note" to "${tx.note} • Paid".take(160),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            userDoc(tx.userId).collection("notifications").document(),
            mapOf(
                "userId" to tx.userId,
                "title" to "উইথড্র সম্পন্ন হয়েছে!",
                "body" to "৳${tx.amount} আপনার ${tx.method} (${tx.accountNumber}) নম্বরে পাঠানো হয়েছে।",
                "category" to "WALLET",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun rejectWithdraw(tx: WalletTransaction): Result<Unit> = runCatching {
        requireAdmin()
        require(tx.userId.isNotBlank() && tx.id.isNotBlank()) { "Invalid transaction" }
        val profile = userDoc(tx.userId).get().await().toObject(UserProfile::class.java)
            ?: error("User profile not found")
        val newWinning = (profile.winningBalance + tx.amount).coerceAtMost(1_000_000L)
        val newWallet = (profile.depositBalance + newWinning).coerceAtMost(1_000_000L)

        val batch = db.batch()
        batch.update(
            userDoc(tx.userId).collection("transactions").document(tx.id),
            mapOf(
                "status" to "REJECTED",
                "note" to "${tx.note} • Refunded".take(160),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            userDoc(tx.userId),
            mapOf(
                "winningBalance" to newWinning,
                "walletBalance" to newWallet,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            userDoc(tx.userId).collection("notifications").document(),
            mapOf(
                "userId" to tx.userId,
                "title" to "উইথড্র বাতিল ও রিফান্ড",
                "body" to "৳${tx.amount} আপনার Winning ব্যালেন্সে ফেরত দেওয়া হয়েছে।",
                "category" to "WALLET",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun deliverTopUpOrder(order: TopUpOrder): Result<Unit> = runCatching {
        requireAdmin()
        require(order.userId.isNotBlank() && order.id.isNotBlank()) { "Invalid order" }
        val batch = db.batch()
        batch.update(
            userDoc(order.userId).collection("topupOrders").document(order.id),
            mapOf(
                "status" to "DELIVERED",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            userDoc(order.userId).collection("notifications").document(),
            mapOf(
                "userId" to order.userId,
                "title" to "ডায়মন্ড টপ-আপ ডেলিভার্ড!",
                "body" to "${order.packageName} আপনার UID ${order.playerUid}-তে পাঠানো হয়েছে।",
                "category" to "WALLET",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun approveVideoPromo(promo: VideoPromoSubmission, rewardAmount: Long): Result<Unit> = runCatching {
        requireAdmin()
        require(promo.userId.isNotBlank() && promo.id.isNotBlank()) { "Invalid submission" }
        require(rewardAmount in 0L..10000L) { "Reward must be 0–10000" }
        val profile = userDoc(promo.userId).get().await().toObject(UserProfile::class.java)
            ?: error("User profile not found")

        val newWinning = (profile.winningBalance + rewardAmount).coerceAtMost(1_000_000L)
        val newWallet = (profile.depositBalance + newWinning).coerceAtMost(1_000_000L)
        val newEarnings = (profile.totalEarnings + rewardAmount).coerceAtMost(10_000_000L)

        val batch = db.batch()
        batch.update(
            userDoc(promo.userId).collection("videoPromos").document(promo.id),
            mapOf(
                "status" to "APPROVED",
                "rewardAmount" to rewardAmount,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        if (rewardAmount > 0L) {
            batch.update(
                userDoc(promo.userId),
                mapOf(
                    "winningBalance" to newWinning,
                    "walletBalance" to newWallet,
                    "totalEarnings" to newEarnings,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userDoc(promo.userId).collection("transactions").document(),
                mapOf(
                    "userId" to promo.userId,
                    "type" to "BONUS",
                    "amount" to rewardAmount,
                    "method" to "Promo",
                    "status" to "COMPLETED",
                    "note" to "Video Promotion Reward (${promo.platform})".take(160),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.set(
            userDoc(promo.userId).collection("notifications").document(),
            mapOf(
                "userId" to promo.userId,
                "title" to "ভিডিও প্রমোশন অ্যাপ্রুভ!",
                "body" to "অভিনন্দন! আপনার ${promo.platform} ভিডিওর জন্য ৳$rewardAmount বোনাস যোগ হয়েছে।",
                "category" to "PROMO",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun rejectVideoPromo(promo: VideoPromoSubmission): Result<Unit> = runCatching {
        requireAdmin()
        require(promo.userId.isNotBlank() && promo.id.isNotBlank()) { "Invalid submission" }
        val batch = db.batch()
        batch.update(
            userDoc(promo.userId).collection("videoPromos").document(promo.id),
            mapOf(
                "status" to "REJECTED",
                "rewardAmount" to 0L,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            userDoc(promo.userId).collection("notifications").document(),
            mapOf(
                "userId" to promo.userId,
                "title" to "ভিডিও প্রমোশন বাতিল",
                "body" to "আপনার জমা দেওয়া ভিডিও লিংকটি শর্ত পূরণ করেনি।",
                "category" to "PROMO",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun updateMatchRoom(
        reg: MatchRegistration,
        roomId: String,
        roomPassword: String,
        status: String
    ): Result<Unit> = runCatching {
        requireAdmin()
        val docId = reg.id.ifBlank { reg.tournamentId }
        require(reg.userId.isNotBlank() && docId.isNotBlank()) { "Invalid registration" }
        val cleanId = roomId.trim().take(40)
        val cleanPass = roomPassword.trim().take(40)
        require(status in listOf("REGISTERED", "LIVE", "COMPLETED")) { "Invalid status" }

        val batch = db.batch()
        batch.update(
            userDoc(reg.userId).collection("registrations").document(docId),
            mapOf(
                "roomId" to cleanId,
                "roomPassword" to cleanPass,
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            userDoc(reg.userId).collection("notifications").document(),
            mapOf(
                "userId" to reg.userId,
                "title" to "Room ID আপডেট হয়েছে!",
                "body" to "${reg.tournamentTitle} • ID: $cleanId • Pass: $cleanPass",
                "category" to "ROOM",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun adjustUserBalance(
        user: UserProfile,
        newDeposit: Long,
        newWinning: Long,
        note: String
    ): Result<Unit> = runCatching {
        requireAdmin()
        val safeDeposit = newDeposit.coerceIn(0L, 1_000_000L)
        val safeWinning = newWinning.coerceIn(0L, 1_000_000L)
        val safeWallet = (safeDeposit + safeWinning).coerceIn(0L, 1_000_000L)
        val delta = safeWallet - user.walletBalance

        val batch = db.batch()
        batch.update(
            userDoc(user.userId),
            mapOf(
                "depositBalance" to safeDeposit,
                "winningBalance" to safeWinning,
                "walletBalance" to safeWallet,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        if (delta != 0L) {
            batch.set(
                userDoc(user.userId).collection("transactions").document(),
                mapOf(
                    "userId" to user.userId,
                    "type" to if (delta > 0L) "BONUS" else "ENTRY_FEE",
                    "amount" to kotlin.math.abs(delta),
                    "method" to "Admin",
                    "status" to "COMPLETED",
                    "note" to note.trim().ifBlank { "Admin balance adjustment" }.take(160),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.set(
            userDoc(user.userId).collection("notifications").document(),
            mapOf(
                "userId" to user.userId,
                "title" to "ব্যালেন্স আপডেট",
                "body" to "অ্যাডমিন আপনার ওয়ালেট আপডেট করেছেন। বর্তমান ব্যালেন্স: ৳$safeWallet",
                "category" to "WALLET",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun saveAppSettings(settings: AppSettings): Result<Unit> = runCatching {
        requireAdmin()
        val payload = mapOf(
            "sendMoneyNumber" to settings.sendMoneyNumber.trim().take(25),
            "marqueeText" to settings.marqueeText.trim().take(300),
            "popupTitle" to settings.popupTitle.trim().take(80),
            "popupBody" to settings.popupBody.trim().take(600),
            "popupEnabled" to settings.popupEnabled,
            "minWithdraw" to settings.minWithdraw.coerceIn(10L, 10000L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("appConfig").document("settings").set(payload).await()
    }
}
