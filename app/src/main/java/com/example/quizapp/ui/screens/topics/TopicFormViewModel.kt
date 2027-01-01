package com.example.quizapp.ui.screens.topics

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.repository.TopicRepository
import com.example.quizapp.ui.screens.topics.components.TopicDialog
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = TopicFormViewModel.Factory::class)
class TopicFormViewModel @AssistedInject constructor(
    @Assisted private val topicId: Int?,
    private val topicRepository: TopicRepository
) : ViewModel() {

    val uiState: StateFlow<TopicFormUiState> =
        if (topicId == null) {
            flowOf(TopicFormUiState(isLoading = false, topic = null, isEditMode = false))
        } else {
            topicRepository.getTopicById(topicId).map { topic ->
                TopicFormUiState(isLoading = topic == null, topic = topic, isEditMode = true)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TopicFormUiState()
        )

    fun saveTopic(topic: Topic, onDone: () -> Unit) {
        viewModelScope.launch {
            if (topicId == null) {
                topicRepository.insertTopic(topic)
            } else {
                topicRepository.updateTopic(topic)
            }
            onDone()
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(topicId: Int?): TopicFormViewModel
    }
}

data class TopicFormUiState(
    val isLoading: Boolean = true,
    val topic: Topic? = null,
    val isEditMode: Boolean = false
)

@Composable
fun TopicForm(
    viewModel: TopicFormViewModel,
    onDismiss: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading) return

    TopicDialog(
        dialogHeader = {
            Text(
                text = if (uiState.isEditMode) "Edit topic" else "New topic",
                style = MaterialTheme.typography.titleLargeEmphasized
            )
        },
        selectedTopic = uiState.topic,
        onDismissRequest = onDismiss,
        onConfirmRequest = { topic -> viewModel.saveTopic(topic, onDone = onDismiss) }
    )
}