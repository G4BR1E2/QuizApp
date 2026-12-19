package com.example.quizapp.ui.screens.topics

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.model.TopicWithQuestionCount
import com.example.quizapp.ui.components.ConfirmDialog

@Composable
fun TopicsScreen(
    viewModel: TopicsViewModel,
    onNavigateToTopicQuestions: (Int) -> Unit,
    onNavigateToNewTopicDialog: () -> Unit,
    onNavigateToEditTopicDialog: (Int) -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {

        },
        bottomBar = {
            AnimatedContent(
                targetState = uiState.isEditMode,
            ) { isEditMode ->
                if (isEditMode) {

                } else {
                    bottomBar()
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                modifier = Modifier,
                onClick = onNavigateToNewTopicDialog,
                icon = { Icon(Icons.Filled.Add, "Add topic")},
                text = { Text("Add topic") }
            )
        }
    ) { padding ->
        if (uiState.topics.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    modifier = Modifier.padding(20.dp),
                    text = "No topics yet. Create a topic to get started.",
                    textAlign = TextAlign.Center
                )
            }
        }
        else {
            TopicList(
                modifier = Modifier.padding(padding),
                topics = uiState.topics,
                onTopicClick = onNavigateToTopicQuestions,
                onEditTopicClick = onNavigateToEditTopicDialog,
                onDeleteTopicClick = { topic ->
                    viewModel.requestSingleDelete(topic)
                }
            )
        }

        uiState.topicToDelete?.let { topic ->
            ConfirmDialog(
                dialogIcon = {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete topic confirm"
                    )
                },
                dialogHeader = {
                    Text(
                        fontSize = 24.sp,
                        text = "Are you sure you want to delete the ${topic.name} topic?",
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                },
                onDismissRequest = { viewModel.dismissSingleDelete() },
                onConfirmRequest = { viewModel.confirmSingleDelete() }
            )
        }
    }
}

@Composable
fun TopicList(
    topics: List<TopicWithQuestionCount>,
    modifier: Modifier = Modifier,
    onTopicClick: (Int) -> Unit,
    onEditTopicClick: (Int) -> Unit,
    onDeleteTopicClick: (Topic) -> Unit)
{
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        items(topics, key = { it.topic.id }) { item ->
            TopicCard(
                topic = item.topic,
                questionCount = item.questionCount,
                onClick = { onTopicClick(item.topic.id) },
                onEditClick = { onEditTopicClick(item.topic.id) },
                onDeleteClick = { onDeleteTopicClick(item.topic) }
            )
        }
    }
}

@Composable
fun TopicCard(
    modifier: Modifier = Modifier,
    topic: Topic, onClick: () -> Unit,
    questionCount: Int,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .weight(1f, fill = false),
                    text = topic.name,
                    fontSize = 24.sp,
                )

                Row(modifier = Modifier.align(Alignment.Top)) {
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

            if (!topic.description.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = topic.description,
                    fontSize = 18.sp,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            modifier = Modifier.size(16.dp),
                            imageVector = Icons.Filled.QuestionMark,
                            contentDescription = null
                        )
                        Text(
                            text = if (questionCount == 1) "1 Question" else "$questionCount Questions",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = "View questions")
            }
        }
    }
}