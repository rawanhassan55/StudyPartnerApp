package com.example.studypartner.presentation.ui.dashboard

import androidx.compose.ui.graphics.Color
import com.example.studypartner.domain.model.Session
import com.example.studypartner.domain.model.Subject

data class DashboardState(
    val totalSubjectCount: Int = 0,
    val totalStudiedHours: Float = 0f,// it's all of them
    val totalGoalStudyHours: Float = 0f,
    val subjects: List<Subject> = emptyList(),

    val subjectName: String = "",
    val goalStudyHours: String = "",//it's for each specific subject
    val subjectCardColors: List<Color> = Subject.subjectCardColors.random(),

    val session: Session? = null

)
