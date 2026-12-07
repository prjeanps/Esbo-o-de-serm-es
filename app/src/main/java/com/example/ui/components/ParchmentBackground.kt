package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun ParchmentBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()

    val bgColor1 = if (isDark) Color(0xFF1F1A15) else Color(0xFFFBF8F1)
    val bgColor2 = if (isDark) Color(0xFF16120F) else Color(0xFFF3EBDB)
    val watermarkColor = if (isDark) Color(0x0AFFFFFF) else Color(0x094A2D10)
    val borderColor = if (isDark) Color(0x15FFFFFF) else Color(0x188C6239)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(bgColor1, bgColor2, bgColor1)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle vintage outer frame border
            val inset = 12f
            drawRect(
                color = borderColor,
                topLeft = Offset(inset, inset),
                size = Size(w - (inset * 2), h - (inset * 2)),
                style = Stroke(width = 1.5f)
            )

            // Inner subtle double frame
            drawRect(
                color = borderColor.copy(alpha = 0.05f),
                topLeft = Offset(inset + 4f, inset + 4f),
                size = Size(w - ((inset + 4f) * 2), h - ((inset + 4f) * 2)),
                style = Stroke(width = 0.75f)
            )

            // Corner ornamental accents
            val cornerLen = 24f
            // Top Left
            drawLine(borderColor, Offset(inset, inset + cornerLen), Offset(inset, inset), strokeWidth = 3f)
            drawLine(borderColor, Offset(inset, inset), Offset(inset + cornerLen, inset), strokeWidth = 3f)
            // Top Right
            drawLine(borderColor, Offset(w - inset - cornerLen, inset), Offset(w - inset, inset), strokeWidth = 3f)
            drawLine(borderColor, Offset(w - inset, inset), Offset(w - inset, inset + cornerLen), strokeWidth = 3f)
            // Bottom Left
            drawLine(borderColor, Offset(inset, h - inset - cornerLen), Offset(inset, h - inset), strokeWidth = 3f)
            drawLine(borderColor, Offset(inset, h - inset), Offset(inset + cornerLen, h - inset), strokeWidth = 3f)
            // Bottom Right
            drawLine(borderColor, Offset(w - inset - cornerLen, h - inset), Offset(w - inset, h - inset), strokeWidth = 3f)
            drawLine(borderColor, Offset(w - inset, h - inset - cornerLen), Offset(w - inset, h - inset), strokeWidth = 3f)

            // Central watermark emblem (Biblical Cross & Open Scroll Seal)
            val cx = w / 2f
            val cy = h * 0.42f
            val crossSize = 140f

            // Cross Watermark
            // Vertical bar
            drawRoundRect(
                color = watermarkColor,
                topLeft = Offset(cx - 8f, cy - (crossSize * 0.6f)),
                size = Size(16f, crossSize * 1.2f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )
            // Horizontal bar
            drawRoundRect(
                color = watermarkColor,
                topLeft = Offset(cx - (crossSize * 0.45f), cy - (crossSize * 0.22f)),
                size = Size(crossSize * 0.9f, 16f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )

            // Soft radiating circle watermark
            drawCircle(
                color = watermarkColor.copy(alpha = watermarkColor.alpha * 0.7f),
                center = Offset(cx, cy),
                radius = crossSize * 0.85f,
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = watermarkColor.copy(alpha = watermarkColor.alpha * 0.4f),
                center = Offset(cx, cy),
                radius = crossSize * 1.05f,
                style = Stroke(width = 1f)
            )
        }

        content()
    }
}
