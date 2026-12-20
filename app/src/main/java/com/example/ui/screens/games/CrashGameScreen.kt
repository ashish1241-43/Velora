package com.example.ui.screens.games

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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.VeloraCard
import com.example.ui.components.formatCoins
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraError
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraInfoCyan
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CrashGameScreen(
    balance: Long,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onBack: () -> Unit,
    onRecordOutcome: suspend (String, String, Long, Long, String, String) -> Result<Long>
) {
    val scope = rememberCoroutineScope()
    var stake by remember { mutableLongStateOf(50L) }
    var autoCashout by remember { mutableDoubleStateOf(2.0) }
    var isRunning by remember { mutableStateOf(false) }
    var crashed by remember { mutableStateOf(false) }
    var cashedOut by remember { mutableStateOf(false) }
    var currentMultiplier by remember { mutableDoubleStateOf(1.0) }
    var activeJob by remember { mutableStateOf<Job?>(null) }
    val curvePoints = remember { mutableStateListOf(1.0) }
    val history = remember { mutableStateListOf<Double>() }
    var resultState by remember { mutableStateOf<Pair<String, String>?>(null) }

    fun sampleCrashPoint(): Double {
        val u = Random.nextDouble(0.03, 0.99)
        return (0.96 / u).coerceIn(1.05, 18.0)
    }

    fun cashOutNow() {
        if (!isRunning || crashed || cashedOut) return
        cashedOut = true
        isRunning = false
        activeJob?.cancel()
        val mult = currentMultiplier
        val payout = (stake * mult).toLong()
        val msg = String.format(Locale.US, "Cashed out at %.2fx — Won %s coins!", mult, formatCoins(payout))
        resultState = "WIN" to msg
        history.add(0, mult)
        if (history.size > 10) history.removeAt(history.lastIndex)
        scope.launch {
            onRecordOutcome("crash", "Crash Velocity", stake, payout, "WIN", msg)
        }
    }

    fun startRound() {
        if (isRunning || balance < stake) return
        activeJob?.cancel()
        crashed = false
        cashedOut = false
        isRunning = true
        currentMultiplier = 1.0
        curvePoints.clear()
        curvePoints.add(1.0)
        resultState = null
        val crashPoint = sampleCrashPoint()

        activeJob = scope.launch {
            while (currentMultiplier < crashPoint && isRunning) {
                delay(70L)
                val step = 0.03 + (currentMultiplier - 1.0) * 0.045
                currentMultiplier = (currentMultiplier + step).coerceAtMost(crashPoint)
                curvePoints.add(currentMultiplier)

                if (autoCashout > 1.05 && currentMultiplier >= autoCashout) {
                    cashOutNow()
                    return@launch
                }
            }
            if (isRunning && !cashedOut) {
                isRunning = false
                crashed = true
                history.add(0, crashPoint)
                if (history.size > 10) history.removeAt(history.lastIndex)
                val msg = String.format(Locale.US, "CRASHED at %.2fx!", crashPoint)
                resultState = "LOSS" to msg
                onRecordOutcome("crash", "Crash Velocity", stake, 0L, "LOSS", msg)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(VeloraBgMain)) {
        GameTopBar("Crash Velocity", balance, soundEnabled, onToggleSound, onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                VeloraCard(borderColor = if (crashed) VeloraError else VeloraInfoCyan.copy(alpha = 0.6f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .padding(14.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            // Grid lines
                            for (i in 1..3) {
                                val y = h * i / 4f
                                drawLine(VeloraSurfaceOutline.copy(alpha = 0.45f), Offset(0f, y), Offset(w, y), 1.5f)
                            }
                            if (curvePoints.size > 1) {
                                val maxY = (curvePoints.maxOrNull() ?: 2.0).coerceAtLeast(2.2)
                                val path = Path()
                                curvePoints.forEachIndexed { idx, v ->
                                    val x = (idx.toFloat() / (curvePoints.size - 1).coerceAtLeast(1)) * w * 0.92f
                                    val normY = ((v - 1.0) / (maxY - 1.0)).toFloat().coerceIn(0f, 1f)
                                    val y = h - normY * (h * 0.85f) - h * 0.06f
                                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                val lineColor = if (crashed) VeloraError else VeloraNeonGreen
                                drawPath(path, color = lineColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.2fx", currentMultiplier),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = when {
                                        crashed -> VeloraError
                                        cashedOut -> VeloraGold
                                        else -> VeloraNeonGreen
                                    },
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = when {
                                    crashed -> "CRASHED"
                                    cashedOut -> "CASHED OUT"
                                    isRunning -> "CLIMBING..."
                                    else -> "READY FOR LAUNCH"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (crashed) VeloraError else VeloraTextSecondary
                                )
                            )
                        }
                    }
                }
            }

            if (resultState != null) {
                item { GameResultBanner(resultState!!.first, resultState!!.second) }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("AUTO-CASHOUT TARGET", style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1.5, 2.0, 3.0, 5.0, 0.0).forEach { target ->
                            FilterChip(
                                selected = autoCashout == target,
                                onClick = { if (!isRunning) autoCashout = target },
                                label = { Text(if (target == 0.0) "Manual" else "${target}x") },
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

            item { StakeSelectorRow(stake, balance, enabled = !isRunning, onSelectStake = { stake = it }) }

            item {
                if (isRunning) {
                    Button(
                        onClick = { cashOutNow() },
                        colors = ButtonDefaults.buttonColors(containerColor = VeloraGold, contentColor = VeloraBgMain),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("crash_cashout_button")
                    ) {
                        val liveVal = (stake * currentMultiplier).toLong()
                        Text(
                            String.format(Locale.US, "CASH OUT %s COINS (%.2fx)", formatCoins(liveVal), currentMultiplier),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    Button(
                        onClick = { startRound() },
                        enabled = balance >= stake,
                        colors = ButtonDefaults.buttonColors(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("crash_start_button")
                    ) {
                        Text("Launch Simulation (${formatCoins(stake)})", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (history.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Recent Rounds", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            history.forEach { mult ->
                                val color = if (mult >= 2.0) VeloraNeonGreen else VeloraError
                                Surface(shape = RoundedCornerShape(8.dp), color = color.copy(alpha = 0.16f), border = BorderStroke(1.dp, color.copy(alpha = 0.5f))) {
                                    Text(
                                        String.format(Locale.US, "%.2fx", mult),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = color),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
