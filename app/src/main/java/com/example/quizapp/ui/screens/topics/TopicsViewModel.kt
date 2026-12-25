package com.example.quizapp.ui.screens.topics

import androidx.compose.ui.state.ToggleableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.model.TopicWithQuestionCount
import com.example.quizapp.data.repository.TopicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TopicsViewModel @Inject constructor(
    private val topicRepository: TopicRepository
) : ViewModel() {

    private val isEditMode = MutableStateFlow(false)
    private val selectedTopicIds = MutableStateFlow<Set<Int>>(emptySet())
    private val isOpenDeleteBatchDialog = MutableStateFlow(false)
    private val topicToDelete = MutableStateFlow<Topic?>(null)
    private val sortOption = MutableStateFlow<TopicSortOption?>(null)

    val uiState: StateFlow<TopicsUiState> = combine(
        topicRepository.getTopicsWithQuestionCount(),
        isEditMode,
        selectedTopicIds,
        combine(
                isOpenDeleteBatchDialog,
                topicToDelete
            ) { isOpenDeleteBatch, topicToDelete -> Pair(isOpenDeleteBatch, topicToDelete)},
        sortOption
    ) { topics, editMode, selectedIds, deleteState, sortOpt ->
        val sortedTopics =
            when (sortOption.value) {
                TopicSortOption.NAME_ASC -> topics.sortedBy { it.topic.name }
                TopicSortOption.NAME_DESC -> topics.sortedByDescending { it.topic.name }
                TopicSortOption.QUESTION_COUNT_ASC -> topics.sortedBy { it.questionCount }
                TopicSortOption.QUESTION_COUNT_DESC -> topics.sortedByDescending { it.questionCount }
                TopicSortOption.CREATION_DATE_OLDEST_FIRST -> topics.sortedBy { it.topic.id }
                TopicSortOption.CREATION_DATE_LATEST_FIRST -> topics.sortedByDescending { it.topic.id }
                null -> topics
            }

        val idsCount = sortedTopics.count { it.topic.id in selectedTopicIds.value }
        val triState = when (idsCount) {
            0 -> ToggleableState.Off
            sortedTopics.count() -> ToggleableState.On
            else -> ToggleableState.Indeterminate
        }
        TopicsUiState(
            topics = sortedTopics,
            isEditMode = editMode,
            sortOption = sortOpt,
            selectedTopicIds = selectedIds,
            isOpenDeleteBatchDialog = deleteState.first,
            topicToDelete = deleteState.second,
            triStateCheckboxState = triState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TopicsUiState()
    )

    fun getTopicNames(): String {
        return uiState.value.topics.filter { it.topic.id in selectedTopicIds.value }.joinToString {
            it.topic.name
        }
    }

    fun toggleEditMode(selectedTopicId: Int) {
        if (isEditMode.value) {
            exitEditMode()
        } else {
            selectedTopicIds.value = setOf(selectedTopicId)
            isEditMode.value = true
        }
    }

    fun selectSortOption(option: TopicSortOption) {
        sortOption.value = option
    }

    fun exitEditMode() {
        selectedTopicIds.value = emptySet()
        isEditMode.value = false
        isOpenDeleteBatchDialog.value = false
    }

    fun toggleTriStateCheckbox() {
        val displayedIds = uiState.value.topics.map { it.topic.id }
        val allSelected = displayedIds.all { it in selectedTopicIds.value }

        selectedTopicIds.update {
            if (allSelected) emptySet() else displayedIds.toSet()
        }
    }

    fun toggleTopicSelected(topicId: Int) {
        selectedTopicIds.update { current ->
            if (topicId in current) current - topicId else current + topicId
        }
    }

    fun requestBatchDelete() {
        isOpenDeleteBatchDialog.value = true
    }

    fun confirmBatchDelete() {
        viewModelScope.launch {
            topicRepository.deleteTopics(selectedTopicIds.value.toList())
            exitEditMode()
        }
    }

    fun dismissBatchDelete() {
        isOpenDeleteBatchDialog.value = false
    }

    fun confirmSingleDelete() {
        val topic = topicToDelete.value ?: return
        viewModelScope.launch {
            topicRepository.deleteTopic(topic)
        }
        topicToDelete.value = null
    }

    fun requestSingleDelete(topic: Topic) {
        topicToDelete.value = topic
    }

    fun dismissSingleDelete() {
        topicToDelete.value = null
    }
}

data class TopicsUiState(
    val topics: List<TopicWithQuestionCount> = emptyList(),
    val isEditMode: Boolean = false,
    val sortOption: TopicSortOption? = null,
    val selectedTopicIds: Set<Int> = emptySet(),
    val isOpenDeleteBatchDialog: Boolean = false,
    val topicToDelete: Topic? = null,
    val triStateCheckboxState: ToggleableState = ToggleableState.Off
)