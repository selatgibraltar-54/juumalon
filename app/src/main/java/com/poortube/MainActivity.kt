package com.poortube

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poortube.ui.components.ParentEmailApprovalDialog
import com.poortube.ui.components.PoortubeBottomNav
import com.poortube.ui.components.PoortubeTopBar
import com.poortube.ui.components.ProfileDialog
import com.poortube.ui.screens.BedtimeCurfewScreen
import com.poortube.ui.screens.DailyLimitScreen
import com.poortube.ui.screens.ExploreScreen
import com.poortube.ui.screens.FavoritesScreen
import com.poortube.ui.screens.HomeScreen
import com.poortube.ui.screens.InitialSetupScreen
import com.poortube.ui.screens.ParentControlScreen
import com.poortube.ui.screens.VideoPlayerScreen
import com.poortube.ui.theme.MyApplicationTheme
import com.poortube.ui.viewmodel.PoortubeViewModel
import com.poortube.ui.viewmodel.ScreenState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                PoortubeApp()
            }
        }
    }
}

@Composable
fun PoortubeApp(
    viewModel: PoortubeViewModel = viewModel()
) {
    val isSetupCompleted by viewModel.isSetupCompleted.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val parentConfig by viewModel.parentConfig.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeVideo by viewModel.activeVideo.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()

    val liveClock by viewModel.liveClock.collectAsStateWithLifecycle()
    val isBedtimeCurfewActive by viewModel.isBedtimeCurfewActive.collectAsStateWithLifecycle()
    val curfewWarningMinutes by viewModel.curfewWarningMinutes.collectAsStateWithLifecycle()
    val todayWatchedMinutes by viewModel.todayWatchedMinutes.collectAsStateWithLifecycle()
    val isDailyLimitReached by viewModel.isDailyLimitReached.collectAsStateWithLifecycle()

    val currentExtensionRequest by viewModel.currentExtensionRequest.collectAsStateWithLifecycle()
    val showEmailSimulationDialog by viewModel.showEmailSimulationDialog.collectAsStateWithLifecycle()
    val requestFeedbackBanner by viewModel.requestFeedbackBanner.collectAsStateWithLifecycle()

    val allWatchHistory by viewModel.allWatchHistory.collectAsStateWithLifecycle()
    val weeklyStats by viewModel.weeklyStats.collectAsStateWithLifecycle()
    val categoryStats by viewModel.categoryStats.collectAsStateWithLifecycle()
    val isParentUnlocked by viewModel.isParentUnlocked.collectAsStateWithLifecycle()
    val enteredPin by viewModel.enteredPin.collectAsStateWithLifecycle()
    val pinErrorMessage by viewModel.pinErrorMessage.collectAsStateWithLifecycle()
    val mathChallenge by viewModel.mathChallenge.collectAsStateWithLifecycle()

    var showProfileDialog by remember { mutableStateOf(false) }

    // First-install Initial Setup Screen
    if (!isSetupCompleted) {
        InitialSetupScreen(
            initialParentEmail = parentConfig.parentEmail,
            onCompleteSetupForKid = { parentEmail, childName, avatarEmoji, childAge, parentPin ->
                viewModel.completeInitialSetup(parentEmail, childName, avatarEmoji, childAge, parentPin)
            }
        )
        return
    }

    // Parent Interactive Email Approval Dialog (shows when child asks for more time)
    if (showEmailSimulationDialog && currentExtensionRequest != null) {
        ParentEmailApprovalDialog(
            request = currentExtensionRequest!!,
            parentEmail = parentConfig.parentEmail,
            onApprove = { customMinutes -> viewModel.approveExtensionRequest(customMinutes) },
            onReject = { viewModel.rejectExtensionRequest() },
            onDismiss = { viewModel.dismissEmailSimulationDialog() }
        )
    }

    // Handle Back Pressing gracefully
    BackHandler(enabled = currentScreen != ScreenState.HOME) {
        when (currentScreen) {
            ScreenState.PLAYER -> viewModel.closePlayer()
            ScreenState.PARENT_DASHBOARD -> viewModel.lockParentZone()
            ScreenState.PARENT_PIN_GATE -> viewModel.selectScreen(ScreenState.HOME)
            ScreenState.EXPLORE, ScreenState.FAVORITES -> viewModel.selectScreen(ScreenState.HOME)
            else -> {}
        }
    }

    // Profile Switcher & Creator Dialog
    if (showProfileDialog) {
        ProfileDialog(
            profiles = profiles,
            activeProfile = activeProfile,
            onProfileSelected = { viewModel.switchProfile(it) },
            onAddNewProfile = { name, avatar, ageGroup, limit ->
                viewModel.addNewProfile(name, avatar, ageGroup, limit)
            },
            onDismiss = { showProfileDialog = false }
        )
    }

    val isParentScreen = (currentScreen == ScreenState.PARENT_PIN_GATE || currentScreen == ScreenState.PARENT_DASHBOARD)

    // Check 9 PM Bedtime Curfew
    if (isBedtimeCurfewActive && !isParentScreen) {
        BedtimeCurfewScreen(
            curfewHour = parentConfig.bedtimeHour,
            liveClock = liveClock,
            requestFeedbackBanner = requestFeedbackBanner,
            onRequestMoreTime = { viewModel.requestMoreTime() },
            onOpenParentZone = { viewModel.selectScreen(ScreenState.PARENT_DASHBOARD) }
        )
        return
    }

    // Check Daily Watch Quota Limit
    if (isDailyLimitReached && !isParentScreen) {
        DailyLimitScreen(
            dailyLimitMinutes = activeProfile?.dailyLimitMinutes ?: parentConfig.dailyLimitMinutes,
            requestFeedbackBanner = requestFeedbackBanner,
            onRequestMoreTime = { viewModel.requestMoreTime() },
            onOpenParentZone = { viewModel.selectScreen(ScreenState.PARENT_DASHBOARD) }
        )
        return
    }

    // Main Kids YouTube Application Layout
    val hideNav = (currentScreen == ScreenState.PLAYER)

    Scaffold(
        topBar = {
            if (!hideNav && !isParentScreen) {
                PoortubeTopBar(
                    activeProfile = activeProfile,
                    curfewWarningMinutes = curfewWarningMinutes,
                    liveClock = liveClock,
                    onProfileClick = { showProfileDialog = true },
                    onParentZoneClick = { viewModel.selectScreen(ScreenState.PARENT_DASHBOARD) }
                )
            }
        },
        bottomBar = {
            if (!hideNav) {
                PoortubeBottomNav(
                    currentScreen = currentScreen,
                    onTabSelected = { viewModel.selectScreen(it) }
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                ScreenState.HOME -> {
                    HomeScreen(
                        activeProfile = activeProfile,
                        videos = viewModel.getFilteredVideos(),
                        favorites = favorites,
                        selectedCategory = selectedCategory,
                        todayMinutesWatched = todayWatchedMinutes,
                        onCategorySelected = { viewModel.selectCategory(it) },
                        onVideoClick = { viewModel.openVideoPlayer(it) },
                        onFavoriteToggle = { viewModel.toggleFavorite(it) }
                    )
                }
                ScreenState.EXPLORE -> {
                    ExploreScreen(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        videos = viewModel.getFilteredVideos(),
                        favorites = favorites,
                        onVideoClick = { viewModel.openVideoPlayer(it) },
                        onFavoriteToggle = { viewModel.toggleFavorite(it) }
                    )
                }
                ScreenState.FAVORITES -> {
                    FavoritesScreen(
                        activeProfile = activeProfile,
                        favoriteVideos = viewModel.getFavoriteVideos(),
                        onVideoClick = { viewModel.openVideoPlayer(it) },
                        onFavoriteToggle = { viewModel.toggleFavorite(it) }
                    )
                }
                ScreenState.PLAYER -> {
                    activeVideo?.let { video ->
                        VideoPlayerScreen(
                            video = video,
                            playerState = playerState,
                            isFavorite = favorites.contains(video.id),
                            relatedVideos = viewModel.getFilteredVideos(),
                            onTogglePlayPause = { viewModel.togglePlayPause() },
                            onSeek = { viewModel.seekTo(it) },
                            onToggleMute = { viewModel.toggleMute() },
                            onToggleTheaterMode = { viewModel.toggleTheaterMode() },
                            onReplay = { viewModel.replayVideo() },
                            onClosePlayer = { viewModel.closePlayer() },
                            onFavoriteToggle = { viewModel.toggleFavorite(video) },
                            onAnswerQuiz = { viewModel.answerQuiz(it) },
                            onSelectRelatedVideo = { viewModel.openVideoPlayer(it) }
                        )
                    }
                }
                ScreenState.PARENT_PIN_GATE, ScreenState.PARENT_DASHBOARD -> {
                    ParentControlScreen(
                        isUnlocked = isParentUnlocked,
                        parentConfig = parentConfig,
                        activeProfile = activeProfile,
                        profiles = profiles,
                        todayMinutesWatched = todayWatchedMinutes,
                        weeklyStats = weeklyStats,
                        categoryStats = categoryStats,
                        watchHistory = allWatchHistory,
                        enteredPin = enteredPin,
                        pinErrorMessage = pinErrorMessage,
                        mathChallenge = mathChallenge,
                        onPinDigit = { viewModel.onPinDigitEntered(it) },
                        onPinBackspace = { viewModel.onPinBackspace() },
                        onVerifyMath = { viewModel.verifyMathChallenge(it) },
                        onLockParentZone = { viewModel.lockParentZone() },
                        onUpdateConfig = { viewModel.updateParentConfig(it) },
                        onGrantOverride = { viewModel.grantBedtimeCurfewOverride(it) },
                        onClearHistory = { viewModel.clearAllWatchHistory() },
                        onAddNewProfile = { name, avatar, ageGroup, limit ->
                            viewModel.addNewProfile(name, avatar, ageGroup, limit)
                        },
                        onDeleteProfile = { viewModel.deleteProfile(it) },
                        onBackToHome = { viewModel.selectScreen(ScreenState.HOME) }
                    )
                }
            }
        }
    }
}
