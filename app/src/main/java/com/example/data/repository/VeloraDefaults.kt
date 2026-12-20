package com.example.data.repository

import com.example.data.model.Achievement
import com.example.data.model.AdminSettings
import com.example.data.model.Announcement
import com.example.data.model.GameCatalogItem
import com.example.data.model.Mission
import com.example.data.model.VipLevel
import com.example.data.model.VipTier

object VeloraDefaults {
    val defaultGames = listOf(
        GameCatalogItem(
            id = "slots",
            slug = "slots",
            title = "Neon Crown Slots",
            category = "SLOTS",
            description = "3-reel & 5-reel luxury slots with animated reels and multipliers",
            badge = "HOT",
            enabled = true,
            minStake = 25L,
            maxStake = 5000L,
            sortOrder = 1L
        ),
        GameCatalogItem(
            id = "crash",
            slug = "crash",
            title = "Crash Velocity",
            category = "ORIGINALS",
            description = "Live multiplier curve simulator — cash out before the crash",
            badge = "HOT",
            enabled = true,
            minStake = 25L,
            maxStake = 10000L,
            sortOrder = 2L
        ),
        GameCatalogItem(
            id = "roulette",
            slug = "roulette",
            title = "Emerald Roulette",
            category = "LIVE_SIM",
            description = "Interactive 0–36 European wheel with Red/Black, Odd/Even & straight bets",
            badge = "NEW",
            enabled = true,
            minStake = 25L,
            maxStake = 5000L,
            sortOrder = 3L
        ),
        GameCatalogItem(
            id = "blackjack",
            slug = "blackjack",
            title = "VIP Blackjack 21",
            category = "CASINO",
            description = "Classic player vs dealer cards with Hit, Stand & Double Down",
            badge = "VIP",
            enabled = true,
            minStake = 50L,
            maxStake = 10000L,
            sortOrder = 4L
        ),
        GameCatalogItem(
            id = "video_poker",
            slug = "video_poker",
            title = "Jacks or Better",
            category = "CASINO",
            description = "5-card draw poker with Hold/Discard strategy and hand evaluator",
            badge = "NEW",
            enabled = true,
            minStake = 25L,
            maxStake = 5000L,
            sortOrder = 5L
        ),
        GameCatalogItem(
            id = "dice",
            slug = "dice",
            title = "Cyber Dice Roll",
            category = "ORIGINALS",
            description = "Predict Under or Over target numbers with dynamic multiplier odds",
            badge = "",
            enabled = true,
            minStake = 10L,
            maxStake = 10000L,
            sortOrder = 6L
        )
    )

    val defaultVipLevels = VipTier.entries.map { tier ->
        VipLevel(
            id = tier.name.lowercase(),
            levelId = tier.name.lowercase(),
            name = tier.displayName,
            rank = tier.rank.toLong(),
            minXp = tier.minXp,
            perkSummary = tier.perkSummary,
            active = true
        )
    }

    val defaultMissions = listOf(
        Mission(
            id = "mission_first_spin",
            title = "Warm Up Rounds",
            description = "Play 3 rounds across any VELORA game",
            missionType = "PLAY_GAMES",
            targetCount = 3L,
            rewardCoins = 750L,
            rewardXp = 100L,
            active = true
        ),
        Mission(
            id = "mission_winning_streak",
            title = "Neon Challenger",
            description = "Win 3 rounds in any VELORA virtual game",
            missionType = "WIN_GAMES",
            targetCount = 3L,
            rewardCoins = 1250L,
            rewardXp = 175L,
            active = true
        ),
        Mission(
            id = "mission_high_roller",
            title = "Arcade Marathon",
            description = "Complete 10 total game sessions",
            missionType = "PLAY_GAMES",
            targetCount = 10L,
            rewardCoins = 2500L,
            rewardXp = 350L,
            active = true
        ),
        Mission(
            id = "mission_explorer",
            title = "Platform Explorer",
            description = "Visit VELORA and play at least 1 round today",
            missionType = "PLAY_GAMES",
            targetCount = 1L,
            rewardCoins = 400L,
            rewardXp = 75L,
            active = true
        )
    )

    val defaultAchievements = listOf(
        Achievement(
            id = "ach_first_play",
            title = "First Spark",
            description = "Complete your very first VELORA game round",
            iconKey = "bolt",
            rewardCoins = 500L,
            rewardXp = 100L,
            threshold = 1L,
            category = "GAMES",
            active = true
        ),
        Achievement(
            id = "ach_ten_games",
            title = "Dedicated Player",
            description = "Play 10 total virtual rounds",
            iconKey = "trophy",
            rewardCoins = 1500L,
            rewardXp = 250L,
            threshold = 10L,
            category = "GAMES",
            active = true
        ),
        Achievement(
            id = "ach_five_wins",
            title = "Lucky Crown",
            description = "Win 5 game rounds",
            iconKey = "crown",
            rewardCoins = 2000L,
            rewardXp = 300L,
            threshold = 5L,
            category = "WINS",
            active = true
        ),
        Achievement(
            id = "ach_big_win",
            title = "Vault Breaker",
            description = "Earn 25,000 total virtual points",
            iconKey = "diamond",
            rewardCoins = 3500L,
            rewardXp = 500L,
            threshold = 25000L,
            category = "POINTS",
            active = true
        )
    )

    val defaultAnnouncements = listOf(
        Announcement(
            id = "welcome_velora",
            title = "Welcome to VELORA Free Gaming",
            message = "Enjoy 6 interactive games with free virtual coins. No real-money deposits or cashouts.",
            category = "PLATFORM",
            active = true
        )
    )

    val defaultSettings = AdminSettings(
        id = "global",
        appTitle = "VELORA",
        tagline = "THE ULTIMATE GAMING EXPERIENCE",
        maintenanceMode = false,
        supportEmail = "support@velora-play.example",
        supportHours = "24/7 Virtual Concierge",
        dailyBaseReward = 500L,
        active = true
    )
}
