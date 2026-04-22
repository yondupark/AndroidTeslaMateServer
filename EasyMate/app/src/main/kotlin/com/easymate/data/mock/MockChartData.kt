package com.easymate.data.mock

import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.FloatEntry
import java.util.Calendar
import kotlin.random.Random

object MockChartData {
    // 1. 배터리 열화도 / 시간에 따른 용량 (Battery Health)
    fun getBatteryDegradationModel(): ChartEntryModelProducer {
        val entries = mutableListOf<FloatEntry>()
        var capacity = 75.0f // 75 kWh 초기
        for (i in 0..50) {
            capacity -= Random.nextFloat() * 0.05f
            entries.add(FloatEntry(x = i.toFloat(), y = capacity))
        }
        return ChartEntryModelProducer(entries)
    }

    // 2. 충전량 막대 그래프 (Charging Stats) - 최근 7일
    fun getWeeklyChargingModel(): ChartEntryModelProducer {
        val entries = mutableListOf<FloatEntry>()
        for (i in 0..6) {
            val kwh = Random.nextFloat() * 50f + 10f
            entries.add(FloatEntry(x = i.toFloat(), y = kwh))
        }
        return ChartEntryModelProducer(entries)
    }

    // 3. 뱀파이어 드레인 (Vampire Drain) - 파이 차트용 비율 (슬립 vs 대기)
    fun getVampireDrainRatios(): List<Float> {
        val total = 100f
        val sleep = Random.nextFloat() * 30f + 60f // 60~90%
        val idle = total - sleep
        return listOf(sleep, idle)
    }

    // 4. 효율 산점도 (Efficiency vs Temp)
    fun getEfficiencyScatterModel(): ChartEntryModelProducer {
        val entries = mutableListOf<FloatEntry>()
        for (i in 0..100) {
            val temp = Random.nextFloat() * 40f - 10f // -10 ~ 30도
            // 20도에서 가장 효율이 좋음 (130 Wh/km), 추우면(200 Wh/km) 증가
            val baseEfficiency = 130f
            val tempPenalty = Math.abs(20f - temp) * 2f
            val efficiency = baseEfficiency + tempPenalty + Random.nextFloat() * 20f
            
            entries.add(FloatEntry(x = temp, y = efficiency))
        }
        return ChartEntryModelProducer(entries)
    }
}
