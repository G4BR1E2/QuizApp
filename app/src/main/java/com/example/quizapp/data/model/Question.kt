package com.example.quizapp.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    foreignKeys = [ForeignKey(
        entity = Topic::class,
        parentColumns = ["topicId"],
        childColumns = ["topicId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Question(
    @PrimaryKey(autoGenerate = true)
    val questionId: Int = 0,
    val topicId: Int,
    val questionText: String,
    val type: QuestionType,
    val options: List<String>? = null,
    val correctAnswer: QuestionAnswer
)

val TRUE_FALSE_OPTIONS = listOf("True", "False")

