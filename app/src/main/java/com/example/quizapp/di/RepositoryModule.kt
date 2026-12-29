package com.example.quizapp.di

import com.example.quizapp.data.repository.AttemptRepository
import com.example.quizapp.data.repository.CustomQuizRepository
import com.example.quizapp.data.repository.DefaultAttemptRepository
import com.example.quizapp.data.repository.DefaultCustomQuizRepository
import com.example.quizapp.data.repository.DefaultQuestionRepository
import com.example.quizapp.data.repository.DefaultTopicRepository
import com.example.quizapp.data.repository.QuestionRepository
import com.example.quizapp.data.repository.TopicRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindTopicRepository(impl: DefaultTopicRepository): TopicRepository

    @Binds
    @Singleton
    abstract fun bindQuestionRepository(impl: DefaultQuestionRepository): QuestionRepository

    @Binds
    @Singleton
    abstract fun bindAttemptRepository(impl: DefaultAttemptRepository): AttemptRepository

    @Binds
    @Singleton
    abstract fun bindCustomQuizRepository(impl: DefaultCustomQuizRepository): CustomQuizRepository
}