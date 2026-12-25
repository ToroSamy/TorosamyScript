package net.torosamy.torosamyScript.pojo

import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

enum class AlignedType {
    HOURS,
    DAYS,
    WEEKS,
    MONTHS;


    // 获取指定时间所在刷新周期的起始时间戳
    fun currentPeriodStart(timestamp: Long): Long {
        val zone = ZoneId.systemDefault()
        val time = Instant.ofEpochMilli(timestamp).atZone(zone)

        val start = when (this) {
            HOURS -> time.truncatedTo(ChronoUnit.HOURS)
            DAYS -> time.toLocalDate().atStartOfDay(zone)
            WEEKS -> time.toLocalDate()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .atStartOfDay(zone)
            MONTHS -> time.toLocalDate()
                .withDayOfMonth(1)
                .atStartOfDay(zone)
        }

        return start.toInstant().toEpochMilli()
    }
}