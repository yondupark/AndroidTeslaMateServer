package com.easymate.domain

import com.easymate.data.remote.api.TeslaVehicleData

/**
 * Direct port of TeslaMate's can_fall_asleep/2 and try_to_suspend/3 logic.
 *
 * Determines if a vehicle can be allowed to fall asleep to save API calls and
 * reduce vampire drain. Checks multiple conditions that would prevent sleep:
 * sentry mode, preconditioning, dog mode, user present, doors/trunk open,
 * downloading update, power usage, and unlocked state.
 */
object SuspendLogic {

    /** Reasons why a vehicle cannot fall asleep */
    enum class WakeReason {
        SENTRY_MODE,
        PRECONDITIONING,
        DOG_MODE,
        USER_PRESENT,
        DOWNLOADING_UPDATE,
        DOORS_OPEN,
        TRUNK_OPEN,
        POWER_USAGE,
        UNLOCKED
    }

    /**
     * Check if the vehicle can fall asleep.
     * Returns null if the vehicle CAN sleep, or a WakeReason if it cannot.
     *
     * Direct port of TeslaMate vehicle.ex can_fall_asleep/2
     */
    fun canFallAsleep(data: TeslaVehicleData): WakeReason? {
        val vehicleState = data.vehicle_state
        val climateState = data.climate_state
        val driveState = data.drive_state

        // User present in the car
        if (vehicleState?.is_user_present == true) {
            return WakeReason.USER_PRESENT
        }

        // Climate is preconditioning
        if (climateState?.is_preconditioning == true) {
            return WakeReason.PRECONDITIONING
        }

        // Dog mode enabled
        if (climateState?.climate_keeper_mode == "dog") {
            return WakeReason.DOG_MODE
        }

        // Sentry mode active
        if (vehicleState?.sentry_mode == true) {
            return WakeReason.SENTRY_MODE
        }

        // Software update downloading (not yet at 100%)
        val sw = vehicleState?.software_update
        if (sw?.status == "downloading" && (sw.download_perc ?: 0) < 100) {
            return WakeReason.DOWNLOADING_UPDATE
        }

        // Doors open check (df=driver front, pf=passenger front, dr=driver rear, pr=passenger rear)
        val df = vehicleState?.df ?: 0
        val pf = vehicleState?.pf ?: 0
        val dr = vehicleState?.dr ?: 0
        val pr = vehicleState?.pr ?: 0
        if (df > 0 || pf > 0 || dr > 0 || pr > 0) {
            return WakeReason.DOORS_OPEN
        }

        // Trunk open check (ft=front trunk, rt=rear trunk)
        val ft = vehicleState?.ft ?: 0
        val rt = vehicleState?.rt ?: 0
        if (ft > 0 || rt > 0) {
            return WakeReason.TRUNK_OPEN
        }

        // Vehicle unlocked (only if configured to require lock — default: check)
        if (vehicleState?.locked == false) {
            return WakeReason.UNLOCKED
        }

        // Active power draw
        val power = driveState?.power
        if (power != null && power > 0) {
            return WakeReason.POWER_USAGE
        }

        // All checks passed — vehicle can fall asleep
        return null
    }

    /**
     * Determine the recommended polling interval based on wake reason.
     * Returns interval in milliseconds.
     *
     * Mirrors TeslaMate's try_to_suspend where different reasons get different intervals.
     */
    fun getWakeReasonInterval(reason: WakeReason, defaultIntervalMs: Long = 60_000L): Long {
        return when (reason) {
            WakeReason.SENTRY_MODE -> 30_000L         // 30s — sentry mode is stable
            WakeReason.PRECONDITIONING -> 30_000L     // 30s
            WakeReason.DOG_MODE -> 30_000L            // 30s
            WakeReason.USER_PRESENT -> defaultIntervalMs  // default interval
            WakeReason.DOWNLOADING_UPDATE -> defaultIntervalMs
            WakeReason.DOORS_OPEN -> defaultIntervalMs
            WakeReason.TRUNK_OPEN -> defaultIntervalMs
            WakeReason.POWER_USAGE -> defaultIntervalMs
            WakeReason.UNLOCKED -> defaultIntervalMs
        }
    }

    /**
     * Get a human-readable description of the wake reason for logging.
     */
    fun getWakeReasonMessage(reason: WakeReason): String {
        return when (reason) {
            WakeReason.SENTRY_MODE -> "Sentry mode active"
            WakeReason.PRECONDITIONING -> "Preconditioning..."
            WakeReason.DOG_MODE -> "Dog Mode is enabled"
            WakeReason.USER_PRESENT -> "User present"
            WakeReason.DOWNLOADING_UPDATE -> "Downloading update..."
            WakeReason.DOORS_OPEN -> "Doors open"
            WakeReason.TRUNK_OPEN -> "Trunk open"
            WakeReason.POWER_USAGE -> "Power usage detected"
            WakeReason.UNLOCKED -> "Vehicle unlocked"
        }
    }
}
