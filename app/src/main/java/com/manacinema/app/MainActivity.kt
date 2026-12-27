package com.manacinema.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.manacinema.app.core.UiState
import com.manacinema.app.core.authStateFlow
import com.manacinema.app.core.configureAppCheck
import com.manacinema.app.core.signOutUser
import com.manacinema.app.data.api.CatalogueAggregatorRepository
import com.manacinema.app.data.model.CatalogItem
import com.manacinema.app.data.model.ContentType
import com.manacinema.app.data.repository.DownloadRepository
import com.manacinema.app.data.repository.FirestoreRepository
import com.manacinema.app.ui.screens.AuthScreen
import com.manacinema.app.ui.screens.CatalogBrowseScreen
import com.manacinema.app.ui.screens.CinemaChatScreen
import com.manacinema.app.ui.screens.DetailsScreen
import com.manacinema.app.ui.screens.DownloadsScreen
import com.manacinema.app.ui.screens.NotificationsScreen
import com.manacinema.app.ui.screens.SearchScreen
import com.manacinema.app.ui.screens.SettingsScreen
import com.manacinema.app.ui.screens.UserHomeScreen
import com.manacinema.app.ui.screens.admin.AdminShellScreen
import com.manacinema.app.ui.theme.ManaBackground
import com.manacinema.app.ui.theme.ManaPrimary
import com.manacinema.app.ui.theme.ManaSurfaceElevated
import com.manacinema.app.ui.theme.ManaTextPrimary
import com.manacinema.app.ui.theme.ManaTextSecondary
import com.manacinema.app.ui.theme.ManaCinemaTheme
import com.manacinema.app.ui.viewmodel.ChatViewModel
import com.manacinema.app.ui.viewmodel.MainAppViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.collectLatest

private sealed interface UserRoute {
    data object Home : UserRoute
    data object Series : UserRoute
    data object Movies : UserRoute
    data object Settings : UserRoute
    data object Search : UserRoute
    data object Chat : UserRoute
    data object Downloads : UserRoute
    data object Notifications : UserRoute
    data class Details(val item: CatalogItem) : UserRoute
    data class Ott(val slug: String, val name: String) : UserRoute
    data class SectionList(val title: String, val items: List<CatalogItem>) : UserRoute
    data class CategoryList(val type: ContentType?) : UserRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            ManaCinemaTheme {
                ManaCinemaRoot()
            }
        }
    }
}

@Composable
private fun ManaCinemaRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedManaCinemaApp(currentUser = user)
        }
    }
}

@Composable
private fun AuthenticatedManaCinemaApp(currentUser: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val mainViewModel: MainAppViewModel = viewModel(
        key = currentUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                MainAppViewModel(
                    currentUser = currentUser,
                    firestoreRepo = FirestoreRepository(app),
                    aggregatorRepo = CatalogueAggregatorRepository(),
                    downloadRepo = DownloadRepository(app),
                )
            }
        },
    )
    val chatViewModel: ChatViewModel = viewModel(key = "${currentUser.uid}_chat")

    val isAdminVerified by mainViewModel.isAdminVerified.collectAsStateWithLifecycle()
    val adminCheckDetail by mainViewModel.adminCheckDetail.collectAsStateWithLifecycle()
    val isAdminMode by mainViewModel.isAdminMode.collectAsStateWithLifecycle()
    val userProfile by mainViewModel.userProfile.collectAsStateWithLifecycle()
    val homeFeedState by mainViewModel.homeFeedState.collectAsStateWithLifecycle()
    val apiSources by mainViewModel.apiSources.collectAsStateWithLifecycle()
    val visibilityPolicy by mainViewModel.visibilityPolicy.collectAsStateWithLifecycle()
    val visibilityOverrides by mainViewModel.visibilityOverrides.collectAsStateWithLifecycle()
    val downloadPolicy by mainViewModel.downloadPolicy.collectAsStateWithLifecycle()
    val appConfig by mainViewModel.appConfig.collectAsStateWithLifecycle()
    val notifications by mainViewModel.notifications.collectAsStateWithLifecycle()
    val watchlist by mainViewModel.watchlist.collectAsStateWithLifecycle()
    val watchProgress by mainViewModel.watchProgress.collectAsStateWithLifecycle()
    val downloads by mainViewModel.downloads.collectAsStateWithLifecycle()
    val allUsers by mainViewModel.allUsers.collectAsStateWithLifecycle()
    val auditLogs by mainViewModel.auditLogs.collectAsStateWithLifecycle()
    val healthChecks by mainViewModel.healthChecks.collectAsStateWithLifecycle()
    val testingSourceIds by mainViewModel.testingSourceIds.collectAsStateWithLifecycle()
    val searchQuery by mainViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchState by mainViewModel.searchState.collectAsStateWithLifecycle()
    val searchDiagnostics by mainViewModel.searchDiagnostics.collectAsStateWithLifecycle()
    val ottState by mainViewModel.ottState.collectAsStateWithLifecycle()
    val detailsState by mainViewModel.detailsState.collectAsStateWithLifecycle()
    val seasonEpisodes by mainViewModel.selectedSeasonEpisodes.collectAsStateWithLifecycle()
    val episodeStreams by mainViewModel.episodeStreams.collectAsStateWithLifecycle()
    val isLoadingStreams by mainViewModel.isLoadingStreams.collectAsStateWithLifecycle()
    val showProvenance by mainViewModel.showProvenance.collectAsStateWithLifecycle()

    val chatMessages by chatViewModel.messages.collectAsStateWithLifecycle()
    val chatMode by chatViewModel.selectedMode.collectAsStateWithLifecycle()
    val chatSending by chatViewModel.isSending.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(mainViewModel) {
        mainViewModel.snackbarEvents.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var currentRoute by remember { mutableStateOf<UserRoute>(UserRoute.Home) }
    val showUserBottomBar = currentRoute is UserRoute.Home ||
        currentRoute is UserRoute.Series ||
        currentRoute is UserRoute.Movies ||
        currentRoute is UserRoute.Settings

    if (isAdminMode && isAdminVerified) {
        Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            AdminShellScreen(
                viewModel = mainViewModel,
                homeFeedState = homeFeedState,
                apiSources = apiSources,
                visibilityPolicy = visibilityPolicy,
                visibilityOverrides = visibilityOverrides,
                downloadPolicy = downloadPolicy,
                appConfig = appConfig,
                allUsers = allUsers,
                notifications = notifications,
                downloads = downloads,
                auditLogs = auditLogs,
                healthChecks = healthChecks,
                testingSourceIds = testingSourceIds,
                onExitToUserApp = { mainViewModel.setAdminMode(false) },
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 76.dp),
            ) { data ->
                Snackbar(data, containerColor = ManaSurfaceElevated, contentColor = ManaTextPrimary)
            }
        }
    } else {
        Scaffold(
            containerColor = ManaBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(data, containerColor = ManaSurfaceElevated, contentColor = ManaTextPrimary)
                }
            },
            bottomBar = {
                if (showUserBottomBar) {
                    ManaBottomNavigationBar(
                        currentRoute = currentRoute,
                        onSelectRoute = { currentRoute = it },
                        onCenterChatClick = { currentRoute = UserRoute.Chat },
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
            ) {
                val openDetails: (CatalogItem) -> Unit = { item ->
                    mainViewModel.openItemDetails(item)
                    currentRoute = UserRoute.Details(item)
                }

                when (val route = currentRoute) {
                    is UserRoute.Home -> UserHomeScreen(
                        feedState = homeFeedState,
                        appConfig = appConfig,
                        watchProgress = watchProgress,
                        notificationCount = notifications.size,
                        photoUrl = userProfile?.photoUrl ?: currentUser.photoUrl?.toString(),
                        showProvenance = showProvenance,
                        isInWatchlist = mainViewModel::isInWatchlist,
                        onRetry = { mainViewModel.refreshHomeFeed() },
                        onCategoryClick = { type -> currentRoute = UserRoute.CategoryList(type) },
                        onSearchClick = { currentRoute = UserRoute.Search },
                        onChatClick = { currentRoute = UserRoute.Chat },
                        onNotificationsClick = { currentRoute = UserRoute.Notifications },
                        onProfileClick = { currentRoute = UserRoute.Settings },
                        onItemClick = openDetails,
                        onPlayClick = openDetails,
                        onToggleWatchlist = mainViewModel::toggleWatchlist,
                        onOttClick = { platform ->
                            mainViewModel.openOttFilter(platform.slug, platform.name)
                            currentRoute = UserRoute.Ott(platform.slug, platform.name)
                        },
                        onSeeAllSection = { title, items ->
                            currentRoute = UserRoute.SectionList(title, items)
                        },
                    )
                    is UserRoute.Series -> CatalogBrowseScreen(
                        title = "Series & Shows",
                        itemsState = filterFeedState(homeFeedState, ContentType.SERIES),
                        showProvenance = showProvenance,
                        showBack = false,
                        onBack = { currentRoute = UserRoute.Home },
                        onRefresh = { mainViewModel.refreshHomeFeed() },
                        onItemClick = openDetails,
                    )
                    is UserRoute.Movies -> CatalogBrowseScreen(
                        title = "Movies",
                        itemsState = filterFeedState(homeFeedState, ContentType.MOVIE),
                        showProvenance = showProvenance,
                        showBack = false,
                        onBack = { currentRoute = UserRoute.Home },
                        onRefresh = { mainViewModel.refreshHomeFeed() },
                        onItemClick = openDetails,
                    )
                    is UserRoute.CategoryList -> CatalogBrowseScreen(
                        title = route.type?.label ?: "All Categories",
                        itemsState = filterFeedState(homeFeedState, route.type),
                        showProvenance = showProvenance,
                        showBack = true,
                        onBack = { currentRoute = UserRoute.Home },
                        onRefresh = { mainViewModel.refreshHomeFeed() },
                        onItemClick = openDetails,
                    )
                    is UserRoute.SectionList -> CatalogBrowseScreen(
                        title = route.title,
                        itemsState = UiState.Success(route.items),
                        showProvenance = showProvenance,
                        showBack = true,
                        onBack = { currentRoute = UserRoute.Home },
                        onRefresh = { mainViewModel.refreshHomeFeed() },
                        onItemClick = openDetails,
                    )
                    is UserRoute.Ott -> CatalogBrowseScreen(
                        title = route.name,
                        itemsState = ottState,
                        showProvenance = showProvenance,
                        showBack = true,
                        onBack = { currentRoute = UserRoute.Home },
                        onRefresh = { mainViewModel.openOttFilter(route.slug, route.name) },
                        onItemClick = openDetails,
                    )
                    is UserRoute.Search -> SearchScreen(
                        query = searchQuery,
                        searchState = searchState,
                        diagnostics = searchDiagnostics,
                        showProvenance = showProvenance,
                        onQueryChange = mainViewModel::updateSearchQuery,
                        onToggleProvenance = mainViewModel::toggleShowProvenance,
                        onBack = { currentRoute = UserRoute.Home },
                        onItemClick = openDetails,
                    )
                    is UserRoute.Chat -> CinemaChatScreen(
                        messages = chatMessages,
                        selectedMode = chatMode,
                        isSending = chatSending,
                        catalogContext = mainViewModel.catalogContextSummary(),
                        onSelectMode = chatViewModel::selectMode,
                        onSendMessage = chatViewModel::sendMessage,
                        onClearChat = chatViewModel::clearConversation,
                        onBack = { currentRoute = UserRoute.Home },
                    )
                    is UserRoute.Details -> {
                        val resolvedItem = (detailsState as? UiState.Success)?.data?.item ?: route.item
                        val canDownload = mainViewModel.isDownloadAllowed(resolvedItem) ||
                            episodeStreams.any { mainViewModel.isDownloadAllowed(resolvedItem, it) }
                        DetailsScreen(
                            fallbackItem = route.item,
                            detailsState = detailsState,
                            seasonEpisodes = seasonEpisodes,
                            streams = episodeStreams,
                            isLoadingStreams = isLoadingStreams,
                            isInWatchlist = mainViewModel.isInWatchlist(route.item.canonicalId),
                            isDownloadAllowed = canDownload,
                            onBack = { currentRoute = UserRoute.Home },
                        onSearchClick = { currentRoute = UserRoute.Search },
                        onToggleWatchlist = mainViewModel::toggleWatchlist,
                        onSeasonSelected = mainViewModel::loadEpisodesForSeason,
                        onEpisodePlay = { item, ep ->
                            mainViewModel.loadStreamsForEpisode(item, ep.episodeId)
                            mainViewModel.recordPlaybackStart(item, "S${ep.seasonNumber}E${ep.episodeNumber}")
                        },
                        onPlayStream = { item, _ -> mainViewModel.recordPlaybackStart(item) },
                        onDownloadStream = mainViewModel::startAuthorizedDownload,
                        onRelatedClick = openDetails,
                        onRetry = { mainViewModel.openItemDetails(route.item) },
                        onMessage = mainViewModel::emitMessage,
                    )
                    }
                    is UserRoute.Downloads -> DownloadsScreen(
                        downloads = downloads,
                        policy = downloadPolicy,
                        onBack = { currentRoute = UserRoute.Settings },
                        onRefresh = mainViewModel::refreshDownloadStatuses,
                        onRemove = mainViewModel::removeDownload,
                    )
                    is UserRoute.Notifications -> NotificationsScreen(
                        notifications = notifications,
                        onBack = { currentRoute = UserRoute.Home },
                    )
                    is UserRoute.Settings -> SettingsScreen(
                        userProfile = userProfile,
                        accountUid = currentUser.uid,
                        fallbackEmail = currentUser.email.orEmpty(),
                        emailVerified = currentUser.isEmailVerified,
                        fallbackName = currentUser.displayName ?: "Mana Viewer",
                        fallbackPhoto = currentUser.photoUrl?.toString(),
                        isAdminVerified = isAdminVerified,
                        adminCheckDetail = adminCheckDetail,
                        appConfig = appConfig,
                        watchlist = watchlist,
                        onOpenAdminPanel = { mainViewModel.setAdminMode(true) },
                        onRecheckAdminAccess = mainViewModel::recheckAdminAccess,
                        onCopyMessage = mainViewModel::emitMessage,
                        onOpenDownloads = {
                            mainViewModel.refreshDownloadStatuses()
                            currentRoute = UserRoute.Downloads
                        },
                        onOpenNotifications = { currentRoute = UserRoute.Notifications },
                        onItemClick = openDetails,
                        onSavePreferences = mainViewModel::savePreferences,
                        onSignOut = {
                            signOutUser(credentialManager, scope) {}
                        },
                    )
                }
            }
        }
    }
}

private fun filterFeedState(state: UiState<com.manacinema.app.data.model.HomeFeed>, type: ContentType?): UiState<List<CatalogItem>> =
    when (state) {
        is UiState.Loading -> UiState.Loading
        is UiState.Error -> UiState.Error(state.message)
        is UiState.Success -> UiState.Success(
            if (type == null) state.data.allItems
            else state.data.allItems.filter { it.type == type }
        )
    }

@Composable
private fun ManaBottomNavigationBar(
    currentRoute: UserRoute,
    onSelectRoute: (UserRoute) -> Unit,
    onCenterChatClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xF50B0B0E))
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            BottomNavItem(
                label = "Home",
                selected = currentRoute is UserRoute.Home,
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                onClick = { onSelectRoute(UserRoute.Home) },
            )
            BottomNavItem(
                label = "Series",
                selected = currentRoute is UserRoute.Series,
                selectedIcon = Icons.Rounded.Tv,
                unselectedIcon = Icons.Outlined.Tv,
                onClick = { onSelectRoute(UserRoute.Series) },
            )
            // Spacer for central floating Mana brand AI Concierge button
            Box(modifier = Modifier.size(64.dp))
            BottomNavItem(
                label = "Movies",
                selected = currentRoute is UserRoute.Movies,
                selectedIcon = Icons.Rounded.Movie,
                unselectedIcon = Icons.Outlined.Movie,
                onClick = { onSelectRoute(UserRoute.Movies) },
            )
            BottomNavItem(
                label = "Setting",
                selected = currentRoute is UserRoute.Settings,
                selectedIcon = Icons.Rounded.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                onClick = { onSelectRoute(UserRoute.Settings) },
            )
        }

        // Elevated center Mana Cinema emblem opening Gemini Cinema Concierge
        Surface(
            shape = CircleShape,
            color = ManaBackground,
            onClick = onCenterChatClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-14).dp)
                .size(58.dp)
                .shadow(14.dp, CircleShape, ambientColor = ManaPrimary, spotColor = ManaPrimary)
                .border(2.dp, ManaPrimary, CircleShape)
                .testTag("bottom_nav_center_ai_button"),
        ) {
            Image(
                painter = painterResource(id = R.drawable.mana_cinema_logo),
                contentDescription = "Open Mana Concierge AI",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = if (selected) ManaPrimary else ManaTextSecondary,
            modifier = Modifier.size(23.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) ManaPrimary else ManaTextSecondary,
        )
    }
}
