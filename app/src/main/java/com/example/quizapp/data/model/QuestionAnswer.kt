package com.example.quizapp.data.model

import kotlinx.serialization.Serializable

@Serializable
sealed interface QuestionAnswer {
    @Serializable
    data class Single(val answer: String) : QuestionAnswer
    @Serializable
    data class Multiple(val answers: Set<String>) : QuestionAnswer

    fun formatted(): String =
        when (this) {
            is Single -> answer
            is Multiple -> answers.joinToString()
        }

}