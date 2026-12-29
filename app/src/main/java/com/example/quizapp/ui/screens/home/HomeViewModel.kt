package com.example.quizapp.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.database.dao.AttemptWithTitle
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
        topicRepository.getTopicsWithStats(),
        attemptRepository.getAttemptStats(),
        attemptRepository.getAllAttemptStartTimes(),
        attemptRepository.getLatestAttemptWithTitle()
    ) { topicsWithStats, stats, startTimes, latestAttemptWithTitle ->

        val recQuiz = topicsWithStats.firstOrNull { item ->
                    item.questionCount > 0 &&
                    item.attemptCount == 0
        }?.topic ?: topicsWithStats.filter { it.questionCount > 0 }.randomOrNull()?.topic

        HomeUiState(
            recommendedQuiz = recQuiz,
            topicsCount = topicsWithStats.count(),
            quizzesCompleted = stats.quizzesCompleted,
            averageScorePercent = stats.averageScorePercent,
            streakDays = startTimes.getLongestStreakDays(),
            latestAttemptWithTitle = latestAttemptWithTitle,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )
}

data class HomeUiState(
    val recommendedQuiz: Topic? = null,
    val topicsCount: Int = 0,
    val quizzesCompleted: Int = 0,
    val averageScorePercent: Float = 0.0f,
    val streakDays: Int = 0,
    val latestAttemptWithTitle: AttemptWithTitle? = null,
)