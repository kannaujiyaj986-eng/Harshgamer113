package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.HarshgamerUiState
import com.example.ui.HarshgamerViewModel
import com.example.ui.navigation.ROUTE_LOGIN
import com.example.ui.navigation.ROUTE_MAIN
import com.example.ui.navigation.ROUTE_SIGNUP
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.ChatTab
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.HelpScreen
import com.example.ui.screens.LoadoutsScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ProfileSubRoute
import com.example.ui.screens.ProfileTab
import com.example.ui.screens.RedeemCodeScreen
import com.example.ui.screens.ScrimsScreen
import com.example.ui.screens.SignupScreen
import com.example.ui.theme.Harshgamer113Theme
import com.example.ui.theme.HgRed
import kotlinx.coroutines.launch

private data class MainNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val MAIN_TABS = listOf(
    MainNavItem("Home", Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
    MainNavItem("Friends", Icons.Filled.People, Icons.Outlined.People, "tab_friends"),
    MainNavItem("Tournaments", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "tab_tournaments"),
    MainNavItem("Redeem", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard, "tab_redeem"),
    MainNavItem("Profile", Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
)

private enum class OverlayRoute {
    NONE, CHATS, HELP
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: HarshgamerViewModel = viewModel()
            val isDarkTheme by viewModel.authRepository.isDarkTheme.collectAsStateWithLifecycle()
            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
            }
            Harshgamer113Theme(darkTheme = isDarkTheme) {
                AppNav(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun AppNav(
    viewModel: HarshgamerViewModel = viewModel()
) {
    val repo = viewModel.authRepository
    val nav = rememberNavController()
    val start = remember { if (repo.isLoggedIn) ROUTE_MAIN else ROUTE_LOGIN }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        NavHost(navController = nav, startDestination = start) {
            composable(ROUTE_LOGIN) {
                LoginScreen(
                    repo = repo,
                    onSuccess = {
                        nav.navigate(ROUTE_MAIN) {
                            popUpTo(ROUTE_LOGIN) { inclusive = true }
                        }
                    },
                    onSignup = { nav.navigate(ROUTE_SIGNUP) }
                )
            }
            composable(ROUTE_SIGNUP) {
                SignupScreen(
                    repo = repo,
                    onDone = {
                        nav.navigate(ROUTE_MAIN) {
                            popUpTo(ROUTE_LOGIN) { inclusive = true }
                        }
                    },
                    onBack = { nav.popBackStack() }
                )
            }
            composable(ROUTE_MAIN) {
                MainScreen(
                    viewModel = viewModel,
                    onLogout = {
                        viewModel.logout()
                        nav.navigate(ROUTE_LOGIN) {
                            popUpTo(ROUTE_MAIN) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun MainScreen(
    viewModel: HarshgamerViewModel,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    var profileSubRoute by remember { mutableStateOf(ProfileSubRoute.NONE) }
    var activeOverlay by remember { mutableStateOf(OverlayRoute.NONE) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val uidCopiedMsg = stringResource(R.string.uid_copied_msg)

    fun showFeedback(message: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_logo_harshgamer),
                                contentDescription = stringResource(R.string.cd_app_logo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Text(
                                text = "HARSHGAMER113",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    activeOverlay = if (activeOverlay == OverlayRoute.CHATS) {
                                        OverlayRoute.NONE
                                    } else {
                                        OverlayRoute.CHATS
                                    }
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("topbar_chats_button"),
                                border = BorderStroke(
                                    1.dp,
                                    if (activeOverlay == OverlayRoute.CHATS) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Email,
                                    contentDescription = "Squad Chats",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Chats", style = MaterialTheme.typography.labelLarge)
                            }
                            Button(
                                onClick = {
                                    activeOverlay = if (activeOverlay == OverlayRoute.HELP) {
                                        OverlayRoute.NONE
                                    } else {
                                        OverlayRoute.HELP
                                    }
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("topbar_help_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (activeOverlay == OverlayRoute.HELP) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        HgRed
                                    },
                                    contentColor = if (activeOverlay == OverlayRoute.HELP) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSecondary
                                    }
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HelpOutline,
                                    contentDescription = "Help",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Help", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        modifier = Modifier.testTag("bottom_navigation_bar")
                    ) {
                        MAIN_TABS.forEachIndexed { index, item ->
                            val selected = tab == index && activeOverlay == OverlayRoute.NONE
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    activeOverlay = OverlayRoute.NONE
                                    tab = index
                                    if (index != 1) viewModel.closeDirectChat()
                                    if (index == 4) profileSubRoute = ProfileSubRoute.NONE
                                },
                                icon = {
                                    if (index == 1 && uiState.incomingFriendRequestCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge {
                                                    Text("${uiState.incomingFriendRequestCount}")
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.tag)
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
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .testTag("navigation_rail")
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        MAIN_TABS.forEachIndexed { index, item ->
                            val selected = tab == index && activeOverlay == OverlayRoute.NONE
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    activeOverlay = OverlayRoute.NONE
                                    tab = index
                                    if (index != 1) viewModel.closeDirectChat()
                                    if (index == 4) profileSubRoute = ProfileSubRoute.NONE
                                },
                                icon = {
                                    if (index == 1 && uiState.incomingFriendRequestCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge {
                                                    Text("${uiState.incomingFriendRequestCount}")
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    }
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("rail_${item.tag}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        when (activeOverlay) {
                            OverlayRoute.CHATS -> {
                                BackHandler { activeOverlay = OverlayRoute.NONE }
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { activeOverlay = OverlayRoute.NONE },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("chats_back_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "Back"
                                            )
                                        }
                                        Text("Squad Chats", style = MaterialTheme.typography.titleMedium)
                                    }
                                    ChatTab(
                                        uiState = uiState,
                                        onSelectRoom = viewModel::setChatRoom,
                                        onSendMessage = viewModel::sendChatMessage,
                                        onReportMessage = { msg, reason ->
                                            viewModel.reportChatMessage(msg, reason)
                                            showFeedback("Report submitted for review")
                                        },
                                        onBlockUser = { uid, name ->
                                            viewModel.blockChatUser(uid, name)
                                            showFeedback("Blocked $name")
                                        },
                                        onUnblockUser = { uid ->
                                            viewModel.unblockChatUser(uid)
                                            showFeedback("User unblocked")
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            OverlayRoute.HELP -> {
                                HelpScreen(
                                    myQuestions = uiState.helpQuestions,
                                    onAskQuestion = { question ->
                                        viewModel.askHelpQuestion(question)
                                        showFeedback("Question submitted to Squad 113 Support")
                                    },
                                    onBack = { activeOverlay = OverlayRoute.NONE },
                                    onOpenTournaments = {
                                        activeOverlay = OverlayRoute.NONE
                                        tab = 2
                                    }
                                )
                            }

                            OverlayRoute.NONE -> when (tab) {
                                0 -> HomeTab(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onCopyText = { text, msg ->
                                        clipboardManager.setText(AnnotatedString(text))
                                        showFeedback(msg)
                                    },
                                    uidCopiedMsg = uidCopiedMsg,
                                    onFeedback = ::showFeedback,
                                    onNavigateToFriends = { tab = 1 },
                                    onNavigateToTournaments = { tab = 2 },
                                    onNavigateToRedeem = { tab = 3 },
                                    onNavigateToProfile = {
                                        profileSubRoute = ProfileSubRoute.NONE
                                        tab = 4
                                    },
                                    onNavigateToSettings = {
                                        profileSubRoute = ProfileSubRoute.SETTINGS
                                        tab = 4
                                    },
                                    onNavigateToHelp = { activeOverlay = OverlayRoute.HELP },
                                    onNavigateToChats = { activeOverlay = OverlayRoute.CHATS }
                                )

                                1 -> FriendsScreen(
                                    uiState = uiState,
                                    onSearchQueryChange = viewModel::setFriendSearchQuery,
                                    onSendFriendRequest = { profile ->
                                        viewModel.sendFriendRequest(profile) { res ->
                                            res.onSuccess {
                                                showFeedback("Friend request sent to ${profile.fullName}")
                                            }.onFailure {
                                                showFeedback(it.localizedMessage ?: "Unable to send request")
                                            }
                                        }
                                    },
                                    onAcceptRequest = { reqId ->
                                        viewModel.acceptFriendRequest(reqId) { res ->
                                            res.onSuccess { peerEmail ->
                                                showFeedback("Friend request accepted! Opening message chat...")
                                                viewModel.openDirectChat(peerEmail)
                                            }.onFailure {
                                                showFeedback(it.localizedMessage ?: "Failed to accept")
                                            }
                                        }
                                    },
                                    onRejectRequest = { reqId ->
                                        viewModel.rejectFriendRequest(reqId) { res ->
                                            res.onSuccess { showFeedback("Friend request declined") }
                                                .onFailure { showFeedback(it.localizedMessage ?: "Failed to decline") }
                                        }
                                    },
                                    onCancelOrRemoveFriend = { reqId ->
                                        viewModel.cancelOrRemoveFriend(reqId) { res ->
                                            res.onSuccess { showFeedback("Updated friend connection") }
                                                .onFailure { showFeedback(it.localizedMessage ?: "Action failed") }
                                        }
                                    },
                                    onOpenDirectChat = viewModel::openDirectChat,
                                    onCloseDirectChat = viewModel::closeDirectChat,
                                    onSendDirectMessage = { peerEmail, text ->
                                        viewModel.sendDirectMessage(peerEmail, text) { res ->
                                            res.onFailure {
                                                showFeedback(it.localizedMessage ?: "Message failed")
                                            }
                                        }
                                    }
                                )

                                2 -> ScrimsScreen(
                                    uiState = uiState,
                                    onRegisterScrim = { scrim, ign, squad, role ->
                                        viewModel.registerForScrim(scrim, ign, squad, role)
                                        showFeedback("Squad locked in for ${scrim.title}")
                                    },
                                    onLeaveScrim = { scrim ->
                                        viewModel.leaveScrim(scrim)
                                        showFeedback("Slot cancelled for ${scrim.title}")
                                    },
                                    onCreateTournament = viewModel::createTournament,
                                    onDeleteTournament = viewModel::deleteTournament,
                                    onAddMatchLog = { game, mode, map, kills, placement, damage, notes ->
                                        viewModel.addMatchLog(game, mode, map, kills, placement, damage, notes)
                                        showFeedback("Match logged (+$kills kills)")
                                    },
                                    onDeleteMatchLog = { id ->
                                        viewModel.deleteMatchLog(id)
                                        showFeedback("Match deleted")
                                    },
                                    onFeedback = ::showFeedback
                                )

                                3 -> RedeemCodeScreen(
                                    uiState = uiState,
                                    initialCreatorMode = false,
                                    onToggleAdminMode = viewModel::toggleAdminMode,
                                    onCheckYouTubeLink = viewModel::checkYouTubeVideoForRedeem,
                                    onSubmitRequest = viewModel::submitRedeemRequest,
                                    onIssueRedeemCode = viewModel::issueRedeemCode,
                                    onRejectRequest = viewModel::rejectRedeemRequest,
                                    onDeleteRequest = viewModel::deleteRedeemRequest,
                                    onCreateGiveaway = viewModel::createGiveaway,
                                    onClaimGiveaway = viewModel::claimGiveaway,
                                    onDeleteGiveaway = viewModel::deleteGiveaway,
                                    onGenerateCode = viewModel::generateSampleRedeemCode,
                                    onCopyCode = { code ->
                                        clipboardManager.setText(AnnotatedString(code))
                                        showFeedback("Redeem code copied: $code")
                                    },
                                    onFeedback = ::showFeedback,
                                    showBackButton = false
                                )

                                4 -> ProfileTab(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    activeSubRoute = profileSubRoute,
                                    onSubRouteChange = { profileSubRoute = it },
                                    onOpenTournamentsTab = {
                                        profileSubRoute = ProfileSubRoute.NONE
                                        tab = 2
                                    },
                                    onCopyCode = { code ->
                                        clipboardManager.setText(AnnotatedString(code))
                                        showFeedback("Redeem code copied: $code")
                                    },
                                    onFeedback = ::showFeedback,
                                    onLogout = onLogout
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
fun HomeTab(
    uiState: HarshgamerUiState,
    viewModel: HarshgamerViewModel,
    onCopyText: (String, String) -> Unit,
    uidCopiedMsg: String,
    onFeedback: (String) -> Unit,
    onNavigateToFriends: () -> Unit,
    onNavigateToTournaments: () -> Unit,
    onNavigateToRedeem: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onNavigateToChats: () -> Unit
) {
    var homeSection by remember { mutableIntStateOf(0) }
    if (homeSection != 0) {
        BackHandler { homeSection = 0 }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("home_section_switcher")
        ) {
            listOf("Arena", "Loadouts", "Tournaments").forEachIndexed { idx, label ->
                val tagSuffix = if (idx == 2) "scrims" else label.lowercase()
                SegmentedButton(
                    selected = homeSection == idx,
                    onClick = { homeSection = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                    modifier = Modifier.testTag("home_subtab_$tagSuffix")
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (homeSection) {
                0 -> ArenaScreen(
                    uiState = uiState,
                    onCopyUid = { uid -> onCopyText(uid, uidCopiedMsg) },
                    onCopyLoadout = { loadout ->
                        onCopyText(loadout.code, "Sensitivity code copied: ${loadout.code}")
                    },
                    onToggleFavorite = viewModel::toggleLoadoutFavorite,
                    onNavigateToLoadouts = { homeSection = 1 },
                    onNavigateToScrims = onNavigateToTournaments,
                    onNavigateToFriends = onNavigateToFriends,
                    onNavigateToProfile = onNavigateToProfile,
                    onNavigateToSettings = onNavigateToSettings,
                    onNavigateToRedeem = onNavigateToRedeem,
                    onNavigateToHelp = onNavigateToHelp,
                    onNavigateToChats = onNavigateToChats
                )

                1 -> LoadoutsScreen(
                    uiState = uiState,
                    onSelectGame = viewModel::setGameFilter,
                    onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
                    onCopyCode = { loadout ->
                        onCopyText(loadout.code, "Sensitivity code copied: ${loadout.code}")
                    },
                    onToggleFavorite = viewModel::toggleLoadoutFavorite,
                    onDeleteLoadout = { id ->
                        viewModel.deleteLoadout(id)
                        onFeedback("Loadout removed")
                    },
                    onCreateLoadout = { title, game, code, cam, ads, gyro, claw, notes ->
                        viewModel.addLoadout(title, game, code, cam, ads, gyro, claw, notes)
                        onFeedback("Saved preset \"$title\"")
                    }
                )

                2 -> ScrimsScreen(
                    uiState = uiState,
                    onRegisterScrim = { scrim, ign, squad, role ->
                        viewModel.registerForScrim(scrim, ign, squad, role)
                        onFeedback("Squad locked in for ${scrim.title}")
                    },
                    onLeaveScrim = { scrim ->
                        viewModel.leaveScrim(scrim)
                        onFeedback("Slot cancelled for ${scrim.title}")
                    },
                    onCreateTournament = viewModel::createTournament,
                    onDeleteTournament = viewModel::deleteTournament,
                    onAddMatchLog = { game, mode, map, kills, placement, damage, notes ->
                        viewModel.addMatchLog(game, mode, map, kills, placement, damage, notes)
                        onFeedback("Match logged (+$kills kills)")
                    },
                    onDeleteMatchLog = { id ->
                        viewModel.deleteMatchLog(id)
                        onFeedback("Match deleted")
                    },
                    onFeedback = onFeedback
                )
            }
        }
    }
}
