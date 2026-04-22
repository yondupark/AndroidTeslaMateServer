package com.easymate.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.easymate.data.local.AppDatabase
import com.easymate.data.local.entity.*
import com.easymate.data.remote.api.TeslaApiClient
import com.easymate.data.remote.api.TeslaVehicleData
import com.easymate.domain.Convert
import com.easymate.domain.VehicleIdentifier
import com.easymate.domain.VehicleState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class PollingService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val CHANNEL_ID = "PollingServiceChannel"
    private val NOTIFICATION_ID = 1
    private val TAG = "PollingService"

    private lateinit var vehicleStateManager: VehicleStateManager
    private lateinit var database: AppDatabase

    // Cached map of Tesla API vehicle IDs to Local Room DB IDs
    private val localCarIdMap = mutableMapOf<Long, Long>()

    // Active drive session tracking (mirrors TeslaMate's {:driving, :available, drive})
    private var activeDriveId: Long? = null
    private var driveStartTime: Long? = null

    // Active charging session tracking (mirrors TeslaMate's {:charging, cproc})
    private var activeChargingProcessId: Long? = null

    // Periodic position storage timer (mirrors TeslaMate's schedule_position_storing)
    private var lastPositionStoredAt: Long = 0L
    private val POSITION_STORE_INTERVAL = 5 * 60 * 1000L  // 5 minutes

    // State tracking for state logging
    private var previousState: VehicleState? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        database = AppDatabase.getDatabase(this)

        val api = TeslaApiClient.getApiService(this)
        vehicleStateManager = VehicleStateManager(api) { vehicleData, state ->
            handleTelemetry(vehicleData, state)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("EasyMate")
            .setContentText("Monitoring Tesla status...")
            .setSmallIcon(android.R.drawable.sym_def_app_icon)
            .build()

        startForeground(NOTIFICATION_ID, notification)

        Log.i(TAG, "Starting Vehicle State Manager polling...")
        vehicleStateManager.startPolling(serviceScope)

        return START_STICKY
    }

    /**
     * Main telemetry handler — mirrors TeslaMate vehicle.ex's state machine events.
     * Routes data to appropriate handlers based on vehicle state.
     */
    private suspend fun handleTelemetry(data: TeslaVehicleData, state: VehicleState) {

        // 1. Ensure the car exists locally and identify it
        val localId = ensureCarExists(data)
        Log.d(TAG, "Processing telemetry for car ID: $localId, state: $state")

        // 2. Log state transition (mirrors TeslaMate's Log.start_state)
        handleStateTransition(localId, state)

        // 3. Handle state-specific logic
        when (state) {
            VehicleState.DRIVING -> handleDriving(localId, data)
            VehicleState.CHARGING -> handleCharging(localId, data)
            VehicleState.ONLINE -> handleOnline(localId, data)
            VehicleState.ASLEEP, VehicleState.OFFLINE -> handleAsleepOrOffline(localId, data)
            VehicleState.UPDATING -> handleUpdating(localId, data)
            else -> { /* SUSPENDED, UNKNOWN — no action */ }
        }

        previousState = state
    }

    // ── Car Management (mirrors TeslaMate's Log.create_or_update_car) ──

    private suspend fun ensureCarExists(data: TeslaVehicleData): Long {
        val apiVehicleId = data.vehicle_id
        localCarIdMap[apiVehicleId]?.let { return it }

        val existingCar = database.carDao().getByVid(apiVehicleId)
        if (existingCar != null) {
            localCarIdMap[apiVehicleId] = existingCar.id

            // Update car identity if vehicle_config is available
            data.vehicle_config?.let { config ->
                val identity = VehicleIdentifier.identify(null, config)
                if (identity != null && existingCar.model == null) {
                    val updatedCar = existingCar.copy(
                        model = identity.model,
                        trimBadging = identity.trimBadging,
                        marketingName = identity.marketingName,
                        exteriorColor = identity.exteriorColor,
                        wheelType = identity.wheelType,
                        spoilerType = identity.spoilerType
                    )
                    database.carDao().insertOrUpdate(updatedCar)
                }
            }
            return existingCar.id
        }

        // New car — identify and insert
        val identity = VehicleIdentifier.identify(null, data.vehicle_config)
        val newCar = CarEntity(
            eid = data.id,
            vid = apiVehicleId,
            vin = data.vin,
            name = identity?.name,
            model = identity?.model,
            efficiency = null,
            trimBadging = identity?.trimBadging,
            marketingName = identity?.marketingName,
            exteriorColor = identity?.exteriorColor,
            wheelType = identity?.wheelType,
            spoilerType = identity?.spoilerType,
            displayPriority = 1
        )
        val localId = database.carDao().insertOrUpdate(newCar)
        localCarIdMap[apiVehicleId] = localId
        Log.i(TAG, "Registered new car: ${identity?.model ?: "unknown"} (local ID: $localId)")
        return localId
    }

    // ── State Transition Logging (mirrors TeslaMate's Log.start_state) ──

    private suspend fun handleStateTransition(carId: Long, newState: VehicleState) {
        // Only log base Tesla API states (online/asleep/offline)
        val loggableState = when (newState) {
            VehicleState.ONLINE, VehicleState.DRIVING, VehicleState.CHARGING,
            VehicleState.UPDATING, VehicleState.SUSPENDED -> "online"
            VehicleState.ASLEEP -> "asleep"
            VehicleState.OFFLINE -> "offline"
            else -> return
        }

        val now = System.currentTimeMillis()
        val currentState = database.stateDao().getCurrentState(carId)

        if (currentState?.state == loggableState) {
            return  // Same state, no transition needed
        }

        // Close the previous state
        if (currentState != null) {
            database.stateDao().update(currentState.copy(endDate = now))
        }

        // Start new state
        database.stateDao().insert(
            StateEntity(carId = carId, state = loggableState, startDate = now, endDate = null)
        )
        Log.i(TAG, "State transition: ${currentState?.state ?: "none"} → $loggableState")
    }

    // ── Driving (mirrors TeslaMate's {:driving, :available, drive} state) ──

    private suspend fun handleDriving(carId: Long, data: TeslaVehicleData) {
        val now = System.currentTimeMillis()

        // If no active drive, start one (mirrors start_drive)
        if (activeDriveId == null) {
            finishChargingIfActive(carId, data)  // Close any stale charging session

            val drive = DriveEntity(
                carId = carId,
                startDate = now,
                endDate = null,
                outsideTempAvg = null, insideTempAvg = null,
                speedMax = null, powerMax = null, powerMin = null,
                startIdealRangeKm = Convert.milesToKm(data.charge_state?.ideal_battery_range),
                endIdealRangeKm = null,
                startRatedRangeKm = Convert.milesToKm(data.charge_state?.battery_range),
                endRatedRangeKm = null,
                startKm = Convert.milesToKm(data.vehicle_state?.odometer, 6),
                endKm = null,
                distance = null, durationMin = null, ascent = null, descent = null
            )
            activeDriveId = database.driveDao().insert(drive)
            driveStartTime = now
            Log.i(TAG, "Driving / Start (drive ID: $activeDriveId)")
        }

        // Insert position linked to the active drive
        insertPosition(carId, data, driveId = activeDriveId)
    }

    /**
     * End the current driving session.
     * Mirrors TeslaMate's close_drive — calculates distance, duration, etc.
     */
    private suspend fun finishDriveIfActive(@Suppress("UNUSED_PARAMETER") carId: Long, data: TeslaVehicleData) {
        val driveId = activeDriveId ?: return
        val startTime = driveStartTime ?: return

        val now = System.currentTimeMillis()
        val durationMin = ((now - startTime) / 60000).toInt()
        val endKm = Convert.milesToKm(data.vehicle_state?.odometer, 6)

        val existingDrive = database.driveDao().getById(driveId)
        if (existingDrive != null) {
            val distance = if (endKm != null && existingDrive.startKm != null) {
                endKm - existingDrive.startKm
            } else null

            database.driveDao().update(
                existingDrive.copy(
                    endDate = now,
                    endKm = endKm,
                    endIdealRangeKm = Convert.milesToKm(data.charge_state?.ideal_battery_range),
                    endRatedRangeKm = Convert.milesToKm(data.charge_state?.battery_range),
                    distance = distance,
                    durationMin = durationMin
                )
            )
            Log.i(TAG, "Driving / End / ${distance?.let { "%.1f".format(it) } ?: "?"} km – $durationMin min")
        }

        activeDriveId = null
        driveStartTime = null
    }

    // ── Charging (mirrors TeslaMate's {:charging, cproc} state) ──

    private suspend fun handleCharging(carId: Long, data: TeslaVehicleData) {
        val now = System.currentTimeMillis()

        // If transitioning from driving, close the drive first
        if (previousState == VehicleState.DRIVING) {
            finishDriveIfActive(carId, data)
        }

        // Start charging process if none active
        if (activeChargingProcessId == null) {
            val positionId = insertPosition(carId, data, driveId = null)

            val cproc = ChargingProcessEntity(
                carId = carId,
                positionId = positionId,
                startDate = now,
                endDate = null,
                chargeEnergyAdded = null, chargeEnergyUsed = null,
                startIdealRangeKm = Convert.milesToKm(data.charge_state?.ideal_battery_range),
                endIdealRangeKm = null,
                startRatedRangeKm = Convert.milesToKm(data.charge_state?.battery_range),
                endRatedRangeKm = null,
                startBatteryLevel = data.charge_state?.battery_level,
                endBatteryLevel = null,
                durationMin = null, outsideTempAvg = null, cost = null
            )
            activeChargingProcessId = database.chargingProcessDao().insert(cproc)
            Log.i(TAG, "Charging / Start / SOC: ${data.charge_state?.battery_level}%")
        }

        // Insert charge record (mirrors TeslaMate's insert_charge)
        activeChargingProcessId?.let { cprocId ->
            insertChargeRecord(cprocId, data)
        }
    }

    /**
     * Insert a single charge data point.
     * Mirrors TeslaMate's insert_charge function.
     */
    private suspend fun insertChargeRecord(chargingProcessId: Long, data: TeslaVehicleData) {
        val charge = ChargeEntity(
            chargingProcessId = chargingProcessId,
            date = data.charge_state?.timestamp ?: System.currentTimeMillis(),
            batteryHeater = data.climate_state?.battery_heater,
            batteryHeaterOn = data.charge_state?.battery_heater_on,
            batteryHeaterNoPower = data.climate_state?.battery_heater_no_power,
            batteryLevel = data.charge_state?.battery_level,
            usableBatteryLevel = data.charge_state?.usable_battery_level,
            chargeEnergyAdded = data.charge_state?.charge_energy_added,
            chargerActualCurrent = data.charge_state?.charger_actual_current,
            chargerPhases = data.charge_state?.charger_phases,
            chargerPilotCurrent = data.charge_state?.charger_pilot_current,
            chargerPower = data.charge_state?.charger_power ?: 0,
            chargerVoltage = data.charge_state?.charger_voltage,
            connChargeCable = data.charge_state?.conn_charge_cable,
            fastChargerPresent = data.charge_state?.fast_charger_present,
            fastChargerBrand = data.charge_state?.fast_charger_brand,
            fastChargerType = data.charge_state?.fast_charger_type,
            idealBatteryRangeKm = Convert.milesToKm(data.charge_state?.ideal_battery_range),
            ratedBatteryRangeKm = Convert.milesToKm(data.charge_state?.battery_range),
            notEnoughPowerToHeat = data.charge_state?.not_enough_power_to_heat,
            outsideTemp = data.climate_state?.outside_temp
        )
        database.chargeDao().insert(charge)
    }

    /**
     * Complete the charging process.
     * Mirrors TeslaMate's Log.complete_charging_process.
     */
    private suspend fun finishChargingIfActive(carId: Long, data: TeslaVehicleData) {
        val cprocId = activeChargingProcessId ?: return
        val cproc = database.chargingProcessDao().getById(cprocId) ?: return

        val now = System.currentTimeMillis()
        val durationMin = ((now - cproc.startDate) / 60000).toInt()

        database.chargingProcessDao().update(
            cproc.copy(
                endDate = now,
                endIdealRangeKm = Convert.milesToKm(data.charge_state?.ideal_battery_range),
                endRatedRangeKm = Convert.milesToKm(data.charge_state?.battery_range),
                endBatteryLevel = data.charge_state?.battery_level,
                chargeEnergyAdded = data.charge_state?.charge_energy_added,
                durationMin = durationMin
            )
        )

        Log.i(TAG, "Charging / Complete / ${data.charge_state?.charge_energy_added ?: "?"} kWh – $durationMin min")
        activeChargingProcessId = null
    }

    // ── Online State (mirrors TeslaMate's :online + position storing) ──

    private suspend fun handleOnline(carId: Long, data: TeslaVehicleData) {
        // Close active sessions if transitioning from driving/charging
        if (previousState == VehicleState.DRIVING) {
            finishDriveIfActive(carId, data)
        }
        if (previousState == VehicleState.CHARGING) {
            finishChargingIfActive(carId, data)
        }

        // Periodic position storage (mirrors TeslaMate's schedule_position_storing every 5 min)
        val now = System.currentTimeMillis()
        if (now - lastPositionStoredAt >= POSITION_STORE_INTERVAL) {
            insertPosition(carId, data, driveId = null)
            lastPositionStoredAt = now
            Log.d(TAG, "Online / Stored periodic position")
        }
    }

    // ── Asleep / Offline ──

    private suspend fun handleAsleepOrOffline(@Suppress("UNUSED_PARAMETER") carId: Long, data: TeslaVehicleData) {
        // Close any active sessions
        if (previousState == VehicleState.DRIVING) {
            finishDriveIfActive(carId, data)
        }
        if (previousState == VehicleState.CHARGING) {
            finishChargingIfActive(carId, data)
        }
    }

    // ── Updating (mirrors TeslaMate's {:updating, update} state) ──

    private suspend fun handleUpdating(carId: Long, data: TeslaVehicleData) {
        // Close active sessions
        if (previousState == VehicleState.DRIVING) {
            finishDriveIfActive(carId, data)
        }

        val softwareUpdate = data.vehicle_state?.software_update
        if (softwareUpdate?.status == "installing") {
            // Check if we already have an active update record
            val latestUpdate = database.updateDao().getLatestUpdate(carId)
            if (latestUpdate == null || latestUpdate.endDate != null) {
                database.updateDao().insert(
                    UpdateEntity(
                        carId = carId,
                        startDate = data.vehicle_state?.timestamp ?: System.currentTimeMillis(),
                        endDate = null,
                        version = softwareUpdate.version
                    )
                )
                Log.i(TAG, "Update / Start / ${softwareUpdate.version}")
            }
        } else {
            // Update finished — close the update record
            val latestUpdate = database.updateDao().getLatestUpdate(carId)
            if (latestUpdate != null && latestUpdate.endDate == null) {
                val version = data.vehicle_state?.car_version ?: softwareUpdate?.version
                database.updateDao().update(
                    latestUpdate.copy(
                        endDate = data.vehicle_state?.timestamp ?: System.currentTimeMillis(),
                        version = version
                    )
                )
                Log.i(TAG, "Update / Installed $version")
            }
        }
    }

    // ── Position Insertion (mirrors TeslaMate's create_position) ──

    /**
     * Create and insert a position record with unit conversions.
     * Mirrors TeslaMate's create_position function.
     */
    private suspend fun insertPosition(carId: Long, data: TeslaVehicleData, driveId: Long?): Long {
        val drive = data.drive_state
        val charge = data.charge_state
        val climate = data.climate_state
        val vehicleState = data.vehicle_state

        val position = PositionEntity(
            date = drive?.timestamp ?: System.currentTimeMillis(),
            latitude = drive?.latitude ?: 0.0,
            longitude = drive?.longitude ?: 0.0,
            speed = Convert.mphToKmh(drive?.speed),
            power = drive?.power,
            elevation = null,
            odometer = Convert.milesToKm(vehicleState?.odometer, 6),
            idealBatteryRangeKm = Convert.milesToKm(charge?.ideal_battery_range),
            estBatteryRangeKm = Convert.milesToKm(charge?.est_battery_range),
            ratedBatteryRangeKm = Convert.milesToKm(charge?.battery_range),
            batteryLevel = charge?.battery_level,
            usableBatteryLevel = charge?.usable_battery_level,
            batteryHeater = climate?.battery_heater,
            batteryHeaterOn = charge?.battery_heater_on,
            batteryHeaterNoPower = climate?.battery_heater_no_power,
            outsideTemp = climate?.outside_temp,
            insideTemp = climate?.inside_temp,
            fanStatus = climate?.fan_status,
            driverTempSetting = climate?.driver_temp_setting,
            passengerTempSetting = climate?.passenger_temp_setting,
            isClimateOn = climate?.is_climate_on,
            isRearDefrosterOn = climate?.is_rear_defroster_on,
            isFrontDefrosterOn = climate?.is_front_defroster_on,
            tpmsPressureFl = vehicleState?.tpms_pressure_fl,
            tpmsPressureFr = vehicleState?.tpms_pressure_fr,
            tpmsPressureRl = vehicleState?.tpms_pressure_rl,
            tpmsPressureRr = vehicleState?.tpms_pressure_rr,
            carId = carId,
            driveId = driveId
        )
        return database.positionDao().insert(position)
    }

    // ── Service Lifecycle ──

    override fun onDestroy() {
        super.onDestroy()
        vehicleStateManager.stopPolling()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Tesla Monitor Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager: NotificationManager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }
}

