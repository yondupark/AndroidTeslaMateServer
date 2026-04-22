package com.easymate.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Dashboard : Screen("dashboard", "대시보드", Icons.Default.Home)
    data object Details : Screen("details", "더많은정보", Icons.Default.Info)
    data object Settings : Screen("settings", "설정", Icons.Default.Settings)

    companion object {
        val bottomNavItems = listOf(Dashboard, Details, Settings)
    }
}

// 상세보기(Details) 화면의 하위 메뉴
sealed class DetailsTab(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    // ──── 배터리 관련 ────
    data object BatteryHealth : DetailsTab("battery_health", "배터리 상태", Icons.Default.Battery0Bar)
    data object ChargeLevel : DetailsTab("charge_level", "충전 레벨", Icons.Default.BatteryStd)
    data object Charges : DetailsTab("charges", "충전 기록", Icons.Default.ChargingStation)
    data object ChargeDetails : DetailsTab("charge_details", "충전 상세", Icons.Default.Info)
    data object ChargingStats : DetailsTab("charging_stats", "충전 통계", Icons.Default.BarChart)
    data object VampireDrain : DetailsTab("vampire_drain", "배터리 소모", Icons.Default.TrendingDown)

    // ──── 주행 관련 ────
    data object DriveStats : DetailsTab("drive_stats", "주행 통계", Icons.Default.BarChart)
    data object Drives : DetailsTab("drives", "주행 기록", Icons.Default.DirectionsCar)
    data object DriveDetails : DetailsTab("drive_details", "주행 상세", Icons.Default.Info)
    data object Trip : DetailsTab("trip", "여행", Icons.Default.Map)
    data object Efficiency : DetailsTab("efficiency", "효율", Icons.Default.TrendingUp)
    data object Mileage : DetailsTab("mileage", "주행거리", Icons.Default.Straighten)
    data object ProjectedRange : DetailsTab("projected_range", "예상 주행거리", Icons.Default.Route)

    // ──── 위치/맵 ────
    data object Locations : DetailsTab("locations", "위치", Icons.Default.LocationOn)
    data object Visited : DetailsTab("visited", "방문한곳", Icons.Default.Public)

    // ──── 상태/기타 ────
    data object Overview : DetailsTab("overview", "개요", Icons.Default.Home)
    data object States : DetailsTab("states", "상태", Icons.Default.Info)
    data object Timeline : DetailsTab("timeline", "시간선", Icons.Default.Timeline)
    data object Updates : DetailsTab("updates", "업데이트", Icons.Default.Upgrade)
    data object Statistics : DetailsTab("statistics", "전체통계", Icons.Default.BarChart)
    data object DatabaseInfo : DetailsTab("database_info", "DB 정보", Icons.Default.Storage)

    companion object {
        val batteryTabs = listOf(
            BatteryHealth, ChargeLevel, Charges, ChargeDetails, ChargingStats, VampireDrain
        )
        val driveTabs = listOf(
            DriveStats, Drives, DriveDetails, Trip, Efficiency, Mileage, ProjectedRange
        )
        val locationTabs = listOf(
            Locations, Visited
        )
        val systemTabs = listOf(
            Overview, States, Timeline, Updates, Statistics, DatabaseInfo
        )
        
        val tabCategories = listOf(
            "배터리" to batteryTabs,
            "주행" to driveTabs,
            "위치/맵" to locationTabs,
            "기타 정보" to systemTabs
        )

        val tabs = listOf(
            Overview,
            BatteryHealth,
            Charges,
            ChargeLevel,
            ChargeDetails,
            ChargingStats,
            VampireDrain,
            DriveStats,
            Drives,
            DriveDetails,
            Efficiency,
            Mileage,
            ProjectedRange,
            Trip,
            Locations,
            Visited,
            States,
            Timeline,
            Updates,
            Statistics,
            DatabaseInfo
        )
    }
}

