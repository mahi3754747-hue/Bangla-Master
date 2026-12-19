package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class BanglaMasterRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            userDoc(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logAndRethrow(error, OperationType.GET, path, uid) }
        )
    }

    fun observeRegistrations(uid: String): Flow<List<MatchRegistration>> = flow {
        val path = "users/$uid/registrations"
        emitAll(
            userDoc(uid).collection("registrations")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MatchRegistration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> logAndRethrow(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeTransactions(uid: String): Flow<List<WalletTransaction>> = flow {
        val path = "users/$uid/transactions"
        emitAll(
            userDoc(uid).collection("transactions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logAndRethrow(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeNotifications(uid: String): Flow<List<AppNotification>> = flow {
        val path = "users/$uid/notifications"
        emitAll(
            userDoc(uid).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logAndRethrow(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeTopUpOrders(uid: String): Flow<List<TopUpOrder>> = flow {
        val path = "users/$uid/topupOrders"
        emitAll(
            userDoc(uid).collection("topupOrders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TopUpOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logAndRethrow(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeVideoPromos(uid: String): Flow<List<VideoPromoSubmission>> = flow {
        val path = "users/$uid/videoPromos"
        emitAll(
            userDoc(uid).collection("videoPromos")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(VideoPromoSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logAndRethrow(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeAppSettings(): Flow<AppSettings> = flow {
        emitAll(
            db.collection("appConfig").document("settings")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) AppSettings()
                    else snapshot.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppSettings()
                }
                .catch { emit(AppSettings()) }
        )
    }

    private fun logAndRethrow(error: Throwable, op: OperationType, path: String, uid: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    suspend fun ensureProfileInitialized(): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val user = auth.currentUser ?: error("Not signed in")
            val uid = user.uid
            docPath = "users/$uid"
            val docRef = userDoc(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (user.displayName?.takeIf { it.isNotBlank() } ?: "BD Gamer").take(60)
                val safeEmail = (user.email ?: "").take(120)
                val safePhoto = (user.photoUrl?.toString() ?: "").take(500)
                val referral = "BM" + uid.take(6).uppercase()
                val batch = db.batch()
                val profilePayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "ign" to safeName.take(20),
                    "ffUid" to "",
                    "mobileNumber" to "",
                    "teamName" to "Team Bangla",
                    "walletBalance" to 100L,
                    "depositBalance" to 100L,
                    "winningBalance" to 0L,
                    "totalMatches" to 0L,
                    "totalKills" to 0L,
                    "totalWins" to 0L,
                    "totalEarnings" to 0L,
                    "referralCode" to referral,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                batch.set(docRef, profilePayload)

                val bonusTxRef = docRef.collection("transactions").document("welcome_bonus")
                batch.set(
                    bonusTxRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "BONUS",
                        "amount" to 100L,
                        "method" to "Wallet",
                        "status" to "COMPLETED",
                        "note" to "Bangla Master welcome bonus credits",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val welcomeNotifRef = docRef.collection("notifications").document("welcome_notif")
                batch.set(
                    welcomeNotifRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "স্বাগতম Bangla Master-এ!",
                        "body" to "আপনার ওয়ালেটে ৳100 বোনাস যোগ করা হয়েছে। আজই BR বা Clash Squad রুমে জয়েন করুন!",
                        "category" to "PROMO",
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePlayerIdentity(
        displayName: String,
        ign: String,
        ffUid: String,
        mobileNumber: String,
        teamName: String
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val cleanName = displayName.trim()
            val cleanIgn = ign.trim()
            val cleanUid = ffUid.trim()
            val cleanMobile = mobileNumber.trim()
            val cleanTeam = teamName.trim()
            require(cleanName.length in 1..60) { "Name must be 1–60 characters" }
            require(cleanIgn.length <= 40) { "IGN must be under 40 characters" }
            require(cleanUid.length <= 30) { "Game UID must be under 30 characters" }
            require(cleanMobile.length <= 25) { "Mobile number too long" }
            require(cleanTeam.length <= 40) { "Team name must be under 40 characters" }

            userDoc(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "ign" to cleanIgn,
                    "ffUid" to cleanUid,
                    "mobileNumber" to cleanMobile,
                    "teamName" to cleanTeam,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinTournament(
        tournament: Tournament,
        ign: String,
        ffUid: String,
        slotNumber: Int,
        profile: UserProfile
    ): Result<Unit> {
        var docPath = "users/unknown/registrations/${tournament.id}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid/registrations/${tournament.id}"
            val cleanIgn = ign.trim()
            val cleanUid = ffUid.trim()
            require(cleanIgn.length in 2..40) { "In-Game Name must be 2–40 characters" }
            require(cleanUid.length in 5..30) { "Free Fire UID must be 5–30 digits" }
            require(slotNumber in 1..tournament.totalSlots) { "Pick a valid slot number" }

            val fee = tournament.entryFee.toLong()
            require(profile.walletBalance >= fee) {
                "Insufficient balance (৳${profile.walletBalance}). Need ৳$fee to join."
            }

            val regRef = userDoc(uid).collection("registrations").document(tournament.id)
            val existingReg = regRef.get().await()
            require(!existingReg.exists()) { "You already joined this match." }

            val deductFromDeposit = minOf(profile.depositBalance, fee)
            val deductFromWinning = fee - deductFromDeposit
            val newDeposit = profile.depositBalance - deductFromDeposit
            val newWinning = profile.winningBalance - deductFromWinning
            val newWallet = newDeposit + newWinning

            val batch = db.batch()
            val status = if (tournament.isLive) "LIVE" else "REGISTERED"

            batch.set(
                regRef,
                mapOf(
                    "userId" to uid,
                    "tournamentId" to tournament.id,
                    "tournamentTitle" to tournament.title.take(100),
                    "gameMode" to tournament.category.title.take(40),
                    "mapName" to tournament.mapName.take(40),
                    "matchType" to tournament.matchType.take(30),
                    "entryFee" to fee,
                    "prizePool" to tournament.prizePool.toLong(),
                    "perKill" to tournament.perKill.toLong(),
                    "scheduleLabel" to tournament.scheduleLabel.take(60),
                    "slotNumber" to slotNumber.toLong(),
                    "ign" to cleanIgn,
                    "ffUid" to cleanUid,
                    "status" to status,
                    "roomId" to tournament.demoRoomId,
                    "roomPassword" to tournament.demoRoomPassword,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.update(
                userDoc(uid),
                mapOf(
                    "ign" to cleanIgn,
                    "ffUid" to cleanUid,
                    "walletBalance" to newWallet,
                    "depositBalance" to newDeposit,
                    "winningBalance" to newWinning,
                    "totalMatches" to (profile.totalMatches + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (fee > 0L) {
                val txRef = userDoc(uid).collection("transactions").document()
                batch.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "ENTRY_FEE",
                        "amount" to fee,
                        "method" to "Wallet",
                        "status" to "COMPLETED",
                        "note" to "Joined ${tournament.title}".take(160),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val notifRef = userDoc(uid).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to if (tournament.isLive) "Room ID Unlocked!" else "ম্যাচ স্লট কনফার্ম হয়েছে",
                    "body" to "${tournament.title} • Slot #$slotNumber • Room ID: ${tournament.demoRoomId}",
                    "category" to if (tournament.isLive) "ROOM" else "MATCH",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitDepositRequest(
        amount: Int,
        method: String,
        invoiceId: String,
        senderNumber: String,
        trxId: String
    ): Result<Unit> {
        var docPath = "users/unknown/transactions"
        return try {
            val uid = requireUserId()
            require(amount in 10..5000) { "Amount must be between ৳10 and ৳5,000" }
            val cleanNumber = senderNumber.trim()
            val cleanTrx = trxId.trim().uppercase()
            val cleanInvoice = invoiceId.trim().take(60)
            require(cleanNumber.length in 6..30) { "Enter a valid number" }
            require(cleanTrx.length in 4..40) { "Enter a valid Transaction ID (TrxID)" }

            val txRef = userDoc(uid).collection("transactions").document()
            docPath = txRef.path

            val batch = db.batch()
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "DEPOSIT",
                    "amount" to amount.toLong(),
                    "method" to method.take(30),
                    "accountNumber" to cleanNumber,
                    "trxId" to cleanTrx,
                    "invoiceId" to cleanInvoice,
                    "status" to "PENDING",
                    "note" to "$method Add Money (TrxID: $cleanTrx)".take(160),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val notifRef = userDoc(uid).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to "অ্যাড মানি রিকোয়েস্ট জমা হয়েছে",
                    "body" to "৳$amount ($method • TrxID: $cleanTrx) ভেরিফিকেশনের জন্য পেন্ডিং আছে।",
                    "category" to "WALLET",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawRequest(
        amount: Int,
        method: String,
        accountNumber: String,
        profile: UserProfile
    ): Result<Unit> {
        var docPath = "users/unknown/transactions"
        return try {
            val uid = requireUserId()
            require(amount in 100..50000) { "Minimum withdraw is ৳100" }
            require(profile.winningBalance >= amount) {
                "Only Winning Balance (৳${profile.winningBalance}) can be withdrawn."
            }
            val cleanNumber = accountNumber.trim()
            require(cleanNumber.length in 6..30) { "Enter a valid $method number" }

            val txRef = userDoc(uid).collection("transactions").document()
            docPath = txRef.path
            val newWinning = profile.winningBalance - amount.toLong()
            val newWallet = profile.depositBalance + newWinning

            val batch = db.batch()
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "WITHDRAW",
                    "amount" to amount.toLong(),
                    "method" to method.take(30),
                    "accountNumber" to cleanNumber,
                    "status" to "PENDING",
                    "note" to "Withdraw to $method ($cleanNumber)".take(160),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userDoc(uid),
                mapOf(
                    "winningBalance" to newWinning,
                    "walletBalance" to newWallet,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val notifRef = userDoc(uid).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to "উইথড্র রিকোয়েস্ট গৃহীত হয়েছে",
                    "body" to "৳$amount পেআউট রিকোয়েস্ট ($method: $cleanNumber) প্রক্রিয়াধীন।",
                    "category" to "WALLET",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun orderTopUpPackage(
        pkg: TopUpPackage,
        playerUid: String,
        method: String,
        profile: UserProfile
    ): Result<Unit> {
        var docPath = "users/unknown/topupOrders"
        return try {
            val uid = requireUserId()
            val cleanUid = playerUid.trim()
            require(cleanUid.length in 5..30) { "Enter a valid Free Fire UID" }
            val price = pkg.priceBdt.toLong()
            if (method == "Wallet") {
                require(profile.walletBalance >= price) {
                    "Insufficient wallet balance (৳${profile.walletBalance}). Need ৳$price."
                }
            }

            val orderRef = userDoc(uid).collection("topupOrders").document()
            docPath = orderRef.path
            val batch = db.batch()
            batch.set(
                orderRef,
                mapOf(
                    "userId" to uid,
                    "packageName" to pkg.name.take(80),
                    "diamonds" to pkg.diamonds.toLong(),
                    "price" to price,
                    "playerUid" to cleanUid,
                    "method" to method.take(30),
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (method == "Wallet") {
                val deductDeposit = minOf(profile.depositBalance, price)
                val deductWinning = price - deductDeposit
                val newDeposit = profile.depositBalance - deductDeposit
                val newWinning = profile.winningBalance - deductWinning
                batch.update(
                    userDoc(uid),
                    mapOf(
                        "depositBalance" to newDeposit,
                        "winningBalance" to newWinning,
                        "walletBalance" to (newDeposit + newWinning),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val txRef = userDoc(uid).collection("transactions").document()
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "TOP_UP",
                    "amount" to price,
                    "method" to method.take(30),
                    "status" to if (method == "Wallet") "COMPLETED" else "PENDING",
                    "note" to "${pkg.name} for UID $cleanUid".take(160),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val notifRef = userDoc(uid).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to "টপ-আপ অর্ডার প্লেস হয়েছে",
                    "body" to "${pkg.name} • UID $cleanUid ($method)",
                    "category" to "WALLET",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitVideoPromo(videoUrl: String): Result<Unit> {
        var docPath = "users/unknown/videoPromos"
        return try {
            val uid = requireUserId()
            val cleanUrl = videoUrl.trim()
            require(cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://")) {
                "সঠিক ভিডিও লিংক দিন (https://...)"
            }
            require(cleanUrl.length in 8..300) { "লিংকের দৈর্ঘ্য সঠিক নয়" }

            val platform = when {
                cleanUrl.contains("tiktok", ignoreCase = true) -> "TikTok"
                cleanUrl.contains("youtu", ignoreCase = true) -> "YouTube"
                cleanUrl.contains("facebook", ignoreCase = true) || cleanUrl.contains("fb.watch", ignoreCase = true) -> "Facebook"
                cleanUrl.contains("instagram", ignoreCase = true) -> "Instagram"
                else -> "Other"
            }

            val ref = userDoc(uid).collection("videoPromos").document()
            docPath = ref.path
            val batch = db.batch()
            batch.set(
                ref,
                mapOf(
                    "userId" to uid,
                    "videoUrl" to cleanUrl,
                    "platform" to platform,
                    "status" to "PENDING",
                    "rewardAmount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val notifRef = userDoc(uid).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to "ভিডিও লিংক জমা হয়েছে!",
                    "body" to "$platform ভিডিও লিংক যাচাইয়ের জন্য জমা নেওয়া হয়েছে।",
                    "category" to "PROMO",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var docPath = "users/unknown/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid/notifications/$notificationId"
            userDoc(uid).collection("notifications").document(notificationId)
                .update(
                    mapOf(
                        "unread" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
