package com.example.quizapp.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation
import kotlinx.serialization.Serializable
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

enum class TimeLimitMode(val label: String) {
    NONE("No time limit"),
    WHOLE_QUIZ("Total quiz time"),
    PER_QUESTION("Time per question")
}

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
    val timeLimitMode: TimeLimitMode = TimeLimitMode.NONE,
    val timeLimitSeconds: Int? = null,
    val allowBackNavigation: Boolean = true
) {
    val timeLimit: Duration? get() = timeLimitSeconds?.seconds
}

@Entity
data class CustomQuiz(
    @PrimaryKey(autoGenerate = true)
    val customQuizId: Int = 0,
    val title: String,
    val description: String?,
    @Embedded(prefix = "option_")
    val options: QuizOptions = QuizOptions()
)
