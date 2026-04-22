package com.easymate.service

import android.util.Log
import com.easymate.data.remote.api.TeslaApi
import com.easymate.data.remote.api.TeslaVehicleData
import com.easymate.domain.SuspendLogic
import com.easymate.domain.VehicleState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Enhanced Vehicle State Manager — mirrors TeslaMate's GenStateMachine.
 *
 * Key behaviors ported from vehicle.ex:
 * - Suspend/Resume: can_fall_asleep checks → auto-suspend after idle
 * - Update detection: software_update.status == "installing"
 * - Adaptive charging interval: round(250/power) for dynamic polling
 * - Asleep/Offline exponential backoff: interval * 2 up to 30 min
 * - Drive offline retry: up to 15 attempts before ending drive
 * - Efficient polling: unreachable assumption for sleepy vehicles
 */
class VehicleStateManager(
    private val teslaApi: TeslaApi,
    private val onDataFetched: suspend (TeslaVehicleData, VehicleState) -> Unit
) {
    private val TAG = "VehicleStateManager"
    private var job: Job? = null

    private val _currentState = MutableStateFlow(VehicleState.OFFLINE)
    val currentState: StateFlow<VehicleState> = _currentState

    private var activeVehicleId: Long? = null

    // ── Intervals (ms) — mirrors TeslaMate's compile-time config ──
    private val INTERVAL_DRIVING = 2_500L
    private val INTERVAL_CHARGING_MIN = 5_000L
    private val INTERVAL_CHARGING_MAX = 20_000L
    private val INTERVAL_ONLINE_DEFAULT = 60_000L
    private val INTERVAL_ASLEEP_INITIAL = 30_000L    // Start at 30s, doubles up
    private val INTERVAL_ASLEEP_MAX = 1_800_000L     // Max 30 minutes
    private val INTERVAL_SUSPENDED = 21 * 60_000L    // 21 minutes (TeslaMate default suspend_min)
    private val INTERVAL_MINIMUM = 5_000L

    // ── Suspend/Resume state ──
    private val SUSPEND_AFTER_IDLE_MIN = 15          // Minutes idle before suspending
    private var lastUsedTime = System.currentTimeMillis()
    private var suspendedFromState: VehicleState? = null  // State before suspend

    // ── Asleep/Offline backoff tracking ──
    private var currentAsleepInterval = INTERVAL_ASLEEP_INITIAL

    // ── Drive offline retry ──
    private var driveOfflineRetries = 0
    private val MAX_DRIVE_OFFLINE_RETRIES = 15

    fun startPolling(scope: CoroutineScope) {
        if (job?.isActive == true) return
        job = scope.launch(Dispatchers.IO) {
            // First run: Identify car
            if (activeVehicleId == null) {
                try {
                    val response = teslaApi.getVehicles()
                    val vehicle = response.response.firstOrNull()
                    if (vehicle != null) {
                        activeVehicleId = vehicle.id
                        Log.i(TAG, "Identified vehicle: ${vehicle.display_name} (${vehicle.id})")
                    } else {
                        Log.e(TAG, "No vehicles found on Tesla account.")
                        return@launch
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to get vehicles: ${e.message}")
                    delay(INTERVAL_ONLINE_DEFAULT)
                }
            }

            while (isActive) {
                activeVehicleId?.let { vehicleId ->
                    try {
                        val dataResponse = teslaApi.getVehicleData(vehicleId)
                        val vehicleData = dataResponse.response

                        val newState = determineState(vehicleData)
                        val previousState = _currentState.value
                        _currentState.value = newState

                        // Reset drive retries on valid state
                        if (newState != VehicleState.OFFLINE && newState != VehicleState.UNKNOWN) {
                            driveOfflineRetries = 0
                        }

                        // Update lastUsedTime for active states
                        if (newState in listOf(VehicleState.DRIVING, VehicleState.CHARGING, VehicleState.UPDATING)) {
                            lastUsedTime = System.currentTimeMillis()
                        }

                        // Process the telemetry (save to DB)
                        onDataFetched(vehicleData, newState)

                        // Calculate next interval
                        val nextInterval = calculateNextInterval(newState, previousState, vehicleData)
                        Log.d(TAG, "State: $newState → next poll in ${nextInterval / 1000}s")
                        delay(nextInterval)

                    } catch (e: retrofit2.HttpException) {
                        if (e.code() == 408 || e.code() == 504) {
                            // Vehicle unavailable — treat as asleep
                            Log.d(TAG, "Vehicle unavailable (${e.code()}), treating as asleep")
                            handleVehicleUnavailable()
                        } else {
                            Log.e(TAG, "HTTP error: ${e.code()} ${e.message()}")
                            delay(10_000L)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed fetching vehicle data: ${e.message}")

                        // If we were driving, increment retry counter
                        if (_currentState.value == VehicleState.DRIVING) {
                            driveOfflineRetries++
                            if (driveOfflineRetries >= MAX_DRIVE_OFFLINE_RETRIES) {
                                Log.w(TAG, "Drive offline for $driveOfflineRetries retries, ending drive")
                                _currentState.value = VehicleState.OFFLINE
                            }
                        }
                        delay(10_000L)
                    }
                } ?: delay(INTERVAL_ONLINE_DEFAULT)
            }
        }
    }

    /**
     * Determine vehicle state from API data.
     * Enhanced with software update detection (mirrors TeslaMate's {:updating, update}).
     */
    private fun determineState(data: TeslaVehicleData): VehicleState {
        when (data.state) {
            "asleep" -> return VehicleState.ASLEEP
            "offline" -> return VehicleState.OFFLINE
        }

        // Check for software update installing
        val softwareUpdate = data.vehicle_state?.software_update
        if (softwareUpdate?.status == "installing") {
            return VehicleState.UPDATING
        }

        // Check driving
        val driveState = data.drive_state
        if (driveState?.shift_state in listOf("D", "N", "R") ||
            (driveState?.speed != null && driveState.speed > 0)) {
            return VehicleState.DRIVING
        }

        // Check charging
        val chargeState = data.charge_state
        if (chargeState?.charging_state in listOf("Starting", "Charging")) {
            return VehicleState.CHARGING
        }

        return VehicleState.ONLINE
    }

    /**
     * Calculate the next polling interval based on current state and context.
     * This is the core scheduling logic ported from TeslaMate's vehicle.ex.
     */
    private fun calculateNextInterval(
        currentState: VehicleState,
        previousState: VehicleState,
        data: TeslaVehicleData
    ): Long {
        return when (currentState) {
            VehicleState.DRIVING -> {
                currentAsleepInterval = INTERVAL_ASLEEP_INITIAL  // Reset backoff
                INTERVAL_DRIVING
            }

            VehicleState.CHARGING -> {
                currentAsleepInterval = INTERVAL_ASLEEP_INITIAL
                // Adaptive interval based on charger power
                // Mirrors TeslaMate's determince_interval: round(250/power) clamped to [5, 20]
                val power = data.charge_state?.charger_power
                if (power == null || power <= 0) {
                    INTERVAL_CHARGING_MIN
                } else {
                    val intervalSec = (250.0 / power).toLong()
                        .coerceIn(INTERVAL_CHARGING_MIN / 1000, INTERVAL_CHARGING_MAX / 1000)
                    intervalSec * 1000
                }
            }

            VehicleState.UPDATING -> {
                INTERVAL_ONLINE_DEFAULT
            }

            VehicleState.ONLINE -> {
                currentAsleepInterval = INTERVAL_ASLEEP_INITIAL

                // Check if we should try to suspend (mirrors try_to_suspend)
                val wakeReason = SuspendLogic.canFallAsleep(data)
                if (wakeReason != null) {
                    // Vehicle can't sleep — use reason-specific interval
                    lastUsedTime = System.currentTimeMillis()
                    val logMsg = SuspendLogic.getWakeReasonMessage(wakeReason)
                    Log.d(TAG, "Cannot suspend: $logMsg")
                    SuspendLogic.getWakeReasonInterval(wakeReason, INTERVAL_ONLINE_DEFAULT)
                } else {
                    // Vehicle could sleep — check idle time
                    val idleMinutes = (System.currentTimeMillis() - lastUsedTime) / 60_000
                    if (idleMinutes >= SUSPEND_AFTER_IDLE_MIN) {
                        // Transition to suspended
                        Log.i(TAG, "Suspending logging after ${idleMinutes}min idle")
                        suspendedFromState = currentState
                        _currentState.value = VehicleState.SUSPENDED
                        INTERVAL_SUSPENDED
                    } else {
                        INTERVAL_ONLINE_DEFAULT
                    }
                }
            }

            VehicleState.SUSPENDED -> {
                // Still suspended — maintain long interval
                INTERVAL_SUSPENDED
            }

            VehicleState.ASLEEP, VehicleState.OFFLINE -> {
                // Exponential backoff: double the interval each time, up to 30 min
                // Mirrors TeslaMate's {state, min(interval * 2, asleep_interval())}
                if (previousState == currentState) {
                    currentAsleepInterval = (currentAsleepInterval * 2).coerceAtMost(INTERVAL_ASLEEP_MAX)
                } else {
                    currentAsleepInterval = INTERVAL_ASLEEP_INITIAL
                }
                currentAsleepInterval
            }

            VehicleState.UNKNOWN -> INTERVAL_ONLINE_DEFAULT
        }.coerceAtLeast(INTERVAL_MINIMUM)
    }

    /**
     * Handle vehicle unavailable (408/504 from API).
     * The vehicle is likely asleep — don't wake it unnecessarily.
     */
    private suspend fun handleVehicleUnavailable() {
        val current = _currentState.value
        if (current == VehicleState.DRIVING) {
            driveOfflineRetries++
            if (driveOfflineRetries >= MAX_DRIVE_OFFLINE_RETRIES) {
                _currentState.value = VehicleState.OFFLINE
                Log.w(TAG, "Vehicle unavailable during drive, ending after $MAX_DRIVE_OFFLINE_RETRIES retries")
            }
            delay(10_000L)
        } else {
            currentAsleepInterval = (currentAsleepInterval * 2).coerceAtMost(INTERVAL_ASLEEP_MAX)
            delay(currentAsleepInterval)
        }
    }

    fun stopPolling() {
        job?.cancel()
        job = null
    }
}
