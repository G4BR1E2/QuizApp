package com.example.quizapp.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.model.TopicWithQuestionCount
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {
    @Query("SELECT * FROM Topic ORDER BY id ASC")
    fun getAllTopics(): Flow<List<Topic>>

    @Query("SELECT * FROM Topic WHERE id = :topicId")
    fun getTopicById(topicId: Int): Flow<Topic?>

    @Insert
    suspend fun insertTopic(topic: Topic)

    @Update
    suspend fun updateTopic(topic: Topic)

    @Delete
    suspend fun deleteTopic(topic: Topic)

    @Query("DELETE FROM Topic WHERE id IN (:topicIds)")
    suspend fun deleteTopics(topicIds: List<Int>)

    @Query(
        """
        SELECT Topic.*, COUNT(Question.id) AS questionCount FROM Topic
        LEFT JOIN Question ON Topic.id = Question.topicId
        GROUP BY Topic.id
        ORDER BY Topic.id ASC
        """
    )
    fun getTopicsWithQuestionCount(): Flow<List<TopicWithQuestionCount>>
}