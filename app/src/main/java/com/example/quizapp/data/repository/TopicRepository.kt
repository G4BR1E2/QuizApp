package com.example.quizapp.data.repository

import com.example.quizapp.data.database.dao.TopicDao
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.model.TopicWithQuestionCount
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface TopicRepository {
    fun getAllTopics(): Flow<List<Topic>>
    fun getTopicById(id: Int): Flow<Topic?>
    fun getTopicsWithQuestionCount(): Flow<List<TopicWithQuestionCount>>
    suspend fun insertTopic(topic: Topic)
    suspend fun updateTopic(topic: Topic)
    suspend fun deleteTopic(topic: Topic)
    suspend fun deleteTopics(ids: List<Int>)
}

class DefaultTopicRepository @Inject constructor(
    private val topicDao: TopicDao
) : TopicRepository {
    override fun getAllTopics(): Flow<List<Topic>> = topicDao.getAllTopics()

    override fun getTopicById(id: Int): Flow<Topic?> = topicDao.getTopicById(id)

    override fun getTopicsWithQuestionCount(): Flow<List<TopicWithQuestionCount>> = topicDao.getTopicsWithQuestionCount()

    override suspend fun insertTopic(topic: Topic) = topicDao.insertTopic(topic)

    override suspend fun updateTopic(topic: Topic) = topicDao.updateTopic(topic)

    override suspend fun deleteTopic(topic: Topic) = topicDao.deleteTopic(topic)

    override suspend fun deleteTopics(ids: List<Int>) = topicDao.deleteTopics(ids)
}