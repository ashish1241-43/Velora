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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AvatarOption
import com.example.data.model.GameSession
import com.example.data.model.UnlockedAchievement
import com.example.data.model.UserProfile
import com.example.data.model.UserStats
import com.example.data.model.VipTier
import com.example.data.model.VirtualWallet
import com.example.ui.components.VeloraAvatarBadge
import com.example.ui.components.VeloraCard
import com.example.ui.components.VipBadgeChip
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
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsScreen(
    profile: UserProfile?,
    wallet: VirtualWallet?,
    stats: UserStats?,
    unlockedAchievements: List<UnlockedAchievement>,
    recentSessions: List<GameSession>,
    isBusy: Boolean,
    onSaveProfile: (
        username: String,
        avatarId: String,
        soundEnabled: Boolean,
        animationsEnabled: Boolean,
        notificationsEnabled: Boolean,
        privacyPublicProfile: Boolean
    ) -> Unit,
    onLogout: () -> Unit
) {
    val vipTier = VipTier.fromString(profile?.vipLevel ?: "BRONZE")
    var username by remember(profile?.username) { mutableStateOf(profile?.username ?: "Player") }
    var avatarId by remember(profile?.avatarId) { mutableStateOf(profile?.avatarId ?: "crown") }
    var soundEnabled by remember(profile?.soundEnabled) { mutableStateOf(profile?.soundEnabled ?: true) }
    var animationsEnabled by remember(profile?.animationsEnabled) { mutableStateOf(profile?.animationsEnabled ?: true) }
    var notificationsEnabled by remember(profile?.notificationsEnabled) { mutableStateOf(profile?.notificationsEnabled ?: true) }
    var privacyPublic by remember(profile?.privacyPublicProfile) { mutableStateOf(profile?.privacyPublicProfile ?: true) }

    LaunchedEffect(profile) {
        if (profile != null) {
            username = profile.username
            avatarId = profile.avatarId
            soundEnabled = profile.soundEnabled
            animationsEnabled = profile.animationsEnabled
            notificationsEnabled = profile.notificationsEnabled
            privacyPublic = profile.privacyPublicProfile
        }
    }

    val joinedText = remember(profile?.createdAt) {
        profile?.createdAt?.toDate()?.let {
            SimpleDateFormat("MMM dd, yyyy", Locale.US).format(it)
        } ?: "Today"
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().background(VeloraBgMain)
    ) {
        item {
            VeloraCard(borderColor = VeloraNeonGreen.copy(alpha = 0.45f)) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VeloraAvatarBadge(avatarId = avatarId, vipTier = vipTier, size = 60.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile?.username ?: username, style = MaterialTheme.typography.headlineMedium.copy(color = VeloraWhite))
                            Text("ID: ${profile?.userId?.take(12) ?: "..."} • Joined $joinedText", style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary))
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VipBadgeChip(vipTier)
                                Text("${formatCoins(profile?.xp ?: 0L)} XP", style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraGold))
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        ProfileStatBox("Balance", formatCoins(wallet?.balance ?: 10000L), Modifier.weight(1f))
                        ProfileStatBox("Played", (stats?.gamesPlayed ?: 0L).toString(), Modifier.weight(1f))
                        ProfileStatBox("Won", (stats?.gamesWon ?: 0L).toString(), Modifier.weight(1f))
                        ProfileStatBox("Best Win", formatCoins(stats?.highestWin ?: 0L), Modifier.weight(1f))
                    }
                }
            }
        }

        // Per-Game Statistics
        item {
            VeloraCard {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Game Statistics", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Slots: ${stats?.slotsPlayed ?: 0} • Roulette: ${stats?.roulettePlayed ?: 0}", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
                        Text("Blackjack: ${stats?.blackjackPlayed ?: 0}", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Poker: ${stats?.pokerPlayed ?: 0} • Dice: ${stats?.dicePlayed ?: 0}", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
                        Text("Crash: ${stats?.crashPlayed ?: 0}", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
                    }
                    Text(
                        "Unlocked Achievements: ${unlockedAchievements.size} • Recent Sessions: ${recentSessions.size}",
                        style = MaterialTheme.typography.labelSmall.copy(color = VeloraGold)
                    )
                }
            }
        }

        // Profile & Avatar Settings
        item {
            VeloraCard {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Profile & Avatar", style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite))
                    OutlinedTextField(
                        value = username,
                        onValueChange = { if (it.length <= 24) username = it },
                        label = { Text("Username (3–24 chars)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VeloraNeonGreen,
                            unfocusedBorderColor = VeloraSurfaceOutline,
                            focusedTextColor = VeloraWhite,
                            unfocusedTextColor = VeloraWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("settings_username_input")
                    )

                    Text("Choose Avatar", style = MaterialTheme.typography.labelMedium.copy(color = VeloraTextSecondary))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AvatarOption.entries.forEach { option ->
                            val selected = avatarId == option.id
                            Surface(
                                onClick = { avatarId = option.id },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) VeloraNeonGreen.copy(alpha = 0.16f) else VeloraCardBg,
                                border = BorderStroke(1.5.dp, if (selected) VeloraNeonGreen else VeloraSurfaceOutline)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(10.dp)) {
                                    VeloraAvatarBadge(option.id, vipTier, size = 38.dp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(option.label, style = MaterialTheme.typography.labelSmall.copy(color = VeloraWhite, fontSize = 10.sp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Preferences
        item {
            VeloraCard {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("App & Privacy Settings", style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite))
                    SettingSwitchRow("Game Sound Effects", soundEnabled) { soundEnabled = it }
                    SettingSwitchRow("Smooth UI Animations", animationsEnabled) { animationsEnabled = it }
                    SettingSwitchRow("Reward & Ticket Notifications", notificationsEnabled) { notificationsEnabled = it }
                    SettingSwitchRow("Show Me on Public Leaderboard", privacyPublic) { privacyPublic = it }

                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onSaveProfile(username, avatarId, soundEnabled, animationsEnabled, notificationsEnabled, privacyPublic)
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = VeloraNeonGreen, contentColor = VeloraBgMain),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_save_button")
                    ) {
                        Text("Save Profile & Settings", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                border = BorderStroke(1.dp, VeloraError),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = VeloraError)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = VeloraError, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ProfileStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = com.example.ui.theme.VeloraBgSecondary,
        border = BorderStroke(1.dp, VeloraSurfaceOutline),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = VeloraTextSecondary, fontSize = 10.sp))
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraWhite))
        }
    }
}

@Composable
private fun SettingSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyLarge.copy(color = VeloraWhite))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VeloraBgMain,
                checkedTrackColor = VeloraNeonGreen,
                uncheckedThumbColor = VeloraTextSecondary,
                uncheckedTrackColor = VeloraCardBg
            )
        )
    }
}
