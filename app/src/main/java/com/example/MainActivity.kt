package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.AppSettings
import com.example.data.model.GameMode
import com.example.data.repository.LastChanceRepository
import com.example.data.util.AdminConfig
import com.example.data.util.AdminPasscodeStore
import com.example.data.util.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.ProfileSetupScreen
import com.example.ui.auth.signOut
import com.example.ui.components.LastChanceTopHeader
import com.example.ui.screens.AdminConsoleScreen
import com.example.ui.screens.ContestListScreen
import com.example.ui.screens.EarnScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MenuProfileScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.RechargeScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.LastChanceTheme
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

private enum class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("tab_home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    EARN("tab_earn", "Earn", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
    LEADERBOARD("tab_leaderboard", "Ranks", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    MENU("tab_menu", "Menu", Icons.Filled.Menu, Icons.Outlined.Menu)
}

private object Routes {
    const val CONTESTS = "contests/{mode}"
    const val WALLET = "wallet"
    const val RECHARGE = "recharge"
    const val NOTIFICATIONS = "notifications"
    const val ADMIN = "admin"

    fun contestsRoute(mode: GameMode) = "contests/${mode.name}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(PitchBlack.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(ObsidianSurface.toArgb())
        )
        setContent {
            LastChanceTheme {
                LastChanceRoot()
            }
        }
    }
}

@Composable
fun LastChanceRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedAppShell(firebaseUser = user)
        }
    }
}

@Composable
private fun AuthenticatedAppShell(firebaseUser: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val mainViewModel: MainViewModel = viewModel(
        key = firebaseUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                MainViewModel(LastChanceRepository(db), firebaseUser.uid)
            }
        }
    )

    val profileState by mainViewModel.userProfileState.collectAsStateWithLifecycle()
    val isBusy by mainViewModel.isBusy.collectAsStateWithLifecycle()
    val actionBanner by mainViewModel.actionBanner.collectAsStateWithLifecycle()

    val isAdmin = remember(firebaseUser.email, firebaseUser.isEmailVerified) {
        AdminConfig.isDesignatedAdmin(firebaseUser.email, firebaseUser.isEmailVerified)
    }

    when (val state = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PitchBlack),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(color = CrimsonPrimary)
                    Text("Loading Last Chance Arena...", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PitchBlack)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = CharcoalCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CrimsonPrimary)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Connection Issue", style = MaterialTheme.typography.headlineSmall, color = CrimsonBright)
                        Text(state.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = state.data
            if (profile == null) {
                ProfileSetupScreen(
                    email = firebaseUser.email.orEmpty(),
                    isSubmitting = isBusy,
                    errorMessage = actionBanner?.takeIf { !it.isSuccess }?.message,
                    onSubmit = { first, last, user, mobile, ign, uid, refCode ->
                        mainViewModel.createProfile(first, last, user, mobile, ign, uid, refCode)
                    },
                    onSignOutClick = {
                        signOut(credentialManager, scope)
                    }
                )
            } else {
                MainArenaScaffold(
                    firebaseUser = firebaseUser,
                    userProfile = profile,
                    isAdmin = isAdmin,
                    mainViewModel = mainViewModel,
                    onSignOut = {
                        signOut(credentialManager, scope)
                    }
                )
            }
        }
    }
}

@Composable
private fun MainArenaScaffold(
    firebaseUser: FirebaseUser,
    userProfile: com.example.data.model.UserProfile,
    isAdmin: Boolean,
    mainViewModel: MainViewModel,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: BottomTab.HOME.route

    val contestsState by mainViewModel.contestsState.collectAsStateWithLifecycle()
    val joinedContestsState by mainViewModel.joinedContestsState.collectAsStateWithLifecycle()
    val transactionsState by mainViewModel.transactionsState.collectAsStateWithLifecycle()
    val notificationsState by mainViewModel.notificationsState.collectAsStateWithLifecycle()
    val leaderboardState by mainViewModel.leaderboardState.collectAsStateWithLifecycle()
    val referralsState by mainViewModel.referralsState.collectAsStateWithLifecycle()
    val depositRequestsState by mainViewModel.depositRequestsState.collectAsStateWithLifecycle()
    val withdrawalRequestsState by mainViewModel.withdrawalRequestsState.collectAsStateWithLifecycle()
    val appSettingsState by mainViewModel.appSettingsState.collectAsStateWithLifecycle()
    val isBusy by mainViewModel.isBusy.collectAsStateWithLifecycle()
    val actionBanner by mainViewModel.actionBanner.collectAsStateWithLifecycle()

    LaunchedEffect(actionBanner) {
        if (actionBanner != null) {
            delay(3200L)
            mainViewModel.clearBanner()
        }
    }

    val contests = (contestsState as? UiState.Success)?.data ?: emptyList()
    val joinedContests = (joinedContestsState as? UiState.Success)?.data ?: emptyList()
    val transactions = (transactionsState as? UiState.Success)?.data ?: emptyList()
    val notifications = (notificationsState as? UiState.Success)?.data ?: emptyList()
    val leaderboard = (leaderboardState as? UiState.Success)?.data ?: emptyList()
    val referrals = (referralsState as? UiState.Success)?.data ?: emptyList()
    val deposits = (depositRequestsState as? UiState.Success)?.data ?: emptyList()
    val withdrawals = (withdrawalRequestsState as? UiState.Success)?.data ?: emptyList()
    val appSettings = (appSettingsState as? UiState.Success)?.data ?: AppSettings()

    val unreadCount = notifications.count { !it.read }
    val showBottomChrome = BottomTab.entries.any { it.route == currentRoute }
    val useNavRail = LocalConfiguration.current.screenWidthDp >= 600

    val navigateToTab: (BottomTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(BottomTab.HOME.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(PitchBlack)) {
        Scaffold(
            containerColor = PitchBlack,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (showBottomChrome) {
                    LastChanceTopHeader(
                        totalBalance = userProfile.totalBalance,
                        unreadCount = unreadCount,
                        isAdmin = isAdmin,
                        onWalletClick = { navController.navigate(Routes.WALLET) },
                        onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                        onAdminClick = { navController.navigate(Routes.ADMIN) },
                        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                    )
                }
            },
            bottomBar = {
                if (showBottomChrome && !useNavRail) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        contentColor = TextPrimary,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        BottomTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                modifier = Modifier.testTag("bottom_nav_${tab.name.lowercase()}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CrimsonBright,
                                    selectedTextColor = CrimsonBright,
                                    indicatorColor = CrimsonContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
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
                if (showBottomChrome && useNavRail) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        BottomTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CrimsonBright,
                                    selectedTextColor = CrimsonBright,
                                    indicatorColor = CrimsonContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = BottomTab.HOME.route,
                    modifier = Modifier.weight(1f).fillMaxSize()
                ) {
                    composable(BottomTab.HOME.route) {
                        HomeScreen(
                            contests = contests,
                            joinedContests = joinedContests,
                            notifications = notifications,
                            onMarkNotificationRead = { mainViewModel.markNotificationRead(it) },
                            onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                            onSelectGameMode = { mode ->
                                navController.navigate(Routes.contestsRoute(mode))
                            }
                        )
                    }

                    composable(BottomTab.EARN.route) {
                        EarnScreen(
                            userProfile = userProfile,
                            referrals = referrals,
                            appSettings = appSettings
                        )
                    }

                    composable(BottomTab.LEADERBOARD.route) {
                        LeaderboardScreen(
                            entries = leaderboard,
                            currentUserId = firebaseUser.uid
                        )
                    }

                    composable(BottomTab.MENU.route) {
                        MenuProfileScreen(
                            userProfile = userProfile,
                            appSettings = appSettings,
                            isAdmin = isAdmin,
                            isBusy = isBusy,
                            onUpdateProfile = { f, l, u, m, ign, uid ->
                                mainViewModel.updateProfile(f, l, u, m, ign, uid)
                            },
                            onOpenWallet = { navController.navigate(Routes.WALLET) },
                            onOpenRecharge = { navController.navigate(Routes.RECHARGE) },
                            onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                            onOpenAdminConsole = { navController.navigate(Routes.ADMIN) },
                            onSignOut = onSignOut
                        )
                    }

                    composable(
                        route = Routes.CONTESTS,
                        arguments = listOf(navArgument("mode") { type = NavType.StringType })
                    ) { entry ->
                        val modeRaw = entry.arguments?.getString("mode").orEmpty()
                        val mode = GameMode.fromRaw(modeRaw)
                        ContestListScreen(
                            gameMode = mode,
                            contests = contests,
                            joinedContests = joinedContests,
                            userProfile = userProfile,
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onOpenWallet = { navController.navigate(Routes.WALLET) },
                            onJoinContest = { contest -> mainViewModel.joinContest(contest.id) }
                        )
                    }

                    composable(Routes.WALLET) {
                        WalletScreen(
                            userProfile = userProfile,
                            transactions = transactions,
                            depositRequests = deposits,
                            withdrawalRequests = withdrawals,
                            appSettings = appSettings,
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onOpenRecharge = { navController.navigate(Routes.RECHARGE) },
                            onSubmitWithdrawal = { amt, upi ->
                                mainViewModel.submitWithdrawalRequest(userProfile, amt, upi, appSettings)
                            }
                        )
                    }

                    composable(Routes.RECHARGE) {
                        RechargeScreen(
                            appSettings = appSettings,
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onSubmitDeposit = { amt, utr ->
                                mainViewModel.submitDepositRequest(userProfile, amt, utr, appSettings) {
                                    navController.popBackStack()
                                }
                            }
                        )
                    }

                    composable(Routes.NOTIFICATIONS) {
                        NotificationsScreen(
                            notifications = notifications,
                            onBack = { navController.popBackStack() },
                            onMarkRead = { mainViewModel.markNotificationRead(it) },
                            onMarkAllRead = { mainViewModel.markAllNotificationsRead(notifications) }
                        )
                    }

                    composable(Routes.ADMIN) {
                        val adminViewModel: AdminViewModel = viewModel(
                            key = "admin_${firebaseUser.uid}",
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY])
                                    val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                                    AdminViewModel(
                                        LastChanceRepository(db),
                                        AdminPasscodeStore(app)
                                    )
                                }
                            }
                        )
                        AdminConsoleScreen(
                            isAdmin = isAdmin,
                            contests = contests,
                            appSettings = appSettings,
                            adminViewModel = adminViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }

        // Global Action Feedback Toast Banner
        AnimatedVisibility(
            visible = actionBanner != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = if (showBottomChrome) 88.dp else 20.dp)
        ) {
            val banner = actionBanner
            if (banner != null) {
                Surface(
                    color = if (banner.isSuccess) EmeraldContainer else CrimsonContainer,
                    border = BorderStroke(1.dp, if (banner.isSuccess) EmeraldLive else CrimsonPrimary),
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = banner.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (banner.isSuccess) EmeraldBright else CrimsonBright,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}
