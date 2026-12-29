package com.example.quizapp.ui.screens.quiz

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
import javax.inject.Inject

@HiltViewModel
class QuizOverviewViewModel @Inject constructor(
    private val topicRepository: TopicRepository,
    private val questionRepository: QuestionRepository,
    private val attemptRepository: AttemptRepository,
    private val customQuizRepository: CustomQuizRepository
) : ViewModel() {

    private val selectedTab = MutableStateFlow(QuizTab.CHOOSE_QUIZ_TOPIC)
    private val attemptFilters = MutableStateFlow(AttemptFilters())
    private val attemptSortOption = MutableStateFlow(AttemptSortOption.START_TIME_DESC)

    private data class RepositoryData(
        val topicsWithQuestionCount: List<TopicWithQuestionCount>,
        val customQuizzes: List<CustomQuizWithQuestions>,
        val questions: List<Question>,
        val allAttempts: List<Attempt>,
        val dateBounds: AttemptDateBounds
    )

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
        selectedTab,
        attemptFilters,
        attemptSortOption,
        quizzes
    ) { repoData, tab, filters, sortOpt, quizzes ->

        val filteredAndSortedAttempts = repoData.allAttempts.applyFilters(filters).applySortOption(sortOpt)

        QuizOverviewUiState(
            selectedTab = tab,
            topics = repoData.topicsWithQuestionCount.map { it.topic },
            quizzes = quizzes,
            questions = repoData.questions,
            allAttempts = repoData.allAttempts,
            filteredAttempts = filteredAndSortedAttempts,
            attemptFilters = filters,
            attemptSortOption = sortOpt,
            earliestAttemptDate = repoData.dateBounds.minDate,
            latestAttemptDate = repoData.dateBounds.maxDate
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
    val quizzes: List<QuizItem> = emptyList(),
    val topics: List<Topic> = emptyList(),
    val questions: List<Question> = emptyList(),
    val allAttempts: List<Attempt> = emptyList(),
    val filteredAttempts: List<Attempt> = emptyList(),
    val attemptFilters: AttemptFilters = AttemptFilters(),
    val attemptSortOption: AttemptSortOption = AttemptSortOption.START_TIME_DESC,
    val earliestAttemptDate: Long? = null,
    val latestAttemptDate: Long? = null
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