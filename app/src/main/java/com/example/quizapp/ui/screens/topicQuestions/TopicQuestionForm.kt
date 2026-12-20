package com.example.quizapp.ui.screens.topicQuestions

import android.os.Parcelable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.QuestionAnswer
import com.example.quizapp.data.model.QuestionType
import com.example.quizapp.data.model.TRUE_FALSE_OPTIONS
import kotlinx.parcelize.Parcelize

@Parcelize
data class InvalidQuestionError(
    val questionTextError: String? = null,
    val questionOptionsError: String? = null,
    val newChoiceError: String? = null,
    val questionAnswerError: String? = null
) : Parcelable {
    val hasError: Boolean get() =
                questionTextError != null ||
                questionOptionsError != null ||
                questionAnswerError != null
}

fun Question.validate(): InvalidQuestionError {
    val textError = if (questionText.isBlank()) "Please enter the question text" else null

    return when (type) {
        QuestionType.FILL_IN -> {
            val answer = (correctAnswer as QuestionAnswer.Single).answer
            val answerError = if (answer.isBlank()) "Please enter the question answer" else null
            InvalidQuestionError(questionTextError = textError, questionAnswerError = answerError)
        }
        QuestionType.MULTIPLE_CHOICE -> {
            val choices = options
            val optionsError = if (choices.isNullOrEmpty() || choices.count() < 2) "Please enter at least 2 choices" else null
            val answer = (correctAnswer as QuestionAnswer.Single).answer
            val answerError = if (answer.isBlank()) "Please select a question answer" else null
            InvalidQuestionError(questionTextError = textError, questionOptionsError = optionsError, questionAnswerError = answerError)
        }
        QuestionType.TRUE_FALSE -> {
            val answer = (correctAnswer as QuestionAnswer.Single).answer
            val answerError = if (answer !in TRUE_FALSE_OPTIONS) "Please select True or False" else null
            InvalidQuestionError(questionTextError = textError, questionAnswerError = answerError)
        }
        QuestionType.MULTIPLE_SELECTION -> {
            val optionsError = if ((options?.size ?: 0) < 2) "Please enter at least 2 choices" else null
            val answers = (correctAnswer as QuestionAnswer.Multiple).answers
            val answerError = if (answers.isEmpty()) "Please enter at least one correct answer" else null
            InvalidQuestionError(questionTextError = textError, questionOptionsError = optionsError, questionAnswerError = answerError)
        }
    }
}

@Composable
fun TopicQuestionForm(
    viewModel: QuestionFormViewModel,
    onDismiss: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onDismiss()
        }
    }

    Scaffold(
        topBar = {

        }
    ) { padding ->
        if (uiState.isLoading) {

        } else {
            TopicQuestionFormContent(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                uiState = uiState,
                questionTextState = viewModel.questionTextState,
                fillInAnswerState = viewModel.fillInAnswerState,
                newChoiceState = viewModel.newChoiceState,
                onTypeSelected = { type -> viewModel.selectQuestionType(type) },
                onAddChoice = { viewModel.addChoice() },
                onRemoveChoice = { choice -> viewModel.removeChoice(choice) },
                onSelectCorrectAnswer = { answer -> viewModel.selectCorrectAnswer(answer) },
                onToggleCorrectSelection = { choice -> viewModel.toggleCorrectSelection(choice) },
                onSaveClick = {
                    viewModel.saveQuestion()
                },
                onDismissClick = onDismiss
            )
        }
    }
}

@Composable
fun TopicQuestionFormContent(
    modifier: Modifier = Modifier,
    uiState: QuestionFormUiState,
    questionTextState: TextFieldState,
    fillInAnswerState: TextFieldState,
    newChoiceState: TextFieldState,
    onTypeSelected: (QuestionType) -> Unit,
    onAddChoice: () -> Unit,
    onRemoveChoice: (String) -> Unit,
    onSelectCorrectAnswer: (String) -> Unit,
    onToggleCorrectSelection: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDismissClick: () -> Unit
) {
    Column(
        modifier = modifier
    ) {
        Text(
            fontSize = 24.sp,
            text = if (uiState.isEdit) "Edit question" else "New question",
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f, false)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        ) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                state = questionTextState,
                isError = uiState.errors.questionTextError != null,
                label = { Text("Question") },
                supportingText = {
                    uiState.errors.questionTextError?.let { Text(text = it) }
                },
            )

            QuestionTypeDropdownMenu(
                selectedType = uiState.selectedQuestionType,
                onTypeSelected = { type -> onTypeSelected(type) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (uiState.selectedQuestionType) {
                QuestionType.FILL_IN -> {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        state = fillInAnswerState,
                        isError = uiState.errors.questionAnswerError != null,
                        label = { Text("Question answer") },
                        supportingText = {
                            uiState.errors.questionAnswerError?.let { Text(text = it) }
                        },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        onKeyboardAction = { onSaveClick() }
                    )
                }
                QuestionType.MULTIPLE_CHOICE ->  {
                    MultipleChoiceQuestion(
                        choices = uiState.options,
                        newChoiceState = newChoiceState,
                        answer = uiState.correctAnswer,
                        errors = uiState.errors,
                        onAddChoice = onAddChoice,
                        onRemoveChoice = { choice -> onRemoveChoice(choice) },
                        onAnswerMarked = { answer -> onSelectCorrectAnswer(answer) }
                    )
                }
                QuestionType.TRUE_FALSE -> {
                    TrueFalseQuestion(
                        answer = uiState.correctAnswer,
                        errorText = uiState.errors.questionAnswerError,
                        onAnswerMarked = { answer -> onSelectCorrectAnswer(answer) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                QuestionType.MULTIPLE_SELECTION -> {
                    MultipleSelectionQuestion(
                        choices = uiState.options,
                        selectedAnswers = uiState.selectedCorrectAnswers,
                        newChoiceState = newChoiceState,
                        errors = uiState.errors,
                        onAddChoice = onAddChoice,
                        onRemoveChoice = { choice -> onRemoveChoice(choice) },
                        onChoiceAnswerToggle = { choice -> onToggleCorrectSelection(choice) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                modifier = Modifier.width(120.dp),
                onClick = onDismissClick,
                enabled = !uiState.isSaving
            ) {
                Text("Cancel")
            }

            Button(
                modifier = Modifier.width(120.dp),
                onClick = onSaveClick,
                enabled = !uiState.isSaving
            ) {
                Text("Confirm")
            }
        }
    }
}

@Composable
fun MultipleSelectionQuestion(
    modifier: Modifier = Modifier,
    choices: List<String>,
    selectedAnswers: Set<String>,
    newChoiceState: TextFieldState,
    errors: InvalidQuestionError,
    onAddChoice: () -> Unit,
    onRemoveChoice: (String) -> Unit,
    onChoiceAnswerToggle: (String) -> Unit
) {
    Text(text = "Choices (select correct answers):")

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        choices.forEach{ choice ->
            val checked = choice in selectedAnswers
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = checked,
                        onValueChange = { onChoiceAnswerToggle(choice) },
                        role = Role.Checkbox
                    ),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = null
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            modifier = Modifier.weight(1f, false),
                            text = choice
                        )
                    }

                    IconButton(onClick = { onRemoveChoice(choice) }) {
                        Icon(Icons.Filled.RemoveCircle, contentDescription = "Remove from choices")
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        state = newChoiceState,
        isError = errors.newChoiceError != null,
        label = { Text(text = "New choice") },
        supportingText = { errors.newChoiceError?.let { Text(text = it) } },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        trailingIcon = {
            IconButton(onClick = onAddChoice) {
                Icon(imageVector = Icons.Filled.AddCircle, contentDescription = "Add choice")
            }
        },
        onKeyboardAction = { onAddChoice() }
    )

    val choiceError = errors.questionOptionsError ?: errors.questionAnswerError
    if (choiceError != null) {
        Text(
            text = choiceError,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun TrueFalseQuestion(
    modifier: Modifier = Modifier,
    answer: String,
    errorText: String?,
    onAnswerMarked: (String) -> Unit
) {
    Text(text = "Correct answer:")
    Spacer(modifier = Modifier.height(8.dp))

    Column(
        modifier = modifier
    ) {
        TRUE_FALSE_OPTIONS.forEach { choice ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .selectable(
                        selected = (choice == answer),
                        onClick = { onAnswerMarked(choice) },
                        role = Role.RadioButton
                    ),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = (choice == answer),
                        onClick = null
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = choice)
                }
            }
        }
    }

    if (errorText != null) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = errorText,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun QuestionTypeDropdownMenu(
    selectedType: QuestionType,
    onTypeSelected: (QuestionType) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val questionTypeTextFieldState = rememberTextFieldState(selectedType.text)

    ExposedDropdownMenuBox(
        modifier = Modifier.fillMaxWidth(),
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(
                    type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                    enabled = true
                ),
            label = { Text(text = "Choose a question type:", style = MaterialTheme.typography.titleMedium) },
            labelPosition = TextFieldLabelPosition.Above(),
            readOnly = true,
            state = questionTypeTextFieldState,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            QuestionType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(text = type.text) },
                    onClick = {
                        questionTypeTextFieldState.setTextAndPlaceCursorAtEnd(type.text)
                        onTypeSelected(type)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun MultipleChoiceQuestion(
    modifier: Modifier = Modifier,
    choices: List<String>,
    newChoiceState: TextFieldState,
    answer: String,
    errors: InvalidQuestionError,
    onAddChoice: () -> Unit,
    onRemoveChoice: (String) -> Unit,
    onAnswerMarked: (String) -> Unit
) {
    Text(text = "Choices (select correct answer):")

    Column(
        modifier = modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        choices.forEach{ choice ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (choice == answer),
                        onClick = { onAnswerMarked(choice) },
                        role = Role.RadioButton
                    ),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (choice == answer),
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            modifier = Modifier.weight(1f, false),
                            text = choice
                        )
                    }

                    IconButton(onClick = { onRemoveChoice(choice) }) {
                        Icon(Icons.Filled.RemoveCircle, contentDescription = "Remove from choices")
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        state = newChoiceState,
        isError = errors.newChoiceError != null,
        label = { Text(text = "New choice") },
        supportingText = { errors.newChoiceError?.let { Text(text = it) } },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        trailingIcon = {
            IconButton(onClick = onAddChoice) {
                Icon(imageVector = Icons.Filled.AddCircle, contentDescription = "Add choice")
            }
        },
        onKeyboardAction = { onAddChoice() }
    )

    val choiceError = errors.questionOptionsError ?: errors.questionAnswerError
    if (choiceError != null) {
        Text(
            text = choiceError,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}