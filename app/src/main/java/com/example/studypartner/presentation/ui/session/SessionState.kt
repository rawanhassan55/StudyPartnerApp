package com.example.studypartner.presentation.ui.session

import com.example.studypartner.domain.model.Session
import com.example.studypartner.domain.model.Subject

data class SessionState(
    val subjects: List<Subject> = emptyList(),
    val sessions: List<Session> = emptyList(),
    val relatedToSubject: String? = null,
    val subjectId: Int? = null,
    val session: Session? = null
)
