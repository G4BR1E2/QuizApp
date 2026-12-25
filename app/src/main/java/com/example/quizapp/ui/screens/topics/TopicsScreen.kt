package com.example.quizapp.ui.screens.topics

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FlexibleBottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.model.TopicWithQuestionCount
import com.example.quizapp.ui.components.ConfirmDialog

enum class TopicSortOption(val text: String) {
    NAME_ASC("Name ascending (A-Z)"),
    NAME_DESC("Name descending (Z-A)"),
    QUESTION_COUNT_ASC("Questions count ascending"),
    QUESTION_COUNT_DESC("Question count descending"),
    CREATION_DATE_LATEST_FIRST("Creation latest first"),
    CREATION_DATE_OLDEST_FIRST("Creation oldest first")
}

@Composable
fun TopicsScreen(
    viewModel: TopicsViewModel,
    onNavigateToTopicQuestions: (Int) -> Unit,
    onNavigateToNewTopicDialog: () -> Unit,
    onNavigateToEditTopicDialog: (Int) -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(uiState.isEditMode) {
        viewModel.exitEditMode()
    }

    Scaffold(
        topBar = {
            TopicsTopAppBar(
                title =  {
                    Text(
                        text =
                            if (uiState.isEditMode) {
                                when {
                                    uiState.selectedTopicIds.isEmpty() -> "Select questions"
                                    else -> "Selected questions: ${uiState.selectedTopicIds.count()}"
                                }
                            } else { "Topics" }
                    )
                },
                isEnabledEditMode = uiState.isEditMode,
                onCancelEditClick = { viewModel.exitEditMode() },
                onSortOptionSelected = { sortOption -> viewModel.selectSortOption(sortOption) },
                selectedSortOption = uiState.sortOption
            )
        },
        bottomBar = {
            AnimatedVisibility(
                !uiState.isEditMode,
                enter = slideInVertically(
                    initialOffsetY = { it/2 },
                    animationSpec = tween(durationMillis = 150, delayMillis = 150)
                ) + fadeIn(
                    animationSpec = tween(durationMillis = 150, delayMillis = 150)
                ),
                exit = slideOutVertically(
                    targetOffsetY = { it/2 },
                    animationSpec = tween(durationMillis = 150)
                ) + fadeOut(
                    animationSpec = tween(durationMillis = 150)
                )
            ) {
                bottomBar()
            }
        },
        floatingActionButton = {
            AnimatedVisibility(!uiState.isEditMode) {
                ExtendedFloatingActionButton(
                    onClick = onNavigateToNewTopicDialog,
                    icon = { Icon(Icons.Filled.Add, "Add topic")},
                    text = { Text("Add topic") }
                )
            }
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
            Box() {
                Column(modifier = Modifier.padding(padding)) {
                    AnimatedVisibility(uiState.isEditMode) {
                        Row(
                            modifier = Modifier.clickable(
                                onClick = { viewModel.toggleTriStateCheckbox() },
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            TriStateCheckbox(
                                state = uiState.triStateCheckboxState,
                                onClick = { viewModel.toggleTriStateCheckbox() }
                            )
                            Text(text = "Select all")
                        }
                    }
                    TopicList(
                        topics = uiState.topics,
                        isEditMode = uiState.isEditMode,
                        onTopicClick = onNavigateToTopicQuestions,
                        onEditTopicClick = onNavigateToEditTopicDialog,
                        onDeleteTopicClick = { topic ->
                            viewModel.requestSingleDelete(topic)
                        },
                        selectedTopicIds = uiState.selectedTopicIds,
                        onLongTopicClick = { topicId -> viewModel.toggleEditMode(topicId) },
                        onCheckedChanged = { topicId -> viewModel.toggleTopicSelected(topicId) },
                        sortOption = uiState.sortOption
                    )
                }

                AnimatedVisibility(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    visible = uiState.isEditMode,
                    enter = slideInVertically(
                        initialOffsetY = { it/2 },
                        animationSpec = tween(durationMillis = 150, delayMillis = 150)
                    ) + fadeIn(
                        animationSpec = tween(durationMillis = 150, delayMillis = 150)
                    ),
                    exit = slideOutVertically(
                        targetOffsetY = { it/2 },
                        animationSpec = tween(durationMillis = 150)
                    ) + fadeOut(
                        animationSpec = tween(durationMillis = 150)
                    )
                ) {
                    TopicsEditModeBottomBar(
                        buttonEnabled = uiState.selectedTopicIds.isNotEmpty(),
                        onDeleteClick = { viewModel.requestBatchDelete() }
                    )
                }
            }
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

        if (uiState.isOpenDeleteBatchDialog) {
            ConfirmDialog(
                dialogIcon = {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete topic confirm"
                    )
                },
                dialogHeader = {
                    Text(
                        fontSize = 20.sp,
                        text = buildAnnotatedString {
                            append("Are you sure you want to delete the following topics:\n")
                            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                append(viewModel.getTopicNames())
                            }
                        },
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                },
                onDismissRequest = { viewModel.dismissBatchDelete() },
                onConfirmRequest = { viewModel.confirmBatchDelete() }
            )
        }
    }
}

@Composable
fun TopicsEditModeBottomBar(
    buttonEnabled: Boolean,
    onDeleteClick: () -> Unit
) {
    FlexibleBottomAppBar(
        horizontalArrangement = BottomAppBarDefaults.FlexibleFixedHorizontalArrangement
    ) {
        TextButton(
            enabled = buttonEnabled,
            onClick = onDeleteClick
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete selected questions")
                Text("Delete")
            }
        }
    }
}

@Composable
fun TopicsTopAppBar(
    title: @Composable () -> Unit,
    isEnabledEditMode: Boolean,
    onCancelEditClick: () -> Unit,
    onSortOptionSelected: (TopicSortOption) -> Unit,
    selectedSortOption: TopicSortOption?
) {
    CenterAlignedTopAppBar(
        title = title,
        navigationIcon = {
            AnimatedVisibility(
                isEnabledEditMode,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                IconButton(onClick = onCancelEditClick) {
                    Icon(Icons.Filled.Cancel, contentDescription = "Cancel topics edit")
                }
            }
        },
        actions = {
            var expanded by remember { mutableStateOf(false) }

            Box() {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort topics")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    TopicSortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            modifier = Modifier.background(color = if (option == selectedSortOption) Color.DarkGray else Color.Transparent),
                            text = { Text(text = option.text) },
                            onClick = {
                                expanded = false
                                onSortOptionSelected(option)
                            }
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun TopicList(
    topics: List<TopicWithQuestionCount>,
    selectedTopicIds: Set<Int>,
    isEditMode: Boolean,
    modifier: Modifier = Modifier,
    onTopicClick: (Int) -> Unit,
    onLongTopicClick: (Int) -> Unit,
    onEditTopicClick: (Int) -> Unit,
    onDeleteTopicClick: (Topic) -> Unit,
    onCheckedChanged: (Int) -> Unit,
    sortOption: TopicSortOption?
) {
    val state = rememberLazyListState()
    val bottomPadding by animateDpAsState(
        if (isEditMode) { BottomAppBarDefaults.FlexibleBottomAppBarHeight + 12.dp } else 90.dp
    )

    LaunchedEffect(sortOption) {
        state.animateScrollToItem(0)
    }

    LazyColumn(
        state = state,
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomPadding, start = 12.dp, end = 12.dp)
    ) {
        items(topics, key = { it.topic.id }) { item ->
            TopicCard(
                modifier = Modifier.animateItem(),
                topic = item.topic,
                questionCount = item.questionCount,
                onClick = { onTopicClick(item.topic.id) },
                onEditClick = { onEditTopicClick(item.topic.id) },
                onDeleteClick = { onDeleteTopicClick(item.topic) },
                onLongClick = { onLongTopicClick(item.topic.id) },
                isEditMode = isEditMode,
                isChecked = item.topic.id in selectedTopicIds,
                onCheckedChanged = { onCheckedChanged(item.topic.id) }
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
    onDeleteClick: () -> Unit,
    onLongClick: () -> Unit,
    isEditMode: Boolean,
    isChecked: Boolean,
    onCheckedChanged: () -> Unit
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick =
                    if (isEditMode) {
                        onCheckedChanged
                    } else onClick,
                onLongClick = onLongClick
            ),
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

                AnimatedContent(isEditMode) { isEditMode ->
                    if (isEditMode) {
                        Checkbox(
                            modifier = Modifier.requiredSize(24.dp),
                            checked = isChecked,
                            onCheckedChange = { onCheckedChanged() }
                        )
                    } else {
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

                AnimatedVisibility(!isEditMode) {
                    Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = "View questions")
                }
            }
        }
    }
}