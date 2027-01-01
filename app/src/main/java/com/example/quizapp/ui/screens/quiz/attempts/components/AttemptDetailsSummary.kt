package com.example.quizapp.ui.screens.quiz.attempts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quizapp.data.model.Attempt
import com.example.quizapp.utils.toFormattedDateTime
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AttemptDetailsSummary(modifier: Modifier = Modifier, attempt: Attempt) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Score", textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            Text("-")
            Text(text = "${attempt.score}/${attempt.totalQuestions}", textAlign = TextAlign.Start, modifier = Modifier.weight(2f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Start time", textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            Text("-")
            Text(text = attempt.start.toFormattedDateTime(), textAlign = TextAlign.Start, modifier = Modifier.weight(2f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Finish time", textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            Text("-")
            Text(text = attempt.end.toFormattedDateTime(), textAlign = TextAlign.Start, modifier = Modifier.weight(2f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Total time", textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            Text("-")
            Text(text = "${(attempt.end - attempt.start).milliseconds.inWholeSeconds}s", textAlign = TextAlign.Start, modifier = Modifier.weight(2f))
        }
    }
}