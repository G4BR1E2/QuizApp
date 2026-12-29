package com.example.quizapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.quizapp.data.database.dao.AttemptDao
import com.example.quizapp.data.database.dao.CustomQuizDao
import com.example.quizapp.data.database.dao.QuestionDao
import com.example.quizapp.data.database.dao.TopicDao
import com.example.quizapp.data.model.Attempt
import com.example.quizapp.data.model.CustomQuiz
import com.example.quizapp.data.model.CustomQuizQuestionCrossRef
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.Topic

@Database(entities = [Topic::class, Question::class, Attempt::class, CustomQuiz::class, CustomQuizQuestionCrossRef::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class QuizDatabase(): RoomDatabase() {
    abstract fun topicDao(): TopicDao

    abstract fun questionDao(): QuestionDao

    abstract fun attemptDao(): AttemptDao

    abstract fun customQuizDao(): CustomQuizDao

    companion object {
        @Volatile
        private var Instance: QuizDatabase? = null

        fun getDatabase(context: Context): QuizDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, QuizDatabase::class.java, "quiz_database")
                    .fallbackToDestructiveMigration(false)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}