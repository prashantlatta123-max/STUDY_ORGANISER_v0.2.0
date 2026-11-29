package com.sarotech.studyorganiser.util

import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Date

object DateUtils {
    fun today(): String = LocalDate.now().toString()
    fun daysUntil(targetMillis: Long): Long {
        val target = Date(targetMillis).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
        return ChronoUnit.DAYS.between(LocalDate.now(), target)
    }
}
