package com.example.quizapp.ui.screens.topics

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

    val uiState: StateFlow<TopicsUiState> = combine(
        topicRepository.getTopicsWithQuestionCount(),
        isEditMode,
        selectedTopicIds,
        isOpenDeleteBatchDialog,
        topicToDelete
    ) { topics, editMode, selectedIds, deleteBatchOpen, topicToDelete ->
        TopicsUiState(
            topics = topics,
            isEditMode = editMode,
            selectedTopicIds = selectedIds,
            isOpenDeleteBatchDialog = deleteBatchOpen,
            topicToDelete = topicToDelete
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TopicsUiState()
    )

    fun enterEditMode(selectedTopicId: Int) {
        selectedTopicIds.value = setOf(selectedTopicId)
        isEditMode.value = true
    }

    fun exitEditMode() {
        selectedTopicIds.value = emptySet()
        isEditMode.value = false
    }

    fun toggleTopicSelected(topicId: Int) {
        selectedTopicIds.update { current ->
            if (topicId in current) current - topicId else current + topicId
        }
    }

    fun confirmBatchDelete() {
        viewModelScope.launch {
            topicRepository.deleteTopics(selectedTopicIds.value.toList())
            exitEditMode()
        }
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
    val selectedTopicIds: Set<Int> = emptySet(),
    val isOpenDeleteBatchDialog: Boolean = false,
    val topicToDelete: Topic? = null
)