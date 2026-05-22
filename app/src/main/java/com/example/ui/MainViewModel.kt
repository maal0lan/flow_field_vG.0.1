package com.example.ui

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.service.McpServer
import com.example.service.NotificationHelper
import com.example.service.RetroSoundPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    // Dependencies
    private val database = AppDatabase.getDatabase(application)
    val taskRepository = TaskRepository(database.taskDao())
    val settings = SettingsManager(application)
    private val notificationHelper = NotificationHelper(application)

    // Task States
    val tasks: StateFlow<List<Task>> = taskRepository.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Custom UI Preferences States
    private val _isDarkMode = MutableStateFlow(settings.isDarkMode)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _themeAccentHex = MutableStateFlow(settings.themeAccentHex)
    val themeAccentHex: StateFlow<String> = _themeAccentHex.asStateFlow()

    private val _customBgColorHex = MutableStateFlow(settings.customBgColorHex)
    val customBgColorHex: StateFlow<String> = _customBgColorHex.asStateFlow()

    private val _customPanelColorHex = MutableStateFlow(settings.customPanelColorHex)
    val customPanelColorHex: StateFlow<String> = _customPanelColorHex.asStateFlow()

    private val _fontStyle = MutableStateFlow(settings.fontStyle)
    val fontStyle: StateFlow<String> = _fontStyle.asStateFlow()

    private val _isSoundEnabled = MutableStateFlow(settings.isSoundEnabled)
    val isSoundEnabled: StateFlow<Boolean> = _isSoundEnabled.asStateFlow()

    private val _isChiptuneEnabled = MutableStateFlow(settings.isChiptuneEnabled)
    val isChiptuneEnabled: StateFlow<Boolean> = _isChiptuneEnabled.asStateFlow()

    private val _screensaverTimeoutSec = MutableStateFlow(settings.screensaverTimeoutSeconds)
    val screensaverTimeoutSec: StateFlow<Int> = _screensaverTimeoutSec.asStateFlow()

    private val _gifUri = MutableStateFlow(settings.gifUri)
    val gifUri: StateFlow<String?> = _gifUri.asStateFlow()

    private val _birthYear = MutableStateFlow(settings.birthYear)
    val birthYear: StateFlow<Int> = _birthYear.asStateFlow()

    private val _birthMonth = MutableStateFlow(settings.birthMonth)
    val birthMonth: StateFlow<Int> = _birthMonth.asStateFlow()

    private val _birthDay = MutableStateFlow(settings.birthDay)
    val birthDay: StateFlow<Int> = _birthDay.asStateFlow()

    private val _focusSecondsAccumulated = MutableStateFlow(settings.focusSecondsAccumulated)
    val focusSecondsAccumulated: StateFlow<Int> = _focusSecondsAccumulated.asStateFlow()

    // Pomodoro Timer States
    private val _timerSecondsLeft = MutableStateFlow(settings.focusMinutes * 60)
    val timerSecondsLeft: StateFlow<Int> = _timerSecondsLeft.asStateFlow()

    private val _timerTotalSeconds = MutableStateFlow(settings.focusMinutes * 60)
    val timerTotalSeconds: StateFlow<Int> = _timerTotalSeconds.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private val _isBreakMode = MutableStateFlow(false)
    val isBreakMode: StateFlow<Boolean> = _isBreakMode.asStateFlow()

    private val _pomoFocusMins = MutableStateFlow(settings.focusMinutes)
    val pomoFocusMins: StateFlow<Int> = _pomoFocusMins.asStateFlow()

    private val _pomoBreakMins = MutableStateFlow(settings.breakMinutes)
    val pomoBreakMins: StateFlow<Int> = _pomoBreakMins.asStateFlow()

    private val _xpPoints = MutableStateFlow(0)
    val xpPoints: StateFlow<Int> = _xpPoints.asStateFlow()

    private var timerJob: Job? = null

    // Screensaver & Idle Tracking States
    private val _isScreensaverActive = MutableStateFlow(false)
    val isScreensaverActive: StateFlow<Boolean> = _isScreensaverActive.asStateFlow()

    private val _lastActivityTime = MutableStateFlow(System.currentTimeMillis())
    val lastActivityTime: StateFlow<Long> = _lastActivityTime.asStateFlow()

    // Local MCP Server Integration
    private var mcpServer: McpServer? = null

    init {
        // Tie sound enabled callback
        RetroSoundPlayer.isSoundEnabledCallback = { _isSoundEnabled.value }

        // Start background chiptune music if enabled on startup
        if (_isChiptuneEnabled.value) {
            RetroSoundPlayer.startChiptuneMusic(viewModelScope)
        }

        // Start Local MCP State Server
        startMcpServer()

        // Start Idle Checker Job for Screensaver
        startIdleChecker()
    }

    // --- Task Operations (Quests) ---
    fun addTask(title: String, category: String, priority: Int, notes: String = "") {
        viewModelScope.launch {
            val validCategory = if (category.isBlank()) "Quest" else category
            taskRepository.insert(Task(title = title, category = validCategory, priority = priority, notes = notes))
            playBeep(0)
            resetActivityTracker()
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val updated = task.copy(isCompleted = !task.isCompleted)
            taskRepository.update(updated)
            if (updated.isCompleted) {
                // Award retro XP!
                _xpPoints.update { it + (task.priority * 10) }
                // Reward Beep
                RetroSoundPlayer.playTaskComplete()
            } else {
                playBeep(0)
            }
            resetActivityTracker()
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskRepository.delete(task)
            playBeep(0)
            resetActivityTracker()
        }
    }

    // --- SharedPreferences Preference Modifiers ---
    fun setDarkMode(dark: Boolean) {
        settings.isDarkMode = dark
        _isDarkMode.value = dark
        resetActivityTracker()
    }

    fun setThemeAccent(hex: String) {
        settings.themeAccentHex = hex
        _themeAccentHex.value = hex
        resetActivityTracker()
    }

    fun setCustomBgColor(hex: String) {
        settings.customBgColorHex = hex
        _customBgColorHex.value = hex
        resetActivityTracker()
    }

    fun setCustomPanelColor(hex: String) {
        settings.customPanelColorHex = hex
        _customPanelColorHex.value = hex
        resetActivityTracker()
    }

    fun setFontStyle(style: String) {
        settings.fontStyle = style
        _fontStyle.value = style
        resetActivityTracker()
    }

    fun setSoundEnabled(enabled: Boolean) {
        settings.isSoundEnabled = enabled
        _isSoundEnabled.value = enabled
        resetActivityTracker()
    }

    fun setChiptuneEnabled(enabled: Boolean) {
        settings.isChiptuneEnabled = enabled
        _isChiptuneEnabled.value = enabled
        if (enabled) {
            RetroSoundPlayer.startChiptuneMusic(viewModelScope)
        } else {
            RetroSoundPlayer.stopChiptuneMusic()
        }
        resetActivityTracker()
    }

    fun setScreensaverTimeout(sec: Int) {
        settings.screensaverTimeoutSeconds = sec
        _screensaverTimeoutSec.value = sec
        resetActivityTracker()
    }

    fun setGifUri(uri: String?) {
        settings.gifUri = uri
        _gifUri.value = uri
        resetActivityTracker()
    }

    fun setBirthDate(year: Int, month: Int, day: Int) {
        settings.birthYear = year
        settings.birthMonth = month
        settings.birthDay = day
        _birthYear.value = year
        _birthMonth.value = month
        _birthDay.value = day
        resetActivityTracker()
    }

    fun getAccentColor(): Color {
        return try {
            Color(android.graphics.Color.parseColor(_themeAccentHex.value))
        } catch (e: Exception) {
            Color(0xFF00FFFF) // Cyan fallback
        }
    }

    // --- Pomodoro Engine ---
    fun toggleTimer() {
        resetActivityTracker()
        if (_isTimerRunning.value) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    private fun startTimer() {
        if (_isTimerRunning.value) return
        _isTimerRunning.value = true
        RetroSoundPlayer.playStartTimer()

        timerJob = viewModelScope.launch {
            while (_timerSecondsLeft.value > 0) {
                delay(1000)
                _timerSecondsLeft.update { it - 1 }
                if (!_isBreakMode.value) {
                    val updated = settings.focusSecondsAccumulated + 1
                    settings.focusSecondsAccumulated = updated
                    _focusSecondsAccumulated.value = updated
                }
            }
            onTimerFinish()
        }
    }

    fun pauseTimer() {
        _isTimerRunning.value = false
        timerJob?.cancel()
        RetroSoundPlayer.playStopTimer()
        resetActivityTracker()
    }

    fun resetTimer() {
        _isTimerRunning.value = false
        timerJob?.cancel()
        val baseMins = if (_isBreakMode.value) _pomoBreakMins.value else _pomoFocusMins.value
        _timerSecondsLeft.value = baseMins * 60
        _timerTotalSeconds.value = baseMins * 60
        RetroSoundPlayer.playUiClick()
        resetActivityTracker()
    }

    fun updatePomodoroTimes(focus: Int, breakMains: Int) {
        settings.focusMinutes = focus
        settings.breakMinutes = breakMains
        _pomoFocusMins.value = focus
        _pomoBreakMins.value = breakMains

        // Reset timer base parameters
        resetTimer()
    }

    private fun onTimerFinish() {
        _isTimerRunning.value = false
        val completedBreakMode = _isBreakMode.value

        if (!completedBreakMode) {
            // Completed Focus Session -> Go to break
            _isBreakMode.value = true
            _xpPoints.update { it + 50 } // Huge reward!
            val breakDuration = _pomoBreakMins.value * 60
            _timerSecondsLeft.value = breakDuration
            _timerTotalSeconds.value = breakDuration

            notificationHelper.postNotification(
                "FOCUS QUEST COMPLETE!",
                "Great work, level complete! Time for a 5-minute break."
            )
            // Retro synthesized triumph chord
            RetroSoundPlayer.playFocusComplete()
        } else {
            // Completed Break Session -> Back to focus
            _isBreakMode.value = false
            val focusDuration = _pomoFocusMins.value * 60
            _timerSecondsLeft.value = focusDuration
            _timerTotalSeconds.value = focusDuration

            notificationHelper.postNotification(
                "BREAK ENDED!",
                "Quest starts now! Enter Focus mode."
            )
            RetroSoundPlayer.playBreakComplete()
        }

        // Auto-switch handler
        if (settings.isAutoSwitch) {
            startTimer()
        }
    }

    // --- Idle & Screensaver Engine ---
    fun resetActivityTracker() {
        _lastActivityTime.value = System.currentTimeMillis()
        if (_isScreensaverActive.value) {
            _isScreensaverActive.value = false
            RetroSoundPlayer.playUiClick()
        }
    }

    fun forceTriggerScreensaver() {
        _isScreensaverActive.value = true
        RetroSoundPlayer.playUiClick()
    }

    private fun startIdleChecker() {
        viewModelScope.launch {
            while (true) {
                delay(2000) // check entry every 2 seconds
                val deltaMs = System.currentTimeMillis() - _lastActivityTime.value
                val limitMs = _screensaverTimeoutSec.value * 1000L
                if (!_isScreensaverActive.value && deltaMs >= limitMs) {
                    _isScreensaverActive.value = true
                }
            }
        }
    }

    // --- Integrated 8-bit Audio Beeper ---
    private fun playBeep(toneType: Int) {
        RetroSoundPlayer.playUiClick()
    }

    private fun playBeepDouble() {
        RetroSoundPlayer.playBreakComplete()
    }

    // --- Local MCP API server controller ---
    private fun startMcpServer() {
        mcpServer = McpServer(
            repository = taskRepository,
            timerInfoProvider = {
                val secLeft = _timerSecondsLeft.value
                val totalSec = _timerTotalSeconds.value
                val running = _isTimerRunning.value
                val mode = if (_isBreakMode.value) "Break" else "Focus"
                """{"mode":"$mode","isRunning":$running,"secondsRemaining":$secLeft,"totalSeconds":$totalSec}"""
            },
            onTriggerTimer = {
                viewModelScope.launch {
                    toggleTimer()
                }
            }
        )
        if (settings.isMcpEnabled) {
            mcpServer?.start()
        }
    }

    override fun onCleared() {
        super.onCleared()
        mcpServer?.stop()
        timerJob?.cancel()
    }
}
