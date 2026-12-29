package com.example.quizapp.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.data.database.dao.AttemptWithTitle
import com.example.quizapp.data.model.Topic
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    bottomBar: @Composable () -> Unit,
    onAddTopicClick: () -> Unit,
    onPlayTopicClick: (Int) -> Unit,
    onRetryLatestAttemptClick: (Int?) -> Unit,
    onAttemptCardClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            HomeTopAppBar(
                onAddTopicClick = onAddTopicClick,
                topicsCount = uiState.topicsCount
            )
        },
        bottomBar = bottomBar
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                RecommendedQuizCard(
                    topic = uiState.recommendedQuiz,
                    onPlayTopicClick = { topicId -> onPlayTopicClick(topicId) },
                    onAddTopicClick = onAddTopicClick
                )
            }

            item {
                ProgressSummaryStrip(
                    quizzesCompleted = uiState.quizzesCompleted,
                    averageScorePercent = uiState.averageScorePercent,
                    streakDays = uiState.streakDays
                )
            }

            item {
                val latestAttempt = uiState.latestAttemptWithTitle
                if (latestAttempt != null) {
                    LatestAttemptCard(
                        attemptWithTitle = latestAttempt,
                        onClick = { attemptId -> onAttemptCardClick(attemptId) },
                        onRetryClick = { topicId -> onRetryLatestAttemptClick(topicId) }
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    text: String,
    stat: String
) {
    OutlinedCard(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .width(160.dp)
                .height(120.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMediumEmphasized,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stat,
                style = MaterialTheme.typography.titleLargeEmphasized,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LatestAttemptCard(
    modifier: Modifier = Modifier,
    attemptWithTitle: AttemptWithTitle,
    onClick: (Int) -> Unit,
    onRetryClick: (Int?) -> Unit
) {
    val scorePercentage = (attemptWithTitle.attempt.score.toFloat() / attemptWithTitle.attempt.totalQuestions.toFloat()) * 100

    val scoreColor = when {
        scorePercentage >= 80f -> Color(0xff62a865)
        scorePercentage >= 50f -> Color(0xffe8a13c)
        else -> Color(0xfffa5f5f)
    }

    Card(
        modifier = modifier,
        onClick = { onClick(attemptWithTitle.attempt.id) }
    ) {
        Box() {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Latest attempt",
                        style = MaterialTheme.typography.titleLargeEmphasized
                    )

                    Button(onClick = { onRetryClick(attemptWithTitle.attempt.topicId) }) {
                        Text(text = "Retry")
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                HorizontalDivider()

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = attemptWithTitle.title,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Surface(
                        modifier = Modifier.align(Alignment.Top),
                        shape = RoundedCornerShape(12.dp),
                        color = scoreColor.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, scoreColor)
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            text = "${scorePercentage.roundToInt()}%",
                            fontWeight = FontWeight.ExtraBold,
                            color = scoreColor,
                            fontSize = 16.sp
                        )
                    }
                }

                Text(
                    text = "Score: ${attemptWithTitle.attempt.score}/${attemptWithTitle.attempt.totalQuestions}"
                )

                Text(
                    text = "Total time: ${(attemptWithTitle.attempt.end - attemptWithTitle.attempt.start).milliseconds.inWholeSeconds}s"
                )
            }

            Icon(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null
            )
        }
    }
}

@Composable
fun ProgressSummaryStrip(
    quizzesCompleted: Int,
    averageScorePercent: Float,
    streakDays: Int
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StatCard(
                text = "Quizzes completed",
                stat = "$quizzesCompleted"
            )
        }
        item {
            StatCard(
                text = "Average score percent",
                stat = "$averageScorePercent%"
            )
        }
        item {
            StatCard(
                text = "Streak",
                stat = "$streakDays ${if (streakDays == 1) "day" else "days"}"
            )
        }
    }
}

@Composable
fun HomeTopAppBar(
    onAddTopicClick: () -> Unit,
    topicsCount: Int
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary,
            subtitleContentColor = MaterialTheme.colorScheme.secondary
        ),
        title = {
            Text(text = "Home Screen")
        },
        subtitle = {
            Text(text =  if (topicsCount == 1) "1 topic" else "$topicsCount topics")
        },
        actions = {
            IconButton(onClick = onAddTopicClick) {
                Icon(imageVector = Icons.Filled.AddBox, contentDescription = "Add topic")
            }
        }
    )
}

@Composable
fun RecommendedQuizCard(
    modifier: Modifier = Modifier,
    topic: Topic?,
    onPlayTopicClick: (Int) -> Unit,
    onAddTopicClick: () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (topic != null) {
                Text(
                    text = "Recommended topic",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = topic.name,
                    style = MaterialTheme.typography.titleLargeEmphasized
                )
                if (topic.description != null) {
                    Text(
                        text = topic.description,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                Button(
                    modifier = Modifier.align(Alignment.End),
                    onClick = { onPlayTopicClick(topic.topicId) }
                ) {
                    Text("Play Now")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Create your first topic",
                        style = MaterialTheme.typography.titleLarge
                    )
                    FilledIconButton(
                        onClick = onAddTopicClick,
                        shape = IconButtonDefaults.smallSquareShape
                    ) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "Add topic")
                    }
                }
            }
        }
    }
}