package com.example.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Direct system Vibrator wrapper using VibrationEffect on Android 8+ and VibratorManager on 12+
 * so tactile feedback remains crisp across devices regardless of keyboard-haptic settings.
 */
class RelaxHapticEngine(context: Context) {
  private val vibrator: Vibrator? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
      manager?.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

  fun vibrateWoodfish(enabled: Boolean) {
    vibrateOneShot(enabled, durationMs = 28L, amplitude = 200)
  }

  fun vibrateBubblePop(enabled: Boolean) {
    vibrateOneShot(enabled, durationMs = 18L, amplitude = 175)
  }

  fun vibrateWaterRipple(enabled: Boolean) {
    vibrateOneShot(enabled, durationMs = 12L, amplitude = 105)
  }

  fun vibrateFishPet(enabled: Boolean) {
    if (!enabled) return
    val v = vibrator ?: return
    if (!v.hasVibrator()) return
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val timings = longArrayOf(0L, 18L, 35L, 26L)
        if (v.hasAmplitudeControl()) {
          val amps = intArrayOf(0, 160, 0, 220)
          v.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
        } else {
          v.vibrate(VibrationEffect.createWaveform(timings, -1))
        }
      } else {
        @Suppress("DEPRECATION")
        v.vibrate(28L)
      }
    }
  }

  fun vibrateSandClear(enabled: Boolean) {
    vibrateOneShot(enabled, durationMs = 22L, amplitude = 140)
  }

  private fun vibrateOneShot(enabled: Boolean, durationMs: Long, amplitude: Int) {
    if (!enabled) return
    val v = vibrator ?: return
    if (!v.hasVibrator()) return
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val amp = if (v.hasAmplitudeControl()) amplitude else VibrationEffect.DEFAULT_AMPLITUDE
        v.vibrate(VibrationEffect.createOneShot(durationMs, amp))
      } else {
        @Suppress("DEPRECATION")
        v.vibrate(durationMs)
      }
    }
  }
}
