package com.example.studypartner.presentation.ui.subject

import androidx.compose.ui.graphics.Color
import com.example.studypartner.domain.model.Session
import com.example.studypartner.domain.model.Task

sealed class SubjectEvent {

    data object UpdateSubject : SubjectEvent()

    data object DeleteSubject : SubjectEvent()

    data object DeleteSession : SubjectEvent()

    data object UpdateProgress : SubjectEvent()

    data class OnTaskIsCompletedChange(val task:Task): SubjectEvent()

    data class OnSubjectCardColorChange(val color: List<Color>) : SubjectEvent()

    data class OnSubjectNameChange(val name: String) : SubjectEvent()

    data class OnGoalStudyHourChange(val hours: String) : SubjectEvent()

    //select session which will delete (not delete)
    data class OnDeleteSessionButtonClick(val session: Session) : SubjectEvent()
}