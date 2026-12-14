package com.example.quizapp.ui.screens.topicQuestions

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.repository.QuestionRepository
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

@HiltViewModel(assistedFactory = QuestionFormViewModel.Factory::class)
class QuestionFormViewModel @AssistedInject constructor(
    @Assisted("topicId") private val topicId: Int?,
    @Assisted("questionId") private val questionId: Int?,
    private val questionRepository: QuestionRepository
) : ViewModel() {

    val uiState: StateFlow<QuestionFormUiState> =
        if (questionId == null) {
            flowOf(
                QuestionFormUiState(
                    isLoading = false,
                    isEdit = false,
                    topicId = topicId,
                )
            )
        } else {
            questionRepository.getQuestionById(questionId).map { question ->
                QuestionFormUiState(
                    isLoading = question == null,
                    isEdit = true,
                    topicId = question?.topicId,
                    question = question
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = QuestionFormUiState()
        )

    fun saveQuestion(question: Question, onDone: () -> Unit) {
        viewModelScope.launch {
            if (questionId == null) {
                questionRepository.insertQuestion(question)
            } else {
                questionRepository.updateQuestion(question)
            }
            onDone()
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
    val isEdit: Boolean = false,
    val topicId: Int? = null,
    val question: Question? = null
)

@Composable
fun QuestionForm(
    viewModel: QuestionFormViewModel,
    onDismiss: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading) return

    TopicQuestionDialog(
        dialogHeader = {
            Text(
                fontSize = 24.sp,
                text = if (uiState.isEdit) "Edit question" else "New question",
                fontWeight = FontWeight.SemiBold
            )
        },
        selectedQuestion = uiState.question,
        topicId = uiState.topicId,
        onDismissRequest = onDismiss,
        onConfirmRequest = { question ->
            viewModel.saveQuestion(question, onDone = onDismiss)
        }
    )
}