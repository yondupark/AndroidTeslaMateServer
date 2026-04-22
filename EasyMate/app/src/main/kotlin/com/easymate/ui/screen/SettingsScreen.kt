package com.easymate.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.easymate.ui.theme.*

@Composable
fun SettingsScreen(
    isServiceRunning: Boolean,
    unitSystem: String,
    onUnitSystemChange: (String) -> Unit,
    onLogout: () -> Unit,
    onToggleService: () -> Unit,
    appVersion: String = "1.0.0"
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "설정",
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ── Service Section ──
        SettingsGroup("모니터링") {
            SettingsToggle(
                icon = Icons.Default.PlayArrow,
                title = "백그라운드 모니터링",
                subtitle = if (isServiceRunning) "실행중" else "중지됨",
                checked = isServiceRunning,
                onCheckedChange = { onToggleService() },
                iconColor = if (isServiceRunning) AccentGreen else TextMuted
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Units Section ──
        SettingsGroup("단위") {
            var expanded by remember { mutableStateOf(false) }
            SettingsItem(
                icon = Icons.Default.Build,
                title = "단위 시스템",
                subtitle = when (unitSystem) {
                    "metric" -> "미터법 (km, °C)"
                    "imperial" -> "영국식 (mi, °F)"
                    else -> unitSystem
                },
                iconColor = AccentBlue,
                onClick = { expanded = !expanded }
            )
            if (expanded) {
                Column(modifier = Modifier.padding(start = 56.dp)) {
                    UnitOption("미터법 (km, °C, kW)", "metric", unitSystem == "metric") {
                        onUnitSystemChange("metric")
                        expanded = false
                    }
                    UnitOption("영국식 (mi, °F, kW)", "imperial", unitSystem == "imperial") {
                        onUnitSystemChange("imperial")
                        expanded = false
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Data Section ──
        SettingsGroup("데이터") {
            SettingsItem(
                icon = Icons.Default.Share,
                title = "데이터 내보내기",
                subtitle = "주행/충전 기록을 CSV로 내보냅니다",
                iconColor = AccentCyan,
                onClick = { /* TODO */ }
            )
            SettingsItem(
                icon = Icons.Default.Delete,
                title = "데이터 초기화",
                subtitle = "모든 기록을 삭제합니다",
                iconColor = TeslaRed,
                onClick = { /* TODO: Confirmation dialog */ }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Account Section ──
        SettingsGroup("계정") {
            SettingsItem(
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                title = "로그아웃",
                subtitle = "토큰을 삭제하고 로그아웃합니다",
                iconColor = TeslaRed,
                onClick = onLogout
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // ── App Info ──
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "EasyMate",
                style = MaterialTheme.typography.titleMedium,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "v$appVersion • TeslaMate for Android",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ── Settings Group ──

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = AccentBlue,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
        )
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                content()
            }
        }
    }
}

// ── Settings Item ──

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

// ── Settings Toggle ──

@Composable
private fun SettingsToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    iconColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AccentGreen,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = DarkSurfaceElevated
            )
        )
    }
}

// ── Unit Option ──

@Composable
private fun UnitOption(label: String, value: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = AccentBlue,
                unselectedColor = TextMuted
            )
        )
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
    }
}
