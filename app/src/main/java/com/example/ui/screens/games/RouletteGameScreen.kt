package com.example.ui.screens.games

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.VeloraCard
import com.example.ui.components.formatCoins
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraError
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraPrimaryGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val redNumbers = setOf(1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36)

enum class RouletteBetType(val label: String) {
    RED("Red (2x)"),
    BLACK("Black (2x)"),
    EVEN("Even (2x)"),
    ODD("Odd (2x)"),
    STRAIGHT("Number 0–36 (36x)")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RouletteGameScreen(
    balance: Long,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onBack: () -> Unit,
    onRecordOutcome: suspend (String, String, Long, Long, String, String) -> Result<Long>
) {
    val scope = rememberCoroutineScope()
    val wheelRotation = remember { Animatable(0f) }
    var stake by remember { mutableLongStateOf(50L) }
    var betType by remember { mutableStateOf(RouletteBetType.RED) }
    var selectedNumber by remember { mutableIntStateOf(7) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastNumber by remember { mutableStateOf<Int?>(null) }
    var resultState by remember { mutableStateOf<Pair<String, String>?>(null) }
    val history = remember { mutableStateListOf<Int>() }

    fun spinWheel() {
        if (isSpinning || balance < stake) return
        scope.launch {
            isSpinning = true
            resultState = null
            val rolled = Random.nextInt(0, 37)
            val targetAngle = wheelRotation.value + 1440f + (rolled * (360f / 37f))
            wheelRotation.animateTo(
                targetValue = targetAngle,
                animationSpec = tween(durationMillis = 2100, easing = FastOutSlowInEasing)
            )
            lastNumber = rolled
            history.add(0, rolled)
            if (history.size > 12) history.removeAt(history.lastIndex)

            val isRed = rolled in redNumbers
            val isBlack = rolled != 0 && !isRed
            val won = when (betType) {
                RouletteBetType.RED -> isRed
                RouletteBetType.BLACK -> isBlack
                RouletteBetType.EVEN -> rolled != 0 && rolled % 2 == 0
                RouletteBetType.ODD -> rolled % 2 == 1
                RouletteBetType.STRAIGHT -> rolled == selectedNumber
            }
            val multiplier = if (betType == RouletteBetType.STRAIGHT) 36L else 2L
            val payout = if (won) stake * multiplier else 0L
            val colorLabel = when {
                rolled == 0 -> "GREEN"
                isRed -> "RED"
                else -> "BLACK"
            }
            val outcome = if (won) "WIN" else "LOSS"
            val msg = "Landed on $rolled ($colorLabel) — " +
                if (won) "Won ${formatCoins(payout)} coins!" else "Better luck next spin."
            onRecordOutcome("roulette", "Emerald Roulette", stake, payout, outcome, msg)
            resultState = outcome to msg
            isSpinning = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(VeloraBgMain)) {
        GameTopBar("Emerald Roulette", balance, soundEnabled, onToggleSound, onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                VeloraCard(borderColor = VeloraGold.copy(alpha = 0.5f)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(210.dp)) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val r = size.minDimension / 2f
                                val center = Offset(size.width / 2f, size.height / 2f)
                                rotate(wheelRotation.value, pivot = center) {
                                    val slice = 360f / 37f
                                    for (n in 0..36) {
                                        val segColor = when {
                                            n == 0 -> VeloraPrimaryGreen
                                            n in redNumbers -> Color(0xFFD9304F)
                                            else -> Color(0xFF141A16)
                                        }
                                        drawArc(
                                            color = segColor,
                                            startAngle = n * slice - 90f,
                                            sweepAngle = slice,
                                            useCenter = true,
                                            topLeft = Offset(center.x - r, center.y - r),
                                            size = Size(r * 2, r * 2)
                                        )
                                    }
                                    drawCircle(color = VeloraGold, radius = r, center = center, style = Stroke(width = 6f))
                                    val rad = Math.toRadians((-90.0))
                                    drawCircle(
                                        color = VeloraWhite,
                                        radius = 8f,
                                        center = Offset(
                                            center.x + (r * 0.72f * cos(rad)).toFloat(),
                                            center.y + (r * 0.72f * sin(rad)).toFloat()
                                        )
                                    )
                                }
                                drawCircle(color = VeloraBgMain, radius = r * 0.34f, center = center)
                                drawCircle(color = VeloraGold, radius = r * 0.34f, center = center, style = Stroke(width = 4f))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = lastNumber?.toString() ?: "--",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = VeloraGold
                                    )
                                )
                                Text("0–36", style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary))
                            }
                        }
                    }
                }
            }

            if (resultState != null) {
                item { GameResultBanner(resultState!!.first, resultState!!.second) }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SELECT PREDICTION", style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        RouletteBetType.entries.forEach { type ->
                            FilterChip(
                                selected = betType == type,
                                onClick = { if (!isSpinning) betType = type },
                                label = { Text(type.label) },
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
            }

            if (betType == RouletteBetType.STRAIGHT) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("PICK NUMBER (0–36)", style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (n in 0..36) {
                                val bg = when {
                                    n == selectedNumber -> VeloraNeonGreen
                                    n == 0 -> VeloraPrimaryGreen.copy(alpha = 0.25f)
                                    n in redNumbers -> VeloraError.copy(alpha = 0.22f)
                                    else -> VeloraCardBg
                                }
                                Surface(
                                    onClick = { if (!isSpinning) selectedNumber = n },
                                    shape = RoundedCornerShape(8.dp),
                                    color = bg,
                                    border = BorderStroke(1.dp, if (n == selectedNumber) VeloraNeonGreen else VeloraSurfaceOutline)
                                ) {
                                    Text(
                                        text = n.toString(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            color = if (n == selectedNumber) VeloraBgMain else VeloraWhite
                                        ),
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                StakeSelectorRow(stake, balance, enabled = !isSpinning, onSelectStake = { stake = it })
            }

            item {
                Button(
                    onClick = { spinWheel() },
                    enabled = !isSpinning && balance >= stake,
                    colors = ButtonDefaults.buttonColors(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("roulette_spin_button")
                ) {
                    Text(if (isSpinning) "Wheel Spinning..." else "Spin Wheel (${formatCoins(stake)})", style = MaterialTheme.typography.labelLarge)
                }
            }

            if (history.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Recent Numbers", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            history.forEach { n ->
                                val c = when {
                                    n == 0 -> VeloraPrimaryGreen
                                    n in redNumbers -> VeloraError
                                    else -> VeloraSurfaceOutline
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = c.copy(alpha = 0.25f), border = BorderStroke(1.dp, c)) {
                                    Text(n.toString(), style = MaterialTheme.typography.labelMedium.copy(color = VeloraWhite), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
