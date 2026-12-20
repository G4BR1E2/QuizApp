package com.example.quizapp.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.model.Attempt
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.QuestionAnswer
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

@HiltViewModel(assistedFactory = QuizPlayViewModel.Factory::class)
class QuizPlayViewModel @AssistedInject constructor(
    @Assisted private val topicId: Int,
    private val topicRepository: TopicRepository,
    private val questionRepository: QuestionRepository,
    private val attemptRepository: AttemptRepository
) : ViewModel() {

    private val quizStartTimeMillis: Long = Clock.System.now().toEpochMilliseconds()
    private val isOpenQuitQuizDialog = MutableStateFlow(false)
    private val isOpenFinishQuizDialog = MutableStateFlow(false)
    private val selectedMultipleChoiceOption = MutableStateFlow("")
    private val questionAttempts = MutableStateFlow<List<QuestionAttempt>>(emptyList())
    private val currentQuestionIndex = MutableStateFlow(0)
    private val isQuizFinished = MutableStateFlow(false)
    private val selectedMultipleSelectionOptions = MutableStateFlow<Set<String>>(emptySet())

    private data class QuizPlayState(
        val selectedMultipleChoiceOption: String = "",
        val questionAttempts: List<QuestionAttempt> = emptyList(),
        val currentQuestionIndex: Int = 0,
        val isQuizFinished: Boolean = false,
        val selectedMultipleSelectionOptions: Set<String> = emptySet()
    )

    private data class QuizPlayDialogState(
        val isOpenQuitQuizDialog: Boolean = false,
        val isOpenFinishQuizDialog: Boolean = false
    )

    val uiState: StateFlow<QuizPlayUiState> = combine(
        topicRepository.getTopicById(topicId),
        questionRepository.getQuestionsForTopic(topicId),
        combine(
            selectedMultipleChoiceOption,
            questionAttempts,
            currentQuestionIndex,
            isQuizFinished,
            selectedMultipleSelectionOptions
        ) { mltChoice, attempts, index, isFinished, selectedMltOptions ->
            QuizPlayState(
                mltChoice,
                attempts,
                index,
                isFinished,
                selectedMltOptions
            )
        },
        combine(
            isOpenQuitQuizDialog,
            isOpenFinishQuizDialog
        ) { isOpenQuit, isOpenFinish -> QuizPlayDialogState(isOpenQuit, isOpenFinish) }
    ) { topic, questions, playState, dialogState ->
        QuizPlayUiState(
            topic = topic,
            topicQuestions = questions,
            questionAttempts = playState.questionAttempts,
            currentQuestionIndex = playState.currentQuestionIndex,
            selectedOption = playState.selectedMultipleChoiceOption,
            isOpenQuizQuizDialog = dialogState.isOpenQuitQuizDialog,
            isOpenFinishQuizDialog = dialogState.isOpenFinishQuizDialog,
            isQuizFinished = playState.isQuizFinished,
            isLoading = topic == null,
            selectedMultipleOptions = playState.selectedMultipleSelectionOptions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QuizPlayUiState()
    )

    fun onOptionSelected(option: String) {
        selectedMultipleChoiceOption.value = option
    }

    fun onMultipleOptionToggled(option: String) {
        selectedMultipleSelectionOptions.update { options ->
            if (option in options) {
                options.minus(option)
            } else {
                options.plus(option)
            }
        }
    }

    fun onNextOrFinishClick(userAnswer: QuestionAnswer) {
        val state = uiState.value
        val currentQuestion = state.currentQuestion ?: return

        questionAttempts.value = questionAttempts.value.plus(
            QuestionAttempt(
                question = currentQuestion,
                userAnswer = userAnswer
            )
        )

        selectedMultipleChoiceOption.value = ""
        selectedMultipleSelectionOptions.value = emptySet()

        if (state.isLastQuestion) {
            isOpenFinishQuizDialog.value = true
        } else {
            currentQuestionIndex.value++
        }
    }

    fun onOpenQuitQuizDialog() {
        isOpenQuitQuizDialog.value = true
    }

    fun onDismissQuitQuizDialog() {
        isOpenQuitQuizDialog.value = false
    }

    fun onDismissFinishQuizDialog() {
        isOpenFinishQuizDialog.value = false
    }

    fun onConfirmFinishQuiz() {
        isOpenFinishQuizDialog.value = false
        isQuizFinished.value = true

        val endTimeMillis = Clock.System.now().toEpochMilliseconds()
        val totalQuestions = uiState.value.topicQuestions.count()

        viewModelScope.launch {
            val nextAttemptNumber = attemptRepository.getNumberOfAttempts(topicId) + 1
            val score = questionAttempts.value.count {it.isCorrect}
            attemptRepository.insertAttempt(
                Attempt(
                    attemptNumber = nextAttemptNumber,
                    score = score,
                    totalQuestions = totalQuestions,
                    start = quizStartTimeMillis,
                    end = endTimeMillis,
                    topicId = topicId,
                    questionAttempts = questionAttempts.value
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
    val questionAttempts: List<QuestionAttempt> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedOption: String = "",
    val isOpenQuizQuizDialog: Boolean = false,
    val isOpenFinishQuizDialog: Boolean = false,
    val isQuizFinished: Boolean = false,
    val isLoading: Boolean = true,
    val selectedMultipleOptions: Set<String> = emptySet()
) {
    val currentQuestion: Question? get() = topicQuestions.getOrNull(currentQuestionIndex)
    val isLastQuestion: Boolean get() = topicQuestions.lastIndex == currentQuestionIndex
    val correctCount: Int get() = questionAttempts.count { it.isCorrect }
}