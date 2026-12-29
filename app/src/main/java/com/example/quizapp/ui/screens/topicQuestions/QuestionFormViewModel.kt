package com.example.quizapp.ui.screens.topicQuestions

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = QuestionFormViewModel.Factory::class)
class QuestionFormViewModel @AssistedInject constructor(
    @Assisted("topicId") private val topicId: Int?,
    @Assisted("questionId") private val questionId: Int?,
    private val questionRepository: QuestionRepository
) : ViewModel() {

    val questionTextState = TextFieldState()
    val fillInAnswerState = TextFieldState()
    val newChoiceState = TextFieldState()

    private val _uiState = MutableStateFlow(
        QuestionFormUiState(
            isLoading = questionId != null,
            isEdit = questionId != null,
            topicId = topicId ?: -1,
            questionId = questionId
        )
    )

    val uiState: StateFlow<QuestionFormUiState> = _uiState.asStateFlow()

    init {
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

                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        topicId = question.topicId,
                        selectedQuestionType = question.type,
                        options = question.options.orEmpty(),
                        correctAnswer = singleAnswer,
                        selectedCorrectAnswers = multipleAnswers
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun selectQuestionType(type: QuestionType) {
        _uiState.update { state ->
            state.copy(
                selectedQuestionType = type,
                errors = InvalidQuestionError()
            )
        }
    }

    fun addChoice() {
        val choice = newChoiceState.text.toString().trim()
        val currentOptions = _uiState.value.options

        val newChoiceError = when {
            choice.isBlank() -> "Please enter a choice"
            choice in currentOptions -> "Already entered"
            else -> null
        }

        if (newChoiceError != null) {
            _uiState.update { it.copy(errors = it.errors.copy(newChoiceError = newChoiceError)) }
            return
        }

        newChoiceState.clearText()
        _uiState.update { state ->
            state.copy(
                options = state.options.plus(choice),
                errors = state.errors.copy(questionOptionsError = null, newChoiceError = null)
            )
        }
    }

    fun removeChoice(choice: String) {
        _uiState.update { state ->
            val updatedAnswer = if (state.correctAnswer == choice) "" else state.correctAnswer
            state.copy(
                options = state.options.minus(choice),
                correctAnswer = updatedAnswer,
                selectedCorrectAnswers = state.selectedCorrectAnswers.minus(choice)
            )
        }
    }

    fun selectCorrectAnswer(choice: String) {
        _uiState.update { state ->
            state.copy(
                correctAnswer = choice,
                errors = state.errors.copy(questionAnswerError = null)
            )
        }
    }

    fun toggleCorrectSelection(choice: String) {
        _uiState.update { state ->
            val updatedOptions = if (choice in state.selectedCorrectAnswers) {
                state.selectedCorrectAnswers.minus(choice)
            } else {
                state.selectedCorrectAnswers.plus(choice)
            }
            state.copy(
                selectedCorrectAnswers = updatedOptions,
                errors = state.errors.copy(questionAnswerError = null)
            )
        }
    }

    fun saveQuestion() {
        val currentState = _uiState.value
        if (currentState.isLoading || currentState.isSaving) return

        val questionText = questionTextState.text.toString().trim()

        val options = when (currentState.selectedQuestionType) {
            QuestionType.FILL_IN -> null
            QuestionType.MULTIPLE_CHOICE -> currentState.options
            QuestionType.TRUE_FALSE -> TRUE_FALSE_OPTIONS
            QuestionType.MULTIPLE_SELECTION -> currentState.options
        }

        val answer = when (currentState.selectedQuestionType) {
            QuestionType.FILL_IN -> QuestionAnswer.Single(fillInAnswerState.text.toString().trim())
            QuestionType.MULTIPLE_CHOICE -> QuestionAnswer.Single(currentState.correctAnswer.trim())
            QuestionType.TRUE_FALSE -> QuestionAnswer.Single(currentState.correctAnswer.trim())
            QuestionType.MULTIPLE_SELECTION -> QuestionAnswer.Multiple(currentState.selectedCorrectAnswers)
        }

        val question = Question(
            questionId = currentState.questionId ?: 0,
            topicId = currentState.topicId ?: -1,
            questionText = questionText,
            type = currentState.selectedQuestionType,
            options = options,
            correctAnswer = answer
        )

        val errors = question.validate()
        if (errors.hasError) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errors = InvalidQuestionError()) }
            if (questionId == null) {
                questionRepository.insertQuestion(question)
            } else {
                questionRepository.updateQuestion(question)
            }
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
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
    val errors: InvalidQuestionError = InvalidQuestionError()
)