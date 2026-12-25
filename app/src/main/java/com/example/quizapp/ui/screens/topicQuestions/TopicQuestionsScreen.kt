package com.example.quizapp.ui.screens.topicQuestions

import android.os.Parcelable
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FlexibleBottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.QuestionAnswer
import com.example.quizapp.data.model.QuestionType
import com.example.quizapp.ui.components.ConfirmDialog
import kotlinx.parcelize.Parcelize

@Parcelize
data class QuestionFilters(
    val selectedQuestionTypes: Set<QuestionType> = emptySet()
) : Parcelable {
    val hasFilters: Boolean get() = selectedQuestionTypes.isNotEmpty()
}

fun List<Question>.applyQuestionFilters(filters: QuestionFilters): List<Question> {
    return if (filters.hasFilters) this.filter {
        it.type in filters.selectedQuestionTypes
    } else this
}

enum class QuestionSortOption(val text: String) {
    ASC("Ascending (A-Z)"),
    DESC("Descending (Z-A)"),
    CREATION_DATE_LATEST_FIRST("Creation latest first"),
    CREATION_DATE_OLDEST_FIRST("Creation oldest first")
}

@Composable
fun TopicQuestionsScreen(
    viewModel: TopicQuestionsViewModel,
    onTopAppBarBackClick: () -> Unit,
    onNavigateToNewQuestionDialog: (topicId: Int) -> Unit,
    onNavigateToEditQuestionDialog: (questionId: Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    BackHandler(enabled = uiState.isEditMode) {
        viewModel.exitEditMode()
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopicQuestionsTopAppBar(
                title = {
                    Text(
                        text =
                            if (uiState.isEditMode){
                                when {
                                    uiState.selectedQuestionIds.isEmpty() -> "Select questions"
                                    else -> "Selected questions: ${uiState.selectedQuestionIds.count()}"
                                }
                            } else { uiState.topic?.name ?: "" }
                    )
                },
                scrollBehavior = scrollBehavior,
                onBackClick = onTopAppBarBackClick,
                isEnabledEditMode = uiState.isEditMode,
                onCancelEditClick = { viewModel.exitEditMode() },
                onSortOptionSelected = { sortOption -> viewModel.selectSortOption(sortOption) },
                selectedSortOption = uiState.sortOption
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = !uiState.isEditMode,
                enter = scaleIn(
                    animationSpec = tween(durationMillis = 150)
                ) + fadeIn(
                    animationSpec = tween(durationMillis = 150)
                ),
                exit = scaleOut(
                    animationSpec = tween(durationMillis = 150)
                ) + fadeOut(
                    animationSpec = tween(durationMillis = 150)
                )
            ) {
                ExtendedFloatingActionButton(
                    onClick = { onNavigateToNewQuestionDialog(viewModel.topicId) },
                    icon = { Icon(Icons.Filled.Add, "Add question")},
                    text = { Text("Add question") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(padding)) {
                if (uiState.questionCount > 0) {
                    AnimatedContent(uiState.isEditMode) { isEditMode ->
                        if (isEditMode) {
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
                        } else {
                            QuestionFilterChips(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                onChipToggle = { updatedFilters -> viewModel.updateFilters(updatedFilters)},
                                questionFilters = uiState.filters,
                                onFiltersClear = { viewModel.clearFilters() }
                            )
                        }
                    }
                }

                when {
                    uiState.questionCount == 0 -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                modifier = Modifier.padding(20.dp),
                                text = "No questions yet. Add a question to get started.",
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    uiState.displayedQuestions.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "No questions that match the selected filters.",
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    modifier = Modifier.clickable(
                                        onClick = { viewModel.clearFilters() }
                                    ),
                                    text = "Clear filters",
                                    style = TextStyle(
                                        color = MaterialTheme.colorScheme.primary,
                                        textDecoration = TextDecoration.Underline,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        }
                    }
                    else -> {
                        QuestionList(
                            modifier = Modifier.fillMaxSize(),
                            selectedQuestionIds = uiState.selectedQuestionIds,
                            questions = uiState.displayedQuestions,
                            onEditQuestionClick = { questionId -> onNavigateToEditQuestionDialog(questionId) },
                            onDeleteQuestionClick = {
                                    question -> viewModel.requestSingleDelete(question)
                            },
                            onLongQuestionClick = { questionId ->
                                viewModel.toggleEditMode(questionId)
                            },
                            isEditMode = uiState.isEditMode,
                            onCheckedChanged = { questionId ->
                                viewModel.toggleQuestionSelection(questionId)
                            },
                            sortOption = uiState.sortOption
                        )
                    }
                }
            }

            AnimatedVisibility(
                modifier = Modifier.align(Alignment.BottomCenter),
                visible = uiState.isEditMode,
                enter = slideInVertically(
                    initialOffsetY = { it/2 },
                    animationSpec = tween(durationMillis = 150)
                ) + fadeIn(
                    animationSpec = tween(durationMillis = 150)
                ),
                exit = slideOutVertically(
                    targetOffsetY = { it/2 },
                    animationSpec = tween(durationMillis = 150)
                ) + fadeOut(
                    animationSpec = tween(durationMillis = 150)
                )
            ) {
                TopicQuestionsBottomAppBar(
                    buttonEnabled = uiState.selectedQuestionIds.isNotEmpty(),
                    onDeleteClick = { viewModel.requestBatchDelete() }
                )
            }
        }

        if (uiState.questionToDelete != null) {
            ConfirmDialog(
                dialogIcon = {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete question confirm"
                    )
                },
                dialogHeader = {
                    Text(
                        fontSize = 24.sp,
                        text = "Are you sure you want to delete this question?",
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                },
                onDismissRequest = { viewModel.dismissSingleDelete()},
                onConfirmRequest = { viewModel.confirmSingleDelete() }
            )
        }

        if (uiState.isOpenDeleteBatchDialog) {
            val questionCount = uiState.selectedQuestionIds.count()
            ConfirmDialog(
                dialogIcon = {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete question batch confirm"
                    )
                },
                dialogHeader = {
                    Text(
                        text = "Are you sure you want to delete $questionCount ${if (questionCount == 1) "question" else "Questions"}?"
                    )
                },
                onDismissRequest = { viewModel.dismissBatchDelete() },
                onConfirmRequest = { viewModel.confirmBatchDelete() }
            )
        }
    }
}

@Composable
fun QuestionFilterChips(
    modifier: Modifier = Modifier,
    onChipToggle: (QuestionFilters) -> Unit,
    questionFilters: QuestionFilters,
    onFiltersClear: () -> Unit
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilterChip(
            onClick = onFiltersClear,
            selected = questionFilters.selectedQuestionTypes.isEmpty(),
            label = { Text("All") },
            leadingIcon =
                if (questionFilters.selectedQuestionTypes.isEmpty()) {
                    { Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                } else null
        )

        QuestionType.entries.forEach { type ->
            FilterChip(
                onClick = {
                    val selectedQuestionTypes = questionFilters.selectedQuestionTypes

                    val updatedFilters = questionFilters.copy(
                        selectedQuestionTypes =
                            if (selectedQuestionTypes.contains(type)) {
                                selectedQuestionTypes.minus(type)
                            }
                            else when {
                                selectedQuestionTypes.count() + 1 == QuestionType.entries.count() -> emptySet()
                                else -> selectedQuestionTypes.plus(type)
                            }
                    )

                    onChipToggle(updatedFilters)
                },
                selected = questionFilters.selectedQuestionTypes.contains(type),
                label = { Text(type.text) },
                leadingIcon =
                    if (questionFilters.selectedQuestionTypes.contains(type)) {
                        { Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null
            )
        }
    }
}

@Composable
fun TopicQuestionsBottomAppBar(
    buttonEnabled: Boolean,
    onDeleteClick: () -> Unit
) {
    FlexibleBottomAppBar(
        horizontalArrangement = BottomAppBarDefaults.FlexibleFixedHorizontalArrangement,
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
fun TopicQuestionsTopAppBar(
    title: @Composable () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    onBackClick: () -> Unit,
    isEnabledEditMode: Boolean,
    onCancelEditClick: () -> Unit,
    onSortOptionSelected: (QuestionSortOption) -> Unit,
    selectedSortOption: QuestionSortOption?
) {
    CenterAlignedTopAppBar(
        title = title,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        navigationIcon = {
            AnimatedContent(
                targetState = isEnabledEditMode
            ) { isEditMode ->
                if (isEditMode) {
                    IconButton(onClick = onCancelEditClick) {
                        Icon(Icons.Filled.Cancel, contentDescription = "Cancel questions edit")
                    }
                } else {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back button")
                    }
                }
            }
        },
        actions = {
            var expanded by remember { mutableStateOf(false) }

            Box() {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort questions")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    QuestionSortOption.entries.forEach { option ->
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
fun QuestionList(
    modifier: Modifier = Modifier,
    questions: List<Question>,
    selectedQuestionIds: Set<Int>,
    onEditQuestionClick: (Int) -> Unit,
    onDeleteQuestionClick: (Question) -> Unit,
    onLongQuestionClick: (Int) -> Unit,
    isEditMode: Boolean,
    onCheckedChanged: (Int) -> Unit,
    sortOption: QuestionSortOption?
) {
    val listState = rememberLazyListState()
    val bottomPadding by animateDpAsState(
        if (isEditMode) { BottomAppBarDefaults.FlexibleBottomAppBarHeight + 12.dp } else 90.dp
    )

    LaunchedEffect(questions.maxOfOrNull { it.id }, sortOption) {
        listState.animateScrollToItem(0)
    }

    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomPadding, start = 12.dp, end = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(questions, key = { it.id }) { question ->
            QuestionCard(
                modifier = Modifier.animateItem(),
                question = question,
                onEditClick = { onEditQuestionClick(question.id) },
                onDeleteClick = { onDeleteQuestionClick(question) },
                onLongClick = { onLongQuestionClick(question.id) },
                isEditMode = isEditMode,
                isChecked = question.id in selectedQuestionIds,
                onCheckChanged = { onCheckedChanged(question.id) }
            )
        }
    }
}

@Composable
fun QuestionCard(
    modifier: Modifier = Modifier,
    question: Question,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onLongClick: () -> Unit,
    isEditMode: Boolean,
    isChecked: Boolean,
    onCheckChanged: () -> Unit
) {
    var expanded by rememberSaveable(isEditMode) { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
    )

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {
                    if (!isEditMode) expanded = !expanded else onCheckChanged()
                },
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Box() {
            Column(
                modifier = Modifier.padding(top = 4.dp, bottom = 10.dp, start = 10.dp, end = 10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.Filled.QuestionMark,
                        contentDescription = "Question"
                    )

                    AnimatedContent(isEditMode) { isEditMode ->
                        if (isEditMode) {
                            Checkbox(
                                modifier = Modifier.requiredSize(24.dp),
                                checked = isChecked,
                                onCheckedChange = { onCheckChanged() }
                            )
                        } else {
                            Row() {
                                IconButton(
                                    onClick = onEditClick,
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.Edit,
                                        contentDescription = "EditQuestionIcon",
                                    )
                                }
                                IconButton(
                                    onClick = onDeleteClick,
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "DeleteQuestionIcon",
                                    )
                                }
                            }
                        }
                    }
                }
                Text(
                    modifier = Modifier,
                    text = question.questionText,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                )

                AnimatedVisibility(
                    modifier = Modifier.fillMaxWidth(),
                    visible = expanded && !isEditMode,
                    enter = expandVertically(expandFrom = Alignment.Top),
                    exit = shrinkVertically(shrinkTowards = Alignment.Top)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (!question.options.isNullOrEmpty()) {
                            Row(modifier = Modifier) {
                                Text(
                                    text = "Choices:",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp
                                )
                            }
                            Column(modifier = Modifier.padding(start = 20.dp)) {
                                question.options.forEach { choice ->
                                    val icon = if (question.type == QuestionType.MULTIPLE_CHOICE || question.type == QuestionType.TRUE_FALSE) {
                                        if (choice == (question.correctAnswer as? QuestionAnswer.Single)?.answer) {
                                            Icons.Filled.RadioButtonChecked
                                        } else {
                                            Icons.Filled.RadioButtonUnchecked
                                        }
                                    } else {
                                        if (choice in ((question.correctAnswer as? QuestionAnswer.Multiple)?.answers
                                                ?: emptySet()) && question.type == QuestionType.MULTIPLE_SELECTION
                                        ) {
                                            Icons.Filled.CheckBox
                                        } else {
                                            Icons.Filled.CheckBoxOutlineBlank
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            modifier = Modifier.size(height = 16.dp, width = 16.dp),
                                            imageVector = icon,
                                            contentDescription = "Choice"
                                        )
                                        Text(modifier = Modifier.padding(start = 4.dp), text = choice)
                                    }
                                }
                            }
                        }

                        Row(modifier = Modifier) {
                            Text(
                                text = "Answer: ",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp
                            )
                            Text(text = question.correctAnswer.formatted())
                        }
                        Row(modifier = Modifier) {
                            Text(
                                text = "Question type: ",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp
                            )
                            Text(text = question.type.text)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (!isEditMode) {
                Icon(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .rotate(arrowRotation),
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = "Drop down arrow"
                )
            }
        }
    }
}