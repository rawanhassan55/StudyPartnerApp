package com.example.studypartner.presentation.ui.task

import androidx.compose.material3.SnackbarDuration
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studypartner.domain.model.Task
import com.example.studypartner.domain.repository.SubjectRepository
import com.example.studypartner.domain.repository.TaskRepository
import com.example.studypartner.presentation.ui.navArgs
import com.example.studypartner.util.Priority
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
import kotlinx.coroutines.withContext
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val subjectRepository: SubjectRepository,
    savedStateHandle: SavedStateHandle
): ViewModel()
{
    private val navArgs: TaskScreenNavArgs = savedStateHandle.navArgs()

    private val _state = MutableStateFlow(TaskState())
    val state = combine(
        _state,
        subjectRepository.getAllSubjects()
    ){state, subjects ->
        state.copy(subjects = subjects)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TaskState()
    )

    private val _snackBarEventFlow = MutableSharedFlow<SnackBarEvent>()
    val snackBarEventFlow = _snackBarEventFlow.asSharedFlow()

    init {
        fetchTask()
        fetchSubject()
    }

    fun onEvent(event: TaskEvent){
        when(event){
            is TaskEvent.OnTitleChange -> {
                _state.update {
                    it.copy(title = event.title)
                }
            }
            is TaskEvent.OnDescriptionChange -> {
                _state.update {
                    it.copy(description = event.description)
                }
            }
            is TaskEvent.OnDateChange -> {
                _state.update {
                    it.copy(dueDate = event.millis)
                }
            }
            is TaskEvent.OnPriorityChange -> {
                _state.update {
                    it.copy(priority = event.priority)
                }

            }
            is TaskEvent.OnRelatedSubjectSelect -> {
                _state.update {
                    it.copy(
                        relatedToSubject = event.subject.name,
                        subjectId = event.subject.subjectId
                    )
                }
            }
            TaskEvent.OnIsCompleteChange -> {
                    _state.update {
                        it.copy(isTaskCompleted = !_state.value.isTaskCompleted)
                    }
                }

            TaskEvent.SaveTask -> saveTask()

            TaskEvent.DeleteTask -> deleteTask()





        }
    }

    private fun deleteTask(){
        viewModelScope.launch {
            try {
                val currentTaskId = state.value.currentTaskId
                if(currentTaskId != null) {
                    withContext(Dispatchers.IO){
                        taskRepository.deleteTask(taskId = currentTaskId)
                    }
                    _snackBarEventFlow.emit(
                        SnackBarEvent.ShowSnackBar("Task deleted successfully")
                    )
                    _snackBarEventFlow.emit(SnackBarEvent.NavigationUp)
                } else{
                    _snackBarEventFlow.emit(
                        SnackBarEvent.ShowSnackBar("No Task to delete")
                    )
                }

            } catch (e: Exception) {
                _snackBarEventFlow.emit(
                    SnackBarEvent.ShowSnackBar(
                        message = "Couldn't delete Task. ${e.message}",
                        duration = SnackbarDuration.Long
                    ),

                    )
            }
        }
    }

    private fun saveTask() {
        viewModelScope.launch {
            val state = _state.value
            if(state.subjectId == null || state.relatedToSubject == null){
                _snackBarEventFlow.emit(
                    SnackBarEvent.ShowSnackBar(
                        "Please select subject related to the task",
                        SnackbarDuration.Long
                    )
                )
                return@launch
            }
           try {
               taskRepository.upsertTask(
                   Task(
                       title = state.title,
                       description = state.description,
                       dueDate = state.dueDate ?: Instant.now().toEpochMilli(),
                       priority = state.priority.value,
                       relatedToSubject = state.relatedToSubject,
                       isComplete = state.isTaskCompleted,
                       taskSubjectId = state.subjectId,
                       taskId = state.currentTaskId
                   )
               )
               _snackBarEventFlow.emit(
                   SnackBarEvent.ShowSnackBar("Task Saved Successfully")
               )
               _snackBarEventFlow.emit(SnackBarEvent.NavigationUp)
           }  catch (e: Exception){
               _snackBarEventFlow.emit(
                   SnackBarEvent.ShowSnackBar(
                       "Couldn't save task. ${e.message}",
                       SnackbarDuration.Long
                   )
               )
           }
        }
    }

    private fun fetchTask(){
        viewModelScope.launch {
navArgs.taskId?.let {  id ->
    taskRepository.getTaskById(id)?.let { task ->
        _state.update {
            it.copy(
                title = task.title,
                description = task.description,
                dueDate = task.dueDate,
                isTaskCompleted = task.isComplete,
                relatedToSubject = task.relatedToSubject,
                priority = Priority.fromInt(task.priority),
                subjectId = task.taskSubjectId,
                currentTaskId = task.taskId
            )
        }
    }

}
        }
    }

    private fun fetchSubject(){
        viewModelScope.launch {
            navArgs.subjectId?.let { id ->
                subjectRepository.getSubjectById(id)?.let { subject ->
                    _state.update {
                        it.copy(
                            subjectId = subject.subjectId,
                            relatedToSubject = subject.name
                        )
                    }
                }
            }
        }
    }

}