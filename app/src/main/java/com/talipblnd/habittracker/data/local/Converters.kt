package com.talipblnd.habittracker.data.local

import androidx.room.TypeConverter
import com.talipblnd.habittracker.domain.FrequencyType
import java.time.LocalDate
import java.time.LocalTime

class Converters {
    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? = value?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun localDateToEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun fromMinuteOfDay(value: Int?): LocalTime? = value?.let { LocalTime.ofSecondOfDay(it * 60L) }

    @TypeConverter
    fun localTimeToMinuteOfDay(time: LocalTime?): Int? = time?.toSecondOfDay()?.div(60)

    @TypeConverter
    fun fromFrequency(value: String?): FrequencyType? =
        value?.let { FrequencyType.valueOf(it) }

    @TypeConverter
    fun frequencyToString(type: FrequencyType?): String? = type?.name
}
