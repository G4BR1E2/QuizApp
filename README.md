## **Quiz app - a modern Android app built with Kotlin and Jetpack Compose**

This project is a mobile Android app that allows you to play quizzes with the topics and questions you create yourself. It also allows you to view your past attempts.
The app also has input validation when entering or editing topics and questions. 
After validating your input, the app saves the created topics and questions along with your attempts on your device using Room database.
It was built in Android Studio using Kotlin and Jetpack Compose, the modern and recommended way by Android.
For navigation this project uses the Navigation 3 library and Hilt ViewModels for dependency injection.
The build system that the project is using is Gradle.

How to try it:
1. Download android studio, open the project, wait for it to build then run it using the emulator
2. Download the APK on an android device and run the app  

How to use the app:
1. Browse topics: Tap the Topics tab in the bottom navigation bar.
<img width="180" height="390" alt="Screenshot_20261115_142216_QuizApp" src="https://github.com/user-attachments/assets/a37c9f07-d725-4ac0-83a6-1d27dcc314b5" />

2. Create a topic: Tap "Add topic" to add a new subject (e.g., Science, History, Programming).
<img width="180" height="390" alt="Screenshot_20261115_142231_QuizApp" src="https://github.com/user-attachments/assets/a8c37050-cadf-4415-8a05-a42e181f7925" />
   
3. Add questions: Tap any topic to open its questions screen, then tap "Add question" to add fill in or multiple choice questions. You can sort questions in ascending or descending order by taping the icon on the right of the top app bar. You can also filter the questions by type by selecting the corresponding chips below the top app bar.
<img width="180" height="390" alt="Screenshot_20261115_142529_QuizApp" src="https://github.com/user-attachments/assets/b6582d60-38cd-4718-9c40-9888d858d807" />
   
4. Play quizzes: Tap the Quiz tab in the bottom navigation bar and click play on any of the topics you created.
<img width="180" height="390" alt="Screenshot_20261115_142750_QuizApp" src="https://github.com/user-attachments/assets/59cd8702-283f-436d-b755-5d6f67f914cb" />
<img width="180" height="390" alt="Screenshot_20261115_142841_QuizApp" src="https://github.com/user-attachments/assets/fac104e9-df40-4480-b687-b6e39d5b7149" />

5. View your attempts by tapping the Attempts tab in the top navigation bar after finishing a quiz. To see your attempts in more detail, click the details button on the bottom of the corresponding attempt card. There, along with basic information, you will also see the questions, your answer, and the correct answer. You can also choose the layout direction by clicking the icon on the right of the top app bar. If you are looking for a certain attempt, you can also filter them by clicking the filter button, or sort them by clicking the sort button.
<img width="180" height="390" alt="Screenshot_20261206_224520_QuizApp" src="https://github.com/user-attachments/assets/1e33ebbd-6db1-4973-a72b-dde0710ab6b2" />
<img width="180" height="390" alt="Screenshot_20261206_224418_QuizApp" src="https://github.com/user-attachments/assets/0e6010a9-c063-44c3-bcf3-dea923bdbe52" />
<img width="180" height="390" alt="Screenshot_20261203_103327_QuizApp" src="https://github.com/user-attachments/assets/85532e85-f8a0-490d-b577-7dd0e2203bfc" />


- **Language**: [Kotlin](https://kotlinlang.org/) (v2.4+)
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
- **Build System**: Gradle 9.4 with Kotlin DSL & Version Catalogs (`libs.versions.toml`)
