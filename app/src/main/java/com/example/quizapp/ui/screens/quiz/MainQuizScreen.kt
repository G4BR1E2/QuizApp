package com.example.quizapp.ui.screens.quiz

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.viewmodel.QuizViewModel

enum class QuizTab(val title: String) {
    CHOOSE_QUIZ_TOPIC("Quizzes"),
    QUIZ_ATTEMPTS("Attempts")
}

@Composable
fun MainQuizScreen(
    viewModel: QuizViewModel,
    onNavigateToQuizPlayScreen: (Int) -> Unit,
    onNavigateToNewTopicDialog: () -> Unit,
    onNavigateToNewQuestionDialog: (Int) -> Unit,
    onNavigateToAttemptDetailsScreen: (Int) -> Unit
) {
    val selectedDestination = rememberSaveable { mutableStateOf(QuizTab.CHOOSE_QUIZ_TOPIC) }
    val topics by viewModel.topics.collectAsStateWithLifecycle()
    val questions by viewModel.questions.collectAsStateWithLifecycle()
    val attempts by viewModel.attempts.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        SecondaryTabRow(selectedTabIndex = selectedDestination.value.ordinal) {
            QuizTab.entries.forEach { tab ->
                Tab(
                    selected = tab.ordinal == selectedDestination.value.ordinal,
                    onClick = { selectedDestination.value = tab},
                    text = { Text(text = tab.title) }
                )
            }
        }

        when (selectedDestination.value) {
            QuizTab.CHOOSE_QUIZ_TOPIC -> ChooseQuizTopicTab(
                modifier = Modifier.fillMaxSize(),
                topics = topics,
                questions = questions,
                attempts = attempts,
                onTopicPlay = { topicId -> onNavigateToQuizPlayScreen(topicId) },
                onAddTopic = onNavigateToNewTopicDialog,
                onAddQuestion = { topicId -> onNavigateToNewQuestionDialog(topicId) }
            )
            QuizTab.QUIZ_ATTEMPTS -> QuizAttemptsTab(
                modifier = Modifier.fillMaxSize(),
                attempts = attempts,
                topics = topics,
                onAttemptDetailsClick = { attemptId -> onNavigateToAttemptDetailsScreen(attemptId) }
            )
        }
    }
}