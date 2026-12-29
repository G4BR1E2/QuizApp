package com.example.quizapp.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
data class QuestionAttempt(
    val question: Question,
    val userAnswer: QuestionAnswer
) {
    val isCorrect: Boolean get() =
        when (val correctAnswer = question.correctAnswer) {
            is QuestionAnswer.Single -> {
                val userAnswer = (userAnswer as? QuestionAnswer.Single)?.answer ?: return false
                correctAnswer.answer.trim().equals(userAnswer.trim(), true)
            }
            is QuestionAnswer.Multiple -> {
                val userAnswers = (userAnswer as? QuestionAnswer.Multiple)?.answers ?: return false
                val formattedCorrectAnswers = correctAnswer.answers.map { it.trim().lowercase() }.toSet()
                val formattedUserAnswers = userAnswers.map { it.trim().lowercase() }.toSet()
                formattedUserAnswers == formattedCorrectAnswers
            }
        }
}

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Topic::class,
            parentColumns = ["topicId"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CustomQuiz::class,
            parentColumns = ["customQuizId"],
            childColumns = ["customQuizId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Attempt(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val attemptNumber: Int,
    val score: Int,
    val totalQuestions: Int,
    val start: Long,
    val end: Long,
    val topicId: Int? = null,
    val customQuizId: Int? = null,
    val questionAttempts: List<QuestionAttempt>
)