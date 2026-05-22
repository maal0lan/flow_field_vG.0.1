package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SettingsManager
import com.example.data.Task
import com.example.service.RetroSoundPlayer

@Composable
fun SettingsScreen(
    isDark: Boolean,
    onDarkChanged: (Boolean) -> Unit,
    themeAccentHex: String,
    onAccentChanged: (String) -> Unit,
    pomoFocusMins: Int,
    pomoBreakMins: Int,
    onTimerMinsChanged: (Int, Int) -> Unit,
    screensaverTimeoutSec: Int,
    onScreensaverTimeoutChanged: (Int) -> Unit,
    taskList: List<Task>,
    timerSecondsLeft: Int,
    isTimerRunning: Boolean,
    isBreakMode: Boolean,
    onSimulateAgentAction: () -> Unit,
    fontStyle: String = "Mono",
    customBgColorHex: String = "#050505",
    customPanelColorHex: String = "#111111",
    uploadedGifUri: String?,
    onGifSelected: (String?) -> Unit,
    birthYear: Int,
    birthMonth: Int,
    birthDay: Int,
    onBirthDateChanged: (Int, Int, Int) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    
    val backgroundColor = Color(android.graphics.Color.parseColor(customBgColorHex))
    val panelColor = Color(android.graphics.Color.parseColor(customPanelColorHex))
    val textColor = if (isDark) Color.White else Color.Black
    val themeAccent = Color(android.graphics.Color.parseColor(themeAccentHex))
    val containerBorderColor = themeAccent.copy(alpha = 0.6f)
    val chosenFontFamily = getFontFamilyForStyle(fontStyle)

    val scrollState = rememberScrollState()

    // Activity launcher for choosing animated GIFs
    val gifPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val uriStr = uri.toString()
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                // permission persists in open document; ignore if unavailable
            }
            onGifSelected(uriStr)
            RetroSoundPlayer.playTaskComplete()
            Toast.makeText(context, "GIF SYSTEM FEED CONNECTED!", Toast.LENGTH_SHORT).show()
        }
    }

    // JSON Diagnostic helper
    val tasksJson = taskList.joinToString(",", prefix = "[", postfix = "]") {
        """{"id":${it.id},"title":"${it.title.replace("\"", "\\\"")}","isCompleted":${it.isCompleted}}"""
    }
    val systemStateJson = """{
  "api": "active",
  "timerState": "${if (isBreakMode) "Break" else "Focus"}",
  "secondsRemaining": $timerSecondsLeft,
  "loadedGif": "${uploadedGifUri ?: "None"}",
  "birthTimestamp": "$birthYear-$birthMonth-$birthDay"
}"""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // HEADER TITLE
        Text(
            text = "SYSTEM CONFIG // DESIGNER TERMINAL",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = chosenFontFamily,
            color = themeAccent,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
        )

        // --- SECTION 1: SYSTEM CONTROLS ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, containerBorderColor), RoundedCornerShape(0.dp))
                .background(panelColor)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = ">> SYS CORE GRAPHICS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = chosenFontFamily,
                color = Color.Yellow
            )

            // Dark Mode toggle block
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "LIGHTING SPACE:",
                    fontSize = 10.sp,
                    fontFamily = chosenFontFamily,
                    color = textColor
                )
                Button(
                    onClick = {
                        RetroSoundPlayer.playUiClick()
                        onDarkChanged(!isDark)
                    },
                    shape = RoundedCornerShape(0.dp),
                    border = BorderStroke(1.5.dp, themeAccent),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) Color.Black else Color.White,
                        contentColor = if (isDark) Color.White else Color.Black
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isDark) "VOID DARK" else "LIGHT VECTOR",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily
                    )
                }
            }

            // High Contrast Preset Selectors
            Text(
                text = "NEON TERMINAL COORDINALS:",
                fontSize = 9.sp,
                fontFamily = chosenFontFamily,
                color = textColor.copy(alpha = 0.6f)
            )

            val presets = listOf(
                Pair(SettingsManager.ACCENT_NEON_BLUE, "CYAN"),
                Pair(SettingsManager.ACCENT_NEON_YELLOW, "AMBER"),
                Pair(SettingsManager.ACCENT_HOT_PINK, "PINK"),
                Pair(SettingsManager.ACCENT_CYBER_GREEN, "MATRIX")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                presets.forEach { preset ->
                    val colorHex = preset.first
                    val name = preset.second
                    val isSelected = themeAccentHex.equals(colorHex, ignoreCase = true)
                    val presetColor = Color(android.graphics.Color.parseColor(colorHex))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                BorderStroke(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) presetColor else textColor.copy(alpha = 0.3f)
                                ),
                                RoundedCornerShape(0.dp)
                            )
                            .background(
                                if (isSelected) presetColor.copy(alpha = 0.15f) else Color.Transparent
                            )
                            .clickable {
                                RetroSoundPlayer.playUiClick()
                                onAccentChanged(colorHex)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = name,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = chosenFontFamily,
                            color = if (isSelected) presetColor else textColor.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // --- SECTION 2: GIF UPLOADER FEED FRAME ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, containerBorderColor), RoundedCornerShape(0.dp))
                .background(panelColor)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = ">> COMPANION VISUAL FEED",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = chosenFontFamily,
                color = Color.Yellow
            )

            Text(
                text = "Upload an external GIF feed to display inside the terminal's sub-panel monitor dynamically:",
                fontSize = 9.sp,
                fontFamily = chosenFontFamily,
                color = textColor.copy(alpha = 0.7f),
                lineHeight = 12.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Upload trigger button
                Button(
                    onClick = {
                        RetroSoundPlayer.playUiClick()
                        gifPickerLauncher.launch("image/*")
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(0.dp),
                    border = BorderStroke(1.5.dp, themeAccent),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themeAccent.copy(alpha = 0.1f),
                        contentColor = themeAccent
                    )
                ) {
                    Text(
                        text = "UPLOAD GIF FILE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily
                    )
                }

                if (!uploadedGifUri.isNullOrEmpty()) {
                    // Clear GIF button
                    Button(
                        onClick = {
                            RetroSoundPlayer.playUiClick()
                            onGifSelected(null)
                            Toast.makeText(context, "GIF CLEARED", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(0.8f),
                        shape = RoundedCornerShape(0.dp),
                        border = BorderStroke(1.5.dp, Color.Red),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Red.copy(alpha = 0.1f),
                            contentColor = Color.Red
                        )
                    ) {
                        Text(
                            text = "RESET DEFAULT",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = chosenFontFamily
                        )
                    }
                }
            }

            if (!uploadedGifUri.isNullOrEmpty()) {
                Text(
                    text = "CONNECTED_STREAM: ${uploadedGifUri.takeLast(45)}",
                    fontSize = 7.sp,
                    fontFamily = FontFamily.Monospace,
                    color = themeAccent.copy(alpha = 0.6f),
                    modifier = Modifier.background(Color.Black.copy(alpha = 0.3f)).padding(4.dp)
                )
            }
        }

        // --- SECTION 3: BIRTH BIRTHDAY CALIBRATOR (AGE MS CALCULATOR INPUT) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, containerBorderColor), RoundedCornerShape(0.dp))
                .background(panelColor)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = ">> CHRONO BIOLOGICAL COORDINATES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = chosenFontFamily,
                color = Color.Yellow
            )

            Text(
                text = "Calibrate biological epoch coordinates below to display life clock metrics accurate to the millisecond:",
                fontSize = 9.sp,
                fontFamily = chosenFontFamily,
                color = textColor.copy(alpha = 0.7f),
                lineHeight = 12.sp
            )

            // Birth Year adjustment
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("BIRTH YEAR:", fontSize = 9.sp, fontFamily = chosenFontFamily, color = textColor)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(BorderStroke(1.5.dp, textColor), RoundedCornerShape(0.dp))
                            .clickable {
                                RetroSoundPlayer.playUiClick()
                                if (birthYear > 1920) onBirthDateChanged(birthYear - 1, birthMonth, birthDay)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("-", color = textColor, fontFamily = chosenFontFamily, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "$birthYear",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily,
                        color = textColor,
                        modifier = Modifier.width(36.dp),
                        textAlign = TextAlign.Center
                    )
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(BorderStroke(1.5.dp, textColor), RoundedCornerShape(0.dp))
                            .clickable {
                                RetroSoundPlayer.playUiClick()
                                if (birthYear < 2026) onBirthDateChanged(birthYear + 1, birthMonth, birthDay)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", color = textColor, fontFamily = chosenFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Birth Month adjustment
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("BIRTH MONTH:", fontSize = 9.sp, fontFamily = chosenFontFamily, color = textColor)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(BorderStroke(1.5.dp, textColor), RoundedCornerShape(0.dp))
                            .clickable {
                                RetroSoundPlayer.playUiClick()
                                if (birthMonth > 1) onBirthDateChanged(birthYear, birthMonth - 1, birthDay)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("-", color = textColor, fontFamily = chosenFontFamily, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "$birthMonth",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily,
                        color = textColor,
                        modifier = Modifier.width(36.dp),
                        textAlign = TextAlign.Center
                    )
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(BorderStroke(1.5.dp, textColor), RoundedCornerShape(0.dp))
                            .clickable {
                                RetroSoundPlayer.playUiClick()
                                if (birthMonth < 12) onBirthDateChanged(birthYear, birthMonth + 1, birthDay)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", color = textColor, fontFamily = chosenFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Birth Day adjustment
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("BIRTH DAY:", fontSize = 9.sp, fontFamily = chosenFontFamily, color = textColor)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(BorderStroke(1.5.dp, textColor), RoundedCornerShape(0.dp))
                            .clickable {
                                RetroSoundPlayer.playUiClick()
                                if (birthDay > 1) onBirthDateChanged(birthYear, birthMonth, birthDay - 1)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("-", color = textColor, fontFamily = chosenFontFamily, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "$birthDay",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily,
                        color = textColor,
                        modifier = Modifier.width(36.dp),
                        textAlign = TextAlign.Center
                    )
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(BorderStroke(1.5.dp, textColor), RoundedCornerShape(0.dp))
                            .clickable {
                                RetroSoundPlayer.playUiClick()
                                if (birthDay < 31) onBirthDateChanged(birthYear, birthMonth, birthDay + 1)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", color = textColor, fontFamily = chosenFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- SECTION 4: POMODORO & SCREENSAVER DENSITY ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, containerBorderColor), RoundedCornerShape(0.dp))
                .background(panelColor)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = ">> TIMER CYCLE RATIOS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = chosenFontFamily,
                color = Color.Yellow
            )

            // Focus Config
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("FOCUS RATIO:", fontSize = 9.sp, fontFamily = chosenFontFamily, color = textColor)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(BorderStroke(1.5.dp, textColor), RoundedCornerShape(0.dp))
                            .clickable {
                                RetroSoundPlayer.playUiClick()
                                if (pomoFocusMins > 1) onTimerMinsChanged(pomoFocusMins - 1, pomoBreakMins)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("-", color = textColor, fontFamily = chosenFontFamily, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "$pomoFocusMins M",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily,
                        color = textColor,
                        modifier = Modifier.width(36.dp),
                        textAlign = TextAlign.Center
                    )
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(BorderStroke(1.5.dp, textColor), RoundedCornerShape(0.dp))
                            .clickable {
                                RetroSoundPlayer.playUiClick()
                                if (pomoFocusMins < 120) onTimerMinsChanged(pomoFocusMins + 1, pomoBreakMins)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", color = textColor, fontFamily = chosenFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Break Config
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("BREAK RATIO:", fontSize = 9.sp, fontFamily = chosenFontFamily, color = textColor)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(BorderStroke(1.5.dp, textColor), RoundedCornerShape(0.dp))
                            .clickable {
                                RetroSoundPlayer.playUiClick()
                                if (pomoBreakMins > 1) onTimerMinsChanged(pomoFocusMins, pomoBreakMins - 1)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("-", color = textColor, fontFamily = chosenFontFamily, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "$pomoBreakMins M",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily,
                        color = textColor,
                        modifier = Modifier.width(36.dp),
                        textAlign = TextAlign.Center
                    )
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(BorderStroke(1.5.dp, textColor), RoundedCornerShape(0.dp))
                            .clickable {
                                RetroSoundPlayer.playUiClick()
                                if (pomoBreakMins < 60) onTimerMinsChanged(pomoFocusMins, pomoBreakMins + 1)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", color = textColor, fontFamily = chosenFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- MANDATORY SAVE & RELOAD UI BUTTON (ACTIVITY RECONSTRUCTION) ---
        Button(
            onClick = {
                RetroSoundPlayer.playTaskComplete()
                // Force cold activity reconstruction to refresh composition, SharedPreferences & engine states cleanly
                (context as? Activity)?.recreate()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = themeAccent,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(0.dp),
            border = BorderStroke(2.dp, Color.Black),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "SAVE & RELOAD SYSTEM",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = chosenFontFamily,
                letterSpacing = 1.sp
            )
        }

        // --- CODES DECK (RAW TERMINAL API INFO) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, containerBorderColor), RoundedCornerShape(0.dp))
                .background(panelColor)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = ">> COM DIAGNOSTICS PAYLOAD",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = chosenFontFamily,
                color = textColor
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(Color(0xFF0C0C0C))
                    .border(BorderStroke(1.dp, Color.DarkGray))
                    .padding(8.dp)
            ) {
                Text(
                    text = systemStateJson,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    color = themeAccent
                )
            }

            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(systemStateJson))
                    Toast.makeText(context, "State payload copied!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(0.dp),
                border = BorderStroke(1.5.dp, themeAccent),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = textColor
                )
            ) {
                Text(
                    text = "COPY SYSTEM PAYLOAD",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = chosenFontFamily
                )
            }
        }
    }
}
