package com.example.quizapp.navigation


import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.example.quizapp.ui.screens.home.HomeScreen
import com.example.quizapp.ui.screens.home.HomeViewModel
import com.example.quizapp.ui.screens.questions.QuestionFormViewModel
import com.example.quizapp.ui.screens.questions.TopicQuestionForm
import com.example.quizapp.ui.screens.questions.TopicQuestionsScreen
import com.example.quizapp.ui.screens.questions.TopicQuestionsViewModel
import com.example.quizapp.ui.screens.quiz.attempts.AttemptDetailsViewModel
import com.example.quizapp.ui.screens.quiz.attempts.QuizAttemptsDetailsScreen
import com.example.quizapp.ui.screens.quiz.custom.CustomQuizForm
import com.example.quizapp.ui.screens.quiz.custom.CustomQuizFormViewModel
import com.example.quizapp.ui.screens.quiz.main.MainQuizScreen
import com.example.quizapp.ui.screens.quiz.main.QuizOverviewViewModel
import com.example.quizapp.ui.screens.quiz.play.QuizPlayScreen
import com.example.quizapp.ui.screens.quiz.play.QuizPlayViewModel
import com.example.quizapp.ui.screens.topics.TopicForm
import com.example.quizapp.ui.screens.topics.TopicFormViewModel
import com.example.quizapp.ui.screens.topics.TopicsScreen
import com.example.quizapp.ui.screens.topics.TopicsViewModel

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier
) {
    val backStack = rememberNavBackStack(HomeRoute)
    val navigator = remember(backStack) { Navigator(backStack) }
    val dialogStrategy = remember { DialogSceneStrategy<NavKey>() }

    val bottomBar: @Composable () -> Unit = {
        AppBottomBar(
            currentRoute = navigator.currentRoute,
            onSelectDestination = { destination -> navigator.navigateToDestination(destination)}
        )
    }

    val entryProvider = entryProvider {
        entry<HomeRoute> {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                viewModel = viewModel,
                bottomBar = bottomBar,
                onAddTopicClick = { navigator.navigate(NewTopicRoute) },
                onPlayTopicClick = { topicId -> navigator.navigate(QuizPlayRoute(QuizSource.Topic(topicId))) },
                onRetryLatestAttemptClick = { topicId -> navigator.navigate(QuizPlayRoute(QuizSource.Topic(topicId ?: -1))) },
                onAttemptCardClick = { attemptId -> navigator.navigate(AttemptDetailsRoute(attemptId)) }
            )
        }

        entry<TopicsRoute> {
            val viewModel: TopicsViewModel = hiltViewModel()
            TopicsScreen(
                viewModel = viewModel,
                onNavigateToTopicQuestions = { topicId ->
                    navigator.navigate(TopicQuestionsRoute(topicId))
                },
                onNavigateToNewTopicDialog = {
                    navigator.navigate(NewTopicRoute)
                },
                onNavigateToEditTopicDialog = { topicId ->
                    navigator.navigate(EditTopicRoute(topicId))
                },
                bottomBar = bottomBar
            )
        }

        entry<QuizRoute> {
            val viewModel: QuizOverviewViewModel = hiltViewModel()
            MainQuizScreen(
                viewModel = viewModel,
                onNavigateToQuizPlayScreen = { quizSource ->
                    when (quizSource) {
                        is QuizSource.CustomQuiz -> {  }
                        is QuizSource.Topic -> { navigator.navigate(QuizPlayRoute(QuizSource.Topic(quizSource.topicId))) }
                    }
                },
                onNavigateToNewTopicDialog = {
                    navigator.navigate(NewTopicRoute)
                },
                onNavigateToNewQuestionDialog = { topicId ->
                    navigator.navigate(TopicQuestionsRoute(topicId))
                    navigator.navigate(NewQuestionRoute(topicId))
                },
                onNavigateToAttemptDetailsScreen = { attemptId ->
                    navigator.navigate(AttemptDetailsRoute(attemptId))
                },
                onAddCustomQuiz = { navigator.navigate(NewCustomQuizRoute) },
                bottomBar = bottomBar
            )
        }

        entry<TopicQuestionsRoute> { route ->
            val viewModel = hiltViewModel<TopicQuestionsViewModel, TopicQuestionsViewModel.Factory>(
                creationCallback = { factory -> factory.create(route.topicId) }
            )
            TopicQuestionsScreen(
                viewModel = viewModel,
                onTopAppBarBackClick =  { navigator.goBack() },
                onNavigateToNewQuestionDialog = { topicId ->
                    navigator.navigate(NewQuestionRoute(topicId))
                },
                onNavigateToEditQuestionDialog = { questionId ->
                    navigator.navigate(EditQuestionRoute(questionId))
                }
            )
        }

        entry<QuizPlayRoute> { route ->
            val viewModel = hiltViewModel<QuizPlayViewModel, QuizPlayViewModel.Factory>(
                creationCallback = { factory -> factory.create(route.quizSource) }
            )
            QuizPlayScreen(
                viewModel = viewModel,
                onBackClick = { navigator.goBack() }
            )
        }

        entry<AttemptDetailsRoute> { route ->
            val viewModel = hiltViewModel<AttemptDetailsViewModel, AttemptDetailsViewModel.Factory>(
                creationCallback = { factory -> factory.create(route.attemptId) }
            )
            QuizAttemptsDetailsScreen(
                viewModel = viewModel,
                onBackClick = { navigator.goBack() }
            )
        }

        entry<NewTopicRoute>(
            metadata = DialogSceneStrategy.dialog()
        ) {
            val viewModel = hiltViewModel<TopicFormViewModel, TopicFormViewModel.Factory>(
                creationCallback = { factory -> factory.create(null) }
            )
            TopicForm(
                viewModel = viewModel,
                onDismiss = { navigator.goBack() }
            )
        }

        entry<EditTopicRoute>(
            metadata = DialogSceneStrategy.dialog()
        ) { route ->
            val viewModel = hiltViewModel<TopicFormViewModel, TopicFormViewModel.Factory>(
                creationCallback = { factory -> factory.create(route.topicId) }
            )
            TopicForm(
                viewModel = viewModel,
                onDismiss = { navigator.goBack() }
            )
        }

        entry<NewQuestionRoute> { route ->
            val viewModel = hiltViewModel<QuestionFormViewModel, QuestionFormViewModel.Factory>(
                creationCallback = { factory -> factory.create(route.topicId, questionId = null) }
            )
            TopicQuestionForm(
                viewModel = viewModel,
                onDismiss = { navigator.goBack() }
            )
        }

        entry<EditQuestionRoute> { route ->
            val viewModel = hiltViewModel<QuestionFormViewModel, QuestionFormViewModel.Factory>(
                creationCallback = { factory -> factory.create(
                        topicId = null,
                        questionId = route.questionId
                    )
                }
            )
            TopicQuestionForm(
                viewModel = viewModel,
                onDismiss = { navigator.goBack() }
            )
        }

        entry<NewCustomQuizRoute> {
            val viewModel: CustomQuizFormViewModel = hiltViewModel()
            CustomQuizForm(
                viewModel = viewModel,
                onNavigateBack = { navigator.goBack() }
            )
        }
    }

    NavDisplay(
        modifier = modifier,
        backStack = backStack,
        onBack = { navigator.goBack() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        sceneStrategies = listOf(dialogStrategy),
        entryProvider = entryProvider,
    )
}