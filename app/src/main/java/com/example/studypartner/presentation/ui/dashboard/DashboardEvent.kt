package com.example.studypartner.presentation.ui.dashboard

import androidx.compose.ui.graphics.Color
import com.example.studypartner.domain.model.Session
import com.example.studypartner.domain.model.Task

sealed class DashboardEvent {

    data object SaveSubject : DashboardEvent()
    
    data object DeleteSession : DashboardEvent()

    //if the value come through the user section then we will use "data class"
    data class OnDeleteSessionButtonClick(val session: Session): DashboardEvent()

    data class OnTaskIsCompleteChange(val task: Task): DashboardEvent()

    data class OnSubjectCardColorChange(val colors: List<Color>): DashboardEvent()

    data class OnSubjectNameChange(val name: String): DashboardEvent()

    data class OnGoalStudyHoursChange(val hours: String): DashboardEvent()

}