package com.example.data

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

class AdminRepository(private val db: FirebaseFirestore) {

    private val auth = Firebase.auth

    private suspend fun requireAdmin(): String {
        val user = auth.currentUser ?: throw IllegalStateException("Please sign in first.")
        val email = AdminConfig.normalizeEmail(user.email)
        if (AdminConfig.isOwnerEmail(email)) return user.uid
        if (email.isNotBlank()) {
            val snap = db.collection("adminRoles").document(email).get().await()
            if (snap.exists() && snap.getBoolean("active") == true) return user.uid
        }
        throw SecurityException("Admin access denied.")
    }

    private fun requireOwner(): String {
        val user = auth.currentUser ?: throw IllegalStateException("Please sign in first.")
        if (!AdminConfig.isOwnerEmail(user.email)) {
            throw SecurityException("Only the Main Owner can manage Admin Mode.")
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

    fun observeAllSupportThreads(): Flow<List<SupportThread>> = flow {
        emitAll(
            db.collection("supportChats")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { e -> rethrowAdminError(e, OperationType.LIST, "supportChats") }
        )
    }

    fun observeThreadMessages(userId: String): Flow<List<SupportMessage>> = flow {
        emitAll(
            db.collection("supportChats").document(userId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeAllGameModes(): Flow<List<GameModeDoc>> = flow {
        emitAll(
            db.collection("gameModes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GameModeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeAllTournaments(): Flow<List<TournamentDoc>> = flow {
        emitAll(
            db.collection("tournaments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TournamentDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.isLive }
                }
                .catch { emit(emptyList()) }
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

    // --- Game Modes CRUD ---
    suspend fun saveGameMode(mode: GameModeDoc): Result<Unit> = runCatching {
        requireAdmin()
        val safeId = mode.id.trim().lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")
            .ifBlank { "mode_${System.currentTimeMillis()}" }.take(60)
        val payload = mapOf(
            "id" to safeId,
            "title" to mode.title.trim().take(50),
            "subtitle" to mode.subtitle.trim().take(80),
            "accentIndex" to mode.accentIndex.coerceIn(0L, 10L),
            "imageUrl" to mode.imageUrl.trim().take(250_000),
            "presetKey" to mode.presetKey.trim().take(40).ifBlank { "br" },
            "sortOrder" to mode.sortOrder.coerceIn(0L, 1000L),
            "active" to mode.active,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("gameModes").document(safeId).set(payload).await()
    }

    suspend fun deleteGameMode(modeId: String): Result<Unit> = runCatching {
        requireAdmin()
        db.collection("gameModes").document(modeId).delete().await()
    }

    // --- Tournaments / Matches CRUD ---
    suspend fun saveTournament(doc: TournamentDoc): Result<Unit> = runCatching {
        requireAdmin()
        val safeId = doc.id.trim().lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")
            .ifBlank { "match_${System.currentTimeMillis()}" }.take(80)
        val payload = mapOf(
            "id" to safeId,
            "title" to doc.title.trim().take(100),
            "modeId" to doc.modeId.trim().take(60).ifBlank { "br_match" },
            "modeTitle" to doc.modeTitle.trim().take(50).ifBlank { "BR Match" },
            "gameName" to doc.gameName.trim().take(40).ifBlank { "Free Fire" },
            "matchType" to doc.matchType.trim().take(30).ifBlank { "Squad" },
            "mapName" to doc.mapName.trim().take(40).ifBlank { "Bermuda" },
            "version" to doc.version.trim().take(40).ifBlank { "TPP Mobile" },
            "scheduleLabel" to doc.scheduleLabel.trim().take(60).ifBlank { "Today • 09:00 PM" },
            "entryFee" to doc.entryFee.coerceIn(0L, 50000L),
            "prizePool" to doc.prizePool.coerceIn(0L, 1_000_000L),
            "perKill" to doc.perKill.coerceIn(0L, 10_000L),
            "totalSlots" to doc.totalSlots.coerceIn(2L, 200L),
            "filledSlots" to doc.filledSlots.coerceIn(0L, 200L),
            "isLive" to (doc.status == "LIVE" || doc.isLive),
            "isFeatured" to doc.isFeatured,
            "status" to doc.status.take(20).ifBlank { "UPCOMING" },
            "roomId" to doc.roomId.trim().take(40),
            "roomPassword" to doc.roomPassword.trim().take(40),
            "bannerUrl" to doc.bannerUrl.trim().take(600),
            "presetKey" to doc.presetKey.trim().take(40).ifBlank { "br" },
            "winnerText" to doc.winnerText.trim().take(200),
            "startAtMillis" to doc.startAtMillis.coerceAtLeast(0L),
            "prizeListText" to doc.prizeListText.trim().take(500),
            "rulesText" to doc.rulesText.trim().take(1000),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("tournaments").document(safeId).set(payload).await()
    }

    suspend fun deleteTournament(tournamentId: String): Result<Unit> = runCatching {
        requireAdmin()
        db.collection("tournaments").document(tournamentId).delete().await()
    }

    // --- Separate Room ID & Password Publisher (updates match + all joined players + notifications) ---
    suspend fun publishMatchRoom(
        tournament: TournamentDoc,
        roomId: String,
        roomPassword: String,
        status: String,
        regsForMatch: List<MatchRegistration>
    ): Result<Int> = runCatching {
        requireAdmin()
        val safeRoomId = roomId.trim().take(40)
        val safePass = roomPassword.trim().take(40)
        val safeStatus = status.uppercase().let {
            if (it in setOf("UPCOMING", "LIVE", "COMPLETED")) it else "LIVE"
        }
        val matchRef = db.collection("tournaments").document(tournament.id)
        matchRef.set(
            mapOf(
                "id" to tournament.id,
                "title" to tournament.title.trim().take(100),
                "modeId" to tournament.modeId.trim().take(60).ifBlank { "br_match" },
                "modeTitle" to tournament.modeTitle.trim().take(50).ifBlank { "BR Match" },
                "gameName" to tournament.gameName.trim().take(40).ifBlank { "Free Fire" },
                "matchType" to tournament.matchType.trim().take(30).ifBlank { "Squad" },
                "mapName" to tournament.mapName.trim().take(40).ifBlank { "Bermuda" },
                "version" to tournament.version.trim().take(40).ifBlank { "TPP Mobile" },
                "scheduleLabel" to tournament.scheduleLabel.trim().take(60).ifBlank { "Today • 09:00 PM" },
                "entryFee" to tournament.entryFee.coerceIn(0L, 50_000L),
                "prizePool" to tournament.prizePool.coerceIn(0L, 1_000_000L),
                "perKill" to tournament.perKill.coerceIn(0L, 10_000L),
                "totalSlots" to tournament.totalSlots.coerceIn(2L, 200L),
                "filledSlots" to tournament.filledSlots.coerceIn(0L, 200L),
                "isLive" to (safeStatus == "LIVE"),
                "isFeatured" to tournament.isFeatured,
                "status" to safeStatus,
                "roomId" to safeRoomId,
                "roomPassword" to safePass,
                "bannerUrl" to "",
                "presetKey" to tournament.presetKey.trim().take(40).ifBlank { "br" },
                "winnerText" to tournament.winnerText.trim().take(200),
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()

        val regStatus = when (safeStatus) {
            "LIVE" -> "LIVE"
            "COMPLETED" -> "COMPLETED"
            else -> "REGISTERED"
        }
        val targetRegs = regsForMatch.filter { it.tournamentId == tournament.id && it.userId.isNotBlank() }
        // Firestore batch supports max 500 writes; each player uses 2 writes (reg + notif)
        targetRegs.chunked(200).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { reg ->
                val docId = reg.id.ifBlank { reg.tournamentId }
                batch.update(
                    userDoc(reg.userId).collection("registrations").document(docId),
                    mapOf(
                        "roomId" to safeRoomId,
                        "roomPassword" to safePass,
                        "status" to regStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    userDoc(reg.userId).collection("notifications").document(),
                    mapOf(
                        "userId" to reg.userId,
                        "title" to if (safeRoomId.isNotBlank()) "Room ID পাবলিশ হয়েছে!" else "ম্যাচ স্ট্যাটাস আপডেট",
                        "body" to "${tournament.title} • ID: ${safeRoomId.ifBlank { "TBA" }} • Pass: ${safePass.ifBlank { "TBA" }}",
                        "category" to "ROOM",
                        "roomId" to safeRoomId,
                        "roomPassword" to safePass,
                        "tournamentId" to tournament.id,
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
        }
        targetRegs.size
    }

    // --- Fair Play Reports & Support Tickets ---
    fun observeAllFairPlayReports(): Flow<List<FairPlayReportDoc>> = flow {
        emitAll(
            db.collection("fairPlayReports")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FairPlayReportDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun updateFairPlayReport(
        report: FairPlayReportDoc,
        status: String,
        adminNote: String
    ): Result<Unit> = runCatching {
        requireAdmin()
        val safeStatus = status.uppercase().let {
            if (it in setOf("OPEN", "REVIEWING", "RESOLVED", "DISMISSED")) it else "RESOLVED"
        }
        val cleanNote = adminNote.trim().take(280)
        val batch = db.batch()
        batch.update(
            db.collection("fairPlayReports").document(report.id),
            mapOf(
                "status" to safeStatus,
                "adminNote" to cleanNote,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        if (report.reporterUid.isNotBlank()) {
            batch.set(
                userDoc(report.reporterUid).collection("notifications").document(),
                mapOf(
                    "userId" to report.reporterUid,
                    "title" to "Fair Play রিপোর্ট আপডেট ($safeStatus)",
                    "body" to "${report.suspectIgn.ifBlank { report.suspectUid }} সম্পর্কে আপনার রিপোর্ট: ${cleanNote.ifBlank { safeStatus }}",
                    "category" to "SUPPORT",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    fun observeAllSupportTickets(): Flow<List<SupportTicketDoc>> = flow {
        emitAll(
            db.collection("supportTickets")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicketDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun replySupportTicket(
        ticket: SupportTicketDoc,
        status: String,
        adminReply: String
    ): Result<Unit> = runCatching {
        requireAdmin()
        val safeStatus = status.uppercase().let {
            if (it in setOf("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED")) it else "RESOLVED"
        }
        val cleanReply = adminReply.trim().take(500)
        val batch = db.batch()
        batch.update(
            db.collection("supportTickets").document(ticket.id),
            mapOf(
                "status" to safeStatus,
                "adminReply" to cleanReply,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        if (ticket.userId.isNotBlank()) {
            batch.set(
                userDoc(ticket.userId).collection("notifications").document(),
                mapOf(
                    "userId" to ticket.userId,
                    "title" to "Support Ticket আপডেট ($safeStatus)",
                    "body" to "${ticket.subject}: ${cleanReply.ifBlank { "অ্যাডমিন আপনার টিকেট আপডেট করেছেন।" }}".take(260),
                    "category" to "SUPPORT",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    // --- Animated Badges Assignment (V-Badge, Pro Badge, etc.) ---
    suspend fun assignPlayerBadges(user: UserProfile, badges: List<String>): Result<Unit> = runCatching {
        requireAdmin()
        val cleanBadges = badges.distinct().take(25)
        val batch = db.batch()
        batch.update(
            userDoc(user.userId),
            mapOf(
                "badges" to cleanBadges,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("publicLeaderboard").document(user.userId),
            mapOf(
                "userId" to user.userId,
                "displayName" to user.displayName.ifBlank { "Player" },
                "ign" to user.ign,
                "badges" to cleanBadges,
                "totalMatches" to user.totalMatches,
                "totalKills" to user.totalKills,
                "totalWins" to user.totalWins,
                "totalEarnings" to user.totalEarnings,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        )
        if (cleanBadges.isNotEmpty()) {
            batch.set(
                userDoc(user.userId).collection("notifications").document(),
                mapOf(
                    "userId" to user.userId,
                    "title" to "নতুন ব্যাজ আনলক হয়েছে!",
                    "body" to "অ্যাডমিন আপনাকে ${cleanBadges.joinToString(", ")} ব্যাজ প্রদান করেছেন।",
                    "category" to "BADGE",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    // --- Support Chat Admin Reply ---
    suspend fun replyToSupportChat(
        userId: String,
        playerName: String,
        replyText: String
    ): Result<Unit> = runCatching {
        requireAdmin()
        val cleanText = replyText.trim().take(1000)
        require(cleanText.isNotBlank()) { "Reply cannot be empty" }
        val chatRef = db.collection("supportChats").document(userId)
        val msgRef = chatRef.collection("messages").document()
        val batch = db.batch()
        batch.set(
            chatRef,
            mapOf(
                "userId" to userId,
                "userName" to playerName.ifBlank { "Player" }.take(60),
                "lastMessage" to cleanText.take(380),
                "lastSenderRole" to "ADMIN",
                "unreadByAdmin" to false,
                "unreadByPlayer" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        )
        batch.set(
            msgRef,
            mapOf(
                "text" to cleanText,
                "senderRole" to "ADMIN",
                "senderName" to "Bangla Master Support",
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            userDoc(userId).collection("notifications").document(),
            mapOf(
                "userId" to userId,
                "title" to "সাপোর্ট থেকে নতুন রিপ্লাই!",
                "body" to cleanText.take(120),
                "category" to "SUPPORT",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    // --- Spin Config & Tutorials Config ---
    suspend fun saveSpinConfig(config: SpinConfig): Result<Unit> = runCatching {
        requireAdmin()
        val segmentsPayload = config.segments.take(12).map { seg ->
            mapOf(
                "label" to seg.label.trim().take(16).ifBlank { "৳${seg.amount}" },
                "amount" to seg.amount.coerceIn(0L, 1000L),
                "colorIndex" to seg.colorIndex.coerceIn(0L, 7L),
                "weight" to seg.weight.coerceIn(1L, 100L)
            )
        }
        db.collection("appConfig").document("spin").set(
            mapOf(
                "enabled" to config.enabled,
                "dailyLimit" to config.dailyLimit.coerceIn(1L, 5L),
                "segments" to segmentsPayload,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun saveTutorialsConfig(config: TutorialsConfig): Result<Unit> = runCatching {
        requireAdmin()
        val itemsPayload = config.items.take(20).mapIndexed { idx, item ->
            mapOf(
                "id" to item.id.ifBlank { "tut_$idx" },
                "title" to item.title.trim().take(100),
                "subtitle" to item.subtitle.trim().take(140),
                "videoUrl" to item.videoUrl.trim().take(350),
                "thumbnailUrl" to item.thumbnailUrl.trim().take(500),
                "presetKey" to item.presetKey.trim().take(30).ifBlank { "hero" }
            )
        }
        db.collection("appConfig").document("tutorials").set(
            mapOf(
                "items" to itemsPayload,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun awardWinningPrize(user: UserProfile, amount: Long, note: String): Result<Unit> = runCatching {
        requireAdmin()
        require(amount in 1L..500_000L) { "Amount must be valid" }
        val newWinning = (user.winningBalance + amount).coerceAtMost(1_000_000L)
        val newWallet = (user.depositBalance + newWinning).coerceAtMost(1_000_000L)
        val newEarnings = (user.totalEarnings + amount).coerceAtMost(10_000_000L)
        val newWins = user.totalWins + 1L

        val batch = db.batch()
        batch.update(
            userDoc(user.userId),
            mapOf(
                "winningBalance" to newWinning,
                "walletBalance" to newWallet,
                "totalEarnings" to newEarnings,
                "totalWins" to newWins,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("publicLeaderboard").document(user.userId),
            mapOf(
                "userId" to user.userId,
                "displayName" to user.displayName.ifBlank { "Player" },
                "ign" to user.ign,
                "badges" to user.badges,
                "totalMatches" to user.totalMatches,
                "totalKills" to user.totalKills,
                "totalWins" to newWins,
                "totalEarnings" to newEarnings,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        )
        batch.set(
            userDoc(user.userId).collection("transactions").document(),
            mapOf(
                "userId" to user.userId,
                "type" to "WINNING",
                "amount" to amount,
                "method" to "Match Prize",
                "verifyMode" to "AUTO",
                "status" to "COMPLETED",
                "note" to note.trim().ifBlank { "Winning Prize Credit" }.take(180),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            userDoc(user.userId).collection("notifications").document(),
            mapOf(
                "userId" to user.userId,
                "title" to "উইনিং প্রাইজ পেয়েছেন!",
                "body" to "অভিনন্দন! আপনার Winning ব্যালেন্সে ৳$amount যোগ হয়েছে।",
                "category" to "WALLET",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun approveDeposit(tx: WalletTransaction): Result<Unit> = runCatching {
        requireAdmin()
        require(tx.userId.isNotBlank() && tx.id.isNotBlank()) { "Invalid transaction" }
        val profile = userDoc(tx.userId).get().await().toObject(UserProfile::class.java)
            ?: error("User profile not found")

        val newDeposit = (profile.depositBalance + tx.amount).coerceAtMost(1_000_000L)
        val newWallet = (newDeposit + profile.winningBalance).coerceAtMost(1_000_000L)

        val batch = db.batch()
        batch.update(
            userDoc(tx.userId).collection("transactions").document(tx.id),
            mapOf(
                "status" to "COMPLETED",
                "verifyMode" to "MANUAL",
                "note" to "${tx.note} • Approved".take(180),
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
                "note" to "${tx.note} • Rejected".take(180),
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
                "note" to "${tx.note} • Paid".take(180),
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
                "note" to "${tx.note} • Refunded".take(180),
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
        batch.commit().await()
    }

    suspend fun deliverTopUpOrder(order: TopUpOrder): Result<Unit> = runCatching {
        requireAdmin()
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
                "title" to "ডায়মন্ড টপ-আপ ডেলিভার্ড!",
                "body" to "${order.packageName} (UID: ${order.playerUid}) সফলভাবে ডেলিভার করা হয়েছে।",
                "category" to "WALLET",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun rejectTopUpOrder(order: TopUpOrder, reason: String = ""): Result<Unit> = runCatching {
        requireAdmin()
        require(order.userId.isNotBlank() && order.id.isNotBlank()) { "Invalid order" }
        val shouldRefund = order.method.equals("Wallet", ignoreCase = true) ||
            order.verifyMode in setOf("WALLET_AUTO", "AUTO_SMS")
        val orderRef = userDoc(order.userId).collection("topupOrders").document(order.id)
        val userRef = userDoc(order.userId)
        val txRef = userDoc(order.userId).collection("transactions").document()
        val notifRef = userDoc(order.userId).collection("notifications").document()
        val cleanNote = reason.trim().ifBlank {
            if (shouldRefund) "টপ-আপ বাতিল ও ৳${order.price} রিফান্ড করা হয়েছে।" else "টপ-আপ অর্ডার বাতিল করা হয়েছে।"
        }.take(220)

        db.runTransaction { txn ->
            val orderSnap = txn.get(orderRef)
            val currentStatus = orderSnap.getString("status").orEmpty()
            require(currentStatus != "REJECTED" && currentStatus != "DELIVERED") {
                "এই অর্ডারটি ইতিমধ্যেই '$currentStatus' করা হয়েছে।"
            }
            txn.update(
                orderRef,
                mapOf(
                    "status" to "REJECTED",
                    "aiNote" to cleanNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (shouldRefund && order.price > 0L) {
                val userSnap = txn.get(userRef)
                val curDeposit = userSnap.getLong("depositBalance") ?: 0L
                val curWinning = userSnap.getLong("winningBalance") ?: 0L
                val newDeposit = (curDeposit + order.price).coerceAtMost(1_000_000L)
                val newWallet = (newDeposit + curWinning).coerceAtMost(1_000_000L)
                txn.update(
                    userRef,
                    mapOf(
                        "depositBalance" to newDeposit,
                        "walletBalance" to newWallet,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                txn.set(
                    txRef,
                    mapOf(
                        "userId" to order.userId,
                        "type" to "BONUS",
                        "amount" to order.price,
                        "method" to "Refund",
                        "verifyMode" to "MANUAL",
                        "status" to "COMPLETED",
                        "note" to "Top-Up Refund: ${order.packageName} (${order.playerUid})".take(180),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            txn.set(
                notifRef,
                mapOf(
                    "userId" to order.userId,
                    "title" to "টপ-আপ অর্ডার বাতিল",
                    "body" to cleanNote.take(280),
                    "category" to "WALLET",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()
    }

    suspend fun approveVideoPromo(promo: VideoPromoSubmission, rewardAmount: Long): Result<Unit> = runCatching {
        requireAdmin()
        val profile = userDoc(promo.userId).get().await().toObject(UserProfile::class.java)
            ?: error("User profile not found")
        val newWinning = (profile.winningBalance + rewardAmount).coerceAtMost(1_000_000L)
        val newWallet = (profile.depositBalance + newWinning).coerceAtMost(1_000_000L)
        val batch = db.batch()
        batch.update(
            userDoc(promo.userId).collection("videoPromos").document(promo.id),
            mapOf("status" to "APPROVED", "rewardAmount" to rewardAmount, "updatedAt" to FieldValue.serverTimestamp())
        )
        if (rewardAmount > 0L) {
            batch.update(
                userDoc(promo.userId),
                mapOf(
                    "winningBalance" to newWinning,
                    "walletBalance" to newWallet,
                    "totalEarnings" to (profile.totalEarnings + rewardAmount),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    suspend fun rejectVideoPromo(promo: VideoPromoSubmission): Result<Unit> = runCatching {
        requireAdmin()
        userDoc(promo.userId).collection("videoPromos").document(promo.id)
            .update(mapOf("status" to "REJECTED", "rewardAmount" to 0L, "updatedAt" to FieldValue.serverTimestamp())).await()
    }

    suspend fun updateMatchRoom(
        reg: MatchRegistration,
        roomId: String,
        roomPassword: String,
        status: String
    ): Result<Unit> = runCatching {
        requireAdmin()
        val docId = reg.id.ifBlank { reg.tournamentId }
        val batch = db.batch()
        batch.update(
            userDoc(reg.userId).collection("registrations").document(docId),
            mapOf(
                "roomId" to roomId.trim().take(40),
                "roomPassword" to roomPassword.trim().take(40),
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            userDoc(reg.userId).collection("notifications").document(),
            mapOf(
                "userId" to reg.userId,
                "title" to "Room ID আপডেট হয়েছে!",
                "body" to "${reg.tournamentTitle} • ID: ${roomId.trim()} • Pass: ${roomPassword.trim()}",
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
                    "verifyMode" to "MANUAL",
                    "status" to "COMPLETED",
                    "note" to note.trim().ifBlank { "Admin balance adjustment" }.take(160),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    suspend fun adjustUserWalletBucket(
        user: UserProfile,
        bucket: String,
        isAdd: Boolean,
        amount: Long,
        note: String
    ): Result<Unit> = runCatching {
        requireAdmin()
        val uid = user.userId.ifBlank { user.id }
        require(uid.isNotBlank()) { "Invalid user ID" }
        require(amount in 1L..500_000L) { "সঠিক টাকার পরিমাণ লিখুন (৳1 - ৳500,000)।" }
        val isDepositBucket = !bucket.equals("WINNING", ignoreCase = true)
        val userRef = userDoc(uid)
        val txRef = userRef.collection("transactions").document()
        val notifRef = userRef.collection("notifications").document()
        val bucketLabel = if (isDepositBucket) "Deposit" else "Winning"
        val actionLabel = if (isAdd) "যোগ (Add)" else "কাটা (Cut)"

        db.runTransaction { txn ->
            val snap = txn.get(userRef)
            val curDeposit = snap.getLong("depositBalance") ?: 0L
            val curWinning = snap.getLong("winningBalance") ?: 0L
            val delta = if (isAdd) amount else -amount
            val newDeposit = if (isDepositBucket) {
                (curDeposit + delta).coerceIn(0L, 1_000_000L)
            } else curDeposit
            val newWinning = if (!isDepositBucket) {
                (curWinning + delta).coerceIn(0L, 1_000_000L)
            } else curWinning
            val newWallet = (newDeposit + newWinning).coerceIn(0L, 1_000_000L)
            val actualDelta = (newDeposit - curDeposit) + (newWinning - curWinning)

            txn.update(
                userRef,
                mapOf(
                    "depositBalance" to newDeposit,
                    "winningBalance" to newWinning,
                    "walletBalance" to newWallet,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            txn.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to when {
                        actualDelta >= 0L && !isDepositBucket -> "WINNING"
                        actualDelta >= 0L -> "BONUS"
                        else -> "ENTRY_FEE"
                    },
                    "amount" to kotlin.math.abs(actualDelta),
                    "method" to "Admin $bucketLabel",
                    "verifyMode" to "MANUAL",
                    "status" to "COMPLETED",
                    "note" to note.trim().ifBlank { "Admin $bucketLabel $actionLabel" }.take(180),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            txn.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to if (actualDelta >= 0L) "ব্যালেন্স যোগ হয়েছে!" else "ব্যালেন্স সমন্বয় করা হয়েছে",
                    "body" to "অ্যাডমিন আপনার $bucketLabel ব্যালেন্সে ৳${kotlin.math.abs(actualDelta)} $actionLabel করেছেন। নতুন মোট ব্যালেন্স: ৳$newWallet",
                    "category" to "WALLET",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()
    }

    suspend fun updatePlayerAccountStatus(
        user: UserProfile,
        newStatus: String,
        reason: String
    ): Result<Unit> = runCatching {
        requireAdmin()
        val uid = user.userId.ifBlank { user.id }
        require(uid.isNotBlank()) { "Invalid user ID" }
        require(!AdminConfig.isOwnerEmail(user.email)) {
            "মেইন ওনার অ্যাকাউন্ট সাসপেন্ড বা ব্যান করা যাবে না।"
        }
        val safeStatus = newStatus.uppercase().let {
            if (it in setOf("ACTIVE", "SUSPENDED", "BANNED")) it else "ACTIVE"
        }
        val cleanReason = reason.trim().take(200)
        val batch = db.batch()
        batch.update(
            userDoc(uid),
            mapOf(
                "accountStatus" to safeStatus,
                "statusReason" to if (safeStatus == "ACTIVE") "" else cleanReason,
                "suspendedUntil" to 0L,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        val notifBody = when (safeStatus) {
            "BANNED" -> "আপনার অ্যাকাউন্ট স্থায়ীভাবে ব্যান করা হয়েছে। কারণ: ${cleanReason.ifBlank { "নিয়ম ভঙ্গ" }}"
            "SUSPENDED" -> "আপনার অ্যাকাউন্ট সাময়িকভাবে সাসপেন্ড করা হয়েছে। কারণ: ${cleanReason.ifBlank { "যাচাইকরণ/নিয়ম ভঙ্গ" }}"
            else -> "আপনার অ্যাকাউন্ট পুনরায় সক্রিয় (Active) করা হয়েছে!"
        }
        batch.set(
            userDoc(uid).collection("notifications").document(),
            mapOf(
                "userId" to uid,
                "title" to "অ্যাকাউন্ট স্ট্যাটাস আপডেট",
                "body" to notifBody.take(280),
                "category" to "SUPPORT",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun saveAppSettings(settings: AppSettings): Result<Unit> = runCatching {
        requireAdmin()
        val cleanBkash = settings.bkashNumber.trim().take(25)
        val cleanSend = settings.sendMoneyNumber.trim().ifBlank { cleanBkash }.ifBlank { TournamentCatalog.SAMPLE_SEND_MONEY_NUMBER }.take(25)
        val payload = mapOf(
            "sendMoneyNumber" to cleanSend,
            "bkashNumber" to cleanBkash.ifBlank { cleanSend },
            "nagadNumber" to settings.nagadNumber.trim().ifBlank { cleanSend }.take(25),
            "rocketNumber" to settings.rocketNumber.trim().ifBlank { cleanSend }.take(25),
            "upayNumber" to settings.upayNumber.trim().ifBlank { cleanSend }.take(25),
            "bkashEnabled" to settings.bkashEnabled,
            "nagadEnabled" to settings.nagadEnabled,
            "rocketEnabled" to settings.rocketEnabled,
            "upayEnabled" to settings.upayEnabled,
            "marqueeText" to settings.marqueeText.trim().ifBlank { "Welcome to Bangla Master!" }.take(300),
            "winnersTickerText" to settings.winnersTickerText.trim().take(400),
            "popupTitle" to settings.popupTitle.trim().ifBlank { "Bangla Master Notice" }.take(80),
            "popupBody" to settings.popupBody.trim().ifBlank { "Stay tuned for daily Free Fire tournaments." }.take(600),
            "popupEnabled" to settings.popupEnabled,
            "minWithdraw" to settings.minWithdraw.coerceIn(10L, 10000L),
            "autoDepositEnabled" to settings.autoDepositEnabled,
            "gatewayApiUrl" to settings.gatewayApiUrl.trim().take(300),
            "referralBonus" to settings.referralBonus.coerceIn(0L, 500L),
            "welcomeBonusEnabled" to settings.welcomeBonusEnabled,
            "welcomeBonusAmount" to settings.welcomeBonusAmount.coerceIn(0L, 5000L),
            "topBannerUrl" to settings.topBannerUrl.trim().take(250_000),
            "topBannerLink" to settings.topBannerLink.trim().take(300),
            "xpPerLevel" to settings.xpPerLevel.coerceIn(50L, 10_000L),
            "levelUpRewardBdt" to settings.levelUpRewardBdt.coerceIn(0L, 5_000L),
            "matchAutoDeleteMinutes" to settings.matchAutoDeleteMinutes.coerceIn(1L, 120L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("appConfig").document("settings").set(payload).await()
    }

    // --- Admin Top-Up Package CRUD ---
    fun observeAllTopUpPackages(): Flow<List<TopUpPackageDoc>> = flow {
        emitAll(
            db.collection("topUpPackages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TopUpPackageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<TopUpPackageDoc> { it.sortOrder }.thenBy { it.priceBdt })
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun saveTopUpPackage(pkg: TopUpPackageDoc): Result<Unit> = runCatching {
        requireAdmin()
        val diamonds = pkg.diamonds.trim().take(50)
        require(diamonds.isNotBlank()) { "ডায়মন্ড পরিমাণ লিখুন (যেমন: 115 Diamond)।" }
        require(pkg.priceBdt in 1L..100_000L) { "সঠিক মূল্য লিখুন (৳1–৳100,000)।" }
        val cleanId = pkg.id.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(50)
            .ifBlank { "pkg_${System.currentTimeMillis()}" }
        val displayName = pkg.name.trim().ifBlank { diamonds }.take(60)
        val payload = mapOf(
            "name" to displayName,
            "diamonds" to diamonds,
            "bonusLabel" to pkg.bonusLabel.trim().ifBlank { "Direct UID" }.take(50),
            "priceBdt" to pkg.priceBdt,
            "badge" to pkg.badge.trim().take(24),
            "active" to pkg.active,
            "sortOrder" to pkg.sortOrder.coerceIn(0, 1000),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("topUpPackages").document(cleanId).set(payload).await()
    }

    suspend fun deleteTopUpPackage(id: String): Result<Unit> = runCatching {
        requireAdmin()
        require(id.isNotBlank()) { "প্যাকেজ ID পাওয়া যায়নি।" }
        db.collection("topUpPackages").document(id.trim()).delete().await()
    }

    // --- Owner-only Admin Mode (delegate / revoke Admin Panel access) ---
    fun observeAdminRoles(): Flow<List<AdminRoleDoc>> = flow {
        emitAll(
            db.collection("adminRoles")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminRoleDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.active }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun grantAdminRole(email: String, displayName: String): Result<Unit> = runCatching {
        requireOwner()
        val norm = AdminConfig.normalizeEmail(email)
        require(norm.contains("@") && norm.contains(".")) { "সঠিক Gmail/Email লিখুন।" }
        require(!AdminConfig.isOwnerEmail(norm)) { "আপনি ইতিমধ্যেই মেইন ওনার!" }
        val ownerEmail = AdminConfig.normalizeEmail(auth.currentUser?.email)
        db.collection("adminRoles").document(norm).set(
            mapOf(
                "email" to norm,
                "displayName" to displayName.trim().ifBlank { norm.substringBefore("@") }.take(60),
                "active" to true,
                "grantedBy" to ownerEmail,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun revokeAdminRole(email: String): Result<Unit> = runCatching {
        requireOwner()
        val norm = AdminConfig.normalizeEmail(email)
        require(!AdminConfig.isOwnerEmail(norm)) { "মেইন ওনারকে রিমুভ করা যাবে না।" }
        db.collection("adminRoles").document(norm).delete().await()
    }

    // --- Payment SMS Inbox (exact TrxID auto-verification pool) ---
    fun observePaymentSmsInbox(): Flow<List<PaymentSmsRecord>> = flow {
        emitAll(
            db.collection("paymentSmsInbox")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100L)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentSmsRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun uploadPaymentSmsRaw(rawSms: String): Result<ParsedPaymentSms> = runCatching {
        requireAdmin()
        val parsed = PaymentSmsParser.parse(rawSms)
            ?: throw IllegalArgumentException("মেসেজ থেকে bKash/Nagad/Rocket TrxID বা টাকা পাওয়া যায়নি।")
        uploadParsedPaymentSms(parsed).getOrThrow()
        parsed
    }

    suspend fun uploadParsedPaymentSms(parsed: ParsedPaymentSms): Result<Unit> = runCatching {
        requireAdmin()
        val adminEmail = AdminConfig.normalizeEmail(auth.currentUser?.email)
        val safeTrx = parsed.trxId.trim().uppercase()
        require(safeTrx.length in 6..20 && Regex("^[A-Z0-9_-]+$").matches(safeTrx)) { "সঠিক TrxID দিন।" }
        val ref = db.collection("paymentSmsInbox").document(safeTrx)
        val existing = ref.get().await()
        require(!existing.exists()) { "এই TrxID ($safeTrx) আগেই আপলোড করা হয়েছে!" }
        ref.set(
            mapOf(
                "trxId" to safeTrx,
                "method" to parsed.method,
                "amount" to parsed.amount.coerceIn(1L, 500_000L),
                "senderNumber" to parsed.senderNumber.take(25),
                "rawMessage" to parsed.rawMessage.take(400),
                "claimed" to false,
                "claimedByUid" to "",
                "uploadedByEmail" to adminEmail,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deletePaymentSms(trxId: String): Result<Unit> = runCatching {
        requireAdmin()
        db.collection("paymentSmsInbox").document(trxId).delete().await()
    }
}
