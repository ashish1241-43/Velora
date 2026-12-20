package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.data.model.VipLevel
import com.example.data.model.VipTier
import com.example.ui.components.VeloraAvatarBadge
import com.example.ui.components.VeloraCard
import com.example.ui.components.VipBadgeChip
import com.example.ui.components.formatCoins
import com.example.ui.components.vipColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraBgSecondary
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite

@Composable
fun VipClubScreen(
    profile: UserProfile?,
    vipLevels: List<VipLevel>
) {
    val currentTier = VipTier.fromString(profile?.vipLevel ?: "BRONZE")
    val nextTier = VipTier.nextTier(currentTier)
    val xp = profile?.xp ?: 0L

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().background(VeloraBgMain)
    ) {
        item {
            Column {
                Text("VIP Loyalty Club", style = MaterialTheme.typography.headlineLarge.copy(color = VeloraWhite))
                Text("6 virtual tiers earned strictly through free gameplay & activity", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
            }
        }

        item {
            VeloraCard(borderColor = vipColor(currentTier)) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VeloraAvatarBadge(
                            avatarId = profile?.avatarId ?: "crown",
                            vipTier = currentTier,
                            size = 56.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            VipBadgeChip(tier = currentTier)
                            Spacer(Modifier.height(6.dp))
                            Text(profile?.username ?: "Player", style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite))
                            Text("${formatCoins(xp)} Total XP", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraGold))
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    val progress = if (nextTier == null) 1f else {
                        val span = (nextTier.minXp - currentTier.minXp).coerceAtLeast(1L)
                        ((xp - currentTier.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = vipColor(currentTier),
                        trackColor = VeloraBgSecondary,
                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(99.dp))
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (nextTier != null) "${formatCoins((nextTier.minXp - xp).coerceAtLeast(0L))} XP needed to reach ${nextTier.displayName}" else "You have reached the highest VELORA Elite tier!",
                        style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary)
                    )
                }
            }
        }

        items(vipLevels, key = { it.levelId }) { level ->
            val tier = VipTier.fromString(level.levelId)
            val unlocked = currentTier.rank >= tier.rank
            val isCurrent = currentTier == tier
            val accent = vipColor(tier)

            VeloraCard(borderColor = if (isCurrent) accent else if (unlocked) accent.copy(alpha = 0.45f) else VeloraSurfaceOutline) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accent.copy(alpha = 0.16f)
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.Star,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${level.rank}. ${level.name}", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                            if (isCurrent) {
                                Surface(shape = RoundedCornerShape(99.dp), color = VeloraNeonGreen) {
                                    Text("CURRENT", style = MaterialTheme.typography.labelSmall.copy(color = VeloraBgMain), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(level.perkSummary, style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
                        Spacer(Modifier.height(4.dp))
                        Text("Requires ${formatCoins(level.minXp)} XP", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = accent))
                    }
                }
            }
        }
    }
}
