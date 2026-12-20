package com.example.ui.screens.games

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun DiceGameScreen(
    balance: Long,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onBack: () -> Unit,
    onRecordOutcome: suspend (String, String, Long, Long, String, String) -> Result<Long>
) {
    val scope = rememberCoroutineScope()
    var stake by remember { mutableLongStateOf(50L) }
    var target by remember { mutableFloatStateOf(50f) }
    var rollOver by remember { mutableStateOf(true) }
    var currentRoll by remember { mutableIntStateOf(50) }
    var isRolling by remember { mutableStateOf(false) }
    var resultState by remember { mutableStateOf<Pair<String, String>?>(null) }
    val history = remember { mutableStateListOf<String>() }

    val targetInt = target.roundToInt().coerceIn(5, 95)
    val winChance = if (rollOver) (100 - targetInt) else targetInt
    val multiplier = (98.0 / winChance.toDouble()).coerceIn(1.02, 19.6)

    fun rollDice() {
        if (isRolling || balance < stake) return
        scope.launch {
            isRolling = true
            resultState = null
            repeat(8) {
                currentRoll = Random.nextInt(1, 101)
                delay(55L)
            }
            val finalRoll = Random.nextInt(1, 101)
            currentRoll = finalRoll
            val won = if (rollOver) finalRoll > targetInt else finalRoll < targetInt
            val payout = if (won) (stake * multiplier).toLong() else 0L
            val outcome = if (won) "WIN" else "LOSS"
            val msg = "Rolled $finalRoll (${if (rollOver) ">$targetInt" else "<$targetInt"}) — " +
                if (won) "Won ${formatCoins(payout)} coins!" else "Missed target."
            onRecordOutcome("dice", "Cyber Dice Roll", stake, payout, outcome, msg)
            resultState = outcome to msg
            history.add(0, msg)
            if (history.size > 10) history.removeAt(history.lastIndex)
            isRolling = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(VeloraBgMain)) {
        GameTopBar("Cyber Dice Roll", balance, soundEnabled, onToggleSound, onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                VeloraCard(borderColor = VeloraNeonGreen.copy(alpha = 0.5f)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(22.dp)
                    ) {
                        Text("D100 CYBER ROLL", style = MaterialTheme.typography.labelSmall.copy(color = VeloraGold))
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = VeloraBgSecondary,
                            border = BorderStroke(2.dp, VeloraNeonGreen),
                            modifier = Modifier.padding(horizontal = 24.dp)
                        ) {
                            Text(
                                text = currentRoll.toString(),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = VeloraNeonGreen,
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 36.dp, vertical = 18.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("WIN CHANCE", style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary))
                                Text("$winChance%", style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraWhite))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("MULTIPLIER", style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary))
                                Text(String.format(Locale.US, "%.2fx", multiplier), style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraGold))
                            }
                        }
                    }
                }
            }

            if (resultState != null) {
                item { GameResultBanner(resultState!!.first, resultState!!.second) }
            }

            item {
                VeloraCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = rollOver,
                                onClick = { if (!isRolling) rollOver = true },
                                label = { Text("Roll Over $targetInt") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VeloraNeonGreen,
                                    selectedLabelColor = VeloraBgMain,
                                    containerColor = VeloraCardBg,
                                    labelColor = VeloraWhite
                                )
                            )
                            FilterChip(
                                selected = !rollOver,
                                onClick = { if (!isRolling) rollOver = false },
                                label = { Text("Roll Under $targetInt") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VeloraGold,
                                    selectedLabelColor = VeloraBgMain,
                                    containerColor = VeloraCardBg,
                                    labelColor = VeloraWhite
                                )
                            )
                        }
                        Slider(
                            value = target,
                            onValueChange = { if (!isRolling) target = it },
                            valueRange = 5f..95f,
                            colors = SliderDefaults.colors(
                                thumbColor = VeloraNeonGreen,
                                activeTrackColor = VeloraNeonGreen,
                                inactiveTrackColor = VeloraSurfaceOutline
                            )
                        )
                    }
                }
            }

            item { StakeSelectorRow(stake, balance, enabled = !isRolling, onSelectStake = { stake = it }) }

            item {
                Button(
                    onClick = { rollDice() },
                    enabled = !isRolling && balance >= stake,
                    colors = ButtonDefaults.buttonColors(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("dice_roll_button")
                ) {
                    Text(if (isRolling) "Rolling..." else "Roll Dice (${formatCoins(stake)})", style = MaterialTheme.typography.labelLarge)
                }
            }

            if (history.isNotEmpty()) {
                item { Text("Roll History", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite)) }
                items(history) { h ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = VeloraCardBg,
                        border = BorderStroke(1.dp, VeloraSurfaceOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(h, style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary), modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }
    }
}
