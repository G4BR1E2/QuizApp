package com.example.quizapp.data.repository

import com.example.quizapp.data.database.dao.AttemptDao
import com.example.quizapp.data.database.dao.AttemptDateBounds
import com.example.quizapp.data.database.dao.AttemptStats
import com.example.quizapp.data.database.dao.AttemptWithTitle
import com.example.quizapp.data.model.Attempt
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface AttemptRepository {

    fun getAttemptWithTitleById(attemptId: Int): Flow<AttemptWithTitle?>
    fun getLatestAttemptWithTitle(): Flow<AttemptWithTitle?>
    fun getAttemptStats(): Flow<AttemptStats>
    fun getAllAttemptStartTimes(): Flow<List<Long>>
    fun getAttemptDateBounds(): Flow<AttemptDateBounds>
    fun getAllAttempts(): Flow<List<Attempt>>
    suspend fun getNumberOfAttemptsForTopic(topicId: Int): Int
    suspend fun getNumberOfAttemptsForCustomQuiz(customQuizId: Int): Int
    fun getAttemptById(id: Int): Flow<Attempt?>
    suspend fun insertAttempt(attempt: Attempt)
    suspend fun updateAttempt(attempt: Attempt)
    suspend fun deleteAttempt(attempt: Attempt)
    suspend fun deleteAttempts(ids: List<Int>)
}

class DefaultAttemptRepository @Inject constructor(
    private val attemptDao: AttemptDao
) : AttemptRepository {
    override fun getAttemptWithTitleById(attemptId: Int): Flow<AttemptWithTitle?> = attemptDao.getAttemptWithTitleById(attemptId)

    override fun getLatestAttemptWithTitle(): Flow<AttemptWithTitle?> = attemptDao.getLatestAttemptWithTitle()

    override fun getAttemptStats(): Flow<AttemptStats> = attemptDao.getAttemptStats()

    override fun getAllAttemptStartTimes(): Flow<List<Long>> = attemptDao.getAllAttemptStartTimes()

    override fun getAttemptDateBounds(): Flow<AttemptDateBounds> = attemptDao.getAttemptDateBounds()

    override fun getAllAttempts(): Flow<List<Attempt>> = attemptDao.getAllAttempts()

    override suspend fun getNumberOfAttemptsForTopic(topicId: Int): Int = attemptDao.getNumberOfAttemptsForTopic(topicId)

    override suspend fun getNumberOfAttemptsForCustomQuiz(customQuizId: Int): Int = attemptDao.getNumberOfAttemptsForCustomQuiz(customQuizId)

    override fun getAttemptById(id: Int): Flow<Attempt?> = attemptDao.getAttemptById(id)

    override suspend fun insertAttempt(attempt: Attempt) = attemptDao.insertAttempt(attempt)

    override suspend fun updateAttempt(attempt: Attempt) = attemptDao.updateAttempt(attempt)

    override suspend fun deleteAttempt(attempt: Attempt) = attemptDao.deleteAttempt(attempt)

    override suspend fun deleteAttempts(ids: List<Int>) = attemptDao.deleteAttempts(ids)

}