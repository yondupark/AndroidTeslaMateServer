package com.easymate.domain

/**
 * Unit conversion utilities mirroring TeslaMate's Convert module.
 * Tesla API returns values in imperial units (miles, mph, °F).
 * TeslaMate/EasyMate stores everything in metric (km, km/h, °C).
 */
object Convert {

    /**
     * Convert miles to kilometers.
     * Mirrors TeslaMate's Convert.miles_to_km/2
     */
    fun milesToKm(miles: Double?, precision: Int = 2): Double? {
        if (miles == null) return null
        val km = miles * 1.609344
        return roundTo(km, precision)
    }

    /**
     * Convert mph to km/h.
     * Mirrors TeslaMate's Convert.mph_to_kmh/1
     */
    fun mphToKmh(mph: Int?): Int? {
        if (mph == null) return null
        return (mph * 1.609344).toInt()
    }

    /**
     * Convert km to miles.
     * Mirrors TeslaMate's Convert.km_to_miles/2
     */
    fun kmToMiles(km: Double?, precision: Int = 2): Double? {
        if (km == null) return null
        val miles = km / 1.609344
        return roundTo(miles, precision)
    }

    /**
     * Round a double value to specified decimal places.
     */
    private fun roundTo(value: Double, decimals: Int): Double {
        var multiplier = 1.0
        repeat(decimals) { multiplier *= 10 }
        return kotlin.math.round(value * multiplier) / multiplier
    }

    /**
     * Format seconds into human-readable duration string.
     * Mirrors TeslaMate's Convert.sec_to_str/1
     */
    fun secToStr(seconds: Long): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return buildString {
            if (hours > 0) append("${hours}h ")
            if (minutes > 0) append("${minutes}m ")
            if (secs > 0 || isEmpty()) append("${secs}s")
        }.trim()
    }
}
