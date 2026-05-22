package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ClockScreen(
    themeAccent: Color,
    isDark: Boolean,
    fontStyle: String,
    customPanelColorHex: String,
    xpPoints: Int,
    lastActivityTime: Long,
    uploadedGifUri: String?,
    birthYear: Int,
    birthMonth: Int,
    birthDay: Int
) {
    val panelColor = Color(android.graphics.Color.parseColor(customPanelColorHex))
    val textColor = if (isDark) Color.White else Color.Black
    val containerBorderColor = themeAccent.copy(alpha = 0.6f)
    val chosenFontFamily = getFontFamilyForStyle(fontStyle)

    // Time ticker states
    var hourStr by remember { mutableStateOf("00") }
    var minStr by remember { mutableStateOf("00") }
    var secStr by remember { mutableStateOf("00") }
    var dateString by remember { mutableStateOf("") }
    var runningSecondsTick by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        val sdfHour = SimpleDateFormat("HH", Locale.getDefault())
        val sdfMin = SimpleDateFormat("mm", Locale.getDefault())
        val sdfSec = SimpleDateFormat("ss", Locale.getDefault())
        val sdfDate = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())
        while (true) {
            val cal = Calendar.getInstance()
            hourStr = sdfHour.format(cal.time)
            minStr = sdfMin.format(cal.time)
            secStr = sdfSec.format(cal.time)
            dateString = sdfDate.format(cal.time).uppercase()
            runningSecondsTick++
            delay(250)
        }
    }

    // Interactive Swipe Instructions fade controller: active for 4s, then hide
    var directionsVisible by remember { mutableStateOf(true) }
    LaunchedEffect(lastActivityTime) {
        directionsVisible = true
        delay(4000)
        directionsVisible = false
    }

    // Live millisecond calculator
    var msLived by remember { mutableStateOf(0L) }
    var yearsLived by remember { mutableStateOf(0.0) }
    LaunchedEffect(birthYear, birthMonth, birthDay) {
        val birthTimeMs = Calendar.getInstance().apply {
            set(birthYear, birthMonth - 1, birthDay, 0, 0, 0)
        }.timeInMillis

        while (true) {
            val nowMs = System.currentTimeMillis()
            val diff = nowMs - birthTimeMs
            msLived = if (diff < 0) 0L else diff
            yearsLived = if (diff < 0) 0.0 else (diff.toDouble() / (1000.0 * 60 * 60 * 24 * 365.2425))
            delay(43) // ~24 FPS updater
        }
    }

    // Oscillating waveform angle for default retro feed graphics
    var wavePhase by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            wavePhase += 0.1f
            if (wavePhase > 360f) wavePhase = 0f
            delay(50)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // --- CENTRAL DESIGNER CANVAS ---
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.95f)
                .wrapContentHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // SYSTEM HEADER BANNER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SYS_CLOCK // ACTIVE",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = chosenFontFamily,
                    color = themeAccent,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "XP: $xpPoints XP",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = chosenFontFamily,
                    color = Color.Yellow,
                    letterSpacing = 0.5.sp
                )
            }

            // FLIP TIME DISPLAY
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                // Hour Card
                FlipSegment(value = hourStr, textStyle = 42.sp, panelColor = panelColor, themeAccent = themeAccent, chosenFontFamily = chosenFontFamily)

                // Flashing custom colon divider
                Box(
                    modifier = Modifier.width(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val pulse = remember { Animatable(1f) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            pulse.animateTo(0.2f, animationSpec = tween(500, easing = LinearEasing))
                            pulse.animateTo(1f, animationSpec = tween(500, easing = LinearEasing))
                        }
                    }
                    Text(
                        text = ":",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily,
                        color = themeAccent.copy(alpha = pulse.value)
                    )
                }

                // Minutes Card (Relative secondary corner anchor coordinates)
                Box {
                    FlipSegment(value = minStr, textStyle = 42.sp, panelColor = panelColor, themeAccent = themeAccent, chosenFontFamily = chosenFontFamily)
                    
                    // Seconds floating in the upper right corner box!
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 18.dp, y = (-16).dp)
                    ) {
                        FlipSegment(
                            value = secStr,
                            textStyle = 12.sp,
                            panelColor = Color.Black,
                            themeAccent = Color.Yellow,
                            chosenFontFamily = chosenFontFamily,
                            paddingH = 6,
                            paddingV = 4
                        )
                    }
                }
            }

            // CALENDAR CHIP
            Box(
                modifier = Modifier
                    .border(BorderStroke(1.dp, themeAccent.copy(alpha = 0.35f)), RoundedCornerShape(4.dp))
                    .background(Color.Black.copy(alpha = 0.4f))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = dateString,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = chosenFontFamily,
                    color = textColor
                )
            }

            // LIVE AGE CHRONOMETER MILLISECOND FEED
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.5.dp, containerBorderColor), RoundedCornerShape(6.dp))
                    .background(panelColor)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = ">> CHRONO AGE INTERPOLATOR",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = chosenFontFamily,
                    color = Color.Yellow,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.4f))
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // FAST MS COUNTER DISPLAY
                    Text(
                        text = "%,d".format(msLived),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily,
                        color = themeAccent,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "METRIC MILLISECONDS LIVED",
                        fontSize = 8.sp,
                        fontFamily = chosenFontFamily,
                        color = textColor.copy(alpha = 0.5f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INDEX DEC_AGE:",
                        fontSize = 8.sp,
                        fontFamily = chosenFontFamily,
                        color = textColor.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "%.9f YRS".format(yearsLived),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily,
                        color = textColor
                    )
                }
            }

            // --- GIF/OSCILLOSCOPE FEED COMPANION MODULE ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .border(BorderStroke(1.dp, containerBorderColor), RoundedCornerShape(6.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                var hasLoadError by remember(uploadedGifUri) { mutableStateOf(false) }

                if (!uploadedGifUri.isNullOrEmpty() && !hasLoadError) {
                    AsyncImage(
                        model = uploadedGifUri,
                        contentDescription = "Companion Feed",
                        modifier = Modifier.fillMaxSize(),
                        onError = { hasLoadError = true }
                    )
                } else {
                    OscilloscopeDrawing(themeAccent = themeAccent, wavePhase = wavePhase)
                }

                // Grid lines overlay for aesthetic designer oscilloscope terminal look
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pStroke = Stroke(width = 0.5f)
                    val step = size.width / 10
                    for (i in 1..9) {
                        drawLine(
                            color = themeAccent.copy(alpha = 0.15f),
                            start = androidx.compose.ui.geometry.Offset(i * step, 0f),
                            end = androidx.compose.ui.geometry.Offset(i * step, size.height),
                            strokeWidth = 0.5f
                        )
                        drawLine(
                            color = themeAccent.copy(alpha = 0.15f),
                            start = androidx.compose.ui.geometry.Offset(0f, (size.height / 6) * i),
                            end = androidx.compose.ui.geometry.Offset(size.width, (size.height / 6) * i),
                            strokeWidth = 0.5f
                        )
                    }
                }

                // Overlay label
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                ) {
                    Text(
                        text = "FEED_VISUAL: " + (if (!uploadedGifUri.isNullOrEmpty()) "GIF_COMPANION" else "RADAR_OSC"),
                        fontSize = 7.sp,
                        fontFamily = chosenFontFamily,
                        color = themeAccent.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // --- INTERACTIVE DIRECTIONS FLOATING OVERLAY ---
        AnimatedVisibility(
            visible = directionsVisible,
            enter = fadeIn(animationSpec = tween(500)),
            exit = fadeOut(animationSpec = tween(500)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // CONFIG UP
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(imageVector = Icons.Default.KeyboardArrowUp, contentDescription = "Config", tint = themeAccent.copy(alpha = 0.6f))
                    Text("SWIPE UP FOR CONFIG", fontSize = 8.sp, fontFamily = chosenFontFamily, color = themeAccent.copy(alpha = 0.6f))
                }

                // THEME DOWN
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("SWIPE DOWN FOR DESIGNER", fontSize = 8.sp, fontFamily = chosenFontFamily, color = themeAccent.copy(alpha = 0.6f))
                    Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = "Themes", tint = themeAccent.copy(alpha = 0.6f))
                }

                // FOCUS RIGHT
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SWIPE LEFT\nFOCUS", fontSize = 8.sp, fontFamily = chosenFontFamily, color = themeAccent.copy(alpha = 0.6f), textAlign = TextAlign.End)
                    Icon(imageVector = Icons.Default.KeyboardArrowRight, contentDescription = "Focus", tint = themeAccent.copy(alpha = 0.6f))
                }

                // QUESTS LEFT
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.KeyboardArrowLeft, contentDescription = "Quests", tint = themeAccent.copy(alpha = 0.6f))
                    Text("SWIPE RIGHT\nQUESTS", fontSize = 8.sp, fontFamily = chosenFontFamily, color = themeAccent.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
fun FlipSegment(
    value: String,
    textStyle: androidx.compose.ui.unit.TextUnit,
    panelColor: Color,
    themeAccent: Color,
    chosenFontFamily: FontFamily,
    paddingH: Int = 12,
    paddingV: Int = 8
) {
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            (slideInVertically { height -> -height } + fadeIn(animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium)))
                .togetherWith(slideOutVertically { height -> height } + fadeOut())
        },
        label = "FlipSegmentDigital"
    ) { animatedDigit ->
        Box(
            modifier = Modifier
                .border(BorderStroke(2.dp, themeAccent.copy(alpha = 0.8f)), javaSquareShape)
                .background(panelColor)
                .padding(horizontal = paddingH.dp, vertical = paddingV.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = animatedDigit,
                fontSize = textStyle,
                fontWeight = FontWeight.Bold,
                fontFamily = chosenFontFamily,
                color = themeAccent,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Brutalist flat pixel square buttons and shapes (Zero rounded corners for maximum retro aesthetic vibes)
val javaSquareShape = RoundedCornerShape(0.dp)

@Composable
fun OscilloscopeDrawing(themeAccent: Color, wavePhase: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val h = size.height
        val w = size.width
        val midY = h / 2
        val path = Path()
        path.moveTo(0f, midY)

        for (x in 0..w.toInt() step 5) {
            val angle = (x.toFloat() / w) * (2 * Math.PI * 2) + wavePhase
            val y = midY + (Math.sin(angle) * (midY * 0.65f)).toFloat()
            path.lineTo(x.toFloat(), y)
        }

        drawPath(
            path = path,
            color = themeAccent,
            style = Stroke(width = 2.5f)
        )
    }
}
