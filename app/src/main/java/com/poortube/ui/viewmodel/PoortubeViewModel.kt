package com.poortube.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.poortube.data.local.PreferencesHelper
import com.poortube.data.local.VideoCatalog
import com.poortube.data.local.db.AppDatabase
import com.poortube.data.model.ChildProfile
import com.poortube.data.model.ParentConfig
import com.poortube.data.model.RequestStatus
import com.poortube.data.model.TimeExtensionRequest
import com.poortube.data.model.VideoItem
import com.poortube.data.model.WatchHistoryRecord
import com.poortube.data.repository.PoortubeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class ScreenState {
    HOME,
    EXPLORE,
    FAVORITES,
    PLAYER,
    PARENT_PIN_GATE,
    PARENT_DASHBOARD
}

data class PlayerUiState(
    val isPlaying: Boolean = false,
    val currentSeconds: Int = 0,
    val totalSeconds: Int = 200,
    val isMuted: Boolean = false,
    val isTheaterMode: Boolean = false,
    val showMoralLesson: Boolean = false,
    val showQuiz: Boolean = false,
    val selectedQuizIndex: Int? = null,
    val isQuizAnsweredCorrectly: Boolean? = null
)

data class MathChallenge(
    val question: String,
    val answer: Int
)

class PoortubeViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val preferencesHelper = PreferencesHelper(application)
    private val repository = PoortubeRepository(database, preferencesHelper)

    val profiles: StateFlow<List<ChildProfile>> = repository.profilesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _activeProfile = MutableStateFlow<ChildProfile?>(null)
    val activeProfile: StateFlow<ChildProfile?> = _activeProfile.asStateFlow()

    private val _parentConfig = MutableStateFlow(repository.getParentConfig())
    val parentConfig: StateFlow<ParentConfig> = _parentConfig.asStateFlow()

    private val _currentScreen = MutableStateFlow(ScreenState.HOME)
    val currentScreen: StateFlow<ScreenState> = _currentScreen.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeVideo = MutableStateFlow<VideoItem?>(null)
    val activeVideo: StateFlow<VideoItem?> = _activeVideo.asStateFlow()

    private val _playerState = MutableStateFlow(PlayerUiState())
    val playerState: StateFlow<PlayerUiState> = _playerState.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    // Safety & Curfew State
    private val _isBedtimeCurfewActive = MutableStateFlow(false)
    val isBedtimeCurfewActive: StateFlow<Boolean> = _isBedtimeCurfewActive.asStateFlow()

    private val _curfewWarningMinutes = MutableStateFlow<Int?>(null)
    val curfewWarningMinutes: StateFlow<Int?> = _curfewWarningMinutes.asStateFlow()

    private val _todayWatchedMinutes = MutableStateFlow(0)
    val todayWatchedMinutes: StateFlow<Int> = _todayWatchedMinutes.asStateFlow()

    private val _isDailyLimitReached = MutableStateFlow(false)
    val isDailyLimitReached: StateFlow<Boolean> = _isDailyLimitReached.asStateFlow()

    // Parental Dashboard Data
    private val _allWatchHistory = MutableStateFlow<List<WatchHistoryRecord>>(emptyList())
    val allWatchHistory: StateFlow<List<WatchHistoryRecord>> = _allWatchHistory.asStateFlow()

    private val _weeklyStats = MutableStateFlow<List<Pair<String, Int>>>(emptyList())
    val weeklyStats: StateFlow<List<Pair<String, Int>>> = _weeklyStats.asStateFlow()

    private val _categoryStats = MutableStateFlow<Map<String, Int>>(emptyMap())
    val categoryStats: StateFlow<Map<String, Int>> = _categoryStats.asStateFlow()

    private val _isParentUnlocked = MutableStateFlow(false)
    val isParentUnlocked: StateFlow<Boolean> = _isParentUnlocked.asStateFlow()

    private val _enteredPin = MutableStateFlow("")
    val enteredPin: StateFlow<String> = _enteredPin.asStateFlow()

    private val _pinErrorMessage = MutableStateFlow<String?>(null)
    val pinErrorMessage: StateFlow<String?> = _pinErrorMessage.asStateFlow()

    private val _mathChallenge = MutableStateFlow(generateMathChallenge())
    val mathChallenge: StateFlow<MathChallenge> = _mathChallenge.asStateFlow()

    // Time Extension Request via Parent Email Approval Flow
    private val _currentExtensionRequest = MutableStateFlow<TimeExtensionRequest?>(null)
    val currentExtensionRequest: StateFlow<TimeExtensionRequest?> = _currentExtensionRequest.asStateFlow()

    private val _showEmailSimulationDialog = MutableStateFlow(false)
    val showEmailSimulationDialog: StateFlow<Boolean> = _showEmailSimulationDialog.asStateFlow()

    private val _requestFeedbackBanner = MutableStateFlow<String?>(null)
    val requestFeedbackBanner: StateFlow<String?> = _requestFeedbackBanner.asStateFlow()

    // Setup Wizard State
    private val _isSetupCompleted = MutableStateFlow(preferencesHelper.isSetupCompleted)
    val isSetupCompleted: StateFlow<Boolean> = _isSetupCompleted.asStateFlow()

    // Realtime Clock (Kronos SNTP) Integration
    private val realtimeClockManager = com.poortube.data.clock.RealtimeClockManager(application)
    private val _liveClock = MutableStateFlow(realtimeClockManager.getSnapshot())
    val liveClock: StateFlow<com.poortube.data.clock.RealtimeClockSnapshot> = _liveClock.asStateFlow()

    private var playbackJob: Job? = null
    private var clockMonitorJob: Job? = null
    private var uncommittedWatchSeconds = 0

    init {
        viewModelScope.launch {
            val defaultProfile = repository.ensureDefaultProfile()
            _activeProfile.value = defaultProfile
            refreshParentData()
            checkCurfewAndLimits()
            loadFavorites(defaultProfile.id)
        }

        startClockMonitor()
    }

    private fun startClockMonitor() {
        clockMonitorJob?.cancel()
        clockMonitorJob = viewModelScope.launch {
            realtimeClockManager.liveClockFlow.collect { snapshot ->
                _liveClock.value = snapshot
                // Evaluate curfew check whenever seconds roll or on minute tick
                if (snapshot.currentSecond == 0 || snapshot.currentSecond % 15 == 0) {
                    checkCurfewAndLimits()
                }
            }
        }
    }

    private fun checkCurfewAndLimits() {
        val config = _parentConfig.value
        val snapshot = realtimeClockManager.getSnapshot()
        val currentHour = snapshot.currentHour
        val currentMinute = snapshot.currentMinute

        if (repository.isCurfewOverridden()) {
            _isBedtimeCurfewActive.value = false
            _curfewWarningMinutes.value = null
            return
        }

        if (config.isCurfewEnabled) {
            val curfewHour = config.bedtimeHour // default 21 (9:00 PM)
            val curfewMin = config.bedtimeMinute

            val isPastCurfew = (currentHour > curfewHour) ||
                    (currentHour == curfewHour && currentMinute >= curfewMin) ||
                    (currentHour < 6)

            _isBedtimeCurfewActive.value = isPastCurfew

            if (!isPastCurfew && currentHour == (curfewHour - 1) && currentMinute >= 30) {
                val minsLeft = 60 - currentMinute + curfewMin
                _curfewWarningMinutes.value = minsLeft
            } else {
                _curfewWarningMinutes.value = null
            }
        } else {
            _isBedtimeCurfewActive.value = false
            _curfewWarningMinutes.value = null
        }

        val active = _activeProfile.value
        if (active != null) {
            val limit = if (active.dailyLimitMinutes > 0) active.dailyLimitMinutes else config.dailyLimitMinutes
            if (limit > 0 && _todayWatchedMinutes.value >= limit && !repository.isCurfewOverridden()) {
                _isDailyLimitReached.value = true
            } else {
                _isDailyLimitReached.value = false
            }
        }
    }

    private fun loadFavorites(profileId: String) {
        viewModelScope.launch {
            repository.getFavoritesFlow(profileId).collect { ids ->
                _favorites.value = ids.toSet()
            }
        }
    }

    fun selectScreen(screen: ScreenState) {
        if (screen == ScreenState.PARENT_DASHBOARD) {
            if (_isParentUnlocked.value) {
                _currentScreen.value = ScreenState.PARENT_DASHBOARD
                refreshParentData()
            } else {
                _enteredPin.value = ""
                _pinErrorMessage.value = null
                _mathChallenge.value = generateMathChallenge()
                _currentScreen.value = ScreenState.PARENT_PIN_GATE
            }
        } else {
            _currentScreen.value = screen
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun switchProfile(profile: ChildProfile) {
        _activeProfile.value = profile
        repository.setActiveProfileId(profile.id)
        loadFavorites(profile.id)
        refreshTodayWatchStats(profile.id)
        checkCurfewAndLimits()
    }

    fun addNewProfile(name: String, avatar: String, ageGroup: String, dailyLimit: Int) {
        viewModelScope.launch {
            val newProfile = repository.createProfile(name, avatar, ageGroup, dailyLimit)
            _activeProfile.value = newProfile
            loadFavorites(newProfile.id)
            refreshParentData()
        }
    }

    fun deleteProfile(profileId: String) {
        viewModelScope.launch {
            repository.deleteProfile(profileId)
            refreshParentData()
        }
    }

    fun openVideoPlayer(video: VideoItem) {
        _activeVideo.value = video
        _playerState.value = PlayerUiState(
            isPlaying = true,
            currentSeconds = 0,
            totalSeconds = video.durationSeconds,
            isMuted = false,
            showMoralLesson = false,
            showQuiz = false
        )
        uncommittedWatchSeconds = 0
        _currentScreen.value = ScreenState.PLAYER
        startPlaybackSimulation()
    }

    fun togglePlayPause() {
        val curr = _playerState.value.isPlaying
        _playerState.value = _playerState.value.copy(isPlaying = !curr)
        if (!curr) {
            startPlaybackSimulation()
        } else {
            playbackJob?.cancel()
            flushWatchedSeconds()
        }
    }

    fun seekTo(seconds: Int) {
        _playerState.value = _playerState.value.copy(
            currentSeconds = seconds.coerceIn(0, _playerState.value.totalSeconds)
        )
    }

    fun toggleMute() {
        val curr = _playerState.value.isMuted
        _playerState.value = _playerState.value.copy(isMuted = !curr)
    }

    fun toggleTheaterMode() {
        val curr = _playerState.value.isTheaterMode
        _playerState.value = _playerState.value.copy(isTheaterMode = !curr)
    }

    fun replayVideo() {
        _playerState.value = _playerState.value.copy(
            currentSeconds = 0,
            isPlaying = true,
            showMoralLesson = false,
            showQuiz = false,
            selectedQuizIndex = null,
            isQuizAnsweredCorrectly = null
        )
        startPlaybackSimulation()
    }

    fun closePlayer() {
        playbackJob?.cancel()
        flushWatchedSeconds()
        _playerState.value = _playerState.value.copy(isPlaying = false)
        _activeVideo.value = null
        _currentScreen.value = ScreenState.HOME
    }

    fun answerQuiz(optionIndex: Int) {
        val video = _activeVideo.value ?: return
        val isCorrect = (optionIndex == video.quizCorrectIndex)
        _playerState.value = _playerState.value.copy(
            selectedQuizIndex = optionIndex,
            isQuizAnsweredCorrectly = isCorrect
        )
    }

    fun toggleFavorite(video: VideoItem) {
        val profile = _activeProfile.value ?: return
        val isFav = _favorites.value.contains(video.id)
        viewModelScope.launch {
            repository.toggleFavorite(profile.id, video.id, isFav)
        }
    }

    private fun startPlaybackSimulation() {
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            while (_playerState.value.isPlaying) {
                delay(1000)
                val curr = _playerState.value.currentSeconds
                val total = _playerState.value.totalSeconds
                if (curr < total) {
                    _playerState.value = _playerState.value.copy(currentSeconds = curr + 1)
                    uncommittedWatchSeconds++
                    if (uncommittedWatchSeconds >= 10) {
                        flushWatchedSeconds()
                    }
                } else {
                    _playerState.value = _playerState.value.copy(
                        isPlaying = false,
                        showMoralLesson = true,
                        showQuiz = _activeVideo.value?.quizQuestion?.isNotBlank() == true
                    )
                    flushWatchedSeconds()
                    break
                }
            }
        }
    }

    private fun flushWatchedSeconds() {
        val profile = _activeProfile.value ?: return
        val video = _activeVideo.value ?: return
        val secToSave = uncommittedWatchSeconds
        if (secToSave > 0) {
            uncommittedWatchSeconds = 0
            viewModelScope.launch {
                repository.recordWatchActivity(profile, video, secToSave)
                refreshTodayWatchStats(profile.id)
                checkCurfewAndLimits()
            }
        }
    }

    private fun refreshTodayWatchStats(profileId: String) {
        viewModelScope.launch {
            val mins = repository.getTodayWatchedMinutes(profileId)
            _todayWatchedMinutes.value = mins
        }
    }

    fun refreshParentData() {
        val profile = _activeProfile.value ?: return
        viewModelScope.launch {
            refreshTodayWatchStats(profile.id)
            repository.allWatchRecordsFlow.collect { records ->
                _allWatchHistory.value = records
            }
        }
        viewModelScope.launch {
            _weeklyStats.value = repository.getWeeklyWatchStats(profile.id)
            _categoryStats.value = repository.getCategoryBreakdownToday(profile.id)
        }
    }

    fun onPinDigitEntered(digit: Char) {
        if (_enteredPin.value.length < 4) {
            val newPin = _enteredPin.value + digit
            _enteredPin.value = newPin
            _pinErrorMessage.value = null
            if (newPin.length == 4) {
                verifyPin(newPin)
            }
        }
    }

    fun onPinBackspace() {
        if (_enteredPin.value.isNotEmpty()) {
            _enteredPin.value = _enteredPin.value.dropLast(1)
            _pinErrorMessage.value = null
        }
    }

    private fun verifyPin(pin: String) {
        if (pin == _parentConfig.value.parentPin) {
            _isParentUnlocked.value = true
            _currentScreen.value = ScreenState.PARENT_DASHBOARD
            refreshParentData()
        } else {
            _pinErrorMessage.value = "PIN salah. Coba lagi atau gunakan tantangan matematika."
            _enteredPin.value = ""
        }
    }

    fun verifyMathChallenge(answer: Int): Boolean {
        if (answer == _mathChallenge.value.answer) {
            _isParentUnlocked.value = true
            _currentScreen.value = ScreenState.PARENT_DASHBOARD
            refreshParentData()
            return true
        } else {
            _pinErrorMessage.value = "Jawaban matematika salah! Hanya untuk orang tua."
            _mathChallenge.value = generateMathChallenge()
            return false
        }
    }

    fun lockParentZone() {
        _isParentUnlocked.value = false
        _currentScreen.value = ScreenState.HOME
    }

    fun updateParentConfig(newConfig: ParentConfig) {
        _parentConfig.value = newConfig
        repository.updateParentConfig(newConfig)
        checkCurfewAndLimits()
    }

    fun grantBedtimeCurfewOverride(minutes: Int) {
        repository.grantTemporaryOverride(minutes)
        _isBedtimeCurfewActive.value = false
        _isDailyLimitReached.value = false
        checkCurfewAndLimits()
    }

    fun clearAllWatchHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
            refreshParentData()
            _todayWatchedMinutes.value = 0
            _isDailyLimitReached.value = false
        }
    }

    fun getFilteredVideos(): List<VideoItem> {
        val all = repository.getAllVideos()
        val category = _selectedCategory.value
        val query = _searchQuery.value.trim().lowercase()
        val allowed = _parentConfig.value.allowedCategories

        return all.filter { video ->
            val matchCategory = if (category == "Semua") {
                allowed.contains("Semua") || allowed.contains(video.category)
            } else {
                video.category == category && (allowed.contains("Semua") || allowed.contains(video.category))
            }

            val matchQuery = if (query.isEmpty()) {
                true
            } else {
                video.title.lowercase().contains(query) ||
                        video.description.lowercase().contains(query) ||
                        video.channel.lowercase().contains(query) ||
                        video.category.lowercase().contains(query)
            }

            matchCategory && matchQuery
        }
    }

    fun getFavoriteVideos(): List<VideoItem> {
        val favIds = _favorites.value
        return repository.getAllVideos().filter { favIds.contains(it.id) }
    }

    private fun generateMathChallenge(): MathChallenge {
        val num1 = (3..9).random()
        val num2 = (4..8).random()
        return MathChallenge(
            question = "Berapa $num1 × $num2?",
            answer = num1 * num2
        )
    }

    fun requestMoreTime(reason: String = "Mau lanjut nonton video edukasi sebentar ya Bun 🙏") {
        val profile = _activeProfile.value
        val req = TimeExtensionRequest(
            profileId = profile?.id ?: "child_1",
            profileName = profile?.name ?: "Adik Cilik",
            profileAvatar = profile?.avatarEmoji ?: "🦁",
            reason = reason,
            status = RequestStatus.PENDING
        )
        _currentExtensionRequest.value = req
        _showEmailSimulationDialog.value = true
        _requestFeedbackBanner.value = "Permintaan tambahan waktu telah dikirim ke email Ayah & Bunda (${_parentConfig.value.parentEmail})! ⏳"
    }

    fun approveExtensionRequest(customMinutes: Int) {
        val current = _currentExtensionRequest.value
        if (current != null) {
            _currentExtensionRequest.value = current.copy(
                status = RequestStatus.APPROVED,
                grantedMinutes = customMinutes,
                resolvedAt = System.currentTimeMillis()
            )
        }
        grantBedtimeCurfewOverride(customMinutes)
        _isDailyLimitReached.value = false
        _isBedtimeCurfewActive.value = false
        _requestFeedbackBanner.value = "Yey! Ayah & Bunda memberikan tambahan waktu $customMinutes menit! Selamat belajar! 🎉"
        _showEmailSimulationDialog.value = false
    }

    fun rejectExtensionRequest() {
        val current = _currentExtensionRequest.value
        if (current != null) {
            _currentExtensionRequest.value = current.copy(
                status = RequestStatus.REJECTED,
                resolvedAt = System.currentTimeMillis()
            )
        }
        _requestFeedbackBanner.value = "Permintaan tambahan waktu digagalkan oleh Ayah & Bunda. Waktunya istirahat ya adik cilik! 😊"
        _showEmailSimulationDialog.value = false
    }

    fun openEmailApprovalDialog() {
        _showEmailSimulationDialog.value = true
    }

    fun dismissEmailSimulationDialog() {
        _showEmailSimulationDialog.value = false
    }

    fun clearRequestFeedbackBanner() {
        _requestFeedbackBanner.value = null
    }

    fun completeInitialSetup(
        parentEmail: String,
        childName: String,
        avatarEmoji: String,
        childAge: Int,
        parentPin: String
    ) {
        viewModelScope.launch {
            preferencesHelper.isSetupCompleted = true
            preferencesHelper.parentEmail = parentEmail
            preferencesHelper.parentPin = parentPin
            preferencesHelper.childAge = childAge

            val updatedConfig = _parentConfig.value.copy(
                parentEmail = parentEmail,
                parentPin = parentPin
            )
            updateParentConfig(updatedConfig)

            // Create initial child profile
            val ageLabel = if (childAge <= 4) "Balita ($childAge thn)" else if (childAge <= 7) "TK / PAUD ($childAge thn)" else "SD ($childAge thn)"
            val profile = repository.createProfile(childName, avatarEmoji, ageLabel, 45)
            _activeProfile.value = profile
            _isSetupCompleted.value = true
            refreshParentData()
        }
    }

    fun resetSetup() {
        preferencesHelper.isSetupCompleted = false
        _isSetupCompleted.value = false
    }

    override fun onCleared() {
        super.onCleared()
        playbackJob?.cancel()
        clockMonitorJob?.cancel()
        flushWatchedSeconds()
    }
}
