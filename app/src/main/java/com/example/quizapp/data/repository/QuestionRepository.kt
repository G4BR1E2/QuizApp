package com.example.quizapp.data.repository

import com.example.quizapp.data.database.dao.QuestionDao
import com.example.quizapp.data.model.Question
import com.example.quizapp.ui.screens.topicQuestions.QuestionSortOption
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface QuestionRepository {
    fun getAllQuestions(): Flow<List<Question>>
    fun getQuestionsForTopic(topicId: Int, sortOption: QuestionSortOption = QuestionSortOption.LATEST_FIRST): Flow<List<Question>>
    fun getQuestionById(id: Int): Flow<Question?>
    suspend fun insertQuestion(question: Question)
    suspend fun updateQuestion(question: Question)
    suspend fun deleteQuestion(question: Question)
    suspend fun deleteQuestions(ids: List<Int>)
}

class DefaultQuestionRepository @Inject constructor(
    private val questionDao: QuestionDao
) : QuestionRepository {
    override fun getAllQuestions(): Flow<List<Question>> = questionDao.getAllQuestions()

    override fun getQuestionsForTopic(
        topicId: Int,
        sortOption: QuestionSortOption
    ): Flow<List<Question>> = questionDao.getQuestionsForTopic(topicId, sortOption)

    override fun getQuestionById(id: Int): Flow<Question?> = questionDao.getQuestionById(id)

    override suspend fun insertQuestion(question: Question) = questionDao.insertQuestion(question)

    override suspend fun updateQuestion(question: Question) = questionDao.updateQuestion(question)

    override suspend fun deleteQuestion(question: Question) = questionDao.deleteQuestion(question)

    override suspend fun deleteQuestions(ids: List<Int>) = questionDao.deleteQuestions(ids)
}