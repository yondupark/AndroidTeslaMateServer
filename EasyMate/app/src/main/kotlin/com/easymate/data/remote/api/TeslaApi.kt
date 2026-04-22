package com.easymate.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Path
import com.google.gson.annotations.SerializedName

interface TeslaApi {
    @GET("api/1/vehicles")
    suspend fun getVehicles(): TeslaVehiclesResponse

    @GET("api/1/vehicles/{id}/vehicle_data")
    suspend fun getVehicleData(
        @Path("id") vehicleId: Long
    ): TeslaVehicleDataResponse
}

// ── Response wrappers ──

data class TeslaVehiclesResponse(
    @SerializedName("response") val response: List<TeslaVehicle>
)

data class TeslaVehicle(
    val id: Long,
    val vehicle_id: Long,
    val vin: String,
    val display_name: String?,
    val state: String,
    val in_service: Boolean?
)

data class TeslaVehicleDataResponse(
    @SerializedName("response") val response: TeslaVehicleData
)

data class TeslaVehicleData(
    val id: Long,
    val vehicle_id: Long,
    val vin: String,
    val state: String,
    val charge_state: ChargeState?,
    val climate_state: ClimateState?,
    val drive_state: DriveState?,
    val vehicle_state: TeslaVehicleState?,
    val vehicle_config: VehicleConfig?
)

// ── Charge State (mirrors TeslaApi.Vehicle.State.Charge) ──

data class ChargeState(
    val timestamp: Long?,
    val battery_heater_on: Boolean?,
    val battery_level: Int?,
    val usable_battery_level: Int?,
    val charge_energy_added: Double?,
    val charger_power: Int?,
    val charger_voltage: Int?,
    val charger_actual_current: Int?,
    val charger_phases: Int?,
    val charger_pilot_current: Int?,
    val ideal_battery_range: Double?,
    val est_battery_range: Double?,
    val battery_range: Double?,
    val charging_state: String?,
    val charge_rate: Double?,
    val conn_charge_cable: String?,
    val fast_charger_present: Boolean?,
    val fast_charger_brand: String?,
    val fast_charger_type: String?,
    val charge_port_door_open: Boolean?,
    val scheduled_charging_start_time: Long?,
    val time_to_full_charge: Double?,
    val not_enough_power_to_heat: Boolean?,
    val charge_limit_soc: Int?
)

// ── Climate State (mirrors TeslaApi.Vehicle.State.Climate) ──

data class ClimateState(
    val timestamp: Long?,
    val inside_temp: Double?,
    val outside_temp: Double?,
    val battery_heater: Boolean?,
    val battery_heater_no_power: Boolean?,
    val is_auto_conditioning_on: Boolean?,
    val is_climate_on: Boolean?,
    val is_preconditioning: Boolean?,
    val climate_keeper_mode: String?,
    val fan_status: Int?,
    val driver_temp_setting: Double?,
    val passenger_temp_setting: Double?,
    val is_front_defroster_on: Boolean?,
    val is_rear_defroster_on: Boolean?
)

// ── Drive State (mirrors TeslaApi.Vehicle.State.Drive) ──

data class DriveState(
    val timestamp: Long?,
    val latitude: Double?,
    val longitude: Double?,
    val speed: Int?,
    val power: Int?,
    val heading: Int?,
    val shift_state: String?,
    val gps_as_of: Long?
)

// ── Vehicle State (mirrors TeslaApi.Vehicle.State.VehicleState) ──
// Renamed to TeslaVehicleState to avoid clash with domain.VehicleState

data class TeslaVehicleState(
    val timestamp: Long?,
    val odometer: Double?,
    val car_version: String?,
    val is_user_present: Boolean?,
    val locked: Boolean?,
    val sentry_mode: Boolean?,
    val software_update: SoftwareUpdate?,
    val df: Int?,      // driver front door
    val dr: Int?,      // driver rear door
    val pf: Int?,      // passenger front door
    val pr: Int?,      // passenger rear door
    val ft: Int?,      // front trunk
    val rt: Int?,      // rear trunk
    val fd_window: Int?,
    val fp_window: Int?,
    val rd_window: Int?,
    val rp_window: Int?,
    val tpms_pressure_fl: Double?,
    val tpms_pressure_fr: Double?,
    val tpms_pressure_rl: Double?,
    val tpms_pressure_rr: Double?,
    val center_display_state: Int?
)

data class SoftwareUpdate(
    val download_perc: Int?,
    val expected_duration_sec: Int?,
    val install_perc: Int?,
    val scheduled_time_ms: Long?,
    val status: String?,
    val version: String?
)

// ── Vehicle Config (mirrors TeslaApi.Vehicle.State.VehicleConfig) ──

data class VehicleConfig(
    val car_type: String?,
    val trim_badging: String?,
    val exterior_color: String?,
    val wheel_type: String?,
    val spoiler_type: String?,
    val charge_port_type: String?,
    val eu_vehicle: Boolean?,
    val rhd: Boolean?,
    val roof_color: String?,
    val seat_type: Int?,
    val rear_seat_heaters: Int?,
    val has_air_suspension: Boolean?,
    val has_ludicrous_mode: Boolean?,
    val plg: Boolean?,
    val use_range_badging: Boolean?,
    val timestamp: Long?
)

