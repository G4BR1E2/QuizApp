package com.example.quizapp.ui.screens.quiz.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.database.dao.AttemptDateBounds
import com.example.quizapp.data.model.Attempt
import com.example.quizapp.data.model.CustomQuizWithQuestions
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.model.TopicWithQuestionCount
import com.example.quizapp.data.repository.AttemptRepository
import com.example.quizapp.data.repository.CustomQuizRepository
import com.example.quizapp.data.repository.QuestionRepository
import com.example.quizapp.data.repository.TopicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

fun List<QuizItem>.applyFilters(quizTypeFilter: QuizTypeFilter): List<QuizItem> {
    return when (quizTypeFilter) {
        QuizTypeFilter.ALL -> this
        QuizTypeFilter.TOPIC -> this.filter {
            when (it) {
                is QuizItem.CustomQuizItem -> false
                is QuizItem.TopicQuiz -> true
            }
        }
        QuizTypeFilter.CUSTOM_QUIZ -> this.filter {
            when (it) {
                is QuizItem.CustomQuizItem -> true
                is QuizItem.TopicQuiz -> false
            }
        }
    }
}

@HiltViewModel
class QuizOverviewViewModel @Inject constructor(
    private val topicRepository: TopicRepository,
    private val questionRepository: QuestionRepository,
    private val attemptRepository: AttemptRepository,
    private val customQuizRepository: CustomQuizRepository
) : ViewModel() {

    private data class FilterState(
        val selectedTab: QuizTab = QuizTab.CHOOSE_QUIZ_TOPIC,
        val attemptFilters: AttemptFilters = AttemptFilters(),
        val selectedQuizTypeFilter: QuizTypeFilter = QuizTypeFilter.ALL
    )

    private data class RepositoryData(
        val topicsWithQuestionCount: List<TopicWithQuestionCount>,
        val customQuizzes: List<CustomQuizWithQuestions>,
        val questions: List<Question>,
        val allAttempts: List<Attempt>,
        val dateBounds: AttemptDateBounds
    )

    private val attemptSortOption = MutableStateFlow(AttemptSortOption.START_TIME_DESC)
    private val filters = MutableStateFlow(FilterState())
    private val customQuizIdToDelete: MutableStateFlow<Int?> = MutableStateFlow(null)

    private val repositoryData = combine(
        topicRepository.getTopicsWithQuestionCount(),
        customQuizRepository.getAllCustomQuizzesWithQuestions(),
        questionRepository.getAllQuestions(),
        attemptRepository.getAllAttempts(),
        attemptRepository.getAttemptDateBounds()
    ) { topicsWithCount, customQuizzes, questions, attempts, dateBounds ->
        RepositoryData(
            topicsWithCount,
            customQuizzes,
            questions,
            attempts,
            dateBounds
        )
    }

    private val quizzes: Flow<List<QuizItem>> = combine(
        topicRepository.getTopicQuizSummaries(),
        customQuizRepository.getCustomQuizSummaries()
    ) { topicSummaries, customQuizSummaries ->
        val topicQuizItems = topicSummaries.map { item ->
            QuizItem.TopicQuiz(
                topicId = item.topicId,
                title = item.title,
                description = item.description,
                questionCount = item.questionCount,
                bestAttemptPercent = item.bestAttemptPercent
            )
        }

        val customQuizItems = customQuizSummaries.map { item ->
            QuizItem.CustomQuizItem(
                customQuizId = item.customQuizId,
                title = item.title,
                description = item.description,
                questionCount = item.questionCount,
                bestAttemptPercent = item.bestAttemptPercent
            )
        }

        topicQuizItems + customQuizItems
    }

    val uiState: StateFlow<QuizOverviewUiState> = combine(
        repositoryData,
        attemptSortOption,
        quizzes,
        filters,
        customQuizIdToDelete
    ) { repoData, sortOpt, quizzes, filters, quizToDelete ->

        val filteredAndSortedAttempts = repoData.allAttempts.applyFilters(filters.attemptFilters).applySortOption(sortOpt)
        val filteredQuizzes = quizzes.applyFilters(filters.selectedQuizTypeFilter)

        QuizOverviewUiState(
            selectedTab = filters.selectedTab,
            topics = repoData.topicsWithQuestionCount.map { it.topic },
            quizzes = filteredQuizzes,
            quizzesCount = quizzes.count(),
            questions = repoData.questions,
            allAttempts = repoData.allAttempts,
            filteredAttempts = filteredAndSortedAttempts,
            attemptFilters = filters.attemptFilters,
            attemptSortOption = sortOpt,
            earliestAttemptDate = repoData.dateBounds.minDate,
            latestAttemptDate = repoData.dateBounds.maxDate,
            selectedQuizFilter = filters.selectedQuizTypeFilter,
            customQuizIdToDelete = quizToDelete
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QuizOverviewUiState()
    )

    fun updateQuizFilters(quizTypeFilter: QuizTypeFilter) {
        filters.update { it.copy(selectedQuizTypeFilter = quizTypeFilter) }
    }

    fun selectTab(tab: QuizTab) {
        filters.update { it.copy(selectedTab = tab) }
    }

    fun updateAttemptFilters(updatedFilters: AttemptFilters) {
        filters.update { it.copy(attemptFilters = updatedFilters) }
    }

    fun selectSortOption(sortOption: AttemptSortOption) {
        attemptSortOption.value = sortOption
    }

    fun confirmSingleDelete() {
        val customQuizId = customQuizIdToDelete.value ?: return
        viewModelScope.launch {
            customQuizRepository.deleteCustomQuizById(customQuizId)
        }
        customQuizIdToDelete.value = null
    }

    fun requestSingleDelete(customQuizId: Int) {
        customQuizIdToDelete.value = customQuizId
    }

    fun dismissSingleDelete() {
        customQuizIdToDelete.value = null
    }
}

data class QuizOverviewUiState(
    val selectedTab: QuizTab = QuizTab.CHOOSE_QUIZ_TOPIC,
    val quizzes: List<QuizItem> = emptyList(),
    val quizzesCount: Int = 0,
    val topics: List<Topic> = emptyList(),
    val questions: List<Question> = emptyList(),
    val allAttempts: List<Attempt> = emptyList(),
    val filteredAttempts: List<Attempt> = emptyList(),
    val attemptFilters: AttemptFilters = AttemptFilters(),
    val attemptSortOption: AttemptSortOption = AttemptSortOption.START_TIME_DESC,
    val earliestAttemptDate: Long? = null,
    val latestAttemptDate: Long? = null,
    val selectedQuizFilter: QuizTypeFilter = QuizTypeFilter.ALL,
    val customQuizIdToDelete: Int? = null
)

sealed interface QuizItem {
    val key: String
    val title: String
    val description: String?
    val questionCount: Int
    val bestAttemptPercent: Int?

    data class TopicQuiz(
        val topicId: Int,
        override val title: String,
        override val description: String?,
        override val questionCount: Int,
        override val bestAttemptPercent: Int?
    ) : QuizItem {
        override val key: String = "topic_$topicId"
    }

    data class CustomQuizItem(
        val customQuizId: Int,
        override val title: String,
        override val description: String?,
        override val questionCount: Int,
        override val bestAttemptPercent: Int?,
    ) : QuizItem {
        override val key: String = "custom_$customQuizId"
    }
}