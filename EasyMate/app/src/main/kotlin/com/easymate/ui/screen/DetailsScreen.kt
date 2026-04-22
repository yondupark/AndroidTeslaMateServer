package com.easymate.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.easymate.ui.navigation.DetailsTab
import com.easymate.ui.theme.*
import com.easymate.data.mock.MockChartData
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

import androidx.lifecycle.viewmodel.compose.viewModel
import com.easymate.data.VehicleRepository
import com.easymate.ui.viewmodel.DetailsViewModel
import com.easymate.data.model.DriveHistoryItem
import com.easymate.data.model.ChargeHistoryItem

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun DetailsScreen(
    repository: VehicleRepository,
    selectedDetailsTab: DetailsTab?,
    onDetailsTabSelected: (DetailsTab?) -> Unit,
    drives: List<DriveHistoryItem>,
    charges: List<ChargeHistoryItem>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        AnimatedContent(
            targetState = selectedDetailsTab,
            transitionSpec = {
                if (targetState != null) {
                    slideInHorizontally(initialOffsetX = { it }) + fadeIn() togetherWith slideOutHorizontally(targetOffsetX = { -it / 2 }) + fadeOut()
                } else {
                    slideInHorizontally(initialOffsetX = { -it / 2 }) + fadeIn() togetherWith slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
                }
            },
            label = "details_transition"
        ) { currentTab ->
            if (currentTab == null) {
                DetailsListMenu(onTabSelected = onDetailsTabSelected)
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onDetailsTabSelected(null) }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                        Text(
                            text = currentTab.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    HorizontalDivider(color = DarkCardBorder, thickness = 1.dp)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DarkBackground)
                    ) {
                        val viewModel: DetailsViewModel = viewModel(factory = DetailsViewModel.Factory(repository))
                        when (currentTab) {
                            DetailsTab.Overview -> OverviewTabContent()
                            DetailsTab.BatteryHealth -> BatteryHealthTabContent(viewModel)
                            DetailsTab.ChargeLevel -> ChargeLevelTabContent()
                            DetailsTab.Charges -> ChargesTabContent(charges = charges)
                            DetailsTab.ChargeDetails -> ChargeDetailsTabContent()
                            DetailsTab.ChargingStats -> ChargingStatsTabContent(viewModel)
                            DetailsTab.VampireDrain -> VampireDrainTabContent(viewModel)
                            DetailsTab.DriveStats -> DriveStatsTabContent()
                            DetailsTab.Drives -> DrivesTabContent(drives = drives)
                            DetailsTab.DriveDetails -> DriveDetailsTabContent()
                            DetailsTab.Efficiency -> EfficiencyTabContent(viewModel)
                            DetailsTab.Mileage -> MileageTabContent()
                            DetailsTab.ProjectedRange -> ProjectedRangeTabContent()
                            DetailsTab.Trip -> TripTabContent()
                            DetailsTab.Locations -> LocationsTabContent()
                            DetailsTab.Visited -> VisitedTabContent()
                            DetailsTab.States -> StatesTabContent()
                            DetailsTab.Timeline -> TimelineTabContent(viewModel)
                            DetailsTab.Updates -> UpdatesTabContent()
                            DetailsTab.Statistics -> StatisticsTabContent()
                            DetailsTab.DatabaseInfo -> DatabaseInfoTabContent()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailsListMenu(onTabSelected: (DetailsTab) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "상세 정보",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        DetailsTab.tabCategories.forEach { (categoryName, tabs) ->
            Text(
                text = categoryName,
                style = MaterialTheme.typography.labelMedium,
                color = AccentBlue,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp)
            )
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    tabs.forEachIndexed { index, tab ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTabSelected(tab) }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = TextMuted,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "이동",
                                tint = DarkCardBorder,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (index < tabs.size - 1) {
                            HorizontalDivider(
                                color = DarkCardBorder, 
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(start = 56.dp)
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ════════════════════════════════════
// 탭 콘텐츠들
// ════════════════════════════════════

/**
 * 통계 카드 컴포넌트
 */
@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(32.dp),
                tint = AccentBlue
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        }
    }
}

/**
 * 속성 카드 - 키-값 쌍을 표시
 */
@Composable
fun PropertiesCard(properties: List<Pair<String, String>>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            properties.forEachIndexed { index, (key, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = key,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
                if (index < properties.size - 1) {
                    Divider(color = DarkCardBorder, thickness = 0.5.dp)
                }
            }
        }
    }
}

/**
 * 빈 상태 카드
 */
@Composable
fun EmptyStateCard(message: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "정보",
                modifier = Modifier.size(48.dp),
                tint = TextMuted
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * 충전 기록 카드
 */
@Composable
fun ChargeHistoryCard(charge: ChargeHistoryItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ChargingStation,
                    contentDescription = "충전",
                    modifier = Modifier.size(24.dp),
                    tint = AccentYellow
                )
                Text(
                    text = java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.getDefault())
                        .format(charge.startDate),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            PropertiesCard(
                properties = listOf(
                    "추가 에너지" to "${charge.chargeEnergyAdded ?: "-"} kWh",
                    "배터리 변화" to "${charge.startBatteryLevel ?: "-"}% → ${charge.endBatteryLevel ?: "-"}%",
                    "소요 시간" to "${charge.durationMin ?: "-"}분"
                )
            )
        }
    }
}

/**
 * 주행 기록 카드
 */
@Composable
fun DriveHistoryCard(drive: DriveHistoryItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = "주행",
                    modifier = Modifier.size(24.dp),
                    tint = AccentBlue
                )
                Text(
                    text = java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.getDefault())
                        .format(drive.startDate),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            PropertiesCard(
                properties = listOf(
                    "거리" to "${drive.distance ?: "-"} km",
                    "주행거리" to "${drive.startKm ?: "-"} → ${drive.endKm ?: "-"} km",
                    "소요 시간" to "${drive.durationMin ?: "-"}분",
                    "최고 속도" to "${drive.speedMax ?: "-"} km/h"
                )
            )
        }
    }
}

/**
 * 타임라인 항목
 */
@Composable
fun TimelineCard(
    title: String,
    time: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(28.dp),
                tint = AccentBlue
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
                Text(
                    text = time,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

/**
 * 개요 탭
 */
@Composable
fun OverviewTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "개요",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        PropertiesCard(
            properties = listOf(
                "차량" to "My Tesla Model Y",
                "상태" to "온라인",
                "배터리" to "72%",
                "주행거리" to "12,450 km"
            )
        )
    }
}

/**
 * 배터리 상태 탭
 */
@Composable
fun BatteryHealthTabContent(viewModel: DetailsViewModel) {
    val chartEntryModelProducer by viewModel.batteryDegradationProducer.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("배터리 상태", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "용량 열화 그래프 (Battery Capacity)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                if (chartEntryModelProducer != null) {
                    Chart(
                        chart = lineChart(),
                        chartModelProducer = chartEntryModelProducer!!,
                        startAxis = rememberStartAxis(),
                        bottomAxis = rememberBottomAxis(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                } else {
                    EmptyStateCard("배터리 열화도를 측정할 데이터가 충분하지 않습니다.")
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                StatCard("배터리 성능", "87.5%", Icons.Default.Battery0Bar, AccentBlue.copy(alpha = 0.1f))
            }
            Box(modifier = Modifier.weight(1f)) {
                StatCard("건강도", "우수", Icons.Default.CheckCircle, AccentGreen.copy(alpha = 0.1f))
            }
        }
    }
}

/**
 * 충전 레벨 탭
 */
@Composable
fun ChargeLevelTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("충전 레벨", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        StatCard("현재 레벨", "72%", Icons.Default.BatteryStd, AccentBlue.copy(alpha = 0.1f))
        StatCard("이상 범위", "320.5 km", Icons.Default.Route, AccentGreen.copy(alpha = 0.1f))
    }
}

/**
 * 충전 기록 탭
 */
@Composable
fun ChargesTabContent(charges: List<ChargeHistoryItem>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("충전 기록", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        if (charges.isEmpty()) {
            EmptyStateCard("충전 기록이 없습니다")
        } else {
            charges.forEach { charge ->
                ChargeHistoryCard(charge)
            }
        }
    }
}

/**
 * 충전 상세 탭
 */
@Composable
fun ChargeDetailsTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("충전 상세", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        PropertiesCard(
            properties = listOf(
                "마지막 충전" to "오늘 14:30",
                "충전 시간" to "45분",
                "에너지 추가" to "35 kWh",
                "충전기 전력" to "11 kW"
            )
        )
    }
}

/**
 * 충전 통계 탭
 */
@Composable
fun ChargingStatsTabContent(viewModel: DetailsViewModel) {
    val chartEntryModelProducer by viewModel.weeklyChargingProducer.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("충전 통계", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "최근 충전량 (Weekly Charging, kWh)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                if (chartEntryModelProducer != null) {
                    Chart(
                        chart = columnChart(),
                        chartModelProducer = chartEntryModelProducer!!,
                        startAxis = rememberStartAxis(),
                        bottomAxis = rememberBottomAxis(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                } else {
                    EmptyStateCard("최근 7일간의 충전 기록이 없습니다.")
                }
            }
        }

        StatCard("이번 달 충전", "120 kWh", Icons.Default.ChargingStation, AccentYellow.copy(alpha = 0.1f))
        StatCard("평균 충전 시간", "42분", Icons.Default.Timer, AccentBlue.copy(alpha = 0.1f))
        StatCard("총 충전 횟수", "24회", Icons.Default.BarChart, AccentGreen.copy(alpha = 0.1f))
    }
}

/**
 * 배터리 소모 탭
 */
@Composable
fun VampireDrainTabContent(viewModel: DetailsViewModel) {
    val ratios by viewModel.vampireDrainRatios.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("배터리 소모 (Vampire Drain)", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "소모 요인 비율 (Sleep vs Idle)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 16.dp).fillMaxWidth()
                )
                
                if (ratios.isNotEmpty()) {
                    androidx.compose.foundation.Canvas(
                        modifier = Modifier
                            .size(200.dp)
                            .padding(16.dp)
                    ) {
                        val total = ratios.sum()
                        var startAngle = -90f
                        val colors = listOf(AccentBlue, AccentOrange)
                        
                        ratios.forEachIndexed { index, proportion ->
                            val sweepAngle = (proportion / total) * 360f
                            drawArc(
                                color = colors[index],
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = true,
                                size = androidx.compose.ui.geometry.Size(size.width, size.height)
                            )
                            startAngle += sweepAngle
                        }
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(12.dp).background(AccentBlue, androidx.compose.foundation.shape.CircleShape))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("수면(Sleep) ${String.format("%.1f", ratios[0])}%", color = TextPrimary, style = MaterialTheme.typography.labelMedium)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(12.dp).background(AccentOrange, androidx.compose.foundation.shape.CircleShape))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("대기(Idle) ${String.format("%.1f", ratios[1])}%", color = TextPrimary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                } else {
                    EmptyStateCard("대기 상태 전력 소모 데이터가 부족합니다.")
                }
            }
        }

        StatCard("일일 소모량", "2.5%", Icons.Default.TrendingDown, AccentOrange.copy(alpha = 0.1f))
        StatCard("주간 소모량", "15%", Icons.Default.TrendingDown, AccentOrange.copy(alpha = 0.1f))
    }
}

/**
 * 주행 통계 탭
 */
@Composable
fun DriveStatsTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("주행 통계", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        StatCard("이번 달 주행거리", "450 km", Icons.Default.DirectionsCar, AccentBlue.copy(alpha = 0.1f))
        StatCard("평균 주행 시간", "38분", Icons.Default.Timer, AccentGreen.copy(alpha = 0.1f))
        StatCard("총 주행 횟수", "32회", Icons.Default.BarChart, AccentCyan.copy(alpha = 0.1f))
    }
}

/**
 * 주행 기록 탭
 */
@Composable
fun DrivesTabContent(drives: List<DriveHistoryItem>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("주행 기록", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        if (drives.isEmpty()) {
            EmptyStateCard("주행 기록이 없습니다")
        } else {
            drives.forEach { drive ->
                DriveHistoryCard(drive)
            }
        }
    }
}

/**
 * 주행 상세 탭
 */
@Composable
fun DriveDetailsTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("주행 상세", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        PropertiesCard(
            properties = listOf(
                "마지막 주행" to "오늘 13:45",
                "거리" to "25.4 km",
                "소요 시간" to "32분",
                "평균 속도" to "47.5 km/h",
                "최고 속도" to "85 km/h"
            )
        )
    }
}

/**
 * 효율 탭
 */
@Composable
fun EfficiencyTabContent(viewModel: DetailsViewModel) {
    val chartEntryModelProducer by viewModel.efficiencyScatterProducer.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("효율 (Efficiency)", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "온도 대비 효율 (Wh/km vs Temp)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                if (chartEntryModelProducer != null) {
                    Chart(
                        chart = lineChart(),
                        chartModelProducer = chartEntryModelProducer!!,
                        startAxis = rememberStartAxis(),
                        bottomAxis = rememberBottomAxis(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                } else {
                    EmptyStateCard("전비 효율 산점도에 표시할 데이터가 부족합니다.")
                }
            }
        }

        StatCard("순 소비율", "17.5 kWh/100km", Icons.Default.TrendingDown, AccentBlue.copy(alpha = 0.1f))
        StatCard("총 소비율", "18.2 kWh/100km", Icons.Default.TrendingDown, AccentOrange.copy(alpha = 0.1f))
        StatCard("에어컨 소비", "0.8 kWh/100km", Icons.Default.AcUnit, AccentCyan.copy(alpha = 0.1f))
    }
}

/**
 * 주행거리 탭
 */
@Composable
fun MileageTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("주행거리", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        StatCard("계정생성일 이후 총 주행", "12,450 km", Icons.Default.Straighten, AccentBlue.copy(alpha = 0.1f))
        StatCard("이번 달 주행", "450 km", Icons.Default.Straighten, AccentGreen.copy(alpha = 0.1f))
        StatCard("이번 주 주행", "95 km", Icons.Default.Straighten, AccentCyan.copy(alpha = 0.1f))
    }
}

/**
 * 예상 주행거리 탭 (배터리 열화)
 */
@Composable
fun ProjectedRangeTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("예상 주행거리", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        StatCard("현재 예상 범위", "320.5 km", Icons.Default.Route, AccentBlue.copy(alpha = 0.1f))
        StatCard("배터리 열화율", "-2.5%", Icons.Default.TrendingDown, AccentOrange.copy(alpha = 0.1f))
        StatCard("신규 대비 성능", "97.5%", Icons.Default.CheckCircle, AccentGreen.copy(alpha = 0.1f))
    }
}

/**
 * 여행 탭
 */
@Composable
fun TripTabContent() {
    val seoul = LatLng(37.5665, 126.9780)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(seoul, 11f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("여행 기록 경로 (Trip Routes)", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState
            ) {
                Marker(
                    state = MarkerState(position = seoul),
                    title = "최근 여행 목적지",
                    snippet = "서울"
                )
            }
        }
        
        EmptyStateCard("추가적인 여행 세부 정보가 여기에 표시됩니다.")
    }
}

/**
 * 위치 탭
 */
@Composable
fun LocationsTabContent() {
    val seoul = LatLng(37.5665, 126.9780)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(seoul, 13f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("위치 (Locations)", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState
            ) {
                Marker(
                    state = MarkerState(position = seoul),
                    title = "현재 위치",
                    snippet = "서울 강남구"
                )
            }
        }
        
        PropertiesCard(
            properties = listOf(
                "현재 위치" to "서울, 강남구",
                "마지막 업데이트" to "방금 전"
            )
        )
    }
}

/**
 * 방문한곳 탭
 */
@Composable
fun VisitedTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("방문한곳", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        EmptyStateCard("생활 맵에서 방문한 모든 장소를 볼 수 있습니다")
    }
}

/**
 * 상태 탭
 */
@Composable
fun StatesTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("상태", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        PropertiesCard(
            properties = listOf(
                "현재 상태" to "온라인",
                "잠금" to "잠금됨",
                "센트리 모드" to "비활성",
                "마지막 상태 변화" to "30분 전"
            )
        )
    }
}

/**
 * 시간선 탭
 */
@Composable
fun TimelineTabContent(viewModel: DetailsViewModel) {
    val timelineStates by viewModel.timelineStates.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Text("시간선 (Timeline)", style = MaterialTheme.typography.headlineSmall, color = TextPrimary, modifier = Modifier.padding(bottom = 16.dp))
        
        if (timelineStates.isNotEmpty()) {
            val formatter = java.text.SimpleDateFormat("MM/dd HH:mm", java.util.Locale.getDefault())
            timelineStates.forEachIndexed { index, state ->
                val timeStr = formatter.format(java.util.Date(state.startDate))
                val title = state.state.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }
                
                val icon = when (state.state.lowercase()) {
                    "online" -> Icons.Default.Wifi
                    "driving" -> Icons.Default.DirectionsCar
                    "charging" -> Icons.Default.ChargingStation
                    "asleep" -> Icons.Default.NightsStay
                    else -> Icons.Default.Info
                }
                val color = when (state.state.lowercase()) {
                    "online" -> AccentBlue
                    "driving" -> AccentGreen
                    "charging" -> AccentYellow
                    "asleep" -> TextSecondary
                    else -> TextMuted
                }

                TimelineNode(
                    title = title,
                    time = timeStr,
                    description = "상태 기록됨",
                    icon = icon,
                    iconColor = color,
                    isFirst = index == 0,
                    isLast = index == timelineStates.lastIndex
                )
            }
        } else {
            EmptyStateCard("최근 상태 이력이 없습니다.")
        }
    }
}

@Composable
fun TimelineNode(
    title: String,
    time: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: androidx.compose.ui.graphics.Color,
    isFirst: Boolean = false,
    isLast: Boolean = false
) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        // Vertical line and dot
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(40.dp)
        ) {
            if (!isFirst) {
                Box(modifier = Modifier.width(2.dp).weight(1f).background(DarkSurface))
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
            
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(DarkSurface, androidx.compose.foundation.shape.CircleShape)
                    .padding(4.dp)
                    .background(iconColor, androidx.compose.foundation.shape.CircleShape)
            )
            
            if (!isLast) {
                Box(modifier = Modifier.width(2.dp).weight(1f).background(DarkSurface))
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
        
        // Content Card
        Card(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 16.dp, end = 8.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(text = time, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
    }
}

/**
 * 업데이트 탭
 */
@Composable
fun UpdatesTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("업데이트", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        PropertiesCard(
            properties = listOf(
                "설치된 버전" to "2024.38.7",
                "마지막 업데이트" to "2개월 전",
                "상태" to "최신 버전"
            )
        )
    }
}

/**
 * 전체 통계 탭
 */
@Composable
fun StatisticsTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("전체 통계", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        StatCard("총 주행시간", "285시간", Icons.Default.Timer, AccentBlue.copy(alpha = 0.1f))
        StatCard("총 충전시간", "156시간", Icons.Default.Timer, AccentGreen.copy(alpha = 0.1f))
        StatCard("총 에너지 사용", "2,180 kWh", Icons.Default.BarChart, AccentOrange.copy(alpha = 0.1f))
    }
}

/**
 * DB 정보 탭
 */
@Composable
fun DatabaseInfoTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("데이터베이스 정보", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        PropertiesCard(
            properties = listOf(
                "데이터베이스 버전" to "v1.0.0",
                "저장된 레코드" to "65,432건",
                "마지막 백업" to "어제 23:30",
                "저장 공간 사용" to "245 MB"
            )
        )
    }
}
