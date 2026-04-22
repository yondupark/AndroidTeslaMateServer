package com.easymate.domain

enum class VehicleState(val value: String) {
    ONLINE("online"),
    ASLEEP("asleep"),
    OFFLINE("offline"),
    DRIVING("driving"),
    CHARGING("charging"),
    UPDATING("updating"),
    SUSPENDED("suspended"),
    UNKNOWN("unknown");

    companion object {
        fun fromValue(value: String?): VehicleState {
            return entries.find { it.value.equals(value, ignoreCase = true) } ?: UNKNOWN
        }
    }
}
