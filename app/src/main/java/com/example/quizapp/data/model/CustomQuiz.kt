package com.example.quizapp.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation
import kotlinx.serialization.Serializable


data class CustomQuizWithQuestions(
    @Embedded
    val customQuiz: CustomQuiz,
    @Relation(
        parentColumn = "customQuizId",
        entityColumn = "questionId",
        associateBy = Junction(CustomQuizQuestionCrossRef::class)
    )
    val questions: List<Question>
)

@Entity(
    primaryKeys = ["customQuizId", "questionId"],
    foreignKeys = [
        ForeignKey(
            entity = CustomQuiz::class,
            parentColumns = ["customQuizId"],
            childColumns = ["customQuizId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = Question::class,
            parentColumns = ["questionId"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("questionId")]
)
data class CustomQuizQuestionCrossRef(
    val customQuizId: Int,
    val questionId: Int
)

@Serializable
data class QuizOptions(
    val shuffleQuestions: Boolean = false,
    val shuffleOptions: Boolean = false,
    val timeLimitSeconds: Int? = null
)

@Entity
data class CustomQuiz(
    @PrimaryKey(autoGenerate = true)
    val customQuizId: Int = 0,
    val title: String,
    val description: String?,
    @Embedded(prefix = "option_")
    val options: QuizOptions = QuizOptions()
)
