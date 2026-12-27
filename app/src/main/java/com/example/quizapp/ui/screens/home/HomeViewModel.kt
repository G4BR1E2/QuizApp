package com.example.quizapp.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.model.Attempt
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.repository.AttemptRepository
import com.example.quizapp.data.repository.TopicRepository
import com.example.quizapp.utils.getLongestStreakDays
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val topicRepository: TopicRepository,
    private val attemptRepository: AttemptRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        topicRepository.getTopicsWithQuestionCount(),
        attemptRepository.getAllAttempts()
    ) { topicsWithQuestionsCount, attempts ->

        val recTopic = topicsWithQuestionsCount.firstOrNull { item ->
                        item.questionCount > 0 &&
                        attempts.count { it.topicId == item.topic.id } == 0
        }?.topic ?: topicsWithQuestionsCount.filter { it.questionCount > 0 }.randomOrNull()?.topic
        val quizzesCompleted = attempts.count()
        val totalQuestions = attempts.sumOf { it.totalQuestions }
        val averageScorePercent =
            if (totalQuestions > 0) {
                attempts.sumOf { it.score }.toFloat() / attempts.sumOf { it.totalQuestions }.toFloat()
            } else 0f

        val streakDays = attempts.map { it.start }.getLongestStreakDays()

        val latestAttempt = attempts.maxByOrNull { it.id }
        val latestAttemptTopicName = topicsWithQuestionsCount.find {
            it.topic.id == latestAttempt?.topicId
        }?.topic?.name

        HomeUiState(
            recommendedTopic = recTopic,
            topicsCount = topicsWithQuestionsCount.count(),
            quizzesCompleted = quizzesCompleted,
            averageScorePercent = averageScorePercent,
            streakDays = streakDays,
            latestAttempt = latestAttempt,
            latestAttemptTopicName = latestAttemptTopicName
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )
}

data class HomeUiState(
    val recommendedTopic: Topic? = null,
    val topicsCount: Int = 0,
    val quizzesCompleted: Int = 0,
    val averageScorePercent: Float = 0.0f,
    val streakDays: Int = 0,
    val latestAttempt: Attempt? = null,
    val latestAttemptTopicName: String? = null
)