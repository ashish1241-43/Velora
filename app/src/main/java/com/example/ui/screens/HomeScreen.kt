package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AdminSettings
import com.example.data.model.Announcement
import com.example.data.model.GameCatalogItem
import com.example.data.model.GameSession
import com.example.data.model.LeaderboardEntry
import com.example.data.model.UnlockedAchievement
import com.example.data.model.UserProfile
import com.example.data.model.VipTier
import com.example.data.model.VirtualWallet
import com.example.ui.components.GameArtworkCanvas
import com.example.ui.components.VeloraAvatarBadge
import com.example.ui.components.VeloraCard
import com.example.ui.components.VeloraCoinIcon
import com.example.ui.components.VeloraCrownLogo
import com.example.ui.components.VeloraSectionHeader
import com.example.ui.components.VipBadgeChip
import com.example.ui.components.formatCoins
import com.example.ui.components.vipColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraBgSecondary
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraCardElevated
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraPrimaryGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextMuted
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    profile: UserProfile?,
    wallet: VirtualWallet?,
    games: List<GameCatalogItem>,
    leaderboard: List<LeaderboardEntry>,
    recentSessions: List<GameSession>,
    unlockedAchievements: List<UnlockedAchievement>,
    announcements: List<Announcement>,
    settings: AdminSettings,
    isClaimingDaily: Boolean,
    onPlayGame: (String) -> Unit,
    onViewAllGames: () -> Unit,
    onOpenWallet: () -> Unit,
    onClaimDaily: () -> Unit,
    onOpenVipClub: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenSupport: () -> Unit
) {
    val vipTier = VipTier.fromString(profile?.vipLevel ?: "BRONZE")
    val nextTier = VipTier.nextTier(vipTier)
    val currentXp = profile?.xp ?: 0L
    val balance = wallet?.balance ?: 10000L

    val todayUtc = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())
    }
    val claimedToday = wallet?.lastDailyClaimDay == todayUtc

    var secondsToMidnightUtc by remember { mutableLongStateOf(remainingSecondsUntilUtcMidnight()) }
    LaunchedEffect(claimedToday) {
        while (true) {
            secondsToMidnightUtc = remainingSecondsUntilUtcMidnight()
            delay(1000L)
        }
    }

    var footerModalTitle by remember { mutableStateOf<String?>(null) }
    var footerModalBody by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VeloraBgMain)
    ) {
        // Announcement ticker if any
        if (announcements.isNotEmpty()) {
            item {
                val topAnn = announcements.first()
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VeloraNeonGreen.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, VeloraNeonGreen.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        VeloraCrownLogo(size = 20.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = topAnn.title,
                                style = MaterialTheme.typography.labelLarge.copy(color = VeloraNeonGreen)
                            )
                            Text(
                                text = topAnn.message,
                                style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // A. HERO BANNER
        item {
            HeroBannerCard(
                tagline = settings.tagline,
                onPlayNow = {
                    val featured = games.firstOrNull()?.slug ?: "slots"
                    onPlayGame(featured)
                }
            )
        }

        // B. BALANCE CARD + C. DAILY BONUS CARD + D. VIP LEVEL CARD
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // B. Balance Card
                VeloraCard(
                    borderColor = VeloraNeonGreen.copy(alpha = 0.45f),
                    containerColor = VeloraCardBg
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            VeloraCoinIcon(size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "VIRTUAL WALLET BALANCE",
                                    style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary)
                                )
                                Text(
                                    text = "${formatCoins(balance)} COINS",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = VeloraNeonGreen
                                    )
                                )
                                Text(
                                    text = "Free non-transferable play coins",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = VeloraTextMuted,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                        Button(
                            onClick = onOpenWallet,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VeloraCardElevated,
                                contentColor = VeloraNeonGreen
                            ),
                            border = BorderStroke(1.dp, VeloraNeonGreen.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("home_wallet_button")
                        ) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Wallet")
                        }
                    }
                }

                // C. Daily Bonus Card & D. VIP Level Card
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // C. Daily Bonus Card
                    VeloraCard(
                        borderColor = VeloraGold.copy(alpha = 0.45f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = VeloraGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("DAILY BONUS", style = MaterialTheme.typography.labelMedium.copy(color = VeloraGold))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (claimedToday) "Claimed Today" else "+${formatCoins(settings.dailyBaseReward)}+ Coins",
                                style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite)
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = VeloraTextSecondary, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = formatCountdown(secondsToMidnightUtc),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = VeloraTextSecondary
                                    )
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = onClaimDaily,
                                enabled = !claimedToday && !isClaimingDaily,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VeloraGold,
                                    contentColor = VeloraBgMain,
                                    disabledContainerColor = VeloraCardElevated,
                                    disabledContentColor = VeloraTextMuted
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_claim_daily_button")
                            ) {
                                Text(
                                    text = if (claimedToday) "Streak: ${wallet?.dailyStreak ?: 1}d" else "Claim Free",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                                )
                            }
                        }
                    }

                    // D. VIP Level Card
                    VeloraCard(
                        borderColor = vipColor(vipTier).copy(alpha = 0.45f),
                        onClick = onOpenVipClub,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_vip_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            VipBadgeChip(tier = vipTier)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${formatCoins(currentXp)} XP",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = VeloraWhite
                                )
                            )
                            Spacer(Modifier.height(6.dp))
                            val progress = if (nextTier == null) 1f else {
                                val span = (nextTier.minXp - vipTier.minXp).coerceAtLeast(1L)
                                ((currentXp - vipTier.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                color = vipColor(vipTier),
                                trackColor = VeloraBgSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(99.dp))
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (nextTier != null) {
                                    "${formatCoins((nextTier.minXp - currentXp).coerceAtLeast(0L))} XP to ${nextTier.displayName}"
                                } else {
                                    "Max Elite Rank"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = VeloraTextSecondary,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // E. POPULAR GAMES CAROUSEL
        item {
            VeloraSectionHeader(
                title = "Popular Games",
                actionLabel = "View All",
                onActionClick = onViewAllGames
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(games, key = { it.slug }) { game ->
                    PopularGameCard(game = game, onPlay = { onPlayGame(game.slug) })
                }
            }
        }

        // F. LOWER DASHBOARD: Leaderboard Preview + VIP Club Promo + Recent Activity + Achievements
        item {
            VeloraSectionHeader(
                title = "Top Players Podium",
                actionLabel = "Full Board",
                onActionClick = onOpenLeaderboard
            )
            Spacer(Modifier.height(8.dp))
            VeloraCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (leaderboard.isEmpty()) {
                        Text(
                            text = "Play your first game round to appear on the live VELORA leaderboard.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary)
                        )
                    } else {
                        leaderboard.take(3).forEachIndexed { index, entry ->
                            val rankColor = when (index) {
                                0 -> VeloraGold
                                1 -> Color(0xFFD6E0E8)
                                else -> Color(0xFFCD7F32)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "#${index + 1}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = rankColor
                                    ),
                                    modifier = Modifier.width(34.dp)
                                )
                                VeloraAvatarBadge(
                                    avatarId = entry.avatarId,
                                    vipTier = VipTier.fromString(entry.vipLevel),
                                    size = 34.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.username, style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                                    Text(
                                        text = "${entry.xp} XP • ${entry.gamesPlayed} games",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 11.sp)
                                    )
                                }
                                Text(
                                    text = formatCoins(entry.virtualPoints),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = VeloraNeonGreen
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // VIP Club Promo Banner
        item {
            VeloraCard(
                borderColor = VeloraGold.copy(alpha = 0.5f),
                containerColor = Color(0xFF17180F),
                onClick = onOpenVipClub
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    VeloraCrownLogo(size = 42.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "VELORA VIP LOYALTY CLUB",
                            style = MaterialTheme.typography.labelLarge.copy(color = VeloraGold)
                        )
                        Text(
                            text = "Progress from Bronze to Elite through free gameplay. Unlock exclusive profile frames & bonus boosts.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open VIP Club",
                        tint = VeloraGold
                    )
                }
            }
        }

        // Recent Game Activity & Recent Achievements
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                VeloraCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Recent Activity", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                        if (recentSessions.isEmpty()) {
                            Text(
                                "No games played yet. Tap Play Now!",
                                style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary)
                            )
                        } else {
                            recentSessions.take(3).forEach { session ->
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = session.gameName,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (session.netChange >= 0) "+${session.netChange}" else "${session.netChange}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            color = if (session.netChange >= 0) VeloraNeonGreen else VeloraTextMuted
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                VeloraCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Achievements", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                        if (unlockedAchievements.isEmpty()) {
                            Text(
                                "Play rounds to unlock badges & bonus coins.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary)
                            )
                        } else {
                            unlockedAchievements.take(3).forEach { ach ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = VeloraGold, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = ach.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = VeloraWhite),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // G. FOOTER
        item {
            VeloraCard(containerColor = VeloraBgSecondary) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VeloraCrownLogo(size = 24.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("VELORA", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite, letterSpacing = 1.5.sp))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Free Virtual Entertainment Platform • Zero Monetary Value",
                        style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 12.sp)
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FooterLinkButton("About") {
                            footerModalTitle = "About VELORA"
                            footerModalBody = "VELORA is a luxury virtual arcade and social gaming platform built purely for free entertainment. All games run with virtual play coins that cannot be bought, sold, or redeemed."
                        }
                        FooterLinkButton("Help Center", onClick = onOpenSupport)
                        FooterLinkButton("Terms") {
                            footerModalTitle = "Terms of Entertainment"
                            footerModalBody = "Virtual coins on VELORA have zero monetary value, are non-transferable, and exist exclusively within the app for leaderboard progression, missions, and VIP cosmetic ranks."
                        }
                        FooterLinkButton("Privacy") {
                            footerModalTitle = "Privacy Policy"
                            footerModalBody = "VELORA uses Google Sign-In solely to sync your virtual wallet, VIP rank, and game stats. Email addresses are never displayed on public leaderboards."
                        }
                        FooterLinkButton("Responsible Play") {
                            footerModalTitle = "Responsible Entertainment"
                            footerModalBody = "VELORA strictly prohibits real-money wagering, deposits, withdrawals, or cash prizes. Take breaks, enjoy free daily bonuses, and play responsibly for fun."
                        }
                    }
                }
            }
        }
    }

    if (footerModalTitle != null && footerModalBody != null) {
        AlertDialog(
            onDismissRequest = { footerModalTitle = null; footerModalBody = null },
            containerColor = VeloraCardBg,
            titleContentColor = VeloraNeonGreen,
            textContentColor = VeloraTextSecondary,
            title = { Text(footerModalTitle!!) },
            text = { Text(footerModalBody!!) },
            confirmButton = {
                TextButton(onClick = { footerModalTitle = null; footerModalBody = null }) {
                    Text("Close", color = VeloraNeonGreen)
                }
            }
        )
    }
}

@Composable
private fun FooterLinkButton(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(label, style = MaterialTheme.typography.labelMedium.copy(color = VeloraTextSecondary))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroBannerCard(
    tagline: String,
    onPlayNow: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "heroGlow")
    val shift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3600), RepeatMode.Reverse),
        label = "heroShift"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0A160E),
        border = BorderStroke(1.5.dp, VeloraNeonGreen.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(VeloraNeonGreen.copy(alpha = 0.16f + shift * 0.08f), Color.Transparent),
                        center = Offset(size.width * (0.78f - shift * 0.12f), size.height * 0.25f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * (0.78f - shift * 0.12f), size.height * 0.25f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(VeloraGold.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.85f),
                        radius = size.width * 0.45f
                    ),
                    radius = size.width * 0.45f,
                    center = Offset(size.width * 0.18f, size.height * 0.85f)
                )
            }

            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = VeloraNeonGreen.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, VeloraNeonGreen.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "FREE VIRTUAL ENTERTAINMENT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = VeloraNeonGreen,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    VeloraCrownLogo(size = 38.dp)
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "VELORA",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = VeloraWhite,
                        letterSpacing = 2.5.sp
                    )
                )
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = VeloraGold,
                        letterSpacing = 1.2.sp
                    )
                )
                Spacer(Modifier.height(14.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroLabelPill(Icons.Filled.Bolt, "Play Anytime")
                    HeroLabelPill(Icons.Filled.VerifiedUser, "Free Entertainment")
                    HeroLabelPill(Icons.Filled.Star, "VIP Rewards")
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = onPlayNow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VeloraNeonGreen,
                        contentColor = VeloraBgMain
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hero_play_now_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Play Now", style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp))
                }
            }
        }
    }
}

@Composable
private fun HeroLabelPill(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = VeloraCardBg.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, VeloraSurfaceOutline)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = VeloraNeonGreen, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(5.dp))
            Text(text, style = MaterialTheme.typography.labelMedium.copy(color = VeloraWhite))
        }
    }
}

@Composable
private fun PopularGameCard(
    game: GameCatalogItem,
    onPlay: () -> Unit
) {
    VeloraCard(
        borderColor = VeloraNeonGreen.copy(alpha = 0.35f),
        onClick = onPlay,
        modifier = Modifier
            .width(196.dp)
            .testTag("popular_game_${game.slug}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                GameArtworkCanvas(gameSlug = game.slug, modifier = Modifier.fillMaxSize())
                if (game.badge.isNotBlank()) {
                    val badgeColor = when (game.badge.uppercase()) {
                        "HOT" -> VeloraNeonGreen
                        "VIP" -> VeloraGold
                        else -> Color(0xFF38E8FF)
                    }
                    Surface(
                        color = badgeColor,
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = game.badge.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = VeloraBgMain,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = game.title,
                style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = game.description,
                style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 11.sp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(34.dp)
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onPlay,
                border = BorderStroke(1.dp, VeloraNeonGreen),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Play Free", style = MaterialTheme.typography.labelLarge.copy(color = VeloraNeonGreen))
            }
        }
    }
}

private fun remainingSecondsUntilUtcMidnight(): Long {
    val now = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    val midnight = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return ((midnight.timeInMillis - now.timeInMillis) / 1000L).coerceAtLeast(0L)
}

fun formatCountdown(totalSeconds: Long): String {
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}
