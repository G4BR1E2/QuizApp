package com.example.quizapp.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.model.Attempt
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.repository.AttemptRepository
import com.example.quizapp.data.repository.QuestionRepository
import com.example.quizapp.data.repository.TopicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class QuizOverviewViewModel @Inject constructor(
    private val topicRepository: TopicRepository,
    private val questionRepository: QuestionRepository,
    private val attemptRepository: AttemptRepository
) : ViewModel() {

    private val selectedTab = MutableStateFlow(QuizTab.CHOOSE_QUIZ_TOPIC)
    private val attemptFilters = MutableStateFlow(AttemptFilters())
    private val attemptSortOption = MutableStateFlow(AttemptSortOption.START_TIME_DESC)

    val uiState: StateFlow<QuizOverviewUiState> = combine(
        topicRepository.getAllTopics(),
        questionRepository.getAllQuestions(),
        attemptRepository.getAllAttempts(),
        combine(selectedTab, attemptFilters, attemptSortOption) {
            tab, filters, sortOpt -> Triple(tab, filters, sortOpt)
        }
    ) { topics, questions, attempts, [tab, filters, sortOpt] ->
        val filteredAndSortedAttempts = attempts.applyFilters(filters).let { list ->
            when (sortOpt) {
                AttemptSortOption.SCORE_ASC -> list.sortedBy { it.score.toFloat() / it.totalQuestions.toFloat() }
                AttemptSortOption.SCORE_DESC -> list.sortedByDescending { it.score.toFloat() / it.totalQuestions.toFloat() }
                AttemptSortOption.START_TIME_ASC -> list.sortedBy { it.start }
                AttemptSortOption.START_TIME_DESC -> list.sortedByDescending { it.start }
                AttemptSortOption.TOTAL_TIME_ASC -> list.sortedBy { it.end - it.start }
                AttemptSortOption.TOTAL_TIME_DESC -> list.sortedByDescending { it.end - it.start }
            }
        }
        QuizOverviewUiState(
            selectedTab = tab,
            topics = topics,
            questions = questions,
            allAttempts = attempts,
            filteredAttempts = filteredAndSortedAttempts,
            attemptFilters = filters,
            attemptSortOption = sortOpt,
            earliestAttemptDate = attempts.minOfOrNull { it.start },
            latestAttemptDate = attempts.maxOfOrNull { it.end }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QuizOverviewUiState()
    )

    fun selectTab(tab: QuizTab) {
        selectedTab.value = tab
    }

    fun updateFilters(updatedFilters: AttemptFilters) {
        attemptFilters.value = updatedFilters
    }

    fun selectSortOption(sortOption: AttemptSortOption) {
        attemptSortOption.value = sortOption
    }
}

data class QuizOverviewUiState(
    val selectedTab: QuizTab = QuizTab.CHOOSE_QUIZ_TOPIC,
    val topics: List<Topic> = emptyList(),
    val questions: List<Question> = emptyList(),
    val allAttempts: List<Attempt> = emptyList(),
    val filteredAttempts: List<Attempt> = emptyList(),
    val attemptFilters: AttemptFilters = AttemptFilters(),
    val attemptSortOption: AttemptSortOption = AttemptSortOption.START_TIME_DESC,
    val earliestAttemptDate: Long? = null,
    val latestAttemptDate: Long? = null
)