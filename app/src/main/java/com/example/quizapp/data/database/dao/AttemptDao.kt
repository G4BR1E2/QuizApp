package com.example.quizapp.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.quizapp.data.model.Attempt
import kotlinx.coroutines.flow.Flow

data class AttemptStats(
    val quizzesCompleted: Int = 0,
    val totalQuestions: Int = 0,
    val totalScore: Int = 0
) {
    val averageScorePercent: Float
        get() = if (totalQuestions > 0)
            (totalScore.toFloat() / totalQuestions.toFloat()) * 100
        else 0f
}

data class AttemptDateBounds(
    val minDate: Long? = null,
    val maxDate: Long? = null
)

data class AttemptWithTitle(
    @Embedded val attempt: Attempt,
    val title: String
)

@Dao
interface AttemptDao {

    @Query(
        """
        SELECT Attempt.*, COALESCE(Topic.name, CustomQuiz.title) AS title FROM Attempt
        LEFT JOIN Topic ON Attempt.topicId = Topic.topicId
        LEFT JOIN CustomQuiz ON Attempt.customQuizId = CustomQuiz.customQuizId
        WHERE Attempt.id = :attemptId
        """
    )
    fun getAttemptWithTitleById(attemptId: Int): Flow<AttemptWithTitle?>

    @Query(
        """
        SELECT Attempt.*, COALESCE(Topic.name, CustomQuiz.title) AS title FROM Attempt
        LEFT JOIN Topic ON Attempt.topicId = Topic.topicId
        LEFT JOIN CustomQuiz ON Attempt.customQuizId = CustomQuiz.customQuizId
        ORDER BY Attempt.id DESC
        LIMIT 1
        """
    )
    fun getLatestAttemptWithTitle(): Flow<AttemptWithTitle?>

    @Query(
        """
        SELECT COUNT(*) AS quizzesCompleted,
        COALESCE(SUM(Attempt.totalQuestions), 0) AS totalQuestions,
        COALESCE(SUM(Attempt.score), 0) AS totalScore
        FROM Attempt
        """
    )
    fun getAttemptStats(): Flow<AttemptStats>

    @Query("SELECT Attempt.start FROM Attempt")
    fun getAllAttemptStartTimes(): Flow<List<Long>>

    @Query("SELECT MIN(Attempt.start) AS minDate, MAX(Attempt.`end`) AS maxDate FROM Attempt")
    fun getAttemptDateBounds(): Flow<AttemptDateBounds>

    @Query("SELECT * FROM Attempt ORDER BY id DESC")
    fun getAllAttempts(): Flow<List<Attempt>>

    @Query("SELECT COUNT(*) FROM Attempt WHERE topicId = :topicId")
    suspend fun getNumberOfAttemptsForTopic(topicId: Int): Int

    @Query("SELECT COUNT(*) FROM Attempt WHERE customQuizId = :customQuizId")
    suspend fun getNumberOfAttemptsForCustomQuiz(customQuizId: Int): Int

    @Query("SELECT * FROM Attempt WHERE id = :attemptId")
    fun getAttemptById(attemptId: Int): Flow<Attempt?>

    @Insert
    suspend fun insertAttempt(attempt: Attempt)

    @Update
    suspend fun updateAttempt(attempt: Attempt)

    @Delete
    suspend fun deleteAttempt(attempt: Attempt)

    @Query("DELETE FROM ATTEMPT WHERE id IN (:attemptIds)")
    suspend fun deleteAttempts(attemptIds: List<Int>)
}