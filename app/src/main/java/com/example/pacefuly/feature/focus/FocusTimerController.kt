package com.example.pacefuly.feature.focus

import android.app.Application

/** Abstraksi pemanggilan foreground service supaya FocusViewModel bisa diuji. */
interface FocusTimerController {
    fun start(endAtMillis: Long, minutes: Int)
    fun stop()
}

internal class AndroidFocusTimerController(
    private val application: Application,
) : FocusTimerController {
    override fun start(endAtMillis: Long, minutes: Int) {
        FocusTimerService.start(application, endAtMillis, minutes)
    }

    override fun stop() {
        FocusTimerService.stop(application)
    }
}
