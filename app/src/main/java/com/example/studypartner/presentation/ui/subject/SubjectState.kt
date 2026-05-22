package com.example.studypartner.presentation.ui.subject

import androidx.compose.ui.graphics.Color
import com.example.studypartner.domain.model.Session
import com.example.studypartner.domain.model.Subject
import com.example.studypartner.domain.model.Task

data class SubjectState(
    val currentSubjectId: Int? = null,
    val subjectName: String = "",
    val goalStudyHours: String = "",
    val studiedHours: Float = 0f,
    val subjectCardColors: List<Color> = Subject.subjectCardColors.random(),
    val recentSessions: List<Session> = emptyList(),
    val upcomingTasks: List<Task> = emptyList(),
    val completedTasks: List<Task> = emptyList(),
    //session which user choose to delete
    val session: Session? = null,
    val progress: Float = 0f,
    val isLoading: Boolean = false
)