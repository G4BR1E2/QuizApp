package com.example.quizapp.ui.screens.quiz.main

import android.os.Parcelable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberRangeSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.quizapp.data.model.Attempt
import com.example.quizapp.data.model.Topic
import com.example.quizapp.ui.screens.quiz.attempts.components.AttemptDetailsSummary
import com.example.quizapp.utils.AttemptSelectableDates
import com.example.quizapp.utils.getDateDaysAgoMillis
import com.example.quizapp.utils.toFormattedDate
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds

@Parcelize
data class AttemptFilters(
    val minScorePercent: Int? = null,
    val maxScorePercent: Int? = null,
    val dateFrom: Long? = null,
    val dateTo: Long? = null,
    val minTotalTime: Int? = null,
    val maxTotalTime: Int? = null,
    val selectedQuizKeys: Set<String> = emptySet()
) : Parcelable {
    val hasFilters: Boolean get() =
                minScorePercent != null ||
                maxScorePercent != null ||
                dateFrom != null ||
                dateTo != null ||
                minTotalTime != null ||
                maxTotalTime != null ||
                selectedQuizKeys.isNotEmpty()

    val filtersCount: Int get() {
        var count = 0
        if (minScorePercent != null || maxScorePercent != null) { count++ }
        if (dateFrom != null || dateTo != null) { count++ }
        if (minTotalTime != null || maxTotalTime != null) { count++ }
        if (selectedQuizKeys.isNotEmpty()) { count++ }
        return count
    }
}

fun List<Attempt>.applyFilters(filters: AttemptFilters): List<Attempt> {
    return this.filter { attempt ->
        val scorePercent = (attempt.score.toFloat() / attempt.totalQuestions * 100).roundToInt()
        val totalTimeSeconds = (attempt.end - attempt.start).milliseconds.inWholeSeconds
        val attemptKey = when {
            attempt.topicId != null -> "topic_${attempt.topicId}"
            attempt.customQuizId != null -> "custom_${attempt.customQuizId}"
            else -> null
        }

        val matchesMinScore = filters.minScorePercent == null || scorePercent >= filters.minScorePercent
        val matchesMaxScore = filters.maxScorePercent == null || scorePercent <= filters.maxScorePercent
        val matchesDateFrom = filters.dateFrom == null || attempt.start >= filters.dateFrom
        val matchesDateTo = filters.dateTo == null || attempt.start <= filters.dateTo
        val matchesMinTotalTime = filters.minTotalTime == null || totalTimeSeconds >= filters.minTotalTime
        val matchesMaxTotalTime = filters.maxTotalTime == null || totalTimeSeconds <= filters.maxTotalTime
        val matchesQuiz = filters.selectedQuizKeys.isEmpty() || attemptKey in filters.selectedQuizKeys

        matchesMinScore && matchesMaxScore && matchesDateFrom && matchesDateTo && matchesMinTotalTime && matchesMaxTotalTime && matchesQuiz
    }
}

fun List<Attempt>.applySortOption(sortOption: AttemptSortOption): List<Attempt> {
    return when (sortOption) {
        AttemptSortOption.SCORE_ASC -> this.sortedBy { it.score.toFloat() / it.totalQuestions.toFloat() }
        AttemptSortOption.SCORE_DESC -> this.sortedByDescending { it.score.toFloat() / it.totalQuestions.toFloat() }
        AttemptSortOption.START_TIME_ASC -> this.sortedBy { it.start }
        AttemptSortOption.START_TIME_DESC -> this.sortedByDescending { it.start }
        AttemptSortOption.TOTAL_TIME_ASC -> this.sortedBy { it.end - it.start }
        AttemptSortOption.TOTAL_TIME_DESC -> this.sortedByDescending { it.end - it.start }
    }
}

enum class AttemptSortOption(val text: String) {
    SCORE_ASC("By score, lowest to highest"),
    SCORE_DESC("By score, highest to lowest"),
    START_TIME_ASC("By start time, oldest to earliest"),
    START_TIME_DESC("By start time, earliest to oldest"),
    TOTAL_TIME_ASC("By total time, shortest to longest"),
    TOTAL_TIME_DESC("By total time, longest to shortest")
}

enum class DateSelection {
    ALL_TIME,
    LAST_7_DAYS,
    LAST_30_DAYS,
    CUSTOM
}

@Composable
fun QuizAttemptsTab(
    modifier: Modifier = Modifier,
    quizzes: List<QuizItem>,
    attempts: List<Attempt>,
    attemptsCount: Int,
    topics: List<Topic>,
    onAttemptDetailsClick: (Int) -> Unit,
    onSelectedSortOption: (AttemptSortOption) -> Unit,
    selectedSortOption: AttemptSortOption,
    filters: AttemptFilters,
    onAttemptsFilter: (AttemptFilters) -> Unit,
    earliestAttemptDate: Long?,
    latestAttemptDate: Long?,
) {
    var isOpenFiltersBottomSheet by rememberSaveable { mutableStateOf(false) }

    if (attemptsCount == 0) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                modifier = Modifier.padding(20.dp),
                text = "No attempts yet. Go to the Quizzes tab to get started.",
                textAlign = TextAlign.Center
            )
        }
    }
    else {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            stickyHeader {
                AttemptSortAndFilterRow(
                    modifier = Modifier.fillMaxWidth(),
                    onSelectedSortOption = { sortOption -> onSelectedSortOption(sortOption) },
                    selectedSortOption = selectedSortOption,
                    onFilterClick = { isOpenFiltersBottomSheet = true },
                    filters = filters
                )
            }

            items(attempts, key = { it.id }) { attempt ->
                val attemptKey = when {
                    attempt.topicId != null -> "topic_${attempt.topicId}"
                    attempt.customQuizId != null -> "custom_${attempt.customQuizId}"
                    else -> null
                }
                val quizTitle = quizzes.find { it.key == attemptKey }?.title ?: "Unknown quiz"

                AttemptCard(
                    modifier = Modifier.animateItem(),
                    attempt = attempt,
                    title = quizTitle,
                    onDetailsClick = { onAttemptDetailsClick(attempt.id) }
                )
            }

            if (attempts.isEmpty()) {
                item {
                    Text(
                        modifier = Modifier.padding(20.dp),
                        text = "No attempts match the selected filters.",
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (isOpenFiltersBottomSheet) {
        AttemptFiltersBottomSheet(
            filters = filters,
            quizzes = quizzes,
            onApplyFilters = {
                filters -> onAttemptsFilter(filters)
            },
            onDismissRequest = { isOpenFiltersBottomSheet = false },
            earliestAttemptDate = earliestAttemptDate,
            latestAttemptDate = latestAttemptDate
        )
    }
}

@Composable
fun DatePickerRow(
    modifier: Modifier = Modifier,
    isFiltered: Boolean,
    onClearClick: () -> Unit,
    onEditClick: () -> Unit,
    displayDate: String,
    label: String
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label)
        OutlinedCard(
            onClick = onEditClick,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isFiltered) {
                    IconButton(
                        onClick = onClearClick
                    ) {
                        Icon(imageVector = Icons.Filled.Clear, contentDescription = "Clear date")
                    }
                }
                Text(
                    modifier = Modifier.padding(start = if (isFiltered) 0.dp else 12.dp),
                    text = displayDate,
                    color = if (isFiltered) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontWeight = if (isFiltered) FontWeight.SemiBold else FontWeight.Normal
                )
                IconButton(onClick = onEditClick) {
                    Icon(imageVector = Icons.Filled.DateRange, contentDescription = "Open date picker")
                }
            }
        }
    }
}

@Composable
fun ModalDatePicker(
    onDateSelected: (Long?) -> Unit,
    onDismissRequest: () -> Unit,
    datePickerState: DatePickerState
) {
    DatePickerDialog(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = {
                    onDateSelected(datePickerState.selectedDateMillis)
                    onDismissRequest()
                }
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttemptFiltersBottomSheet(
    filters: AttemptFilters,
    quizzes: List<QuizItem>,
    onApplyFilters: (AttemptFilters) -> Unit,
    onDismissRequest: () -> Unit,
    earliestAttemptDate: Long? = null,
    latestAttemptDate: Long? = null
) {
    var selectedFilters by rememberSaveable { mutableStateOf(filters) }
    val scope = rememberCoroutineScope()

    val scoreRangeSliderState = rememberRangeSliderState(
        startValue = filters.minScorePercent?.toFloat() ?: 0f,
        endValue = filters.maxScorePercent?.toFloat() ?: 100f,
        steps = 99,
        trackRange = 0f..100f
    )

    val initialMinTimeMinutes = (filters.minTotalTime?.toFloat() ?: 0f) / 60f
    val initialMaxTimeMinutes = (filters.maxTotalTime?.toFloat() ?: 3600f) / 60f
    val totalTimeRangeSliderState = rememberRangeSliderState(
        startValue = initialMinTimeMinutes,
        endValue = initialMaxTimeMinutes,
        steps = 59,
        trackRange = 0f..60f
    )

    val selectableDates = remember(earliestAttemptDate, latestAttemptDate) {
        if (earliestAttemptDate != null && latestAttemptDate != null) AttemptSelectableDates(earliestAttemptDate, latestAttemptDate)
        else DatePickerDefaults.AllDates
    }

    val datePickerFromState = rememberDatePickerState(
        initialSelectedDateMillis = filters.dateFrom ?: earliestAttemptDate,
        selectableDates = selectableDates
    )
    val datePickerToState = rememberDatePickerState(
        initialSelectedDateMillis = filters.dateTo ?: latestAttemptDate,
        selectableDates = selectableDates
    )

    var isOpenDatePickerFrom by rememberSaveable { mutableStateOf(false) }
    var isOpenDatePickerTo by rememberSaveable { mutableStateOf(false) }

    val selectAllTopicsCheckboxState = rememberSaveable(selectedFilters.selectedQuizKeys, quizzes) {
        when {
            quizzes.isEmpty() -> ToggleableState.Off
            selectedFilters.selectedQuizKeys.count() == quizzes.count() -> ToggleableState.On
            selectedFilters.selectedQuizKeys.isEmpty() -> ToggleableState.Off
            else -> ToggleableState.Indeterminate
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 12.dp, horizontal = 20.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Filters",
                    style = MaterialTheme.typography.titleLarge
                )

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Score range", style = MaterialTheme.typography.titleMedium)
                    Text(text = "${scoreRangeSliderState.startValue.roundToInt()}% - ${scoreRangeSliderState.endValue.roundToInt()}%")
                }
                RangeSlider(
                    state = scoreRangeSliderState,
                    onValueChange = { range ->
                        scoreRangeSliderState.startValue = range.start
                        scoreRangeSliderState.endValue = range.endInclusive
                    }
                )

                HorizontalDivider()

                Text(text = "Date range", style = MaterialTheme.typography.titleMedium)

                val dateSelection = when {
                    selectedFilters.dateFrom == null && selectedFilters.dateTo == null -> DateSelection.ALL_TIME
                    selectedFilters.dateFrom == getDateDaysAgoMillis(7) && selectedFilters.dateTo == null -> DateSelection.LAST_7_DAYS
                    selectedFilters.dateFrom == getDateDaysAgoMillis(30) && selectedFilters.dateTo == null -> DateSelection.LAST_30_DAYS
                    else -> DateSelection.CUSTOM
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilterChip(
                        selected = dateSelection == DateSelection.ALL_TIME,
                        onClick = {
                            selectedFilters = selectedFilters.copy(dateFrom = null, dateTo = null)
                            datePickerFromState.selectedDateMillis = earliestAttemptDate
                            datePickerToState.selectedDateMillis = latestAttemptDate
                        },
                        label = {
                            Text("All time")
                        }
                    )
                    FilterChip(
                        selected = dateSelection == DateSelection.LAST_7_DAYS,
                        onClick = {
                            selectedFilters = selectedFilters.copy(
                                dateFrom = getDateDaysAgoMillis(7),
                                dateTo = null
                            )
                            datePickerFromState.selectedDateMillis = getDateDaysAgoMillis(7)
                            datePickerToState.selectedDateMillis = latestAttemptDate
                        },
                        label = {
                            Text("Last 7 days")
                        }
                    )
                    FilterChip(
                        selected = dateSelection == DateSelection.LAST_30_DAYS,
                        onClick = {
                            selectedFilters = selectedFilters.copy(
                                dateFrom = getDateDaysAgoMillis(30),
                                dateTo = null
                            )
                            datePickerFromState.selectedDateMillis = getDateDaysAgoMillis(30)
                            datePickerToState.selectedDateMillis = latestAttemptDate
                        },
                        label = {
                            Text("Last 30 days")
                        }
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val isFilteredDateFrom = selectedFilters.dateFrom != null
                    val dateFrom = selectedFilters.dateFrom?.toFormattedDate()
                        ?: earliestAttemptDate?.toFormattedDate()
                        ?: Clock.System.now().toEpochMilliseconds().toFormattedDate()
                    DatePickerRow(
                        label = "From",
                        isFiltered = isFilteredDateFrom,
                        displayDate = dateFrom,
                        onEditClick = { isOpenDatePickerFrom = true },
                        onClearClick = {
                            selectedFilters = selectedFilters.copy(dateFrom = null)
                            datePickerFromState.selectedDateMillis = earliestAttemptDate
                        }
                    )

                    val isFilteredDateTo = selectedFilters.dateTo != null
                    val dateTo = selectedFilters.dateTo?.toFormattedDate()
                        ?: latestAttemptDate?.toFormattedDate()
                        ?: Clock.System.now().toEpochMilliseconds().toFormattedDate()
                    DatePickerRow(
                        label = "To",
                        isFiltered = isFilteredDateTo,
                        displayDate = dateTo,
                        onEditClick = { isOpenDatePickerTo = true },
                        onClearClick = {
                            selectedFilters = selectedFilters.copy(dateTo = null)
                            datePickerToState.selectedDateMillis = latestAttemptDate
                        }
                    )
                }

                if (isOpenDatePickerFrom) {
                    ModalDatePicker(
                        onDateSelected = { dateFrom ->
                            if (dateFrom != null) {
                                val currentDateTo = selectedFilters.dateTo

                                if (currentDateTo != null && dateFrom > currentDateTo) {
                                    selectedFilters = selectedFilters.copy(dateFrom = dateFrom, dateTo = dateFrom)
                                    datePickerToState.selectedDateMillis = dateFrom
                                }
                                else selectedFilters = selectedFilters.copy(dateFrom = dateFrom)
                            }
                        },
                        onDismissRequest = {
                            isOpenDatePickerFrom = false
                        },
                        datePickerState = datePickerFromState
                    )
                }

                if (isOpenDatePickerTo) {
                    ModalDatePicker(
                        onDateSelected = { dateTo ->
                            if (dateTo != null) {
                                val currentDateFrom = selectedFilters.dateFrom

                                if (currentDateFrom != null && currentDateFrom > dateTo) {
                                    selectedFilters = selectedFilters.copy(dateFrom = dateTo, dateTo = dateTo)
                                    datePickerFromState.selectedDateMillis = dateTo
                                }
                                else selectedFilters = selectedFilters.copy(dateTo = dateTo)
                            }
                        },
                        onDismissRequest = {
                            isOpenDatePickerTo = false
                        },
                        datePickerState = datePickerToState
                    )
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val startMinutes = totalTimeRangeSliderState.startValue.roundToInt()
                    val endMinutes =
                        if (totalTimeRangeSliderState.endValue.roundToInt() == 60) "60+ "
                        else totalTimeRangeSliderState.endValue.roundToInt()
                    Text(text = "Total time range", style = MaterialTheme.typography.titleMedium)
                    Text(text = "${startMinutes}m - ${endMinutes}m")
                }
                RangeSlider(
                    state = totalTimeRangeSliderState,
                    onValueChange = { range ->
                        totalTimeRangeSliderState.startValue = range.start
                        totalTimeRangeSliderState.endValue = range.endInclusive
                    }
                )

                HorizontalDivider()

                Text(text = "Attempt topics", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(
                        onClick = {
                            selectedFilters = when (selectAllTopicsCheckboxState) {
                                ToggleableState.Off -> selectedFilters.copy(selectedQuizKeys = quizzes.map { it.key }.toSet())
                                ToggleableState.On -> selectedFilters.copy(selectedQuizKeys = emptySet())
                                ToggleableState.Indeterminate -> selectedFilters.copy(selectedQuizKeys = quizzes.map { it.key }.toSet())
                            }
                        }
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    TriStateCheckbox(
                        state = selectAllTopicsCheckboxState,
                        onClick = {
                            selectedFilters = when (selectAllTopicsCheckboxState) {
                                ToggleableState.Off -> selectedFilters.copy(selectedQuizKeys = quizzes.map { it.key }.toSet())
                                ToggleableState.On -> selectedFilters.copy(selectedQuizKeys = emptySet())
                                ToggleableState.Indeterminate -> selectedFilters.copy(selectedQuizKeys = quizzes.map { it.key }.toSet())
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Select all")
                }

                Column(
                    modifier = Modifier
                        .padding(start = 12.dp)
                ) {
                    quizzes.forEach { quiz ->
                        val isSelected = quiz.key in selectedFilters.selectedQuizKeys
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable(
                                onClick = {
                                    selectedFilters = if (isSelected) selectedFilters.copy(
                                        selectedQuizKeys = selectedFilters.selectedQuizKeys.minus(quiz.key)
                                    )
                                    else selectedFilters.copy(
                                        selectedQuizKeys = selectedFilters.selectedQuizKeys.plus(quiz.key)
                                    )
                                }
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = {
                                    selectedFilters = if (isSelected) selectedFilters.copy(
                                        selectedQuizKeys = selectedFilters.selectedQuizKeys.minus(quiz.key)
                                    )
                                    else selectedFilters.copy(
                                        selectedQuizKeys = selectedFilters.selectedQuizKeys.plus(quiz.key)
                                    )
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = quiz.key)
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        selectedFilters = AttemptFilters()
                        scoreRangeSliderState.startValue = 0f
                        scoreRangeSliderState.endValue = 100f

                        totalTimeRangeSliderState.startValue = 0f
                        totalTimeRangeSliderState.endValue = 60f

                        datePickerFromState.selectedDateMillis = earliestAttemptDate
                        datePickerToState.selectedDateMillis = latestAttemptDate
                    }
                ) {
                    Text(text = "Clear filters")
                }
                Button(
                    onClick = {
                        val minScorePercent =
                            if (scoreRangeSliderState.startValue > 0f) scoreRangeSliderState.startValue.roundToInt()
                            else null
                        val maxScorePercent =
                            if (scoreRangeSliderState.endValue < 100f) scoreRangeSliderState.endValue.roundToInt()
                            else null

                        val minTotalTimeMins = totalTimeRangeSliderState.startValue.roundToInt()
                        val maxTotalTimeMins = totalTimeRangeSliderState.endValue.roundToInt()

                        val minTotalTimeSecs = if (minTotalTimeMins > 0) minTotalTimeMins * 60 else null
                        val maxTotalTimeSecs = if(maxTotalTimeMins < 60) maxTotalTimeMins * 60 else null

                        selectedFilters = selectedFilters.copy(
                            minScorePercent = minScorePercent,
                            maxScorePercent = maxScorePercent,
                            minTotalTime = minTotalTimeSecs,
                            maxTotalTime = maxTotalTimeSecs
                        )

                        onApplyFilters(selectedFilters)

                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            if (!sheetState.isVisible) {
                                onDismissRequest()
                            }
                        }
                    }
                ) {
                    Text(text = "Apply filters")
                }
            }
        }
    }
}

@Composable
fun AttemptSortAndFilterRow(
    modifier: Modifier = Modifier,
    onSelectedSortOption: (AttemptSortOption) -> Unit,
    selectedSortOption: AttemptSortOption,
    onFilterClick: () -> Unit,
    filters: AttemptFilters
) {
    var expanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f
    )

    Row(
        modifier = modifier.background(color = MaterialTheme.colorScheme.surface),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            modifier = Modifier
                .clickable(onClick = onFilterClick)
                .height(50.dp)
                .weight(1f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(imageVector = Icons.Filled.FilterAlt, contentDescription = "Filters")
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Filters",
                    style = MaterialTheme.typography.titleMedium
                )
                if (filters.hasFilters) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text(text = "${filters.filtersCount}")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(20.dp))

        Box(modifier = Modifier
            .weight(1f)
            .fillMaxSize()) {
            Surface(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .clickable(
                        onClick = { expanded = !expanded }
                    )
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f, false),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "Sort",
                            style = MaterialTheme.typography.labelMedium.copy(
                                lineHeight = 1.em
                            )
                        )
                        Text(
                            text = selectedSortOption.text,
                            style = MaterialTheme.typography.titleMedium.copy(
                                lineHeight = 1.em,
                            ),
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        modifier = Modifier.rotate(arrowRotation),
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Expanded dropdown menu"
                    )
                }
            }

            DropdownMenu(
                modifier = Modifier,
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                AttemptSortOption.entries.forEach { option ->
                    DropdownMenuItem(
                        modifier = Modifier.background(color = if (option == selectedSortOption) Color.DarkGray else Color.Transparent),
                        text =  { Text(text = option.text) },
                        onClick = {
                            onSelectedSortOption(option)
                            expanded = false
                        },
                        contentPadding = PaddingValues(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AttemptCard(
    modifier: Modifier = Modifier,
    attempt: Attempt,
    title: String,
    onDetailsClick: () -> Unit
) {
    val scorePercentage: Float = attempt.score.toFloat()/attempt.totalQuestions.toFloat() * 100

    val scoreColor = when {
        scorePercentage >= 80f -> Color(0xff62a865)
        scorePercentage >= 50f -> Color(0xffe8a13c)
        else -> Color(0xfffa5f5f)
    }

    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f, false)
                ) {
                    Text(
                        modifier = Modifier,
                        text = "Attempt ${attempt.attemptNumber}",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        modifier = Modifier,
                        text = "$title quiz",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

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

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(6.dp))

            AttemptDetailsSummary(attempt = attempt)

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider()

            FilledTonalButton(
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(6.dp),
                onClick = onDetailsClick
            ) {
                Text(text = "Details")
            }
        }
    }
}