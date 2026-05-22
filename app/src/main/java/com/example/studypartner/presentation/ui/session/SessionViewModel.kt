package com.example.studypartner.presentation.ui.session

import androidx.compose.material3.SnackbarDuration
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypartner.domain.model.Session
import com.example.studypartner.domain.repository.SessionRepository
import com.example.studypartner.domain.repository.SubjectRepository
import com.example.studypartner.util.SnackBarEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(
    subjectRepository: SubjectRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SessionState())
    val state = combine(
        _state,
        subjectRepository.getAllSubjects(),
        sessionRepository.getAllSessions()
    ) { state, subjects, sessions ->
        state.copy(
            subjects = subjects,
            sessions = sessions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        initialValue = SessionState()
    )

    private val _snackBarEventFlow = MutableSharedFlow<SnackBarEvent>()
    val snackBarEventFlow = _snackBarEventFlow.asSharedFlow()

    fun onEvent(event: SessionEvent) {
        when (event) {
            SessionEvent.NotifyToUpdateSubject -> notifyToUpdateSubject()
            SessionEvent.DeleteSession -> deleteSession()
            is SessionEvent.OnDeleteSessionButtonClick -> {
                _state.update {
                    it.copy(session = event.session)
                }
            }
            is SessionEvent.OnRelatedSubjectChange -> {
                _state.update {
                    it.copy(
                        relatedToSubject = event.subject.name,
                        subjectId = event.subject.subjectId
                    )
                }
            }

            is SessionEvent.SaveSession -> insertSession(event.duration)
            is SessionEvent.UpdateSubjectIdAndRelatedSubject -> {
                _state.update {
                    it.copy(
                        relatedToSubject = event.relatedToSubject,
                        subjectId = event.subjectId
                    )
                }
            }
        }
    }

    private fun notifyToUpdateSubject() {
        viewModelScope.launch {
            if(state.value.subjectId == null || state.value.relatedToSubject == null){
                _snackBarEventFlow.emit(
                    SnackBarEvent.ShowSnackBar(
                        message = "Please select subject to the session"
                    )
                )
            }
        }
    }

    private fun deleteSession() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                state.value.session?.let {
                    sessionRepository.deleteSession(it)
                _snackBarEventFlow.emit(
                    SnackBarEvent.ShowSnackBar(
                        "Session deleted successfully",
                        SnackbarDuration.Long
                    )
                )
            }
            }catch (e: Exception) {
                _snackBarEventFlow.emit(
                    SnackBarEvent.ShowSnackBar(
                        "Couldn't delete session. ${e.message}",
                        SnackbarDuration.Long
                    )
                )
            }
        }
    }

    private fun insertSession(duration: Long) {
        viewModelScope.launch(Dispatchers.IO) {

            if(duration < 36){
                _snackBarEventFlow.emit(
                    SnackBarEvent.ShowSnackBar(
                        message = "Single session can not be less than 36 seconds"
                    )
                )
                return@launch
            }

            val subjectId = state.value.subjectId
            val relatedSubject = state.value.relatedToSubject

            if(subjectId == null || relatedSubject == null){
                _snackBarEventFlow.emit(
                    SnackBarEvent.ShowSnackBar(
                        message = "Please select subject first"
                    )
                )
                return@launch
            }

            try {

                sessionRepository.insertSession(
                    Session(
                        relatedToSubject = relatedSubject,
                        date = Instant.now().toEpochMilli(),
                        duration = duration,
                        sessionSubjectId = subjectId
                    )
                )

                _snackBarEventFlow.emit(
                    SnackBarEvent.ShowSnackBar(
                        "Session saved successfully",
                        SnackbarDuration.Long
                    )
                )

            } catch (e: Exception) {

                _snackBarEventFlow.emit(
                    SnackBarEvent.ShowSnackBar(
                        "Couldn't save session",
                        SnackbarDuration.Long
                    )
                )
            }
        }
    }


}
