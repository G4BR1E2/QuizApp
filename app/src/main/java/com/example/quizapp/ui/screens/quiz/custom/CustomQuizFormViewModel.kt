package com.example.quizapp.ui.screens.quiz.custom

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.model.CustomQuiz
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.QuizOptions
import com.example.quizapp.data.model.TimeLimitMode
import com.example.quizapp.data.model.Topic
import com.example.quizapp.data.repository.CustomQuizRepository
import com.example.quizapp.data.repository.QuestionRepository
import com.example.quizapp.data.repository.TopicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

data class CustomQuizFormErrors(
    val titleError: String? = null,
    val questionsError: String? = null,
    val timeLimitError: String? = null
) {
    val hasError get() = titleError != null || questionsError!= null || timeLimitError != null
}

class DurationFieldStates(
    val hours: TextFieldState = TextFieldState(),
    val minutes: TextFieldState = TextFieldState(),
    val seconds: TextFieldState = TextFieldState()
)

@HiltViewModel
class CustomQuizFormViewModel @Inject constructor(
    private val topicRepository: TopicRepository,
    private val questionRepository: QuestionRepository,
    private val customQuizRepository: CustomQuizRepository
) : ViewModel() {

    val titleState = TextFieldState()
    val descriptionState = TextFieldState()
    val durationFieldStates = DurationFieldStates()

    private var savedAllowBackNavigation = true

    private data class DurationDraft(
        val hours: Int = 0,
        val minutes: Int = 0,
        val seconds: Int = 0
    )

    private var wholeQuizDraft = DurationDraft(minutes = 5)
    private var perQuestionDraft = DurationDraft(seconds = 30)

    private val timeLimit: Flow<Duration> = snapshotFlow { readCurrentDuration() }
    private val titleFlow: Flow<String> = snapshotFlow { titleState.text.toString() }

    private val selectedTopicId = MutableStateFlow<Int?>(null)
    private val selectedQuestionIds = MutableStateFlow<Set<Int>>(emptySet())
    private val showOnlySelectedQuestions = MutableStateFlow(false)
    private val selectedTab = MutableStateFlow(QuizFormTab.QUESTIONS)
    private val quizOptions = MutableStateFlow(QuizOptions())

    private val hasAttemptedSubmit = MutableStateFlow(false)
    private val isSaving = MutableStateFlow(false)
    private val isSaved = MutableStateFlow(false)

    private data class RepositoryData(
        val allTopics: List<Topic> = emptyList(),
        val allQuestions: List<Question> = emptyList()
    )

    private val repositoryDataFlow = combine(
        topicRepository.getAllTopics(),
        questionRepository.getAllQuestions()
    ) { topics, questions ->
        RepositoryData(
            allTopics = topics,
            allQuestions = questions
        )
    }

    private data class QuestionsTabState(
        val selectedTopicId: Int? = null,
        val selectedQuestionIds: Set<Int> = emptySet(),
        val showOnlySelectedQuestions: Boolean = false,
    )

    private val questionsTabFlow = combine(
        selectedTopicId,
        selectedQuestionIds,
        showOnlySelectedQuestions
    ) { topicId, questionIds, showSelected ->
        QuestionsTabState(
            selectedTopicId = topicId,
            selectedQuestionIds = questionIds,
            showOnlySelectedQuestions = showSelected
        )
    }

    private data class OptionsInputState(
        val options: QuizOptions = QuizOptions(),
        val timeLimit: Duration = Duration.ZERO
    )

    private val optionsInputFlow = combine(
        quizOptions,
        timeLimit
    ) { options, duration ->
        OptionsInputState(options = options, timeLimit = duration)
    }

    private data class FormState(
        val title: String = "",
        val hasAttemptedSubmit: Boolean = false,
        val isSaving: Boolean = false,
        val isSaved: Boolean = false
    )

    private val formFlow = combine(
        titleFlow,
        hasAttemptedSubmit,
        isSaving,
        isSaved
    ) { title, attempted, saving, saved ->
        FormState(
            title = title,
            hasAttemptedSubmit = attempted,
            isSaving = saving,
            isSaved = saved
        )
    }

    val uiState: StateFlow<CustomQuizFormUiState> = combine(
        repositoryDataFlow,
        questionsTabFlow,
        selectedTab,
        optionsInputFlow,
        formFlow
    ) { repoData, questionTabState, tab, optionsInput, form ->

        val fullOptions = optionsInput.options.copy(
            timeLimitSeconds =
                if (optionsInput.options.timeLimitMode == TimeLimitMode.NONE) {
                    null
                } else {
                    optionsInput.timeLimit.inWholeSeconds.toInt()
                }
        )

        val filteredQuestions = when {
            questionTabState.selectedTopicId != null ->
                repoData.allQuestions.filter { it.topicId == questionTabState.selectedTopicId }
            questionTabState.showOnlySelectedQuestions -> {
                repoData.allQuestions.filter { it.questionId in questionTabState.selectedQuestionIds }
            }
            else -> repoData.allQuestions
        }

        val errors = if (form.hasAttemptedSubmit) {
            validateForm(
                title = form.title,
                selectedQuestionIds = questionTabState.selectedQuestionIds,
                timeLimitMode = optionsInput.options.timeLimitMode,
                timeLimit = optionsInput.timeLimit
            )
        } else {
            CustomQuizFormErrors()
        }

        CustomQuizFormUiState(
            selectedTopicFilterId = questionTabState.selectedTopicId,
            topics = repoData.allTopics,
            filteredQuestions = filteredQuestions,
            showOnlySelectedQuestions = questionTabState.showOnlySelectedQuestions,
            selectedQuestionIds = questionTabState.selectedQuestionIds,
            selectedTab = tab,
            options = fullOptions,
            errors = errors,
            isSaving = form.isSaving,
            isSaved = form.isSaved
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CustomQuizFormUiState()
    )

    fun onSelectDurationPreset(duration: Duration) {
        duration.toComponents { hours, minutes, seconds, _ ->
            applyDurationDraft(
                DurationDraft(
                    hours = hours.toInt(),
                    minutes = minutes,
                    seconds = seconds
                )
            )
        }
    }

    fun setTimeLimitMode(mode: TimeLimitMode) {
        val currentMode = uiState.value.options.timeLimitMode
        if (currentMode == mode) return

        val currentDraft = DurationDraft(
            hours = durationFieldStates.hours.text.toString().toIntOrNull() ?: 0,
            minutes = durationFieldStates.minutes.text.toString().toIntOrNull() ?: 0,
            seconds = durationFieldStates.seconds.text.toString().toIntOrNull() ?: 0
        )
        when (currentMode) {
            TimeLimitMode.NONE -> Unit
            TimeLimitMode.WHOLE_QUIZ -> wholeQuizDraft = currentDraft
            TimeLimitMode.PER_QUESTION -> perQuestionDraft = currentDraft
        }

        val nextDraft = when (mode) {
            TimeLimitMode.NONE -> null
            TimeLimitMode.WHOLE_QUIZ -> wholeQuizDraft
            TimeLimitMode.PER_QUESTION -> perQuestionDraft
        }

        if (nextDraft != null) {
            applyDurationDraft(nextDraft)
        }


        quizOptions.update { options ->
            when (mode) {
                TimeLimitMode.NONE -> options.copy(
                    timeLimitMode = TimeLimitMode.NONE,
                    allowBackNavigation = if (currentMode == TimeLimitMode.PER_QUESTION) {
                        savedAllowBackNavigation
                    } else {
                        options.allowBackNavigation
                    }
                )
                TimeLimitMode.WHOLE_QUIZ -> options.copy(
                    timeLimitMode = TimeLimitMode.WHOLE_QUIZ,
                    allowBackNavigation = if (currentMode == TimeLimitMode.PER_QUESTION) {
                        savedAllowBackNavigation
                    } else {
                        options.allowBackNavigation
                    }
                )
                TimeLimitMode.PER_QUESTION -> {
                    savedAllowBackNavigation = options.allowBackNavigation
                    options.copy(
                        timeLimitMode = TimeLimitMode.PER_QUESTION,
                        allowBackNavigation = false
                    )
                }
            }
        }
    }

    private fun applyDurationDraft(draft: DurationDraft) {
        Snapshot.withMutableSnapshot {
            durationFieldStates.hours.setTextAndPlaceCursorAtEnd(
                if (draft.hours == 0) "" else draft.hours.toString()
            )
            durationFieldStates.minutes.setTextAndPlaceCursorAtEnd(
                if (draft.minutes == 0) "" else draft.minutes.toString()
            )
            durationFieldStates.seconds.setTextAndPlaceCursorAtEnd(
                if (draft.seconds == 0) "" else draft.seconds.toString()
            )
        }
    }

    fun toggleQuizOption(quizOption: ToggleableQuizOption) {
        quizOptions.update { options ->
            when (quizOption) {
                ToggleableQuizOption.SHUFFLE_QUESTIONS ->
                    options.copy(shuffleQuestions = !options.shuffleQuestions)
                ToggleableQuizOption.SHUFFLE_QUESTION_OPTIONS ->
                    options.copy(shuffleOptions = !options.shuffleOptions)
                ToggleableQuizOption.ALLOW_BACK_NAVIGATION ->
                    options.copy(allowBackNavigation = !options.allowBackNavigation)
            }
        }
    }

    fun selectTab(tab: QuizFormTab) {
        selectedTab.value = tab
    }

    fun setTopicFilter(topicId: Int?) {
        showOnlySelectedQuestions.value = false
        selectedTopicId.value = topicId
    }

    fun toggleShowOnlySelectedQuestions() {
        selectedTopicId.value = null
        showOnlySelectedQuestions.update { !it }
    }


    fun toggleQuestionSelection(questionId: Int) {
        selectedQuestionIds.update {
            if (questionId in it) it.minus(questionId) else it.plus(questionId)
        }
    }

    fun toggleAllQuestionsSelection() {
        val currentFilteredQuestionIds = uiState.value.filteredQuestions.map { it.questionId }.toSet()
        if (currentFilteredQuestionIds.isEmpty()) return

        selectedQuestionIds.update { currentIds ->
            if (uiState.value.allQuestionsSelected) {
                currentIds.minus(currentFilteredQuestionIds)
            } else {
                currentIds.plus(currentFilteredQuestionIds)
            }
        }
    }

    private fun validateForm(
        title: String,
        selectedQuestionIds: Set<Int>,
        timeLimitMode: TimeLimitMode,
        timeLimit: Duration
    ) : CustomQuizFormErrors = CustomQuizFormErrors(
        titleError = if (title.isBlank()) "Please enter a quiz title" else null,
        questionsError = if (selectedQuestionIds.isEmpty()) "Please select at least one question" else null,
        timeLimitError = if (timeLimitMode != TimeLimitMode.NONE && timeLimit <= Duration.ZERO) {
            "Enter a duration greater than 0 seconds"
        } else {
            null
        }
    )

    fun saveCustomQuiz() {
        if (isSaving.value || isSaved.value) return

        val title = titleState.text.toString().trim()
        val description = descriptionState.text.toString().trim().ifEmpty { null }
        val questionIds = selectedQuestionIds.value
        val currentOptions = quizOptions.value
        val currentDuration = readCurrentDuration()

        val errors = validateForm(
            title = title,
            selectedQuestionIds = questionIds,
            timeLimitMode = currentOptions.timeLimitMode,
            timeLimit = currentDuration
        )

        if (errors.hasError) {
            hasAttemptedSubmit.value = true

            val currentTabHasError = when (selectedTab.value) {
                QuizFormTab.QUESTIONS -> errors.questionsError != null
                QuizFormTab.OPTIONS -> errors.timeLimitError != null
            }
            if (!currentTabHasError) {
                when {
                    errors.questionsError != null -> selectedTab.value = QuizFormTab.QUESTIONS
                    errors.timeLimitError != null -> selectedTab.value = QuizFormTab.OPTIONS
                }
            }
            return
        }

        val finalOptions = currentOptions.copy(
            timeLimitSeconds = if (currentOptions.timeLimitMode == TimeLimitMode.NONE) {
                null
            } else {
                currentDuration.inWholeSeconds.toInt()
            }
        )

        val customQuiz = CustomQuiz(
            title = title,
            description = description,
            options = finalOptions
        )

        viewModelScope.launch {
            isSaving.value = true
            try {
                customQuizRepository.insertCustomQuizWithQuestions(
                    customQuiz = customQuiz,
                    questionIds = questionIds
                )
                isSaved.value = true
            } finally {
                isSaving.value = false
            }
        }
    }

    private fun readCurrentDuration(): Duration {
        val hours = (durationFieldStates.hours.text.toString().toIntOrNull() ?: 0).hours
        val minutes = (durationFieldStates.minutes.text.toString().toIntOrNull() ?: 0).minutes
        val seconds = (durationFieldStates.seconds.text.toString().toIntOrNull() ?: 0).seconds
        return hours + minutes + seconds
    }
}

data class CustomQuizFormUiState(
    val selectedTopicFilterId: Int? = null,
    val topics: List<Topic> = emptyList(),
    val filteredQuestions: List<Question> = emptyList(),
    val selectedQuestionIds: Set<Int> = emptySet(),
    val showOnlySelectedQuestions: Boolean = false,
    val options: QuizOptions = QuizOptions(),
    val selectedTab: QuizFormTab = QuizFormTab.QUESTIONS,
    val errors: CustomQuizFormErrors = CustomQuizFormErrors(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
) {
    fun isOptionEnabled(option: ToggleableQuizOption): Boolean =
        when (option) {
            ToggleableQuizOption.SHUFFLE_QUESTIONS -> true
            ToggleableQuizOption.SHUFFLE_QUESTION_OPTIONS -> true
            ToggleableQuizOption.ALLOW_BACK_NAVIGATION -> options.timeLimitMode != TimeLimitMode.PER_QUESTION
        }

    fun isOptionChecked(option: ToggleableQuizOption): Boolean =
        when (option) {
            ToggleableQuizOption.SHUFFLE_QUESTIONS -> options.shuffleQuestions
            ToggleableQuizOption.SHUFFLE_QUESTION_OPTIONS -> options.shuffleOptions
            ToggleableQuizOption.ALLOW_BACK_NAVIGATION -> options.allowBackNavigation
        }
    val allQuestionsSelected get() = filteredQuestions.isNotEmpty() && filteredQuestions.all { it.questionId in selectedQuestionIds }
    val selectedQuestionCount get() = selectedQuestionIds.count()
    val isSelectedAllQuestions get() = selectedTopicFilterId == null && !showOnlySelectedQuestions
}