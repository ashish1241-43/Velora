package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.firebase.signOutVelora
import com.example.data.model.UiState
import com.example.data.model.VipTier
import com.example.data.repository.VeloraDefaults
import com.example.data.repository.VeloraRepository
import com.example.ui.components.VeloraCrownLogo
import com.example.ui.components.VeloraTopHeader
import com.example.ui.components.formatCoins
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.RewardsMissionsScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.VipClubScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.games.BlackjackGameScreen
import com.example.ui.screens.games.CrashGameScreen
import com.example.ui.screens.games.DiceGameScreen
import com.example.ui.screens.games.RouletteGameScreen
import com.example.ui.screens.games.SlotsGameScreen
import com.example.ui.screens.games.VideoPokerGameScreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraBgSecondary
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraError
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraTheme
import com.example.ui.theme.VeloraWhite
import com.example.ui.viewmodel.VeloraViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object VeloraRoutes {
    const val HOME = "home"
    const val GAMES = "games"
    const val REWARDS = "rewards"
    const val WALLET = "wallet"
    const val VIP = "vip"
    const val LEADERBOARD = "leaderboard"
    const val PROFILE = "profile"
    const val SUPPORT = "support"
    const val ADMIN = "admin"
    const val GAME_SLOTS = "game/slots"
    const val GAME_ROULETTE = "game/roulette"
    const val GAME_BLACKJACK = "game/blackjack"
    const val GAME_POKER = "game/video_poker"
    const val GAME_DICE = "game/dice"
    const val GAME_CRASH = "game/crash"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VeloraTheme {
                VeloraAppRoot()
            }
        }
    }
}

@Composable
fun VeloraAppRoot(auth: FirebaseAuth = Firebase.auth) {
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
    } else {
        key(user.uid) {
            val viewModel: VeloraViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        VeloraViewModel(
                            repository = VeloraRepository(db),
                            currentUserId = user.uid,
                            currentUserEmail = user.email ?: "",
                            currentUserDisplayName = user.displayName,
                            isEmailVerified = user.isEmailVerified
                        )
                    }
                }
            )
            VeloraAuthenticatedShell(viewModel = viewModel)
        }
    }
}

@Composable
private fun VeloraAuthenticatedShell(viewModel: VeloraViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val profileUi by viewModel.profileState.collectAsStateWithLifecycle()
    val walletUi by viewModel.walletState.collectAsStateWithLifecycle()
    val statsUi by viewModel.statsState.collectAsStateWithLifecycle()
    val txUi by viewModel.transactionsState.collectAsStateWithLifecycle()
    val sessionsUi by viewModel.gameSessionsState.collectAsStateWithLifecycle()
    val gamesUi by viewModel.gamesState.collectAsStateWithLifecycle()
    val lbUi by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val dailyUi by viewModel.dailyRewardsState.collectAsStateWithLifecycle()
    val missionsUi by viewModel.missionsState.collectAsStateWithLifecycle()
    val missionProgressUi by viewModel.missionProgressState.collectAsStateWithLifecycle()
    val achievementsUi by viewModel.achievementsState.collectAsStateWithLifecycle()
    val unlockedAchUi by viewModel.unlockedAchievementsState.collectAsStateWithLifecycle()
    val vipUi by viewModel.vipLevelsState.collectAsStateWithLifecycle()
    val announcementsUi by viewModel.announcementsState.collectAsStateWithLifecycle()
    val ticketsUi by viewModel.myTicketsState.collectAsStateWithLifecycle()
    val ticketMessagesUi by viewModel.selectedTicketMessagesState.collectAsStateWithLifecycle()
    val notificationsUi by viewModel.notificationsState.collectAsStateWithLifecycle()
    val settingsUi by viewModel.adminSettingsState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdminState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val bootstrapError by viewModel.bootstrapError.collectAsStateWithLifecycle()

    // Admin streams
    val adminUsersUi by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val adminWalletsUi by viewModel.adminWalletsState.collectAsStateWithLifecycle()
    val adminGamesUi by viewModel.adminGamesState.collectAsStateWithLifecycle()
    val adminMissionsUi by viewModel.adminMissionsState.collectAsStateWithLifecycle()
    val adminTicketsUi by viewModel.adminTicketsState.collectAsStateWithLifecycle()
    val adminLogsUi by viewModel.adminLogsState.collectAsStateWithLifecycle()
    val selectedTicketId by viewModel.selectedTicketId.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val profile = (profileUi as? UiState.Success)?.data
    val wallet = (walletUi as? UiState.Success)?.data
    val stats = (statsUi as? UiState.Success)?.data
    val transactions = (txUi as? UiState.Success)?.data ?: emptyList()
    val sessions = (sessionsUi as? UiState.Success)?.data ?: emptyList()
    val games = (gamesUi as? UiState.Success)?.data ?: VeloraDefaults.defaultGames
    val leaderboard = (lbUi as? UiState.Success)?.data ?: emptyList()
    val dailyClaims = (dailyUi as? UiState.Success)?.data ?: emptyList()
    val missions = (missionsUi as? UiState.Success)?.data ?: VeloraDefaults.defaultMissions
    val missionProgress = (missionProgressUi as? UiState.Success)?.data ?: emptyList()
    val achievements = (achievementsUi as? UiState.Success)?.data ?: VeloraDefaults.defaultAchievements
    val unlockedAch = (unlockedAchUi as? UiState.Success)?.data ?: emptyList()
    val vipLevels = (vipUi as? UiState.Success)?.data ?: VeloraDefaults.defaultVipLevels
    val announcements = (announcementsUi as? UiState.Success)?.data ?: VeloraDefaults.defaultAnnouncements
    val myTickets = (ticketsUi as? UiState.Success)?.data ?: emptyList()
    val ticketMessages = (ticketMessagesUi as? UiState.Success)?.data ?: emptyList()
    val notifications = (notificationsUi as? UiState.Success)?.data ?: emptyList()
    val settings = (settingsUi as? UiState.Success)?.data ?: VeloraDefaults.defaultSettings

    val unreadCount = notifications.count { !it.read }
    val balance = wallet?.balance ?: 10000L
    val vipTier = VipTier.fromString(profile?.vipLevel ?: "BRONZE")

    var showNotificationsDialog by remember { mutableStateOf(false) }
    var rewardsInitialTab by remember { mutableIntStateOf(0) }
    var gamesInitialCategory by remember { mutableStateOf("ALL") }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: VeloraRoutes.HOME
    val isFullScreenGame = currentRoute.startsWith("game/")

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun launchGame(slug: String) {
        val route = when (slug) {
            "slots" -> VeloraRoutes.GAME_SLOTS
            "roulette" -> VeloraRoutes.GAME_ROULETTE
            "blackjack" -> VeloraRoutes.GAME_BLACKJACK
            "video_poker" -> VeloraRoutes.GAME_POKER
            "dice" -> VeloraRoutes.GAME_DICE
            "crash" -> VeloraRoutes.GAME_CRASH
            else -> VeloraRoutes.GAME_SLOTS
        }
        navController.navigate(route)
    }

    // Suspended or Maintenance block for non-admins
    if (profile?.suspended == true && !isAdmin) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().background(VeloraBgMain).padding(24.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Account Suspended", style = MaterialTheme.typography.headlineLarge.copy(color = VeloraError))
                Spacer(Modifier.height(8.dp))
                Text("Your VELORA account is currently suspended. Contact ${settings.supportEmail}.", color = VeloraTextSecondary)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { signOutVelora(credentialManager, scope) }) { Text("Sign Out") }
            }
        }
        return
    }

    if (settings.maintenanceMode && !isAdmin) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().background(VeloraBgMain).padding(24.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                VeloraCrownLogo(size = 56.dp)
                Spacer(Modifier.height(12.dp))
                Text("Scheduled Maintenance", style = MaterialTheme.typography.headlineLarge.copy(color = VeloraGold))
                Spacer(Modifier.height(8.dp))
                Text("VELORA is updating virtual game servers. Please check back shortly.", color = VeloraTextSecondary)
            }
        }
        return
    }

    val bottomItems = listOf(
        NavDestination(VeloraRoutes.HOME, "Home", Icons.Filled.Home),
        NavDestination(VeloraRoutes.GAMES, "Games", Icons.Filled.Casino),
        NavDestination(VeloraRoutes.REWARDS, "Rewards", Icons.Filled.CardGiftcard),
        NavDestination(VeloraRoutes.LEADERBOARD, "Rank", Icons.Filled.Leaderboard),
        NavDestination(VeloraRoutes.PROFILE, "Profile", Icons.Filled.Person)
    )

    val drawerItems = buildList {
        add(NavDestination(VeloraRoutes.HOME, "Dashboard", Icons.Filled.Home))
        add(NavDestination(VeloraRoutes.GAMES, "All Games", Icons.Filled.Casino))
        add(NavDestination(VeloraRoutes.WALLET, "Virtual Wallet", Icons.Filled.AccountBalanceWallet))
        add(NavDestination(VeloraRoutes.REWARDS, "Daily & Missions", Icons.Filled.CardGiftcard))
        add(NavDestination(VeloraRoutes.VIP, "VIP Club", Icons.Filled.Star))
        add(NavDestination(VeloraRoutes.LEADERBOARD, "Leaderboard", Icons.Filled.Leaderboard))
        add(NavDestination(VeloraRoutes.SUPPORT, "Support", Icons.Filled.SupportAgent))
        add(NavDestination(VeloraRoutes.PROFILE, "Profile & Settings", Icons.Filled.Person))
        if (isAdmin) {
            add(NavDestination(VeloraRoutes.ADMIN, "Admin Console", Icons.Filled.Shield))
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(VeloraBgMain)) {
        val isExpanded = maxWidth >= 700.dp

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = !isFullScreenGame,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = VeloraBgSecondary,
                    drawerContentColor = VeloraWhite,
                    modifier = Modifier.width(290.dp)
                ) {
                    Column(modifier = Modifier.fillMaxHeight().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                            VeloraCrownLogo(size = 32.dp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(settings.appTitle, style = MaterialTheme.typography.titleLarge.copy(color = VeloraWhite))
                                Text("${formatCoins(balance)} Coins", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = VeloraNeonGreen))
                            }
                        }
                        HorizontalDivider(color = VeloraSurfaceOutline, modifier = Modifier.padding(vertical = 8.dp))

                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(drawerItems) { item ->
                                NavigationDrawerItem(
                                    label = { Text(item.label) },
                                    icon = { Icon(item.icon, contentDescription = null) },
                                    selected = currentRoute == item.route,
                                    onClick = {
                                        scope.launch { drawerState.close() }
                                        navigateTo(item.route)
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = VeloraNeonGreen.copy(alpha = 0.16f),
                                        selectedIconColor = VeloraNeonGreen,
                                        selectedTextColor = VeloraNeonGreen,
                                        unselectedIconColor = VeloraTextSecondary,
                                        unselectedTextColor = VeloraWhite
                                    )
                                )
                            }
                        }

                        HorizontalDivider(color = VeloraSurfaceOutline, modifier = Modifier.padding(vertical = 8.dp))
                        NavigationDrawerItem(
                            label = { Text("Logout", color = VeloraError) },
                            icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = VeloraError) },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                signOutVelora(credentialManager, scope)
                            }
                        )
                    }
                }
            }
        ) {
            Scaffold(
                containerColor = VeloraBgMain,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    if (!isFullScreenGame) {
                        Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                            VeloraTopHeader(
                                appTitle = settings.appTitle,
                                balance = balance,
                                unreadNotifications = unreadCount,
                                avatarId = profile?.avatarId ?: "crown",
                                vipTier = vipTier,
                                isAdmin = isAdmin,
                                showMenuButton = !isExpanded,
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onWalletClick = { navigateTo(VeloraRoutes.WALLET) },
                                onNotificationsClick = { showNotificationsDialog = true },
                                onProfileClick = { navigateTo(VeloraRoutes.PROFILE) },
                                onAdminClick = { navigateTo(VeloraRoutes.ADMIN) }
                            )
                        }
                    } else {
                        Spacer(Modifier.windowInsetsPadding(WindowInsets.statusBars))
                    }
                },
                bottomBar = {
                    if (!isFullScreenGame && !isExpanded) {
                        NavigationBar(
                            containerColor = VeloraBgSecondary,
                            contentColor = VeloraWhite,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            bottomItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navigateTo(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = VeloraBgMain,
                                        selectedTextColor = VeloraNeonGreen,
                                        indicatorColor = VeloraNeonGreen,
                                        unselectedIconColor = VeloraTextSecondary,
                                        unselectedTextColor = VeloraTextSecondary
                                    ),
                                    modifier = Modifier.testTag("bottom_nav_${item.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isExpanded && !isFullScreenGame) {
                        NavigationRail(
                            containerColor = VeloraBgSecondary,
                            contentColor = VeloraWhite
                        ) {
                            drawerItems.forEach { item ->
                                NavigationRailItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navigateTo(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = VeloraBgMain,
                                        selectedTextColor = VeloraNeonGreen,
                                        indicatorColor = VeloraNeonGreen,
                                        unselectedIconColor = VeloraTextSecondary,
                                        unselectedTextColor = VeloraTextSecondary
                                    )
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        if (bootstrapError != null) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize().padding(24.dp)
                            ) {
                                Text("Connection Issue", style = MaterialTheme.typography.headlineMedium.copy(color = VeloraError))
                                Spacer(Modifier.height(8.dp))
                                Text(bootstrapError ?: "", color = VeloraTextSecondary)
                                Spacer(Modifier.height(14.dp))
                                Button(onClick = { viewModel.retryBootstrap() }) { Text("Retry") }
                            }
                        } else if (profileUi is UiState.Loading && walletUi is UiState.Loading) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                CircularProgressIndicator(color = VeloraNeonGreen)
                            }
                        } else {
                            NavHost(
                                navController = navController,
                                startDestination = VeloraRoutes.HOME,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                composable(VeloraRoutes.HOME) {
                                    HomeScreen(
                                        profile = profile,
                                        wallet = wallet,
                                        games = games,
                                        leaderboard = leaderboard,
                                        recentSessions = sessions,
                                        unlockedAchievements = unlockedAch,
                                        announcements = announcements,
                                        settings = settings,
                                        isClaimingDaily = isBusy,
                                        onPlayGame = { slug -> launchGame(slug) },
                                        onViewAllGames = {
                                            gamesInitialCategory = "ALL"
                                            navigateTo(VeloraRoutes.GAMES)
                                        },
                                        onOpenWallet = { navigateTo(VeloraRoutes.WALLET) },
                                        onClaimDaily = { viewModel.claimDailyBonus() },
                                        onOpenVipClub = { navigateTo(VeloraRoutes.VIP) },
                                        onOpenLeaderboard = { navigateTo(VeloraRoutes.LEADERBOARD) },
                                        onOpenSupport = { navigateTo(VeloraRoutes.SUPPORT) }
                                    )
                                }
                                composable(VeloraRoutes.GAMES) {
                                    GamesHubScreen(
                                        games = games,
                                        initialCategory = gamesInitialCategory,
                                        onPlayGame = { slug -> launchGame(slug) }
                                    )
                                }
                                composable(VeloraRoutes.WALLET) {
                                    WalletScreen(
                                        wallet = wallet,
                                        transactions = transactions,
                                        gameSessions = sessions
                                    )
                                }
                                composable(VeloraRoutes.REWARDS) {
                                    RewardsMissionsScreen(
                                        initialTab = rewardsInitialTab,
                                        wallet = wallet,
                                        dailyBaseReward = settings.dailyBaseReward,
                                        dailyClaims = dailyClaims,
                                        missions = missions,
                                        missionProgressList = missionProgress,
                                        achievements = achievements,
                                        unlockedAchievements = unlockedAch,
                                        isBusy = isBusy,
                                        onClaimDaily = { viewModel.claimDailyBonus() },
                                        onClaimMission = { viewModel.claimMission(it) }
                                    )
                                }
                                composable(VeloraRoutes.VIP) {
                                    VipClubScreen(profile = profile, vipLevels = vipLevels)
                                }
                                composable(VeloraRoutes.LEADERBOARD) {
                                    LeaderboardScreen(entries = leaderboard, currentUserId = viewModel.currentUserId)
                                }
                                composable(VeloraRoutes.PROFILE) {
                                    ProfileSettingsScreen(
                                        profile = profile,
                                        wallet = wallet,
                                        stats = stats,
                                        unlockedAchievements = unlockedAch,
                                        recentSessions = sessions,
                                        isBusy = isBusy,
                                        onSaveProfile = { u, a, s, an, n, p ->
                                            viewModel.updateProfile(u, a, s, an, n, p)
                                        },
                                        onLogout = { signOutVelora(credentialManager, scope) }
                                    )
                                }
                                composable(VeloraRoutes.SUPPORT) {
                                    SupportScreen(
                                        tickets = myTickets,
                                        selectedTicketId = selectedTicketId,
                                        messages = ticketMessages,
                                        settings = settings,
                                        isBusy = isBusy,
                                        onSelectTicket = { viewModel.selectTicket(it) },
                                        onCreateTicket = { c, s, m -> viewModel.createTicket(c, s, m) },
                                        onSendReply = { t, b -> viewModel.sendTicketReply(t, b, asAdmin = false) }
                                    )
                                }
                                composable(VeloraRoutes.ADMIN) {
                                    AdminScreen(
                                        isServerVerifiedAdmin = isAdmin,
                                        users = (adminUsersUi as? UiState.Success)?.data ?: emptyList(),
                                        wallets = (adminWalletsUi as? UiState.Success)?.data ?: emptyList(),
                                        games = (adminGamesUi as? UiState.Success)?.data ?: games,
                                        missions = (adminMissionsUi as? UiState.Success)?.data ?: missions,
                                        leaderboard = leaderboard,
                                        tickets = (adminTicketsUi as? UiState.Success)?.data ?: emptyList(),
                                        selectedTicketMessages = ticketMessages,
                                        selectedTicketId = selectedTicketId,
                                        logs = (adminLogsUi as? UiState.Success)?.data ?: emptyList(),
                                        settings = settings,
                                        onSelectTicket = { viewModel.selectTicket(it) },
                                        onAdjustCoins = { uid, d, r -> viewModel.adminAdjustCoins(uid, d, r) },
                                        onSetSuspended = { uid, s -> viewModel.adminSetSuspended(uid, s) },
                                        onSetRole = { uid, em, adm -> viewModel.adminSetRole(uid, em, adm) },
                                        onSaveGame = { viewModel.adminSaveGame(it) },
                                        onSaveMission = { viewModel.adminSaveMission(it) },
                                        onCreateAnnouncement = { t, m, c -> viewModel.adminCreateAnnouncement(t, m, c) },
                                        onSaveSettings = { viewModel.adminSaveSettings(it) },
                                        onReplyTicket = { t, b -> viewModel.sendTicketReply(t, b, asAdmin = true) },
                                        onUpdateTicketStatus = { id, st -> viewModel.adminUpdateTicketStatus(id, st) },
                                        onResetLeaderboard = { uid -> viewModel.adminResetLeaderboard(uid) }
                                    )
                                }

                                // 6 Full-Screen Playable Games
                                val soundOn = profile?.soundEnabled ?: true
                                val toggleSound: () -> Unit = {
                                    viewModel.updateProfile(
                                        username = profile?.username ?: "Player",
                                        avatarId = profile?.avatarId ?: "crown",
                                        soundEnabled = !soundOn,
                                        animationsEnabled = profile?.animationsEnabled ?: true,
                                        notificationsEnabled = profile?.notificationsEnabled ?: true,
                                        privacyPublicProfile = profile?.privacyPublicProfile ?: true
                                    )
                                }

                                composable(VeloraRoutes.GAME_SLOTS) {
                                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                                        SlotsGameScreen(
                                            balance = balance,
                                            soundEnabled = soundOn,
                                            onToggleSound = toggleSound,
                                            onBack = { navController.popBackStack() },
                                            onRecordOutcome = { id, name, stake, pay, out, sum ->
                                                viewModel.playGameRound(id, name, stake, pay, out, sum)
                                            }
                                        )
                                    }
                                }
                                composable(VeloraRoutes.GAME_ROULETTE) {
                                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                                        RouletteGameScreen(
                                            balance = balance,
                                            soundEnabled = soundOn,
                                            onToggleSound = toggleSound,
                                            onBack = { navController.popBackStack() },
                                            onRecordOutcome = { id, name, stake, pay, out, sum ->
                                                viewModel.playGameRound(id, name, stake, pay, out, sum)
                                            }
                                        )
                                    }
                                }
                                composable(VeloraRoutes.GAME_BLACKJACK) {
                                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                                        BlackjackGameScreen(
                                            balance = balance,
                                            soundEnabled = soundOn,
                                            onToggleSound = toggleSound,
                                            onBack = { navController.popBackStack() },
                                            onRecordOutcome = { id, name, stake, pay, out, sum ->
                                                viewModel.playGameRound(id, name, stake, pay, out, sum)
                                            }
                                        )
                                    }
                                }
                                composable(VeloraRoutes.GAME_POKER) {
                                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                                        VideoPokerGameScreen(
                                            balance = balance,
                                            soundEnabled = soundOn,
                                            onToggleSound = toggleSound,
                                            onBack = { navController.popBackStack() },
                                            onRecordOutcome = { id, name, stake, pay, out, sum ->
                                                viewModel.playGameRound(id, name, stake, pay, out, sum)
                                            }
                                        )
                                    }
                                }
                                composable(VeloraRoutes.GAME_DICE) {
                                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                                        DiceGameScreen(
                                            balance = balance,
                                            soundEnabled = soundOn,
                                            onToggleSound = toggleSound,
                                            onBack = { navController.popBackStack() },
                                            onRecordOutcome = { id, name, stake, pay, out, sum ->
                                                viewModel.playGameRound(id, name, stake, pay, out, sum)
                                            }
                                        )
                                    }
                                }
                                composable(VeloraRoutes.GAME_CRASH) {
                                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                                        CrashGameScreen(
                                            balance = balance,
                                            soundEnabled = soundOn,
                                            onToggleSound = toggleSound,
                                            onBack = { navController.popBackStack() },
                                            onRecordOutcome = { id, name, stake, pay, out, sum ->
                                                viewModel.playGameRound(id, name, stake, pay, out, sum)
                                            }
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

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            containerColor = VeloraCardBg,
            titleContentColor = VeloraWhite,
            title = {
                Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Notifications ($unreadCount)")
                    if (notifications.isNotEmpty()) {
                        TextButton(onClick = { viewModel.clearNotifications() }) {
                            Text("Clear All", color = VeloraError)
                        }
                    }
                }
            },
            text = {
                if (notifications.isEmpty()) {
                    Text("No notifications yet.", color = VeloraTextSecondary)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(280.dp)) {
                        items(notifications, key = { it.id.ifBlank { it.hashCode().toString() } }) { item ->
                            Surface(
                                onClick = { if (!item.read) viewModel.markNotificationRead(item.id) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (item.read) VeloraBgSecondary else VeloraNeonGreen.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, if (item.read) VeloraSurfaceOutline else VeloraNeonGreen.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium.copy(color = if (item.read) VeloraWhite else VeloraNeonGreen))
                                    Text(item.body, style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) {
                    Text("Close", color = VeloraNeonGreen)
                }
            }
        )
    }
}
