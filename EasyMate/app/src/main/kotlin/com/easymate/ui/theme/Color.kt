package com.easymate.ui.theme

import androidx.compose.ui.graphics.Color

// ── Primary Tesla-inspired palette ──
val TeslaRed = Color(0xFFE82127)
val TeslaRedDark = Color(0xFFCC1B20)

// ── Deep vibrant backgrounds ──
val DarkBackground = Color(0xFF000000) // True black for OLED
val DarkSurface = Color(0xFF1C1C1E) // iOS system dark gray
val DarkSurfaceElevated = Color(0xFF2C2C2E)
val DarkCard = Color(0xFF2C2C2E)
val DarkCardBorder = Color(0xFF3A3A3C)

// ── Aurora / Vibrant Gradients for Glassmorphism Background ──
val AuroraPurple = Color(0xFF8A2BE2)
val AuroraBlue = Color(0xFF4169E1)
val AuroraCyan = Color(0xFF00CED1)
val AuroraPink = Color(0xFFFF1493)
val AuroraOrange = Color(0xFFFF4500)

// ── Glassmorphism Tokens ──
val GlassSurface = Color(0xFFFFFFFF).copy(alpha = 0.08f)
val GlassSurfaceDarker = Color(0xFF000000).copy(alpha = 0.2f)
val GlassBorder = Color(0xFFFFFFFF).copy(alpha = 0.15f)
val GlassBorderHighlight = Color(0xFFFFFFFF).copy(alpha = 0.3f)

// ── Accent & Status colors ──
val AccentBlue = Color(0xFF0A84FF) // iOS system blue
val AccentCyan = Color(0xFF64D2FF) // iOS system cyan
val AccentGreen = Color(0xFF32D74B) // iOS system green
val AccentYellow = Color(0xFFFFD60A) // iOS system yellow
val AccentOrange = Color(0xFFFF9F0A) // iOS system orange
val AccentPurple = Color(0xFFBF5AF2) // iOS system purple
val AccentPink = Color(0xFFFF375F) // iOS system pink

// ── Text colors ──
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFEBEBF5).copy(alpha = 0.6f) // iOS secondary label
val TextTertiary = Color(0xFFEBEBF5).copy(alpha = 0.3f) // iOS tertiary label
val TextMuted = Color(0xFF8E8E93) // iOS system gray

// ── State indicator colors ──
val StateOnline = AccentGreen
val StateDriving = AccentBlue
val StateCharging = AccentYellow
val StateAsleep = AccentPurple
val StateOffline = TextMuted
val StateUpdating = AccentOrange
val StateSuspended = TextTertiary

// ── Gradient pairs ──
val GradientBlueCyan = listOf(AccentBlue, AccentCyan)
val GradientRedOrange = listOf(TeslaRed, AccentOrange)
val GradientPurpleBlue = listOf(AccentPurple, AccentBlue)
val GradientGreenCyan = listOf(AccentGreen, AccentCyan)
val GradientGlass = listOf(GlassSurface, GlassSurfaceDarker)
