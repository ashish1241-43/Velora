package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.VeloraCard
import com.example.ui.components.formatCoins
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraBgSecondary
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraInfoCyan
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraPurpleAccent
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private data class SlotSymbol(val code: String, val label: String, val multiplier3: Int, val color: Color)

private val slotSymbols = listOf(
    SlotSymbol("777", "TRIPLE 7", 15, VeloraNeonGreen),
    SlotSymbol("CRN", "CROWN", 10, VeloraGold),
    SlotSymbol("GEM", "DIAMOND", 7, VeloraInfoCyan),
    SlotSymbol("BEL", "BELL", 5, Color(0xFFFFA94D)),
    SlotSymbol("STR", "STAR", 4, VeloraPurpleAccent),
    SlotSymbol("CLV", "CLOVER", 3, Color(0xFF4ADE80))
)

@Composable
fun SlotsGameScreen(
    balance: Long,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onBack: () -> Unit,
    onRecordOutcome: suspend (gameId: String, gameName: String, stake: Long, payout: Long, outcome: String, summary: String) -> Result<Long>
) {
    val scope = rememberCoroutineScope()
    var reelCount by remember { mutableIntStateOf(3) }
    var stake by remember { mutableLongStateOf(50L) }
    var isSpinning by remember { mutableStateOf(false) }
    val reels = remember { mutableStateListOf(0, 1, 2, 0, 1) }
    var resultState by remember { mutableStateOf<Pair<String, String>?>(null) }
    val spinHistory = remember { mutableStateListOf<String>() }

    fun spin() {
        if (isSpinning || balance < stake) return
        scope.launch {
            isSpinning = true
            resultState = null
            repeat(12) {
                for (i in 0 until 5) {
                    reels[i] = Random.nextInt(slotSymbols.size)
                }
                delay(70L)
            }
            val activeReels = (0 until reelCount).map { reels[it] }
            val counts = activeReels.groupingBy { it }.eachCount()
            val maxMatch = counts.maxByOrNull { it.value }
            val matchedSymbol = slotSymbols[maxMatch?.key ?: 0]
            val matchQty = maxMatch?.value ?: 1

            val payout = when {
                reelCount == 3 && matchQty == 3 -> stake * matchedSymbol.multiplier3
                reelCount == 3 && matchQty == 2 -> stake * 2
                reelCount == 5 && matchQty == 5 -> stake * matchedSymbol.multiplier3 * 2
                reelCount == 5 && matchQty == 4 -> stake * matchedSymbol.multiplier3
                reelCount == 5 && matchQty == 3 -> stake * 3
                reelCount == 5 && matchQty == 2 -> (stake * 12) / 10
                else -> 0L
            }
            val outcome = if (payout > stake) "WIN" else if (payout == stake) "DRAW" else "LOSS"
            val comboText = activeReels.joinToString(" | ") { slotSymbols[it].code }
            val msg = if (payout > 0L) {
                "$comboText — Won ${formatCoins(payout)} coins!"
            } else {
                "$comboText — No payline match. Try again!"
            }
            onRecordOutcome("slots", "Neon Crown Slots", stake, payout, outcome, msg)
            resultState = outcome to msg
            spinHistory.add(0, msg)
            if (spinHistory.size > 10) spinHistory.removeAt(spinHistory.lastIndex)
            isSpinning = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VeloraBgMain)
    ) {
        GameTopBar("Neon Crown Slots", balance, soundEnabled, onToggleSound, onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(3, 5).forEach { mode ->
                        FilterChip(
                            selected = reelCount == mode,
                            onClick = { if (!isSpinning) reelCount = mode },
                            label = { Text("$mode-Reel Mode") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VeloraGold,
                                selectedLabelColor = VeloraBgMain,
                                containerColor = VeloraCardBg,
                                labelColor = VeloraWhite
                            )
                        )
                    }
                }
            }

            item {
                VeloraCard(borderColor = VeloraNeonGreen.copy(alpha = 0.6f)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            "VELORA PAYLINE",
                            style = MaterialTheme.typography.labelSmall.copy(color = VeloraGold, letterSpacing = 1.5.sp)
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (i in 0 until reelCount) {
                                val sym = slotSymbols[reels[i]]
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = VeloraBgSecondary,
                                    border = BorderStroke(1.5.dp, sym.color.copy(alpha = 0.75f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(104.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = sym.code,
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    color = sym.color,
                                                    fontSize = if (reelCount == 5) 18.sp else 24.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = sym.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = VeloraTextSecondary,
                                                    fontSize = 9.sp
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (resultState != null) {
                item { GameResultBanner(resultState!!.first, resultState!!.second) }
            }

            item {
                StakeSelectorRow(
                    selectedStake = stake,
                    balance = balance,
                    enabled = !isSpinning,
                    onSelectStake = { stake = it }
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { spin() },
                        enabled = !isSpinning && balance >= stake,
                        colors = ButtonDefaults.buttonColors(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("slots_spin_button")
                    ) {
                        Text(if (isSpinning) "Spinning..." else "Spin (${formatCoins(stake)})", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = {
                            if (!isSpinning) {
                                resultState = null
                                for (i in 0 until 5) reels[i] = i % slotSymbols.size
                            }
                        },
                        border = BorderStroke(1.dp, VeloraSurfaceOutline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("New Game", color = VeloraWhite)
                    }
                }
            }

            item {
                VeloraCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Paytable (3-Match Base)", style = MaterialTheme.typography.titleMedium.copy(color = VeloraGold))
                        slotSymbols.forEach { s ->
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("${s.code} • ${s.label}", style = MaterialTheme.typography.bodyMedium.copy(color = s.color))
                                Text("${s.multiplier3}x", style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraWhite))
                            }
                        }
                    }
                }
            }

            if (spinHistory.isNotEmpty()) {
                item {
                    Text("Spin History", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                }
                items(spinHistory) { entry ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = VeloraCardBg,
                        border = BorderStroke(1.dp, VeloraSurfaceOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(entry, style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary), modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }
    }
}
