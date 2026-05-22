package com.example.studypartner.data.local

import androidx.room.TypeConverter

class ColorListConverter {

    @TypeConverter
    fun fromColorList(colorList: List<Int>): String{
        return colorList.joinToString(",") { it.toString() }
    }

    @TypeConverter
    fun toColorList(colorListString: String): List<Int>{
        return colorListString.split(",").map { it.toInt() }
    }
}
/*
 Room doesn't support storing List directly,
 so we convert List<Int> to a String when saving,
 and convert it back to List<Int> when reading.
 */

/*
"@TypeConverter"
Tells Room (use this fun to convert data types"
 (like List) into supported types (like String) and back.
 */