package com.example.ui.viewmodel

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Achievement
import com.example.data.model.AdminLog
import com.example.data.model.AdminSettings
import com.example.data.model.Announcement
import com.example.data.model.DailyRewardClaim
import com.example.data.model.GameCatalogItem
import com.example.data.model.GameSession
import com.example.data.model.LeaderboardEntry
import com.example.data.model.Mission
import com.example.data.model.MissionProgress
import com.example.data.model.NotificationItem
import com.example.data.model.SupportTicket
import com.example.data.model.TicketMessage
import com.example.data.model.UiState
import com.example.data.model.UnlockedAchievement
import com.example.data.model.UserProfile
import com.example.data.model.UserStats
import com.example.data.model.VipLevel
import com.example.data.model.VirtualTransaction
import com.example.data.model.VirtualWallet
import com.example.data.repository.VeloraDefaults
import com.example.data.repository.VeloraRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class VeloraViewModel(
    private val repository: VeloraRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserDisplayName: String?,
    val isEmailVerified: Boolean
) : ViewModel() {

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    private val _bootstrapError = MutableStateFlow<String?>(null)
    val bootstrapError = _bootstrapError.asStateFlow()

    private val _selectedTicketId = MutableStateFlow<String?>(null)
    val selectedTicketId = _selectedTicketId.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            val result = repository.ensureUserBootstrapped(currentUserEmail, currentUserDisplayName)
            result.onFailure { err ->
                _bootstrapError.value = err.localizedMessage ?: "Failed to initialize VELORA account"
            }
        }
    }

    fun retryBootstrap() {
        viewModelScope.launch {
            _bootstrapError.value = null
            val result = repository.ensureUserBootstrapped(currentUserEmail, currentUserDisplayName)
            result.onFailure { err ->
                _bootstrapError.value = err.localizedMessage ?: "Failed to initialize VELORA account"
            }
        }
    }

    private fun <T> Flow<T>.toUiState(tag: String, fallbackLabel: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $tag", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $fallbackLabel"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("profile", "profile")

    val walletState: StateFlow<UiState<VirtualWallet?>> =
        repository.observeWallet(currentUserId).toUiState("wallet", "wallet")

    val statsState: StateFlow<UiState<UserStats?>> =
        repository.observeUserStats(currentUserId).toUiState("stats", "statistics")

    val transactionsState: StateFlow<UiState<List<VirtualTransaction>>> =
        repository.observeTransactions(currentUserId).toUiState("transactions", "transactions")

    val gameSessionsState: StateFlow<UiState<List<GameSession>>> =
        repository.observeGameSessions(currentUserId).toUiState("gameSessions", "game activity")

    val gamesState: StateFlow<UiState<List<GameCatalogItem>>> =
        repository.observeGames().toUiState("games", "games")

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard().toUiState("leaderboard", "leaderboard")

    val dailyRewardsState: StateFlow<UiState<List<DailyRewardClaim>>> =
        repository.observeDailyRewards(currentUserId).toUiState("dailyRewards", "daily rewards")

    val missionsState: StateFlow<UiState<List<Mission>>> =
        repository.observeMissions().toUiState("missions", "missions")

    val missionProgressState: StateFlow<UiState<List<MissionProgress>>> =
        repository.observeMissionProgress(currentUserId).toUiState("missionProgress", "mission progress")

    val achievementsState: StateFlow<UiState<List<Achievement>>> =
        repository.observeAchievements().toUiState("achievements", "achievements")

    val unlockedAchievementsState: StateFlow<UiState<List<UnlockedAchievement>>> =
        repository.observeUnlockedAchievements(currentUserId).toUiState("unlockedAchievements", "unlocked achievements")

    val vipLevelsState: StateFlow<UiState<List<VipLevel>>> =
        repository.observeVipLevels().toUiState("vipLevels", "VIP levels")

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeAnnouncements().toUiState("announcements", "announcements")

    val myTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeMyTickets(currentUserId).toUiState("myTickets", "support tickets")

    val notificationsState: StateFlow<UiState<List<NotificationItem>>> =
        repository.observeNotifications(currentUserId).toUiState("notifications", "notifications")

    val adminSettingsState: StateFlow<UiState<AdminSettings>> =
        repository.observeAdminSettings().toUiState("adminSettings", "settings")

    val isAdminState: StateFlow<Boolean> =
        repository.observeAdminDoc(currentUserId)
            .map { hasDoc ->
                hasDoc || (currentUserEmail.equals("pavanraj60273@gmail.com", ignoreCase = true) && isEmailVerified)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(currentUserEmail.equals("pavanraj60273@gmail.com", ignoreCase = true) && isEmailVerified)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = currentUserEmail.equals("pavanraj60273@gmail.com", ignoreCase = true) && isEmailVerified
            )

    val selectedTicketMessagesState: StateFlow<UiState<List<TicketMessage>>> =
        _selectedTicketId.flatMapLatest { ticketId ->
            if (ticketId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else if (isAdminState.value) {
                repository.observeTicketMessagesAdmin(ticketId, currentUserId)
                    .map<List<TicketMessage>, UiState<List<TicketMessage>>> { UiState.Success(it) }
                    .catch { error ->
                        if (error is CancellationException) throw error
                        emit(UiState.Error(error.message ?: "Failed to load messages"))
                    }
            } else {
                repository.observeTicketMessages(ticketId, currentUserId)
                    .map<List<TicketMessage>, UiState<List<TicketMessage>>> { UiState.Success(it) }
                    .catch { error ->
                        if (error is CancellationException) throw error
                        emit(UiState.Error(error.message ?: "Failed to load messages"))
                    }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Success(emptyList())
        )

    // Admin streams (active only when server-verified admin)
    val adminUsersState: StateFlow<UiState<List<UserProfile>>> =
        isAdminState.flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllUsersAdmin(currentUserId).map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
                .catch { e -> if (e is CancellationException) throw e; emit(UiState.Error(e.message ?: "Error")) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminWalletsState: StateFlow<UiState<List<VirtualWallet>>> =
        isAdminState.flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllWalletsAdmin(currentUserId).map<List<VirtualWallet>, UiState<List<VirtualWallet>>> { UiState.Success(it) }
                .catch { e -> if (e is CancellationException) throw e; emit(UiState.Error(e.message ?: "Error")) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminGamesState: StateFlow<UiState<List<GameCatalogItem>>> =
        isAdminState.flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllGamesAdmin(currentUserId).map<List<GameCatalogItem>, UiState<List<GameCatalogItem>>> { UiState.Success(it) }
                .catch { e -> if (e is CancellationException) throw e; emit(UiState.Error(e.message ?: "Error")) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminMissionsState: StateFlow<UiState<List<Mission>>> =
        isAdminState.flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllMissionsAdmin(currentUserId).map<List<Mission>, UiState<List<Mission>>> { UiState.Success(it) }
                .catch { e -> if (e is CancellationException) throw e; emit(UiState.Error(e.message ?: "Error")) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        isAdminState.flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllTicketsAdmin(currentUserId).map<List<SupportTicket>, UiState<List<SupportTicket>>> { UiState.Success(it) }
                .catch { e -> if (e is CancellationException) throw e; emit(UiState.Error(e.message ?: "Error")) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminLogsState: StateFlow<UiState<List<AdminLog>>> =
        isAdminState.flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(UiState.Success(emptyList()))
            else repository.observeAdminLogs(currentUserId).map<List<AdminLog>, UiState<List<AdminLog>>> { UiState.Success(it) }
                .catch { e -> if (e is CancellationException) throw e; emit(UiState.Error(e.message ?: "Error")) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    // --- Actions ---

    fun selectTicket(ticketId: String?) {
        _selectedTicketId.value = ticketId
    }

    fun emitSoundTone(win: Boolean) {
        val profile = (profileState.value as? UiState.Success)?.data
        if (profile?.soundEnabled == false) return
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 40)
            tg.startTone(if (win) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP, 90)
        } catch (_: Exception) {
            // Ignore audio hardware limitations in headless environments
        }
    }

    suspend fun playGameRound(
        gameId: String,
        gameName: String,
        stake: Long,
        payout: Long,
        outcome: String,
        summary: String
    ): Result<Long> {
        val missions = (missionsState.value as? UiState.Success)?.data ?: VeloraDefaults.defaultMissions
        val achievements = (achievementsState.value as? UiState.Success)?.data ?: VeloraDefaults.defaultAchievements
        val result = repository.recordGameOutcome(
            gameId = gameId,
            gameName = gameName,
            stake = stake,
            payout = payout,
            outcome = outcome,
            summary = summary,
            activeMissions = missions,
            activeAchievements = achievements
        )
        result.onSuccess {
            emitSoundTone(outcome == "WIN")
        }.onFailure { err ->
            _toastEvents.tryEmit(err.localizedMessage ?: "Game round could not be saved")
        }
        return result
    }

    fun claimDailyBonus() {
        val base = (adminSettingsState.value as? UiState.Success)?.data?.dailyBaseReward ?: 500L
        viewModelScope.launch {
            _isBusy.value = true
            repository.claimDailyReward(base)
                .onSuccess { claim ->
                    emitSoundTone(true)
                    _toastEvents.tryEmit("Claimed +${claim.coinsAwarded} VELORA coins (Day ${claim.streakDay} streak)!")
                }
                .onFailure { err ->
                    _toastEvents.tryEmit(err.localizedMessage ?: "Already claimed today")
                }
            _isBusy.value = false
        }
    }

    fun claimMission(mission: Mission) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.claimMissionReward(mission)
                .onSuccess {
                    emitSoundTone(true)
                    _toastEvents.tryEmit("Mission claimed: +${mission.rewardCoins} coins & +${mission.rewardXp} XP!")
                }
                .onFailure { err ->
                    _toastEvents.tryEmit(err.localizedMessage ?: "Could not claim mission")
                }
            _isBusy.value = false
        }
    }

    fun updateProfile(
        username: String,
        avatarId: String,
        soundEnabled: Boolean,
        animationsEnabled: Boolean,
        notificationsEnabled: Boolean,
        privacyPublicProfile: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateProfileAndSettings(
                username = username,
                avatarId = avatarId,
                soundEnabled = soundEnabled,
                animationsEnabled = animationsEnabled,
                notificationsEnabled = notificationsEnabled,
                privacyPublicProfile = privacyPublicProfile
            ).onSuccess {
                _toastEvents.tryEmit("Profile & preferences saved")
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Failed to save settings")
            }
            _isBusy.value = false
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun clearNotifications() {
        val list = (notificationsState.value as? UiState.Success)?.data ?: return
        if (list.isEmpty()) return
        viewModelScope.launch {
            repository.clearAllNotifications(list)
                .onSuccess { _toastEvents.tryEmit("Notifications cleared") }
        }
    }

    fun createTicket(category: String, subject: String, message: String) {
        val username = (profileState.value as? UiState.Success)?.data?.username ?: "Player"
        viewModelScope.launch {
            _isBusy.value = true
            repository.createSupportTicket(username, category, subject, message)
                .onSuccess { id ->
                    _selectedTicketId.value = id
                    _toastEvents.tryEmit("Support ticket created")
                }
                .onFailure { err ->
                    _toastEvents.tryEmit(err.localizedMessage ?: "Failed to create ticket")
                }
            _isBusy.value = false
        }
    }

    fun sendTicketReply(ticket: SupportTicket, body: String, asAdmin: Boolean) {
        val username = (profileState.value as? UiState.Success)?.data?.username ?: "Player"
        viewModelScope.launch {
            _isBusy.value = true
            repository.sendTicketReply(ticket, if (asAdmin) "VELORA Admin" else username, asAdmin, body)
                .onSuccess { _toastEvents.tryEmit("Reply sent") }
                .onFailure { err -> _toastEvents.tryEmit(err.localizedMessage ?: "Reply failed") }
            _isBusy.value = false
        }
    }

    // --- Admin Actions ---

    fun adminAdjustCoins(targetUserId: String, delta: Long, reason: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminAdjustWallet(targetUserId, delta, reason)
                .onSuccess { _toastEvents.tryEmit("Wallet adjusted by $delta coins") }
                .onFailure { err -> _toastEvents.tryEmit(err.localizedMessage ?: "Wallet adjustment failed") }
            _isBusy.value = false
        }
    }

    fun adminSetSuspended(targetUserId: String, suspended: Boolean) {
        viewModelScope.launch {
            repository.adminToggleUserSuspended(targetUserId, suspended)
                .onSuccess { _toastEvents.tryEmit(if (suspended) "User suspended" else "User reactivated") }
                .onFailure { err -> _toastEvents.tryEmit(err.localizedMessage ?: "Action failed") }
        }
    }

    fun adminSetRole(targetUserId: String, email: String, makeAdmin: Boolean) {
        viewModelScope.launch {
            repository.adminSetUserRole(targetUserId, email, makeAdmin)
                .onSuccess { _toastEvents.tryEmit("Role updated") }
                .onFailure { err -> _toastEvents.tryEmit(err.localizedMessage ?: "Role update failed") }
        }
    }

    fun adminSaveGame(game: GameCatalogItem) {
        viewModelScope.launch {
            repository.adminSaveGame(game)
                .onSuccess { _toastEvents.tryEmit("Game '${game.title}' updated") }
                .onFailure { err -> _toastEvents.tryEmit(err.localizedMessage ?: "Game update failed") }
        }
    }

    fun adminSaveMission(mission: Mission) {
        viewModelScope.launch {
            repository.adminSaveMission(mission)
                .onSuccess { _toastEvents.tryEmit("Mission saved") }
                .onFailure { err -> _toastEvents.tryEmit(err.localizedMessage ?: "Failed to save mission") }
        }
    }

    fun adminCreateAnnouncement(title: String, message: String, category: String) {
        viewModelScope.launch {
            repository.adminSaveAnnouncement(title, message, category)
                .onSuccess { _toastEvents.tryEmit("Announcement published") }
                .onFailure { err -> _toastEvents.tryEmit(err.localizedMessage ?: "Failed to publish announcement") }
        }
    }

    fun adminSaveSettings(settings: AdminSettings) {
        viewModelScope.launch {
            repository.adminSaveSettings(settings)
                .onSuccess { _toastEvents.tryEmit("Platform settings saved") }
                .onFailure { err -> _toastEvents.tryEmit(err.localizedMessage ?: "Failed to save settings") }
        }
    }

    fun adminUpdateTicketStatus(ticketId: String, status: String) {
        viewModelScope.launch {
            repository.adminUpdateTicketStatus(ticketId, status)
                .onSuccess { _toastEvents.tryEmit("Ticket marked $status") }
                .onFailure { err -> _toastEvents.tryEmit(err.localizedMessage ?: "Update failed") }
        }
    }

    fun adminResetLeaderboard(targetUserId: String) {
        viewModelScope.launch {
            repository.adminResetLeaderboardScore(targetUserId)
                .onSuccess { _toastEvents.tryEmit("Leaderboard score moderated") }
                .onFailure { err -> _toastEvents.tryEmit(err.localizedMessage ?: "Moderation failed") }
        }
    }

    private companion object {
        const val TAG = "VeloraVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
