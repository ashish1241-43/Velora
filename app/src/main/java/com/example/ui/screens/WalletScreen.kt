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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameSession
import com.example.data.model.VirtualTransaction
import com.example.data.model.VirtualWallet
import com.example.ui.components.VeloraCard
import com.example.ui.components.VeloraCoinIcon
import com.example.ui.components.formatCoins
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraError
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite

@Composable
fun WalletScreen(
    wallet: VirtualWallet?,
    transactions: List<VirtualTransaction>,
    gameSessions: List<GameSession>
) {
    var tabIndex by remember { mutableIntStateOf(0) } // 0 = All Tx, 1 = Bonuses, 2 = Game Activity

    val bonusTx = remember(transactions) {
        transactions.filter { it.type in setOf("WELCOME_BONUS", "DAILY_REWARD", "MISSION_REWARD", "ACHIEVEMENT_REWARD", "ADMIN_GRANT") }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VeloraBgMain)
    ) {
        item {
            Column {
                Text("Virtual Wallet", style = MaterialTheme.typography.headlineLarge.copy(color = VeloraWhite))
                Text("Track your free virtual entertainment coins & bonuses", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
            }
        }

        item {
            VeloraCard(borderColor = VeloraNeonGreen.copy(alpha = 0.55f)) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VeloraCoinIcon(size = 42.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("AVAILABLE BALANCE", style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary))
                            Text(
                                "${formatCoins(wallet?.balance ?: 10000L)} COINS",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = VeloraNeonGreen
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        WalletStatBox("Total Earned", formatCoins(wallet?.totalEarned ?: 10000L), Modifier.weight(1f))
                        WalletStatBox("Free Bonuses", formatCoins(wallet?.totalBonusClaimed ?: 10000L), Modifier.weight(1f))
                        WalletStatBox("Game Plays", formatCoins(wallet?.totalSpentInGames ?: 0L), Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VeloraGold.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, VeloraGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = VeloraGold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "VELORA coins are free virtual points only. They cannot be purchased, deposited, withdrawn, transferred, or redeemed for cash.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = VeloraGold, fontSize = 12.sp)
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Transactions", "Bonus History", "Game Activity").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = tabIndex == idx,
                        onClick = { tabIndex = idx },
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

        when (tabIndex) {
            0 -> {
                if (transactions.isEmpty()) {
                    item { EmptyWalletNotice("No virtual transactions yet.") }
                } else {
                    items(transactions, key = { it.id.ifBlank { it.hashCode().toString() } }) { tx ->
                        TransactionRow(tx)
                    }
                }
            }
            1 -> {
                if (bonusTx.isEmpty()) {
                    item { EmptyWalletNotice("Claim your daily bonus or complete missions to see rewards here.") }
                } else {
                    items(bonusTx, key = { it.id.ifBlank { it.hashCode().toString() } }) { tx ->
                        TransactionRow(tx)
                    }
                }
            }
            else -> {
                if (gameSessions.isEmpty()) {
                    item { EmptyWalletNotice("Play any of the 6 games to view round history.") }
                } else {
                    items(gameSessions, key = { it.id.ifBlank { it.hashCode().toString() } }) { session ->
                        VeloraCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth().padding(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(session.gameName, style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                                    Text(session.summary, style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 12.sp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = if (session.netChange >= 0) "+${formatCoins(session.netChange)}" else formatCoins(session.netChange),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = if (session.netChange >= 0) VeloraNeonGreen else VeloraError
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

@Composable
private fun WalletStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = com.example.ui.theme.VeloraBgSecondary,
        border = BorderStroke(1.dp, VeloraSurfaceOutline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary, fontSize = 10.sp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraWhite))
        }
    }
}

@Composable
private fun TransactionRow(tx: VirtualTransaction) {
    VeloraCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (tx.amount >= 0) Icons.Filled.CardGiftcard else Icons.Filled.History,
                    contentDescription = null,
                    tint = if (tx.amount >= 0) VeloraNeonGreen else VeloraTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(tx.description, style = MaterialTheme.typography.bodyLarge.copy(color = VeloraWhite))
                    Text("Balance: ${formatCoins(tx.balanceAfter)} coins", style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary))
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (tx.amount >= 0) "+${formatCoins(tx.amount)}" else formatCoins(tx.amount),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = if (tx.amount >= 0) VeloraNeonGreen else VeloraError
                )
            )
        }
    }
}

@Composable
private fun EmptyWalletNotice(text: String) {
    VeloraCard {
        Text(text, style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary), modifier = Modifier.padding(20.dp))
    }
}
