package com.example.quizapp.ui.screens.quiz

import android.os.Parcelable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import kotlinx.parcelize.Parcelize
import java.util.Date
import kotlin.math.roundToInt

@Parcelize
data class AttemptFilters(
    val minScorePercent: Int? = null,
    val maxScorePercent: Int? = null,
    val dateFrom: Date? = null,
    val dateTo: Date? = null,
    val minTotalTime: Int? = null,
    val maxTotalTime: Int? = null
) : Parcelable {
    val hasFilters: Boolean get() =
        minScorePercent != null ||
        maxScorePercent != null ||
        dateFrom != null ||
        dateTo != null ||
        minTotalTime != null ||
        maxTotalTime != null

    val filtersCount: Int get() {
        var count = 0
        if (minScorePercent != null || maxScorePercent != null) { count++ }
        if (dateFrom != null || dateTo != null) { count++ }
        if (minTotalTime != null || maxTotalTime != null) { count++ }
        return count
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

@Composable
fun QuizAttemptsTab(
    modifier: Modifier = Modifier,
    attempts: List<Attempt>,
    topics: List<Topic>,
    onAttemptDetailsClick: (Int) -> Unit,
    onSelectedSortOption: (AttemptSortOption) -> Unit,
    selectedSortOption: AttemptSortOption
) {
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
                    selectedSortOption = selectedSortOption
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
}

@Composable
fun AttemptSortAndFilterRow(
    modifier: Modifier = Modifier,
    onSelectedSortOption: (AttemptSortOption) -> Unit,
    selectedSortOption: AttemptSortOption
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
            modifier = Modifier.clickable(
                onClick = {}
            ).height(50.dp).weight(1f),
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
            }
        }

        Spacer(modifier = Modifier.width(20.dp))

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
            Surface(
                modifier = Modifier.padding(vertical = 8.dp).clickable(
                    onClick = { expanded = !expanded }
                ).fillMaxWidth().height(50.dp),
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
                modifier = Modifier.align(Alignment.End).padding(6.dp),
                onClick = onDetailsClick
            ) {
                Text(text = "Details")
            }
        }
    }
}