package com.easymate

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.easymate.ui.component.AnimatedGradientBackground
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import com.easymate.data.VehicleRepository
import com.easymate.data.local.AppDatabase
import com.easymate.data.local.TokenManager
import com.easymate.domain.VehicleState
import com.easymate.service.PollingService
import com.easymate.service.VehicleStateManager
import com.easymate.ui.navigation.Screen
import com.easymate.ui.navigation.DetailsTab
import com.easymate.ui.screen.*
import com.easymate.ui.theme.*
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var repository: VehicleRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Repository 초기화
        val database = AppDatabase.getDatabase(this)
        val teslaApi = com.easymate.data.remote.api.TeslaApiClient.getApiService(this)
        val vehicleStateManager = VehicleStateManager(teslaApi) { _, _ -> }
        repository = VehicleRepository(database, vehicleStateManager)

        setContent {
            EasyMateTheme {
                val tokenManager = remember { TokenManager(this@MainActivity) }
                var isLoggedIn by remember { mutableStateOf(tokenManager.getAccessToken() != null) }
                var isServiceRunning by remember { mutableStateOf(false) }

                AnimatedGradientBackground {
                    if (!isLoggedIn) {
                        LoginScreen(
                            tokenManager = tokenManager,
                            teslaApi = teslaApi,
                            onLoginSuccess = {
                                isLoggedIn = true
                                isServiceRunning = true
                                startMonitoringService()
                            }
                        )
                    } else {
                        if (!isServiceRunning) {
                            LaunchedEffect(Unit) {
                                startMonitoringService()
                                isServiceRunning = true
                            }
                        }
                        MainApp(
                            repository = repository,
                            isServiceRunning = isServiceRunning,
                            onToggleService = {
                                if (isServiceRunning) {
                                    stopService(Intent(this@MainActivity, PollingService::class.java))
                                    isServiceRunning = false
                                } else {
                                    startMonitoringService()
                                    isServiceRunning = true
                                }
                            },
                            onLogout = {
                                stopService(Intent(this@MainActivity, PollingService::class.java))
                                tokenManager.clearTokens()
                                isLoggedIn = false
                                isServiceRunning = false
                            }
                        )
                    }
                }
            }
        }
    }

    private fun startMonitoringService() {
        val serviceIntent = Intent(this, PollingService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }
}

// ── Main App with Bottom Navigation ──

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainApp(
    repository: VehicleRepository,
    isServiceRunning: Boolean,
    onToggleService: () -> Unit,
    onLogout: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()
    var selectedDetailsTab by remember { mutableStateOf<DetailsTab?>(null) }
    var unitSystem by remember { mutableStateOf("metric") }

    // StateFlow 구독 - 실시간 차량 상태 업데이트
    val vehicleState by repository.currentVehicleState.collectAsState()

    // 실제 데이터 로드 (LaunchedEffect로 비동기 처리)
    var batteryLevel by remember { mutableIntStateOf(70) }
    var idealRange by remember { mutableStateOf(300.0) }
    var ratedRange by remember { mutableStateOf(280.0) }
    var currentEfficiency by remember { mutableStateOf<Double?>(null) }
    var bestEfficiencyTemp by remember { mutableStateOf<Double?>(null) }
    var latestVersion by remember { mutableStateOf<String?>(null) }
    var carVersion by remember { mutableStateOf<String?>("2024.38.7") }
    var odometer by remember { mutableStateOf<Double?>(null) }
    
    var recentDrives by remember { mutableStateOf(emptyList<DriveHistoryItem>()) }
    var recentCharges by remember { mutableStateOf(emptyList<ChargeHistoryItem>()) }

    // 실제 데이터 로드
    LaunchedEffect(Unit) {
        try {
            // 배터리 레벨
            val latestCharge = repository.getLatestCharge()
            batteryLevel = latestCharge?.batteryLevel ?: 70

            // 대시보드 상태 로드
            val currentLoc = repository.getCurrentLocation()
            odometer = currentLoc?.odometer
            carVersion = repository.getCurrentVersion() ?: "2024.38.7"
            latestVersion = repository.getLatestAvailableVersion()
            currentEfficiency = repository.calculateCurrentEfficiency()
            bestEfficiencyTemp = repository.getBestEfficiencyTemperature()

            // 주행 기록 로드
            val drives = repository.getRecentDrives(10)
            recentDrives = drives.map { drive ->
                DriveHistoryItem(
                    id = drive.id,
                    startDate = drive.startDate,
                    endDate = drive.endDate,
                    distance = drive.distance,
                    durationMin = drive.durationMin ?: 0,
                    startKm = drive.startKm,
                    endKm = drive.endKm,
                    speedMax = drive.speedMax
                )
            }

            // 충전 기록 로드
            val charges = repository.getRecentCharges(10)
            recentCharges = charges.map { charge ->
                ChargeHistoryItem(
                    id = charge.id,
                    startDate = charge.date,
                    endDate = null,
                    chargeEnergyAdded = charge.chargeEnergyAdded,
                    startBatteryLevel = charge.batteryLevel,
                    endBatteryLevel = null,
                    durationMin = null,
                    cost = null
                )
            }
        } catch (e: Exception) {
            // 데이터 로드 실패 시 기본값 유지
            e.printStackTrace()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(
                containerColor = GlassSurfaceDarker,
                contentColor = TextPrimary,
                tonalElevation = 0.dp,
                modifier = Modifier.background(GlassSurfaceDarker)
            ) {
                Screen.bottomNavItems.forEachIndexed { index, screen ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = screen.title,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        selected = pagerState.currentPage == index,
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                                if (index == 1 && pagerState.currentPage == 1) {
                                    // if already on Details, pop back to main details list
                                    selectedDetailsTab = null
                                }
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AccentBlue,
                            selectedTextColor = AccentBlue,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = AccentBlue.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> DashboardScreen(
                        vehicleState = vehicleState,
                        batteryLevel = batteryLevel,
                        idealRangeKm = idealRange,
                        ratedRangeKm = ratedRange,
                        odometer = odometer,
                        carVersion = carVersion,
                        latestVersion = latestVersion,
                        currentEfficiency = currentEfficiency,
                        bestEfficiencyTemp = bestEfficiencyTemp,
                        outsideTemp = 18.5,
                        insideTemp = 22.0,
                        speed = null,
                        power = null,
                        chargerPower = null,
                        chargingState = null,
                        sentryMode = false,
                        locked = true,
                        vehicleName = "My Tesla",
                        vehicleModel = "Y",
                        exteriorColor = "MidnightSilver",
                        wheelType = "Induction20"
                    )
                    1 -> DetailsScreen(
                        repository = repository,
                        selectedDetailsTab = selectedDetailsTab,
                        onDetailsTabSelected = { tab ->
                            selectedDetailsTab = tab
                        },
                        drives = recentDrives,
                        charges = recentCharges
                    )
                    2 -> SettingsScreen(
                        isServiceRunning = isServiceRunning,
                        unitSystem = unitSystem,
                        onUnitSystemChange = { unitSystem = it },
                        onLogout = onLogout,
                        onToggleService = onToggleService
                    )
                }
            }
        }
    }
}

// ── Premium Login Screen ──

@Composable
fun LoginScreen(
    tokenManager: TokenManager,
    teslaApi: com.easymate.data.remote.api.TeslaApi,
    onLoginSuccess: () -> Unit
) {
    var accessToken by remember { mutableStateOf("") }
    var refreshToken by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo area
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = AccentBlue.copy(alpha = 0.1f),
                modifier = Modifier.size(80.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = "EasyMate",
                        tint = AccentBlue,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "EasyMate",
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "TeslaMate for Android",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Token input card
            com.easymate.ui.component.GlassCard(
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    OutlinedTextField(
                        value = accessToken,
                        onValueChange = {
                            accessToken = it
                            showError = false
                        },
                        label = { Text("Access Token") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentBlue,
                            unfocusedBorderColor = DarkCardBorder,
                            cursorColor = AccentBlue,
                            focusedLabelColor = AccentBlue,
                            unfocusedLabelColor = TextSecondary
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = refreshToken,
                        onValueChange = {
                            refreshToken = it
                            showError = false
                        },
                        label = { Text("Refresh Token") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentBlue,
                            unfocusedBorderColor = DarkCardBorder,
                            cursorColor = AccentBlue,
                            focusedLabelColor = AccentBlue,
                            unfocusedLabelColor = TextSecondary
                        )
                    )
                }
            }

            if (showError) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "토큰을 모두 입력해주세요",
                    style = MaterialTheme.typography.bodySmall,
                    color = TeslaRed
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (accessToken.isNotBlank() && refreshToken.isNotBlank()) {
                        isLoading = true
                        coroutineScope.launch {
                            try {
                                tokenManager.saveTokens(accessToken, refreshToken)
                                teslaApi.getVehicles() // Verify token via API call
                                isLoading = false
                                onLoginSuccess()
                            } catch (e: Exception) {
                                tokenManager.clearTokens()
                                isLoading = false
                                showError = true
                                android.widget.Toast.makeText(context, "유효하지 않은 토큰입니다.", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        showError = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentBlue
                ),
                enabled = accessToken.isNotBlank() && refreshToken.isNotBlank() && !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        "연결하기",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "\"Auth for Tesla\" 앱으로 토큰을 발급받으세요",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}
