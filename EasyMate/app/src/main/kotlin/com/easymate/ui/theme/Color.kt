package com.easymate.ui.theme

import androidx.compose.ui.graphics.Color

// ── Primary Tesla-inspired palette ──
val TeslaRed = Color(0xFFE82127)
val TeslaRedDark = Color(0xFFCC1B20)

// ── Dark theme colors ──
val DarkBackground = Color(0xFF0D1117)
val DarkSurface = Color(0xFF161B22)
val DarkSurfaceElevated = Color(0xFF1C2333)
val DarkCard = Color(0xFF21262D)
val DarkCardBorder = Color(0xFF30363D)

// ── Accent & Status colors ──
val AccentBlue = Color(0xFF58A6FF)
val AccentCyan = Color(0xFF39D2C0)
val AccentGreen = Color(0xFF3FB950)
val AccentYellow = Color(0xFFD29922)
val AccentOrange = Color(0xFFF0883E)
val AccentPurple = Color(0xFFBC8CFF)

// ── Text colors ──
val TextPrimary = Color(0xFFF0F6FC)
val TextSecondary = Color(0xFF8B949E)
val TextTertiary = Color(0xFF6E7681)
val TextMuted = Color(0xFF484F58)

// ── State indicator colors ──
val StateOnline = AccentGreen
val StateDriving = AccentBlue
val StateCharging = AccentYellow
val StateAsleep = AccentPurple
val StateOffline = TextMuted
val StateUpdating = AccentOrange
val StateSuspended = TextTertiary

// ── Gradient pairs ──
val GradientBlueCyan = listOf(Color(0xFF0969DA), Color(0xFF39D2C0))
val GradientRedOrange = listOf(Color(0xFFE82127), Color(0xFFF0883E))
val GradientPurpleBlue = listOf(Color(0xFF8957E5), Color(0xFF58A6FF))
val GradientGreenCyan = listOf(Color(0xFF3FB950), Color(0xFF39D2C0))
