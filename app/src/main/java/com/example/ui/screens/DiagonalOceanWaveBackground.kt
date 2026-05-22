package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import kotlinx.coroutines.delay

@Composable
fun DiagonalOceanWaveBackground(
    themeAccent: Color,
    isDark: Boolean,
    customBgColorHex: String
) {
    // Current scrolling phase step
    var waveStep by remember { mutableStateOf(0) }

    // Retro low-fps step updates (approx 8 updates a second, creating a beautifully glitchy flow)
    LaunchedEffect(Unit) {
        while (true) {
            waveStep = (waveStep + 1) % 40
            delay(120) // Quantized timing steps
        }
    }

    val resolvedBgColor = try {
        Color(android.graphics.Color.parseColor(customBgColorHex))
    } catch (e: Exception) {
        if (isDark) Color(0xFF050505) else Color.White
    }

    val baseAlphaOne = if (isDark) 0.12f else 0.06f
    val baseAlphaTwo = if (isDark) 0.06f else 0.03f

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Simple pixel-chunky stair paths
        val numWaves = 4
        val stepSize = 36f // chunky pixel blocks
        val stepOffset = waveStep * 6f // move chunk size per frame

        for (w in 0 until numWaves) {
            val path = Path()
            val startY = ((w * (height / numWaves)) + stepOffset) % height

            var currentX = 0f
            var currentY = startY

            path.moveTo(currentX, currentY)

            // Step stair-stepping path across screen horizontally
            while (currentX < width) {
                currentX += stepSize
                // Stair-stepped diagonal increments
                currentY = (currentY + stepSize) % height
                path.lineTo(currentX, currentY)

                currentX += stepSize
                path.lineTo(currentX, currentY)
            }

            path.lineTo(width, height)
            path.lineTo(0f, height)
            path.close()

            val waveColor = themeAccent.copy(alpha = if (w % 2 == 0) baseAlphaOne else baseAlphaTwo)
            drawPath(path, waveColor)
        }
    }
}
