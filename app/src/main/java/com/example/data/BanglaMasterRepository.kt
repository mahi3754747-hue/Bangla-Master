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
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun currentSeasonMonth(): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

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

    fun observeSpinConfig(): Flow<SpinConfig> = flow {
        emitAll(
            db.collection("appConfig").document("spin")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) SpinConfig()
                    else snapshot.toObject(SpinConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.takeIf { it.segments.size >= 2 } ?: SpinConfig()
                }
                .catch { emit(SpinConfig()) }
        )
    }

    fun observeTutorialsConfig(): Flow<TutorialsConfig> = flow {
        emitAll(
            db.collection("appConfig").document("tutorials")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) TutorialsConfig()
                    else snapshot.toObject(TutorialsConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.takeIf { it.items.isNotEmpty() } ?: TutorialsConfig()
                }
                .catch { emit(TutorialsConfig()) }
        )
    }

    fun observeGameModes(): Flow<List<GameModeDoc>> = flow {
        emitAll(
            db.collection("gameModes")
                .snapshots()
                .map { snap ->
                    val list = snap.toObjects(GameModeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.active }
                        .sortedBy { it.sortOrder }
                    if (list.isEmpty()) DefaultPresets.defaultModes else list
                }
                .catch { emit(DefaultPresets.defaultModes) }
        )
    }

    fun observeTournaments(): Flow<List<TournamentDoc>> = flow {
        emitAll(
            db.collection("tournaments")
                .snapshots()
                .map { snap ->
                    val list = snap.toObjects(TournamentDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.isLive }
                    if (list.isEmpty()) DefaultPresets.defaultTournaments else list
                }
                .catch { emit(DefaultPresets.defaultTournaments) }
        )
    }

    fun observeTopUpPackages(): Flow<List<TopUpPackageDoc>> = flow {
        emitAll(
            db.collection("topUpPackages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TopUpPackageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.active }
                        .sortedWith(compareBy<TopUpPackageDoc> { it.sortOrder }.thenBy { it.priceBdt })
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observePublicLeaderboard(): Flow<List<PublicLeaderboardDoc>> = flow {
        emitAll(
            db.collection("publicLeaderboard")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicLeaderboardDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.totalEarnings }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeTeams(): Flow<List<SquadTeamDoc>> = flow {
        emitAll(
            db.collection("teams")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SquadTeamDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<SquadTeamDoc> { it.seasonPoints }.thenByDescending { it.totalWins })
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeMyFairPlayReports(uid: String): Flow<List<FairPlayReportDoc>> = flow {
        emitAll(
            db.collection("fairPlayReports")
                .whereEqualTo("reporterUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FairPlayReportDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeMySupportTickets(uid: String): Flow<List<SupportTicketDoc>> = flow {
        emitAll(
            db.collection("supportTickets")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicketDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeSupportMessages(uid: String): Flow<List<SupportMessage>> = flow {
        emitAll(
            db.collection("supportChats").document(uid)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeIsDelegatedAdmin(email: String?): Flow<Boolean> = flow {
        val norm = AdminConfig.normalizeEmail(email)
        if (norm.isBlank()) {
            emit(false)
            return@flow
        }
        if (AdminConfig.isOwnerEmail(norm)) {
            emit(true)
            return@flow
        }
        emitAll(
            db.collection("adminRoles").document(norm)
                .snapshots()
                .map { snap -> snap.exists() && snap.getBoolean("active") == true }
                .catch { emit(false) }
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
                val settingsSnap = runCatching { db.collection("appConfig").document("settings").get().await() }.getOrNull()
                val welcomeEnabled = settingsSnap?.getBoolean("welcomeBonusEnabled") ?: true
                val welcomeAmount = if (welcomeEnabled) {
                    (settingsSnap?.getLong("welcomeBonusAmount") ?: 100L).coerceIn(0L, 5000L)
                } else 0L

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
                    "walletBalance" to welcomeAmount,
                    "depositBalance" to welcomeAmount,
                    "winningBalance" to 0L,
                    "totalMatches" to 0L,
                    "totalKills" to 0L,
                    "totalWins" to 0L,
                    "totalEarnings" to 0L,
                    "referralCode" to referral,
                    "rulesAccepted" to false,
                    "signatureText" to "",
                    "signatureDate" to "",
                    "badges" to emptyList<String>(),
                    "referredBy" to "",
                    "referralCount" to 0L,
                    "lastSpinDate" to "",
                    "username" to "",
                    "recoveryEmail" to "",
                    "backupSetupDone" to false,
                    "bio" to "",
                    "profileStatus" to "Online",
                    "rating" to 100.0,
                    "xp" to 0L,
                    "level" to 1L,
                    "equippedTitle" to "",
                    "earnedTitles" to emptyList<String>(),
                    "lastActiveAtMillis" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(docRef, profilePayload)

                if (welcomeAmount > 0L) {
                    val bonusTxRef = docRef.collection("transactions").document("welcome_bonus")
                    batch.set(
                        bonusTxRef,
                        mapOf(
                            "userId" to uid,
                            "type" to "BONUS",
                            "amount" to welcomeAmount,
                            "method" to "Wallet",
                            "verifyMode" to "AUTO",
                            "status" to "COMPLETED",
                            "note" to "Bangla Master welcome bonus credits",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val welcomeNotifRef = docRef.collection("notifications").document("welcome_notif")
                batch.set(
                    welcomeNotifRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "স্বাগতম Bangla Master-এ!",
                        "body" to if (welcomeAmount > 0L) {
                            "আপনার ওয়ালেটে ৳$welcomeAmount বোনাস যোগ হয়েছে। Daily Free Spin ও 6 AI Coach ব্যবহার করুন!"
                        } else {
                            "Bangla Master-এ স্বাগতম! টুর্নামেন্ট, Daily Free Spin ও 6 AI Coach ব্যবহার করুন!"
                        },
                        "category" to "PROMO",
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val lbRef = db.collection("publicLeaderboard").document(uid)
                batch.set(
                    lbRef,
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "ign" to safeName.take(20),
                        "badges" to emptyList<String>(),
                        "totalMatches" to 0L,
                        "totalKills" to 0L,
                        "totalWins" to 0L,
                        "totalEarnings" to 0L,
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

    suspend fun acceptRulesWithSignature(signatureText: String, rulesVersion: Long = 1L): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val cleanSig = signatureText.trim().take(100)
            require(cleanSig.length >= 2) { "অনুগ্রহ করে আপনার স্বাক্ষর দিন।" }
            val safeVersion = rulesVersion.coerceAtLeast(1L)
            userDoc(uid).update(
                mapOf(
                    "rulesAccepted" to true,
                    "acceptedRulesVersion" to safeVersion,
                    "signatureText" to cleanSig,
                    "signatureDate" to todayDateKey(),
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

    suspend fun applyReferralCode(code: String, profile: UserProfile, bonusAmount: Long): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val cleanCode = code.trim().uppercase()
            require(cleanCode.length in 4..20) { "সঠিক রেফারেল কোড দিন।" }
            require(profile.referredBy.isBlank()) { "আপনি ইতিমধ্যে একটি রেফারেল কোড ব্যবহার করেছেন।" }
            require(cleanCode != profile.referralCode.uppercase()) { "নিজের রেফারেল কোড ব্যবহার করা যাবে না।" }

            val safeBonus = bonusAmount.coerceIn(0L, 100L)
            val newDeposit = (profile.depositBalance + safeBonus).coerceAtMost(1_000_000L)
            val newWallet = (newDeposit + profile.winningBalance).coerceAtMost(1_000_000L)

            val batch = db.batch()
            batch.update(
                userDoc(uid),
                mapOf(
                    "referredBy" to cleanCode,
                    "depositBalance" to newDeposit,
                    "walletBalance" to newWallet,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (safeBonus > 0L) {
                batch.set(
                    userDoc(uid).collection("transactions").document(),
                    mapOf(
                        "userId" to uid,
                        "type" to "REFERRAL",
                        "amount" to safeBonus,
                        "method" to "Invite",
                        "verifyMode" to "AUTO",
                        "status" to "COMPLETED",
                        "note" to "Referral bonus ($cleanCode)".take(160),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimDailySpin(segment: SpinSegment, profile: UserProfile): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val today = todayDateKey()
            require(profile.lastSpinDate != today) { "আজকের ফ্রি স্পিন শেষ! আগামীকাল আবার আসুন।" }

            val reward = segment.amount.coerceIn(0L, 500L)
            val newDeposit = (profile.depositBalance + reward).coerceAtMost(1_000_000L)
            val newWallet = (newDeposit + profile.winningBalance).coerceAtMost(1_000_000L)

            val batch = db.batch()
            batch.update(
                userDoc(uid),
                mapOf(
                    "lastSpinDate" to today,
                    "depositBalance" to newDeposit,
                    "walletBalance" to newWallet,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (reward > 0L) {
                batch.set(
                    userDoc(uid).collection("transactions").document(),
                    mapOf(
                        "userId" to uid,
                        "type" to "SPIN",
                        "amount" to reward,
                        "method" to "Daily Spin",
                        "verifyMode" to "AUTO",
                        "status" to "COMPLETED",
                        "note" to "Daily Free Spin Reward (${segment.label})".take(160),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    userDoc(uid).collection("notifications").document(),
                    mapOf(
                        "userId" to uid,
                        "title" to "ডেইলি স্পিন বিজয়ী!",
                        "body" to "অভিনন্দন! আপনি স্পিন করে ৳$reward জিতেছেন।",
                        "category" to "SPIN",
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendSupportMessage(
        text: String,
        profile: UserProfile?
    ): Result<Unit> {
        var docPath = "supportChats/unknown"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(1000)
            require(cleanText.isNotBlank()) { "মেসেজ লিখুন।" }
            val userName = (profile?.displayName?.takeIf { it.isNotBlank() } ?: "Player").take(60)
            val badges = profile?.badges.orEmpty()

            val chatRef = db.collection("supportChats").document(uid)
            docPath = chatRef.path
            val msgRef = chatRef.collection("messages").document()

            val batch = db.batch()
            batch.set(
                chatRef,
                mapOf(
                    "userId" to uid,
                    "userName" to userName,
                    "userBadges" to badges,
                    "lastMessage" to cleanText.take(380),
                    "lastSenderRole" to "PLAYER",
                    "unreadByAdmin" to true,
                    "unreadByPlayer" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            batch.set(
                msgRef,
                mapOf(
                    "text" to cleanText,
                    "senderRole" to "PLAYER",
                    "senderName" to userName,
                    "createdAt" to FieldValue.serverTimestamp()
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

            val batch = db.batch()
            batch.update(
                userDoc(uid),
                mapOf(
                    "displayName" to cleanName,
                    "ign" to cleanIgn,
                    "ffUid" to cleanUid,
                    "mobileNumber" to cleanMobile,
                    "teamName" to cleanTeam,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("publicLeaderboard").document(uid),
                mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "ign" to cleanIgn,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            batch.commit().await()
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
        profile: UserProfile,
        teamMode: String = "SOLO",
        teammates: List<Pair<String, String>> = emptyList(),
        freeTicketId: String? = null
    ): Result<Int> {
        var docPath = "users/unknown/registrations/${tournament.id}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid/registrations/${tournament.id}"
            val cleanIgn = ign.trim()
            val cleanUid = ffUid.trim()
            require(cleanIgn.length in 2..40) { "In-Game Name must be 2–40 characters" }
            require(cleanUid.length in 5..30) { "Free Fire UID must be 5–30 digits" }

            val normalizedFormat = tournament.matchType.trim().lowercase()
            val allowedModes = when {
                normalizedFormat.contains("squad") -> setOf("SOLO", "DUO", "SQUAD")
                normalizedFormat.contains("duo") -> setOf("SOLO", "DUO")
                else -> setOf("SOLO")
            }
            val safeTeamMode = teamMode.trim().uppercase().let { if (it in allowedModes) it else "SOLO" }
            val playerCount = when (safeTeamMode) {
                "DUO" -> 2
                "SQUAD" -> 4
                else -> 1
            }
            val requiredTeammates = playerCount - 1
            val cleanTeammates = teammates.take(requiredTeammates).mapNotNull { (name, tUid) ->
                val n = name.trim()
                val u = tUid.trim()
                if (n.length >= 2 && u.length >= 5) Pair(n.take(24), u.take(20)) else null
            }
            require(cleanTeammates.size == requiredTeammates) {
                if (requiredTeammates == 1) {
                    "Duo রেজিস্ট্রেশনের জন্য পার্টনারের IGN ও FF UID দিন।"
                } else {
                    "Squad রেজিস্ট্রেশনের জন্য বাকি ৩ জন প্লেয়ারের IGN ও FF UID দিন।"
                }
            }

            val unitFee = tournament.entryFee.toLong()
            val usingTicket = !freeTicketId.isNullOrBlank()
            val totalFee = if (usingTicket) 0L else unitFee * playerCount.toLong()
            val teammatesSummary = if (cleanTeammates.isEmpty()) {
                ""
            } else {
                cleanTeammates.joinToString(", ") { "${it.first}(${it.second})" }.take(280)
            }

            val userRef = userDoc(uid)
            val regRef = userRef.collection("registrations").document(tournament.id)
            val matchRef = db.collection("tournaments").document(tournament.id)
            val txRef = userRef.collection("transactions").document()
            val notifRef = userRef.collection("notifications").document()
            val ticketRef = freeTicketId?.takeIf { it.isNotBlank() }
                ?.let { userRef.collection("freeTickets").document(it) }
            val status = if (tournament.isLive) "LIVE" else "REGISTERED"
            var assignedSlot = slotNumber.coerceIn(1, tournament.totalSlots.coerceAtLeast(1))

            db.runTransaction { txn ->
                val existingReg = txn.get(regRef)
                require(!existingReg.exists()) { "আপনি ইতিমধ্যেই এই ম্যাচে রেজিস্ট্রেশন করেছেন!" }

                if (ticketRef != null) {
                    val tSnap = txn.get(ticketRef)
                    require(tSnap.exists() && tSnap.getBoolean("used") != true) {
                        "এই ফ্রি ম্যাচ টিকেটটি ব্যবহার করা হয়েছে বা পাওয়া যায়নি।"
                    }
                    val tMatchId = tSnap.getString("matchId").orEmpty()
                    require(tMatchId.isBlank() || tMatchId == tournament.id) {
                        "এই টিকেটটি অন্য একটি ম্যাচের জন্য প্রযোজ্য।"
                    }
                }

                val userSnap = txn.get(userRef)
                val curDeposit = userSnap.getLong("depositBalance") ?: profile.depositBalance
                val curWinning = userSnap.getLong("winningBalance") ?: profile.winningBalance
                val curWallet = curDeposit + curWinning
                require(curWallet >= totalFee) {
                    "অপর্যাপ্ত ব্যালেন্স (৳$curWallet)। $safeTeamMode ($playerCount জন) এন্ট্রি ফি ৳$totalFee।"
                }

                val matchSnap = txn.get(matchRef)
                // All reads are now finished — safe to perform writes.
                if (ticketRef != null) {
                    txn.update(ticketRef, mapOf("used" to true))
                }
                if (matchSnap.exists()) {
                    val curFilled = matchSnap.getLong("filledSlots") ?: 0L
                    val maxSlots = matchSnap.getLong("totalSlots") ?: tournament.totalSlots.toLong()
                    require(curFilled + playerCount <= maxSlots) {
                        "পর্যাপ্ত ফাঁকা স্লট নেই! ফাঁকা আছে ${(maxSlots - curFilled).coerceAtLeast(0L)}টি।"
                    }
                    // Auto-assign sequential slot number (#1 -> #48) in order of joining
                    assignedSlot = (curFilled + 1L).toInt().coerceIn(1, maxSlots.toInt())
                    txn.update(
                        matchRef,
                        mapOf(
                            "filledSlots" to (curFilled + playerCount.toLong()),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val deductFromDeposit = minOf(curDeposit, totalFee)
                val deductFromWinning = totalFee - deductFromDeposit
                val newDeposit = curDeposit - deductFromDeposit
                val newWinning = curWinning - deductFromWinning
                val newWallet = newDeposit + newWinning
                val curMatches = userSnap.getLong("totalMatches") ?: profile.totalMatches
                val payerUsername = userSnap.getString("username").orEmpty()
                    .ifBlank { profile.displayName.ifBlank { cleanIgn } }
                val userBadges = (userSnap.get("badges") as? List<*>)
                    ?.mapNotNull { it as? String } ?: profile.badges
                val equippedTitle = userSnap.getString("equippedTitle").orEmpty()

                txn.set(
                    regRef,
                    mapOf(
                        "userId" to uid,
                        "tournamentId" to tournament.id,
                        "tournamentTitle" to tournament.title.take(100),
                        "gameMode" to tournament.category.title.take(40),
                        "mapName" to tournament.mapName.take(40),
                        "matchType" to tournament.matchType.take(30),
                        "teamMode" to safeTeamMode,
                        "playerCount" to playerCount.toLong(),
                        "entryFee" to unitFee,
                        "totalFeePaid" to totalFee,
                        "prizePool" to tournament.prizePool.toLong(),
                        "perKill" to tournament.perKill.toLong(),
                        "scheduleLabel" to tournament.scheduleLabel.take(60),
                        "slotNumber" to assignedSlot.toLong(),
                        "ign" to cleanIgn,
                        "ffUid" to cleanUid,
                        "teammatesSummary" to teammatesSummary,
                        "payerUsername" to payerUsername.take(40),
                        "userBadges" to userBadges.take(8),
                        "equippedTitle" to equippedTitle.take(40),
                        "freeTicketUsed" to usingTicket,
                        "killsAwarded" to 0L,
                        "positionAwarded" to 0L,
                        "prizeAwarded" to 0L,
                        "status" to status,
                        "roomId" to tournament.demoRoomId,
                        "roomPassword" to tournament.demoRoomPassword,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                txn.update(
                    userRef,
                    mapOf(
                        "ign" to cleanIgn,
                        "ffUid" to cleanUid,
                        "walletBalance" to newWallet,
                        "depositBalance" to newDeposit,
                        "winningBalance" to newWinning,
                        "totalMatches" to (curMatches + 1L),
                        "seasonPoints" to ((userSnap.getLong("seasonPoints") ?: profile.seasonPoints) + 10L * playerCount),
                        "seasonMonth" to currentSeasonMonth(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (totalFee > 0L) {
                    txn.set(
                        txRef,
                        mapOf(
                            "userId" to uid,
                            "type" to "ENTRY_FEE",
                            "amount" to totalFee,
                            "method" to "Wallet",
                            "verifyMode" to "AUTO",
                            "status" to "COMPLETED",
                            "note" to "Joined ${tournament.title} ($safeTeamMode x$playerCount)".take(160),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                txn.set(
                    notifRef,
                    mapOf(
                        "userId" to uid,
                        "title" to if (tournament.isLive) "Room ID Unlocked!" else "ম্যাচ স্লট কনফার্ম হয়েছে ($safeTeamMode)",
                        "body" to "${tournament.title} • $safeTeamMode ($playerCount জন) • Slot #$assignedSlot • ফি ${if (usingTicket) "FREE TICKET" else "৳$totalFee"}",
                        "category" to if (tournament.isLive) "ROOM" else "MATCH",
                        "roomId" to tournament.demoRoomId,
                        "roomPassword" to tournament.demoRoomPassword,
                        "tournamentId" to tournament.id,
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(assignedSlot)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Squad / Team Recruitment CRUD ---
    suspend fun createSquadTeam(
        name: String,
        tag: String,
        bio: String,
        profile: UserProfile
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val cleanName = name.trim().take(36)
        val cleanTag = tag.trim().uppercase().take(6)
        val cleanBio = bio.trim().take(160)
        require(cleanName.length >= 2) { "স্কোয়াডের নাম কমপক্ষে ২ অক্ষর হতে হবে।" }
        val teamRef = db.collection("teams").document()
        val captainName = profile.ign.ifBlank { profile.displayName.ifBlank { "Captain" } }.take(40)
        val batch = db.batch()
        batch.set(
            teamRef,
            mapOf(
                "name" to cleanName,
                "tag" to cleanTag.ifBlank { cleanName.take(3).uppercase() },
                "bio" to cleanBio.ifBlank { "Active Free Fire Tournament Squad" },
                "captainUid" to uid,
                "captainName" to captainName,
                "memberUids" to listOf(uid),
                "memberNames" to listOf(captainName),
                "maxMembers" to 4L,
                "recruiting" to true,
                "totalWins" to profile.totalWins,
                "seasonPoints" to profile.seasonPoints,
                "seasonMonth" to currentSeasonMonth(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            userDoc(uid),
            mapOf("teamName" to cleanName, "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.commit().await()
    }

    suspend fun joinSquadTeam(team: SquadTeamDoc, profile: UserProfile): Result<Unit> = runCatching {
        val uid = requireUserId()
        require(team.id.isNotBlank()) { "Invalid team" }
        val memberLabel = profile.ign.ifBlank { profile.displayName.ifBlank { "Player" } }.take(40)
        val teamRef = db.collection("teams").document(team.id)
        db.runTransaction { txn ->
            val snap = txn.get(teamRef)
            val curUids = (snap.get("memberUids") as? List<*>)?.filterIsInstance<String>().orEmpty()
            val curNames = (snap.get("memberNames") as? List<*>)?.filterIsInstance<String>().orEmpty()
            val max = snap.getLong("maxMembers") ?: 4L
            require(!curUids.contains(uid)) { "আপনি ইতিমধ্যেই এই স্কোয়াডে আছেন।" }
            require(curUids.size < max) { "এই স্কোয়াডটি পূর্ণ ($max/$max)!" }
            txn.update(
                teamRef,
                mapOf(
                    "memberUids" to (curUids + uid),
                    "memberNames" to (curNames + memberLabel),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            txn.update(
                userDoc(uid),
                mapOf("teamName" to team.name.take(40), "updatedAt" to FieldValue.serverTimestamp())
            )
        }.await()
    }

    suspend fun leaveSquadTeam(team: SquadTeamDoc, profile: UserProfile): Result<Unit> = runCatching {
        val uid = requireUserId()
        val teamRef = db.collection("teams").document(team.id)
        if (team.captainUid == uid && team.memberUids.size <= 1) {
            teamRef.delete().await()
            userDoc(uid).update(mapOf("teamName" to "Team Bangla", "updatedAt" to FieldValue.serverTimestamp())).await()
        } else {
            val memberLabel = profile.ign.ifBlank { profile.displayName.ifBlank { "Player" } }.take(40)
            val newUids = team.memberUids.filterNot { it == uid }
            val newNames = team.memberNames.filterNot { it == memberLabel }.ifEmpty { team.memberNames.take(newUids.size) }
            val newCaptain = if (team.captainUid == uid) newUids.firstOrNull().orEmpty() else team.captainUid
            val batch = db.batch()
            batch.update(
                teamRef,
                mapOf(
                    "captainUid" to newCaptain,
                    "memberUids" to newUids,
                    "memberNames" to newNames,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userDoc(uid),
                mapOf("teamName" to "Team Bangla", "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.commit().await()
        }
    }

    suspend fun toggleTeamRecruiting(teamId: String, recruiting: Boolean): Result<Unit> = runCatching {
        requireUserId()
        db.collection("teams").document(teamId).update(
            mapOf("recruiting" to recruiting, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    // --- Fair Play Report ---
    suspend fun submitFairPlayReport(
        suspectUid: String,
        suspectIgn: String,
        matchTitle: String,
        category: String,
        description: String,
        profile: UserProfile?,
        matchFee: String = "",
        matchTime: String = "",
        matchDate: String = "",
        evidenceUrl: String = ""
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val cleanSuspectUid = suspectUid.trim().take(30)
        val cleanIgn = suspectIgn.trim().take(40)
        val cleanDesc = description.trim().take(580)
        require(cleanSuspectUid.length >= 4 || cleanIgn.length >= 2) {
            "সন্দেহজনক প্লেয়ারের UID অথবা IGN লিখুন।"
        }
        require(cleanDesc.length >= 5) { "ঘটনার সংক্ষিপ্ত বিবরণ লিখুন (কমপক্ষে ৫ অক্ষর)।" }
        db.collection("fairPlayReports").document().set(
            mapOf(
                "reporterUid" to uid,
                "reporterName" to (profile?.displayName?.ifBlank { "Player" } ?: "Player").take(60),
                "suspectUid" to cleanSuspectUid,
                "suspectIgn" to cleanIgn,
                "matchTitle" to matchTitle.trim().take(100),
                "matchFee" to matchFee.trim().take(40),
                "matchTime" to matchTime.trim().take(40),
                "matchDate" to matchDate.trim().take(40),
                "category" to category.trim().ifBlank { "হ্যাক / চিট ব্যবহার" }.take(60),
                "description" to cleanDesc,
                "evidenceUrl" to evidenceUrl.trim().take(250_000),
                "status" to "OPEN",
                "adminNote" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- Support Ticket ---
    suspend fun submitSupportTicket(
        category: String,
        subject: String,
        message: String,
        profile: UserProfile?
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val cleanSubject = subject.trim().take(100)
        val cleanMessage = message.trim().take(800)
        require(cleanSubject.length >= 3) { "টিকেট সাবজেক্ট লিখুন।" }
        require(cleanMessage.length >= 8) { "অভিযোগ বা সমস্যার বিস্তারিত লিখুন।" }
        db.collection("supportTickets").document().set(
            mapOf(
                "userId" to uid,
                "userName" to (profile?.displayName?.ifBlank { "Player" } ?: "Player").take(60),
                "category" to category.trim().ifBlank { "GENERAL" }.take(30),
                "subject" to cleanSubject,
                "message" to cleanMessage,
                "status" to "OPEN",
                "adminReply" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    /**
     * Strict SMS TrxID Auto-Verification:
     * Checks /paymentSmsInbox/{trxId} (uploaded automatically by the Admin device's
     * notification sync or pasted manually in the Admin Panel).
     * - Exact match (same TrxID + same method + same amount + unclaimed):
     *   Atomically marks claimed, credits wallet instantly as COMPLETED (verifyMode="AUTO_SMS").
     * - Mismatch / missing / already claimed:
     *   Fails verification with a clear message and does NOT credit any balance.
     */
    suspend fun submitDepositRequest(
        amount: Int,
        method: String,
        invoiceId: String,
        senderNumber: String,
        trxId: String,
        profile: UserProfile?,
        autoDepositEnabled: Boolean
    ): Result<Boolean> {
        var docPath = "paymentSmsInbox/unknown"
        return try {
            val uid = requireUserId()
            require(amount in 10..5000) { "Amount must be between ৳10 and ৳5,000" }
            val cleanNumber = senderNumber.trim()
            val cleanTrx = trxId.trim().uppercase()
            val cleanInvoice = invoiceId.trim().take(60)
            require(cleanNumber.length in 6..30) { "Enter a valid number" }
            require(cleanTrx.length in 6..20 && Regex("^[A-Z0-9_-]+$").matches(cleanTrx)) {
                "সঠিক Transaction ID (TrxID) লিখুন।"
            }

            if (autoDepositEnabled && profile != null) {
                val smsRef = db.collection("paymentSmsInbox").document(cleanTrx)
                val txRef = userDoc(uid).collection("transactions").document()
                val notifRef = userDoc(uid).collection("notifications").document()
                val userRef = userDoc(uid)
                docPath = smsRef.path

                db.runTransaction { txn ->
                    val smsSnap = txn.get(smsRef)
                    if (!smsSnap.exists()) {
                        throw IllegalStateException(
                            "ট্রানজেকশন ID '$cleanTrx' অ্যাডমিনের মেসেজ লিস্টে মেলেনি! সঠিক TrxID দিন অথবা মেসেজ আসা পর্যন্ত অপেক্ষা করুন।"
                        )
                    }
                    val alreadyClaimed = smsSnap.getBoolean("claimed") == true
                    if (alreadyClaimed) {
                        throw IllegalStateException("এই TrxID ($cleanTrx) আগেই ভেরিফাই করা হয়ে গেছে!")
                    }
                    val smsMethod = smsSnap.getString("method").orEmpty()
                    val smsAmount = smsSnap.getLong("amount") ?: 0L
                    if (!smsMethod.equals(method, ignoreCase = true)) {
                        throw IllegalStateException("পেমেন্ট মেথড মেলেনি! এই TrxID টি '$smsMethod'-এর জন্য।")
                    }
                    if (smsAmount != amount.toLong()) {
                        throw IllegalStateException("টাকার পরিমাণ মেলেনি! অ্যাডমিনের মেসেজে পাওয়া গেছে ৳$smsAmount।")
                    }

                    val userSnap = txn.get(userRef)
                    val curDeposit = userSnap.getLong("depositBalance") ?: profile.depositBalance
                    val curWinning = userSnap.getLong("winningBalance") ?: profile.winningBalance
                    val newDeposit = (curDeposit + smsAmount).coerceAtMost(1_000_000L)
                    val newWallet = (newDeposit + curWinning).coerceAtMost(1_000_000L)

                    txn.update(
                        smsRef,
                        mapOf(
                            "claimed" to true,
                            "claimedByUid" to uid,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    txn.set(
                        txRef,
                        mapOf(
                            "userId" to uid,
                            "type" to "DEPOSIT",
                            "amount" to smsAmount,
                            "method" to method.take(30),
                            "accountNumber" to cleanNumber,
                            "trxId" to cleanTrx,
                            "invoiceId" to cleanInvoice,
                            "verifyMode" to "AUTO_SMS",
                            "status" to "COMPLETED",
                            "note" to "$method Auto SMS Verified ($cleanTrx)".take(180),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    txn.update(
                        userRef,
                        mapOf(
                            "depositBalance" to newDeposit,
                            "walletBalance" to newWallet,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    txn.set(
                        notifRef,
                        mapOf(
                            "userId" to uid,
                            "title" to "অটো ডিপোজিট ভেরিফাই সফল!",
                            "body" to "৳$smsAmount ($method • TrxID: $cleanTrx) আপনার ওয়ালেটে যোগ হয়েছে।",
                            "category" to "WALLET",
                            "unread" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }.await()

                return Result.success(true)
            }

            // Manual fallback when Auto SMS verification is toggled OFF by Admin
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
                    "verifyMode" to "MANUAL",
                    "status" to "PENDING",
                    "note" to "$method Add Money (TrxID: $cleanTrx)".take(180),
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
                    "body" to "৳$amount ($method • TrxID: $cleanTrx) অ্যাডমিন ভেরিফিকেশনের জন্য পেন্ডিং আছে।",
                    "category" to "WALLET",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Atomically locks the verified RupantorPay transaction ID globally in
     * /rupantorpayClaims/{safeTxn} (write-once in firestore.rules) and credits
     * depositBalance + walletBalance so no user can ever double-claim a payment.
     */
    suspend fun creditRupantorPayDeposit(
        verified: RupantorPayClient.VerificationResult,
        invoiceId: String,
        profile: UserProfile?
    ): Result<Int> {
        val uid = requireUserId()
        val safeTxn = verified.transactionId.trim().replace(Regex("[^A-Za-z0-9_-]"), "_").take(50)
        require(safeTxn.length >= 4) { "অবৈধ RupantorPay Transaction ID।" }
        val amountLong = verified.amountBdt.toLong()
        require(amountLong in 10L..50_000L) { "অবৈধ টাকার পরিমাণ: ৳$amountLong" }

        val claimRef = db.collection("rupantorpayClaims").document(safeTxn)
        val userRef = userDoc(uid)
        val txRef = userRef.collection("transactions").document("rp_$safeTxn")
        val notifRef = userRef.collection("notifications").document()
        val docPath = claimRef.path

        return try {
            db.runTransaction { txn ->
                val claimSnap = txn.get(claimRef)
                if (claimSnap.exists()) {
                    throw IllegalStateException("এই পেমেন্টটি ($safeTxn) আগেই ভেরিফাই করে ওয়ালেটে যোগ করা হয়েছে!")
                }
                val userSnap = txn.get(userRef)
                val curDeposit = userSnap.getLong("depositBalance") ?: (profile?.depositBalance ?: 0L)
                val curWinning = userSnap.getLong("winningBalance") ?: (profile?.winningBalance ?: 0L)
                val newDeposit = (curDeposit + amountLong).coerceAtMost(1_000_000L)
                val newWallet = (newDeposit + curWinning).coerceAtMost(1_000_000L)

                val displayMethod = verified.paymentMethod.ifBlank { "RupantorPay" }.take(30)
                val referenceTrx = verified.trxId.ifBlank { verified.transactionId }.take(50)

                txn.set(
                    claimRef,
                    mapOf(
                        "userId" to uid,
                        "transactionId" to verified.transactionId.take(64),
                        "trxId" to referenceTrx,
                        "amountBdt" to amountLong,
                        "paymentMethod" to displayMethod,
                        "invoiceId" to invoiceId.trim().take(60),
                        "claimedAt" to FieldValue.serverTimestamp()
                    )
                )
                txn.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "DEPOSIT",
                        "amount" to amountLong,
                        "method" to displayMethod,
                        "accountNumber" to "RupantorPay",
                        "trxId" to referenceTrx,
                        "invoiceId" to invoiceId.trim().take(60),
                        "verifyMode" to "AUTO",
                        "status" to "COMPLETED",
                        "note" to "RupantorPay Verified ($displayMethod • $safeTxn)".take(180),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                txn.update(
                    userRef,
                    mapOf(
                        "depositBalance" to newDeposit,
                        "walletBalance" to newWallet,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                txn.set(
                    notifRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "অটো ডিপোজিট সফল! (RupantorPay)",
                        "body" to "৳$amountLong ($displayMethod • ID: $safeTxn) আপনার ওয়ালেটে যোগ হয়েছে।",
                        "category" to "WALLET",
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(verified.amountBdt)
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
                    "verifyMode" to "MANUAL",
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
        trxId: String,
        profile: UserProfile,
        recentOrders: List<TopUpOrder> = emptyList()
    ): Result<TopUpAiDecision> {
        var docPath = "users/unknown/topupOrders"
        return try {
            val uid = requireUserId()
            require(profile.accountStatus.equals("ACTIVE", ignoreCase = true) || profile.accountStatus.isBlank()) {
                "আপনার অ্যাকাউন্ট বর্তমানে ${profile.accountStatus} অবস্থায় আছে।"
            }
            val cleanUid = playerUid.trim().filter { it.isDigit() }
            require(cleanUid.length in 5..30) { "সঠিক Free Fire UID দিন (কমপক্ষে ৫ সংখ্যা)।" }
            val price = pkg.priceBdt.toLong()
            val isWallet = method.equals("Wallet", ignoreCase = true)
            val cleanTrx = trxId.trim().uppercase()

            if (isWallet) {
                require(profile.walletBalance >= price) {
                    "অপর্যাপ্ত ব্যালেন্স (৳${profile.walletBalance})। প্রয়োজন ৳$price।"
                }
            } else {
                require(cleanTrx.length in 6..20 && Regex("^[A-Z0-9_-]+$").matches(cleanTrx)) {
                    "সঠিক $method TrxID লিখুন (৬–২০ অক্ষর)।"
                }
            }

            // Real Gemini AI order/UID validation (structured JSON, honest fallback if AI unreachable)
            val aiDecision = TopUpAiVerifier.verifyOrder(
                pkg = pkg,
                playerUid = cleanUid,
                method = method,
                trxId = if (isWallet) "" else cleanTrx,
                recentOrders = recentOrders
            )
            val verifyMode = if (isWallet) "WALLET_AUTO" else "AUTO_SMS"
            val initialStatus = if (aiDecision.verified) "PROCESSING" else "PENDING"
            val cleanAiNote = aiDecision.summaryBn.take(220)

            val userRef = userDoc(uid)
            val orderRef = userRef.collection("topupOrders").document()
            val txRef = userRef.collection("transactions").document()
            val notifRef = userRef.collection("notifications").document()
            docPath = orderRef.path

            if (isWallet) {
                db.runTransaction { txn ->
                    val userSnap = txn.get(userRef)
                    val curDeposit = userSnap.getLong("depositBalance") ?: 0L
                    val curWinning = userSnap.getLong("winningBalance") ?: 0L
                    val total = curDeposit + curWinning
                    if (total < price) {
                        throw IllegalStateException("অপর্যাপ্ত ব্যালেন্স (৳$total)। প্রয়োজন ৳$price।")
                    }
                    val deductDeposit = minOf(curDeposit, price)
                    val deductWinning = price - deductDeposit
                    val newDeposit = curDeposit - deductDeposit
                    val newWinning = curWinning - deductWinning

                    txn.update(
                        userRef,
                        mapOf(
                            "depositBalance" to newDeposit,
                            "winningBalance" to newWinning,
                            "walletBalance" to (newDeposit + newWinning),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    txn.set(
                        orderRef,
                        mapOf(
                            "userId" to uid,
                            "packageName" to pkg.name.take(80),
                            "diamonds" to pkg.diamonds.toLong(),
                            "price" to price,
                            "playerUid" to cleanUid,
                            "method" to "Wallet",
                            "trxId" to "",
                            "verifyMode" to verifyMode,
                            "aiNote" to cleanAiNote,
                            "status" to initialStatus,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    txn.set(
                        txRef,
                        mapOf(
                            "userId" to uid,
                            "type" to "TOP_UP",
                            "amount" to price,
                            "method" to "Wallet",
                            "verifyMode" to "AUTO",
                            "status" to "COMPLETED",
                            "note" to "${pkg.name} • UID $cleanUid".take(180),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    txn.set(
                        notifRef,
                        mapOf(
                            "userId" to uid,
                            "title" to "টপ-আপ অর্ডার ভেরিফায়েড!",
                            "body" to "${pkg.name} (UID: $cleanUid) — $cleanAiNote".take(280),
                            "category" to "WALLET",
                            "unread" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }.await()
            } else {
                val smsRef = db.collection("paymentSmsInbox").document(cleanTrx)
                db.runTransaction { txn ->
                    val smsSnap = txn.get(smsRef)
                    if (!smsSnap.exists()) {
                        throw IllegalStateException(
                            "ট্রানজেকশন ID '$cleanTrx' অ্যাডমিনের SMS লিস্টে মেলেনি! সঠিক TrxID দিন বা একটু অপেক্ষা করুন।"
                        )
                    }
                    if (smsSnap.getBoolean("claimed") == true) {
                        throw IllegalStateException("এই TrxID ($cleanTrx) আগেই ব্যবহার করা হয়েছে!")
                    }
                    val smsMethod = smsSnap.getString("method").orEmpty()
                    val smsAmount = smsSnap.getLong("amount") ?: 0L
                    if (!smsMethod.equals(method, ignoreCase = true)) {
                        throw IllegalStateException("পেমেন্ট মেথড মেলেনি! এই TrxID টি '$smsMethod'-এর জন্য।")
                    }
                    if (smsAmount != price) {
                        throw IllegalStateException("টাকার পরিমাণ মেলেনি! মেসেজে পাওয়া গেছে ৳$smsAmount, প্রয়োজন ৳$price।")
                    }

                    txn.update(
                        smsRef,
                        mapOf(
                            "claimed" to true,
                            "claimedByUid" to uid,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    txn.set(
                        orderRef,
                        mapOf(
                            "userId" to uid,
                            "packageName" to pkg.name.take(80),
                            "diamonds" to pkg.diamonds.toLong(),
                            "price" to price,
                            "playerUid" to cleanUid,
                            "method" to method.take(30),
                            "trxId" to cleanTrx,
                            "verifyMode" to verifyMode,
                            "aiNote" to cleanAiNote,
                            "status" to initialStatus,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    txn.set(
                        txRef,
                        mapOf(
                            "userId" to uid,
                            "type" to "TOP_UP",
                            "amount" to price,
                            "method" to method.take(30),
                            "trxId" to cleanTrx,
                            "verifyMode" to "AUTO_SMS",
                            "status" to "COMPLETED",
                            "note" to "${pkg.name} • $method ($cleanTrx) • UID $cleanUid".take(180),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    txn.set(
                        notifRef,
                        mapOf(
                            "userId" to uid,
                            "title" to "অটো SMS টপ-আপ ভেরিফায়েড!",
                            "body" to "${pkg.name} ($method • $cleanTrx) — $cleanAiNote".take(280),
                            "category" to "WALLET",
                            "unread" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }.await()
            }

            Result.success(aiDecision)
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
