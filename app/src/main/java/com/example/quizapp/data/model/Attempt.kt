package com.example.quizapp.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
data class QuestionAttempt(
    val question: Question,
    val userAnswer: String
) {
    val isCorrect: Boolean get() = question.correctAnswer.trim().equals(userAnswer.trim(), true)
}

@Entity(
    foreignKeys = [ForeignKey(
        entity = Topic::class,
        parentColumns = ["id"],
        childColumns = ["topicId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Attempt(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val attemptNumber: Int,
    val score: Int,
    val totalQuestions: Int,
    val start: Long,
    val end: Long,
    val topicId: Int,
    val questionAttempts: List<QuestionAttempt>
)