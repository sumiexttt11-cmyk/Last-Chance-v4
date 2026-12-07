package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.Contest
import com.example.data.model.ContestEntry
import com.example.data.model.ContestStatus
import com.example.data.model.DepositRequest
import com.example.data.model.GameMode
import com.example.data.model.JoinedContest
import com.example.data.model.LeaderboardEntry
import com.example.data.model.NotificationType
import com.example.data.model.ReferralRecord
import com.example.data.model.RequestStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.data.util.AdminConfig
import com.example.data.util.OperationType
import com.example.data.util.generateReferralCode
import com.example.data.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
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
import java.util.UUID

class LastChanceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun requireAdmin(): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("Admin must be signed in.")
        if (!AdminConfig.isDesignatedAdmin(user.email, user.isEmailVerified)) {
            throw SecurityException("Restricted to designated verified admin account.")
        }
        return user.uid
    }

    private fun <T> Flow<T>.handleSnapshotErrors(
        operationType: OperationType,
        path: String,
        scopedUid: String? = null
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && (scopedUid == null || auth.currentUser?.uid == scopedUid)) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- Real-time Observers ---

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .handleSnapshotErrors(OperationType.GET, path, uid)
        )
    }

    fun observeContests(): Flow<List<Contest>> = flow {
        requireUserId()
        val path = "contests"
        emitAll(
            db.collection("contests")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Contest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleSnapshotErrors(OperationType.LIST, path)
        )
    }

    fun observeJoinedContests(uid: String): Flow<List<JoinedContest>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "users/$uid/joined_contests"
        emitAll(
            db.collection("users").document(uid).collection("joined_contests")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(JoinedContest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.joinedAt?.seconds ?: 0L }
                }
                .handleSnapshotErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeTransactions(uid: String): Flow<List<WalletTransaction>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "users/$uid/transactions"
        emitAll(
            db.collection("users").document(uid).collection("transactions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleSnapshotErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeNotifications(uid: String): Flow<List<UserNotification>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleSnapshotErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .orderBy("totalEarnings", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleSnapshotErrors(OperationType.LIST, path)
        )
    }

    fun observeMyReferrals(uid: String): Flow<List<ReferralRecord>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "referrals"
        emitAll(
            db.collection("referrals")
                .whereEqualTo("referrerUid", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleSnapshotErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeMyDepositRequests(uid: String): Flow<List<DepositRequest>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "deposit_requests"
        emitAll(
            db.collection("deposit_requests")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DepositRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleSnapshotErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeMyWithdrawalRequests(uid: String): Flow<List<WithdrawalRequest>> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "withdrawal_requests"
        emitAll(
            db.collection("withdrawal_requests")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleSnapshotErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeAppSettings(): Flow<AppSettings> = flow {
        requireUserId()
        val path = "app_settings/payment_support"
        emitAll(
            db.collection("app_settings").document("payment_support")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: AppSettings()
                    } else AppSettings()
                }
                .handleSnapshotErrors(OperationType.GET, path)
        )
    }

    // Admin observers
    fun observeAllDepositRequests(): Flow<List<DepositRequest>> = flow {
        requireAdmin()
        val path = "deposit_requests"
        emitAll(
            db.collection("deposit_requests")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DepositRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleSnapshotErrors(OperationType.LIST, path)
        )
    }

    fun observeAllWithdrawalRequests(): Flow<List<WithdrawalRequest>> = flow {
        requireAdmin()
        val path = "withdrawal_requests"
        emitAll(
            db.collection("withdrawal_requests")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleSnapshotErrors(OperationType.LIST, path)
        )
    }

    fun observeContestEntries(contestId: String): Flow<List<ContestEntry>> = flow {
        requireAdmin()
        val path = "contests/$contestId/entries"
        emitAll(
            db.collection("contests").document(contestId).collection("entries")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ContestEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleSnapshotErrors(OperationType.LIST, path)
        )
    }

    // --- Profile & Onboarding Mutations ---

    suspend fun createUserProfile(
        firstName: String,
        lastName: String,
        username: String,
        mobileNumber: String,
        ign: String,
        inGameUid: String,
        referredByCodeInput: String
    ): Result<Unit> {
        var currentPath = "users"
        return try {
            val user = auth.currentUser ?: error("Sign in with Google first.")
            val uid = user.uid
            val email = user.email ?: error("Google account email unavailable.")
            val cleanFirst = firstName.trim()
            val cleanLast = lastName.trim()
            val cleanUser = username.trim()
            val cleanMobile = mobileNumber.trim()
            val cleanIgn = ign.trim()
            val cleanUid = inGameUid.trim()
            val cleanRefCode = referredByCodeInput.trim().uppercase()

            require(cleanFirst.length in 1..60) { "First name must be 1-60 characters." }
            require(cleanLast.length in 1..60) { "Last name must be 1-60 characters." }
            require(cleanUser.length in 2..40) { "Username must be 2-40 characters." }
            require(cleanMobile.length in 7..20) { "Enter a valid mobile number (7-20 digits)." }
            require(cleanIgn.length in 2..40) { "IGN must be 2-40 characters." }
            require(cleanUid.length in 3..40) { "In-Game UID must be 3-40 characters." }

            var referrerUid: String? = null
            var welcomeBonus = 0.0
            if (cleanRefCode.isNotBlank()) {
                require(cleanRefCode.matches(Regex("^[a-zA-Z0-9_\\-]+$")) && cleanRefCode.length <= 24) {
                    "Referral code format is invalid."
                }
                currentPath = "referral_codes/$cleanRefCode"
                val refSnap = db.collection("referral_codes").document(cleanRefCode).get().await()
                if (!refSnap.exists()) {
                    return Result.failure(IllegalArgumentException("Referral code '$cleanRefCode' was not found."))
                }
                val ownerUid = refSnap.getString("userId")
                if (ownerUid != null && ownerUid != uid) {
                    referrerUid = ownerUid
                    welcomeBonus = 10.0
                }
            }

            var myCode = generateReferralCode(uid, cleanUser)
            val existingCodeSnap = db.collection("referral_codes").document(myCode).get().await()
            if (existingCodeSnap.exists() && existingCodeSnap.getString("userId") != uid) {
                myCode = "${myCode.take(6)}${(10..99).random()}"
            }

            val batch = db.batch()
            val userRef = db.collection("users").document(uid)
            currentPath = userRef.path
            val userPayload = mapOf(
                "userId" to uid,
                "email" to email,
                "firstName" to cleanFirst,
                "lastName" to cleanLast,
                "username" to cleanUser,
                "mobileNumber" to cleanMobile,
                "ign" to cleanIgn,
                "inGameUid" to cleanUid,
                "referralCode" to myCode,
                "referredByCode" to if (referrerUid != null) cleanRefCode else null,
                "depositBalance" to welcomeBonus,
                "winningBalance" to 0.0,
                "matchesPlayed" to 0,
                "totalKills" to 0,
                "totalEarnings" to 0.0,
                "referralCount" to 0,
                "referralEarnings" to 0.0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            batch.set(userRef, userPayload)

            val lbRef = db.collection("leaderboard").document(uid)
            batch.set(
                lbRef,
                mapOf(
                    "userId" to uid,
                    "username" to cleanUser,
                    "ign" to cleanIgn,
                    "matchesPlayed" to 0,
                    "totalKills" to 0,
                    "totalEarnings" to 0.0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val codeRef = db.collection("referral_codes").document(myCode)
            batch.set(
                codeRef,
                mapOf(
                    "userId" to uid,
                    "username" to cleanUser,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            if (referrerUid != null) {
                val referralDoc = db.collection("referrals").document("ref_$uid")
                batch.set(
                    referralDoc,
                    mapOf(
                        "referrerUid" to referrerUid,
                        "referredUid" to uid,
                        "referredUsername" to cleanUser,
                        "referralCode" to cleanRefCode,
                        "rewardAmount" to welcomeBonus,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                val txDoc = userRef.collection("transactions").document()
                batch.set(
                    txDoc,
                    mapOf(
                        "userId" to uid,
                        "type" to TransactionType.REFERRAL_BONUS.name,
                        "amount" to welcomeBonus,
                        "credit" to true,
                        "balanceType" to "DEPOSIT",
                        "status" to RequestStatus.COMPLETED.name,
                        "title" to "Welcome Referral Bonus ($cleanRefCode)",
                        "referenceId" to cleanRefCode,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val welcomeNotif = userRef.collection("notifications").document()
            batch.set(
                welcomeNotif,
                mapOf(
                    "userId" to uid,
                    "title" to "Welcome to Last Chance, $cleanIgn!",
                    "message" to "Your arena profile is active. Join any match mode, check Room ID & Password here once released, and climb the leaderboard.",
                    "type" to NotificationType.SYSTEM.name,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        firstName: String,
        lastName: String,
        username: String,
        mobileNumber: String,
        ign: String,
        inGameUid: String
    ): Result<Unit> {
        var currentPath = "users"
        return try {
            val uid = requireUserId()
            val cleanFirst = firstName.trim()
            val cleanLast = lastName.trim()
            val cleanUser = username.trim()
            val cleanMobile = mobileNumber.trim()
            val cleanIgn = ign.trim()
            val cleanUid = inGameUid.trim()

            require(cleanFirst.length in 1..60) { "First name must be 1-60 characters." }
            require(cleanLast.length in 1..60) { "Last name must be 1-60 characters." }
            require(cleanUser.length in 2..40) { "Username must be 2-40 characters." }
            require(cleanMobile.length in 7..20) { "Mobile number must be 7-20 digits." }
            require(cleanIgn.length in 2..40) { "IGN must be 2-40 characters." }
            require(cleanUid.length in 3..40) { "In-Game UID must be 3-40 characters." }

            val userRef = db.collection("users").document(uid)
            val lbRef = db.collection("leaderboard").document(uid)
            currentPath = userRef.path

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "firstName" to cleanFirst,
                    "lastName" to cleanLast,
                    "username" to cleanUser,
                    "mobileNumber" to cleanMobile,
                    "ign" to cleanIgn,
                    "inGameUid" to cleanUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                lbRef,
                mapOf(
                    "username" to cleanUser,
                    "ign" to cleanIgn,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, currentPath)
            Result.failure(e)
        }
    }

    // --- Contest Join Flow (Atomic Transaction) ---

    suspend fun joinContest(contestId: String): Result<Unit> {
        var currentPath = "contests/$contestId"
        return try {
            val uid = requireUserId()
            require(contestId.isNotBlank()) { "Contest ID cannot be blank" }

            val contestRef = db.collection("contests").document(contestId)
            val entryRef = contestRef.collection("entries").document(uid)
            val userRef = db.collection("users").document(uid)
            val joinedRef = userRef.collection("joined_contests").document(contestId)
            val lbRef = db.collection("leaderboard").document(uid)
            val txRef = userRef.collection("transactions").document()

            db.runTransaction { tx ->
                // All reads first
                val contestSnap = tx.get(contestRef)
                val userSnap = tx.get(userRef)
                val entrySnap = tx.get(entryRef)
                val lbSnap = tx.get(lbRef)

                if (!contestSnap.exists()) throw IllegalStateException("Match no longer exists.")
                if (!userSnap.exists()) throw IllegalStateException("Complete your player profile first.")
                if (entrySnap.exists()) throw IllegalStateException("You have already joined this match.")

                val status = contestSnap.getString("status") ?: ContestStatus.UPCOMING.name
                if (status != ContestStatus.UPCOMING.name) {
                    throw IllegalStateException("Registration closed for this match.")
                }

                val joinedSpots = (contestSnap.getLong("joinedSpots") ?: 0L).toInt()
                val maxSpots = (contestSnap.getLong("maxSpots") ?: 0L).toInt()
                if (joinedSpots >= maxSpots) {
                    throw IllegalStateException("All slots are full!")
                }

                val entryFee = contestSnap.getDouble("entryFee") ?: 0.0
                val depositBal = userSnap.getDouble("depositBalance") ?: 0.0
                val winningBal = userSnap.getDouble("winningBalance") ?: 0.0
                val totalBal = depositBal + winningBal

                if (totalBal + 0.0001 < entryFee) {
                    throw IllegalStateException("Insufficient wallet balance. Please recharge your wallet.")
                }

                val deductDeposit = minOf(depositBal, entryFee)
                val deductWinning = (entryFee - deductDeposit).coerceAtLeast(0.0)
                val newDeposit = (depositBal - deductDeposit).coerceAtLeast(0.0)
                val newWinning = (winningBal - deductWinning).coerceAtLeast(0.0)

                val currentMatches = (userSnap.getLong("matchesPlayed") ?: 0L).toInt()
                val lbMatches = if (lbSnap.exists()) (lbSnap.getLong("matchesPlayed") ?: 0L).toInt() else currentMatches

                val username = userSnap.getString("username") ?: "Player"
                val ign = userSnap.getString("ign") ?: username
                val inGameUid = userSnap.getString("inGameUid") ?: "000000"

                val matchTitle = contestSnap.getString("title") ?: "Tournament"
                val matchNumber = contestSnap.getString("matchNumber") ?: "#1"
                val gameMode = contestSnap.getString("gameMode") ?: GameMode.BR_FULL_MAP.name
                val mapName = contestSnap.getString("mapName") ?: "Bermuda"
                val scheduleLabel = contestSnap.getString("scheduleLabel") ?: "Soon"
                val prizePool = contestSnap.getDouble("prizePool") ?: 0.0
                val perKill = contestSnap.getDouble("perKill") ?: 0.0
                val roomReleased = contestSnap.getBoolean("roomReleased") ?: false
                val roomId = contestSnap.getString("roomId")
                val roomPassword = contestSnap.getString("roomPassword")

                // Writes
                tx.update(
                    contestRef,
                    mapOf(
                        "joinedSpots" to (joinedSpots + 1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.set(
                    entryRef,
                    mapOf(
                        "contestId" to contestId,
                        "userId" to uid,
                        "username" to username,
                        "ign" to ign,
                        "inGameUid" to inGameUid,
                        "entryFeePaid" to entryFee,
                        "kills" to 0,
                        "winningsAwarded" to 0.0,
                        "joinedAt" to FieldValue.serverTimestamp()
                    )
                )

                val joinedPayload = mapOf(
                    "contestId" to contestId,
                    "userId" to uid,
                    "matchNumber" to matchNumber,
                    "title" to matchTitle,
                    "gameMode" to gameMode,
                    "mapName" to mapName,
                    "scheduleLabel" to scheduleLabel,
                    "status" to status,
                    "entryFee" to entryFee,
                    "prizePool" to prizePool,
                    "perKill" to perKill,
                    "roomId" to roomId,
                    "roomPassword" to roomPassword,
                    "roomReleased" to roomReleased,
                    "joinedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                tx.set(joinedRef, joinedPayload)

                tx.update(
                    userRef,
                    mapOf(
                        "depositBalance" to newDeposit,
                        "winningBalance" to newWinning,
                        "matchesPlayed" to (currentMatches + 1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (lbSnap.exists()) {
                    tx.update(
                        lbRef,
                        mapOf(
                            "matchesPlayed" to (lbMatches + 1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (entryFee > 0.0) {
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to uid,
                            "type" to TransactionType.ENTRY_FEE.name,
                            "amount" to entryFee,
                            "credit" to false,
                            "balanceType" to if (deductDeposit > 0.0) "DEPOSIT" else "WINNING",
                            "status" to RequestStatus.COMPLETED.name,
                            "title" to "Joined $matchNumber • $matchTitle",
                            "referenceId" to contestId,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                null
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    // --- Notifications ---

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var currentPath = "notifications"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notifications").document(notificationId)
            currentPath = ref.path
            ref.update(mapOf("read" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(notifications: List<UserNotification>): Result<Unit> {
        var currentPath = "notifications"
        return try {
            val uid = requireUserId()
            val unread = notifications.filter { !it.read && it.id.isNotBlank() }
            if (unread.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            val col = db.collection("users").document(uid).collection("notifications")
            currentPath = col.path
            unread.forEach { n ->
                batch.update(col.document(n.id), mapOf("read" to true))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, currentPath)
            Result.failure(e)
        }
    }

    // --- Wallet Deposit & Withdrawal ---

    suspend fun submitDepositRequest(
        profile: UserProfile,
        amount: Double,
        utrNumber: String,
        settings: AppSettings
    ): Result<Unit> {
        var currentPath = "deposit_requests"
        return try {
            val uid = requireUserId()
            val cleanUtr = utrNumber.trim().uppercase()
            require(amount >= settings.minDeposit && amount <= settings.maxDeposit) {
                "Amount must be between ₹${settings.minDeposit.toInt()} and ₹${settings.maxDeposit.toInt()}."
            }
            require(cleanUtr.length in 6..40) {
                "Enter a valid UTR / Transaction Reference ID (6-40 characters)."
            }

            val reqRef = db.collection("deposit_requests").document()
            currentPath = reqRef.path
            reqRef.set(
                mapOf(
                    "userId" to uid,
                    "username" to profile.username,
                    "ign" to profile.ign,
                    "amount" to amount,
                    "utrNumber" to cleanUtr,
                    "status" to RequestStatus.PENDING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawalRequest(
        profile: UserProfile,
        amount: Double,
        upiId: String,
        settings: AppSettings
    ): Result<Unit> {
        var currentPath = "withdrawal_requests"
        return try {
            val uid = requireUserId()
            val cleanUpi = upiId.trim()
            require(amount >= settings.minWithdraw && amount <= 100000.0) {
                "Minimum withdrawal is ₹${settings.minWithdraw.toInt()}."
            }
            require(cleanUpi.length in 5..80 && cleanUpi.contains("@")) {
                "Enter a valid UPI ID (e.g. player@upi)."
            }

            val userRef = db.collection("users").document(uid)
            val reqRef = db.collection("withdrawal_requests").document()
            val txRef = userRef.collection("transactions").document()
            currentPath = reqRef.path

            db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val winningBal = userSnap.getDouble("winningBalance") ?: 0.0
                if (winningBal + 0.0001 < amount) {
                    throw IllegalStateException("Insufficient Winning Balance.")
                }
                val nextWinning = (winningBal - amount).coerceAtLeast(0.0)
                tx.update(
                    userRef,
                    mapOf(
                        "winningBalance" to nextWinning,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    reqRef,
                    mapOf(
                        "userId" to uid,
                        "username" to profile.username,
                        "ign" to profile.ign,
                        "amount" to amount,
                        "upiId" to cleanUpi,
                        "status" to RequestStatus.PENDING.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to TransactionType.WITHDRAWAL.name,
                        "amount" to amount,
                        "credit" to false,
                        "balanceType" to "WINNING",
                        "status" to RequestStatus.PENDING.name,
                        "title" to "Withdrawal to $cleanUpi",
                        "referenceId" to reqRef.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    // --- Admin Actions ---

    suspend fun upsertContest(contest: Contest): Result<Unit> {
        var currentPath = "contests"
        return try {
            requireAdmin()
            require(contest.matchNumber.trim().length in 1..24) { "Match # must be 1-24 chars." }
            require(contest.title.trim().length in 2..120) { "Match title must be 2-120 chars." }
            require(contest.mapName.trim().length in 2..60) { "Map name must be 2-60 chars." }
            require(contest.teamType.trim().length in 2..40) { "Team type must be 2-40 chars." }
            require(contest.scheduleLabel.trim().length in 2..60) { "Schedule label must be 2-60 chars." }
            require(contest.maxSpots in 2..100) { "Max spots must be 2-100." }
            require(contest.entryFee >= 0.0 && contest.prizePool >= 0.0 && contest.perKill >= 0.0) {
                "Fees and prizes cannot be negative."
            }

            if (contest.id.isBlank()) {
                val docRef = db.collection("contests").document()
                currentPath = docRef.path
                val payload = mapOf(
                    "matchNumber" to contest.matchNumber.trim(),
                    "title" to contest.title.trim(),
                    "gameMode" to contest.gameMode,
                    "mapName" to contest.mapName.trim(),
                    "teamType" to contest.teamType.trim(),
                    "scheduleLabel" to contest.scheduleLabel.trim(),
                    "entryFee" to contest.entryFee,
                    "prizePool" to contest.prizePool,
                    "perKill" to contest.perKill,
                    "maxSpots" to contest.maxSpots,
                    "joinedSpots" to 0,
                    "status" to contest.status,
                    "roomId" to contest.roomId?.takeIf { it.isNotBlank() },
                    "roomPassword" to contest.roomPassword?.takeIf { it.isNotBlank() },
                    "roomReleased" to contest.roomReleased,
                    "minLevel" to contest.minLevel.coerceIn(1, 200),
                    "bannedGuns" to contest.bannedGuns.trim(),
                    "bannedCharacters" to contest.bannedCharacters.trim(),
                    "recordingRequired" to contest.recordingRequired,
                    "antiTeamingRule" to contest.antiTeamingRule.trim(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val docRef = db.collection("contests").document(contest.id)
                currentPath = docRef.path
                val payload = mapOf(
                    "matchNumber" to contest.matchNumber.trim(),
                    "title" to contest.title.trim(),
                    "gameMode" to contest.gameMode,
                    "mapName" to contest.mapName.trim(),
                    "teamType" to contest.teamType.trim(),
                    "scheduleLabel" to contest.scheduleLabel.trim(),
                    "entryFee" to contest.entryFee,
                    "prizePool" to contest.prizePool,
                    "perKill" to contest.perKill,
                    "maxSpots" to contest.maxSpots,
                    "status" to contest.status,
                    "minLevel" to contest.minLevel.coerceIn(1, 200),
                    "bannedGuns" to contest.bannedGuns.trim(),
                    "bannedCharacters" to contest.bannedCharacters.trim(),
                    "recordingRequired" to contest.recordingRequired,
                    "antiTeamingRule" to contest.antiTeamingRule.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun deleteContest(contestId: String): Result<Unit> {
        val path = "contests/$contestId"
        return try {
            requireAdmin()
            db.collection("contests").document(contestId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun publishStarterContests(): Result<Unit> {
        var currentPath = "contests"
        return try {
            requireAdmin()
            val starters = listOf(
                Contest(
                    matchNumber = "#LC-101",
                    title = "Bermuda Grand Survival",
                    gameMode = GameMode.BR_FULL_MAP.name,
                    mapName = "Bermuda",
                    teamType = "SOLO",
                    scheduleLabel = "Today • 8:00 PM IST",
                    entryFee = 30.0,
                    prizePool = 1200.0,
                    perKill = 20.0,
                    maxSpots = 48
                ),
                Contest(
                    matchNumber = "#LC-102",
                    title = "Clash Arena 1v1 Showdown",
                    gameMode = GameMode.CS_1V1_2V2.name,
                    mapName = "Nexterra",
                    teamType = "1V1 CUSTOM",
                    scheduleLabel = "Today • 8:45 PM IST",
                    entryFee = 50.0,
                    prizePool = 180.0,
                    perKill = 0.0,
                    maxSpots = 4,
                    bannedGuns = "M79, Grenades, Flashbang"
                ),
                Contest(
                    matchNumber = "#LC-103",
                    title = "Purgatory Last Zone",
                    gameMode = GameMode.BR_SURVIVAL.name,
                    mapName = "Purgatory",
                    teamType = "SQUAD",
                    scheduleLabel = "Today • 9:30 PM IST",
                    entryFee = 40.0,
                    prizePool = 1600.0,
                    perKill = 25.0,
                    maxSpots = 48
                ),
                Contest(
                    matchNumber = "#LC-104",
                    title = "Lone Wolf Cage Blitz",
                    gameMode = GameMode.LW_1V1_2V2.name,
                    mapName = "Iron Cage",
                    teamType = "1V1 DUEL",
                    scheduleLabel = "Today • 10:00 PM IST",
                    entryFee = 25.0,
                    prizePool = 90.0,
                    perKill = 0.0,
                    maxSpots = 2,
                    bannedGuns = "Double Vector, Charge Buster"
                ),
                Contest(
                    matchNumber = "#LC-105",
                    title = "Kalahari Pro Elimination",
                    gameMode = GameMode.BR_SURVIVAL_2.name,
                    mapName = "Kalahari",
                    teamType = "DUO",
                    scheduleLabel = "Tomorrow • 6:30 PM IST",
                    entryFee = 60.0,
                    prizePool = 2400.0,
                    perKill = 40.0,
                    maxSpots = 48
                ),
                Contest(
                    matchNumber = "#LC-106",
                    title = "Desert Eagle & M1887 OneTap",
                    gameMode = GameMode.CS_ONETAP.name,
                    mapName = "Bermuda Remastered",
                    teamType = "1V1 HEADSHOT",
                    scheduleLabel = "Tomorrow • 7:30 PM IST",
                    entryFee = 50.0,
                    prizePool = 185.0,
                    perKill = 0.0,
                    maxSpots = 2,
                    bannedGuns = "All guns except Desert Eagle & M1887"
                )
            )
            val batch = db.batch()
            starters.forEach { c ->
                val ref = db.collection("contests").document()
                currentPath = ref.path
                batch.set(
                    ref,
                    mapOf(
                        "matchNumber" to c.matchNumber,
                        "title" to c.title,
                        "gameMode" to c.gameMode,
                        "mapName" to c.mapName,
                        "teamType" to c.teamType,
                        "scheduleLabel" to c.scheduleLabel,
                        "entryFee" to c.entryFee,
                        "prizePool" to c.prizePool,
                        "perKill" to c.perKill,
                        "maxSpots" to c.maxSpots,
                        "joinedSpots" to 0,
                        "status" to ContestStatus.UPCOMING.name,
                        "roomReleased" to false,
                        "minLevel" to c.minLevel,
                        "bannedGuns" to c.bannedGuns,
                        "bannedCharacters" to c.bannedCharacters,
                        "recordingRequired" to c.recordingRequired,
                        "antiTeamingRule" to c.antiTeamingRule,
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
            handleFirestoreError(e, OperationType.CREATE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun releaseRoomCredentials(
        contest: Contest,
        roomId: String,
        roomPassword: String,
        markLive: Boolean
    ): Result<Int> {
        val contestPath = "contests/${contest.id}"
        return try {
            requireAdmin()
            val cleanRoomId = roomId.trim()
            val cleanPass = roomPassword.trim()
            require(cleanRoomId.length in 2..64) { "Room ID must be 2-64 characters." }
            require(cleanPass.length in 1..64) { "Room Password must be 1-64 characters." }

            val nextStatus = if (markLive) ContestStatus.LIVE.name else contest.status
            val contestRef = db.collection("contests").document(contest.id)
            val entriesSnap = contestRef.collection("entries").get().await()

            val batch = db.batch()
            batch.update(
                contestRef,
                mapOf(
                    "roomId" to cleanRoomId,
                    "roomPassword" to cleanPass,
                    "roomReleased" to true,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            var notifiedCount = 0
            entriesSnap.documents.forEach { doc ->
                val playerUid = doc.getString("userId") ?: doc.id
                val joinedRef = db.collection("users").document(playerUid)
                    .collection("joined_contests").document(contest.id)
                batch.update(
                    joinedRef,
                    mapOf(
                        "roomId" to cleanRoomId,
                        "roomPassword" to cleanPass,
                        "roomReleased" to true,
                        "status" to nextStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val notifRef = db.collection("users").document(playerUid)
                    .collection("notifications").document()
                batch.set(
                    notifRef,
                    mapOf(
                        "userId" to playerUid,
                        "title" to "Room Released: ${contest.matchNumber} ${contest.title}",
                        "message" to "Custom Room credentials are live! Join lobby before match starts.",
                        "type" to NotificationType.ROOM_RELEASE.name,
                        "contestId" to contest.id,
                        "contestTitle" to contest.title,
                        "roomId" to cleanRoomId,
                        "roomPassword" to cleanPass,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                notifiedCount++
            }

            batch.commit().await()
            Result.success(notifiedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, contestPath)
            Result.failure(e)
        }
    }

    suspend fun awardMatchResults(
        contest: Contest,
        entry: ContestEntry,
        kills: Int,
        prizeAmount: Double
    ): Result<Unit> {
        val path = "contests/${contest.id}/entries/${entry.userId}"
        return try {
            requireAdmin()
            require(kills >= 0) { "Kills cannot be negative." }
            require(prizeAmount >= 0.0) { "Prize cannot be negative." }

            val entryRef = db.collection("contests").document(contest.id)
                .collection("entries").document(entry.userId)
            val userRef = db.collection("users").document(entry.userId)
            val lbRef = db.collection("leaderboard").document(entry.userId)
            val txRef = userRef.collection("transactions").document()
            val notifRef = userRef.collection("notifications").document()

            val deltaKills = kills - entry.kills
            val deltaPrize = prizeAmount - entry.winningsAwarded

            db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val lbSnap = tx.get(lbRef)
                val curWin = userSnap.getDouble("winningBalance") ?: 0.0
                val curKills = (userSnap.getLong("totalKills") ?: 0L).toInt()
                val curEarnings = userSnap.getDouble("totalEarnings") ?: 0.0

                val nextWin = (curWin + deltaPrize).coerceAtLeast(0.0)
                val nextKills = (curKills + deltaKills).coerceAtLeast(0)
                val nextEarnings = (curEarnings + deltaPrize).coerceAtLeast(0.0)

                tx.update(
                    entryRef,
                    mapOf(
                        "kills" to kills,
                        "winningsAwarded" to prizeAmount
                    )
                )
                tx.update(
                    userRef,
                    mapOf(
                        "winningBalance" to nextWin,
                        "totalKills" to nextKills,
                        "totalEarnings" to nextEarnings,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (lbSnap.exists()) {
                    tx.update(
                        lbRef,
                        mapOf(
                            "totalKills" to nextKills,
                            "totalEarnings" to nextEarnings,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (deltaPrize > 0.0) {
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to entry.userId,
                            "type" to TransactionType.WINNING.name,
                            "amount" to deltaPrize,
                            "credit" to true,
                            "balanceType" to "WINNING",
                            "status" to RequestStatus.COMPLETED.name,
                            "title" to "Winnings: ${contest.matchNumber} ($kills Kills)",
                            "referenceId" to contest.id,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        notifRef,
                        mapOf(
                            "userId" to entry.userId,
                            "title" to "Winnings Credited: ₹${deltaPrize.toInt()}",
                            "message" to "You scored $kills kills in ${contest.title} and earned ₹${deltaPrize.toInt()} in your Winning Balance!",
                            "type" to NotificationType.WALLET.name,
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                null
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun processDepositRequest(
        request: DepositRequest,
        approve: Boolean,
        adminNote: String
    ): Result<Unit> {
        val reqPath = "deposit_requests/${request.id}"
        return try {
            requireAdmin()
            val reqRef = db.collection("deposit_requests").document(request.id)
            val userRef = db.collection("users").document(request.userId)
            val txRef = userRef.collection("transactions").document()
            val notifRef = userRef.collection("notifications").document()

            db.runTransaction { tx ->
                val reqSnap = tx.get(reqRef)
                val userSnap = tx.get(userRef)
                val status = reqSnap.getString("status") ?: RequestStatus.PENDING.name
                if (status != RequestStatus.PENDING.name) {
                    throw IllegalStateException("Deposit request already processed.")
                }

                val nextStatus = if (approve) RequestStatus.APPROVED.name else RequestStatus.REJECTED.name
                tx.update(
                    reqRef,
                    mapOf(
                        "status" to nextStatus,
                        "adminNote" to adminNote.trim().take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (approve) {
                    val curDeposit = userSnap.getDouble("depositBalance") ?: 0.0
                    tx.update(
                        userRef,
                        mapOf(
                            "depositBalance" to (curDeposit + request.amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to request.userId,
                            "type" to TransactionType.DEPOSIT.name,
                            "amount" to request.amount,
                            "credit" to true,
                            "balanceType" to "DEPOSIT",
                            "status" to RequestStatus.COMPLETED.name,
                            "title" to "Wallet Recharge (UTR: ${request.utrNumber})",
                            "referenceId" to request.id,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        notifRef,
                        mapOf(
                            "userId" to request.userId,
                            "title" to "Deposit Approved: ₹${request.amount.toInt()}",
                            "message" to "Your UTR ${request.utrNumber} has been verified and credited to your Deposit Balance.",
                            "type" to NotificationType.WALLET.name,
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.set(
                        notifRef,
                        mapOf(
                            "userId" to request.userId,
                            "title" to "Deposit Rejected: ₹${request.amount.toInt()}",
                            "message" to (adminNote.ifBlank { "UTR ${request.utrNumber} could not be verified. Contact support." }),
                            "type" to NotificationType.WALLET.name,
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                null
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, reqPath)
            Result.failure(e)
        }
    }

    suspend fun processWithdrawalRequest(
        request: WithdrawalRequest,
        approve: Boolean,
        adminNote: String
    ): Result<Unit> {
        val reqPath = "withdrawal_requests/${request.id}"
        return try {
            requireAdmin()
            val reqRef = db.collection("withdrawal_requests").document(request.id)
            val userRef = db.collection("users").document(request.userId)
            val txRef = userRef.collection("transactions").document()
            val notifRef = userRef.collection("notifications").document()

            db.runTransaction { tx ->
                val reqSnap = tx.get(reqRef)
                val userSnap = tx.get(userRef)
                val status = reqSnap.getString("status") ?: RequestStatus.PENDING.name
                if (status != RequestStatus.PENDING.name) {
                    throw IllegalStateException("Withdrawal request already processed.")
                }

                val nextStatus = if (approve) RequestStatus.APPROVED.name else RequestStatus.REJECTED.name
                tx.update(
                    reqRef,
                    mapOf(
                        "status" to nextStatus,
                        "adminNote" to adminNote.trim().take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (approve) {
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to request.userId,
                            "type" to TransactionType.WITHDRAWAL.name,
                            "amount" to request.amount,
                            "credit" to false,
                            "balanceType" to "WINNING",
                            "status" to RequestStatus.COMPLETED.name,
                            "title" to "Payout Sent to ${request.upiId}",
                            "referenceId" to request.id,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        notifRef,
                        mapOf(
                            "userId" to request.userId,
                            "title" to "Withdrawal Sent: ₹${request.amount.toInt()}",
                            "message" to "₹${request.amount.toInt()} has been transferred to ${request.upiId}.",
                            "type" to NotificationType.WALLET.name,
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val curWin = userSnap.getDouble("winningBalance") ?: 0.0
                    tx.update(
                        userRef,
                        mapOf(
                            "winningBalance" to (curWin + request.amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to request.userId,
                            "type" to TransactionType.REFUND.name,
                            "amount" to request.amount,
                            "credit" to true,
                            "balanceType" to "WINNING",
                            "status" to RequestStatus.COMPLETED.name,
                            "title" to "Withdrawal Refunded (${request.upiId})",
                            "referenceId" to request.id,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        notifRef,
                        mapOf(
                            "userId" to request.userId,
                            "title" to "Withdrawal Rejected & Refunded",
                            "message" to (adminNote.ifBlank { "Withdrawal of ₹${request.amount.toInt()} was rejected and returned to your Winning Balance." }),
                            "type" to NotificationType.WALLET.name,
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                null
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, reqPath)
            Result.failure(e)
        }
    }

    suspend fun updateAppSettings(settings: AppSettings): Result<Unit> {
        val path = "app_settings/payment_support"
        return try {
            requireAdmin()
            require(settings.upiId.trim().length in 3..80) { "UPI ID must be 3-80 chars." }
            require(settings.payeeName.trim().length in 2..80) { "Payee name must be 2-80 chars." }
            require(settings.minDeposit >= 1.0 && settings.maxDeposit >= settings.minDeposit) {
                "Max deposit must be >= Min deposit."
            }
            require(settings.minWithdraw >= 1.0) { "Min withdraw must be >= 1." }

            val payload = mapOf(
                "upiId" to settings.upiId.trim(),
                "payeeName" to settings.payeeName.trim(),
                "qrCodeBase64" to settings.qrCodeBase64?.takeIf { it.isNotBlank() },
                "minDeposit" to settings.minDeposit,
                "maxDeposit" to settings.maxDeposit,
                "minWithdraw" to settings.minWithdraw,
                "whatsappUrl" to settings.whatsappUrl.trim(),
                "telegramUrl" to settings.telegramUrl.trim(),
                "referralBonus" to settings.referralBonus,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            db.collection("app_settings").document("payment_support").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun ensureDefaultSettingsExist() {
        try {
            requireAdmin()
            val ref = db.collection("app_settings").document("payment_support")
            if (!ref.get().await().exists()) {
                updateAppSettings(AppSettings())
            }
        } catch (_: Exception) {
        }
    }
}
