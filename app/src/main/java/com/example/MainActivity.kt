package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.service.RetroSoundPlayer
import kotlin.math.abs

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    // Permission launcher for Android 13+ alerts
    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.resetActivityTracker()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Prompt notification permission if necessary on API 33+
        checkAndRequestNotifications()

        setContent {
            val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
            val themeAccentHex by viewModel.themeAccentHex.collectAsStateWithLifecycle()
            val themeColorAccent = viewModel.getAccentColor()

            val tasks by viewModel.tasks.collectAsStateWithLifecycle()
            
            // Collect Pomodoro States
            val timerSecondsLeft by viewModel.timerSecondsLeft.collectAsStateWithLifecycle()
            val timerTotalSeconds by viewModel.timerTotalSeconds.collectAsStateWithLifecycle()
            val isTimerRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()
            val isBreakMode by viewModel.isBreakMode.collectAsStateWithLifecycle()
            val xpPoints by viewModel.xpPoints.collectAsStateWithLifecycle()
            val pomoFocusMins by viewModel.pomoFocusMins.collectAsStateWithLifecycle()
            val pomoBreakMins by viewModel.pomoBreakMins.collectAsStateWithLifecycle()
            
            // Screensaver variables
            val isScreensaverActive by viewModel.isScreensaverActive.collectAsStateWithLifecycle()
            val screensaverTimeoutSec by viewModel.screensaverTimeoutSec.collectAsStateWithLifecycle()

            // Theme custom states
            val fontStyle by viewModel.fontStyle.collectAsStateWithLifecycle()
            val customBgColorHex by viewModel.customBgColorHex.collectAsStateWithLifecycle()
            val customPanelColorHex by viewModel.customPanelColorHex.collectAsStateWithLifecycle()
            val isChiptuneEnabled by viewModel.isChiptuneEnabled.collectAsStateWithLifecycle()

            val lastActivityTime by viewModel.lastActivityTime.collectAsStateWithLifecycle()
            val gifUri by viewModel.gifUri.collectAsStateWithLifecycle()
            val birthYear by viewModel.birthYear.collectAsStateWithLifecycle()
            val birthMonth by viewModel.birthMonth.collectAsStateWithLifecycle()
            val birthDay by viewModel.birthDay.collectAsStateWithLifecycle()
            val focusSecondsAccumulated by viewModel.focusSecondsAccumulated.collectAsStateWithLifecycle()

            // 2D Swiping state indexes:
            // (0,0): Time Only screen
            // (1,0): focus (timer) page
            // (-1,0): todo quests page
            // (0,1): settings page
            // (0,-1): theme changer page
            var currentX by remember { mutableStateOf(0) }
            var currentY by remember { mutableStateOf(0) }

            val chosenFontFamily = getFontFamilyForStyle(fontStyle)
            val resolvedBgColor = Color(android.graphics.Color.parseColor(customBgColorHex))

            MyApplicationTheme(darkTheme = isDark) {
                if (isScreensaverActive) {
                    ScreensaverScreen(
                        themeAccent = themeColorAccent,
                        isDark = isDark,
                        onExit = { viewModel.resetActivityTracker() }
                    )
                } else {
                    // Frame reset tracking clicks & 2D swipes
                    var dragAccumulatorX by remember { mutableStateOf(0f) }
                    var dragAccumulatorY by remember { mutableStateOf(0f) }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(resolvedBgColor)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = { viewModel.resetActivityTracker() },
                                    onTap = { viewModel.resetActivityTracker() }
                                )
                            }
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = {
                                        dragAccumulatorX = 0f
                                        dragAccumulatorY = 0f
                                        viewModel.resetActivityTracker()
                                    },
                                    onDragEnd = {
                                        val swipeThreshold = 140f
                                        if (abs(dragAccumulatorX) > abs(dragAccumulatorY)) {
                                            // Swipe horizontally
                                            if (dragAccumulatorX < -swipeThreshold) {
                                                // Draged finger left -> slide next screen from right target (Focus page)
                                                if (currentY == 0) {
                                                    if (currentX == 0) {
                                                        currentX = 1
                                                        RetroSoundPlayer.playUiClick()
                                                    } else if (currentX == -1) {
                                                        currentX = 0
                                                        RetroSoundPlayer.playUiClick()
                                                    }
                                                }
                                            } else if (dragAccumulatorX > swipeThreshold) {
                                                // Draged finger right -> slide screen from left target (Todo page)
                                                if (currentY == 0) {
                                                    if (currentX == 0) {
                                                        currentX = -1
                                                        RetroSoundPlayer.playUiClick()
                                                    } else if (currentX == 1) {
                                                        currentX = 0
                                                        RetroSoundPlayer.playUiClick()
                                                    }
                                                }
                                            }
                                        } else {
                                            // Swipe vertically
                                            if (dragAccumulatorY < -swipeThreshold) {
                                                // Draged finger up -> slide settings page from bottom
                                                if (currentX == 0) {
                                                    if (currentY == 0) {
                                                        currentY = 1
                                                        RetroSoundPlayer.playUiClick()
                                                    } else if (currentY == -1) {
                                                        currentY = 0
                                                        RetroSoundPlayer.playUiClick()
                                                    }
                                                }
                                            } else if (dragAccumulatorY > swipeThreshold) {
                                                // Draged finger down -> slide theme page from top
                                                if (currentX == 0) {
                                                     if (currentY == 0) {
                                                        currentY = -1
                                                        RetroSoundPlayer.playUiClick()
                                                    } else if (currentY == 1) {
                                                        currentY = 0
                                                        RetroSoundPlayer.playUiClick()
                                                    }
                                                }
                                            }
                                        }
                                        viewModel.resetActivityTracker()
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragAccumulatorX += dragAmount.x
                                        dragAccumulatorY += dragAmount.y
                                    }
                                )
                            }
                    ) {
                        // 2. Main 2D Slide Container Frame
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val containerWidthPx = constraints.maxWidth.toFloat()
                            val containerHeightPx = constraints.maxHeight.toFloat()

                            // Animating coordinates
                            val animXOffsetX by animateFloatAsState(
                                targetValue = currentX.toFloat(),
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow)
                            )
                            val animYOffsetY by animateFloatAsState(
                                targetValue = currentY.toFloat(),
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow)
                            )

                            // --- PAGE (-1, 0): Quests Register (Todo page) ---
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .offset {
                                        IntOffset(
                                            x = ((-1f - animXOffsetX) * containerWidthPx).toInt(),
                                            y = ((0f - animYOffsetY) * containerHeightPx).toInt()
                                        )
                                    }
                            ) {
                                TaskScreen(
                                    taskList = tasks,
                                    themeAccent = themeColorAccent,
                                    isDark = isDark,
                                    fontStyle = fontStyle,
                                    customBgColorHex = customBgColorHex,
                                    customPanelColorHex = customPanelColorHex,
                                    focusSecondsAccumulated = focusSecondsAccumulated,
                                    onAddTask = { title, cat, prio ->
                                        viewModel.addTask(title, cat, prio)
                                    },
                                    onToggleTask = { task -> viewModel.toggleTaskCompletion(task) },
                                    onDeleteTask = { task -> viewModel.deleteTask(task) }
                                )
                            }

                            // --- PAGE (1, 0): Focus (Timer page) ---
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .offset {
                                        IntOffset(
                                            x = ((1f - animXOffsetX) * containerWidthPx).toInt(),
                                            y = ((0f - animYOffsetY) * containerHeightPx).toInt()
                                        )
                                    }
                            ) {
                                TimerScreen(
                                    timerSecondsLeft = timerSecondsLeft,
                                    timerTotalSeconds = timerTotalSeconds,
                                    isTimerRunning = isTimerRunning,
                                    isBreakMode = isBreakMode,
                                    xpPoints = xpPoints,
                                    themeAccent = themeColorAccent,
                                    isDark = isDark,
                                    fontStyle = fontStyle,
                                    customBgColorHex = customBgColorHex,
                                    customPanelColorHex = customPanelColorHex,
                                    onToggleTimer = { viewModel.toggleTimer() },
                                    onResetTimer = { viewModel.resetTimer() },
                                    onTriggerScreensaver = { viewModel.forceTriggerScreensaver() }
                                )
                            }

                            // --- PAGE (0, 1): Settings (Config page) ---
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .offset {
                                        IntOffset(
                                            x = ((0f - animXOffsetX) * containerWidthPx).toInt(),
                                            y = ((1f - animYOffsetY) * containerHeightPx).toInt()
                                        )
                                    }
                            ) {
                                SettingsScreen(
                                    isDark = isDark,
                                    onDarkChanged = { viewModel.setDarkMode(it) },
                                    themeAccentHex = themeAccentHex,
                                    onAccentChanged = { viewModel.setThemeAccent(it) },
                                    pomoFocusMins = pomoFocusMins,
                                    pomoBreakMins = pomoBreakMins,
                                    onTimerMinsChanged = { f, b -> viewModel.updatePomodoroTimes(f, b) },
                                    screensaverTimeoutSec = screensaverTimeoutSec,
                                    onScreensaverTimeoutChanged = { viewModel.setScreensaverTimeout(it) },
                                    taskList = tasks,
                                    timerSecondsLeft = timerSecondsLeft,
                                    isTimerRunning = isTimerRunning,
                                    isBreakMode = isBreakMode,
                                    fontStyle = fontStyle,
                                    customBgColorHex = customBgColorHex,
                                    customPanelColorHex = customPanelColorHex,
                                    uploadedGifUri = gifUri,
                                    onGifSelected = { viewModel.setGifUri(it) },
                                    birthYear = birthYear,
                                    birthMonth = birthMonth,
                                    birthDay = birthDay,
                                    onBirthDateChanged = { y, m, d -> viewModel.setBirthDate(y, m, d) },
                                    onSimulateAgentAction = {
                                        viewModel.addTask("Hermes Agent Quest", "Agent", 3)
                                    }
                                )
                            }

                            // --- PAGE (0, -1): Theme Customizer (RGB page) ---
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .offset {
                                        IntOffset(
                                            x = ((0f - animXOffsetX) * containerWidthPx).toInt(),
                                            y = ((-1f - animYOffsetY) * containerHeightPx).toInt()
                                        )
                                    }
                            ) {
                                ThemeChangerScreen(
                                    themeAccent = themeColorAccent,
                                    isDark = isDark,
                                    fontStyle = fontStyle,
                                    customBgColorHex = customBgColorHex,
                                    customPanelColorHex = customPanelColorHex,
                                    onAccentChanged = { viewModel.setThemeAccent(it) },
                                    onBgColorChanged = { viewModel.setCustomBgColor(it) },
                                    onPanelColorChanged = { viewModel.setCustomPanelColor(it) },
                                    onFontStyleChanged = { viewModel.setFontStyle(it) },
                                    isChiptuneEnabled = isChiptuneEnabled,
                                    onChiptuneToggled = { viewModel.setChiptuneEnabled(it) }
                                )
                            }

                            // --- PAGE (0, 0): minimalist Central clock hub ---
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .offset {
                                        IntOffset(
                                            x = ((0f - animXOffsetX) * containerWidthPx).toInt(),
                                            y = ((0f - animYOffsetY) * containerHeightPx).toInt()
                                        )
                                    }
                            ) {
                                ClockScreen(
                                    themeAccent = themeColorAccent,
                                    isDark = isDark,
                                    fontStyle = fontStyle,
                                    customPanelColorHex = customPanelColorHex,
                                    xpPoints = xpPoints,
                                    lastActivityTime = lastActivityTime,
                                    uploadedGifUri = gifUri,
                                    birthYear = birthYear,
                                    birthMonth = birthMonth,
                                    birthDay = birthDay
                                )
                            }
                        }

                        // 3. Fallback Back-to-Center float button if user is not on center (0,0)
                        if (currentX != 0 || currentY != 0) {
                            Box(
                                modifier = Modifier
                                    .padding(14.dp)
                                    .align(Alignment.BottomEnd)
                            ) {
                                Button(
                                    onClick = {
                                        RetroSoundPlayer.playUiClick()
                                        currentX = 0
                                        currentY = 0
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.5.dp, themeColorAccent),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Black.copy(alpha = 0.85f),
                                        contentColor = themeColorAccent
                                    ),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Home,
                                            contentDescription = "Hub",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            "CENTER HUB",
                                            fontSize = 8.sp,
                                            fontFamily = chosenFontFamily,
                                            fontWeight = FontWeight.Bold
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

    private fun checkAndRequestNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val status = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            if (status != PackageManager.PERMISSION_GRANTED) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
