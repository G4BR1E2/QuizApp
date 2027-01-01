package com.example.quizapp.data.repository

import com.example.quizapp.data.database.dao.CustomQuizDao
import com.example.quizapp.data.database.dao.CustomQuizSummary
import com.example.quizapp.data.model.CustomQuiz
import com.example.quizapp.data.model.CustomQuizQuestionCrossRef
import com.example.quizapp.data.model.CustomQuizWithQuestions
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface CustomQuizRepository {
    suspend fun deleteCustomQuizById(customQuizId: Int)
    fun getCustomQuizSummaries(): Flow<List<CustomQuizSummary>>
    fun getAllCustomQuizzesWithQuestions(): Flow<List<CustomQuizWithQuestions>>
    fun getCustomQuizWithQuestionsById(customQuizId: Int): Flow<CustomQuizWithQuestions?>
    suspend fun insertCustomQuiz(customQuiz: CustomQuiz): Long
    suspend fun updateCustomQuiz(customQuiz: CustomQuiz)
    suspend fun deleteCustomQuiz(customQuiz: CustomQuiz)
    suspend fun insertCrossRefs(crossRefs: List<CustomQuizQuestionCrossRef>)
    suspend fun insertCustomQuizWithQuestions(customQuiz: CustomQuiz, questionIds: Set<Int>)
    suspend fun updateCustomQuizWithQuestions(customQuiz: CustomQuiz, questionIds: Set<Int>)
}

class DefaultCustomQuizRepository @Inject constructor(
    private val customQuizDao: CustomQuizDao
) : CustomQuizRepository {
    override suspend fun deleteCustomQuizById(customQuizId: Int) = customQuizDao.deleteCustomQuizById(customQuizId)

    override fun getCustomQuizSummaries(): Flow<List<CustomQuizSummary>> = customQuizDao.getCustomQuizSummaries()

    override fun getAllCustomQuizzesWithQuestions(): Flow<List<CustomQuizWithQuestions>> = customQuizDao.getAllCustomQuizzesWithQuestions()

    override fun getCustomQuizWithQuestionsById(customQuizId: Int): Flow<CustomQuizWithQuestions?> = customQuizDao.getCustomQuizWithQuestionsById(customQuizId)

    override suspend fun insertCustomQuiz(customQuiz: CustomQuiz): Long = customQuizDao.insertCustomQuiz(customQuiz)

    override suspend fun updateCustomQuiz(customQuiz: CustomQuiz) = customQuizDao.updateCustomQuiz(customQuiz)

    override suspend fun deleteCustomQuiz(customQuiz: CustomQuiz) = customQuizDao.deleteCustomQuiz(customQuiz)

    override suspend fun insertCrossRefs(crossRefs: List<CustomQuizQuestionCrossRef>) = customQuizDao.insertCrossRefs(crossRefs)

    override suspend fun insertCustomQuizWithQuestions(
        customQuiz: CustomQuiz,
        questionIds: Set<Int>
    ) = customQuizDao.insertCustomQuizWithQuestions(customQuiz = customQuiz, questionIds = questionIds)

    override suspend fun updateCustomQuizWithQuestions(
        customQuiz: CustomQuiz,
        questionIds: Set<Int>
    ) = customQuizDao.updateCustomQuizWithQuestions(customQuiz = customQuiz, questionIds = questionIds)
}