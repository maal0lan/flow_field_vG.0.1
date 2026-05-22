package com.example.ui.screens

import android.text.format.DateFormat
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.*

@Composable
fun TimerScreen(
    timerSecondsLeft: Int,
    timerTotalSeconds: Int,
    isTimerRunning: Boolean,
    isBreakMode: Boolean,
    xpPoints: Int,
    themeAccent: Color,
    isDark: Boolean,
    fontStyle: String = "PixelGrid",
    customBgColorHex: String = "#050505",
    customPanelColorHex: String = "#111111",
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onTriggerScreensaver: () -> Unit
) {
    val backgroundColor = Color(android.graphics.Color.parseColor(customBgColorHex))
    val panelColor = Color(android.graphics.Color.parseColor(customPanelColorHex))
    val textColor = if (isDark) Color.White else Color.Black
    val containerBorderColor = themeAccent.copy(alpha = 0.6f)
    val chosenFontFamily = getFontFamilyForStyle(fontStyle)
    
    // Live Clock State (HH:mm:ss)
    var currentTimeString by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            val cal = Calendar.getInstance()
            currentTimeString = String.format(
                "%02d:%02d:%02d",
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                cal.get(Calendar.SECOND)
            )
            delay(500)
        }
    }

    // Glow Effect for the background clock heading
    val neonClockStyle = TextStyle(
        fontFamily = chosenFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        color = themeAccent,
        shadow = Shadow(
            color = themeAccent.copy(alpha = 0.8f),
            offset = Offset(0f, 0f),
            blurRadius = 15f
        )
    )

    // Layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // --- 1. ALWAYS VISIBLE LIVE DIGITAL PIXEL CLOCK ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, containerBorderColor), RoundedCornerShape(0.dp))
                .background(panelColor)
                .padding(12.dp)
                .testTag("live_clock_box"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SYSTEM CLOCK",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textColor.copy(alpha = 0.6f),
                fontFamily = chosenFontFamily,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (fontStyle == "PixelGrid") {
                EightBitPixelText(
                    text = currentTimeString,
                    pixelColor = themeAccent,
                    pixelSize = 3.dp,
                    modifier = Modifier.testTag("live_clock_value")
                )
            } else {
                Text(
                    text = currentTimeString,
                    style = neonClockStyle,
                    letterSpacing = 2.sp,
                    modifier = Modifier.testTag("live_clock_value")
                )
            }
        }

        // --- 2. MAIN RETRO GAME BOARD ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // XP & Character Avatar Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(2.dp, if (isDark) Color(0xFF1A1A1A) else containerBorderColor), RoundedCornerShape(0.dp))
                    .background(panelColor)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Custom drawn 8-bit character avatar box
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .border(BorderStroke(2.dp, themeAccent), RoundedCornerShape(0.dp))
                            .background(themeAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isBreakMode) "休息" else "工作", // Retro state character
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeAccent,
                            fontFamily = chosenFontFamily
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "PLAYER LEVEL 1",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            fontFamily = chosenFontFamily
                        )
                        Text(
                            text = if (isBreakMode) "STATUS: RECOVERY" else "STATUS: GRID_QUEST",
                            fontSize = 9.sp,
                            color = textColor.copy(alpha = 0.7f),
                            fontFamily = chosenFontFamily
                        )
                    }
                }

                // XP Display Glow style
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "TOTAL XP",
                        fontSize = 9.sp,
                        fontFamily = chosenFontFamily,
                        color = textColor.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "$xpPoints PXL",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily,
                        color = themeAccent,
                        style = TextStyle(
                            shadow = Shadow(
                                color = themeAccent.copy(alpha = 0.5f),
                                offset = Offset(0f, 0f),
                                blurRadius = 6f
                            )
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // POMODORO TIMER BRUTALIST 3D WIDGET
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp)
            ) {
                // Brutalist solid offset shadow box (offset by 4dp)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 4.dp, y = 4.dp)
                        .background(Color(0xFF007A82), RoundedCornerShape(0.dp))
                )
                
                // Active container widget (bg-[#0A0A0A], border-4, border-[#00F0FF])
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(panelColor)
                        .border(BorderStroke(3.dp, themeAccent), RoundedCornerShape(0.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isBreakMode) "// RECOVERY_CYCLE" else "// FOCUS_CYCLE",
                        fontSize = 10.sp,
                        color = Color(0xFFFFFF00), // Solid arcade yellow label
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Compute Minutes and Seconds Left
                    val mins = timerSecondsLeft / 60
                    val secs = timerSecondsLeft % 60
                    val timerLabelStr = String.format("%02d:%02d", mins, secs)

                    if (fontStyle == "PixelGrid") {
                        EightBitPixelText(
                            text = timerLabelStr,
                            pixelColor = Color.White,
                            pixelSize = 5.3.dp,
                            modifier = Modifier.testTag("pomodoro_countdown_text")
                        )
                    } else {
                        Text(
                            text = timerLabelStr,
                            fontSize = 54.sp,
                            lineHeight = 54.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = chosenFontFamily,
                            color = Color.White,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = themeAccent.copy(alpha = 0.8f),
                                    blurRadius = 15f
                                )
                            ),
                            modifier = Modifier.testTag("pomodoro_countdown_text")
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // --- PIXEL PROGRESS BAR ---
                    val percentFraction = if (timerTotalSeconds > 0) {
                        timerSecondsLeft.toFloat() / timerTotalSeconds.toFloat()
                    } else {
                        1f
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .background(Color(0xFF1A1A1A), RoundedCornerShape(0.dp))
                            .border(BorderStroke(2.dp, themeAccent), RoundedCornerShape(0.dp))
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction = percentFraction)
                                .background(themeAccent, RoundedCornerShape(0.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTimerRunning) "ENERGY CHARGING" else "UNIT IDLE",
                            fontSize = 8.sp,
                            fontFamily = chosenFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = themeAccent
                        )
                        Text(
                            text = "${(percentFraction * 100).toInt()}% CHRG",
                            fontSize = 8.sp,
                            fontFamily = chosenFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFFF00)
                        )
                    }
                }
            }
        }

        // --- 4. ACTION CONTROLS BUTTON BAR (8-BIT STYLE) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Play / Pause Button with offset click shadow emulation
            Button(
                onClick = onToggleTimer,
                colors = ButtonDefaults.buttonColors(
                    containerColor = themeAccent,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(0.dp),
                border = BorderStroke(2.5.dp, Color.Black),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("pomo_play_pause_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isTimerRunning) Icons.Default.Close else Icons.Default.PlayArrow,
                        contentDescription = "Trigger Toggle",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTimerRunning) "PAUSE" else "START FOCUS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily
                    )
                }
            }

            // Reset Button
            Button(
                onClick = onResetTimer,
                colors = ButtonDefaults.buttonColors(
                    containerColor = panelColor,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(0.dp),
                border = BorderStroke(2.dp, themeAccent),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("pomo_reset_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset State",
                        tint = themeAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "RESET UNIT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeAccent,
                        fontFamily = chosenFontFamily
                    )
                }
            }
        }

        // Quick Manual ScreenSaver Demo Link
        TextButton(
            onClick = onTriggerScreensaver,
            modifier = Modifier.testTag("screensaver_demo_button")
        ) {
            Text(
                text = "[ TEST SCREENSAVER MODE ]",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = themeAccent,
                fontFamily = chosenFontFamily,
                letterSpacing = 1.sp
            )
        }
    }
}
