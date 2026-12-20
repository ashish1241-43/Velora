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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.VeloraCard
import com.example.ui.components.formatCoins
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite
import kotlinx.coroutines.launch

private data class PokerCard(val rankVal: Int, val rank: String, val suit: String, val isRed: Boolean)

private fun pokerDeck(): MutableList<PokerCard> {
    val suits = listOf("S" to false, "H" to true, "D" to true, "C" to false)
    val ranks = listOf(
        2 to "2", 3 to "3", 4 to "4", 5 to "5", 6 to "6", 7 to "7", 8 to "8",
        9 to "9", 10 to "10", 11 to "J", 12 to "Q", 13 to "K", 14 to "A"
    )
    return suits.flatMap { (s, r) -> ranks.map { (v, lbl) -> PokerCard(v, lbl, s, r) } }
        .shuffled().toMutableList()
}

private fun evaluatePokerHand(cards: List<PokerCard>): Pair<String, Int> {
    if (cards.size != 5) return "No Hand" to 0
    val sorted = cards.map { it.rankVal }.sorted()
    val isFlush = cards.map { it.suit }.distinct().size == 1
    val isNormalStraight = sorted.zipWithNext().all { (a, b) -> b - a == 1 }
    val isWheelStraight = sorted == listOf(2, 3, 4, 5, 14)
    val isStraight = isNormalStraight || isWheelStraight
    val counts = cards.groupingBy { it.rankVal }.eachCount()
    val freq = counts.values.sortedDescending()

    return when {
        isFlush && sorted == listOf(10, 11, 12, 13, 14) -> "Royal Flush" to 250
        isFlush && isStraight -> "Straight Flush" to 50
        freq.firstOrNull() == 4 -> "Four of a Kind" to 25
        freq == listOf(3, 2) -> "Full House" to 9
        isFlush -> "Flush" to 6
        isStraight -> "Straight" to 4
        freq.firstOrNull() == 3 -> "Three of a Kind" to 3
        freq.count { it == 2 } == 2 -> "Two Pair" to 2
        counts.any { (rank, cnt) -> cnt == 2 && rank >= 11 } -> "Jacks or Better" to 1
        else -> "High Card (No Payout)" to 0
    }
}

@Composable
fun VideoPokerGameScreen(
    balance: Long,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onBack: () -> Unit,
    onRecordOutcome: suspend (String, String, Long, Long, String, String) -> Result<Long>
) {
    val scope = rememberCoroutineScope()
    var stake by remember { mutableLongStateOf(50L) }
    var deck by remember { mutableStateOf(pokerDeck()) }
    val hand = remember { mutableStateListOf<PokerCard>() }
    val held = remember { mutableStateListOf(false, false, false, false, false) }
    var canDraw by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }
    var resultState by remember { mutableStateOf<Pair<String, String>?>(null) }

    fun deal() {
        if (isBusy || balance < stake) return
        deck = pokerDeck()
        hand.clear()
        repeat(5) { i ->
            hand.add(deck.removeAt(0))
            held[i] = false
        }
        resultState = null
        canDraw = true
    }

    fun draw() {
        if (!canDraw || isBusy) return
        for (i in 0 until 5) {
            if (!held[i]) {
                hand[i] = deck.removeAt(0)
            }
        }
        canDraw = false
        val (handName, mult) = evaluatePokerHand(hand)
        val payout = stake * mult
        val outcome = when {
            mult > 1 -> "WIN"
            mult == 1 -> "DRAW"
            else -> "LOSS"
        }
        val msg = "$handName — " + if (payout > 0L) "Won ${formatCoins(payout)} coins ($mult x)!" else "No winning hand."
        resultState = outcome to msg
        scope.launch {
            isBusy = true
            onRecordOutcome("video_poker", "Jacks or Better", stake, payout, outcome, msg)
            isBusy = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(VeloraBgMain)) {
        GameTopBar("Jacks or Better Poker", balance, soundEnabled, onToggleSound, onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                VeloraCard(borderColor = VeloraNeonGreen.copy(alpha = 0.5f)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(14.dp)
                    ) {
                        Text(
                            text = if (canDraw) "TAP CARDS TO HOLD, THEN DRAW" else "5-CARD DRAW POKER",
                            style = MaterialTheme.typography.labelSmall.copy(color = VeloraGold)
                        )
                        Spacer(Modifier.height(14.dp))
                        if (hand.isEmpty()) {
                            Text("Tap Deal 5 Cards to start", style = MaterialTheme.typography.bodyLarge.copy(color = VeloraTextSecondary), modifier = Modifier.padding(vertical = 28.dp))
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                hand.forEachIndexed { idx, card ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        CardTile(
                                            card = PlayingCard(card.rank, card.suit, card.rankVal, card.isRed),
                                            hidden = false,
                                            held = held[idx],
                                            onClick = if (canDraw) { { held[idx] = !held[idx] } } else null
                                        )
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

            if (!canDraw) {
                item { StakeSelectorRow(stake, balance, enabled = !isBusy, onSelectStake = { stake = it }) }
                item {
                    Button(
                        onClick = { deal() },
                        enabled = !isBusy && balance >= stake,
                        colors = ButtonDefaults.buttonColors(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("poker_deal_button")
                    ) {
                        Text("Deal 5 Cards (${formatCoins(stake)})", style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                item {
                    Button(
                        onClick = { draw() },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = VeloraGold, contentColor = VeloraBgMain),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("poker_draw_button")
                    ) {
                        Text("Draw Replacement Cards", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            item {
                VeloraCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Payout Multipliers", style = MaterialTheme.typography.titleMedium.copy(color = VeloraGold))
                        listOf(
                            "Royal Flush" to "250x",
                            "Straight Flush" to "50x",
                            "Four of a Kind" to "25x",
                            "Full House" to "9x",
                            "Flush / Straight" to "6x / 4x",
                            "Three of a Kind / Two Pair / Jacks+" to "3x / 2x / 1x"
                        ).forEach { (h, m) ->
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(h, style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
                                Text(m, style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraWhite))
                            }
                        }
                    }
                }
            }
        }
    }
}
