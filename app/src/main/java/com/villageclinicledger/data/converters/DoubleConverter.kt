package com.villageclinicledger.data.converters

import androidx.room.TypeConverter

class DoubleConverter {
    @TypeConverter
    fun fromDouble(value: Double?): Float? {
        return value?.toFloat()
    }

    @TypeConverter
    fun toDouble(value: Float?): Double? {
        return value?.toDouble()
    }
}
