package com.easymate.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easymate.domain.VehicleState
import com.easymate.ui.theme.*

@Composable
fun DashboardScreen(
    vehicleState: VehicleState,
    batteryLevel: Int?,
    idealRangeKm: Double?,
    ratedRangeKm: Double?,
    odometer: Double?,
    carVersion: String?,
    latestVersion: String?,
    currentEfficiency: Double?,
    bestEfficiencyTemp: Double?,
    outsideTemp: Double? = null,
    insideTemp: Double? = null,
    speed: Int? = null,
    power: Int? = null,
    chargerPower: Int? = null,
    chargingState: String? = null,
    sentryMode: Boolean? = false,
    locked: Boolean? = true,
    vehicleName: String? = "My Tesla",
    vehicleModel: String? = "Y",
    exteriorColor: String? = "MidnightSilver",
    wheelType: String? = "Induction20"
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        // ── 1. Top Header ──
        DashboardHeader(vehicleName, vehicleModel, vehicleState)

        Spacer(modifier = Modifier.height(16.dp))

        // ── 2. Car Visualization ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            com.easymate.ui.component.CarImage(
                model = vehicleModel,
                exteriorColor = exteriorColor,
                wheelType = wheelType,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── 3. Premium Master Battery Card ──
        PremiumBatteryCard(batteryLevel, idealRangeKm, ratedRangeKm, vehicleState)

        Spacer(modifier = Modifier.height(20.dp))

        // ── 4. Dynamic Dashboard Grid ──
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Efficiency (전비)
            item {
                PremiumStatCard(
                    icon = Icons.Default.ElectricBolt,
                    label = "평균 전비",
                    value = currentEfficiency?.let { "%.1f".format(it) } ?: "--",
                    unit = "km/kWh",
                    color = AccentGreen
                )
            }
            
            // Best Temp
            item {
                PremiumStatCard(
                    icon = Icons.Default.Thermostat,
                    label = "최적 효율 온도",
                    value = bestEfficiencyTemp?.let { "%.1f".format(it) } ?: "--",
                    unit = "°C",
                    color = AccentOrange
                )
            }

            // Odometer
            item {
                PremiumStatCard(
                    icon = Icons.Default.Route,
                    label = "총 주행거리",
                    value = odometer?.let { "%,.0f".format(it) } ?: "--",
                    unit = "km",
                    color = AccentCyan
                )
            }

            // Firmware Version
            item {
                FirmwareCard(
                    current = carVersion,
                    latest = latestVersion
                )
            }
        }
    }
}

@Composable
private fun DashboardHeader(name: String?, model: String?, state: VehicleState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = name ?: "My Tesla",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Model ${model ?: "Y"}",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        }
        
        StatePulseIndicator(state)
    }
}

@Composable
private fun StatePulseIndicator(state: VehicleState) {
    val color = when (state) {
        VehicleState.ONLINE -> StateOnline
        VehicleState.DRIVING -> StateDriving
        VehicleState.CHARGING -> StateCharging
        VehicleState.ASLEEP -> StateAsleep
        VehicleState.OFFLINE -> StateOffline
        VehicleState.UPDATING -> StateUpdating
        VehicleState.SUSPENDED -> StateSuspended
        VehicleState.UNKNOWN -> StateOffline
    }

    val label = when (state) {
        VehicleState.ONLINE -> "온라인"
        VehicleState.DRIVING -> "주행중"
        VehicleState.CHARGING -> "충전중"
        VehicleState.ASLEEP -> "수면"
        VehicleState.OFFLINE -> "오프라인"
        VehicleState.UPDATING -> "업데이트중"
        VehicleState.SUSPENDED -> "대기중"
        VehicleState.UNKNOWN -> "알 수 없음"
    }

    val isActive = state in listOf(VehicleState.DRIVING, VehicleState.CHARGING, VehicleState.UPDATING)
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = color.copy(alpha = 0.15f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = if (isActive) alpha else 1f))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PremiumBatteryCard(
    level: Int?,
    idealRange: Double?,
    ratedRange: Double?,
    state: VehicleState
) {
    val batteryColor = when {
        level == null -> TextMuted
        level > 60 -> AccentGreen
        level > 20 -> AccentYellow
        else -> TeslaRed
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DarkSurfaceElevated, DarkCard)
                    )
                )
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Battery Info
                Column {
                    Text("남은 배터리", style = MaterialTheme.typography.labelMedium, color = TextTertiary)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${level ?: "--"}",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp),
                            color = batteryColor,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "%",
                            style = MaterialTheme.typography.headlineLarge,
                            color = batteryColor.copy(alpha = 0.5f),
                            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                        )
                    }
                }
                
                // Range Info
                Column(horizontalAlignment = Alignment.End) {
                    Text("주행 가능 거리", style = MaterialTheme.typography.labelMedium, color = TextTertiary)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = idealRange?.let { "${it.toInt()}" } ?: "--",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "km",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 2.dp, start = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Premium Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(DarkBackground.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = (level ?: 0) / 100f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = if (state == VehicleState.CHARGING)
                                    GradientGreenCyan
                                else
                                    listOf(batteryColor.copy(alpha = 0.8f), batteryColor)
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun PremiumStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    unit: String,
    color: Color
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = color.copy(alpha = 0.15f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = label, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = value, style = MaterialTheme.typography.headlineMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(text = " $unit", style = MaterialTheme.typography.bodyMedium, color = TextTertiary, modifier = Modifier.padding(bottom = 3.dp))
            }
        }
    }
}

@Composable
private fun FirmwareCard(current: String?, latest: String?) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = AccentPurple.copy(alpha = 0.15f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Default.Update, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "소프트웨어", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = current ?: "알 수 없음",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            val isUpToDate = latest == null || latest == current
            val latestText = if (isUpToDate) "✅ 최신 버전" else "✨ $latest 가능"
            val latestColor = if (isUpToDate) AccentGreen else AccentYellow
            
            Text(
                text = latestText, 
                style = MaterialTheme.typography.labelMedium, 
                color = latestColor,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
