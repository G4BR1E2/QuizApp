package com.example.quizapp.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.quizapp.data.model.CustomQuiz
import com.example.quizapp.data.model.CustomQuizQuestionCrossRef
import com.example.quizapp.data.model.CustomQuizWithQuestions
import kotlinx.coroutines.flow.Flow

data class CustomQuizSummary(
    val customQuizId: Int,
    val title: String,
    val description: String?,
    val questionCount: Int,
    val bestAttemptPercent: Int?
)

@Dao
interface CustomQuizDao {

    @Transaction
    @Query("SELECT * FROM CustomQuiz ORDER BY customQuizId ASC")
    fun getAllCustomQuizzesWithQuestions(): Flow<List<CustomQuizWithQuestions>>

    @Transaction
    @Query("SELECT * FROM CustomQuiz WHERE customQuizId = :customQuizId")
    fun getCustomQuizWithQuestionsById(customQuizId: Int): Flow<CustomQuizWithQuestions?>

    @Insert
    suspend fun insertCustomQuiz(customQuiz: CustomQuiz): Long

    @Update
    suspend fun updateCustomQuiz(customQuiz: CustomQuiz)

    @Delete
    suspend fun deleteCustomQuiz(customQuiz: CustomQuiz)

    @Query("DELETE FROM CustomQuiz WHERE CustomQuiz.customQuizId = :customQuizId")
    suspend fun deleteCustomQuizById(customQuizId: Int)

    @Insert
    suspend fun insertCrossRefs(crossRefs: List<CustomQuizQuestionCrossRef>)

    @Query("DELETE FROM CustomQuizQuestionCrossRef WHERE customQuizId = :customQuizId")
    fun deleteCrossRefsForQuiz(customQuizId: Int)

    @Transaction
    suspend fun insertCustomQuizWithQuestions(customQuiz: CustomQuiz, questionIds: Set<Int>) {
        val quizId = insertCustomQuiz(customQuiz).toInt()
        val crossRefs = questionIds.map { questionId ->
            CustomQuizQuestionCrossRef(
                customQuizId = quizId,
                questionId = questionId
            )
        }
        insertCrossRefs(crossRefs)
    }

    @Transaction
    suspend fun updateCustomQuizWithQuestions(customQuiz: CustomQuiz, questionIds: Set<Int>) {
        updateCustomQuiz(customQuiz)
        deleteCrossRefsForQuiz(customQuiz.customQuizId)
        val crossRefs = questionIds.map { questionId ->
            CustomQuizQuestionCrossRef(
                customQuizId = customQuiz.customQuizId,
                questionId = questionId
            )
        }
        insertCrossRefs(crossRefs)
    }

    @Query(
        """
        SELECT 
            CustomQuiz.customQuizId AS customQuizId,
            CustomQuiz.title AS title,
            CustomQuiz.description AS description,
            COUNT(DISTINCT CustomQuizQuestionCrossRef.questionId) AS questionCount,
            ROUND(MAX(CAST(Attempt.score AS FLOAT) / Attempt.totalQuestions * 100), 0) AS bestAttemptPercent
        FROM CustomQuiz
        LEFT JOIN CustomQuizQuestionCrossRef ON CustomQuiz.customQuizId = CustomQuizQuestionCrossRef.customQuizId
        LEFT JOIN Attempt ON CustomQuiz.customQuizId = Attempt.customQuizId
        GROUP BY CustomQuiz.customQuizId
        """
    )
    fun getCustomQuizSummaries(): Flow<List<CustomQuizSummary>>
}