package com.example.quizapp.ui.screens.quiz.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.quizapp.navigation.QuizSource

enum class QuizTypeFilter(val text: String) {
    ALL("All"),
    TOPIC("Topic"),
    CUSTOM_QUIZ("Custom quiz")
}

@Composable
fun ChooseQuizTopicTab(
    modifier: Modifier = Modifier,
    quizzes: List<QuizItem>,
    onQuizPlay: (QuizSource) -> Unit,
    onAddTopic: () -> Unit,
    onAddQuestion: (Int) -> Unit,
    onAddCustomQuizClick: () -> Unit,
    onSelectQuizTypeFilter: (QuizTypeFilter) -> Unit,
    selectedQuizTypeFilter: QuizTypeFilter,
    quizzesCount: Int,
    onEditCustomQuizClick: (Int) -> Unit,
    onDeleteCustomQuizClick: (Int) -> Unit
) {
    if (quizzesCount == 0) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    textAlign = TextAlign.Center,
                    text = "No topics to play. Create a topic and its questions to play it."
                )

                Text(
                    modifier = Modifier.clickable(
                        onClick = onAddTopic
                    ),
                    text = "Add topic +",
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
        QuizList(
            modifier = modifier,
            quizzes = quizzes,
            onPlayQuizClick = { quizSource -> onQuizPlay(quizSource) },
            onAddQuestionClick = onAddQuestion,
            onAddCustomQuizClick = onAddCustomQuizClick,
            onFilterChipClick = { quizType -> onSelectQuizTypeFilter(quizType) },
            selectedQuizTypeFilter = selectedQuizTypeFilter,
            onEditCustomQuizClick = { customQuizId -> onEditCustomQuizClick(customQuizId) },
            onDeleteCustomQuizClick = { customQuizId -> onDeleteCustomQuizClick(customQuizId) }
        )
    }
}

@Composable
fun QuizHeader(
    onFilterChipClick: (QuizTypeFilter) -> Unit,
    onAddCustomQuizClick: () -> Unit,
    selectedFilter: QuizTypeFilter
) {
    var isExpanded by rememberSaveable() { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f
    )

    Row(
        modifier = Modifier
            .background(color = MaterialTheme.colorScheme.surface)
            .padding(vertical = 6.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f, false)
                .clickable(
                    onClick = { isExpanded = !isExpanded },
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                )
        ) {
            Icon(
                modifier = Modifier
                    .size(32.dp)
                    .align(Alignment.CenterVertically)
                    .rotate(arrowRotation),
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null
            )
            AnimatedContent(isExpanded) { expanded ->
                if (expanded) {
                    FlowRow(
                        modifier = Modifier,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuizTypeFilter.entries.forEach { filter ->
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { onFilterChipClick(filter) },
                                label = {
                                    Text(
                                        text = filter.text
                                    )
                                }
                            )
                        }
                    }
                } else {
                    LazyRow(
                        modifier = Modifier,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(QuizTypeFilter.entries, key = { it.name }) { filter ->
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { onFilterChipClick(filter) },
                                label = {
                                    Text(
                                        text = filter.text
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        ElevatedButton(onClick = onAddCustomQuizClick) {
            Text(text = "Custom quiz")
            Spacer(modifier = Modifier.width(4.dp))
            Icon(imageVector = Icons.Filled.Add, contentDescription = "Add custom quiz")
        }
    }
}

@Composable
fun QuizList(
    modifier: Modifier = Modifier,
    quizzes: List<QuizItem>,
    onPlayQuizClick: (QuizSource) -> Unit,
    onAddQuestionClick: (Int) -> Unit,
    onAddCustomQuizClick: () -> Unit,
    onFilterChipClick: (QuizTypeFilter) -> Unit,
    selectedQuizTypeFilter: QuizTypeFilter,
    onEditCustomQuizClick: (Int) -> Unit,
    onDeleteCustomQuizClick: (Int) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        stickyHeader {
            QuizHeader(
                onFilterChipClick = { filter -> onFilterChipClick(filter) },
                onAddCustomQuizClick = onAddCustomQuizClick,
                selectedFilter = selectedQuizTypeFilter
            )
        }

        if (quizzes.isNotEmpty()) {
            items(quizzes) { quizItem ->
                QuizCard(
                    quiz = quizItem,
                    onPlayClick = {
                        val source = when (quizItem) {
                            is QuizItem.CustomQuizItem -> QuizSource.CustomQuiz(quizItem.customQuizId)
                            is QuizItem.TopicQuiz -> QuizSource.Topic(quizItem.topicId)
                        }
                        onPlayQuizClick(source)
                    },
                    onAddQuestionClick = { },
                    onEditClick = {
                        when (quizItem) {
                            is QuizItem.CustomQuizItem -> onEditCustomQuizClick(quizItem.customQuizId)
                            is QuizItem.TopicQuiz -> Unit
                        }
                    },
                    onDeleteClick = {
                        when (quizItem) {
                            is QuizItem.CustomQuizItem -> onDeleteCustomQuizClick(quizItem.customQuizId)
                            is QuizItem.TopicQuiz -> Unit
                        }
                    }
                )
            }
        } else {
            item {
                Box(
                    modifier = Modifier
                        .fillParentMaxHeight(0.7f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        modifier = Modifier.padding(20.dp),
                        text = "No quizzes match the selected filters.",
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun QuizTag(
    modifier: Modifier = Modifier,
    text: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            text = text,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun QuizCard(
    modifier: Modifier = Modifier,
    quiz: QuizItem,
    onPlayClick: () -> Unit,
    onAddQuestionClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val numberOfQuestions = quiz.questionCount
    val hasQuestions = numberOfQuestions > 0
    val bestAttemptPercent = quiz.bestAttemptPercent

    ElevatedCard(
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.weight(1f, false),
                    text = quiz.title,
                    style = MaterialTheme.typography.titleLarge
                )

                when (quiz) {
                    is QuizItem.CustomQuizItem -> {
                        Row(
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = onEditClick,
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = "Edit",
                                )
                            }
                            IconButton(
                                onClick = onDeleteClick,
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "DeleteTopicIcon",
                                )
                            }
                        }
                    }
                    is QuizItem.TopicQuiz -> {
                        ElevatedButton(
                            modifier = Modifier.align(Alignment.Top),
                            elevation = ButtonDefaults.elevatedButtonElevation(
                                defaultElevation = 8.dp,
                                pressedElevation = 0.dp,
                            ),
                            enabled = hasQuestions,
                            onClick = onPlayClick
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Play quiz"
                            )
                            Text(text = "PLAY")
                        }
                    }
                }
            }

            val description = quiz.description
            if (!description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuizTag(
                    text = if (numberOfQuestions == 1) "$numberOfQuestions Question" else "$numberOfQuestions Questions"
                )

                QuizTag(
                    text = if (bestAttemptPercent == null) "No attempts" else "Best: $bestAttemptPercent%"
                )

                QuizTag(
                    text = when (quiz) {
                        is QuizItem.TopicQuiz -> "Topic"
                        is QuizItem.CustomQuizItem -> "Custom"
                    }
                )
            }

            if (!hasQuestions) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.Yellow.copy(alpha = 0.4f))
                        .padding(vertical = 4.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f, false)) {
                        Text(
                            text = "Add a question to play this quiz.",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            modifier = Modifier.clickable(
                                onClick = onAddQuestionClick
                            ),
                            text = "Add question +",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = MaterialTheme.colorScheme.primary,
                                textDecoration = TextDecoration.Underline,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = "Add questions to play this topic"
                    )
                }
            }

            when (quiz) {
                is QuizItem.CustomQuizItem -> {
                    ElevatedButton(
                        modifier = Modifier.align(Alignment.End),
                        elevation = ButtonDefaults.elevatedButtonElevation(
                            defaultElevation = 8.dp,
                            pressedElevation = 0.dp,
                        ),
                        enabled = hasQuestions,
                        onClick = onPlayClick
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Play quiz"
                        )
                        Text(text = "PLAY")
                    }
                }
                is QuizItem.TopicQuiz -> Unit
            }
        }
    }
}