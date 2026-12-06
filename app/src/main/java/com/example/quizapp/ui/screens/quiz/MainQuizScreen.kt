package com.example.quizapp.ui.screens.quiz

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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

    var attemptFilters by rememberSaveable { mutableStateOf(AttemptFilters()) }
    var selectedAttemptSortOption by rememberSaveable { mutableStateOf(AttemptSortOption.START_TIME_DESC) }

    val earliestAttemptDate = remember(attempts) { attempts.minOfOrNull { it.start } }
    val latestAttemptDate = remember(attempts) { attempts.maxOfOrNull { it.end } }

    val sortedAndFilteredAttempts = remember(attempts, selectedAttemptSortOption, attemptFilters) {
        attempts.applyFilters(attemptFilters).let { list ->
            when (selectedAttemptSortOption) {
                AttemptSortOption.SCORE_ASC -> list.sortedBy { it.score.toFloat() / it.totalQuestions.toFloat() }
                AttemptSortOption.SCORE_DESC -> list.sortedByDescending { it.score.toFloat() / it.totalQuestions.toFloat() }
                AttemptSortOption.START_TIME_ASC -> list.sortedBy { it.start }
                AttemptSortOption.START_TIME_DESC -> list.sortedByDescending { it.start }
                AttemptSortOption.TOTAL_TIME_ASC -> list.sortedBy { it.end - it.start }
                AttemptSortOption.TOTAL_TIME_DESC -> list.sortedByDescending { it.end - it.start }
            }
        }
    }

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
                attempts = sortedAndFilteredAttempts,
                attemptsCount = attempts.count(),
                topics = topics,
                onAttemptDetailsClick = { attemptId -> onNavigateToAttemptDetailsScreen(attemptId) },
                onSelectedSortOption = { sortOption -> selectedAttemptSortOption = sortOption },
                selectedSortOption = selectedAttemptSortOption,
                filters = attemptFilters,
                onAttemptsFilter = { filters -> attemptFilters = filters },
                earliestAttemptDate = earliestAttemptDate,
                latestAttemptDate = latestAttemptDate
            )
        }
    }
}