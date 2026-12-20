package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class VipTier(val displayName: String, val rank: Int, val minXp: Long, val perkSummary: String) {
    BRONZE("Bronze", 1, 0L, "Access to all 6 free games & daily coin bonuses"),
    SILVER("Silver", 2, 500L, "+10% daily bonus boost & Silver Crown profile frame"),
    GOLD("Gold", 3, 2000L, "+25% daily bonus boost & Gold Aura profile frame"),
    PLATINUM("Platinum", 4, 5000L, "+40% daily bonus boost & Platinum Holo badge"),
    DIAMOND("Diamond", 5, 12000L, "+60% daily bonus boost & Diamond Prism theme accent"),
    ELITE("Elite", 6, 25000L, "+100% daily bonus boost & VELORA Sovereign Crown frame");

    companion object {
        fun fromString(raw: String): VipTier =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BRONZE

        fun forXp(xp: Long): VipTier =
            entries.sortedByDescending { it.minXp }.firstOrNull { xp >= it.minXp } ?: BRONZE

        fun nextTier(current: VipTier): VipTier? =
            entries.firstOrNull { it.rank == current.rank + 1 }
    }
}

enum class AvatarOption(val id: String, val label: String, val glyph: String) {
    CROWN("crown", "Royal Crown", "CR"),
    EMERALD("emerald", "Neon Emerald", "EM"),
    CYBER("cyber", "Cyber Ace", "CA"),
    PHOENIX("phoenix", "Gold Phoenix", "GP"),
    NOVA("nova", "Star Nova", "SN"),
    DRAGON("dragon", "Jade Dragon", "JD"),
    TITAN("titan", "Volt Titan", "VT"),
    MYSTIC("mystic", "Velvet Ace", "VA");

    companion object {
        fun fromId(id: String): AvatarOption =
            entries.firstOrNull { it.id == id } ?: CROWN
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "Player",
    val avatarId: String = "crown",
    val email: String = "",
    val role: String = "USER",
    val suspended: Boolean = false,
    val soundEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val privacyPublicProfile: Boolean = true,
    val vipLevel: String = "BRONZE",
    val xp: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserStats(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gamesPlayed: Long = 0L,
    val gamesWon: Long = 0L,
    val totalVirtualPointsEarned: Long = 0L,
    val highestWin: Long = 0L,
    val currentStreak: Long = 0L,
    val longestStreak: Long = 0L,
    val slotsPlayed: Long = 0L,
    val roulettePlayed: Long = 0L,
    val blackjackPlayed: Long = 0L,
    val pokerPlayed: Long = 0L,
    val dicePlayed: Long = 0L,
    val crashPlayed: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VirtualWallet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val balance: Long = 10000L,
    val totalEarned: Long = 10000L,
    val totalBonusClaimed: Long = 10000L,
    val totalSpentInGames: Long = 0L,
    val lastDailyClaimDay: String = "",
    val dailyStreak: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VirtualTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "GAME_PLAY",
    val amount: Long = 0L,
    val balanceAfter: Long = 0L,
    val description: String = "",
    val gameId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameCatalogItem(
    @DocumentId val id: String = "",
    val slug: String = "",
    val title: String = "",
    val category: String = "CASINO",
    val description: String = "",
    val badge: String = "",
    val enabled: Boolean = true,
    val minStake: Long = 10L,
    val maxStake: Long = 10000L,
    val sortOrder: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gameId: String = "",
    val gameName: String = "",
    val stake: Long = 0L,
    val payout: Long = 0L,
    val netChange: Long = 0L,
    val xpEarned: Long = 0L,
    val outcome: String = "LOSS",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "Player",
    val avatarId: String = "crown",
    val vipLevel: String = "BRONZE",
    val xp: Long = 0L,
    val virtualPoints: Long = 10000L,
    val dailyPoints: Long = 0L,
    val weeklyPoints: Long = 0L,
    val monthlyPoints: Long = 0L,
    val gamesPlayed: Long = 0L,
    val publicVisible: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyRewardClaim(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dayKey: String = "",
    val streakDay: Long = 1L,
    val coinsAwarded: Long = 500L,
    val xpAwarded: Long = 50L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Mission(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val missionType: String = "PLAY_GAMES",
    val targetCount: Long = 1L,
    val rewardCoins: Long = 500L,
    val rewardXp: Long = 50L,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MissionProgress(
    @DocumentId val id: String = "",
    val missionId: String = "",
    val progress: Long = 0L,
    val targetCount: Long = 1L,
    val claimed: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Achievement(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val iconKey: String = "star",
    val rewardCoins: Long = 500L,
    val rewardXp: Long = 100L,
    val threshold: Long = 1L,
    val category: String = "GAMES",
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UnlockedAchievement(
    @DocumentId val id: String = "",
    val achievementId: String = "",
    val title: String = "",
    val rewardCoins: Long = 0L,
    val rewardXp: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VipLevel(
    @DocumentId val id: String = "",
    val levelId: String = "",
    val name: String = "",
    val rank: Long = 1L,
    val minXp: Long = 0L,
    val perkSummary: String = "",
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "PLATFORM",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val category: String = "General",
    val subject: String = "",
    val status: String = "OPEN",
    val lastMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TicketMessage(
    @DocumentId val id: String = "",
    val ticketOwnerId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderRole: String = "USER",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "REWARD",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminLog(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val adminEmail: String = "",
    val action: String = "",
    val targetId: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminSettings(
    @DocumentId val id: String = "",
    val appTitle: String = "VELORA",
    val tagline: String = "THE ULTIMATE GAMING EXPERIENCE",
    val maintenanceMode: Boolean = false,
    val supportEmail: String = "support@velora-play.example",
    val supportHours: String = "24/7 Virtual Concierge",
    val dailyBaseReward: Long = 500L,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
