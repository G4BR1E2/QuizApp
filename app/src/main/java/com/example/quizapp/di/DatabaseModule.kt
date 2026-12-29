package com.example.quizapp.di

import android.content.Context
import com.example.quizapp.data.database.QuizDatabase
import com.example.quizapp.data.database.dao.AttemptDao
import com.example.quizapp.data.database.dao.CustomQuizDao
import com.example.quizapp.data.database.dao.QuestionDao
import com.example.quizapp.data.database.dao.TopicDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideQuizDatabase(@ApplicationContext context: Context): QuizDatabase =
        QuizDatabase.getDatabase(context)

    @Provides
    fun provideTopicDao(database: QuizDatabase): TopicDao = database.topicDao()

    @Provides
    fun provideQuestionDao(database: QuizDatabase): QuestionDao = database.questionDao()

    @Provides
    fun provideAttemptDao(database: QuizDatabase): AttemptDao = database.attemptDao()

    @Provides
    fun provideCustomQuizDao(database: QuizDatabase): CustomQuizDao = database.customQuizDao()
}