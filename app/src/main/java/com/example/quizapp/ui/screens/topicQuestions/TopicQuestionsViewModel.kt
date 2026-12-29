package com.example.quizapp.ui.screens.topicQuestions

import android.os.Parcelable
import androidx.compose.ui.state.ToggleableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.QuestionType
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.repository.QuestionRepository
import com.example.quizapp.data.repository.TopicRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize

@Parcelize
data class QuestionFilters(
    val selectedQuestionTypes: Set<QuestionType> = emptySet()
) : Parcelable {
    val hasFilters: Boolean get() = selectedQuestionTypes.isNotEmpty()
}

fun List<Question>.applyQuestionFilters(filters: QuestionFilters): List<Question> {
    return if (filters.hasFilters) this.filter {
        it.type in filters.selectedQuestionTypes
    } else this
}

enum class QuestionSortOption(val text: String) {
    ASC("Ascending (A-Z)"),
    DESC("Descending (Z-A)"),
    LATEST_FIRST("Latest first"),
    OLDEST_FIRST("Oldest first")
}

@HiltViewModel(assistedFactory = TopicQuestionsViewModel.Factory::class)
class TopicQuestionsViewModel @AssistedInject constructor(
    @Assisted val topicId: Int,
    topicRepository: TopicRepository,
    private val questionRepository: QuestionRepository
) : ViewModel() {

    private val filters = MutableStateFlow(QuestionFilters())
    private val sortOption = MutableStateFlow(QuestionSortOption.LATEST_FIRST)
    private val isEditMode = MutableStateFlow(false)
    private val questionToDelete = MutableStateFlow<Question?>(null)
    private val selectedQuestionIds = MutableStateFlow<Set<Int>>(emptySet())
    private val isOpenDeleteBatchDialog = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val sortedTopicQuestionsFlow = sortOption.flatMapLatest { option ->
        questionRepository.getQuestionsForTopic(topicId, option)
    }

    private data class EditState(
        val isEditMode: Boolean,
        val questionToDelete: Question?,
        val selectedQuestionIds: Set<Int>,
        val isOpenDeleteBatchDialog: Boolean,
    )

    val uiState: StateFlow<TopicQuestionsUiState> = combine(
        topicRepository.getTopicById(topicId),
        sortedTopicQuestionsFlow,
        filters,
        sortOption,
        combine(
            isEditMode,
            questionToDelete,
            selectedQuestionIds,
            isOpenDeleteBatchDialog,
        ) { isEdit, question, selectedIds, isOpenBatch ->
            EditState(
                isEditMode = isEdit,
                questionToDelete = question,
                selectedQuestionIds = selectedIds,
                isOpenDeleteBatchDialog = isOpenBatch,
            )
        }
    ) { topic, questions, filters, sortOpt, editState ->

        val filteredQuestions = questions.applyQuestionFilters(filters)

        val idsCount = filteredQuestions.count { it.questionId in selectedQuestionIds.value }
        val triStateCheckboxState = when (idsCount) {
            0 -> ToggleableState.Off
            filteredQuestions.count() -> ToggleableState.On
            else -> ToggleableState.Indeterminate
        }

        TopicQuestionsUiState(
            topic = topic,
            displayedQuestions = filteredQuestions,
            questionCount = questions.count(),
            filters = filters,
            sortOption = sortOpt,
            isEditMode = editState.isEditMode,
            selectedQuestionIds = editState.selectedQuestionIds,
            questionToDelete = editState.questionToDelete,
            isOpenDeleteBatchDialog = editState.isOpenDeleteBatchDialog,
            triStateCheckboxState = triStateCheckboxState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TopicQuestionsUiState()
    )

    @AssistedFactory
    interface Factory {
        fun create(topicId: Int): TopicQuestionsViewModel
    }

    fun toggleEditMode(questionId: Int) {
        if (isEditMode.value) {
            exitEditMode()
        } else {
            isEditMode.value = true
            selectedQuestionIds.value = setOf(questionId)
        }
    }

    fun toggleTriStateCheckbox() {
        val displayedIds = uiState.value.displayedQuestions.map { it.questionId }
        val allSelected = displayedIds.all { it in selectedQuestionIds.value }

        selectedQuestionIds.update {
            if (allSelected) emptySet() else displayedIds.toSet()
        }
    }

    fun toggleQuestionSelection(questionId: Int) {
        selectedQuestionIds.update { questionIds ->
            if (questionId in questionIds) questionIds.minus(questionId) else questionIds.plus(questionId)
        }
    }

    fun exitEditMode() {
        isEditMode.value = false
        selectedQuestionIds.value = emptySet()
        isOpenDeleteBatchDialog.value = false
    }

    fun selectSortOption(option: QuestionSortOption) {
        sortOption.value = option
    }

    fun requestBatchDelete() {
        isOpenDeleteBatchDialog.value = true
    }

    fun dismissBatchDelete() {
        isOpenDeleteBatchDialog.value = false
    }

    fun confirmBatchDelete() {
        val questionIds = selectedQuestionIds.value.toList()
        if (questionIds.isEmpty()) return
        viewModelScope.launch {
            questionRepository.deleteQuestions(questionIds)
            exitEditMode()
        }
    }

    fun requestSingleDelete(question: Question) {
        questionToDelete.value = question
    }

    fun dismissSingleDelete() {
        questionToDelete.value = null
    }

    fun confirmSingleDelete() {
        val question = questionToDelete.value ?: return
        viewModelScope.launch {
            questionRepository.deleteQuestion(question)
            questionToDelete.value = null
        }
    }

    fun updateFilters(updatedFilters: QuestionFilters) {
        filters.value = updatedFilters
    }

    fun clearFilters() {
        filters.value = QuestionFilters()
    }
}

data class TopicQuestionsUiState(
    val topic: Topic? = null,
    val displayedQuestions: List<Question> = emptyList(),
    val questionCount: Int = 0,
    val filters: QuestionFilters = QuestionFilters(),
    val sortOption: QuestionSortOption = QuestionSortOption.LATEST_FIRST,
    val isEditMode: Boolean = false,
    val selectedQuestionIds: Set<Int> = emptySet(),
    val questionToDelete: Question? = null,
    val isOpenDeleteBatchDialog: Boolean = false,
    val triStateCheckboxState: ToggleableState = ToggleableState.Off
)