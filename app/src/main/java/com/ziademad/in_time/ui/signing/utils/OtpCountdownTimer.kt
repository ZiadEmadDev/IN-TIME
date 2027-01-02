package com.ziademad.in_time.ui.signing.utils

import android.os.CountDownTimer
import java.util.Locale
import java.util.concurrent.TimeUnit

class OtpCountdownTimer(
    private val onTick: (String) -> Unit,
    private val onCompleted: () -> Unit
) {
    private var countDownTimer: CountDownTimer? = null

    fun start() {
        cancel()
        countDownTimer = object : CountDownTimer(DURATION_MILLIS, INTERVAL_MILLIS) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)
                val seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) -
                        TimeUnit.MINUTES.toSeconds(minutes)
                onTick(String.format(Locale.ROOT, "in %02d:%02d", minutes, seconds))
            }

            override fun onFinish() = onCompleted()
        }.start()
    }

    fun cancel() {
        countDownTimer?.cancel()
        countDownTimer = null
    }

    private companion object {
        const val DURATION_MILLIS = 5 * 60 * 1000L
        const val INTERVAL_MILLIS = 1000L
    }
}
