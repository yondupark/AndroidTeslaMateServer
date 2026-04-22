package com.easymate.domain

import com.easymate.data.remote.api.VehicleConfig

/**
 * Identifies vehicle model and marketing name from VehicleConfig.
 * Direct port of TeslaMate's Vehicle.identify/1 function.
 */
object VehicleIdentifier {

    data class VehicleIdentity(
        val model: String?,
        val name: String?,
        val trimBadging: String?,
        val marketingName: String?,
        val exteriorColor: String?,
        val spoilerType: String?,
        val wheelType: String?
    )

    /**
     * Identify vehicle model and trim from config.
     * Returns null if vehicle_config is not available.
     */
    fun identify(displayName: String?, config: VehicleConfig?): VehicleIdentity? {
        if (config == null) return null

        val trimBadging = config.trim_badging?.uppercase()
        val carType = config.car_type

        val model = carType?.lowercase()?.let { type ->
            when {
                type.startsWith("models2") -> "S"
                type.startsWith("models") -> "S"
                type.startsWith("model3") -> "3"
                type.startsWith("modelx") -> "X"
                type.startsWith("modely") -> "Y"
                type == "lychee" -> "S"
                type == "tamarind" -> "X"
                else -> null
            }
        }

        val marketingName = when {
            model == "S" && trimBadging == "100D" && carType == "lychee" -> "LR"
            model == "S" && trimBadging == "P100D" && carType == "lychee" -> "Plaid"
            model == "S" && trimBadging == "100D" && carType?.startsWith("models2") == true -> "LR+"
            model == "3" && trimBadging == "P74D" -> "LR AWD Performance"
            model == "3" && trimBadging == "74D" -> "LR AWD"
            model == "3" && trimBadging == "74" -> "LR"
            model == "3" && trimBadging == "62" -> "MR"
            model == "3" && trimBadging == "50" -> "SR+"
            model == "X" && trimBadging == "100D" && carType == "tamarind" -> "LR"
            model == "X" && trimBadging == "P100D" && carType == "tamarind" -> "Plaid"
            model == "Y" && trimBadging == "P74D" -> "LR AWD Performance"
            model == "Y" && trimBadging == "74D" -> "LR AWD"
            model == "Y" && trimBadging == "74" -> "LR"
            model == "Y" && trimBadging == "50" -> "SR"
            else -> null
        }

        return VehicleIdentity(
            model = model,
            name = displayName,
            trimBadging = trimBadging,
            marketingName = marketingName,
            exteriorColor = config.exterior_color,
            spoilerType = config.spoiler_type,
            wheelType = config.wheel_type
        )
    }
}
