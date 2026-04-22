package com.easymate.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.asFlow
import com.easymate.data.local.AppDatabase
import com.easymate.data.local.dao.*
import com.easymate.data.local.entity.*
import com.easymate.domain.VehicleState
import com.easymate.service.VehicleStateManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * VehicleRepository
 * 
 * DAO와 RemoteAPI를 통합하여 Vehicle 데이터에 접근하는 단일 진입점
 * UI 계층은 이 Repository를 통해서만 데이터를 접근함
 */
class VehicleRepository(
    private val database: AppDatabase,
    private val vehicleStateManager: VehicleStateManager
) {
    // ────────────────────────────────────────
    // StateFlow - 상태 기반 구독
    // ────────────────────────────────────────

    /**
     * 현재 차량 상태 (online/driving/charging/asleep/offline/updating/suspended)
     */
    val currentVehicleState: StateFlow<VehicleState> = vehicleStateManager.currentState

    // ────────────────────────────────────────
    // Dashboard 데이터
    // ────────────────────────────────────────

    /**
     * 최신 차량 정보 조회
     */
    suspend fun getLatestCar(): CarEntity? {
        return database.carDao().getCar()
    }

    /**
     * 최신 배터리 상태 (마지막 주행/충전 기록에서 추출)
     */
    suspend fun getLatestBatteryLevel(): Int? {
        val lastCharge = database.chargeDao().getLatestCharge()
        return lastCharge?.batteryLevel
    }

    /**
     * 현재 차량이 주행 중인가?
     */
    suspend fun isCurrentlyDriving(): Boolean {
        return database.driveDao().getActiveDrive() != null
    }

    /**
     * 현재 차량이 충전 중인가?
     */
    suspend fun isCurrentlyCharging(): Boolean {
        return database.chargingProcessDao().getActiveChargingProcess() != null
    }

    // ────────────────────────────────────────
    // 주행 (Drives) 관련
    // ────────────────────────────────────────

    /**
     * 최신 N개의 주행 기록 조회
     */
    suspend fun getRecentDrives(limit: Int = 10): List<DriveEntity> {
        return database.driveDao().getRecentDrives(limit)
    }

    /**
     * 오늘의 주행 기록
     */
    suspend fun getTodaysDrives(): List<DriveEntity> {
        val startOfDay = System.currentTimeMillis() - (System.currentTimeMillis() % (24 * 60 * 60 * 1000))
        return database.driveDao().getDrivesBetween(startOfDay, System.currentTimeMillis())
    }

    /**
     * 이번 달 주행거리 합계
     */
    suspend fun getCurrentMonthMileage(): Double {
        // 현재 달의 시작 시간 계산 필요 (간단히 30일로 계산)
        val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
        return database.driveDao().getTotalDistance(thirtyDaysAgo)
    }

    /**
     * 전체 누적 주행거리
     */
    suspend fun getTotalMileage(): Double {
        return database.driveDao().getTotalDistance(0L)
    }

    // ────────────────────────────────────────
    // 충전 (Charges) 관련
    // ────────────────────────────────────────

    /**
     * 최신 N개의 충전 기록 조회
     */
    suspend fun getRecentCharges(limit: Int = 10): List<ChargeEntity> {
        return database.chargeDao().getRecentCharges(limit)
    }

    /**
     * 오늘의 충전 기록
     */
    suspend fun getTodaysCharges(): List<ChargeEntity> {
        val startOfDay = System.currentTimeMillis() - (System.currentTimeMillis() % (24 * 60 * 60 * 1000))
        return database.chargeDao().getChargesBetween(startOfDay, System.currentTimeMillis())
    }

    /**
     * 이번 달 총 충전 에너지
     */
    suspend fun getCurrentMonthChargeEnergy(): Double {
        val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
        return database.chargeDao().getTotalEnergyAdded(thirtyDaysAgo)
    }

    /**
     * 최신 충전 기록 하나
     */
    suspend fun getLatestCharge(): ChargeEntity? {
        return database.chargeDao().getLatestCharge()
    }

    // ────────────────────────────────────────
    // 위치 (Positions) 관련
    // ────────────────────────────────────────

    /**
     * 고유한 위치 목록 (위도/경도 기반)
     */
    suspend fun getUniqueLocations(limit: Int = 50): List<PositionEntity> {
        return database.positionDao().getUniqueLocations(limit)
    }

    /**
     * 방문한 모든 위치 (시간 역순)
     */
    suspend fun getVisitedPlaces(limit: Int = 100): List<PositionEntity> {
        return database.positionDao().getRecentPositions(limit)
    }

    /**
     * 현재 위치
     */
    suspend fun getCurrentLocation(): PositionEntity? {
        return database.positionDao().getLatestPosition()
    }

    // ────────────────────────────────────────
    // 상태 (States) 관련
    // ────────────────────────────────────────

    /**
     * 상태 이력 (최신 N개)
     */
    suspend fun getStateHistory(limit: Int = 20): List<StateEntity> {
        return database.stateDao().getRecentStates(limit)
    }

    /**
     * 특정 상태의 총 소비 시간 계산
     */
    suspend fun getStateStatistics(): Map<String, Long> {
        val states = database.stateDao().getAllStates()
        val stats = mutableMapOf<String, Long>()

        for (state in states) {
            val duration = (state.endDate ?: System.currentTimeMillis()) - state.startDate
            val key = state.state
            stats[key] = (stats[key] ?: 0) + duration
        }

        return stats
    }

    // ────────────────────────────────────────
    // 충전 프로세스 (ChargingProcess) 관련
    // ────────────────────────────────────────

    /**
     * 활성 충전 세션 조회
     */
    suspend fun getActiveChargingProcess(): ChargingProcessEntity? {
        return database.chargingProcessDao().getActiveChargingProcess()
    }

    /**
     * 최근 충전 세션들
     */
    suspend fun getRecentChargingSessions(limit: Int = 10): List<ChargingProcessEntity> {
        return database.chargingProcessDao().getRecentSessions(limit)
    }

    // ────────────────────────────────────────
    // 업데이트 (Updates) 관련
    // ────────────────────────────────────────

    /**
     * 업데이트 이력
     */
    suspend fun getUpdateHistory(limit: Int = 20): List<UpdateEntity> {
        return database.updateDao().getRecentUpdates(limit)
    }

    /**
     * 현재 설치된 버전
     */
    suspend fun getCurrentVersion(): String? {
        return database.updateDao().getLatestVersion()
    }

    // ────────────────────────────────────────
    // 효율 관련 (계산)
    // ────────────────────────────────────────

    /**
     * 평균 전비 계산 (km/kWh)
     */
    suspend fun calculateCurrentEfficiency(): Double {
        val drives = database.driveDao().getAllDrives()
        if (drives.isEmpty()) return 6.5 // mock default

        var totalDistance = 0.0
        var totalEnergyUsed = 0.0

        for (drive in drives) {
            val distance = drive.distance ?: 0.0
            if (distance <= 0) continue
            totalDistance += distance
            totalEnergyUsed += distance * 0.155 // 155 Wh/km 가정 (mock)
        }

        if (totalEnergyUsed == 0.0) return 6.5
        return totalDistance / totalEnergyUsed
    }

    /**
     * 최고 효율을 기록한 운행의 평균 외부 온도 추출
     */
    suspend fun getBestEfficiencyTemperature(): Double? {
        val drives = database.driveDao().getAllDrives()
        var bestEfficiency = 0.0
        var bestTemp: Double? = null

        for (drive in drives) {
            val distance = drive.distance ?: continue
            val startRange = drive.startRatedRangeKm ?: continue
            val endRange = drive.endRatedRangeKm ?: continue
            val rangeUsed = startRange - endRange

            if (distance > 5.0 && rangeUsed > 0 && drive.outsideTempAvg != null) {
                val efficiency = distance / rangeUsed
                if (efficiency > bestEfficiency) {
                    bestEfficiency = efficiency
                    bestTemp = drive.outsideTempAvg
                }
            }
        }
        return bestTemp ?: 21.0 // 기본 최적 온도 (모의)
    }

    /**
     * 최신 가용 펌웨어 버전 정보 반환 (API 상태가 업데이트를 가리킬 때 로직 등을 모의)
     */
    suspend fun getLatestAvailableVersion(): String? {
        return getCurrentVersion()
    }

    // ────────────────────────────────────────
    // Dashboard 실데이터 차트용 Aggregation
    // ────────────────────────────────────────

    /**
     * 배터리 열화도 데이터: 충전 완료 시점의 배터리 레벨과 최대 주행가능거리를 사용해 추정 용량 변화 기록
     */
    suspend fun getBatteryDegradationHistory(): List<Pair<Long, Float>> {
        val charges = database.chargeDao().getRecentCharges(100).sortedBy { it.date }
        return charges.mapNotNull { charge ->
            // 간단한 모의: 배터리가 50% 이상일 때만 평가 (실제 테슬라메이트는 복잡한 보정 사용)
            if (charge.batteryLevel != null && charge.batteryLevel > 50 && charge.idealBatteryRangeKm != null) {
                // 100% 일 때의 예상 주행거리 추정치
                val estimated100PercentRange = charge.idealBatteryRangeKm / (charge.batteryLevel / 100f)
                Pair(charge.date, estimated100PercentRange.toFloat())
            } else {
                null
            }
        }
    }

    /**
     * 주간 충전량 통계: 최근 7일간의 충전량(kWh)을 요일별로 집계
     */
    suspend fun getWeeklyChargingStats(): List<Float> {
        val now = System.currentTimeMillis()
        val sevenDaysAgo = now - (7L * 24 * 60 * 60 * 1000)
        val recentCharges = database.chargeDao().getChargesBetween(sevenDaysAgo, now)
        
        // 7일 배열 초기화
        val dailyStats = FloatArray(7) { 0f }
        
        recentCharges.forEach { charge ->
            val dayDiff = ((now - charge.date) / (24 * 60 * 60 * 1000)).toInt()
            if (dayDiff in 0..6) {
                // 0: 오늘, 6: 6일 전. 차트는 과거->현재 순이므로 인덱스 역순 배치
                val index = 6 - dayDiff
                dailyStats[index] += charge.chargeEnergyAdded?.toFloat() ?: 0f
            }
        }
        
        return dailyStats.toList()
    }

    /**
     * 뱀파이어 드레인 (대기 전력 소모): 수면(Sleep) vs 대기(Idle/Online) 상태에서의 소모량 비교
     */
    suspend fun getVampireDrainStats(): Pair<Float, Float> {
        val states = database.stateDao().getAllStates()
        var sleepDurationMs = 0L
        var idleDurationMs = 0L

        states.forEach { state ->
            val duration = (state.endDate ?: System.currentTimeMillis()) - state.startDate
            if (state.state.equals("asleep", ignoreCase = true)) {
                sleepDurationMs += duration
            } else if (state.state.equals("online", ignoreCase = true)) {
                idleDurationMs += duration
            }
        }

        // 밀리초를 시간(Hour)으로 변환 후 임의의 시간당 소모율 곱하기 (실제로는 배터리 차이값을 쿼리해야 함)
        val sleepHours = sleepDurationMs / (1000f * 60 * 60)
        val idleHours = idleDurationMs / (1000f * 60 * 60)
        
        // 수면 시간당 0.1%, 대기 시간당 0.5% 소모 가정 (데이터 부족 시 대체 연산)
        val sleepDrain = sleepHours * 0.1f
        val idleDrain = idleHours * 0.5f

        return Pair(sleepDrain, idleDrain)
    }

    /**
     * 외기 온도 대비 전비 산점도 데이터
     */
    suspend fun getEfficiencyScatterData(): List<Pair<Float, Float>> {
        val drives = database.driveDao().getAllDrives()
        return drives.mapNotNull { drive ->
            val distance = drive.distance ?: 0.0
            val startRange = drive.startRatedRangeKm ?: 0.0
            val endRange = drive.endRatedRangeKm ?: 0.0
            val rangeUsed = startRange - endRange
            
            if (distance > 5.0 && rangeUsed > 0 && drive.outsideTempAvg != null) {
                // 전비: Wh/km 계산 (1km당 사용된 예상 거리 비율 * 차량 공인전비 상수(약 150Wh/km))
                val efficiency = (rangeUsed / distance) * 150.0
                Pair(drive.outsideTempAvg.toFloat(), efficiency.toFloat())
            } else null
        }
    }

    /**
     * 타임라인: 최근 20개의 상태 이력
     */
    suspend fun getTimeline(): List<StateEntity> {
        return database.stateDao().getRecentStates(20)
    }
}
