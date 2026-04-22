package com.easymate.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.easymate.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

// ── Display models ──

data class DriveHistoryItem(
    val id: Long,
    val startDate: Long,
    val endDate: Long?,
    val distance: Double?,
    val durationMin: Int?,
    val startKm: Double?,
    val endKm: Double?,
    val speedMax: Int?
)

data class ChargeHistoryItem(
    val id: Long,
    val startDate: Long,
    val endDate: Long?,
    val chargeEnergyAdded: Double?,
    val startBatteryLevel: Int?,
    val endBatteryLevel: Int?,
    val durationMin: Int?,
    val cost: Double?
)

@Composable
fun HistoryScreen(
    drives: List<DriveHistoryItem>,
    charges: List<ChargeHistoryItem>
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Header
        Text(
            text = "히스토리",
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )

        // Tab bar
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = DarkSurface,
            contentColor = AccentBlue,
            modifier = Modifier.padding(horizontal = 16.dp),
            indicator = {},
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Navigation, contentDescription = null,
                            modifier = Modifier.size(18.dp))
                        Text("주행")
                    }
                },
                selectedContentColor = AccentBlue,
                unselectedContentColor = TextMuted
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null,
                            modifier = Modifier.size(18.dp))
                        Text("충전")
                    }
                },
                selectedContentColor = AccentYellow,
                unselectedContentColor = TextMuted
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Content
        when (selectedTab) {
            0 -> DriveHistoryList(drives)
            1 -> ChargeHistoryList(charges)
        }
    }
}

@Composable
private fun DriveHistoryList(drives: List<DriveHistoryItem>) {
    if (drives.isEmpty()) {
        EmptyState("아직 기록된 주행이 없습니다", Icons.Default.Navigation)
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(drives, key = { it.id }) { drive ->
            DriveCard(drive)
        }
    }
}

@Composable
private fun ChargeHistoryList(charges: List<ChargeHistoryItem>) {
    if (charges.isEmpty()) {
        EmptyState("아직 기록된 충전이 없습니다", Icons.Default.Star)
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(charges, key = { it.id }) { charge ->
            ChargeCard(charge)
        }
    }
}

@Composable
private fun DriveCard(drive: DriveHistoryItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDate(drive.startDate),
                    style = MaterialTheme.typography.labelLarge,
                    color = AccentBlue
                )
                drive.durationMin?.let {
                    Text(
                        text = formatDuration(it),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatColumn(
                    label = "거리",
                    value = drive.distance?.let { "%.1f km".format(it) } ?: "--",
                    color = AccentBlue
                )
                StatColumn(
                    label = "소요시간",
                    value = drive.durationMin?.let { formatDuration(it) } ?: "--",
                    color = AccentCyan
                )
                StatColumn(
                    label = "최고속도",
                    value = drive.speedMax?.let { "$it km/h" } ?: "--",
                    color = AccentOrange
                )
            }
        }
    }
}

@Composable
private fun ChargeCard(charge: ChargeHistoryItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDate(charge.startDate),
                    style = MaterialTheme.typography.labelLarge,
                    color = AccentYellow
                )
                charge.durationMin?.let {
                    Text(
                        text = formatDuration(it),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatColumn(
                    label = "에너지",
                    value = charge.chargeEnergyAdded?.let { "%.1f kWh".format(it) } ?: "--",
                    color = AccentYellow
                )
                StatColumn(
                    label = "배터리",
                    value = if (charge.startBatteryLevel != null && charge.endBatteryLevel != null)
                        "${charge.startBatteryLevel}% → ${charge.endBatteryLevel}%"
                    else "--",
                    color = AccentGreen
                )
                StatColumn(
                    label = "비용",
                    value = charge.cost?.let { "%,.0f원".format(it) } ?: "--",
                    color = AccentCyan
                )
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextTertiary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun EmptyState(message: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = message, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
    }
}

// ── Formatting helpers ──

private val dateFormat = SimpleDateFormat("MM/dd (E) HH:mm", Locale.KOREAN)
private fun formatDate(timestamp: Long): String = dateFormat.format(Date(timestamp))

private fun formatDuration(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return if (h > 0) "${h}시간 ${m}분" else "${m}분"
}
