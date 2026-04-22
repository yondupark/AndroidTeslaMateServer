package com.easymate.domain

/**
 * Efficiency calculation utilities.
 * Mirrors TeslaMate's Log.recalculate_efficiency logic.
 *
 * Efficiency is measured in Wh/km and depends on the vehicle model.
 * The efficiency factor can be applied to battery range to get
 * real-world estimates.
 */
object Efficiency {

    /**
     * Known efficiency factors by Tesla model (Wh/km).
     * Source: TeslaMate's default values per car model.
     * These are average values used when specific data is not yet available.
     */
    private val KNOWN_EFFICIENCIES = mapOf(
        // Model S
        "models" to 186.0,
        "models2" to 169.0,   // Model S refresh (Palladium)
        "lychee" to 169.0,    // Model S Plaid

        // Model 3
        "model3" to 153.0,

        // Model X
        "modelx" to 210.0,
        "tamarind" to 195.0,  // Model X refresh

        // Model Y
        "modely" to 160.0
    )

    /**
     * Get the known efficiency (Wh/km) for a car type.
     * Falls back to a safe average if the car type is not recognized.
     */
    fun getEfficiencyForCarType(carType: String?): Double {
        if (carType == null) return 170.0 // Safe average

        val lowerType = carType.lowercase()
        return KNOWN_EFFICIENCIES.entries
            .firstOrNull { lowerType.startsWith(it.key) }
            ?.value
            ?: 170.0
    }

    /**
     * Calculate the efficiency factor for a charging session.
     *
     * efficiency_factor = charge_energy_added (kWh) / range_gained (km)
     * Result is in Wh/km.
     *
     * Mirrors TeslaMate's charging session efficiency calculation.
     */
    fun calculateChargingEfficiency(
        chargeEnergyAddedKwh: Double?,
        startRangeKm: Double?,
        endRangeKm: Double?
    ): Double? {
        if (chargeEnergyAddedKwh == null || startRangeKm == null || endRangeKm == null) return null
        val rangeGainedKm = endRangeKm - startRangeKm
        if (rangeGainedKm <= 0) return null

        return (chargeEnergyAddedKwh * 1000.0) / rangeGainedKm  // Convert kWh to Wh
    }

    /**
     * Calculate the energy consumption for a drive session.
     *
     * consumption = range_lost (km) * efficiency (Wh/km)
     * Result is in kWh.
     */
    fun calculateDriveConsumption(
        distanceKm: Double?,
        startRangeKm: Double?,
        endRangeKm: Double?,
        efficiency: Double?
    ): Double? {
        if (distanceKm == null || distanceKm <= 0) return null
        if (startRangeKm == null || endRangeKm == null || efficiency == null) return null

        val rangeLostKm = startRangeKm - endRangeKm
        return (rangeLostKm * efficiency) / 1000.0  // Wh → kWh
    }

    /**
     * Calculate Wh/km for a completed drive.
     */
    fun calculateDriveEfficiency(
        energyUsedKwh: Double?,
        distanceKm: Double?
    ): Double? {
        if (energyUsedKwh == null || distanceKm == null || distanceKm <= 0) return null
        return (energyUsedKwh * 1000.0) / distanceKm
    }

    /**
     * Preferred range type mapping.
     * The user can choose to display "ideal" or "rated" range.
     * This mirrors TeslaMate's GlobalSettings.preferred_range.
     */
    enum class PreferredRange {
        IDEAL, RATED
    }
}
