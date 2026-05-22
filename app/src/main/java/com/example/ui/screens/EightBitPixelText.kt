package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Maps digits to a 6x5 grid of pixels
private val PixelDigits = mapOf(
    '0' to listOf(
        "11111",
        "10001",
        "10101",
        "10101",
        "10001",
        "11111"
    ),
    '1' to listOf(
        "00100",
        "01100",
        "00100",
        "00100",
        "00100",
        "01110"
    ),
    '2' to listOf(
        "11111",
        "00001",
        "11111",
        "10000",
        "10000",
        "11111"
    ),
    '3' to listOf(
        "11111",
        "00001",
        "01111",
        "00001",
        "00001",
        "11111"
    ),
    '4' to listOf(
        "10001",
        "10001",
        "11111",
        "00001",
        "00001",
        "00001"
    ),
    '5' to listOf(
        "11111",
        "10000",
        "11111",
        "00001",
        "00001",
        "11111"
    ),
    '6' to listOf(
        "11111",
        "10000",
        "11111",
        "10001",
        "10001",
        "11111"
    ),
    '7' to listOf(
        "11111",
        "00001",
        "00010",
        "00100",
        "01000",
        "01000"
    ),
    '8' to listOf(
        "11111",
        "10001",
        "11111",
        "10001",
        "10001",
        "11111"
    ),
    '9' to listOf(
        "11111",
        "10001",
        "11111",
        "00001",
        "00001",
        "11111"
    ),
    ':' to listOf(
        "0000",
        "0110",
        "0000",
        "0110",
        "0000",
        "0000"
    ),
    ' ' to listOf(
        "00000",
        "00000",
        "00000",
        "00000",
        "00000",
        "00000"
    ),
    '-' to listOf(
        "00000",
        "00000",
        "11111",
        "00000",
        "00000",
        "00000"
    ),
    '/' to listOf(
        "00001",
        "00010",
        "00100",
        "01000",
        "10000",
        "10000"
    )
)

/**
 * EightBitPixelText: Draws numbers and time dividers using a custom grid-block canvas renderer.
 * Offers standard pixels of custom resolution size.
 */
@Composable
fun EightBitPixelText(
    text: String,
    pixelColor: Color,
    pixelSize: Dp = 2.dp,
    modifier: Modifier = Modifier
) {
    val charWidth = pixelSize * 5
    val charHeight = pixelSize * 6
    val spacing = pixelSize * 2

    Row(modifier = modifier) {
        text.forEach { char ->
            val grid = PixelDigits[char] ?: PixelDigits[' ']!!
            val cols = if (char == ':') 4 else 5
            val currentWidth = pixelSize * cols

            Canvas(
                modifier = Modifier
                    .width(currentWidth)
                    .height(charHeight)
            ) {
                val pSizePx = pixelSize.toPx()
                for (row in 0 until 6) {
                    val line = grid.getOrNull(row) ?: continue
                    for (col in 0 until cols) {
                        val bit = line.getOrNull(col) ?: '0'
                        if (bit == '1') {
                            drawRect(
                                color = pixelColor,
                                topLeft = androidx.compose.ui.geometry.Offset(
                                    col * pSizePx,
                                    row * pSizePx
                                ),
                                size = androidx.compose.ui.geometry.Size(
                                    pSizePx - 0.5f, // fine pixel outlines
                                    pSizePx - 0.5f
                                )
                            )
                        }
                    }
                }
            }
            // Spaces between digits
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(spacing))
        }
    }
}
