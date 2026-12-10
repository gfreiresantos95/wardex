package com.gabrielfreire.wardex.data.local

import androidx.room.TypeConverter

/** Salva listas de texto (as classes do campeão) como uma string separada por vírgula. */
class Converters {
    @TypeConverter
    fun fromTags(tags: List<String>): String = tags.joinToString(SEPARATOR)

    @TypeConverter
    fun toTags(value: String): List<String> = if (value.isEmpty()) emptyList() else value.split(SEPARATOR)

    private companion object {
        const val SEPARATOR = ","
    }
}
