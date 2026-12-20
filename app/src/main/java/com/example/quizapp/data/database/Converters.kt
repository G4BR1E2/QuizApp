package com.example.quizapp.data.database

import androidx.room.TypeConverter
import com.example.quizapp.data.model.QuestionAnswer
import com.example.quizapp.data.model.QuestionAttempt
import com.example.quizapp.data.model.QuestionType
import kotlinx.serialization.json.Json

class Converters {
    @TypeConverter
    fun fromQuestionType(value: QuestionType): String = value.name

    @TypeConverter
    fun toQuestionType(value: String): QuestionType = QuestionType.valueOf(value)

    @TypeConverter
    fun fromOptionsList(value: List<String>?): String? = value?.let { Json.encodeToString(value) }

    @TypeConverter
    fun toOptionsList(value: String?): List<String>? = value?.let { Json.decodeFromString(it) }

    @TypeConverter
    fun fromQuestionAttemptsList(value: List<QuestionAttempt>): String = Json.encodeToString(value)

    @TypeConverter
    fun toQuestionAttemptsList(value: String): List<QuestionAttempt> = Json.decodeFromString(value)

    @TypeConverter
    fun fromQuestionAnswer(value: QuestionAnswer): String = Json.encodeToString(value)

    @TypeConverter
    fun toQuestionAnswer(value: String): QuestionAnswer = Json.decodeFromString(value)
}