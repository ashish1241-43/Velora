package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Achievement
import com.example.data.model.DailyRewardClaim
import com.example.data.model.Mission
import com.example.data.model.MissionProgress
import com.example.data.model.UnlockedAchievement
import com.example.data.model.VirtualWallet
import com.example.ui.components.VeloraCard
import com.example.ui.components.formatCoins
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraBgSecondary
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraCardElevated
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraNeonGreen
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

@Composable
fun RewardsMissionsScreen(
    initialTab: Int = 0, // 0 = Daily, 1 = Missions, 2 = Achievements
    wallet: VirtualWallet?,
    dailyBaseReward: Long,
    dailyClaims: List<DailyRewardClaim>,
    missions: List<Mission>,
    missionProgressList: List<MissionProgress>,
    achievements: List<Achievement>,
    unlockedAchievements: List<UnlockedAchievement>,
    isBusy: Boolean,
    onClaimDaily: () -> Unit,
    onClaimMission: (Mission) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val todayUtc = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())
    }
    val claimedToday = wallet?.lastDailyClaimDay == todayUtc

    var secondsLeft by remember { mutableLongStateOf(secondsUntilUtcMidnight()) }
    LaunchedEffect(Unit) {
        while (true) {
            secondsLeft = secondsUntilUtcMidnight()
            delay(1000L)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().background(VeloraBgMain)
    ) {
        item {
            Column {
                Text("Rewards & Missions", style = MaterialTheme.typography.headlineLarge.copy(color = VeloraWhite))
                Text("Earn free virtual coins & XP through streaks, challenges & milestones", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Daily Bonus", "Missions", "Achievements").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VeloraNeonGreen,
                            selectedLabelColor = VeloraBgMain,
                            containerColor = VeloraCardBg,
                            labelColor = VeloraTextSecondary
                        )
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    VeloraCard(borderColor = VeloraGold.copy(alpha = 0.55f)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = VeloraGold, modifier = Modifier.size(28.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text("Daily Login Reward", style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite))
                                        Text("Next reset in ${formatCountdown(secondsLeft)}", style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary))
                                    }
                                }
                                Surface(shape = RoundedCornerShape(99.dp), color = VeloraGold.copy(alpha = 0.16f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
                                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = VeloraGold, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${wallet?.dailyStreak ?: 0}d Streak", style = MaterialTheme.typography.labelMedium.copy(color = VeloraGold))
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val currentStreak = wallet?.dailyStreak ?: 0L
                                items((1..7).toList()) { day ->
                                    val completed = day <= currentStreak
                                    val reward = dailyBaseReward + (day - 1) * 100L
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (completed) VeloraNeonGreen.copy(alpha = 0.15f) else VeloraBgSecondary,
                                        border = BorderStroke(1.dp, if (completed) VeloraNeonGreen else VeloraSurfaceOutline)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                            Text("Day $day", style = MaterialTheme.typography.labelSmall.copy(color = if (completed) VeloraNeonGreen else VeloraTextSecondary))
                                            Spacer(Modifier.height(4.dp))
                                            Text("+${formatCoins(reward)}", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraGold))
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            AnimatedVisibility(visible = claimedToday, enter = scaleIn()) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = VeloraNeonGreen, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Today's free reward has been added to your wallet!", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraNeonGreen))
                                }
                            }
                            Button(
                                onClick = onClaimDaily,
                                enabled = !claimedToday && !isBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VeloraGold,
                                    contentColor = VeloraBgMain,
                                    disabledContainerColor = VeloraCardElevated,
                                    disabledContentColor = VeloraTextMuted
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("rewards_claim_daily_button")
                            ) {
                                Text(if (claimedToday) "Already Claimed Today" else "Claim Daily Bonus", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                item { Text("Claim History", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite)) }
                if (dailyClaims.isEmpty()) {
                    item {
                        VeloraCard {
                            Text("Claim your first daily reward above to start your streak.", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary), modifier = Modifier.padding(16.dp))
                        }
                    }
                } else {
                    items(dailyClaims, key = { it.id.ifBlank { it.dayKey } }) { claim ->
                        VeloraCard {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Column {
                                    Text("Streak Day ${claim.streakDay} (${claim.dayKey})", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                                    Text("+${claim.xpAwarded} XP earned", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 12.sp))
                                }
                                Text("+${formatCoins(claim.coinsAwarded)}", style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraNeonGreen))
                            }
                        }
                    }
                }
            }
            1 -> {
                items(missions, key = { it.id }) { mission ->
                    val progress = missionProgressList.firstOrNull { it.missionId == mission.id }
                    val cur = (progress?.progress ?: 0L).coerceAtMost(mission.targetCount)
                    val claimed = progress?.claimed == true
                    val completed = cur >= mission.targetCount
                    VeloraCard(borderColor = if (completed && !claimed) VeloraNeonGreen else VeloraSurfaceOutline) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mission.title, style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                                    Text(mission.description, style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("+${formatCoins(mission.rewardCoins)}", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraNeonGreen))
                                    Text("+${mission.rewardXp} XP", style = MaterialTheme.typography.labelSmall.copy(color = VeloraGold))
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { (cur.toFloat() / mission.targetCount.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f) },
                                color = VeloraNeonGreen,
                                trackColor = VeloraBgSecondary,
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp))
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text("$cur / ${mission.targetCount}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraTextSecondary))
                                Button(
                                    onClick = { onClaimMission(mission) },
                                    enabled = completed && !claimed && !isBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VeloraNeonGreen,
                                        contentColor = VeloraBgMain,
                                        disabledContainerColor = VeloraCardElevated,
                                        disabledContentColor = VeloraTextMuted
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("claim_mission_${mission.id}")
                                ) {
                                    Text(
                                        when {
                                            claimed -> "Claimed"
                                            completed -> "Claim Reward"
                                            else -> "In Progress"
                                        },
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                items(achievements, key = { it.id }) { ach ->
                    val unlocked = unlockedAchievements.any { it.achievementId == ach.id }
                    VeloraCard(borderColor = if (unlocked) VeloraGold else VeloraSurfaceOutline) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Icon(
                                imageVector = if (unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (unlocked) VeloraGold else VeloraTextMuted,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ach.title, style = MaterialTheme.typography.titleMedium.copy(color = if (unlocked) VeloraWhite else VeloraTextSecondary))
                                Text(ach.description, style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 12.sp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text("+${formatCoins(ach.rewardCoins)}", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily, color = if (unlocked) VeloraNeonGreen else VeloraTextMuted))
                                Text(if (unlocked) "UNLOCKED" else "LOCKED", style = MaterialTheme.typography.labelSmall.copy(color = if (unlocked) VeloraGold else VeloraTextMuted, fontSize = 10.sp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun secondsUntilUtcMidnight(): Long {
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
