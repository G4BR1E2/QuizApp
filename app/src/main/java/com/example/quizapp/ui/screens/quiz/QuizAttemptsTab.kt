package com.example.quizapp.ui.screens.quiz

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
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
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberRangeSliderState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.quizapp.data.model.Attempt
import com.example.quizapp.data.model.Topic
import com.example.quizapp.utils.getDateDaysAgoMillis
import com.example.quizapp.utils.toFormattedDate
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
    val selectedTopicIds: Set<Int> = emptySet()
) : Parcelable {
    val hasFilters: Boolean get() =
                minScorePercent != null ||
                maxScorePercent != null ||
                dateFrom != null ||
                dateTo != null ||
                minTotalTime != null ||
                maxTotalTime != null ||
                selectedTopicIds.isNotEmpty()

    val filtersCount: Int get() {
        var count = 0
        if (minScorePercent != null || maxScorePercent != null) { count++ }
        if (dateFrom != null || dateTo != null) { count++ }
        if (minTotalTime != null || maxTotalTime != null) { count++ }
        if (selectedTopicIds.isNotEmpty()) { count++ }
        return count
    }
}

fun List<Attempt>.applyFilters(filters: AttemptFilters): List<Attempt> {
    return this.filter { attempt ->
        val scorePercent = (attempt.score.toFloat() / attempt.totalQuestions * 100).roundToInt()
        val totalTimeSeconds = (attempt.end - attempt.start).milliseconds.inWholeSeconds

        val matchesMinScore = filters.minScorePercent == null || scorePercent >= filters.minScorePercent
        val matchesMaxScore = filters.maxScorePercent == null || scorePercent <= filters.maxScorePercent
        val matchesDateFrom = filters.dateFrom == null || attempt.start >= filters.dateFrom
        val matchesDateTo = filters.dateTo == null || attempt.start <= filters.dateTo
        val matchesMinTotalTime = filters.minTotalTime == null || totalTimeSeconds >= filters.minTotalTime
        val matchesMaxTotalTime = filters.maxTotalTime == null || totalTimeSeconds <= filters.maxTotalTime
        val matchesTopic = filters.selectedTopicIds.isEmpty() || attempt.topicId in filters.selectedTopicIds

        matchesMinScore && matchesMaxScore && matchesDateFrom && matchesDateTo && matchesMinTotalTime && matchesMaxTotalTime && matchesTopic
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
    attempts: List<Attempt>,
    topics: List<Topic>,
    onAttemptDetailsClick: (Int) -> Unit,
    onSelectedSortOption: (AttemptSortOption) -> Unit,
    selectedSortOption: AttemptSortOption,
    filters: AttemptFilters,
    earliestAttemptDate: Long?,
    latestAttemptDate: Long?,
) {
    var isOpenFiltersBottomSheet by rememberSaveable { mutableStateOf(false) }

    if (attempts.isEmpty()) {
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

            items(attempts) { attempt ->
                AttemptCard(
                    attempt = attempt,
                    topicName = topics.find { it.id == attempt.topicId }!!.name,
                    onDetailsClick = { onAttemptDetailsClick(attempt.id) }
                )
            }
        }
    }

    if (isOpenFiltersBottomSheet) {
        AttemptFiltersBottomSheet(
            filters = filters,
            topics = topics,
            onApplyFilters = {},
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
        OutlinedCard() {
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
    topics: List<Topic>,
    onApplyFilters: (AttemptFilters) -> Unit,
    onDismissRequest: () -> Unit,
    earliestAttemptDate: Long? = null,
    latestAttemptDate: Long? = null
) {
    var selectedFilters by rememberSaveable { mutableStateOf(filters) }

    val rangeSliderState = rememberRangeSliderState(
        startValue = filters.minScorePercent?.toFloat() ?: 0f,
        endValue = filters.maxScorePercent?.toFloat() ?: 100f,
        steps = 99,
        trackRange = 0f..100f
    )
    val datePickerFromState = rememberDatePickerState(
        initialSelectedDateMillis = selectedFilters.dateFrom ?: earliestAttemptDate
    )
    val datePickerToState = rememberDatePickerState(
        initialSelectedDateMillis = selectedFilters.dateTo ?: latestAttemptDate
    )

    var isOpenDatePickerFrom by rememberSaveable { mutableStateOf(false) }
    var isOpenDatePickerTo by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Filters",
                style = MaterialTheme.typography.titleLarge
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {}
                ) {
                    Text(text = "Clear filters")
                }
                Button(
                    onClick = {}
                ) {
                    Text(text = "Apply filters")
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Score range", style = MaterialTheme.typography.titleMedium)
                Text(text = "${rangeSliderState.startValue.roundToInt()}% - ${rangeSliderState.endValue.roundToInt()}%")
            }
            RangeSlider(
                state = rangeSliderState,
                onValueChange = { range ->
                    rangeSliderState.startValue = range.start
                    rangeSliderState.endValue = range.endInclusive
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
                    label = "Date from",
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
                    label = "Date to",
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
                    onDateSelected = { date ->
                        selectedFilters = selectedFilters.copy(dateFrom = date)
                    },
                    onDismissRequest = {
                        isOpenDatePickerFrom = false
                    },
                    datePickerState = datePickerFromState
                )
            }

            if (isOpenDatePickerTo) {
                ModalDatePicker(
                    onDateSelected = { date ->
                        selectedFilters = selectedFilters.copy(dateTo = date)
                    },
                    onDismissRequest = {
                        isOpenDatePickerTo = false
                    },
                    datePickerState = datePickerToState
                )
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
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(imageVector = Icons.Filled.FilterAlt, contentDescription = "Filters")
                Text(
                    text = "Filters",
                    style = MaterialTheme.typography.titleMedium
                )
                if (filters.hasFilters) {
                    Surface(
                        shape = CircleShape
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
    attempt: Attempt,
    topicName: String,
    onDetailsClick: () -> Unit
) {
    val scorePercentage: Float = attempt.score.toFloat()/attempt.totalQuestions.toFloat() * 100

    val scoreColor = when {
        scorePercentage >= 80f -> Color(0xff62a865)
        scorePercentage >= 50f -> Color(0xffe8a13c)
        else -> Color(0xfffa5f5f)
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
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
                        text = "$topicName topic",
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