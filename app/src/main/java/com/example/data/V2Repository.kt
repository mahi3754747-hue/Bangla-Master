package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Modular v2.0 repository handling:
 * - Unique usernames & account backup recovery credentials
 * - Editable App Rules & Match Rules (with TTS)
 * - XP / Level / Separate XP & Prize Missions
 * - Custom Admin Spins, Mystery Gift Boxes & Free Match Tickets
 * - Admin Notification Sender (targeted or broadcast), Post-Match Scoring, Auto-Cleanup & Timed Suspend
 * - Live public roster & Support multimedia messages
 */
class V2Repository(private val db: FirebaseFirestore) {

    private val auth = Firebase.auth
    private fun requireUid(): String = auth.currentUser?.uid ?: throw IllegalStateException("Please sign in first.")
    private fun userDoc(uid: String) = db.collection("users").document(uid)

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

    // --- Presence Heartbeat (Live Active Users KPI) ---
    suspend fun updatePresenceHeartbeat(uid: String) {
        if (uid.isBlank()) return
        runCatching {
            userDoc(uid).update(
                mapOf(
                    "lastActiveAtMillis" to System.currentTimeMillis(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    // --- Unique Username & Account Backup Recovery Credentials ---
    suspend fun isUsernameAvailable(rawUsername: String): Boolean {
        val clean = normalizeUsername(rawUsername)
        if (clean.length !in 3..24) return false
        val snap = db.collection("usernames").document(clean).get().await()
        if (!snap.exists()) return true
        val ownerUid = snap.getString("userId").orEmpty()
        return ownerUid == auth.currentUser?.uid
    }

    private fun normalizeUsername(raw: String): String =
        raw.trim().lowercase(Locale.US).replace(Regex("[^a-z0-9._]"), "")

    suspend fun saveBackupCredentials(
        username: String,
        password: String,
        confirmPassword: String,
        phone: String,
        recoveryEmail: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val cleanUser = normalizeUsername(username)
        require(cleanUser.length in 3..24) { "ইউজারনেম ৩–২৪ অক্ষরের (ইংরেজি/সংখ্যা) হতে হবে।" }
        require(password.length >= 6) { "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।" }
        require(password == confirmPassword) { "পাসওয়ার্ড ও কনফার্ম পাসওয়ার্ড মেলেনি!" }
        val cleanPhone = phone.trim().filter { it.isDigit() || it == '+' }
        require(cleanPhone.length in 10..15) { "সঠিক ফোন নাম্বার লিখুন।" }
        val cleanEmail = recoveryEmail.trim().lowercase(Locale.US)
        require(cleanEmail.contains("@") && cleanEmail.contains(".")) { "সঠিক রিকভারি ইমেইল লিখুন।" }

        val usernameRef = db.collection("usernames").document(cleanUser)
        val userRef = userDoc(uid)
        val lbRef = db.collection("publicLeaderboard").document(uid)
        val pwHash = PlayerProgressionUtils.hashPassword(password)

        db.runTransaction { txn ->
            val uSnap = txn.get(usernameRef)
            if (uSnap.exists() && uSnap.getString("userId") != uid) {
                throw IllegalStateException("এই ইউজারনেম '@$cleanUser' আগেই ব্যবহার করা হয়েছে! অন্যটি দিন।")
            }
            val profileSnap = txn.get(userRef)
            val displayName = profileSnap.getString("displayName").orEmpty().ifBlank { cleanUser }
            txn.set(
                usernameRef,
                mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            txn.update(
                userRef,
                mapOf(
                    "username" to cleanUser,
                    "mobileNumber" to cleanPhone,
                    "recoveryEmail" to cleanEmail,
                    "backupPasswordHash" to pwHash,
                    "backupSetupDone" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            txn.set(
                lbRef,
                mapOf(
                    "userId" to uid,
                    "username" to cleanUser,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
        }.await()

        // Fire optional Firebase verification email link if user has Email auth linked
        runCatching { auth.currentUser?.sendEmailVerification() }
    }

    // --- Editable App, Match, Room, Fair Play & Withdraw Rules ---
    fun observeRulesConfig(): Flow<RulesConfig> = flow {
        emitAll(
            db.collection("appConfig").document("rules")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) RulesConfig()
                    else snap.toObject(RulesConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.let {
                            it.copy(
                                appRules = it.appRules.ifEmpty { RulesConfig.defaultAppRules() },
                                matchRules = it.matchRules.ifEmpty { RulesConfig.defaultMatchRules() },
                                roomRules = it.roomRules.ifEmpty { RulesConfig.defaultRoomRules() },
                                fairPlayRules = it.fairPlayRules.ifEmpty { RulesConfig.defaultFairPlayRules() },
                                withdrawRules = it.withdrawRules.ifEmpty { RulesConfig.defaultWithdrawRules() },
                                rulesVersion = it.rulesVersion.coerceAtLeast(1L)
                            )
                        } ?: RulesConfig()
                }
                .catch { emit(RulesConfig()) }
        )
    }

    private fun sanitizeRules(list: List<AppRuleItem>): List<Map<String, String>> =
        list.filter { it.title.isNotBlank() || it.body.isNotBlank() }
            .take(30)
            .map { mapOf("title" to it.title.trim().take(80), "body" to it.body.trim().take(500)) }

    suspend fun saveRulesConfig(config: RulesConfig): Result<Unit> = runCatching {
        requireAdmin()
        val rulesRef = db.collection("appConfig").document("rules")
        val existingVersion = runCatching { rulesRef.get().await().getLong("rulesVersion") ?: 0L }.getOrDefault(0L)
        val nextVersion = maxOf(existingVersion, config.rulesVersion.coerceAtLeast(1L)) + 1L
        rulesRef.set(
            mapOf(
                "appRules" to sanitizeRules(config.appRules),
                "matchRules" to sanitizeRules(config.matchRules),
                "roomRules" to sanitizeRules(config.roomRules),
                "fairPlayRules" to sanitizeRules(config.fairPlayRules),
                "withdrawRules" to sanitizeRules(config.withdrawRules),
                "rulesVersion" to nextVersion,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- Notification Delete / Mark All Read ---
    suspend fun deleteNotification(notificationId: String): Result<Unit> = runCatching {
        val uid = requireUid()
        userDoc(uid).collection("notifications").document(notificationId).delete().await()
    }

    // --- Extended Profile Edit (Avatar, Banner, Bio, Status, Title) ---
    suspend fun updateExtendedProfile(
        displayName: String,
        ign: String,
        ffUid: String,
        mobileNumber: String,
        teamName: String,
        bio: String,
        profileStatus: String,
        photoUrl: String,
        bannerUrl: String,
        equippedTitle: String
    ): Result<Unit> = runCatching {
        val uid = requireUid()
        val updates = mapOf(
            "displayName" to displayName.trim().take(60),
            "ign" to ign.trim().take(40),
            "ffUid" to ffUid.trim().take(30),
            "mobileNumber" to mobileNumber.trim().take(25),
            "teamName" to teamName.trim().take(40),
            "bio" to bio.trim().take(220),
            "profileStatus" to profileStatus.trim().take(40).ifBlank { "Online" },
            "photoUrl" to photoUrl.trim().take(250_000),
            "bannerUrl" to bannerUrl.trim().take(250_000),
            "equippedTitle" to equippedTitle.trim().take(40),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val batch = db.batch()
        batch.update(userDoc(uid), updates)
        batch.set(
            db.collection("publicLeaderboard").document(uid),
            mapOf(
                "userId" to uid,
                "displayName" to displayName.trim().take(60).ifBlank { "Player" },
                "ign" to ign.trim().take(40),
                "photoUrl" to photoUrl.trim().take(250_000),
                "bannerUrl" to bannerUrl.trim().take(250_000),
                "bio" to bio.trim().take(220),
                "profileStatus" to profileStatus.trim().take(40).ifBlank { "Online" },
                "equippedTitle" to equippedTitle.trim().take(40),
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        )
        batch.commit().await()
    }

    // --- Missions (XP Missions vs Prize Missions) ---
    fun observeMissions(): Flow<List<MissionDoc>> = flow {
        emitAll(
            db.collection("missions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MissionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.active }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeMyMissionClaims(uid: String): Flow<List<MissionClaimDoc>> = flow {
        emitAll(
            userDoc(uid).collection("missionClaims")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MissionClaimDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun saveMission(mission: MissionDoc): Result<Unit> = runCatching {
        requireAdmin()
        val id = mission.id.trim().ifBlank { "msn_${System.currentTimeMillis()}" }.take(60)
        db.collection("missions").document(id).set(
            mapOf(
                "title" to mission.title.trim().take(80),
                "description" to mission.description.trim().take(240),
                "missionType" to if (mission.missionType == "PRIZE") "PRIZE" else "XP",
                "rewardXp" to mission.rewardXp.coerceIn(0L, 10_000L),
                "rewardBdt" to mission.rewardBdt.coerceIn(0L, 50_000L),
                "rewardTitleId" to mission.rewardTitleId.trim().take(40),
                "targetMatches" to mission.targetMatches.coerceIn(0L, 500L),
                "targetKills" to mission.targetKills.coerceIn(0L, 5_000L),
                "targetLevel" to mission.targetLevel.coerceIn(0L, 10_000L),
                "targetXp" to mission.targetXp.coerceIn(0L, 10_000_000L),
                "active" to mission.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteMission(missionId: String): Result<Unit> = runCatching {
        requireAdmin()
        db.collection("missions").document(missionId).delete().await()
    }

    suspend fun claimMission(mission: MissionDoc, profile: UserProfile, settings: AppSettings): Result<String> = runCatching {
        val uid = requireUid()
        val claimRef = userDoc(uid).collection("missionClaims").document(mission.id)
        val userRef = userDoc(uid)
        val lbRef = db.collection("publicLeaderboard").document(uid)

        db.runTransaction { txn ->
            if (txn.get(claimRef).exists()) {
                throw IllegalStateException("এই মিশনের রিওয়ার্ড আগেই ক্লেইম করা হয়েছে!")
            }
            val uSnap = txn.get(userRef)
            val liveMatches = uSnap.getLong("totalMatches") ?: profile.totalMatches
            val liveKills = uSnap.getLong("totalKills") ?: profile.totalKills
            val oldXp = uSnap.getLong("xp") ?: profile.xp
            val storedLevel = uSnap.getLong("level") ?: profile.level
            val evaluation = PlayerProgressionUtils.evaluateMission(
                mission = mission,
                totalMatches = liveMatches,
                totalKills = liveKills,
                storedLevel = storedLevel,
                xp = oldXp,
                xpPerLevel = settings.xpPerLevel
            )
            if (!evaluation.eligible) {
                throw IllegalStateException("মিশন এখনো সম্পূর্ণ হয়নি! (${evaluation.summaryBn})")
            }

            val oldLevel = evaluation.curLevel.toInt()
            val newXp = oldXp + mission.rewardXp
            val newLevel = maxOf(oldLevel, PlayerProgressionUtils.computeLevel(newXp, settings.xpPerLevel))
            val levelUpBonus = if (newLevel > oldLevel) (newLevel - oldLevel) * settings.levelUpRewardBdt else 0L

            val curWinning = uSnap.getLong("winningBalance") ?: 0L
            val curDeposit = uSnap.getLong("depositBalance") ?: 0L
            val totalBdt = mission.rewardBdt + levelUpBonus
            val newWinning = curWinning + totalBdt

            val existingTitles = (uSnap.get("earnedTitles") as? List<*>)
                ?.mapNotNull { it as? String }?.toMutableSet() ?: mutableSetOf()
            if (mission.rewardTitleId.isNotBlank()) existingTitles.add(mission.rewardTitleId)

            txn.set(
                claimRef,
                mapOf(
                    "userId" to uid,
                    "missionId" to mission.id,
                    "missionType" to mission.missionType,
                    "rewardXp" to mission.rewardXp,
                    "rewardBdt" to totalBdt,
                    "claimedAt" to FieldValue.serverTimestamp()
                )
            )
            txn.update(
                userRef,
                mapOf(
                    "xp" to newXp,
                    "level" to newLevel.toLong(),
                    "winningBalance" to newWinning,
                    "walletBalance" to (curDeposit + newWinning),
                    "totalEarnings" to ((uSnap.getLong("totalEarnings") ?: 0L) + totalBdt),
                    "earnedTitles" to existingTitles.toList(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            txn.set(
                lbRef,
                mapOf(
                    "userId" to uid,
                    "level" to newLevel.toLong(),
                    "earnedTitles" to existingTitles.toList(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
        }.await()
        "অভিনন্দন! +${mission.rewardXp} XP" + if (mission.rewardBdt > 0L) " ও ৳${mission.rewardBdt} বোনাস পেয়েছেন!" else " পেয়েছেন!"
    }

    // --- Custom Spins, Gift Boxes & Free Match Tickets ---
    fun observeCustomSpins(): Flow<List<CustomSpinGrantDoc>> = flow {
        emitAll(
            db.collection("customSpins")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomSpinGrantDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.active }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeMyGiftBoxes(uid: String): Flow<List<GiftBoxDoc>> = flow {
        emitAll(
            userDoc(uid).collection("giftBoxes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GiftBoxDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.opened }
                }
                .catch { emit(emptyList()) }
        )
    }

    fun observeMyTickets(uid: String): Flow<List<FreeMatchTicketDoc>> = flow {
        emitAll(
            userDoc(uid).collection("freeTickets")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FreeMatchTicketDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.used }
                }
                .catch { emit(emptyList()) }
        )
    }

    suspend fun grantGiftBox(
        targetUserId: String,
        title: String,
        rewardType: String,
        amountBdt: Long,
        matchId: String = "",
        matchTitle: String = "",
        titleId: String = ""
    ): Result<Unit> = runCatching {
        requireAdmin()
        val batch = db.batch()
        batch.set(
            userDoc(targetUserId).collection("giftBoxes").document(),
            mapOf(
                "userId" to targetUserId,
                "title" to title.trim().take(60).ifBlank { "Mystery Gift Box" },
                "rewardType" to rewardType,
                "amountBdt" to amountBdt.coerceIn(0L, 50_000L),
                "ticketMatchId" to matchId.trim(),
                "ticketMatchTitle" to matchTitle.trim(),
                "titleId" to titleId.trim(),
                "opened" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            userDoc(targetUserId).collection("notifications").document(),
            mapOf(
                "userId" to targetUserId,
                "title" to "আপনার জন্য গিফট বক্স!",
                "body" to "$title এসেছে! প্রোফাইলের Gift অপশন থেকে এখনই খুলে দেখুন।",
                "category" to "GIFT",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun openGiftBox(box: GiftBoxDoc, settings: AppSettings = AppSettings()): Result<String> = runCatching {
        val uid = requireUid()
        val boxRef = userDoc(uid).collection("giftBoxes").document(box.id)
        val userRef = userDoc(uid)
        val lbRef = db.collection("publicLeaderboard").document(uid)
        val ticketRef = userDoc(uid).collection("freeTickets").document()

        var summary = ""
        db.runTransaction { txn ->
            val snap = txn.get(boxRef)
            if (snap.getBoolean("opened") == true) {
                throw IllegalStateException("এই গিফট বক্স আগেই খোলা হয়েছে!")
            }
            val uSnap = txn.get(userRef)
            val realType = snap.getString("rewardType").orEmpty().ifBlank { box.rewardType }
            val realAmount = (snap.getLong("amountBdt") ?: box.amountBdt).coerceAtLeast(0L)
            val realMatchId = snap.getString("ticketMatchId").orEmpty().ifBlank { box.ticketMatchId }
            val realMatchTitle = snap.getString("ticketMatchTitle").orEmpty().ifBlank { box.ticketMatchTitle }
            val realTitleId = snap.getString("titleId").orEmpty().ifBlank { box.titleId }

            txn.update(boxRef, mapOf("opened" to true))
            when (realType.uppercase()) {
                "FREE_TICKET" -> {
                    txn.set(
                        ticketRef,
                        mapOf(
                            "userId" to uid,
                            "matchId" to realMatchId,
                            "matchTitle" to realMatchTitle.ifBlank { "Special Match" },
                            "used" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    summary = "ফ্রি ম্যাচ টিকেট পেয়েছেন: ${realMatchTitle.ifBlank { "Special Match" }}\nএই ম্যাচে জয়েন করলে এন্ট্রি ফি ৳0!"
                }
                "TITLE" -> {
                    val existingTitles = (uSnap.get("earnedTitles") as? List<*>)
                        ?.mapNotNull { it as? String }?.toMutableSet() ?: mutableSetOf()
                    if (realTitleId.isNotBlank()) existingTitles.add(realTitleId)
                    val equipped = uSnap.getString("equippedTitle").orEmpty().ifBlank { realTitleId }
                    txn.update(
                        userRef,
                        mapOf(
                            "earnedTitles" to existingTitles.toList(),
                            "equippedTitle" to equipped,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    txn.set(
                        lbRef,
                        mapOf(
                            "userId" to uid,
                            "earnedTitles" to existingTitles.toList(),
                            "equippedTitle" to equipped,
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                    summary = "স্পেশাল টাইটেল আনলক হয়েছে: ${PlayerTitle.fromId(realTitleId)?.label ?: realTitleId}"
                }
                "XP" -> {
                    val oldXp = uSnap.getLong("xp") ?: 0L
                    val oldLevel = PlayerProgressionUtils.computeLevel(oldXp, settings.xpPerLevel)
                    val newXp = oldXp + realAmount
                    val newLevel = PlayerProgressionUtils.computeLevel(newXp, settings.xpPerLevel)
                    val levelUpBonus = if (newLevel > oldLevel) (newLevel - oldLevel) * settings.levelUpRewardBdt else 0L
                    val curDep = uSnap.getLong("depositBalance") ?: 0L
                    val curWin = uSnap.getLong("winningBalance") ?: 0L
                    val newWin = curWin + levelUpBonus
                    txn.update(
                        userRef,
                        mapOf(
                            "xp" to newXp,
                            "level" to newLevel.toLong(),
                            "winningBalance" to newWin,
                            "walletBalance" to (curDep + newWin),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    txn.set(
                        lbRef,
                        mapOf(
                            "userId" to uid,
                            "level" to newLevel.toLong(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                    summary = if (levelUpBonus > 0L) {
                        "অভিনন্দন! +$realAmount XP পেয়েছেন এবং Level $newLevel-এ উঠেছেন (+৳$levelUpBonus বোনাস)!"
                    } else {
                        "অভিনন্দন! গিফট বক্স থেকে +$realAmount XP পেয়েছেন!"
                    }
                }
                else -> {
                    val curDep = uSnap.getLong("depositBalance") ?: 0L
                    val curWin = uSnap.getLong("winningBalance") ?: 0L
                    txn.update(
                        userRef,
                        mapOf(
                            "depositBalance" to (curDep + realAmount),
                            "walletBalance" to (curDep + realAmount + curWin),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    summary = "অভিনন্দন! গিফট বক্স থেকে ৳$realAmount বোনাস পেয়েছেন!"
                }
            }
        }.await()
        summary
    }

    suspend fun markFreeTicketUsed(ticketId: String): Result<Unit> = runCatching {
        val uid = requireUid()
        userDoc(uid).collection("freeTickets").document(ticketId)
            .update(mapOf("used" to true)).await()
    }

    suspend fun createCustomSpinGrant(
        title: String,
        targetUserId: String,
        segments: List<SpinSegment>
    ): Result<Unit> = runCatching {
        requireAdmin()
        val payloadSegs = segments.take(12).map { s ->
            mapOf(
                "label" to s.label.trim().take(20),
                "amount" to s.amount.coerceIn(0L, 10_000L),
                "colorIndex" to s.colorIndex.coerceIn(0L, 7L),
                "weight" to s.weight.coerceIn(1L, 100L),
                "rewardType" to s.rewardType.ifBlank { "CASH" },
                "targetMatchId" to s.targetMatchId,
                "targetMatchTitle" to s.targetMatchTitle
            )
        }
        db.collection("customSpins").document().set(
            mapOf(
                "title" to title.trim().take(60).ifBlank { "Special Bonus Spin" },
                "targetUserId" to targetUserId.trim().ifBlank { "ALL" },
                "segments" to payloadSegs,
                "active" to true,
                "claimedBy" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- Admin Notification Sender (Specific User OR All Users) ---
    suspend fun sendAdminNotification(
        targetUsers: List<UserProfile>,
        title: String,
        body: String,
        category: String = "PROMO"
    ): Result<Int> = runCatching {
        requireAdmin()
        require(title.isNotBlank() && body.isNotBlank()) { "শিরোনাম ও মেসেজ লিখুন।" }
        val targets = targetUsers.filter { (it.userId.ifBlank { it.id }).isNotBlank() }
        targets.chunked(400).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { u ->
                val uid = u.userId.ifBlank { u.id }
                batch.set(
                    userDoc(uid).collection("notifications").document(),
                    mapOf(
                        "userId" to uid,
                        "title" to title.trim().take(100),
                        "body" to body.trim().take(300),
                        "category" to category,
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
        }
        targets.size
    }

    // --- Admin Post-Match Scoring (Kills, Position, Prize, XP & Live Leaderboard Re-rank) ---
    suspend fun scoreMatchRegistration(
        reg: MatchRegistration,
        kills: Long,
        position: Long,
        prizeBdt: Long,
        xpGain: Long,
        settings: AppSettings
    ): Result<Unit> = runCatching {
        requireAdmin()
        val uid = reg.userId
        val regDocId = reg.id.ifBlank { reg.tournamentId }
        val userRef = userDoc(uid)
        val regRef = userRef.collection("registrations").document(regDocId)
        val lbRef = db.collection("publicLeaderboard").document(uid)
        val txRef = userRef.collection("transactions").document()
        val notifRef = userRef.collection("notifications").document()

        db.runTransaction { txn ->
            val uSnap = txn.get(userRef)
            val oldKills = uSnap.getLong("totalKills") ?: 0L
            val oldWins = uSnap.getLong("totalWins") ?: 0L
            val oldMatches = uSnap.getLong("totalMatches") ?: 0L
            val oldEarnings = uSnap.getLong("totalEarnings") ?: 0L
            val oldDeposit = uSnap.getLong("depositBalance") ?: 0L
            val oldWinning = uSnap.getLong("winningBalance") ?: 0L
            val oldXp = uSnap.getLong("xp") ?: 0L
            val isBooyah = position == 1L

            val newKills = oldKills + kills.coerceAtLeast(0L)
            val newWins = oldWins + if (isBooyah) 1L else 0L
            val newMatches = oldMatches + 1L
            val newEarnings = oldEarnings + prizeBdt.coerceAtLeast(0L)
            val newWinning = oldWinning + prizeBdt.coerceAtLeast(0L)
            val newXp = oldXp + xpGain.coerceAtLeast(0L)
            val newLevel = PlayerProgressionUtils.computeLevel(newXp, settings.xpPerLevel)
            val newRating = PlayerProgressionUtils.computeRating(newKills, newWins, newEarnings, newMatches)
            val seasonMonth = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
            val oldSeasonPts = uSnap.getLong("seasonPoints") ?: 0L
            val addPts = kills * 10L + if (isBooyah) 100L else (50L / position.coerceAtLeast(1L))

            txn.update(
                regRef,
                mapOf(
                    "killsAwarded" to kills.coerceAtLeast(0L),
                    "positionAwarded" to position.coerceAtLeast(0L),
                    "prizeAwarded" to prizeBdt.coerceAtLeast(0L),
                    "status" to "COMPLETED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            txn.update(
                userRef,
                mapOf(
                    "totalKills" to newKills,
                    "totalWins" to newWins,
                    "totalMatches" to newMatches,
                    "totalEarnings" to newEarnings,
                    "winningBalance" to newWinning,
                    "walletBalance" to (oldDeposit + newWinning),
                    "xp" to newXp,
                    "level" to newLevel.toLong(),
                    "rating" to newRating,
                    "seasonPoints" to (oldSeasonPts + addPts),
                    "seasonMonth" to seasonMonth,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            txn.set(
                lbRef,
                mapOf(
                    "userId" to uid,
                    "displayName" to uSnap.getString("displayName").orEmpty().ifBlank { "Player" },
                    "ign" to uSnap.getString("ign").orEmpty(),
                    "photoUrl" to uSnap.getString("photoUrl").orEmpty(),
                    "totalKills" to newKills,
                    "totalWins" to newWins,
                    "totalMatches" to newMatches,
                    "totalEarnings" to newEarnings,
                    "rating" to newRating,
                    "level" to newLevel.toLong(),
                    "equippedTitle" to uSnap.getString("equippedTitle").orEmpty(),
                    "badges" to (uSnap.get("badges") as? List<*> ?: emptyList<String>()),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            if (prizeBdt > 0L) {
                txn.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "WINNING",
                        "amount" to prizeBdt,
                        "method" to "Match Result",
                        "verifyMode" to "AUTO",
                        "status" to "COMPLETED",
                        "note" to "${reg.tournamentTitle} • #$position • $kills Kills".take(180),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            txn.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to "ম্যাচ রেজাল্ট ও প্রাইজ যোগ হয়েছে!",
                    "body" to "${reg.tournamentTitle}: পজিশন #$position, কিল $kills, প্রাইজ ৳$prizeBdt (+$xpGain XP)",
                    "category" to "WALLET",
                    "unread" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()
    }

    // --- Admin Timed Suspend / Ban ---
    suspend fun suspendPlayerWithDuration(
        user: UserProfile,
        newStatus: String,
        reason: String,
        durationHours: Long
    ): Result<Unit> = runCatching {
        requireAdmin()
        val uid = user.userId.ifBlank { user.id }
        require(!AdminConfig.isOwnerEmail(user.email)) { "মেইন ওনার অ্যাকাউন্ট সাসপেন্ড করা যাবে না।" }
        val untilMillis = if (newStatus == "SUSPENDED" && durationHours > 0L) {
            System.currentTimeMillis() + (durationHours * 3_600_000L)
        } else 0L
        val batch = db.batch()
        batch.update(
            userDoc(uid),
            mapOf(
                "accountStatus" to newStatus,
                "statusReason" to if (newStatus == "ACTIVE") "" else reason.trim().take(200),
                "suspendedUntil" to untilMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            userDoc(uid).collection("notifications").document(),
            mapOf(
                "userId" to uid,
                "title" to "অ্যাকাউন্ট স্ট্যাটাস আপডেট",
                "body" to when (newStatus) {
                    "SUSPENDED" -> "আপনার অ্যাকাউন্ট $durationHours ঘণ্টার জন্য সাসপেন্ড হয়েছে। কারণ: $reason"
                    "BANNED" -> "আপনার অ্যাকাউন্ট স্থায়ীভাবে ব্যান করা হয়েছে। কারণ: $reason"
                    else -> "আপনার অ্যাকাউন্ট পুনরায় Active করা হয়েছে!"
                }.take(280),
                "category" to "SUPPORT",
                "unread" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    // --- Admin Titles Grant ---
    suspend fun grantPlayerTitles(user: UserProfile, titleIds: List<String>): Result<Unit> = runCatching {
        requireAdmin()
        val clean = titleIds.distinct().take(6)
        val uid = user.userId.ifBlank { user.id }
        val equipped = if (user.equippedTitle in clean) user.equippedTitle else clean.firstOrNull().orEmpty()
        val batch = db.batch()
        batch.update(
            userDoc(uid),
            mapOf(
                "earnedTitles" to clean,
                "equippedTitle" to equipped,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            db.collection("publicLeaderboard").document(uid),
            mapOf(
                "userId" to uid,
                "earnedTitles" to clean,
                "equippedTitle" to equipped,
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        )
        batch.commit().await()
    }

    // --- Admin Auto-Cleanup Expired Matches (5 min post-start) ---
    suspend fun cleanupExpiredMatches(tournaments: List<TournamentDoc>, minutesAfterStart: Long): Result<Int> = runCatching {
        requireAdmin()
        val cutoff = System.currentTimeMillis() - (minutesAfterStart.coerceAtLeast(1L) * 60_000L)
        val expired = tournaments.filter { it.startAtMillis > 0L && it.startAtMillis <= cutoff }
        expired.forEach { t ->
            db.collection("tournaments").document(t.id).delete().await()
        }
        expired.size
    }

    // --- Public Match Player Roster ---
    fun observeMatchRoster(tournamentId: String): Flow<List<MatchRegistration>> = flow {
        emitAll(
            db.collectionGroup("registrations")
                .whereEqualTo("tournamentId", tournamentId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MatchRegistration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.slotNumber }
                }
                .catch { emit(emptyList()) }
        )
    }

    // --- Support Multimedia Message (Photo / Video / Voice) ---
    suspend fun sendSupportMediaMessage(
        chatUserId: String,
        senderName: String,
        senderRole: String,
        mediaType: String,
        mediaUrl: String,
        caption: String = "",
        durationSec: Long = 0L
    ): Result<Unit> = runCatching {
        val cleanCaption = caption.trim().ifBlank {
            when (mediaType) {
                "PHOTO" -> "📷 ছবি পাঠিয়েছেন"
                "VIDEO" -> "🎥 ভিডিও পাঠিয়েছেন"
                "VOICE" -> "🎤 ভয়েস মেসেজ (${durationSec}s)"
                else -> "মেসেজ"
            }
        }
        val chatRef = db.collection("supportChats").document(chatUserId)
        val msgRef = chatRef.collection("messages").document()
        val batch = db.batch()
        batch.set(
            chatRef,
            mapOf(
                "userId" to chatUserId,
                "userName" to senderName.ifBlank { "Player" }.take(60),
                "lastMessage" to cleanCaption.take(360),
                "lastSenderRole" to senderRole,
                "unreadByAdmin" to (senderRole == "PLAYER"),
                "unreadByPlayer" to (senderRole == "ADMIN"),
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        )
        batch.set(
            msgRef,
            mapOf(
                "text" to cleanCaption.take(1000),
                "senderRole" to senderRole,
                "senderName" to senderName.ifBlank { if (senderRole == "ADMIN") "Admin Support" else "Player" },
                "mediaType" to mediaType,
                "mediaUrl" to mediaUrl.trim(),
                "mediaDurationSec" to durationSec.coerceAtLeast(0L),
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }
}
