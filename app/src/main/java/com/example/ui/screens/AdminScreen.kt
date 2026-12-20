package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AdminLog
import com.example.data.model.AdminSettings
import com.example.data.model.GameCatalogItem
import com.example.data.model.LeaderboardEntry
import com.example.data.model.Mission
import com.example.data.model.SupportTicket
import com.example.data.model.TicketMessage
import com.example.data.model.UserProfile
import com.example.data.model.VirtualWallet
import com.example.ui.components.VeloraCard
import com.example.ui.components.formatCoins
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraBgSecondary
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraError
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraInfoCyan
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
    isServerVerifiedAdmin: Boolean,
    users: List<UserProfile>,
    wallets: List<VirtualWallet>,
    games: List<GameCatalogItem>,
    missions: List<Mission>,
    leaderboard: List<LeaderboardEntry>,
    tickets: List<SupportTicket>,
    selectedTicketMessages: List<TicketMessage>,
    selectedTicketId: String?,
    logs: List<AdminLog>,
    settings: AdminSettings,
    onSelectTicket: (String?) -> Unit,
    onAdjustCoins: (userId: String, delta: Long, reason: String) -> Unit,
    onSetSuspended: (userId: String, suspended: Boolean) -> Unit,
    onSetRole: (userId: String, email: String, makeAdmin: Boolean) -> Unit,
    onSaveGame: (GameCatalogItem) -> Unit,
    onSaveMission: (Mission) -> Unit,
    onCreateAnnouncement: (title: String, message: String, category: String) -> Unit,
    onSaveSettings: (AdminSettings) -> Unit,
    onReplyTicket: (SupportTicket, String) -> Unit,
    onUpdateTicketStatus: (ticketId: String, status: String) -> Unit,
    onResetLeaderboard: (userId: String) -> Unit
) {
    if (!isServerVerifiedAdmin) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().background(VeloraBgMain).padding(24.dp)
        ) {
            Icon(Icons.Filled.Shield, contentDescription = null, tint = VeloraError)
            Spacer(Modifier.height(10.dp))
            Text("Administrator Access Denied", style = MaterialTheme.typography.headlineMedium.copy(color = VeloraError))
            Text("Admin privileges require server-verified authorization.", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
        }
        return
    }

    var section by remember { mutableIntStateOf(0) }
    val sections = listOf("Overview", "Users & Wallets", "Games & Rewards", "Support & Board", "Settings & Logs")

    var userSearch by remember { mutableStateOf("") }
    var coinAmountInput by remember { mutableStateOf("1000") }
    var coinReasonInput by remember { mutableStateOf("Promotional reward") }

    var newMissionTitle by remember { mutableStateOf("") }
    var newMissionDesc by remember { mutableStateOf("") }
    var newMissionCoins by remember { mutableStateOf("1000") }

    var annTitle by remember { mutableStateOf("") }
    var annMessage by remember { mutableStateOf("") }

    var taglineDraft by remember(settings.tagline) { mutableStateOf(settings.tagline) }
    var supportEmailDraft by remember(settings.supportEmail) { mutableStateOf(settings.supportEmail) }
    var dailyBaseDraft by remember(settings.dailyBaseReward) { mutableStateOf(settings.dailyBaseReward.toString()) }
    var maintenanceDraft by remember(settings.maintenanceMode) { mutableStateOf(settings.maintenanceMode) }

    var adminTicketReply by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF06090B))) {
        Surface(
            color = Color(0xFF0D1419),
            border = BorderStroke(1.dp, VeloraGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = VeloraGold)
                    Spacer(Modifier.width(8.dp))
                    Text("VELORA ADMIN CONSOLE", style = MaterialTheme.typography.titleLarge.copy(color = VeloraGold))
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(sections) { idx, label ->
                        FilterChip(
                            selected = section == idx,
                            onClick = { section = idx },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VeloraGold,
                                selectedLabelColor = VeloraBgMain,
                                containerColor = VeloraCardBg,
                                labelColor = VeloraTextSecondary
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            when (section) {
                0 -> { // Overview
                    val totalCoins = wallets.sumOf { it.balance }
                    val activeUsers = users.count { !it.suspended }
                    val openTickets = tickets.count { it.status != "CLOSED" }
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminKpiCard("Total Users", users.size.toString(), VeloraNeonGreen, Modifier.weight(1f, fill = false))
                            AdminKpiCard("Active Users", activeUsers.toString(), VeloraInfoCyan, Modifier.weight(1f, fill = false))
                            AdminKpiCard("Coins Circulating", formatCoins(totalCoins), VeloraGold, Modifier.weight(1f, fill = false))
                            AdminKpiCard("Open Tickets", openTickets.toString(), VeloraWhite, Modifier.weight(1f, fill = false))
                        }
                    }
                    item {
                        VeloraCard(borderColor = VeloraGold.copy(alpha = 0.4f)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("Platform Activity Distribution", style = MaterialTheme.typography.titleMedium.copy(color = VeloraGold))
                                Spacer(Modifier.height(12.dp))
                                val bars = listOf(
                                    "Users" to users.size.toFloat().coerceAtLeast(1f),
                                    "Wallets" to wallets.size.toFloat().coerceAtLeast(1f),
                                    "Games" to games.count { it.enabled }.toFloat().coerceAtLeast(1f),
                                    "Missions" to missions.count { it.active }.toFloat().coerceAtLeast(1f),
                                    "Tickets" to tickets.size.toFloat().coerceAtLeast(1f)
                                )
                                val maxV = bars.maxOf { it.second }.coerceAtLeast(1f)
                                Canvas(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                                    val slotW = size.width / bars.size
                                    bars.forEachIndexed { idx, (_, value) ->
                                        val barH = (value / maxV) * (size.height * 0.85f)
                                        drawRoundRect(
                                            color = if (idx % 2 == 0) VeloraNeonGreen else VeloraGold,
                                            topLeft = Offset(idx * slotW + slotW * 0.22f, size.height - barH),
                                            size = Size(slotW * 0.56f, barH),
                                            cornerRadius = CornerRadius(8f, 8f)
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.SpaceAround, modifier = Modifier.fillMaxWidth()) {
                                    bars.forEach { (label, _) ->
                                        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary, fontSize = 10.sp))
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> { // Users & Wallets
                    item {
                        OutlinedTextField(
                            value = userSearch,
                            onValueChange = { userSearch = it },
                            label = { Text("Search users by name or email") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VeloraGold,
                                unfocusedBorderColor = VeloraSurfaceOutline,
                                focusedTextColor = VeloraWhite,
                                unfocusedTextColor = VeloraWhite
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        VeloraCard {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Promo Coin Adjustment Controls", style = MaterialTheme.typography.titleMedium.copy(color = VeloraGold))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = coinAmountInput,
                                        onValueChange = { coinAmountInput = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Coins") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = coinReasonInput,
                                        onValueChange = { coinReasonInput = it },
                                        label = { Text("Reason") },
                                        singleLine = true,
                                        modifier = Modifier.weight(2f)
                                    )
                                }
                            }
                        }
                    }
                    val filteredUsers = users.filter {
                        userSearch.isBlank() || it.username.contains(userSearch, true) || it.email.contains(userSearch, true)
                    }
                    items(filteredUsers, key = { it.userId }) { user ->
                        val userWallet = wallets.firstOrNull { it.userId == user.userId }
                        val amt = coinAmountInput.toLongOrNull() ?: 1000L
                        VeloraCard(borderColor = if (user.suspended) VeloraError else VeloraSurfaceOutline) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${user.username} (${user.role})", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                                        Text(user.email, style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 12.sp))
                                    }
                                    Text(
                                        "${formatCoins(userWallet?.balance ?: 0L)} coins",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraNeonGreen)
                                    )
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { onAdjustCoins(user.userId, amt, coinReasonInput) }) {
                                        Text("+$amt Coins", color = VeloraNeonGreen)
                                    }
                                    OutlinedButton(onClick = { onAdjustCoins(user.userId, -amt, coinReasonInput) }) {
                                        Text("-$amt Coins", color = VeloraError)
                                    }
                                    OutlinedButton(onClick = { onSetSuspended(user.userId, !user.suspended) }) {
                                        Text(if (user.suspended) "Reactivate" else "Suspend", color = VeloraGold)
                                    }
                                    OutlinedButton(onClick = { onSetRole(user.userId, user.email, user.role != "ADMIN") }) {
                                        Text(if (user.role == "ADMIN") "Set USER" else "Set ADMIN", color = VeloraInfoCyan)
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> { // Games & Rewards
                    item { Text("Games Management", style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite)) }
                    items(games, key = { it.slug }) { game ->
                        VeloraCard {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(game.title, style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                                    Text("${game.category} • Stake ${game.minStake}-${game.maxStake}", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 12.sp))
                                }
                                Switch(
                                    checked = game.enabled,
                                    onCheckedChange = { enabled -> onSaveGame(game.copy(enabled = enabled)) }
                                )
                            }
                        }
                    }

                    item {
                        VeloraCard(borderColor = VeloraGold.copy(alpha = 0.5f)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Create Mission", style = MaterialTheme.typography.titleMedium.copy(color = VeloraGold))
                                OutlinedTextField(value = newMissionTitle, onValueChange = { newMissionTitle = it }, label = { Text("Mission Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = newMissionDesc, onValueChange = { newMissionDesc = it }, label = { Text("Description") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = newMissionCoins, onValueChange = { newMissionCoins = it.filter { c -> c.isDigit() } }, label = { Text("Reward Coins") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        val coins = (newMissionCoins.toLongOrNull() ?: 500L).coerceIn(50L, 50000L)
                                        if (newMissionTitle.length >= 2 && newMissionDesc.length >= 2) {
                                            onSaveMission(
                                                Mission(
                                                    id = "mis_${System.currentTimeMillis()}",
                                                    title = newMissionTitle,
                                                    description = newMissionDesc,
                                                    missionType = "PLAY_GAMES",
                                                    targetCount = 3L,
                                                    rewardCoins = coins,
                                                    rewardXp = 150L,
                                                    active = true
                                                )
                                            )
                                            newMissionTitle = ""
                                            newMissionDesc = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Publish Mission")
                                }
                            }
                        }
                    }
                }
                3 -> { // Support & Leaderboard
                    item { Text("Support Tickets Queue", style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite)) }
                    items(tickets, key = { it.id }) { ticket ->
                        VeloraCard(
                            borderColor = if (selectedTicketId == ticket.id) VeloraGold else VeloraSurfaceOutline,
                            onClick = { onSelectTicket(ticket.id) }
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("${ticket.subject} (${ticket.username})", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite), modifier = Modifier.weight(1f))
                                    Text(ticket.status, style = MaterialTheme.typography.labelSmall.copy(color = VeloraGold))
                                }
                                Text(ticket.lastMessage, style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
                                if (selectedTicketId == ticket.id) {
                                    selectedTicketMessages.forEach { m ->
                                        Text("${m.senderName}: ${m.body}", style = MaterialTheme.typography.bodyMedium.copy(color = if (m.senderRole == "ADMIN") VeloraNeonGreen else VeloraWhite))
                                    }
                                    OutlinedTextField(
                                        value = adminTicketReply,
                                        onValueChange = { adminTicketReply = it },
                                        label = { Text("Admin Reply") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                if (adminTicketReply.isNotBlank()) {
                                                    onReplyTicket(ticket, adminTicketReply)
                                                    adminTicketReply = ""
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain)
                                        ) { Text("Send Reply") }
                                        OutlinedButton(onClick = { onUpdateTicketStatus(ticket.id, "CLOSED") }) {
                                            Text("Close Ticket", color = VeloraError)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Text("Leaderboard Moderation", style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite)) }
                    items(leaderboard, key = { it.userId }) { entry ->
                        VeloraCard {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.username, style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                                    Text("${formatCoins(entry.virtualPoints)} pts • ${entry.xp} XP", style = MaterialTheme.typography.labelSmall.copy(color = VeloraNeonGreen))
                                }
                                OutlinedButton(onClick = { onResetLeaderboard(entry.userId) }) {
                                    Text("Reset Score", color = VeloraError)
                                }
                            }
                        }
                    }
                }
                else -> { // Settings & Logs
                    item {
                        VeloraCard {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Platform Settings", style = MaterialTheme.typography.titleLarge.copy(color = VeloraGold))
                                OutlinedTextField(value = taglineDraft, onValueChange = { taglineDraft = it }, label = { Text("Tagline") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = supportEmailDraft, onValueChange = { supportEmailDraft = it }, label = { Text("Support Email") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = dailyBaseDraft, onValueChange = { dailyBaseDraft = it.filter { c -> c.isDigit() } }, label = { Text("Daily Base Reward") }, modifier = Modifier.fillMaxWidth())
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Maintenance Mode", style = MaterialTheme.typography.bodyLarge.copy(color = VeloraWhite))
                                    Switch(checked = maintenanceDraft, onCheckedChange = { maintenanceDraft = it })
                                }
                                Button(
                                    onClick = {
                                        onSaveSettings(
                                            settings.copy(
                                                tagline = taglineDraft,
                                                supportEmail = supportEmailDraft,
                                                dailyBaseReward = (dailyBaseDraft.toLongOrNull() ?: 500L).coerceIn(100L, 25000L),
                                                maintenanceMode = maintenanceDraft
                                            )
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_save_settings_button")
                                ) { Text("Save Website Settings") }
                            }
                        }
                    }
                    item {
                        VeloraCard {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Publish Announcement", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                                OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = annMessage, onValueChange = { annMessage = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        if (annTitle.length >= 2 && annMessage.length >= 2) {
                                            onCreateAnnouncement(annTitle, annMessage, "EVENT")
                                            annTitle = ""
                                            annMessage = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = VeloraGold, contentColor = VeloraBgMain),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Publish Banner") }
                            }
                        }
                    }
                    item { Text("Admin Audit Logs", style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite)) }
                    items(logs, key = { it.id.ifBlank { it.hashCode().toString() } }) { log ->
                        VeloraCard {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Text("${log.action} -> ${log.targetId}", style = MaterialTheme.typography.labelLarge.copy(color = VeloraGold))
                                Text(log.details, style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 12.sp))
                                Text("By ${log.adminEmail}", style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    VeloraCard(borderColor = color.copy(alpha = 0.45f), modifier = modifier.width(156.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily, color = color))
        }
    }
}
