package com.example.quizapp.ui.screens.questions

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.QuestionAnswer
import com.example.quizapp.data.model.QuestionType
import com.example.quizapp.data.model.TRUE_FALSE_OPTIONS
import com.example.quizapp.data.repository.QuestionRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TopicQuestionFormErrors(
    val questionTextError: String? = null,
    val questionOptionsError: String? = null,
    val newChoiceError: String? = null,
    val questionAnswerError: String? = null
) {
    val hasSubmitError: Boolean get() =
        questionTextError != null
                || questionOptionsError != null
                || questionAnswerError != null
}

@HiltViewModel(assistedFactory = QuestionFormViewModel.Factory::class)
class QuestionFormViewModel @AssistedInject constructor(
    @Assisted("topicId") private val topicId: Int?,
    @Assisted("questionId") private val questionId: Int?,
    private val questionRepository: QuestionRepository
) : ViewModel() {

    val questionTextState = TextFieldState()
    val fillInAnswerState = TextFieldState()
    val newChoiceState = TextFieldState()

    private val questionTextFlow: Flow<String> = snapshotFlow { questionTextState.text.toString() }
    private val fillInAnswerFlow: Flow<String> = snapshotFlow { fillInAnswerState.text.toString() }
    private val newChoiceFlow: Flow<String> = snapshotFlow { newChoiceState.text.toString() }

    private data class FormState(
        val isLoading: Boolean = false,
        val isEdit: Boolean = false,
        val topicId: Int? = null,
        val questionId: Int? = null,
        val questionType: QuestionType = QuestionType.FILL_IN,
        val options: List<String> = emptyList(),
        val correctAnswer: String = "",
        val selectedCorrectAnswers: Set<String> = emptySet(),
        val hasAttemptedSubmit: Boolean = false,
        val isSaving: Boolean = false,
        val isSaved: Boolean = false
    )

    private val formState = MutableStateFlow(
        FormState(
            isLoading = questionId != null,
            isEdit = questionId != null,
            topicId = topicId,
            questionId = questionId
        )
    )

    private val newChoiceError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<QuestionFormUiState> = combine(
        formState,
        questionTextFlow,
        fillInAnswerFlow,
        newChoiceError,
        newChoiceFlow
    ) { form, text, answer, choiceError, newChoice  ->
        val errors = if (form.hasAttemptedSubmit) {
            validateForm(
                questionText = text,
                questionType = form.questionType,
                options = form.options,
                fillInAnswer = answer,
                selectedSingleAnswer = form.correctAnswer,
                selectedMultipleAnswers = form.selectedCorrectAnswers,
            )
        } else {
            TopicQuestionFormErrors()
        }

        QuestionFormUiState(
            isLoading = form.isLoading,
            isEdit = form.isEdit,
            topicId = form.topicId,
            questionId = form.questionId,
            isSaving = form.isSaving,
            isSaved = form.isSaved,
            selectedQuestionType = form.questionType,
            options = form.options,
            correctAnswer = form.correctAnswer,
            selectedCorrectAnswers = form.selectedCorrectAnswers,
            errors = errors.copy(newChoiceError = choiceError)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QuestionFormUiState(
            isLoading = questionId != null,
            isEdit = questionId != null,
            topicId = topicId,
            questionId = questionId
        )
    )

    init {
        viewModelScope.launch {
            newChoiceFlow.collect { newChoiceError.value = null }
        }
        if (questionId != null) {
            loadQuestion(questionId)
        }
    }

    fun loadQuestion(id: Int) {
        viewModelScope.launch {
            val question = questionRepository.getQuestionById(id).firstOrNull()
            if (question != null) {
                questionTextState.setTextAndPlaceCursorAtEnd(question.questionText)
                val singleAnswer = (question.correctAnswer as? QuestionAnswer.Single)?.answer.orEmpty()
                val multipleAnswers = (question.correctAnswer as? QuestionAnswer.Multiple)?.answers.orEmpty()

                if (question.type == QuestionType.FILL_IN) {
                    fillInAnswerState.setTextAndPlaceCursorAtEnd(singleAnswer)
                }

                formState.update { state ->
                    state.copy(
                        isLoading = false,
                        topicId = question.topicId,
                        questionType = question.type,
                        options = question.options.orEmpty(),
                        correctAnswer = singleAnswer,
                        selectedCorrectAnswers = multipleAnswers
                    )
                }
            } else {
                formState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun selectQuestionType(type: QuestionType) {
        formState.update { state ->
            state.copy(
                questionType = type,
                hasAttemptedSubmit = false
            )
        }
    }

    fun addChoice() {
        val choice = newChoiceState.text.toString().trim()
        val currentOptions = formState.value.options

        val error = when {
            choice.isBlank() -> "Please enter a choice"
            choice in currentOptions -> "Already entered"
            else -> null
        }

        if (error != null) {
            newChoiceError.value = error
            return
        }

        newChoiceState.clearText()
        newChoiceError.value = null
        formState.update { state ->
            state.copy(options = state.options.plus(choice))
        }
    }

    fun removeChoice(choice: String) {
        formState.update { state ->
            val updatedAnswer = if (state.correctAnswer == choice) "" else state.correctAnswer
            state.copy(
                options = state.options.minus(choice),
                correctAnswer = updatedAnswer,
                selectedCorrectAnswers = state.selectedCorrectAnswers.minus(choice)
            )
        }
    }

    fun selectCorrectAnswer(choice: String) {
        formState.update { it.copy(correctAnswer = choice) }
    }

    fun toggleCorrectSelection(choice: String) {
        formState.update { state ->
            val updatedOptions = if (choice in state.selectedCorrectAnswers) {
                state.selectedCorrectAnswers.minus(choice)
            } else {
                state.selectedCorrectAnswers.plus(choice)
            }
            state.copy(selectedCorrectAnswers = updatedOptions)
        }
    }

    fun saveQuestion() {
        val currentState = formState.value
        if (currentState.isLoading || currentState.isSaving || currentState.isSaved) return

        val topicId = currentState.topicId
        if (topicId == null || topicId <= 0) return

        val questionText = questionTextState.text.toString().trim()
        val fillInAnswer = fillInAnswerState.text.toString().trim()

        val errors = validateForm(
            questionText = questionText,
            questionType = currentState.questionType,
            options = currentState.options,
            fillInAnswer = fillInAnswer,
            selectedSingleAnswer = currentState.correctAnswer.trim(),
            selectedMultipleAnswers = currentState.selectedCorrectAnswers
        )

        if (errors.hasSubmitError) {
            formState.update { it.copy(hasAttemptedSubmit = true) }
            return
        }

        val options = when (currentState.questionType) {
            QuestionType.FILL_IN -> null
            QuestionType.MULTIPLE_CHOICE -> currentState.options
            QuestionType.TRUE_FALSE -> TRUE_FALSE_OPTIONS
            QuestionType.MULTIPLE_SELECTION -> currentState.options
        }

        val answer = when (currentState.questionType) {
            QuestionType.FILL_IN -> QuestionAnswer.Single(fillInAnswer)
            QuestionType.MULTIPLE_CHOICE -> QuestionAnswer.Single(currentState.correctAnswer.trim())
            QuestionType.TRUE_FALSE -> QuestionAnswer.Single(currentState.correctAnswer.trim())
            QuestionType.MULTIPLE_SELECTION -> QuestionAnswer.Multiple(currentState.selectedCorrectAnswers)
        }

        val question = Question(
            questionId = currentState.questionId ?: 0,
            topicId = currentState.topicId,
            questionText = questionText,
            type = currentState.questionType,
            options = options,
            correctAnswer = answer
        )

        newChoiceError.value = null
        viewModelScope.launch {
            formState.update { it.copy(isSaving = true) }
            try {
                if (questionId == null) {
                    questionRepository.insertQuestion(question)
                } else {
                    questionRepository.updateQuestion(question)
                }
                formState.update { it.copy(isSaved = true) }
            } finally {
                formState.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun validateForm(
        questionText: String,
        questionType: QuestionType,
        options: List<String>,
        fillInAnswer: String,
        selectedSingleAnswer: String,
        selectedMultipleAnswers: Set<String>,
    ): TopicQuestionFormErrors {
        val textError = if (questionText.isBlank()) "Please enter the question text" else null

        return when (questionType) {
            QuestionType.FILL_IN -> TopicQuestionFormErrors(
                questionTextError = textError,
                questionAnswerError = if (fillInAnswer.isBlank()) "Please enter the question answer" else null
            )
            QuestionType.MULTIPLE_CHOICE -> {
                val optionsError = if (options.count() < 2) "Please enter at least 2 choices" else null
                val answerError = if (optionsError == null && selectedSingleAnswer !in options) {
                    "Please select a question answer"
                } else {
                    null
                }

                TopicQuestionFormErrors(
                    questionTextError = textError,
                    questionOptionsError = optionsError,
                    questionAnswerError = answerError,
                )
            }
            QuestionType.TRUE_FALSE -> TopicQuestionFormErrors(
                questionTextError = textError,
                questionAnswerError =  if (selectedSingleAnswer !in TRUE_FALSE_OPTIONS) {
                    "Please select True or False"
                } else {
                    null
                }
            )
            QuestionType.MULTIPLE_SELECTION -> {
                val optionsError = if (options.count() < 2) "Please enter at least 2 choices" else null
                val validSelected = selectedMultipleAnswers.filter { it in options }
                val answerError = if (optionsError == null && validSelected.isEmpty()) {
                    "Please select at least one correct answer"
                } else {
                    null
                }

                TopicQuestionFormErrors(
                    questionTextError = textError,
                    questionOptionsError = optionsError,
                    questionAnswerError = answerError,
                )
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("topicId") topicId: Int?,
            @Assisted("questionId") questionId: Int?
        ): QuestionFormViewModel
    }
}

data class QuestionFormUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isEdit: Boolean = false,
    val topicId: Int? = null,
    val questionId: Int? = null,
    val selectedQuestionType: QuestionType = QuestionType.FILL_IN,
    val options: List<String> = emptyList(),
    val correctAnswer: String = "",
    val selectedCorrectAnswers: Set<String> = emptySet(),
    val errors: TopicQuestionFormErrors = TopicQuestionFormErrors()
)