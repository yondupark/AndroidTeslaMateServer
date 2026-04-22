package com.easymate.domain

import android.util.Log

/**
 * Provides URLs for Tesla car images using the Tesla Compositor API.
 * Adapted from mateDroid's CarImageResolver.
 */
object TeslaImageProvider {

    private const val BASE_URL = "https://static-assets.tesla.com/v1/compositor/"

    // Color code mappings (TeslamateAPI -> Compositor)
    private val COLOR_CODES = mapOf(
        "black" to "PBSB",
        "solidblack" to "PBSB",
        "obsidianblack" to "PMBL",
        "midnightsilver" to "PMNG",
        "midnightsilvermetallic" to "PMNG",
        "silver" to "PMSS",
        "white" to "PPSW",
        "pearlwhite" to "PPSW",
        "deepblue" to "PPSB",
        "blue" to "PPSB",
        "red" to "PPMR",
        "quicksilver" to "PN00",
        "stealthgrey" to "PN01",
        "ultrared" to "PR01",
        "blackdiamond" to "PX02"
    )

    // Wheel patterns and their compositor codes
    private val WHEEL_MAPPINGS = listOf(
        "pinwheel18" to "W38B",
        "aero18" to "W38B",
        "stiletto19" to "W39B",
        "sport19" to "W39B",
        "uberturbine20" to "W32D",
        "performance20" to "W32P",
        "photon18" to "W38A",
        "induction20" to "WY20P",
        "gemini19" to "WY19B"
    )

    /**
     * Generates a Tesla Compositor URL for the given car configuration.
     */
    fun getImageUrl(
        model: String?,
        exteriorColor: String?,
        wheelType: String?,
        view: String = "STUD_FRONT"
    ): String {
        val modelCode = when (model?.uppercase()) {
            "3" -> "m3"
            "Y" -> "my"
            "S" -> "ms"
            "X" -> "mx"
            else -> "m3"
        }

        val colorCode = mapColor(exteriorColor) ?: "PPSW"
        val wheelCode = mapWheel(wheelType) ?: "W38B"

        // Build options string
        val options = listOf(colorCode, wheelCode).joinToString(",")

        val url = "$BASE_URL?model=$modelCode&view=$view&size=1440&options=$options&bkba_opt=1"
        Log.d("TeslaImageProvider", "Generated URL: $url")
        return url
    }

    private fun mapColor(color: String?): String? {
        if (color == null) return null
        val normalized = color.lowercase().replace(" ", "").replace("-", "").replace("_", "")
        return COLOR_CODES[normalized]
    }

    private fun mapWheel(wheelType: String?): String? {
        if (wheelType == null) return null
        val normalized = wheelType.lowercase().replace(" ", "").replace("-", "").replace("_", "")
        
        for ((pattern, code) in WHEEL_MAPPINGS) {
            if (normalized.contains(pattern)) return code
        }
        return null
    }
}
