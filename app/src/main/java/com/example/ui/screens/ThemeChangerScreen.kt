package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.googlefonts.Font
import com.example.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.RetroSoundPlayer

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

@Composable
fun ThemeChangerScreen(
    themeAccent: Color,
    isDark: Boolean,
    fontStyle: String,
    customBgColorHex: String,
    customPanelColorHex: String,
    onAccentChanged: (String) -> Unit,
    onBgColorChanged: (String) -> Unit,
    onPanelColorChanged: (String) -> Unit,
    onFontStyleChanged: (String) -> Unit,
    isChiptuneEnabled: Boolean,
    onChiptuneToggled: (Boolean) -> Unit
) {
    val scrollState = rememberScrollState()
    val textColor = if (isDark) Color.White else Color.Black
    val resolvedBgColor = Color(android.graphics.Color.parseColor(customBgColorHex))
    val resolvedPanelColor = Color(android.graphics.Color.parseColor(customPanelColorHex))
    val containerBorderColor = themeAccent.copy(alpha = 0.6f)

    // RGB Slider calculations for Accent Color
    var parsedAccentColor by remember(themeAccent) { mutableStateOf(themeAccent) }
    var redAccent by remember(themeAccent) { mutableStateOf((parsedAccentColor.red * 255).toInt()) }
    var greenAccent by remember(themeAccent) { mutableStateOf((parsedAccentColor.green * 255).toInt()) }
    var blueAccent by remember(themeAccent) { mutableStateOf((parsedAccentColor.blue * 255).toInt()) }

    // RGB Slider calculations for Background Color
    var redBg by remember(customBgColorHex) { 
        val c = android.graphics.Color.parseColor(customBgColorHex)
        mutableStateOf(android.graphics.Color.red(c))
    }
    var greenBg by remember(customBgColorHex) { 
        val c = android.graphics.Color.parseColor(customBgColorHex)
        mutableStateOf(android.graphics.Color.green(c))
    }
    var blueBg by remember(customBgColorHex) { 
        val c = android.graphics.Color.parseColor(customBgColorHex)
        mutableStateOf(android.graphics.Color.blue(c))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(resolvedBgColor)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // HEADER TITLE
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, containerBorderColor), RoundedCornerShape(8.dp))
                .background(resolvedPanelColor)
                .padding(14.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "THEME & CORES DESIGNER",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = themeAccent,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "CALIBRATE SOUNDS, COLOURS AND TYPOGRAPHY",
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    color = textColor.copy(alpha = 0.6f)
                )
            }
        }

        // --- 1. FONTS SELECTOR ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, containerBorderColor), RoundedCornerShape(8.dp))
                .background(resolvedPanelColor)
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = ">> CHOOSE DISPLAY FONT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFFFF00)
                )

                val fontOptions = listOf(
                    "PixelGrid" to "AUTHENTIC PIXEL GRID",
                    "Mono" to "RETRO COMPUTER MONO",
                    "SansSerif" to "SWIFT MODERN SAN-SERIF",
                    "Serif" to "CYBERPUNK LITERARY SERIF",
                    "Cursive" to "GLITCHY REBEL CURSIVE"
                )

                fontOptions.forEach { (style, label) ->
                    val isSelected = fontStyle == style
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) themeAccent else Color.Gray.copy(alpha = 0.3f)),
                                RoundedCornerShape(6.dp)
                            )
                            .background(if (isSelected) themeAccent.copy(alpha = 0.12f) else Color.Transparent)
                            .clickable {
                                RetroSoundPlayer.playUiClick()
                                onFontStyleChanged(style)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = getFontFamilyForStyle(style),
                            color = if (isSelected) themeAccent else textColor
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Active",
                                tint = themeAccent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- 2. THEME CHIPTUNE MUSIC CONTROLS ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, containerBorderColor), RoundedCornerShape(8.dp))
                .background(resolvedPanelColor)
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = ">> SOUND CORES CONSOLE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFFFF00)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, Color.Gray.copy(alpha = 0.3f)), RoundedCornerShape(6.dp))
                        .clickable {
                            val nextState = !isChiptuneEnabled
                            RetroSoundPlayer.playUiClick()
                            onChiptuneToggled(nextState)
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "CHIPTUNE BACKING BEATS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = textColor
                        )
                        Text(
                            text = "Synthesizer plays live square waves in background",
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = textColor.copy(alpha = 0.5f)
                        )
                    }
                    Switch(
                        checked = isChiptuneEnabled,
                        onCheckedChange = {
                            RetroSoundPlayer.playUiClick()
                            onChiptuneToggled(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = themeAccent,
                            checkedTrackColor = themeAccent.copy(alpha = 0.4f)
                        )
                    )
                }
            }
        }

        // --- 3. ACCENT RGB MIXER (THEME WHEEL SLIDERS) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, containerBorderColor), RoundedCornerShape(8.dp))
                .background(resolvedPanelColor)
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = ">> ACCENT CORES TUNE-UP (RGB)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFFFF00)
                )

                // Color Preview Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(Color(redAccent, greenAccent, blueAccent), RoundedCornerShape(4.dp))
                        .border(BorderStroke(1.dp, Color.Black), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "RGB_PREVIEW: #%02X%02X%02X".format(redAccent, greenAccent, blueAccent),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if ((redAccent + greenAccent + blueAccent) > 380) Color.Black else Color.White
                    )
                }

                // RED SLIDER
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("R", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Red, modifier = Modifier.width(14.dp))
                    Slider(
                        value = redAccent.toFloat(),
                        onValueChange = { 
                            redAccent = it.toInt()
                            val hex = "#%02X%02X%02X".format(redAccent, greenAccent, blueAccent)
                            onAccentChanged(hex)
                        },
                        valueRange = 0f..255f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = Color.Red, activeTrackColor = Color.Red.copy(alpha = 0.5f))
                    )
                    Text("$redAccent", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = textColor, modifier = Modifier.width(24.dp))
                }

                // GREEN SLIDER
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("G", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Green, modifier = Modifier.width(14.dp))
                    Slider(
                        value = greenAccent.toFloat(),
                        onValueChange = { 
                            greenAccent = it.toInt()
                            val hex = "#%02X%02X%02X".format(redAccent, greenAccent, blueAccent)
                            onAccentChanged(hex)
                        },
                        valueRange = 0f..255f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = Color.Green, activeTrackColor = Color.Green.copy(alpha = 0.5f))
                    )
                    Text("$greenAccent", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = textColor, modifier = Modifier.width(24.dp))
                }

                // BLUE SLIDER
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("B", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Cyan, modifier = Modifier.width(14.dp))
                    Slider(
                        value = blueAccent.toFloat(),
                        onValueChange = { 
                            blueAccent = it.toInt()
                            val hex = "#%02X%02X%02X".format(redAccent, greenAccent, blueAccent)
                            onAccentChanged(hex)
                        },
                        valueRange = 0f..255f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = Color.Cyan, activeTrackColor = Color.Cyan.copy(alpha = 0.5f))
                    )
                    Text("$blueAccent", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = textColor, modifier = Modifier.width(24.dp))
                }

                // RGB Accent Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf(
                        Triple("#00F0FF", "CYAN", Color(0xFF00F0FF)),
                        Triple("#FFFF00", "GOLD", Color(0xFFFFFF00)),
                        Triple("#FF00FF", "PINK", Color(0xFFFF00FF)),
                        Triple("#39FF14", "GREEN", Color(0xFF39FF14))
                    )
                    presets.forEach { (hex, nm, col) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .background(col.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .border(BorderStroke(1.dp, col), RoundedCornerShape(4.dp))
                                .clickable {
                                    RetroSoundPlayer.playUiClick()
                                    onAccentChanged(hex)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(nm, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = col)
                        }
                    }
                }
            }
        }

        // --- 4. BACKING CONTAINER RGB MIXER ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, containerBorderColor), RoundedCornerShape(8.dp))
                .background(resolvedPanelColor)
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = ">> SCREEN BACKDROP (RGB)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFFFFF00)
                )

                // Background Preview Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(Color(redBg, greenBg, blueBg), RoundedCornerShape(4.dp))
                        .border(BorderStroke(1.dp, Color.Black), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "BACKDROP: #%02X%02X%02X".format(redBg, greenBg, blueBg),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if ((redBg + greenBg + blueBg) > 380) Color.Black else Color.White
                    )
                }

                // RED Bg SLIDER
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("R_BG", fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Red, modifier = Modifier.width(28.dp))
                    Slider(
                        value = redBg.toFloat(),
                        onValueChange = { 
                            redBg = it.toInt()
                            val hex = "#%02X%02X%02X".format(redBg, greenBg, blueBg)
                            onBgColorChanged(hex)
                        },
                        valueRange = 0f..255f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = Color.Red, activeTrackColor = Color.Red.copy(alpha = 0.5f))
                    )
                    Text("$redBg", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = textColor, modifier = Modifier.width(24.dp))
                }

                // GREEN Bg SLIDER
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("G_BG", fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Green, modifier = Modifier.width(28.dp))
                    Slider(
                        value = greenBg.toFloat(),
                        onValueChange = { 
                            greenBg = it.toInt()
                            val hex = "#%02X%02X%02X".format(redBg, greenBg, blueBg)
                            onBgColorChanged(hex)
                        },
                        valueRange = 0f..255f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = Color.Green, activeTrackColor = Color.Green.copy(alpha = 0.5f))
                    )
                    Text("$greenBg", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = textColor, modifier = Modifier.width(24.dp))
                }

                // BLUE Bg SLIDER
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("B_BG", fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Cyan, modifier = Modifier.width(28.dp))
                    Slider(
                        value = blueBg.toFloat(),
                        onValueChange = { 
                            blueBg = it.toInt()
                            val hex = "#%02X%02X%02X".format(redBg, greenBg, blueBg)
                            onBgColorChanged(hex)
                        },
                        valueRange = 0f..255f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = Color.Cyan, activeTrackColor = Color.Cyan.copy(alpha = 0.5f))
                    )
                    Text("$blueBg", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = textColor, modifier = Modifier.width(24.dp))
                }

                // Quick backdrop overrides
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presetsBg = listOf(
                        "#050505" to "VOID BLACK",
                        "#150515" to "NEON PLUM",
                        "#051015" to "OCEAN ABYSS",
                        "#1A1A1A" to "CHARCOAL"
                    )
                    presetsBg.forEach { (hex, nm) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .background(resolvedPanelColor, RoundedCornerShape(4.dp))
                                .border(BorderStroke(1.dp, Color.Gray.copy(alpha = 0.3f)), RoundedCornerShape(4.dp))
                                .clickable {
                                    RetroSoundPlayer.playUiClick()
                                    onBgColorChanged(hex)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(nm, fontSize = 7.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = textColor.copy(alpha = 0.8f))
                        }
                    }
                }
            }
        }

        // RESET COMPONENT BUTTON
        Button(
            onClick = {
                RetroSoundPlayer.playUiClick()
                onAccentChanged("#00F0FF")
                onBgColorChanged("#050505")
                onFontStyleChanged("PixelGrid")
                onPanelColorChanged("#111111")
            },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.15f)),
            border = BorderStroke(2.dp, Color.Red),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset Theme", tint = Color.Red, modifier = Modifier.size(16.dp))
                Text("RESTORE DEFAULT DESIGN MATRIX", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Red)
            }
        }
    }
}

// Global Resolver mapping styling names to font families
fun getFontFamilyForStyle(style: String): FontFamily {
    val vt323 = GoogleFont("VT323")
    val pressStart = GoogleFont("Press Start 2P")
    val shareTech = GoogleFont("Share Tech Mono")
    val rubikMono = GoogleFont("Rubik Mono One")

    return when (style) {
        "PixelGrid" -> {
            try {
                FontFamily(Font(googleFont = vt323, fontProvider = provider))
            } catch (e: Exception) {
                FontFamily.Monospace
            }
        }
        "Mono" -> {
            try {
                FontFamily(Font(googleFont = shareTech, fontProvider = provider))
            } catch (e: Exception) {
                FontFamily.Monospace
            }
        }
        "SansSerif" -> {
            try {
                FontFamily(Font(googleFont = pressStart, fontProvider = provider))
            } catch (e: Exception) {
                FontFamily.SansSerif
            }
        }
        "Serif" -> {
            try {
                FontFamily(Font(googleFont = rubikMono, fontProvider = provider))
            } catch (e: Exception) {
                FontFamily.Serif
            }
        }
        "Cursive" -> {
            try {
                FontFamily(Font(googleFont = GoogleFont("VT323"), fontProvider = provider))
            } catch (e: Exception) {
                FontFamily.Cursive
            }
        }
        else -> FontFamily.Monospace
    }
}
