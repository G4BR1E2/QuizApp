package com.example.quizapp.ui.screens.quiz

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.navigation.QuizSource

enum class QuizTab(val title: String) {
    CHOOSE_QUIZ_TOPIC("Quizzes"),
    QUIZ_ATTEMPTS("Attempts")
}

@Composable
fun MainQuizScreen(
    viewModel: QuizOverviewViewModel,
    onNavigateToQuizPlayScreen: (QuizSource) -> Unit,
    onNavigateToNewTopicDialog: () -> Unit,
    onNavigateToNewQuestionDialog: (Int) -> Unit,
    onNavigateToAttemptDetailsScreen: (Int) -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = bottomBar
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SecondaryTabRow(selectedTabIndex = uiState.selectedTab.ordinal) {
                QuizTab.entries.forEach { tab ->
                    Tab(
                        selected = tab.ordinal == uiState.selectedTab.ordinal,
                        onClick = { viewModel.selectTab(tab)},
                        text = { Text(text = tab.title) }
                    )
                }
            }

            when (uiState.selectedTab) {
                QuizTab.CHOOSE_QUIZ_TOPIC -> ChooseQuizTopicTab(
                    modifier = Modifier.fillMaxSize(),
                    quizzes = uiState.quizzes,
                    questions = uiState.questions,
                    attempts = uiState.allAttempts,
                    onTopicPlay = { quizSource -> onNavigateToQuizPlayScreen(quizSource) },
                    onAddTopic = onNavigateToNewTopicDialog,
                    onAddQuestion = { topicId -> onNavigateToNewQuestionDialog(topicId) }
                )
                QuizTab.QUIZ_ATTEMPTS -> QuizAttemptsTab(
                    modifier = Modifier.fillMaxSize(),
                    quizzes = uiState.quizzes,
                    attempts = uiState.filteredAttempts,
                    attemptsCount = uiState.allAttempts.count(),
                    topics = uiState.topics,
                    onAttemptDetailsClick = { attemptId -> onNavigateToAttemptDetailsScreen(attemptId) },
                    onSelectedSortOption = { sortOption -> viewModel.selectSortOption(sortOption)},
                    selectedSortOption = uiState.attemptSortOption,
                    filters = uiState.attemptFilters,
                    onAttemptsFilter = { filters -> viewModel.updateFilters(filters) },
                    earliestAttemptDate = uiState.earliestAttemptDate,
                    latestAttemptDate = uiState.latestAttemptDate
                )
            }
        }
    }
}
