package com.example.ui.screens.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.VeloraCard
import com.example.ui.components.formatCoins
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraCardElevated
import com.example.ui.theme.VeloraError
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class PlayingCard(val rank: String, val suit: String, val value: Int, val isRed: Boolean)

private fun createShuffledDeck(): MutableList<PlayingCard> {
    val suits = listOf("S" to false, "H" to true, "D" to true, "C" to false)
    val ranks = listOf(
        "A" to 11, "2" to 2, "3" to 3, "4" to 4, "5" to 5, "6" to 6,
        "7" to 7, "8" to 8, "9" to 9, "10" to 10, "J" to 10, "Q" to 10, "K" to 10
    )
    return suits.flatMap { (s, red) ->
        ranks.map { (r, v) -> PlayingCard(r, s, v, red) }
    }.shuffled().toMutableList()
}

private fun handScore(cards: List<PlayingCard>): Int {
    var total = cards.sumOf { it.value }
    var aces = cards.count { it.rank == "A" }
    while (total > 21 && aces > 0) {
        total -= 10
        aces--
    }
    return total
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlackjackGameScreen(
    balance: Long,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onBack: () -> Unit,
    onRecordOutcome: suspend (String, String, Long, Long, String, String) -> Result<Long>
) {
    val scope = rememberCoroutineScope()
    var stake by remember { mutableLongStateOf(50L) }
    var deck by remember { mutableStateOf(createShuffledDeck()) }
    val playerHand = remember { mutableStateListOf<PlayingCard>() }
    val dealerHand = remember { mutableStateListOf<PlayingCard>() }
    var roundActive by remember { mutableStateOf(false) }
    var revealDealer by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }
    var resultState by remember { mutableStateOf<Pair<String, String>?>(null) }

    fun finishRound(effectiveStake: Long, outcome: String, payout: Long, msg: String) {
        roundActive = false
        revealDealer = true
        resultState = outcome to msg
        scope.launch {
            isBusy = true
            onRecordOutcome("blackjack", "VIP Blackjack 21", effectiveStake, payout, outcome, msg)
            isBusy = false
        }
    }

    fun dealNewRound() {
        if (isBusy || balance < stake) return
        deck = createShuffledDeck()
        playerHand.clear()
        dealerHand.clear()
        resultState = null
        revealDealer = false
        playerHand.add(deck.removeAt(0))
        dealerHand.add(deck.removeAt(0))
        playerHand.add(deck.removeAt(0))
        dealerHand.add(deck.removeAt(0))
        roundActive = true

        if (handScore(playerHand) == 21) {
            val payout = (stake * 25L) / 10L
            finishRound(stake, "WIN", payout, "Blackjack 21! Won ${formatCoins(payout)} coins!")
        }
    }

    fun hit() {
        if (!roundActive || isBusy) return
        playerHand.add(deck.removeAt(0))
        val score = handScore(playerHand)
        if (score > 21) {
            finishRound(stake, "LOSS", 0L, "Bust ($score)! Dealer wins.")
        } else if (score == 21) {
            revealDealer = true
            scope.launch {
                isBusy = true
                while (handScore(dealerHand) < 17) {
                    delay(320L)
                    dealerHand.add(deck.removeAt(0))
                }
                val dScore = handScore(dealerHand)
                val (out, pay, msg) = when {
                    dScore > 21 || dScore < 21 -> Triple("WIN", stake * 2, "21! Dealer $dScore — Won ${formatCoins(stake * 2)} coins!")
                    else -> Triple("DRAW", stake, "Push at 21! Stake returned.")
                }
                roundActive = false
                resultState = out to msg
                onRecordOutcome("blackjack", "VIP Blackjack 21", stake, pay, out, msg)
                isBusy = false
            }
        }
    }

    fun stand(effectiveStake: Long = stake) {
        if (!roundActive || isBusy) return
        revealDealer = true
        scope.launch {
            isBusy = true
            while (handScore(dealerHand) < 17) {
                delay(320L)
                dealerHand.add(deck.removeAt(0))
            }
            val pScore = handScore(playerHand)
            val dScore = handScore(dealerHand)
            val (out, pay, msg) = when {
                dScore > 21 -> Triple("WIN", effectiveStake * 2, "Dealer busts ($dScore)! Won ${formatCoins(effectiveStake * 2)} coins!")
                pScore > dScore -> Triple("WIN", effectiveStake * 2, "You win $pScore vs $dScore! +${formatCoins(effectiveStake * 2)} coins!")
                pScore == dScore -> Triple("DRAW", effectiveStake, "Push ($pScore vs $dScore). Stake returned.")
                else -> Triple("LOSS", 0L, "Dealer wins $dScore vs $pScore.")
            }
            roundActive = false
            resultState = out to msg
            onRecordOutcome("blackjack", "VIP Blackjack 21", effectiveStake, pay, out, msg)
            isBusy = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(VeloraBgMain)) {
        GameTopBar("VIP Blackjack 21", balance, soundEnabled, onToggleSound, onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                VeloraCard(borderColor = VeloraNeonGreen.copy(alpha = 0.45f)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Dealer
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val dealerDisplayScore = if (revealDealer) handScore(dealerHand).toString() else dealerHand.firstOrNull()?.value?.toString() ?: "0"
                            Text("DEALER ($dealerDisplayScore)", style = MaterialTheme.typography.labelLarge.copy(color = VeloraGold))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (dealerHand.isEmpty()) {
                                    Text("Tap Deal Round to begin", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
                                } else {
                                    dealerHand.forEachIndexed { idx, card ->
                                        CardTile(card = card, hidden = idx == 1 && !revealDealer)
                                    }
                                }
                            }
                        }

                        // Player
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val pScore = handScore(playerHand)
                            Text("YOU ($pScore)", style = MaterialTheme.typography.labelLarge.copy(color = VeloraNeonGreen))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                playerHand.forEach { card ->
                                    CardTile(card = card, hidden = false)
                                }
                            }
                        }
                    }
                }
            }

            if (resultState != null) {
                item { GameResultBanner(resultState!!.first, resultState!!.second) }
            }

            if (!roundActive) {
                item {
                    StakeSelectorRow(stake, balance, enabled = !isBusy, onSelectStake = { stake = it })
                }
                item {
                    Button(
                        onClick = { dealNewRound() },
                        enabled = !isBusy && balance >= stake,
                        colors = ButtonDefaults.buttonColors(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("blackjack_deal_button")
                    ) {
                        Text("Deal Round (${formatCoins(stake)})", style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { hit() },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("blackjack_hit_button")
                        ) {
                            Text("Hit", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { stand() },
                            enabled = !isBusy,
                            border = BorderStroke(1.5.dp, VeloraGold),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("blackjack_stand_button")
                        ) {
                            Text("Stand", style = MaterialTheme.typography.labelLarge.copy(color = VeloraGold))
                        }
                        if (playerHand.size == 2 && balance >= stake * 2) {
                            OutlinedButton(
                                onClick = {
                                    playerHand.add(deck.removeAt(0))
                                    val sc = handScore(playerHand)
                                    if (sc > 21) finishRound(stake * 2, "LOSS", 0L, "Double Bust ($sc)!")
                                    else stand(stake * 2)
                                },
                                enabled = !isBusy,
                                border = BorderStroke(1.dp, VeloraSurfaceOutline),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(50.dp)
                            ) {
                                Text("2x", color = VeloraWhite)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardTile(card: PlayingCard, hidden: Boolean, held: Boolean = false, onClick: (() -> Unit)? = null) {
    val suitGlyph = when (card.suit) {
        "H" -> "♥"
        "D" -> "♦"
        "S" -> "♠"
        else -> "♣"
    }
    Surface(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        shape = RoundedCornerShape(12.dp),
        color = if (hidden) VeloraCardElevated else com.example.ui.theme.VeloraBgSecondary,
        border = BorderStroke(if (held) 2.dp else 1.2.dp, if (held) VeloraNeonGreen else if (hidden) VeloraGold else VeloraSurfaceOutline),
        modifier = Modifier.width(62.dp).height(88.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(6.dp)
        ) {
            if (hidden) {
                Text("?", style = MaterialTheme.typography.headlineMedium.copy(color = VeloraGold))
            } else {
                Text(
                    text = card.rank,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = if (card.isRed) VeloraError else VeloraWhite,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = suitGlyph,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = if (card.isRed) VeloraError else VeloraNeonGreen,
                        fontSize = 20.sp
                    )
                )
                if (held) {
                    Text("HOLD", style = MaterialTheme.typography.labelSmall.copy(color = VeloraNeonGreen, fontSize = 9.sp))
                }
            }
        }
    }
}
