package com.example.quizapp.ui.screens.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.QuestionAnswer
import com.example.quizapp.data.model.QuestionType
import com.example.quizapp.data.model.TRUE_FALSE_OPTIONS
import com.example.quizapp.ui.components.ConfirmDialog

@Composable
fun QuizPlayScreen(
    viewModel: QuizPlayViewModel,
    onBackClick: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            QuizPlayTopAppBar(
                topicName = uiState.topic?.name ?: "",
                scrollBehavior = scrollBehavior,
                onBackClick = { viewModel.onOpenQuitQuizDialog() }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isQuizFinished -> {
                    QuizFinishContent(
                        correctAnswersCount = uiState.correctCount,
                        totalQuestions = uiState.topicQuestions.count(),
                        onBackClick = onBackClick
                    )
                }
                else -> {
                    QuizQuestionList(
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth(),
                        uiState = uiState,
                        onOptionSelected = { option -> viewModel.onOptionSelected(option) },
                        onOptionToggled = { option -> viewModel.onMultipleOptionToggled(option) },
                        onNextClick = { userAnswer ->
                            viewModel.onNextOrFinishClick(userAnswer)
                        }
                    )
                }
            }
        }

        if (uiState.isOpenQuizQuizDialog) {
            QuitQuizDialog(
                topicName = uiState.topic?.name ?: "",
                onDismissRequest = { viewModel.onDismissQuitQuizDialog() },
                onConfirmRequest = {
                    viewModel.onDismissQuitQuizDialog()
                    onBackClick()
                }
            )
        }

        if (uiState.isOpenFinishQuizDialog) {
            FinishQuizDialog(
                onDismissRequest = { viewModel.onDismissFinishQuizDialog() },
                onConfirmRequest = { viewModel.onConfirmFinishQuiz() }
            )
        }
    }

    BackHandler() {
        viewModel.onOpenQuitQuizDialog()
    }
}

@Composable
fun FinishQuizDialog(
    onDismissRequest: () -> Unit,
    onConfirmRequest: () -> Unit
) {
    ConfirmDialog(
        dialogIcon = {
            Icon(
                Icons.Filled.QuestionMark,
                contentDescription = "Finish quiz confirm"
            )
        },
        dialogHeader = {
            Text(
                fontSize = 24.sp,
                text = "Are you sure you want to finish?",
                fontWeight = FontWeight.SemiBold,
            )
        },
        onDismissRequest = onDismissRequest,
        onConfirmRequest = onConfirmRequest,
    )
}

@Composable
fun QuitQuizDialog(
    topicName: String,
    onDismissRequest: () -> Unit,
    onConfirmRequest: () -> Unit
) {
    ConfirmDialog(
        dialogIcon = {
            Icon(
                Icons.Filled.Warning,
                contentDescription = "Quit quiz confirm"
            )
        },
        dialogHeader = {
            Text(
                fontSize = 24.sp,
                text = "Are you sure you want to quit playing the $topicName quiz?",
                fontWeight = FontWeight.SemiBold,
            )
        },
        onDismissRequest = onDismissRequest,
        onConfirmRequest = onConfirmRequest,
    )
}

@Composable
fun QuizPlayTopAppBar(
    topicName: String,
    scrollBehavior: TopAppBarScrollBehavior,
    onBackClick: () -> Unit
) {
    CenterAlignedTopAppBar(
        modifier = Modifier,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        title = {
            Text(text = "$topicName quiz")
        },
        navigationIcon = {
            IconButton(
                onClick = onBackClick
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back button")
            }
        }
    )
}

@Composable
fun QuizFinishContent(
    modifier: Modifier = Modifier,
    correctAnswersCount: Int,
    totalQuestions: Int,
    onBackClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = buildAnnotatedString {
                append("You have ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic)) {
                    append("$correctAnswersCount")
                }
                append(" out of ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic)) {
                    append("$totalQuestions")
                }
                append(" correct answers")
            },
            fontSize = 20.sp
        )
        OutlinedButton(
            modifier = Modifier.align(Alignment.Start),
            onClick = onBackClick
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to quizzes"
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Back to quizzes",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun QuizQuestionList(
    modifier: Modifier = Modifier,
    uiState: QuizPlayUiState,
    onOptionSelected: (String) -> Unit,
    onOptionToggled: (String) -> Unit,
    onNextClick: (QuestionAnswer) -> Unit
) {
    val currentQuestion = uiState.currentQuestion ?: return
    val fillInQuestionTextFieldState = rememberTextFieldState("")

    val onNextBtnClick = {
        val userAnswer = when (currentQuestion.type) {
            QuestionType.FILL_IN -> QuestionAnswer.Single(fillInQuestionTextFieldState.text.toString())
            QuestionType.MULTIPLE_CHOICE -> QuestionAnswer.Single(uiState.selectedOption)
            QuestionType.TRUE_FALSE -> QuestionAnswer.Single(uiState.selectedOption)
            QuestionType.MULTIPLE_SELECTION -> QuestionAnswer.Multiple(uiState.selectedMultipleOptions)
        }
        onNextClick(userAnswer)
        fillInQuestionTextFieldState.clearText()
    }

    Column(modifier = modifier) {
        QuizQuestionCard(
            question = currentQuestion,
            fillInQuestionTextFieldState = fillInQuestionTextFieldState,
            selectedOption = uiState.selectedOption,
            onOptionSelected = { option -> onOptionSelected(option) },
            selectedOptions = uiState.selectedMultipleOptions,
            onOptionToggled = { option -> onOptionToggled(option) },
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedButton(
            modifier = Modifier.align(Alignment.End),
            onClick = onNextBtnClick
        ) {
            Text(
                text = if (uiState.isLastQuestion) "Finish" else "Next question",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Icon(
                imageVector =
                    if (uiState.isLastQuestion) Icons.Filled.Check
                    else Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Next question"
            )
        }
    }
}

@Composable
fun QuizQuestionCard(
    question: Question,
    fillInQuestionTextFieldState: TextFieldState,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    selectedOptions: Set<String>,
    onOptionToggled: (String) -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            Text(
                modifier = Modifier,
                text = question.questionText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic
            )
            Spacer(modifier = Modifier.height(12.dp))
            when (question.type) {
                QuestionType.FILL_IN ->
                    FillInQuestionAnswerForm(
                        textFieldState = fillInQuestionTextFieldState
                    )
                QuestionType.MULTIPLE_CHOICE ->
                    MultipleChoiceQuestionAnswerForm(
                        options = question.options.orEmpty(),
                        selectedOption = selectedOption,
                        onOptionSelected = { option -> onOptionSelected(option) }
                    )
                QuestionType.TRUE_FALSE -> {
                    MultipleChoiceQuestionAnswerForm(
                        options = TRUE_FALSE_OPTIONS,
                        selectedOption = selectedOption,
                        onOptionSelected = { option -> onOptionSelected(option) }
                    )
                }
                QuestionType.MULTIPLE_SELECTION -> {
                    MultipleSelectionAnswerForm(
                        options = question.options.orEmpty(),
                        selectedOptions = selectedOptions,
                        onOptionToggled = { option -> onOptionToggled(option) }
                    )
                }
            }
        }
    }
}

@Composable
fun MultipleSelectionAnswerForm(
    options: List<String>,
    selectedOptions: Set<String>,
    onOptionToggled: (String) -> Unit
) {
    Column(
        modifier = Modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = (option in selectedOptions),
                        onValueChange = { onOptionToggled(option) },
                        role = Role.Checkbox
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = (option in selectedOptions),
                    onCheckedChange = null
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = option
                )
            }
        }
    }
}

@Composable
fun FillInQuestionAnswerForm(
    textFieldState: TextFieldState
) {
    TextField(
        modifier = Modifier.fillMaxWidth(),
        state = textFieldState
    )
}

@Composable
fun MultipleChoiceQuestionAnswerForm(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (option == selectedOption),
                        onClick = { onOptionSelected(option) },
                        role = Role.RadioButton
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (option == selectedOption),
                    onClick = null
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = option
                )
            }
        }
    }
}