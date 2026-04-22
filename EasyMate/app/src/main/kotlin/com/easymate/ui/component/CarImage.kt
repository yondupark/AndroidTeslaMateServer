package com.easymate.ui.component

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.easymate.domain.TeslaImageProvider
import com.easymate.ui.theme.*
import android.util.Log

/**
 * A premium car image component with reflection/shadow effects.
 */
@Composable
fun CarImage(
    model: String?,
    exteriorColor: String?,
    wheelType: String?,
    modifier: Modifier = Modifier
) {
    val imageUrl = remember(model, exteriorColor, wheelType) {
        TeslaImageProvider.getImageUrl(model, exteriorColor, wheelType)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp),
        contentAlignment = Alignment.Center
    ) {
        // ── Reflection / Shadow (Premium Look) ──
        Box(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(40.dp)
                .align(Alignment.BottomCenter)
                .offset(y = (-20).dp)
                .blur(30.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    )
                )
        )

        // ── The Car Image ──
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = "Tesla Car",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 20.dp),
            onLoading = { /* Show shimmer if needed */ },
            onError = { Log.e("CarImage", "Failed to load car image: ${it.result.throwable}") }
        )
        
        // ── Glassmorphism Surface under the car ──
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(4.dp)
                .align(Alignment.BottomCenter)
                .offset(y = (-40).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            AccentCyan.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

