package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

// Represents a floating 8-bit pixel particle
data class PixelParticle(
    var x: Float,
    var y: Float,
    val speedX: Float,
    val speedY: Float,
    val size: Float,
    val isStar: Boolean
)

@Composable
fun ScreensaverScreen(
    themeAccent: Color,
    isDark: Boolean,
    onExit: () -> Unit
) {
    val backgroundColor = if (isDark) Color.Black else Color.White
    val textColor = if (isDark) Color.White else Color.Black
    val glowColor = themeAccent.copy(alpha = 0.6f)

    // Animation frame tick
    var frameTick by remember { mutableStateOf(0) }
    
    // Custom set of floating particles
    val particles = remember {
        mutableStateListOf<PixelParticle>().apply {
            repeat(30) {
                add(
                    PixelParticle(
                        x = Random.nextFloat() * 1000f,
                        y = Random.nextFloat() * 1800f,
                        speedX = (Random.nextFloat() - 0.5f) * 6f,
                        speedY = (Random.nextFloat() - 0.5f) * 6f,
                        size = Random.nextInt(10, 30).toFloat(),
                        isStar = Random.nextBoolean()
                    )
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16) // ~60 FPS
            frameTick++
            
            // Advance particle physics
            for (p in particles) {
                p.x += p.speedX
                p.y += p.speedY

                // Wrap boundaries
                if (p.x < -40f) p.x = 1200f
                if (p.x > 1200f) p.x = -40f
                if (p.y < -40f) p.y = 2000f
                if (p.y > 2000f) p.y = -40f
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onExit
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // 1. Draw Diagonal Scrolling Pixel Grid / Wave
            val strokeWidth = 6f
            val waveOffset = (frameTick * 3) % 200

            // Draw multiple parallel diagonal waves
            for (i in -4..15) {
                val yBase = i * 150f + waveOffset
                val shift = sin((frameTick * 0.03f) + i) * 30f
                
                // Draw a retro pixelated diagonal line
                // Formed by smaller connected horizontal and vertical pixel segments
                var currentX = 0f
                while (currentX < width) {
                    val currentY = yBase + (currentX * 0.8f) + shift
                    
                    // Draw square pixel segment representing line
                    drawRect(
                        color = themeAccent,
                        topLeft = Offset(currentX, currentY),
                        size = androidx.compose.ui.geometry.Size(30f, 15f),
                        alpha = if (isDark) 0.35f else 0.5f
                    )
                    
                    // Glow Layer
                    drawRect(
                        color = glowColor,
                        topLeft = Offset(currentX - 5f, currentY - 5f),
                        size = androidx.compose.ui.geometry.Size(40f, 25f),
                        alpha = if (isDark) 0.15f else 0.2f
                    )

                    currentX += 60f
                }
            }

            // 2. Draw Floating particles (crosses, boxes, starfish)
            for (p in particles) {
                val pX = if (p.x > width) p.x % width else p.x
                val pY = if (p.y > height) p.y % height else p.y

                if (p.isStar) {
                    // Draw 8-Bit Star/Cross (+)
                    // Vertical bar
                    drawRect(
                        color = themeAccent,
                        topLeft = Offset(pX + p.size / 3f, pY),
                        size = androidx.compose.ui.geometry.Size(p.size / 3f, p.size)
                    )
                    // Horizontal bar
                    drawRect(
                        color = themeAccent,
                        topLeft = Offset(pX, pY + p.size / 3f),
                        size = androidx.compose.ui.geometry.Size(p.size, p.size / 3f)
                    )
                    // Glow aura
                    drawRect(
                        color = glowColor,
                        topLeft = Offset(pX - 4f, pY - 4f),
                        size = androidx.compose.ui.geometry.Size(p.size + 8f, p.size + 8f),
                        alpha = 0.25f
                    )
                } else {
                    // Draw Core Pixel Box or diamond
                    drawRect(
                        color = themeAccent,
                        topLeft = Offset(pX, pY),
                        size = androidx.compose.ui.geometry.Size(p.size, p.size)
                    )
                    drawRect(
                        color = backgroundColor,
                        topLeft = Offset(pX + p.size/4f, pY + p.size/4f),
                        size = androidx.compose.ui.geometry.Size(p.size / 2f, p.size / 2f)
                    )
                }
            }
        }

        // Animated "CLICK ANYWHERE TO RETURN" banner
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val blinkAlpha = if ((frameTick / 25) % 2 == 0) 1f else 0.3f
            
            Text(
                text = "SYSTEM IDLE: SCREENSAVER ACTIVE",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = themeAccent,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Text(
                text = "PRESS ANYWHERE TO EXIT",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = textColor.copy(alpha = blinkAlpha),
                letterSpacing = 1.sp
            )
        }
    }
}
