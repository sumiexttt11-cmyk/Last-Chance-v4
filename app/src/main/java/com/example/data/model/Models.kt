package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class GameMode(
    val title: String,
    val subtitle: String,
    val badge: String,
    val defaultTeamType: String,
    val defaultMaxSpots: Int
) {
    BR_FULL_MAP(
        title = "BR FULL MAP",
        subtitle = "48-Player Classic Battle",
        badge = "SOLO / SQUAD",
        defaultTeamType = "SOLO",
        defaultMaxSpots = 48
    ),
    CS_1V1_2V2(
        title = "CS 1V1 / 2V2",
        subtitle = "Tactical Clash Rounds",
        badge = "CUSTOM ROOM",
        defaultTeamType = "1V1 / 2V2",
        defaultMaxSpots = 4
    ),
    BR_SURVIVAL(
        title = "BR SURVIVAL",
        subtitle = "High-Stakes Survival Zone",
        badge = "RANKED RULES",
        defaultTeamType = "SOLO",
        defaultMaxSpots = 48
    ),
    LW_1V1_2V2(
        title = "LW 1V1 / 2V2",
        subtitle = "Lone Wolf Cage Duel",
        badge = "FAST PAYOUT",
        defaultTeamType = "1V1",
        defaultMaxSpots = 2
    ),
    BR_SURVIVAL_2(
        title = "BR SURVIVAL 2",
        subtitle = "Pro Lobby Elimination",
        badge = "PER KILL ₹",
        defaultTeamType = "DUO / SQUAD",
        defaultMaxSpots = 48
    ),
    CS_ONETAP(
        title = "CS ONETAP",
        subtitle = "Desert Eagle & M1887",
        badge = "HEADSHOT ONLY",
        defaultTeamType = "1V1",
        defaultMaxSpots = 2
    );

    companion object {
        fun fromRaw(raw: String): GameMode =
            entries.firstOrNull { it.name == raw } ?: BR_FULL_MAP
    }
}

enum class ContestStatus(val label: String) {
    UPCOMING("UPCOMING"),
    LIVE("LIVE"),
    COMPLETED("COMPLETED");

    companion object {
        fun fromRaw(raw: String): ContestStatus =
            entries.firstOrNull { it.name == raw } ?: UPCOMING
    }
}

enum class RequestStatus {
    PENDING,
    APPROVED,
    REJECTED,
    COMPLETED;

    companion object {
        fun fromRaw(raw: String): RequestStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class TransactionType(val label: String) {
    DEPOSIT("Deposit"),
    WITHDRAWAL("Withdrawal"),
    ENTRY_FEE("Match Entry"),
    WINNING("Match Winnings"),
    REFERRAL_BONUS("Referral Bonus"),
    REFUND("Refund");

    companion object {
        fun fromRaw(raw: String): TransactionType =
            entries.firstOrNull { it.name == raw } ?: DEPOSIT
    }
}

enum class NotificationType {
    ROOM_RELEASE,
    WALLET,
    SYSTEM;

    companion object {
        fun fromRaw(raw: String): NotificationType =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val username: String = "",
    val mobileNumber: String = "",
    val ign: String = "",
    val inGameUid: String = "",
    val referralCode: String = "",
    val referredByCode: String? = null,
    val depositBalance: Double = 0.0,
    val winningBalance: Double = 0.0,
    val matchesPlayed: Int = 0,
    val totalKills: Int = 0,
    val totalEarnings: Double = 0.0,
    val referralCount: Int = 0,
    val referralEarnings: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val totalBalance: Double get() = depositBalance + winningBalance
    val fullName: String get() = "$firstName $lastName".trim().ifBlank { username }
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val ign: String = "",
    val matchesPlayed: Int = 0,
    val totalKills: Int = 0,
    val totalEarnings: Double = 0.0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = TransactionType.DEPOSIT.name,
    val amount: Double = 0.0,
    val credit: Boolean = true,
    val balanceType: String = "DEPOSIT",
    val status: String = RequestStatus.COMPLETED.name,
    val title: String = "",
    val referenceId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val typeEnum: TransactionType get() = TransactionType.fromRaw(type)
    val statusEnum: RequestStatus get() = RequestStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class UserNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = NotificationType.SYSTEM.name,
    val contestId: String? = null,
    val contestTitle: String? = null,
    val roomId: String? = null,
    val roomPassword: String? = null,
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val typeEnum: NotificationType get() = NotificationType.fromRaw(type)
    val hasRoomCredentials: Boolean
        get() = !roomId.isNullOrBlank() && !roomPassword.isNullOrBlank()
}

@Keep
@IgnoreExtraProperties
data class Contest(
    @DocumentId val id: String = "",
    val matchNumber: String = "",
    val title: String = "",
    val gameMode: String = GameMode.BR_FULL_MAP.name,
    val mapName: String = "Bermuda",
    val teamType: String = "SOLO",
    val scheduleLabel: String = "",
    val entryFee: Double = 0.0,
    val prizePool: Double = 0.0,
    val perKill: Double = 0.0,
    val maxSpots: Int = 48,
    val joinedSpots: Int = 0,
    val status: String = ContestStatus.UPCOMING.name,
    val roomId: String? = null,
    val roomPassword: String? = null,
    val roomReleased: Boolean = false,
    val minLevel: Int = 30,
    val bannedGuns: String = "M79, Double Vector",
    val bannedCharacters: String = "Orion, Sonia, Dimitri",
    val recordingRequired: Boolean = true,
    val antiTeamingRule: String = "Strict anti-teaming. Violators face permanent ban.",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: GameMode get() = GameMode.fromRaw(gameMode)
    val statusEnum: ContestStatus get() = ContestStatus.fromRaw(status)
    val spotsLeft: Int get() = (maxSpots - joinedSpots).coerceAtLeast(0)
    val fillFraction: Float
        get() = if (maxSpots > 0) (joinedSpots.toFloat() / maxSpots.toFloat()).coerceIn(0f, 1f) else 0f
}

@Keep
@IgnoreExtraProperties
data class ContestEntry(
    @DocumentId val id: String = "",
    val contestId: String = "",
    val userId: String = "",
    val username: String = "",
    val ign: String = "",
    val inGameUid: String = "",
    val entryFeePaid: Double = 0.0,
    val kills: Int = 0,
    val winningsAwarded: Double = 0.0,
    @ServerTimestamp val joinedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JoinedContest(
    @DocumentId val id: String = "",
    val contestId: String = "",
    val userId: String = "",
    val matchNumber: String = "",
    val title: String = "",
    val gameMode: String = GameMode.BR_FULL_MAP.name,
    val mapName: String = "",
    val scheduleLabel: String = "",
    val status: String = ContestStatus.UPCOMING.name,
    val entryFee: Double = 0.0,
    val prizePool: Double = 0.0,
    val perKill: Double = 0.0,
    val roomId: String? = null,
    val roomPassword: String? = null,
    val roomReleased: Boolean = false,
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: ContestStatus get() = ContestStatus.fromRaw(status)
    val modeEnum: GameMode get() = GameMode.fromRaw(gameMode)
}

@Keep
@IgnoreExtraProperties
data class DepositRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val ign: String = "",
    val amount: Double = 0.0,
    val utrNumber: String = "",
    val status: String = RequestStatus.PENDING.name,
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: RequestStatus get() = RequestStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val ign: String = "",
    val amount: Double = 0.0,
    val upiId: String = "",
    val status: String = RequestStatus.PENDING.name,
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: RequestStatus get() = RequestStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class ReferralRecord(
    @DocumentId val id: String = "",
    val referrerUid: String = "",
    val referredUid: String = "",
    val referredUsername: String = "",
    val referralCode: String = "",
    val rewardAmount: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "",
    val upiId: String = "lastchance.esports@upi",
    val payeeName: String = "Last Chance Esports",
    val qrCodeBase64: String? = null,
    val minDeposit: Double = 20.0,
    val maxDeposit: Double = 10000.0,
    val minWithdraw: Double = 50.0,
    val whatsappUrl: String = "https://wa.me/919999999999",
    val telegramUrl: String = "https://t.me/lastchanceesports",
    val referralBonus: Double = 10.0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
