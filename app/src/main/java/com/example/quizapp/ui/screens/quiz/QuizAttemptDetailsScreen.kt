package com.example.quizapp.ui.screens.quiz

import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizapp.data.model.Attempt
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.QuestionAttempt
import com.example.quizapp.data.model.QuestionType

@Composable
fun QuizAttemptsDetailsScreen(
    attempt: Attempt?,
    topicName: String?,
    onTopAppBarBackClick: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        contentWindowInsets = WindowInsets(),
        topBar = {
            AttemptDetailsTopAppBar(
                title = { Text(text = "$topicName topic - Attempt ${attempt?.attemptNumber}") },
                scrollBehavior = scrollBehavior,
                onBackClick = onTopAppBarBackClick
            )
        }
    ) { padding ->
        if (attempt == null) {
            Box() { }
        }
        else {
            QuestionDetailsList(
                modifier = Modifier.padding(
                    top = padding.calculateTopPadding() + 12.dp,
                    bottom = padding.calculateBottomPadding(),
                    start = 14.dp,
                    end = 14.dp
                ),
                attempt = attempt)
        }
    }
}

@Composable
fun AttemptDetailsTopAppBar(
    title: @Composable () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    onBackClick: () -> Unit
) {
    CenterAlignedTopAppBar(
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        title = title,
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back button")
            }
        }
    )
}

@Composable
fun QuestionDetailsList(modifier: Modifier = Modifier, attempt: Attempt) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(attempt.questionAttempts) { questionAttempt ->
            QuestionDetailsCard(questionAttempt = questionAttempt)
        }
    }
}

@Composable
fun FillInQuestionAttempt(attempt: String, question: Question, isCorrect: Boolean) {
    val isCorrectIcon = if (isCorrect) Icons.Filled.CheckCircleOutline else Icons.Filled.RemoveCircleOutline

    Column() {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = "Your answer: $attempt")
            Spacer(modifier = Modifier.width(12.dp))
            Icon(imageVector = isCorrectIcon, contentDescription = null)
        }
        Text(text = "Correct answer: ${question.correctAnswer}")
    }
}

@Composable
fun MultipleChoiceQuestionAttempt(questionAttempt: QuestionAttempt, isCorrect: Boolean) {
    val isCorrectIcon = if (isCorrect) Icons.Filled.CheckCircleOutline else Icons.Filled.RemoveCircleOutline

    Column() {
        Text(text = "Your answer:")
        questionAttempt.question.options?.forEach { option ->
            val isUserAttempt = option.trim().equals(questionAttempt.userAnswer.trim(), true)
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
                    Icon(imageVector = isCorrectIcon, contentDescription = null)
                }
            }
        }
        Text(text = "Correct answer: ${questionAttempt.question.correctAnswer}")
    }
}

@Composable
fun QuestionDetailsCard(modifier: Modifier = Modifier, questionAttempt: QuestionAttempt) {
    Card(
        modifier = modifier
    ) {
        val isCorrect = questionAttempt.isCorrect
        val scoreColor = when {
            isCorrect -> Color(0xff62a865)
            else -> Color(0xfffa5f5f)
        }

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
                        text = if (isCorrect) "1/1" else "0/1",
                        fontWeight = FontWeight.ExtraBold,
                        color = scoreColor,
                        fontSize = 16.sp
                    )
                }
            }
            when (questionAttempt.question.type) {
                QuestionType.FILL_IN -> { FillInQuestionAttempt(attempt = questionAttempt.userAnswer, question = questionAttempt.question, isCorrect = isCorrect) }
                QuestionType.MULTIPLE_CHOICE -> { MultipleChoiceQuestionAttempt(questionAttempt = questionAttempt, isCorrect = isCorrect) }
            }
        }
    }
}
