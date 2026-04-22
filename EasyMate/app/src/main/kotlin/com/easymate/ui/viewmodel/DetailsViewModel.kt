package com.easymate.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.easymate.data.VehicleRepository
import com.easymate.data.local.entity.StateEntity
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.FloatEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailsViewModel(private val repository: VehicleRepository) : ViewModel() {

    // 배터리 열화도
    private val _batteryDegradationProducer = MutableStateFlow<ChartEntryModelProducer?>(null)
    val batteryDegradationProducer = _batteryDegradationProducer.asStateFlow()

    // 요일별 충전량
    private val _weeklyChargingProducer = MutableStateFlow<ChartEntryModelProducer?>(null)
    val weeklyChargingProducer = _weeklyChargingProducer.asStateFlow()

    // 효율 산점도
    private val _efficiencyScatterProducer = MutableStateFlow<ChartEntryModelProducer?>(null)
    val efficiencyScatterProducer = _efficiencyScatterProducer.asStateFlow()

    // 뱀파이어 드레인 비율 (Sleep, Idle)
    private val _vampireDrainRatios = MutableStateFlow<List<Float>>(emptyList())
    val vampireDrainRatios = _vampireDrainRatios.asStateFlow()

    // 타임라인
    private val _timelineStates = MutableStateFlow<List<StateEntity>>(emptyList())
    val timelineStates = _timelineStates.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            // 1. 배터리 열화도
            val batteryData = repository.getBatteryDegradationHistory()
            if (batteryData.isNotEmpty()) {
                val entries = batteryData.mapIndexed { index, pair -> 
                    FloatEntry(x = index.toFloat(), y = pair.second) 
                }
                _batteryDegradationProducer.value = ChartEntryModelProducer(entries)
            }

            // 2. 충전 통계
            val weeklyData = repository.getWeeklyChargingStats()
            if (weeklyData.any { it > 0f }) {
                val entries = weeklyData.mapIndexed { index, value ->
                    FloatEntry(x = index.toFloat(), y = value)
                }
                _weeklyChargingProducer.value = ChartEntryModelProducer(entries)
            }

            // 3. 뱀파이어 드레인
            val (sleep, idle) = repository.getVampireDrainStats()
            if (sleep > 0f || idle > 0f) {
                _vampireDrainRatios.value = listOf(sleep, idle)
            }

            // 4. 효율 산점도
            val efficiencyData = repository.getEfficiencyScatterData()
            if (efficiencyData.isNotEmpty()) {
                val entries = efficiencyData.map { pair ->
                    FloatEntry(x = pair.first, y = pair.second)
                }
                _efficiencyScatterProducer.value = ChartEntryModelProducer(entries)
            }

            // 5. 타임라인
            _timelineStates.value = repository.getTimeline()
        }
    }

    class Factory(private val repository: VehicleRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DetailsViewModel::class.java)) {
                return DetailsViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
