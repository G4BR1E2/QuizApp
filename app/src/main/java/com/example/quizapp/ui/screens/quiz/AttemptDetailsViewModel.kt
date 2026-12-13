package com.example.quizapp.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.model.Attempt
import com.example.quizapp.data.repository.AttemptRepository
import com.example.quizapp.data.repository.TopicRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel(assistedFactory = AttemptDetailsViewModel.Factory::class)
class AttemptDetailsViewModel @AssistedInject constructor(
    @Assisted private val attemptId: Int,
    private val attemptRepository: AttemptRepository,
    private val topicRepository: TopicRepository
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<AttemptDetailsUiState> =
        attemptRepository.getAttemptById(attemptId).flatMapLatest { attempt ->
            if (attempt == null) {
                flowOf(AttemptDetailsUiState(attempt = null, topicName = null))
            } else {
                topicRepository.getTopicById(attempt.topicId).map { topic ->
                    AttemptDetailsUiState(attempt = attempt, topicName = topic?.name)
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AttemptDetailsUiState()
        )

    @AssistedFactory
    interface Factory {
        fun create(attemptId: Int): AttemptDetailsViewModel
    }
}

data class AttemptDetailsUiState(
    val attempt: Attempt? = null,
    val topicName: String? = null
)