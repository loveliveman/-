package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Lightweight procedural audio synthesizer for tactile relaxation sounds
 * (wooden fish tok, bubble pop, water droplet, soft chime) without bundled audio files.
 */
class RelaxSoundEngine {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private val sampleRate = 22050

  private val woodblockBuffer: ShortArray by lazy { synthesizeWoodblock() }
  private val bubblePopBuffer: ShortArray by lazy { synthesizeBubblePop() }
  private val waterPlinkBuffer: ShortArray by lazy { synthesizeWaterPlink() }
  private val chimeBuffer: ShortArray by lazy { synthesizeChime() }

  fun playWoodblock(enabled: Boolean) {
    if (!enabled) return
    playPcm(woodblockBuffer)
  }

  fun playBubblePop(enabled: Boolean) {
    if (!enabled) return
    playPcm(bubblePopBuffer)
  }

  fun playWaterPlink(enabled: Boolean) {
    if (!enabled) return
    playPcm(waterPlinkBuffer)
  }

  fun playChime(enabled: Boolean) {
    if (!enabled) return
    playPcm(chimeBuffer)
  }

  private fun playPcm(samples: ShortArray) {
    scope.launch {
      runCatching {
        val byteCount = samples.size * 2
        val track =
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            )
            .setAudioFormat(
              AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            )
            .setBufferSizeInBytes(byteCount)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.setNotificationMarkerPosition(samples.size)
        track.setPlaybackPositionUpdateListener(
          object : AudioTrack.OnPlaybackPositionUpdateListener {
            override fun onMarkerReached(t: AudioTrack?) {
              runCatching {
                t?.stop()
                t?.release()
              }
            }

            override fun onPeriodicNotification(t: AudioTrack?) = Unit
          }
        )
        track.play()
      }
    }
  }

  private fun synthesizeWoodblock(): ShortArray {
    val durationSec = 0.11
    val count = (sampleRate * durationSec).toInt()
    val out = ShortArray(count)
    for (i in 0 until count) {
      val t = i.toDouble() / sampleRate
      val env = exp(-t * 38.0) * (1.0 - exp(-t * 450.0))
      val fundamental = sin(2.0 * PI * 435.0 * t)
      val overtone = 0.45 * sin(2.0 * PI * 890.0 * t) * exp(-t * 60.0)
      val knock = 0.25 * sin(2.0 * PI * 145.0 * t) * exp(-t * 90.0)
      val value = (fundamental + overtone + knock) * env * 0.55
      out[i] = (value.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthesizeBubblePop(): ShortArray {
    val durationSec = 0.055
    val count = (sampleRate * durationSec).toInt()
    val out = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / sampleRate
      val progress = t / durationSec
      val freq = 280.0 + 780.0 * progress * progress
      phase += 2.0 * PI * freq / sampleRate
      val env = exp(-t * 58.0) * (1.0 - exp(-t * 600.0))
      val value = sin(phase) * env * 0.55
      out[i] = (value.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthesizeWaterPlink(): ShortArray {
    val durationSec = 0.14
    val count = (sampleRate * durationSec).toInt()
    val out = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / sampleRate
      val progress = t / durationSec
      val freq = 520.0 + 360.0 * progress
      phase += 2.0 * PI * freq / sampleRate
      val env = exp(-t * 24.0) * (1.0 - exp(-t * 300.0))
      val value = sin(phase) * env * 0.42
      out[i] = (value.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthesizeChime(): ShortArray {
    val durationSec = 0.28
    val count = (sampleRate * durationSec).toInt()
    val out = ShortArray(count)
    for (i in 0 until count) {
      val t = i.toDouble() / sampleRate
      val env = exp(-t * 10.0) * (1.0 - exp(-t * 220.0))
      val c5 = sin(2.0 * PI * 523.25 * t)
      val e5 = 0.7 * sin(2.0 * PI * 659.25 * t)
      val g5 = 0.5 * sin(2.0 * PI * 783.99 * t)
      val value = (c5 + e5 + g5) / 2.2 * env * 0.45
      out[i] = (value.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }
}
