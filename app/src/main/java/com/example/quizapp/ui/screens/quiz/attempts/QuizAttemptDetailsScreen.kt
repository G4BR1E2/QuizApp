package com.example.quizapp.ui.screens.quiz.attempts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.TableRows
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.data.model.Attempt
import com.example.quizapp.data.model.QuestionAnswer
import com.example.quizapp.data.model.QuestionAttempt
import com.example.quizapp.data.model.QuestionType
import com.example.quizapp.ui.screens.quiz.attempts.components.AttemptDetailsSummary


enum class DisplayAxis(val text: String) {
    HORIZONTAL("Horizontal"),
    VERTICAL("Vertical")
}

@Composable
fun QuizAttemptsDetailsScreen(
    viewModel: AttemptDetailsViewModel,
    onBackClick: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var displayAxis by rememberSaveable { mutableStateOf(DisplayAxis.VERTICAL) }

    Scaffold(
        contentWindowInsets = WindowInsets(),
        topBar = {
            AttemptDetailsTopAppBar(
                title = { Text(text = "${uiState.title ?: "Unknown"} topic - Attempt ${uiState.attempt?.attemptNumber}") },
                scrollBehavior = scrollBehavior,
                onBackClick = onBackClick,
                displayAxis = displayAxis,
                onDisplayAxisClick = { axis -> displayAxis = axis }
            )
        }
    ) { padding ->
        val attempt = uiState.attempt
        if (attempt == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        textAlign = TextAlign.Center,
                        text = "This attempt doesn't exist or was deleted."
                    )

                    Text(
                        modifier = Modifier.clickable(
                            onClick = onBackClick
                        ),
                        text = "Go back",
                        style = TextStyle(
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
        else {
            QuestionDetailsList(
                modifier = Modifier.padding(padding),
                attempt = attempt,
                displayAxis = displayAxis
            )
        }
    }
}

@Composable
fun AttemptDetailsCard(modifier: Modifier = Modifier, attempt: Attempt) {
    OutlinedCard(
        modifier = modifier,
        shape = RectangleShape,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
    ) {
        AttemptDetailsSummary(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            attempt = attempt
        )
    }
}

@Composable
fun AttemptDetailsTopAppBar(
    title: @Composable () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    onBackClick: () -> Unit,
    displayAxis: DisplayAxis,
    onDisplayAxisClick: (DisplayAxis) -> Unit
) {
    CenterAlignedTopAppBar(
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        title = title,
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back button")
            }
        },
        actions = {
            var expanded by remember { mutableStateOf(false) }
            val axisIcon = when (displayAxis) {
                DisplayAxis.HORIZONTAL -> Icons.Filled.ViewColumn
                DisplayAxis.VERTICAL -> Icons.Filled.TableRows
            }

            Box() {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(imageVector = axisIcon, contentDescription = "Display axis")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DisplayAxis.entries.forEach { axis ->
                        DropdownMenuItem(
                            text = { Text(text = axis.text) },
                            onClick = {
                                expanded = false
                                onDisplayAxisClick(axis)
                            }
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun QuestionDetailsList(
    modifier: Modifier = Modifier,
    attempt: Attempt,
    displayAxis: DisplayAxis
) {
    val questionAttempts = attempt.questionAttempts
    val pagerState = rememberPagerState { questionAttempts.count() }

    when (displayAxis) {
        DisplayAxis.HORIZONTAL -> {
            Box(modifier = modifier.fillMaxSize()) {
                AttemptDetailsCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.TopCenter),
                    attempt = attempt
                )
                HorizontalPager(
                    modifier = modifier
                        .fillMaxSize()
                        .align(Alignment.Center),
                    state = pagerState,
                    verticalAlignment = Alignment.CenterVertically,
                    pageSpacing = 16.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) { page ->
                    QuestionDetailsCard(questionAttempt = questionAttempts[page])
                }
            }
        }
        DisplayAxis.VERTICAL -> {
            LazyColumn(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                item {
                    AttemptDetailsCard(
                        modifier = Modifier.fillMaxWidth(),
                        attempt = attempt
                    )
                }

                items(questionAttempts) { questionAttempt ->
                    QuestionDetailsCard(questionAttempt = questionAttempt)
                }
            }
        }
    }
}

@Composable
fun MultipleSelectionQuestionAttempt(
    questionAttempt: QuestionAttempt,
    isCorrectIcon: @Composable () -> Unit
) {
    Column() {
        Text(text = "Your answer:")
        Column(
            modifier = Modifier.padding(start = 20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            questionAttempt.question.options?.forEach { option ->
                val userAnswers = (questionAttempt.userAnswer as? QuestionAnswer.Multiple)?.answers?.map {
                    it.trim().lowercase()
                }?.toSet().orEmpty()
                val isUserAttempt = option.trim().lowercase() in userAnswers

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isUserAttempt,
                        onCheckedChange = null,
                        enabled = false
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = option
                    )
                    if (isUserAttempt) {
                        Spacer(modifier = Modifier.width(12.dp))
                        isCorrectIcon()
                    }
                }
            }
        }
        Text(text = "Correct answer: ${questionAttempt.question.correctAnswer.formatted()}")
    }
}

@Composable
fun FillInQuestionAttempt(
    attempt: String,
    correctAnswer: String,
    isCorrectIcon: @Composable () -> Unit
) {
    Column() {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = "Your answer: $attempt")
            Spacer(modifier = Modifier.width(12.dp))
            isCorrectIcon()
        }
        Text(text = "Correct answer: $correctAnswer")
    }
}

@Composable
fun MultipleChoiceQuestionAttempt(
    questionAttempt: QuestionAttempt,
    isCorrectIcon: @Composable () -> Unit
) {
    Column() {
        Text(text = "Your answer:")
        Column(
            modifier = Modifier.padding(start = 20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            questionAttempt.question.options?.forEach { option ->
                val isUserAttempt = option.trim().equals(
                    (questionAttempt.userAnswer as QuestionAnswer.Single).answer,
                    true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isUserAttempt,
                        onClick = null,
                        enabled = false
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = option
                    )
                    if (isUserAttempt) {
                        Spacer(modifier = Modifier.width(12.dp))
                        isCorrectIcon()
                    }
                }
            }
        }
        Text(text = "Correct answer: ${questionAttempt.question.correctAnswer.formatted()}")
    }
}

@Composable
fun QuestionDetailsCard(
    modifier: Modifier = Modifier,
    questionAttempt: QuestionAttempt
) {
    val isCorrect = questionAttempt.isCorrect
    val scoreColor = when {
        isCorrect -> Color(0xff62a865)
        else -> Color(0xfffa5f5f)
    }
    val isCorrectIconImageVector = if (isCorrect) Icons.Filled.CheckCircleOutline else Icons.Filled.RemoveCircleOutline
    val isCorrectIcon: @Composable () -> Unit = {
        Icon(imageVector = isCorrectIconImageVector, tint = scoreColor, contentDescription = null)
    }

    Card(
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = questionAttempt.question.questionText,
                    style = MaterialTheme.typography.titleMedium
                )
                Surface(
                    modifier = Modifier.align(Alignment.Top),
                    shape = RoundedCornerShape(12.dp),
                    color = scoreColor.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, scoreColor)
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        text = if (isCorrect) "1/1" else "0/1",
                        fontWeight = FontWeight.ExtraBold,
                        color = scoreColor,
                        fontSize = 16.sp
                    )
                }
            }
            when (questionAttempt.question.type) {
                QuestionType.FILL_IN -> {
                    FillInQuestionAttempt(
                        attempt = questionAttempt.userAnswer.formatted(),
                        correctAnswer = questionAttempt.question.correctAnswer.formatted(),
                        isCorrectIcon = isCorrectIcon
                    )
                }
                QuestionType.MULTIPLE_CHOICE -> {
                    MultipleChoiceQuestionAttempt(
                        questionAttempt = questionAttempt,
                        isCorrectIcon = isCorrectIcon
                    )
                }
                QuestionType.TRUE_FALSE -> {
                    MultipleChoiceQuestionAttempt(
                        questionAttempt = questionAttempt,
                        isCorrectIcon = isCorrectIcon
                    )
                }
                QuestionType.MULTIPLE_SELECTION -> {
                    MultipleSelectionQuestionAttempt(
                        questionAttempt = questionAttempt,
                        isCorrectIcon = isCorrectIcon
                    )
                }
            }
        }
    }
}
