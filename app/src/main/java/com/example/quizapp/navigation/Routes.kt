package com.example.quizapp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Topic
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface QuizSource {
    data class Topic(val topicId: Int): QuizSource
    data class CustomQuiz(val customQuizId: Int): QuizSource
}

enum class Destination(val title: String, val route: NavKey, val icon: ImageVector) {
    HOME(title = "Home", route = HomeRoute, icon = Icons.Filled.Home),
    TOPICS(title = "Topics", route = TopicsRoute, icon = Icons.Filled.Topic),
    QUIZ(title = "Quiz", route = QuizRoute, icon = Icons.Filled.Quiz)
}

@Serializable object HomeRoute : NavKey
@Serializable object TopicsRoute : NavKey
@Serializable object QuizRoute : NavKey
@Serializable data class TopicQuestionsRoute(val topicId: Int) : NavKey
@Serializable data class NewQuestionRoute(val topicId: Int) : NavKey
@Serializable data class EditQuestionRoute(val questionId: Int) : NavKey
@Serializable data class QuizPlayRoute(val quizSource: QuizSource) : NavKey
@Serializable object NewTopicRoute : NavKey
@Serializable data class EditTopicRoute(val topicId: Int) : NavKey
@Serializable data class AttemptDetailsRoute(val attemptId: Int) : NavKey
@Serializable object NewCustomQuizRoute : NavKey
