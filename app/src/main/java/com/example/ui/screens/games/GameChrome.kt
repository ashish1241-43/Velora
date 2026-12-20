package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.VeloraCoinIcon
import com.example.ui.components.formatCoins
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraBgSecondary
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraError
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite

@Composable
fun GameTopBar(
    title: String,
    balance: Long,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onBack: () -> Unit
) {
    Surface(
        color = VeloraBgSecondary,
        border = BorderStroke(1.dp, VeloraSurfaceOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("game_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to games",
                        tint = VeloraWhite
                    )
                }
                Text(title, style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = VeloraCardBg,
                    border = BorderStroke(1.dp, VeloraNeonGreen.copy(alpha = 0.45f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        VeloraCoinIcon(size = 16.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = formatCoins(balance),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = VeloraNeonGreen
                            )
                        )
                    }
                }
                IconButton(onClick = onToggleSound, modifier = Modifier.testTag("game_sound_toggle")) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = if (soundEnabled) "Mute sound" else "Enable sound",
                        tint = if (soundEnabled) VeloraNeonGreen else VeloraTextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StakeSelectorRow(
    selectedStake: Long,
    balance: Long,
    enabled: Boolean,
    stakes: List<Long> = listOf(25L, 50L, 100L, 250L, 500L, 1000L),
    onSelectStake: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            "VIRTUAL PLAY STAKE",
            style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            stakes.forEach { amt ->
                val isSelected = selectedStake == amt
                FilterChip(
                    selected = isSelected,
                    onClick = { if (enabled) onSelectStake(amt) },
                    enabled = enabled && balance >= amt,
                    label = {
                        Text(
                            formatCoins(amt),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VeloraNeonGreen,
                        selectedLabelColor = VeloraBgMain,
                        containerColor = VeloraCardBg,
                        labelColor = VeloraWhite
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = enabled,
                        selected = isSelected,
                        borderColor = VeloraSurfaceOutline
                    )
                )
            }
        }
    }
}

@Composable
fun GameResultBanner(
    outcome: String,
    message: String
) {
    val (bg, border, textColor) = when (outcome) {
        "WIN" -> Triple(VeloraNeonGreen.copy(alpha = 0.14f), VeloraNeonGreen, VeloraNeonGreen)
        "DRAW" -> Triple(VeloraGold.copy(alpha = 0.14f), VeloraGold, VeloraGold)
        else -> Triple(VeloraError.copy(alpha = 0.12f), VeloraError.copy(alpha = 0.6f), VeloraError)
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium.copy(color = textColor),
            modifier = Modifier
                .background(bg)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        )
    }
}
