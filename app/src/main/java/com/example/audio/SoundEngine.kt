package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.domain.SoundPack
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundKeyType {
  NUMBER,
  OPERATOR,
  FUNCTION,
  EQUALS,
  CLEAR,
}

class SoundEngine(context: Context) {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private val sampleRate = 22050
  private val toneCache = ConcurrentHashMap<Pair<SoundPack, SoundKeyType>, ShortArray>()

  private val vibrator: Vibrator? =
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
      } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
      }
    } catch (_: Throwable) {
      null
    }

  init {
    scope.launch {
      SoundPack.entries.forEach { pack ->
        SoundKeyType.entries.forEach { keyType ->
          toneCache[pack to keyType] = synthesizeTone(pack, keyType)
        }
      }
    }
  }

  fun playKey(pack: SoundPack, keyType: SoundKeyType, soundEnabled: Boolean, hapticEnabled: Boolean) {
    if (hapticEnabled) {
      triggerHaptic(keyType)
    }
    if (!soundEnabled) return

    scope.launch {
      val pcm = toneCache.getOrPut(pack to keyType) { synthesizeTone(pack, keyType) }
      playPcm(pcm)
    }
  }

  fun previewPack(pack: SoundPack) {
    scope.launch {
      val pcm = toneCache.getOrPut(pack to SoundKeyType.EQUALS) { synthesizeTone(pack, SoundKeyType.EQUALS) }
      playPcm(pcm)
    }
  }

  private fun triggerHaptic(keyType: SoundKeyType) {
    try {
      val vib = vibrator ?: return
      if (!vib.hasVibrator()) return
      val durationMs =
        when (keyType) {
          SoundKeyType.EQUALS -> 28L
          SoundKeyType.CLEAR -> 22L
          SoundKeyType.OPERATOR, SoundKeyType.FUNCTION -> 16L
          SoundKeyType.NUMBER -> 12L
        }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val amplitude =
          when (keyType) {
            SoundKeyType.EQUALS -> 140
            SoundKeyType.OPERATOR -> 105
            else -> 75
          }
        vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
      } else {
        @Suppress("DEPRECATION")
        vib.vibrate(durationMs)
      }
    } catch (_: Throwable) {
      // Ignore on unsupported devices or test runners
    }
  }

  private fun playPcm(samples: ShortArray) {
    try {
      val bufferBytes = samples.size * 2
      val track =
        AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
          .setBufferSizeInBytes(bufferBytes)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

      track.write(samples, 0, samples.size)
      track.setNotificationMarkerPosition(samples.size)
      track.setPlaybackPositionUpdateListener(
        object : AudioTrack.OnPlaybackPositionUpdateListener {
          override fun onMarkerReached(t: AudioTrack?) {
            try {
              t?.stop()
              t?.release()
            } catch (_: Throwable) {}
          }

          override fun onPeriodicNotification(t: AudioTrack?) {}
        }
      )
      track.play()
    } catch (_: Throwable) {
      // Graceful no-op if audio hardware is unavailable
    }
  }

  private fun synthesizeTone(pack: SoundPack, keyType: SoundKeyType): ShortArray {
    val durationSec =
      when (keyType) {
        SoundKeyType.EQUALS -> 0.085
        SoundKeyType.CLEAR -> 0.055
        else -> 0.036
      }
    val numSamples = (sampleRate * durationSec).toInt()
    val output = ShortArray(numSamples)

    for (i in 0 until numSamples) {
      val t = i.toDouble() / sampleRate
      val progress = i.toDouble() / numSamples
      // Fast attack, smooth exponential decay to eliminate clicks
      val attack = if (progress < 0.08) progress / 0.08 else 1.0
      val decay = exp(-progress * if (keyType == SoundKeyType.EQUALS) 4.2 else 6.5)
      val envelope = attack * decay

      val wave =
        when (pack) {
          SoundPack.CLASSIC -> {
            val freq =
              when (keyType) {
                SoundKeyType.NUMBER -> 860.0
                SoundKeyType.OPERATOR -> 640.0
                SoundKeyType.FUNCTION -> 740.0
                SoundKeyType.CLEAR -> 480.0 - (180.0 * progress)
                SoundKeyType.EQUALS -> if (progress < 0.45) 587.3 else 880.0
              }
            0.7 * sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * (freq * 1.5) * t)
          }
          SoundPack.CYBER_SYNTH -> {
            val baseFreq =
              when (keyType) {
                SoundKeyType.NUMBER -> 1046.5
                SoundKeyType.OPERATOR -> 784.0
                SoundKeyType.FUNCTION -> 932.3
                SoundKeyType.CLEAR -> 620.0 * (1.0 - 0.45 * progress)
                SoundKeyType.EQUALS -> 659.25 + 440.0 * progress
              }
            val fm = sin(2.0 * PI * 140.0 * t) * 1.8
            sin(2.0 * PI * baseFreq * t + fm) * 0.85
          }
          SoundPack.CRYSTAL_GLASS -> {
            val freq =
              when (keyType) {
                SoundKeyType.NUMBER -> 1318.5
                SoundKeyType.OPERATOR -> 1046.5
                SoundKeyType.FUNCTION -> 1174.6
                SoundKeyType.CLEAR -> 880.0
                SoundKeyType.EQUALS -> if (progress < 0.4) 1046.5 else 1567.98
              }
            0.6 * sin(2.0 * PI * freq * t) +
              0.3 * sin(2.0 * PI * (freq * 2.0) * t) +
              0.1 * sin(2.0 * PI * (freq * 3.0) * t)
          }
          SoundPack.MECHANICAL -> {
            val transientFreq =
              when (keyType) {
                SoundKeyType.NUMBER -> 320.0
                SoundKeyType.OPERATOR -> 420.0
                SoundKeyType.FUNCTION -> 370.0
                SoundKeyType.CLEAR -> 240.0
                SoundKeyType.EQUALS -> 510.0
              }
            val thock = sin(2.0 * PI * transientFreq * t) * exp(-progress * 12.0)
            val snap = sin(2.0 * PI * (transientFreq * 5.2) * t) * exp(-progress * 20.0)
            0.65 * thock + 0.35 * snap
          }
        }

      val scaled = (wave * envelope * 0.42 * Short.MAX_VALUE).toInt()
      output[i] = scaled.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return output
  }
}
