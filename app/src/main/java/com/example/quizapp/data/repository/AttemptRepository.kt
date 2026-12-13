package com.example.quizapp.data.repository

import com.example.quizapp.data.database.dao.AttemptDao
import com.example.quizapp.data.model.Attempt
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface AttemptRepository {
    fun getAllAttempts(): Flow<List<Attempt>>
    suspend fun getNumberOfAttempts(topicId: Int): Int
    fun getAttemptById(id: Int): Flow<Attempt?>
    suspend fun insertAttempt(attempt: Attempt)
    suspend fun updateAttempt(attempt: Attempt)
    suspend fun deleteAttempt(attempt: Attempt)
    suspend fun deleteAttempts(ids: List<Int>)
}

class DefaultAttemptRepository @Inject constructor(
    private val attemptDao: AttemptDao
) : AttemptRepository {
    override fun getAllAttempts(): Flow<List<Attempt>> = attemptDao.getAllAttempts()

    override suspend fun getNumberOfAttempts(topicId: Int): Int = attemptDao.getNumberOfAttempts(topicId)

    override fun getAttemptById(id: Int): Flow<Attempt?> = attemptDao.getAttemptById(id)

    override suspend fun insertAttempt(attempt: Attempt) = attemptDao.insertAttempt(attempt)

    override suspend fun updateAttempt(attempt: Attempt) = attemptDao.updateAttempt(attempt)

    override suspend fun deleteAttempt(attempt: Attempt) = attemptDao.deleteAttempt(attempt)

    override suspend fun deleteAttempts(ids: List<Int>) = attemptDao.deleteAttempts(ids)

}