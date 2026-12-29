package com.example.quizapp.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.model.TopicWithQuestionCount
import com.example.quizapp.ui.screens.quiz.AttemptSortOption
import com.example.quizapp.ui.screens.topics.TopicSortOption
import kotlinx.coroutines.flow.Flow

data class TopicWithStats(
    @Embedded val topic: Topic,
    val questionCount: Int,
    val attemptCount: Int
)

data class TopicQuizSummary(
    val topicId: Int,
    val title: String,
    val description: String?,
    val questionCount: Int,
    val bestAttemptPercent: Int?
)

@Dao
interface TopicDao {
    @Query("SELECT * FROM Topic ORDER BY topicId ASC")
    fun getAllTopics(): Flow<List<Topic>>

    @Query("SELECT * FROM Topic WHERE topicId = :topicId")
    fun getTopicById(topicId: Int): Flow<Topic?>

    @Insert
    suspend fun insertTopic(topic: Topic)

    @Update
    suspend fun updateTopic(topic: Topic)

    @Delete
    suspend fun deleteTopic(topic: Topic)

    @Query("DELETE FROM Topic WHERE topicId IN (:topicIds)")
    suspend fun deleteTopics(topicIds: List<Int>)

    @Query(
        """
        SELECT 
            Topic.topicId AS topicId,
            Topic.name AS title,
            Topic.description AS description,
            COUNT(DISTINCT Question.questionId) AS questionCount,
            ROUND(MAX(CAST(Attempt.score AS FLOAT) / Attempt.totalQuestions * 100), 0) AS bestAttemptPercent
        FROM Topic 
        INNER JOIN Question ON Topic.topicId = Question.topicId
        INNER JOIN Attempt ON Topic.topicId = Attempt.topicId
        GROUP BY Topic.topicId
        """
    )
    fun getTopicQuizSummaries(): Flow<List<TopicQuizSummary>>

    @Query(
        """
        SELECT Topic.*, COUNT(DISTINCT Question.questionId) AS questionCount FROM Topic
        LEFT JOIN Question ON Topic.topicId = Question.topicId
        GROUP BY Topic.topicId
        ORDER BY
            CASE WHEN :sortOption = 'NAME_ASC' THEN Topic.name END ASC,
            CASE WHEN :sortOption = 'NAME_DESC' THEN Topic.name END DESC,
            CASE WHEN :sortOption = 'QUESTION_COUNT_ASC' THEN COUNT(DISTINCT Question.questionId) END ASC,
            CASE WHEN :sortOption = 'QUESTION_COUNT_DESC' THEN COUNT(DISTINCT Question.questionId) END DESC,
            CASE WHEN :sortOption = 'LATEST_FIRST' THEN Topic.topicId END DESC,
            CASE WHEN :sortOption = 'OLDEST_FIRST' THEN Topic.topicId END ASC
            
        """
    )
    fun getTopicsWithQuestionCount(sortOption: TopicSortOption = TopicSortOption.LATEST_FIRST): Flow<List<TopicWithQuestionCount>>

    @Query(
        """
        SELECT 
            Topic.*,
            COUNT(DISTINCT Question.questionId) AS questionCount,
            COUNT(DISTINCT Attempt.id) AS attemptCount
        FROM Topic
        LEFT JOIN Question ON Topic.topicId = Question.topicId
        LEFT JOIN Attempt ON Topic.topicId = Attempt.topicId
        GROUP BY Topic.topicId
        """
    )
    fun getTopicsWithStats(): Flow<List<TopicWithStats>>
}