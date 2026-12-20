package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LeaderboardEntry
import com.example.data.model.VipTier
import com.example.ui.components.VeloraAvatarBadge
import com.example.ui.components.VeloraCard
import com.example.ui.components.VipBadgeChip
import com.example.ui.components.formatCoins
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite

@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntry>,
    currentUserId: String
) {
    var periodIndex by remember { mutableIntStateOf(3) } // 0=Daily, 1=Weekly, 2=Monthly, 3=All-Time
    var search by remember { mutableStateOf("") }
    var visibleLimit by remember { mutableIntStateOf(15) }

    val periods = listOf("Daily", "Weekly", "Monthly", "All-Time")

    fun pointsForPeriod(e: LeaderboardEntry): Long = when (periodIndex) {
        0 -> e.dailyPoints
        1 -> e.weeklyPoints
        2 -> e.monthlyPoints
        else -> e.virtualPoints
    }

    val sorted = remember(entries, periodIndex) {
        entries.sortedByDescending { pointsForPeriod(it) }
    }
    val myRankIndex = sorted.indexOfFirst { it.userId == currentUserId }
    val myEntry = sorted.getOrNull(myRankIndex)

    val filtered = remember(sorted, search) {
        if (search.isBlank()) sorted else sorted.filter { it.username.contains(search, ignoreCase = true) }
    }
    val paged = filtered.take(visibleLimit)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().background(VeloraBgMain)
    ) {
        item {
            Column {
                Text("Leaderboard", style = MaterialTheme.typography.headlineLarge.copy(color = VeloraWhite))
                Text("Top virtual entertainment champions across VELORA", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(periods) { idx, label ->
                    FilterChip(
                        selected = periodIndex == idx,
                        onClick = { periodIndex = idx; visibleLimit = 15 },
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

        if (myEntry != null) {
            item {
                VeloraCard(borderColor = VeloraNeonGreen.copy(alpha = 0.6f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(
                            "#${myRankIndex + 1}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraNeonGreen),
                            modifier = Modifier.width(52.dp)
                        )
                        VeloraAvatarBadge(myEntry.avatarId, VipTier.fromString(myEntry.vipLevel), size = 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Your Rank (${myEntry.username})", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                            Text("${myEntry.xp} XP", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 12.sp))
                        }
                        Text(
                            formatCoins(pointsForPeriod(myEntry)),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraGold)
                        )
                    }
                }
            }
        }

        // Top 3 Podium
        if (sorted.isNotEmpty() && search.isBlank()) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    sorted.take(3).forEachIndexed { idx, entry ->
                        val podiumColor = when (idx) {
                            0 -> VeloraGold
                            1 -> Color(0xFFD6E0E8)
                            else -> Color(0xFFCD7F32)
                        }
                        VeloraCard(borderColor = podiumColor, modifier = Modifier.weight(1f)) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth().padding(10.dp)
                            ) {
                                Text("#${idx + 1}", style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, color = podiumColor))
                                Spacer(Modifier.height(6.dp))
                                VeloraAvatarBadge(entry.avatarId, VipTier.fromString(entry.vipLevel), size = 42.dp)
                                Spacer(Modifier.height(6.dp))
                                Text(entry.username, style = MaterialTheme.typography.labelLarge.copy(color = VeloraWhite), maxLines = 1)
                                Text(formatCoins(pointsForPeriod(entry)), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraNeonGreen))
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = VeloraTextSecondary) },
                placeholder = { Text("Search players...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VeloraNeonGreen,
                    unfocusedBorderColor = VeloraSurfaceOutline,
                    focusedContainerColor = VeloraCardBg,
                    unfocusedContainerColor = VeloraCardBg,
                    focusedTextColor = VeloraWhite,
                    unfocusedTextColor = VeloraWhite
                ),
                modifier = Modifier.fillMaxWidth().testTag("leaderboard_search_input")
            )
        }

        itemsIndexed(paged, key = { _, e -> e.userId }) { idx, entry ->
            val tier = VipTier.fromString(entry.vipLevel)
            VeloraCard {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Text(
                        "#${idx + 1}",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraTextSecondary),
                        modifier = Modifier.width(38.dp)
                    )
                    VeloraAvatarBadge(entry.avatarId, tier, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(entry.username, style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                            VipBadgeChip(tier)
                        }
                        Text("${entry.xp} XP • ${entry.gamesPlayed} games", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 11.sp))
                    }
                    Text(
                        formatCoins(pointsForPeriod(entry)),
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraNeonGreen)
                    )
                }
            }
        }

        if (filtered.size > paged.size) {
            item {
                OutlinedButton(
                    onClick = { visibleLimit += 15 },
                    border = BorderStroke(1.dp, VeloraNeonGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Load More Players", color = VeloraNeonGreen)
                }
            }
        }
    }
}
