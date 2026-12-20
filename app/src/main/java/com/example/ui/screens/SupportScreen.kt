package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AdminSettings
import com.example.data.model.SupportTicket
import com.example.data.model.TicketMessage
import com.example.ui.components.VeloraCard
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraBgSecondary
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraInfoCyan
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextMuted
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupportScreen(
    tickets: List<SupportTicket>,
    selectedTicketId: String?,
    messages: List<TicketMessage>,
    settings: AdminSettings,
    isBusy: Boolean,
    onSelectTicket: (String?) -> Unit,
    onCreateTicket: (category: String, subject: String, message: String) -> Unit,
    onSendReply: (SupportTicket, String) -> Unit
) {
    val activeTicket = tickets.firstOrNull { it.id == selectedTicketId }
    var category by remember { mutableStateOf("Account") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var replyText by remember { mutableStateOf("") }

    if (activeTicket != null) {
        Column(modifier = Modifier.fillMaxSize().background(VeloraBgMain)) {
            Surface(color = VeloraBgSecondary, border = BorderStroke(1.dp, VeloraSurfaceOutline), modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                    IconButton(onClick = { onSelectTicket(null) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to tickets", tint = VeloraWhite)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeTicket.subject, style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                        Text("${activeTicket.category} • ${activeTicket.status}", style = MaterialTheme.typography.labelSmall.copy(color = VeloraGold))
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(messages, key = { it.id.ifBlank { it.hashCode().toString() } }) { msg ->
                    val isAdmin = msg.senderRole == "ADMIN"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isAdmin) VeloraNeonGreen.copy(alpha = 0.12f) else VeloraCardBg,
                        border = BorderStroke(1.dp, if (isAdmin) VeloraNeonGreen.copy(alpha = 0.5f) else VeloraSurfaceOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${msg.senderName} (${msg.senderRole})",
                                style = MaterialTheme.typography.labelSmall.copy(color = if (isAdmin) VeloraNeonGreen else VeloraGold)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(msg.body, style = MaterialTheme.typography.bodyLarge.copy(color = VeloraWhite))
                        }
                    }
                }
            }

            if (activeTicket.status != "CLOSED") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VeloraBgSecondary)
                        .padding(12.dp)
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { if (it.length <= 500) replyText = it },
                        placeholder = { Text("Write a reply...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VeloraNeonGreen,
                            unfocusedBorderColor = VeloraSurfaceOutline,
                            focusedTextColor = VeloraWhite,
                            unfocusedTextColor = VeloraWhite
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (replyText.isNotBlank() && !isBusy) {
                                onSendReply(activeTicket, replyText)
                                replyText = ""
                            }
                        },
                        modifier = Modifier.testTag("ticket_reply_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send reply", tint = VeloraNeonGreen)
                    }
                }
            } else {
                Surface(color = VeloraCardBg, modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("This support ticket is closed.", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextMuted))
                }
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().background(VeloraBgMain)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = VeloraNeonGreen, modifier = Modifier.padding(end = 10.dp))
                Column {
                    Text("Support Center", style = MaterialTheme.typography.headlineLarge.copy(color = VeloraWhite))
                    Text("${settings.supportHours} • ${settings.supportEmail}", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 12.sp))
                }
            }
        }

        item {
            VeloraCard(borderColor = VeloraNeonGreen.copy(alpha = 0.4f)) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Create New Ticket", style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Account", "Game Issue", "Virtual Wallet", "VIP & Rewards", "Bug Report").forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VeloraNeonGreen,
                                    selectedLabelColor = VeloraBgMain,
                                    containerColor = VeloraBgSecondary,
                                    labelColor = VeloraTextSecondary
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { if (it.length <= 100) subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VeloraNeonGreen,
                            unfocusedBorderColor = VeloraSurfaceOutline,
                            focusedTextColor = VeloraWhite,
                            unfocusedTextColor = VeloraWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { if (it.length <= 500) message = it },
                        label = { Text("Describe how we can help") },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VeloraNeonGreen,
                            unfocusedBorderColor = VeloraSurfaceOutline,
                            focusedTextColor = VeloraWhite,
                            unfocusedTextColor = VeloraWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("support_message_input")
                    )
                    Button(
                        onClick = {
                            if (subject.trim().length >= 3 && message.trim().isNotEmpty()) {
                                onCreateTicket(category, subject, message)
                                subject = ""
                                message = ""
                            }
                        },
                        enabled = !isBusy && subject.trim().length >= 3 && message.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("support_submit_button")
                    ) {
                        Text("Submit Ticket", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item { Text("Your Tickets", style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite)) }

        if (tickets.isEmpty()) {
            item {
                VeloraCard {
                    Text("No support tickets yet.", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary), modifier = Modifier.padding(18.dp))
                }
            }
        } else {
            items(tickets, key = { it.id }) { ticket ->
                val statusColor = when (ticket.status) {
                    "OPEN" -> VeloraNeonGreen
                    "IN_PROGRESS" -> VeloraInfoCyan
                    else -> VeloraTextMuted
                }
                VeloraCard(onClick = { onSelectTicket(ticket.id) }) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(ticket.subject, style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite), modifier = Modifier.weight(1f))
                            Surface(shape = RoundedCornerShape(99.dp), color = statusColor.copy(alpha = 0.16f)) {
                                Text(ticket.status, style = MaterialTheme.typography.labelSmall.copy(color = statusColor), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("${ticket.category} • ${ticket.lastMessage}", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 12.sp), maxLines = 2)
                    }
                }
            }
        }
    }
}
