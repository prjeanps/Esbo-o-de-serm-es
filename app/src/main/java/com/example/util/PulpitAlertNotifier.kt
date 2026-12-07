package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object PulpitAlertNotifier {

    private const val TAG = "PulpitAlertNotifier"

    /**
     * Executes the pulpit alert: vibrates the device and sounds a beep tone.
     */
    fun triggerAlert(context: Context, scope: CoroutineScope? = null) {
        val targetScope = scope ?: CoroutineScope(Dispatchers.Default)
        targetScope.launch {
            vibrateDevice(context)
            playBeepTone()
        }
    }

    /**
     * Vibrates the device with a distinctive pattern ("tripidação").
     */
    private fun vibrateDevice(context: Context) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    // Pattern: wait 0ms, vibrate 600ms, pause 200ms, vibrate 600ms
                    val timings = longArrayOf(0, 600, 200, 600)
                    val amplitudes = intArrayOf(0, 255, 0, 255)
                    val effect = VibrationEffect.createWaveform(timings, amplitudes, -1)
                    vibrator.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(longArrayOf(0, 600, 200, 600), -1)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error vibrating device", e)
        }
    }

    /**
     * Plays an audible alert beep ("bit").
     */
    private suspend fun playBeepTone() {
        try {
            var toneGenerator: ToneGenerator? = null
            try {
                toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            } catch (e: Exception) {
                try {
                    toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                } catch (e2: Exception) {
                    Log.e(TAG, "Cannot create ToneGenerator", e2)
                }
            }

            toneGenerator?.let { tg ->
                // Play distinctive beep tone
                tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 500)
                delay(600)
                tg.release()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error playing beep tone", e)
        }
    }
}
