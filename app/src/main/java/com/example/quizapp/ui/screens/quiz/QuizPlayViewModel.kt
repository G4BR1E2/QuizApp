package com.example.quizapp.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.model.Attempt
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.QuestionAttempt
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.repository.AttemptRepository
import com.example.quizapp.data.repository.QuestionRepository
import com.example.quizapp.data.repository.TopicRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = QuizPlayViewModel.Factory::class)
class QuizPlayViewModel @AssistedInject constructor(
    @Assisted private val topicId: Int,
    private val topicRepository: TopicRepository,
    private val questionRepository: QuestionRepository,
    private val attemptRepository: AttemptRepository
) : ViewModel() {

    private data class QuizPlayState(
        val isOpenQuitQuizDialog: Boolean = false,
        val fillInQuestionAttempt: String = "",
        val selectedMultipleChoiceOption: String = "",
        val questionAttempts: List<QuestionAttempt> = emptyList(),
        val currentQuestionIndex: Int = 0
    )
    private val quizPlayState = MutableStateFlow(QuizPlayState())

    val uiState: StateFlow<QuizPlayUiState> = combine(
        topicRepository.getTopicById(topicId),
        questionRepository.getQuestionsForTopic(topicId),
    ) { topic, questions ->
        QuizPlayUiState(
            topic = topic,
            topicQuestions = questions,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QuizPlayUiState()
    )

    fun saveAttempt(
        questionAttempts: List<QuestionAttempt>,
        startTimeMillis: Long,
        endTimeMillis: Long
    ) {
        val totalQuestions = uiState.value.topicQuestions.count()
        viewModelScope.launch {
            val nextAttemptNumber = attemptRepository.getNumberOfAttempts(topicId) + 1
            val score = questionAttempts.count { it.isCorrect }
            attemptRepository.insertAttempt(
                Attempt(
                    attemptNumber = nextAttemptNumber,
                    score = score,
                    totalQuestions = totalQuestions,
                    start = startTimeMillis,
                    end = endTimeMillis,
                    topicId = topicId,
                    questionAttempts = questionAttempts
                )
            )
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(topicId: Int): QuizPlayViewModel
    }
}

data class QuizPlayUiState(
    val topic: Topic? = null,
    val topicQuestions: List<Question> = emptyList(),
)