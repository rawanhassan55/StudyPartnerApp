package com.example.studypartner.presentation.ui.session

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.studypartner.util.Constants.ACTION_SERVICE_CANCEL
import com.example.studypartner.util.Constants.ACTION_SERVICE_START
import com.example.studypartner.util.Constants.ACTION_SERVICE_STOP
import com.example.studypartner.util.Constants.NOTIFICATION_CHANNEL_ID
import com.example.studypartner.util.Constants.NOTIFICATION_CHANNEL_NAME
import com.example.studypartner.util.Constants.NOTIFICATION_ID
import com.example.studypartner.util.pad
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.ZERO
import kotlin.time.Duration.Companion.seconds

@AndroidEntryPoint
class StudySessionTimerService : Service() {

    @Inject
    lateinit var notificationManager: NotificationManager

    @Inject
    lateinit var notificationBuilder: NotificationCompat.Builder

    private val binder = StudySessionTimerBinder()

    private val serviceScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate
    )

    private var timerJob: Job? = null

    var duration: Duration = ZERO

    private val _seconds = MutableStateFlow("00")
    val seconds = _seconds.asStateFlow()

    private val _minutes = MutableStateFlow("00")
    val minutes = _minutes.asStateFlow()

    private val _hours = MutableStateFlow("00")
    val hours = _hours.asStateFlow()

    private val _timerState = MutableStateFlow(TimerState.IDLE)
    val timerState = _timerState.asStateFlow()

    var subjectId: Int? = null

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when(intent?.action){

            ACTION_SERVICE_START -> {
                startForegroundService()
                startTimer()
            }

            ACTION_SERVICE_STOP -> {
                stopTimer()
            }

            ACTION_SERVICE_CANCEL -> {
                stopTimer()
                resetTimer()
                stopForegroundService()
            }
        }

        return START_STICKY
    }

    private fun startForegroundService() {

        createNotificationChannel()

        startForeground(
            NOTIFICATION_ID,
            notificationBuilder.build()
        )
    }

    private fun createNotificationChannel() {

        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            NOTIFICATION_CHANNEL_NAME,
            NotificationManager.IMPORTANCE_LOW
        )

        notificationManager.createNotificationChannel(channel)
    }

    private fun startTimer() {

        if(_timerState.value == TimerState.STARTED) return

        _timerState.value = TimerState.STARTED

        timerJob?.cancel()

        timerJob = serviceScope.launch {

            while(isActive){

                delay(1000)

                duration += 1.seconds

                updateTimeUnits()

                updateNotification()
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        _timerState.value = TimerState.STOPPED
    }

    private fun resetTimer() {

        duration = ZERO

        updateTimeUnits()

        _timerState.value = TimerState.IDLE
    }

    private fun updateTimeUnits() {

        duration.toComponents { hours, minutes, seconds, _ ->

            _hours.value = hours.toInt().pad()
            _minutes.value = minutes.pad()
            _seconds.value = seconds.pad()
        }
    }

    private fun updateNotification() {

        notificationManager.notify(
            NOTIFICATION_ID,
            notificationBuilder
                .setContentText(
                    "${hours.value}:${minutes.value}:${seconds.value}"
                )
                .build()
        )
    }

    private fun stopForegroundService() {

        stopForeground(STOP_FOREGROUND_REMOVE)

        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()

        serviceScope.cancel()
    }

    inner class StudySessionTimerBinder : Binder() {

        fun getService(): StudySessionTimerService {
            return this@StudySessionTimerService
        }
    }
}

enum class TimerState{
    IDLE,
    STARTED,
    STOPPED
}
