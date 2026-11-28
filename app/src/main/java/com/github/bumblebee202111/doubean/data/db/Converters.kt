package com.github.bumblebee202111.doubean.data.db

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import com.github.bumblebee202111.doubean.model.SizedImage
import com.github.bumblebee202111.doubean.util.DATETIME_PATTERN_DEFAULT
import kotlinx.serialization.json.Json
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

class DateTimeConverters {
    private val dateTimeFormatter = DateTimeFormatter.ofPattern(DATETIME_PATTERN_DEFAULT)

    @TypeConverter
    fun stringToLocalDateTime(text: String?): LocalDateTime? {
        return text?.let { LocalDateTime.parse(it, dateTimeFormatter) }
    }

    @TypeConverter
    fun localDateTimeToString(localDateTime: LocalDateTime?): String? {
        return localDateTime?.format(dateTimeFormatter)
    }

    @TypeConverter
    fun calendarToDatestamp(calendar: Calendar): Long = calendar.timeInMillis

    @TypeConverter
    fun datestampToCalendar(value: Long): Calendar =
        Calendar.getInstance().apply { timeInMillis = value }
}

@ProvidedTypeConverter
class CacheConverters(private val json: Json) {
    @TypeConverter
    fun sizedImageListToString(images: List<SizedImage>?): String? {
        return images?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun stringToSizedImageList(string: String?): List<SizedImage>? {
        return string?.let { json.decodeFromString(it) }
    }
}