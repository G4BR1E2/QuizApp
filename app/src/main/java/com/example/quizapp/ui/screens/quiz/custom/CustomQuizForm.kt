package com.example.quizapp.ui.screens.quiz.custom

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.then
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.TimeLimitMode
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class DigitOnlyInputTransformation : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        if (!asCharSequence().all { it in '0'..'9' }) {
            revertAllChanges()
        }
    }
}

sealed interface DurationPreset {
    val label: String
    val duration: Duration

    enum class WholeQuizDurationPreset(override val label: String, override val duration: Duration) : DurationPreset {
        FIVE_MINUTES("5 minutes", 5.minutes),
        TEN_MINUTES("10 minutes", 10.minutes),
        FIFTEEN_MINUTES("15 minutes", 15.minutes),
        THIRTY_MINUTES("30 minutes", 30.minutes),
        FORTY_FIVE_MINUTES("45 minutes", 45.minutes),
        ONE_HOUR("1 hour", 1.hours)
    }

    enum class PerQuestionDurationPreset(override val label: String, override val duration: Duration) : DurationPreset {
        FIFTEEN_SECONDS("15 seconds", 15.seconds),
        THIRTY_SECONDS("30 seconds", 30.seconds),
        FORTY_FIVE_SECONDS("45 seconds", 45.seconds),
        ONE_MINUTE("1 minute", 1.minutes),
        TWO_MINUTES("2 minutes", 2.minutes)
    }
}

enum class ToggleableQuizOption(val text: String) {
    SHUFFLE_QUESTIONS("Shuffle questions"),
    SHUFFLE_QUESTION_OPTIONS("Shuffle question options"),
    ALLOW_BACK_NAVIGATION("Allow back navigation")
}

enum class QuizFormTab(val title: String) {
    QUESTIONS("Questions"),
    OPTIONS("Options")
}

private fun Duration.formatDurationSummary(): String {
    return this.toComponents { hours, minutes, seconds, _ ->
         buildList {
            if (hours > 0) add("${hours}h")
            if (minutes > 0) add("${minutes}m")
            if (seconds > 0) add("${seconds}s")
        }.joinToString(" ")
    }
}

@Composable
fun CustomQuizForm(
    viewModel: CustomQuizFormViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    Scaffold { padding ->
        CustomQuizFormContent(
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
            uiState = uiState,
            titleTextFieldState = viewModel.titleState,
            descriptionTextFieldState = viewModel.descriptionState,
            onTopicFilterSelect = { topicId -> viewModel.setTopicFilter(topicId) },
            onShowOnlySelectedQuestionToggle = { viewModel.toggleShowOnlySelectedQuestions() },
            onQuestionSelectedToggle = { questionId -> viewModel.toggleQuestionSelection(questionId) },
            onToggleAllQuestionsSelection = { viewModel.toggleAllQuestionsSelection() },
            onTabSelect = { tab -> viewModel.selectTab(tab) },
            onToggleQuizOption = { option -> viewModel.toggleQuizOption(option) },
            onTimeLimitModeSelect = { mode -> viewModel.setTimeLimitMode(mode) },
            durationFieldStates = viewModel.durationFieldStates,
            onSelectDurationPreset = { duration -> viewModel.onSelectDurationPreset(duration) },
            onCancelClick = onNavigateBack,
            onSaveClick = { viewModel.saveCustomQuiz() }
        )
    }
}

@Composable
fun QuizOptionSwitch(
    uiState: CustomQuizFormUiState,
    toggleQuizOption: (ToggleableQuizOption) -> Unit,
    option: ToggleableQuizOption,
) {
    val isEnabled = uiState.isOptionEnabled(option)
    val icChecked = uiState.isOptionChecked(option)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = icChecked,
                enabled = isEnabled,
                role = Role.Switch,
                onValueChange = { toggleQuizOption(option) }
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = option.text,
                style = MaterialTheme.typography.bodyLarge
            )
            Switch(
                enabled = isEnabled,
                checked = icChecked,
                onCheckedChange = null
            )
        }
    }
}

@Composable
fun DurationInputField(
    modifier: Modifier = Modifier,
    state: TextFieldState,
    imeAction: ImeAction,
    label: String,
    maxDigits: Int,
    isError: Boolean
) {
    OutlinedTextField(
        modifier = modifier,
        state = state,
        label = { Text(text = label, maxLines = 1) },
        labelPosition = TextFieldLabelPosition.Above(Alignment.CenterHorizontally),
        isError = isError,
        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
        placeholder = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "0",
                textAlign = TextAlign.Center
            )
        },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = imeAction
        ),
        inputTransformation = InputTransformation.maxLengthReject(maxDigits)
            .then(DigitOnlyInputTransformation())
    )
}

@Composable
fun DurationInputSection(
    modifier: Modifier = Modifier,
    durationFieldStates: DurationFieldStates,
    errorText: String?,
    duration: Duration
) {
    val isError = errorText != null

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            DurationInputField(
                modifier = Modifier.weight(1f),
                state = durationFieldStates.hours,
                imeAction = ImeAction.Next,
                label = "Hours",
                maxDigits = 2,
                isError = isError
            )

            DurationSeparator()

            DurationInputField(
                modifier = Modifier.weight(1f),
                state = durationFieldStates.minutes,
                imeAction = ImeAction.Next,
                label = "Min",
                maxDigits = 3,
                isError = isError
            )

            DurationSeparator()

            DurationInputField(
                modifier = Modifier.weight(1f),
                state = durationFieldStates.seconds,
                imeAction = ImeAction.Done,
                label = "Sec",
                maxDigits = 4,
                isError = isError
            )
        }

        if (errorText != null) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        } else {
            Text(
                text = "Total: ${duration.formatDurationSummary()}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun DurationSeparator() {
    Box(
        modifier = Modifier.height(OutlinedTextFieldDefaults.MinHeight),
        contentAlignment = Alignment.Center
    ) {
        Text(":", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun OptionsTab(
    modifier: Modifier = Modifier,
    uiState: CustomQuizFormUiState,
    durationFieldStates: DurationFieldStates,
    toggleQuizOption: (ToggleableQuizOption) -> Unit,
    onTimeLimitModeSelect: (TimeLimitMode) -> Unit,
    onSelectDurationPreset: (Duration) -> Unit
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToggleableQuizOption.entries.forEach { option ->
            QuizOptionSwitch(
                uiState = uiState,
                toggleQuizOption = { toggleQuizOption(option) },
                option = option,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Choose time limit mode",
            style = MaterialTheme.typography.titleMedium
        )
        Column(modifier = Modifier.selectableGroup()) {
            TimeLimitMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .fillMaxWidth()
                        .selectable(
                            selected = uiState.options.timeLimitMode == mode,
                            onClick = { onTimeLimitModeSelect(mode) },
                            role = Role.RadioButton
                        ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = uiState.options.timeLimitMode == mode,
                        onClick = null,
                    )
                    Text(text = mode.label)
                }
            }
        }

        AnimatedVisibility(uiState.options.timeLimitMode != TimeLimitMode.NONE) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val durationPresets = when (uiState.options.timeLimitMode) {
                    TimeLimitMode.NONE -> emptyList()
                    TimeLimitMode.WHOLE_QUIZ -> DurationPreset.WholeQuizDurationPreset.entries
                    TimeLimitMode.PER_QUESTION -> DurationPreset.PerQuestionDurationPreset.entries
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    durationPresets.forEach { preset ->
                        FilterChip(
                            selected = preset.duration == uiState.options.timeLimit,
                            onClick = { onSelectDurationPreset(preset.duration) },
                            label = { Text(text = preset.label) }
                        )
                    }
                }

                DurationInputSection(
                    durationFieldStates = durationFieldStates,
                    duration = uiState.options.timeLimitSeconds?.seconds ?: 0.seconds,
                    errorText = uiState.errors.timeLimitError
                )
            }
        }
    }
}

@Composable
fun QuestionsTab(
    modifier: Modifier = Modifier,
    uiState: CustomQuizFormUiState,
    onTopicFilterSelect: (Int?) -> Unit,
    onShowOnlySelectedQuestionToggle: () -> Unit,
    onToggleAllQuestionsSelection: () -> Unit,
    onQuestionSelectedToggle: (Int) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TopicQuestionChips(
                uiState = uiState,
                onTopicFilterSelect = { topicId -> onTopicFilterSelect(topicId) },
                onShowOnlySelectedQuestionToggle = onShowOnlySelectedQuestionToggle
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Questions (${uiState.selectedQuestionCount})",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedButton(onClick = onToggleAllQuestionsSelection,) {
                    Text(text = if (uiState.allQuestionsSelected) "Deselect all" else "Select all")
                }
            }

            uiState.errors.questionsError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        items(uiState.filteredQuestions, key = { it.questionId }) { question ->
            QuestionSelectionCard(
                isSelected = question.questionId in uiState.selectedQuestionIds,
                question = question,
                onSelectedToggle = { onQuestionSelectedToggle(question.questionId) }
            )
        }
    }
}

@Composable
fun QuestionSelectionCard(
    isSelected: Boolean,
    question: Question,
    onSelectedToggle: () -> Unit
) {
    val elevation by animateDpAsState(
        if (isSelected) 8.dp else 0.dp
    )

    val color by animateColorAsState(
        if (isSelected) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth(),
        shape = CardDefaults.elevatedShape,
        onCheckedChange = { onSelectedToggle() },
        checked = isSelected,
        shadowElevation = elevation,
        color = color
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = null
            )
            Text(
                modifier = Modifier.weight(1f),
                text = question.questionText
            )
        }
    }
}

@Composable
fun TopicQuestionChips(
    uiState: CustomQuizFormUiState,
    onTopicFilterSelect: (Int?) -> Unit,
    onShowOnlySelectedQuestionToggle: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Filter questions by topic:",
            style = MaterialTheme.typography.titleMedium
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = uiState.isSelectedAllQuestions,
                onClick = { onTopicFilterSelect(null) },
                label = { Text(text = "All") }
            )

            uiState.topics.forEach { topic ->
                FilterChip(
                    selected = topic.topicId == uiState.selectedTopicFilterId,
                    onClick = { onTopicFilterSelect(topic.topicId) },
                    label = { Text(text = topic.name) }
                )
            }

            FilterChip(
                selected = uiState.showOnlySelectedQuestions,
                onClick = onShowOnlySelectedQuestionToggle,
                label = { Text(text = "Selected (${uiState.selectedQuestionCount})") }
            )
        }
    }
}

@Composable
fun CustomQuizFormContent(
    modifier: Modifier = Modifier,
    uiState: CustomQuizFormUiState,
    titleTextFieldState: TextFieldState,
    descriptionTextFieldState: TextFieldState,
    onTopicFilterSelect: (Int?) -> Unit,
    onShowOnlySelectedQuestionToggle: () -> Unit,
    onQuestionSelectedToggle: (Int) -> Unit,
    onToggleAllQuestionsSelection: () -> Unit,
    onTabSelect: (QuizFormTab) -> Unit,
    onToggleQuizOption: (ToggleableQuizOption) -> Unit,
    onTimeLimitModeSelect: (TimeLimitMode) -> Unit,
    durationFieldStates: DurationFieldStates,
    onSelectDurationPreset: (Duration) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 16.dp, top = 16.dp, end = 16.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Custom quiz",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                state = titleTextFieldState,
                label = { Text(text = "Title") },
                isError = uiState.errors.titleError != null,
                supportingText = {
                    uiState.errors.titleError?.let { Text(text = it) }
                },
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next
                )
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                state = descriptionTextFieldState,
                label = { Text(text = "Description (optional)") },
                lineLimits = TextFieldLineLimits.MultiLine(),
            )
        }

        SecondaryTabRow(uiState.selectedTab.ordinal) {
            QuizFormTab.entries.forEach { tab ->
                val tabHasError = when (tab) {
                    QuizFormTab.QUESTIONS -> uiState.errors.questionsError != null
                    QuizFormTab.OPTIONS -> uiState.errors.timeLimitError != null
                }
                Tab(
                    selected = tab == uiState.selectedTab,
                    onClick = { onTabSelect(tab) },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = tab.title)
                            if (tabHasError) {
                                Badge(
                                    containerColor = Color.Transparent
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Error,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                    }
                )
            }
        }

        when (uiState.selectedTab) {
            QuizFormTab.QUESTIONS -> {
                QuestionsTab(
                    modifier = Modifier.weight(1f),
                    uiState = uiState,
                    onTopicFilterSelect = { topicId -> onTopicFilterSelect(topicId) },
                    onShowOnlySelectedQuestionToggle = onShowOnlySelectedQuestionToggle,
                    onToggleAllQuestionsSelection = onToggleAllQuestionsSelection,
                    onQuestionSelectedToggle = { questionId -> onQuestionSelectedToggle(questionId) }
                )
            }

            QuizFormTab.OPTIONS -> {
                OptionsTab(
                    modifier = Modifier.weight(1f),
                    uiState = uiState,
                    toggleQuizOption = { option -> onToggleQuizOption(option) },
                    onTimeLimitModeSelect = { mode -> onTimeLimitModeSelect(mode) },
                    durationFieldStates = durationFieldStates,
                    onSelectDurationPreset = { duration -> onSelectDurationPreset(duration) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = onCancelClick,
                enabled = !uiState.isSaving
            ) {
                Text(text = "Cancel")
            }

            Button(
                modifier = Modifier.weight(1f),
                onClick = onSaveClick,
                enabled = !uiState.isSaving
            ) {
                Text(text = "Confirm")
            }
        }
    }
}