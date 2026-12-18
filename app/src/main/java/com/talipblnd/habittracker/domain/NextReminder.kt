package com.talipblnd.habittracker.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

object NextReminder {
    fun nextDateTime(
        now: LocalDateTime,
        reminderTime: LocalTime,
        isScheduledOn: (LocalDate) -> Boolean
    ): LocalDateTime {
        var date = now.toLocalDate()
        if (!LocalDateTime.of(date, reminderTime).isAfter(now)) {
            date = date.plusDays(1)
        }
        repeat(7) {
            if (isScheduledOn(date)) {
                return LocalDateTime.of(date, reminderTime)
            }
            date = date.plusDays(1)
        }
        return LocalDateTime.of(date, reminderTime)
    }
}
