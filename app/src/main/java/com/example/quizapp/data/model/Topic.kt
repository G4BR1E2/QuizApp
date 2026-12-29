package com.example.quizapp.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Topic(
    @PrimaryKey(autoGenerate = true)
    val topicId: Int = 0,
    val name: String,
    val description: String?
)

data class TopicWithQuestionCount(
    @Embedded val topic: Topic,
    val questionCount: Int
)