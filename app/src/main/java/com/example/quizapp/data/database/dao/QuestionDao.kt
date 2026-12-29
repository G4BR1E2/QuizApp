package com.example.quizapp.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.quizapp.data.model.Question
import com.example.quizapp.ui.screens.topicQuestions.QuestionSortOption
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT * FROM Question ORDER BY questionId DESC")
    fun getAllQuestions(): Flow<List<Question>>

    @Query(
        """
        SELECT * FROM Question
        WHERE topicId = :topicId
        ORDER BY
            CASE WHEN :sortOption = 'ASC' THEN Question.questionText END ASC,
            CASE WHEN :sortOption = 'DESC' THEN Question.questionText END DESC,
            CASE WHEN :sortOption = 'LATEST_FIRST' THEN Question.questionId END DESC,
            CASE WHEN :sortOption = 'OLDEST_FIRST' THEN Question.questionId END ASC
        """
    )
    fun getQuestionsForTopic(topicId: Int, sortOption: QuestionSortOption = QuestionSortOption.LATEST_FIRST): Flow<List<Question>>

    @Query("SELECT * FROM Question WHERE questionId = :questionId")
    fun getQuestionById(questionId: Int): Flow<Question?>

    @Query("DELETE FROM Question WHERE questionId IN (:questionIds)")
    suspend fun deleteQuestions(questionIds: List<Int>)

    @Insert
    suspend fun insertQuestion(question: Question)

    @Update
    suspend fun updateQuestion(question: Question)

    @Delete
    suspend fun deleteQuestion(question: Question)
}