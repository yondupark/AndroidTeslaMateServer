package com.easymate.ui.component

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.easymate.ui.theme.*

@Composable
fun AnimatedGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "background")
    
    // Animate positions for mesh gradient effect
    val xOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "xOffset"
    )

    val yOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "yOffset"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground) // Base OLED black
    ) {
        // Draw the animated glowing orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Orb 1: Purple
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AuroraPurple.copy(alpha = 0.5f), Color.Transparent),
                    center = Offset(width * 0.2f + (xOffset % (width * 0.5f)), height * 0.1f + (yOffset % (height * 0.3f))),
                    radius = width * 0.8f
                ),
                radius = width * 0.8f,
                center = Offset(width * 0.2f + (xOffset % (width * 0.5f)), height * 0.1f + (yOffset % (height * 0.3f)))
            )

            // Orb 2: Blue
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AuroraBlue.copy(alpha = 0.4f), Color.Transparent),
                    center = Offset(width * 0.8f - (xOffset % (width * 0.3f)), height * 0.6f - (yOffset % (height * 0.4f))),
                    radius = width * 0.7f
                ),
                radius = width * 0.7f,
                center = Offset(width * 0.8f - (xOffset % (width * 0.3f)), height * 0.6f - (yOffset % (height * 0.4f)))
            )

            // Orb 3: Cyan
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AuroraCyan.copy(alpha = 0.3f), Color.Transparent),
                    center = Offset(width * 0.5f, height * 0.9f - (xOffset % (height * 0.2f))),
                    radius = width * 0.9f
                ),
                radius = width * 0.9f,
                center = Offset(width * 0.5f, height * 0.9f - (xOffset % (height * 0.2f)))
            )
        }

        // Overlay the actual app content on top of the glowing background
        content()
    }
}
