package com.easymate.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.easymate.ui.theme.GlassBorder
import com.easymate.ui.theme.GlassBorderHighlight
import com.easymate.ui.theme.GlassSurface

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    backgroundColor: Color = GlassSurface,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.Transparent, // Make Surface transparent to show background
    ) {
        Box(
            modifier = Modifier
                .background(backgroundColor)
                .border(
                    width = 0.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(GlassBorderHighlight, GlassBorder, GlassBorderHighlight)
                    ),
                    shape = shape
                ),
            content = content
        )
    }
}
