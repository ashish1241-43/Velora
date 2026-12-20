package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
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
import com.example.data.model.UnlockedAchievement
import com.example.data.model.UserProfile
import com.example.data.model.UserStats
import com.example.data.model.VipLevel
import com.example.data.model.VipTier
import com.example.data.model.VirtualTransaction
import com.example.data.model.VirtualWallet
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class VeloraRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank { "id_${System.currentTimeMillis()}" }

    private fun todayUtcKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date())
    }

    private fun yesterdayUtcKey(): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(cal.time)
    }

    private fun <T> safeSnapshotCatch(
        flow: Flow<T>,
        uid: String,
        operationType: OperationType,
        path: String
    ): Flow<T> = flow.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- Real-Time Streams ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            safeSnapshotCatch(
                db.collection("users").document(userId).snapshots().map { snap ->
                    if (snap.exists()) snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                },
                userId, OperationType.GET, path
            )
        )
    }

    fun observeWallet(userId: String): Flow<VirtualWallet?> = flow {
        val path = "virtualWallets/$userId"
        emitAll(
            safeSnapshotCatch(
                db.collection("virtualWallets").document(userId).snapshots().map { snap ->
                    if (snap.exists()) snap.toObject(VirtualWallet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                },
                userId, OperationType.GET, path
            )
        )
    }

    fun observeUserStats(userId: String): Flow<UserStats?> = flow {
        val path = "userStats/$userId"
        emitAll(
            safeSnapshotCatch(
                db.collection("userStats").document(userId).snapshots().map { snap ->
                    if (snap.exists()) snap.toObject(UserStats::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                },
                userId, OperationType.GET, path
            )
        )
    }

    fun observeTransactions(userId: String): Flow<List<VirtualTransaction>> = flow {
        val path = "virtualTransactions"
        emitAll(
            safeSnapshotCatch(
                db.collection(path)
                    .whereEqualTo("userId", userId)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(VirtualTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    },
                userId, OperationType.LIST, path
            )
        )
    }

    fun observeGameSessions(userId: String): Flow<List<GameSession>> = flow {
        val path = "gameSessions"
        emitAll(
            safeSnapshotCatch(
                db.collection(path)
                    .whereEqualTo("userId", userId)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(GameSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    },
                userId, OperationType.LIST, path
            )
        )
    }

    fun observeGames(): Flow<List<GameCatalogItem>> = flow {
        val uid = requireUserId()
        val path = "games"
        emitAll(
            safeSnapshotCatch(
                db.collection(path)
                    .whereEqualTo("enabled", true)
                    .snapshots()
                    .map { snap ->
                        val items = snap.toObjects(GameCatalogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        if (items.isEmpty()) VeloraDefaults.defaultGames else items.sortedBy { it.sortOrder }
                    },
                uid, OperationType.LIST, path
            )
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboards"
        emitAll(
            safeSnapshotCatch(
                db.collection(path)
                    .whereEqualTo("publicVisible", true)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.virtualPoints }
                    },
                uid, OperationType.LIST, path
            )
        )
    }

    fun observeDailyRewards(userId: String): Flow<List<DailyRewardClaim>> = flow {
        val path = "dailyRewards"
        emitAll(
            safeSnapshotCatch(
                db.collection(path)
                    .whereEqualTo("userId", userId)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(DailyRewardClaim::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    },
                userId, OperationType.LIST, path
            )
        )
    }

    fun observeMissions(): Flow<List<Mission>> = flow {
        val uid = requireUserId()
        val path = "missions"
        emitAll(
            safeSnapshotCatch(
                db.collection(path)
                    .whereEqualTo("active", true)
                    .snapshots()
                    .map { snap ->
                        val items = snap.toObjects(Mission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        items.ifEmpty { VeloraDefaults.defaultMissions }
                    },
                uid, OperationType.LIST, path
            )
        )
    }

    fun observeMissionProgress(userId: String): Flow<List<MissionProgress>> = flow {
        val path = "users/$userId/missionProgress"
        emitAll(
            safeSnapshotCatch(
                db.collection("users").document(userId).collection("missionProgress")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(MissionProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    },
                userId, OperationType.LIST, path
            )
        )
    }

    fun observeAchievements(): Flow<List<Achievement>> = flow {
        val uid = requireUserId()
        val path = "achievements"
        emitAll(
            safeSnapshotCatch(
                db.collection(path)
                    .whereEqualTo("active", true)
                    .snapshots()
                    .map { snap ->
                        val items = snap.toObjects(Achievement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        items.ifEmpty { VeloraDefaults.defaultAchievements }
                    },
                uid, OperationType.LIST, path
            )
        )
    }

    fun observeUnlockedAchievements(userId: String): Flow<List<UnlockedAchievement>> = flow {
        val path = "users/$userId/unlockedAchievements"
        emitAll(
            safeSnapshotCatch(
                db.collection("users").document(userId).collection("unlockedAchievements")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(UnlockedAchievement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    },
                userId, OperationType.LIST, path
            )
        )
    }

    fun observeVipLevels(): Flow<List<VipLevel>> = flow {
        val uid = requireUserId()
        val path = "vipLevels"
        emitAll(
            safeSnapshotCatch(
                db.collection(path)
                    .whereEqualTo("active", true)
                    .snapshots()
                    .map { snap ->
                        val items = snap.toObjects(VipLevel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        if (items.isEmpty()) VeloraDefaults.defaultVipLevels else items.sortedBy { it.rank }
                    },
                uid, OperationType.LIST, path
            )
        )
    }

    fun observeAnnouncements(): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        val path = "announcements"
        emitAll(
            safeSnapshotCatch(
                db.collection(path)
                    .whereEqualTo("active", true)
                    .snapshots()
                    .map { snap ->
                        val items = snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        if (items.isEmpty()) VeloraDefaults.defaultAnnouncements
                        else items.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    },
                uid, OperationType.LIST, path
            )
        )
    }

    fun observeMyTickets(userId: String): Flow<List<SupportTicket>> = flow {
        val path = "supportTickets"
        emitAll(
            safeSnapshotCatch(
                db.collection(path)
                    .whereEqualTo("userId", userId)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                    },
                userId, OperationType.LIST, path
            )
        )
    }

    fun observeTicketMessages(ticketId: String, userId: String): Flow<List<TicketMessage>> = flow {
        val path = "supportTickets/$ticketId/messages"
        emitAll(
            safeSnapshotCatch(
                db.collection("supportTickets").document(ticketId).collection("messages")
                    .whereEqualTo("ticketOwnerId", userId)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(TicketMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                    },
                userId, OperationType.LIST, path
            )
        )
    }

    fun observeTicketMessagesAdmin(ticketId: String, adminUid: String): Flow<List<TicketMessage>> = flow {
        val path = "supportTickets/$ticketId/messages"
        emitAll(
            safeSnapshotCatch(
                db.collection("supportTickets").document(ticketId).collection("messages")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(TicketMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                    },
                adminUid, OperationType.LIST, path
            )
        )
    }

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            safeSnapshotCatch(
                db.collection("users").document(userId).collection("notifications")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    },
                userId, OperationType.LIST, path
            )
        )
    }

    fun observeAdminSettings(): Flow<AdminSettings> = flow {
        val uid = requireUserId()
        val path = "adminSettings"
        emitAll(
            safeSnapshotCatch(
                db.collection(path)
                    .whereEqualTo("active", true)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(AdminSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .firstOrNull() ?: VeloraDefaults.defaultSettings
                    },
                uid, OperationType.LIST, path
            )
        )
    }

    fun observeAdminDoc(userId: String): Flow<Boolean> = flow {
        val path = "admins/$userId"
        emitAll(
            safeSnapshotCatch(
                db.collection("admins").document(userId).snapshots().map { it.exists() },
                userId, OperationType.GET, path
            )
        )
    }

    // --- Admin Streams ---

    fun observeAllUsersAdmin(adminUid: String): Flow<List<UserProfile>> = flow {
        emitAll(
            safeSnapshotCatch(
                db.collection("users").snapshots().map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                },
                adminUid, OperationType.LIST, "users"
            )
        )
    }

    fun observeAllWalletsAdmin(adminUid: String): Flow<List<VirtualWallet>> = flow {
        emitAll(
            safeSnapshotCatch(
                db.collection("virtualWallets").snapshots().map { snap ->
                    snap.toObjects(VirtualWallet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                },
                adminUid, OperationType.LIST, "virtualWallets"
            )
        )
    }

    fun observeAllGamesAdmin(adminUid: String): Flow<List<GameCatalogItem>> = flow {
        emitAll(
            safeSnapshotCatch(
                db.collection("games").snapshots().map { snap ->
                    val items = snap.toObjects(GameCatalogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    if (items.isEmpty()) VeloraDefaults.defaultGames else items.sortedBy { it.sortOrder }
                },
                adminUid, OperationType.LIST, "games"
            )
        )
    }

    fun observeAllMissionsAdmin(adminUid: String): Flow<List<Mission>> = flow {
        emitAll(
            safeSnapshotCatch(
                db.collection("missions").snapshots().map { snap ->
                    val items = snap.toObjects(Mission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    items.ifEmpty { VeloraDefaults.defaultMissions }
                },
                adminUid, OperationType.LIST, "missions"
            )
        )
    }

    fun observeAllAchievementsAdmin(adminUid: String): Flow<List<Achievement>> = flow {
        emitAll(
            safeSnapshotCatch(
                db.collection("achievements").snapshots().map { snap ->
                    val items = snap.toObjects(Achievement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    items.ifEmpty { VeloraDefaults.defaultAchievements }
                },
                adminUid, OperationType.LIST, "achievements"
            )
        )
    }

    fun observeAllTicketsAdmin(adminUid: String): Flow<List<SupportTicket>> = flow {
        emitAll(
            safeSnapshotCatch(
                db.collection("supportTickets").snapshots().map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                },
                adminUid, OperationType.LIST, "supportTickets"
            )
        )
    }

    fun observeAdminLogs(adminUid: String): Flow<List<AdminLog>> = flow {
        emitAll(
            safeSnapshotCatch(
                db.collection("adminLogs").orderBy("createdAt", Query.Direction.DESCENDING).limit(100)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(AdminLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    },
                adminUid, OperationType.LIST, "adminLogs"
            )
        )
    }

    // --- Account Bootstrap & Mutations ---

    suspend fun ensureUserBootstrapped(email: String, displayName: String?): Result<Unit> {
        var currentPath = "users"
        return try {
            val uid = requireUserId()
            val cleanUsername = (displayName?.trim()?.takeIf { it.length >= 3 }
                ?: email.substringBefore("@").ifBlank { "VeloraPlayer" })
                .replace(Regex("[^a-zA-Z0-9_ ]"), "")
                .trim()
                .take(20)
                .let { if (it.length < 3) "Player_${uid.take(4)}" else it }

            val userRef = db.collection("users").document(uid)
            val statsRef = db.collection("userStats").document(uid)
            val walletRef = db.collection("virtualWallets").document(uid)
            val lbRef = db.collection("leaderboards").document(uid)

            currentPath = userRef.path
            val userSnap = userRef.get().await()
            val walletSnap = walletRef.get().await()
            val statsSnap = statsRef.get().await()
            val lbSnap = lbRef.get().await()

            val batch = db.batch()
            var hasWrites = false

            if (!userSnap.exists()) {
                hasWrites = true
                batch.set(
                    userRef,
                    mapOf(
                        "userId" to uid,
                        "username" to cleanUsername,
                        "avatarId" to "crown",
                        "email" to email.take(160),
                        "role" to "USER",
                        "suspended" to false,
                        "soundEnabled" to true,
                        "animationsEnabled" to true,
                        "notificationsEnabled" to true,
                        "privacyPublicProfile" to true,
                        "vipLevel" to "BRONZE",
                        "xp" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (!statsSnap.exists()) {
                hasWrites = true
                batch.set(
                    statsRef,
                    mapOf(
                        "userId" to uid,
                        "gamesPlayed" to 0L,
                        "gamesWon" to 0L,
                        "totalVirtualPointsEarned" to 0L,
                        "highestWin" to 0L,
                        "currentStreak" to 0L,
                        "longestStreak" to 0L,
                        "slotsPlayed" to 0L,
                        "roulettePlayed" to 0L,
                        "blackjackPlayed" to 0L,
                        "pokerPlayed" to 0L,
                        "dicePlayed" to 0L,
                        "crashPlayed" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (!walletSnap.exists()) {
                hasWrites = true
                batch.set(
                    walletRef,
                    mapOf(
                        "userId" to uid,
                        "balance" to 10000L,
                        "totalEarned" to 10000L,
                        "totalBonusClaimed" to 10000L,
                        "totalSpentInGames" to 0L,
                        "lastDailyClaimDay" to "",
                        "dailyStreak" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val txRef = db.collection("virtualTransactions").document("welcome_${sanitizeId(uid)}")
                batch.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "WELCOME_BONUS",
                        "amount" to 10000L,
                        "balanceAfter" to 10000L,
                        "description" to "Welcome to VELORA — 10,000 Free Virtual Coins",
                        "gameId" to "",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                val notifRef = db.collection("users").document(uid).collection("notifications").document("welcome_msg")
                batch.set(
                    notifRef,
                    mapOf(
                        "title" to "Welcome to VELORA!",
                        "body" to "You received 10,000 free virtual coins to explore all 6 games.",
                        "category" to "REWARD",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (!lbSnap.exists()) {
                hasWrites = true
                batch.set(
                    lbRef,
                    mapOf(
                        "userId" to uid,
                        "username" to cleanUsername,
                        "avatarId" to "crown",
                        "vipLevel" to "BRONZE",
                        "xp" to 0L,
                        "virtualPoints" to 10000L,
                        "dailyPoints" to 0L,
                        "weeklyPoints" to 0L,
                        "monthlyPoints" to 0L,
                        "gamesPlayed" to 0L,
                        "publicVisible" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (hasWrites) {
                batch.commit().await()
            }

            // If bootstrapped admin email is signed in, seed platform catalog if absent
            if (email.equals("pavanraj60273@gmail.com", ignoreCase = true) &&
                auth.currentUser?.isEmailVerified == true
            ) {
                seedAdminDefaultsIfEmpty(uid, email)
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    private suspend fun seedAdminDefaultsIfEmpty(adminUid: String, adminEmail: String) {
        try {
            val gamesSnap = db.collection("games").limit(1).get().await()
            if (gamesSnap.isEmpty) {
                val batch = db.batch()
                batch.set(
                    db.collection("admins").document(adminUid),
                    mapOf(
                        "uid" to adminUid,
                        "email" to adminEmail,
                        "grantedBy" to "system_bootstrap",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                VeloraDefaults.defaultGames.forEach { game ->
                    batch.set(
                        db.collection("games").document(game.id),
                        mapOf(
                            "slug" to game.slug,
                            "title" to game.title,
                            "category" to game.category,
                            "description" to game.description,
                            "badge" to game.badge,
                            "enabled" to game.enabled,
                            "minStake" to game.minStake,
                            "maxStake" to game.maxStake,
                            "sortOrder" to game.sortOrder,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                VeloraDefaults.defaultVipLevels.forEach { level ->
                    batch.set(
                        db.collection("vipLevels").document(level.levelId),
                        mapOf(
                            "levelId" to level.levelId,
                            "name" to level.name,
                            "rank" to level.rank,
                            "minXp" to level.minXp,
                            "perkSummary" to level.perkSummary,
                            "active" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                VeloraDefaults.defaultMissions.forEach { m ->
                    batch.set(
                        db.collection("missions").document(m.id),
                        mapOf(
                            "title" to m.title,
                            "description" to m.description,
                            "missionType" to m.missionType,
                            "targetCount" to m.targetCount,
                            "rewardCoins" to m.rewardCoins,
                            "rewardXp" to m.rewardXp,
                            "active" to m.active,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                VeloraDefaults.defaultAchievements.forEach { a ->
                    batch.set(
                        db.collection("achievements").document(a.id),
                        mapOf(
                            "title" to a.title,
                            "description" to a.description,
                            "iconKey" to a.iconKey,
                            "rewardCoins" to a.rewardCoins,
                            "rewardXp" to a.rewardXp,
                            "threshold" to a.threshold,
                            "category" to a.category,
                            "active" to a.active,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                VeloraDefaults.defaultAnnouncements.forEach { ann ->
                    batch.set(
                        db.collection("announcements").document(ann.id),
                        mapOf(
                            "title" to ann.title,
                            "message" to ann.message,
                            "category" to ann.category,
                            "active" to ann.active,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                val settings = VeloraDefaults.defaultSettings
                batch.set(
                    db.collection("adminSettings").document("global"),
                    mapOf(
                        "appTitle" to settings.appTitle,
                        "tagline" to settings.tagline,
                        "maintenanceMode" to settings.maintenanceMode,
                        "supportEmail" to settings.supportEmail,
                        "supportHours" to settings.supportHours,
                        "dailyBaseReward" to settings.dailyBaseReward,
                        "active" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "admin_seed")
        }
    }

    suspend fun recordGameOutcome(
        gameId: String,
        gameName: String,
        stake: Long,
        payout: Long,
        outcome: String,
        summary: String,
        activeMissions: List<Mission>,
        activeAchievements: List<Achievement>
    ): Result<Long> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Must be signed in"))
        var currentPath = "virtualWallets/$uid"
        return try {
            require(stake in 10L..100000L) { "Stake must be between 10 and 100,000 coins" }
            require(payout in 0L..1000000L) { "Payout out of bounds" }
            val xpEarned = (stake / 25L).coerceIn(10L, 120L) + if (outcome == "WIN") 25L else 5L
            val netChange = payout - stake

            val walletRef = db.collection("virtualWallets").document(uid)
            val userRef = db.collection("users").document(uid)
            val statsRef = db.collection("userStats").document(uid)
            val lbRef = db.collection("leaderboards").document(uid)
            val sessionRef = db.collection("gameSessions").document("gs_${UUID.randomUUID().toString().replace("-", "").take(16)}")
            val txRef = db.collection("virtualTransactions").document("tx_${UUID.randomUUID().toString().replace("-", "").take(16)}")

            var newBalanceResult = 0L
            var newGamesPlayed = 0L
            var newGamesWon = 0L
            var newTotalEarned = 0L
            var leveledUpTier: VipTier? = null

            db.runTransaction { tx ->
                val walletSnap = tx.get(walletRef)
                val userSnap = tx.get(userRef)
                val statsSnap = tx.get(statsRef)
                val lbSnap = tx.get(lbRef)

                val suspended = userSnap.getBoolean("suspended") ?: false
                if (suspended) throw IllegalStateException("Account is currently suspended.")

                val currentBalance = walletSnap.getLong("balance") ?: 0L
                if (currentBalance < stake) {
                    throw IllegalStateException("Insufficient virtual coins ($currentBalance available).")
                }

                val newBalance = (currentBalance - stake + payout).coerceAtLeast(0L)
                newBalanceResult = newBalance
                val totalEarned = (walletSnap.getLong("totalEarned") ?: 0L) + payout
                val totalSpent = (walletSnap.getLong("totalSpentInGames") ?: 0L) + stake

                val oldXp = userSnap.getLong("xp") ?: 0L
                val newXp = oldXp + xpEarned
                val oldTier = VipTier.fromString(userSnap.getString("vipLevel") ?: "BRONZE")
                val newTier = VipTier.forXp(newXp)
                if (newTier.rank > oldTier.rank) {
                    leveledUpTier = newTier
                }

                newGamesPlayed = (statsSnap.getLong("gamesPlayed") ?: 0L) + 1L
                val wonDelta = if (outcome == "WIN") 1L else 0L
                newGamesWon = (statsSnap.getLong("gamesWon") ?: 0L) + wonDelta
                newTotalEarned = (statsSnap.getLong("totalVirtualPointsEarned") ?: 0L) + payout
                val oldHighest = statsSnap.getLong("highestWin") ?: 0L
                val newHighest = maxOf(oldHighest, payout)
                val oldStreak = statsSnap.getLong("currentStreak") ?: 0L
                val newStreak = if (outcome == "WIN") oldStreak + 1L else 0L
                val oldLongest = statsSnap.getLong("longestStreak") ?: 0L
                val newLongest = maxOf(oldLongest, newStreak)

                val gameCountField = when (gameId) {
                    "slots" -> "slotsPlayed"
                    "roulette" -> "roulettePlayed"
                    "blackjack" -> "blackjackPlayed"
                    "video_poker" -> "pokerPlayed"
                    "dice" -> "dicePlayed"
                    "crash" -> "crashPlayed"
                    else -> "slotsPlayed"
                }
                val newGameCount = (statsSnap.getLong(gameCountField) ?: 0L) + 1L

                tx.update(
                    walletRef,
                    mapOf(
                        "balance" to newBalance,
                        "totalEarned" to totalEarned,
                        "totalSpentInGames" to totalSpent,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.update(
                    userRef,
                    mapOf(
                        "xp" to newXp,
                        "vipLevel" to newTier.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.update(
                    statsRef,
                    mapOf(
                        "gamesPlayed" to newGamesPlayed,
                        "gamesWon" to newGamesWon,
                        "totalVirtualPointsEarned" to newTotalEarned,
                        "highestWin" to newHighest,
                        "currentStreak" to newStreak,
                        "longestStreak" to newLongest,
                        gameCountField to newGameCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (lbSnap.exists()) {
                    val prevDaily = lbSnap.getLong("dailyPoints") ?: 0L
                    val prevWeekly = lbSnap.getLong("weeklyPoints") ?: 0L
                    val prevMonthly = lbSnap.getLong("monthlyPoints") ?: 0L
                    val pointGain = if (payout > 0L) payout else 0L
                    tx.update(
                        lbRef,
                        mapOf(
                            "xp" to newXp,
                            "vipLevel" to newTier.name,
                            "virtualPoints" to newBalance,
                            "dailyPoints" to (prevDaily + pointGain),
                            "weeklyPoints" to (prevWeekly + pointGain),
                            "monthlyPoints" to (prevMonthly + pointGain),
                            "gamesPlayed" to newGamesPlayed,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                tx.set(
                    sessionRef,
                    mapOf(
                        "userId" to uid,
                        "gameId" to gameId,
                        "gameName" to gameName.take(48),
                        "stake" to stake,
                        "payout" to payout,
                        "netChange" to netChange,
                        "xpEarned" to xpEarned,
                        "outcome" to outcome,
                        "summary" to summary.take(200),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to if (payout > 0L) "GAME_WIN" else "GAME_PLAY",
                        "amount" to netChange,
                        "balanceAfter" to newBalance,
                        "description" to "$gameName ($outcome): ${if (netChange >= 0) "+$netChange" else "$netChange"} coins",
                        "gameId" to gameId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            // Post-round notifications, mission progress & achievement unlocks
            leveledUpTier?.let { tier ->
                addNotification(
                    uid,
                    "VIP Rank Up: ${tier.displayName}!",
                    "You unlocked ${tier.displayName} VIP perks and profile frame.",
                    "VIP"
                )
            }

            updateMissionsAfterGame(uid, outcome == "WIN", activeMissions)
            checkAndUnlockAchievements(uid, newGamesPlayed, newGamesWon, newTotalEarned, activeAchievements)

            Result.success(newBalanceResult)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    private suspend fun updateMissionsAfterGame(uid: String, isWin: Boolean, missions: List<Mission>) {
        try {
            for (mission in missions) {
                val shouldIncrement = when (mission.missionType) {
                    "PLAY_GAMES" -> true
                    "WIN_GAMES" -> isWin
                    else -> true
                }
                if (!shouldIncrement) continue
                val progressRef = db.collection("users").document(uid)
                    .collection("missionProgress").document(sanitizeId(mission.id))
                val snap = progressRef.get().await()
                if (!snap.exists()) {
                    progressRef.set(
                        mapOf(
                            "missionId" to sanitizeId(mission.id),
                            "progress" to 1L.coerceAtMost(mission.targetCount),
                            "targetCount" to mission.targetCount,
                            "claimed" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    val claimed = snap.getBoolean("claimed") ?: false
                    val current = snap.getLong("progress") ?: 0L
                    if (!claimed && current < mission.targetCount) {
                        val next = (current + 1L).coerceAtMost(mission.targetCount)
                        progressRef.update(
                            mapOf(
                                "progress" to next,
                                "targetCount" to mission.targetCount,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/missionProgress")
        }
    }

    private suspend fun checkAndUnlockAchievements(
        uid: String,
        gamesPlayed: Long,
        gamesWon: Long,
        totalPoints: Long,
        achievements: List<Achievement>
    ) {
        try {
            for (ach in achievements) {
                val met = when (ach.category) {
                    "GAMES" -> gamesPlayed >= ach.threshold
                    "WINS" -> gamesWon >= ach.threshold
                    "POINTS" -> totalPoints >= ach.threshold
                    else -> gamesPlayed >= ach.threshold
                }
                if (!met) continue
                val achId = sanitizeId(ach.id)
                val unlockedRef = db.collection("users").document(uid)
                    .collection("unlockedAchievements").document(achId)
                if (unlockedRef.get().await().exists()) continue

                db.runTransaction { tx ->
                    if (tx.get(unlockedRef).exists()) return@runTransaction
                    val walletRef = db.collection("virtualWallets").document(uid)
                    val userRef = db.collection("users").document(uid)
                    val lbRef = db.collection("leaderboards").document(uid)
                    val walletSnap = tx.get(walletRef)
                    val userSnap = tx.get(userRef)

                    val newBal = (walletSnap.getLong("balance") ?: 0L) + ach.rewardCoins
                    val newEarned = (walletSnap.getLong("totalEarned") ?: 0L) + ach.rewardCoins
                    val newBonus = (walletSnap.getLong("totalBonusClaimed") ?: 0L) + ach.rewardCoins
                    val newXp = (userSnap.getLong("xp") ?: 0L) + ach.rewardXp
                    val newTier = VipTier.forXp(newXp)

                    tx.set(
                        unlockedRef,
                        mapOf(
                            "achievementId" to achId,
                            "title" to ach.title.take(64),
                            "rewardCoins" to ach.rewardCoins,
                            "rewardXp" to ach.rewardXp,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        walletRef,
                        mapOf(
                            "balance" to newBal,
                            "totalEarned" to newEarned,
                            "totalBonusClaimed" to newBonus,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        userRef,
                        mapOf(
                            "xp" to newXp,
                            "vipLevel" to newTier.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    if (tx.get(lbRef).exists()) {
                        tx.update(
                            lbRef,
                            mapOf(
                                "xp" to newXp,
                                "vipLevel" to newTier.name,
                                "virtualPoints" to newBal,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    val txRef = db.collection("virtualTransactions").document("ach_${achId}_${uid.take(8)}")
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to uid,
                            "type" to "ACHIEVEMENT_REWARD",
                            "amount" to ach.rewardCoins,
                            "balanceAfter" to newBal,
                            "description" to "Achievement Unlocked: ${ach.title}",
                            "gameId" to "",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }.await()

                addNotification(
                    uid,
                    "Achievement Unlocked: ${ach.title}",
                    "Earned +${ach.rewardCoins} coins and +${ach.rewardXp} XP!",
                    "ACHIEVEMENT"
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/unlockedAchievements")
        }
    }

    suspend fun claimDailyReward(baseReward: Long = 500L): Result<DailyRewardClaim> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Must be signed in"))
        val dayKey = todayUtcKey()
        val yesterdayKey = yesterdayUtcKey()
        val claimId = "${uid}_${dayKey}"
        val claimRef = db.collection("dailyRewards").document(claimId)

        return try {
            var awardedClaim = DailyRewardClaim()
            db.runTransaction { tx ->
                if (tx.get(claimRef).exists()) {
                    throw IllegalStateException("Daily reward already claimed today.")
                }
                val walletRef = db.collection("virtualWallets").document(uid)
                val userRef = db.collection("users").document(uid)
                val lbRef = db.collection("leaderboards").document(uid)

                val walletSnap = tx.get(walletRef)
                val userSnap = tx.get(userRef)

                val lastDay = walletSnap.getString("lastDailyClaimDay") ?: ""
                val prevStreak = walletSnap.getLong("dailyStreak") ?: 0L
                val newStreak = if (lastDay == yesterdayKey) prevStreak + 1L else 1L

                val vipTier = VipTier.fromString(userSnap.getString("vipLevel") ?: "BRONZE")
                val vipBoost = when (vipTier) {
                    VipTier.BRONZE -> 1.0
                    VipTier.SILVER -> 1.1
                    VipTier.GOLD -> 1.25
                    VipTier.PLATINUM -> 1.4
                    VipTier.DIAMOND -> 1.6
                    VipTier.ELITE -> 2.0
                }
                val streakBonus = ((newStreak - 1L).coerceAtMost(6L)) * 100L
                val coinsAwarded = ((baseReward + streakBonus) * vipBoost).toLong().coerceIn(100L, 50000L)
                val xpAwarded = 75L + (newStreak * 10L).coerceAtMost(100L)

                val newBalance = (walletSnap.getLong("balance") ?: 0L) + coinsAwarded
                val newEarned = (walletSnap.getLong("totalEarned") ?: 0L) + coinsAwarded
                val newBonus = (walletSnap.getLong("totalBonusClaimed") ?: 0L) + coinsAwarded
                val newXp = (userSnap.getLong("xp") ?: 0L) + xpAwarded
                val newTier = VipTier.forXp(newXp)

                tx.set(
                    claimRef,
                    mapOf(
                        "userId" to uid,
                        "dayKey" to dayKey,
                        "streakDay" to newStreak,
                        "coinsAwarded" to coinsAwarded,
                        "xpAwarded" to xpAwarded,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    walletRef,
                    mapOf(
                        "balance" to newBalance,
                        "totalEarned" to newEarned,
                        "totalBonusClaimed" to newBonus,
                        "lastDailyClaimDay" to dayKey,
                        "dailyStreak" to newStreak,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    userRef,
                    mapOf(
                        "xp" to newXp,
                        "vipLevel" to newTier.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (tx.get(lbRef).exists()) {
                    tx.update(
                        lbRef,
                        mapOf(
                            "xp" to newXp,
                            "vipLevel" to newTier.name,
                            "virtualPoints" to newBalance,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                val txRef = db.collection("virtualTransactions").document("daily_${sanitizeId(claimId)}")
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "DAILY_REWARD",
                        "amount" to coinsAwarded,
                        "balanceAfter" to newBalance,
                        "description" to "Daily Bonus (Day $newStreak Streak)",
                        "gameId" to "",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                awardedClaim = DailyRewardClaim(
                    id = claimId,
                    userId = uid,
                    dayKey = dayKey,
                    streakDay = newStreak,
                    coinsAwarded = coinsAwarded,
                    xpAwarded = xpAwarded
                )
            }.await()

            addNotification(
                uid,
                "Daily Reward Claimed!",
                "+${awardedClaim.coinsAwarded} virtual coins & +${awardedClaim.xpAwarded} XP (Streak Day ${awardedClaim.streakDay}).",
                "REWARD"
            )
            Result.success(awardedClaim)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, claimRef.path)
            Result.failure(e)
        }
    }

    suspend fun claimMissionReward(mission: Mission): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Must be signed in"))
        val missionId = sanitizeId(mission.id)
        val progressRef = db.collection("users").document(uid).collection("missionProgress").document(missionId)

        return try {
            db.runTransaction { tx ->
                val pSnap = tx.get(progressRef)
                if (!pSnap.exists()) throw IllegalStateException("Mission progress not started yet.")
                val claimed = pSnap.getBoolean("claimed") ?: false
                if (claimed) throw IllegalStateException("Mission reward already claimed.")
                val progress = pSnap.getLong("progress") ?: 0L
                if (progress < mission.targetCount) throw IllegalStateException("Mission not yet completed.")

                val walletRef = db.collection("virtualWallets").document(uid)
                val userRef = db.collection("users").document(uid)
                val lbRef = db.collection("leaderboards").document(uid)

                val walletSnap = tx.get(walletRef)
                val userSnap = tx.get(userRef)

                val newBalance = (walletSnap.getLong("balance") ?: 0L) + mission.rewardCoins
                val newEarned = (walletSnap.getLong("totalEarned") ?: 0L) + mission.rewardCoins
                val newBonus = (walletSnap.getLong("totalBonusClaimed") ?: 0L) + mission.rewardCoins
                val newXp = (userSnap.getLong("xp") ?: 0L) + mission.rewardXp
                val newTier = VipTier.forXp(newXp)

                tx.update(
                    progressRef,
                    mapOf(
                        "claimed" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    walletRef,
                    mapOf(
                        "balance" to newBalance,
                        "totalEarned" to newEarned,
                        "totalBonusClaimed" to newBonus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    userRef,
                    mapOf(
                        "xp" to newXp,
                        "vipLevel" to newTier.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (tx.get(lbRef).exists()) {
                    tx.update(
                        lbRef,
                        mapOf(
                            "xp" to newXp,
                            "vipLevel" to newTier.name,
                            "virtualPoints" to newBalance,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                val txRef = db.collection("virtualTransactions").document("mis_${missionId}_${uid.take(8)}")
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "MISSION_REWARD",
                        "amount" to mission.rewardCoins,
                        "balanceAfter" to newBalance,
                        "description" to "Mission Claimed: ${mission.title}",
                        "gameId" to "",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            addNotification(
                uid,
                "Mission Completed: ${mission.title}",
                "Claimed +${mission.rewardCoins} coins & +${mission.rewardXp} XP!",
                "MISSION"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, progressRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileAndSettings(
        username: String,
        avatarId: String,
        soundEnabled: Boolean,
        animationsEnabled: Boolean,
        notificationsEnabled: Boolean,
        privacyPublicProfile: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Must be signed in"))
        val cleanName = username.trim()
        if (cleanName.length !in 3..24) {
            return Result.failure(IllegalArgumentException("Username must be 3 to 24 characters."))
        }
        val userRef = db.collection("users").document(uid)
        val lbRef = db.collection("leaderboards").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "username" to cleanName,
                    "avatarId" to avatarId,
                    "soundEnabled" to soundEnabled,
                    "animationsEnabled" to animationsEnabled,
                    "notificationsEnabled" to notificationsEnabled,
                    "privacyPublicProfile" to privacyPublicProfile,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                lbRef,
                mapOf(
                    "username" to cleanName,
                    "avatarId" to avatarId,
                    "publicVisible" to privacyPublicProfile,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    // --- Notifications ---

    suspend fun addNotification(uid: String, title: String, body: String, category: String) {
        try {
            val id = "ntf_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            db.collection("users").document(uid).collection("notifications").document(id)
                .set(
                    mapOf(
                        "title" to title.take(80),
                        "body" to body.take(240),
                        "category" to category.take(32),
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/notifications")
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val ref = db.collection("users").document(uid).collection("notifications").document(notificationId)
        return try {
            ref.update(mapOf("read" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun clearAllNotifications(notifications: List<NotificationItem>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val batch = db.batch()
            notifications.forEach { n ->
                if (n.id.isNotBlank()) {
                    batch.delete(db.collection("users").document(uid).collection("notifications").document(n.id))
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid/notifications")
            Result.failure(e)
        }
    }

    // --- Support Tickets ---

    suspend fun createSupportTicket(
        username: String,
        category: String,
        subject: String,
        message: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (subject.trim().length !in 3..100) {
            return Result.failure(IllegalArgumentException("Subject must be 3 to 100 characters."))
        }
        if (message.trim().isEmpty() || message.trim().length > 500) {
            return Result.failure(IllegalArgumentException("Message must be 1 to 500 characters."))
        }
        val ticketId = "tkt_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        val ticketRef = db.collection("supportTickets").document(ticketId)
        val msgRef = ticketRef.collection("messages").document("msg_001")
        return try {
            val batch = db.batch()
            batch.set(
                ticketRef,
                mapOf(
                    "userId" to uid,
                    "username" to username.take(32),
                    "category" to category.take(40),
                    "subject" to subject.trim().take(100),
                    "status" to "OPEN",
                    "lastMessage" to message.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                msgRef,
                mapOf(
                    "ticketOwnerId" to uid,
                    "senderId" to uid,
                    "senderName" to username.take(32),
                    "senderRole" to "USER",
                    "body" to message.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(ticketId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ticketRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendTicketReply(
        ticket: SupportTicket,
        senderName: String,
        isAdminReply: Boolean,
        body: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (body.trim().isEmpty() || body.trim().length > 500) {
            return Result.failure(IllegalArgumentException("Reply must be 1 to 500 characters."))
        }
        val ticketRef = db.collection("supportTickets").document(ticket.id)
        val msgRef = ticketRef.collection("messages").document("msg_${UUID.randomUUID().toString().replace("-", "").take(12)}")
        return try {
            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "ticketOwnerId" to ticket.userId,
                    "senderId" to uid,
                    "senderName" to senderName.take(32),
                    "senderRole" to if (isAdminReply) "ADMIN" else "USER",
                    "body" to body.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val ticketUpdate = mutableMapOf<String, Any>(
                "lastMessage" to body.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isAdminReply && ticket.status == "OPEN") {
                ticketUpdate["status"] = "IN_PROGRESS"
            }
            batch.update(ticketRef, ticketUpdate)
            batch.commit().await()

            if (isAdminReply) {
                addNotification(
                    ticket.userId,
                    "Support Reply: ${ticket.subject}",
                    body.trim().take(180),
                    "SUPPORT"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, msgRef.path)
            Result.failure(e)
        }
    }

    // --- Admin Actions (All server-verified via Firestore rules + logged to adminLogs) ---

    private fun logAdminAction(
        batch: com.google.firebase.firestore.WriteBatch,
        action: String,
        targetId: String,
        details: String
    ) {
        val adminUid = auth.currentUser?.uid ?: return
        val adminEmail = auth.currentUser?.email ?: "admin"
        val logRef = db.collection("adminLogs").document("log_${UUID.randomUUID().toString().replace("-", "").take(16)}")
        batch.set(
            logRef,
            mapOf(
                "adminUid" to adminUid,
                "adminEmail" to adminEmail.take(160),
                "action" to action.take(64),
                "targetId" to targetId.take(128),
                "details" to details.take(300),
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
    }

    suspend fun adminAdjustWallet(targetUserId: String, deltaAmount: Long, reason: String): Result<Unit> {
        val adminUid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (deltaAmount == 0L) return Result.failure(IllegalArgumentException("Amount cannot be 0"))
        val walletRef = db.collection("virtualWallets").document(targetUserId)
        val lbRef = db.collection("leaderboards").document(targetUserId)
        return try {
            db.runTransaction { tx ->
                val wSnap = tx.get(walletRef)
                val curr = wSnap.getLong("balance") ?: 0L
                val next = (curr + deltaAmount).coerceAtLeast(0L)
                val prevEarned = wSnap.getLong("totalEarned") ?: 0L
                val prevBonus = wSnap.getLong("totalBonusClaimed") ?: 0L
                tx.update(
                    walletRef,
                    mapOf(
                        "balance" to next,
                        "totalEarned" to if (deltaAmount > 0) prevEarned + deltaAmount else prevEarned,
                        "totalBonusClaimed" to if (deltaAmount > 0) prevBonus + deltaAmount else prevBonus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (tx.get(lbRef).exists()) {
                    tx.update(lbRef, mapOf("virtualPoints" to next, "updatedAt" to FieldValue.serverTimestamp()))
                }
                val txRef = db.collection("virtualTransactions").document("adm_${UUID.randomUUID().toString().replace("-", "").take(14)}")
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to targetUserId,
                        "type" to if (deltaAmount > 0) "ADMIN_GRANT" else "ADMIN_DEDUCT",
                        "amount" to deltaAmount,
                        "balanceAfter" to next,
                        "description" to reason.ifBlank { if (deltaAmount > 0) "Admin promo grant" else "Admin adjustment" }.take(160),
                        "gameId" to "",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                val logRef = db.collection("adminLogs").document("log_${UUID.randomUUID().toString().replace("-", "").take(16)}")
                tx.set(
                    logRef,
                    mapOf(
                        "adminUid" to adminUid,
                        "adminEmail" to (auth.currentUser?.email ?: "admin"),
                        "action" to if (deltaAmount > 0) "GRANT_COINS" else "DEDUCT_COINS",
                        "targetId" to targetUserId,
                        "details" to "Adjusted by $deltaAmount coins. Reason: $reason".take(300),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, walletRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleUserSuspended(targetUserId: String, suspend: Boolean): Result<Unit> {
        val userRef = db.collection("users").document(targetUserId)
        return try {
            val batch = db.batch()
            batch.update(userRef, mapOf("suspended" to suspend, "updatedAt" to FieldValue.serverTimestamp()))
            logAdminAction(batch, if (suspend) "SUSPEND_USER" else "REACTIVATE_USER", targetUserId, "suspended=$suspend")
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminSetUserRole(targetUserId: String, targetEmail: String, makeAdmin: Boolean): Result<Unit> {
        val adminUid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val userRef = db.collection("users").document(targetUserId)
        val adminDocRef = db.collection("admins").document(targetUserId)
        return try {
            val batch = db.batch()
            batch.update(userRef, mapOf("role" to if (makeAdmin) "ADMIN" else "USER", "updatedAt" to FieldValue.serverTimestamp()))
            if (makeAdmin) {
                batch.set(
                    adminDocRef,
                    mapOf(
                        "uid" to targetUserId,
                        "email" to targetEmail.ifBlank { "user@velora" }.take(160),
                        "grantedBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            } else if (targetUserId != adminUid) {
                batch.delete(adminDocRef)
            }
            logAdminAction(batch, "SET_USER_ROLE", targetUserId, "role=${if (makeAdmin) "ADMIN" else "USER"}")
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveGame(game: GameCatalogItem): Result<Unit> {
        val id = sanitizeId(game.id.ifBlank { game.slug })
        val ref = db.collection("games").document(id)
        return try {
            val batch = db.batch()
            batch.set(
                ref,
                mapOf(
                    "slug" to game.slug.take(32),
                    "title" to game.title.take(48),
                    "category" to game.category,
                    "description" to game.description.take(240),
                    "badge" to game.badge.take(16),
                    "enabled" to game.enabled,
                    "minStake" to game.minStake.coerceIn(1L, 10000L),
                    "maxStake" to game.maxStake.coerceIn(game.minStake, 100000L),
                    "sortOrder" to game.sortOrder.coerceIn(0L, 100L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            logAdminAction(batch, "SAVE_GAME", id, "title=${game.title}, enabled=${game.enabled}")
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveMission(mission: Mission): Result<Unit> {
        val id = sanitizeId(mission.id.ifBlank { "mis_${System.currentTimeMillis()}" })
        val ref = db.collection("missions").document(id)
        return try {
            val batch = db.batch()
            batch.set(
                ref,
                mapOf(
                    "title" to mission.title.take(64),
                    "description" to mission.description.take(200),
                    "missionType" to mission.missionType.take(32),
                    "targetCount" to mission.targetCount.coerceIn(1L, 1000L),
                    "rewardCoins" to mission.rewardCoins.coerceIn(50L, 50000L),
                    "rewardXp" to mission.rewardXp.coerceIn(10L, 1000L),
                    "active" to mission.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            logAdminAction(batch, "SAVE_MISSION", id, "title=${mission.title}, active=${mission.active}")
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveAnnouncement(title: String, message: String, category: String): Result<Unit> {
        val id = "ann_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val ref = db.collection("announcements").document(id)
        return try {
            val batch = db.batch()
            batch.set(
                ref,
                mapOf(
                    "title" to title.trim().take(80),
                    "message" to message.trim().take(300),
                    "category" to category.take(32),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            logAdminAction(batch, "CREATE_ANNOUNCEMENT", id, title.take(80))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveSettings(settings: AdminSettings): Result<Unit> {
        val ref = db.collection("adminSettings").document("global")
        return try {
            val batch = db.batch()
            batch.set(
                ref,
                mapOf(
                    "appTitle" to settings.appTitle.trim().take(30),
                    "tagline" to settings.tagline.trim().take(80),
                    "maintenanceMode" to settings.maintenanceMode,
                    "supportEmail" to settings.supportEmail.trim().take(120),
                    "supportHours" to settings.supportHours.trim().take(80),
                    "dailyBaseReward" to settings.dailyBaseReward.coerceIn(100L, 25000L),
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            logAdminAction(batch, "UPDATE_SETTINGS", "global", "maintenance=${settings.maintenanceMode}, dailyBase=${settings.dailyBaseReward}")
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateTicketStatus(ticketId: String, newStatus: String): Result<Unit> {
        val ref = db.collection("supportTickets").document(ticketId)
        return try {
            val batch = db.batch()
            batch.update(ref, mapOf("status" to newStatus, "updatedAt" to FieldValue.serverTimestamp()))
            logAdminAction(batch, "UPDATE_TICKET_STATUS", ticketId, "status=$newStatus")
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun adminResetLeaderboardScore(targetUserId: String): Result<Unit> {
        val ref = db.collection("leaderboards").document(targetUserId)
        return try {
            val batch = db.batch()
            batch.update(
                ref,
                mapOf(
                    "dailyPoints" to 0L,
                    "weeklyPoints" to 0L,
                    "monthlyPoints" to 0L,
                    "virtualPoints" to 10000L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            logAdminAction(batch, "MODERATE_LEADERBOARD", targetUserId, "Reset suspicious leaderboard score")
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }
}
