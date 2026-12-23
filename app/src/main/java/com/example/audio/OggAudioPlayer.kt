package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Plays pre-rendered bundled Vorbis OGG files offline:
 * - Seamless looping Duet-inspired electronic score via MediaPlayer
 * - Zero-latency crystalline SFX cues via SoundPool
 */
class OggAudioPlayer(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaPlayer: MediaPlayer? = null
    private var fadeJob: Job? = null
    private var currentVolume: Float = 0f
    private var targetBgVolume: Float = BG_NOMINAL_VOLUME
    private var isMuted: Boolean = false
    private var isAppInForeground: Boolean = true
    private var bgPrepared: Boolean = false

    private val soundPool: SoundPool
    private val sfxCatIntro: Int
    private val sfxStart: Int
    private val sfxGelCharge: Int
    private val sfxCrackShatter: Int
    private val sfxReveal: Int
    private val sfxRepeat: Int
    private var lastChargePlayMs: Long = 0L

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()

        sfxCatIntro = soundPool.load(appContext, R.raw.sfx_cat_intro, 1)
        sfxStart = soundPool.load(appContext, R.raw.sfx_start, 1)
        sfxGelCharge = soundPool.load(appContext, R.raw.sfx_gel_charge, 1)
        sfxCrackShatter = soundPool.load(appContext, R.raw.sfx_crack_shatter, 1)
        sfxReveal = soundPool.load(appContext, R.raw.sfx_reveal, 1)
        sfxRepeat = soundPool.load(appContext, R.raw.sfx_repeat, 1)

        prepareBackgroundMusic()
    }

    private fun prepareBackgroundMusic() {
        runCatching {
            val mp = MediaPlayer.create(appContext, R.raw.bg_nocturne_loop) ?: return
            mp.isLooping = true
            mp.setVolume(0f, 0f)
            mediaPlayer = mp
            bgPrepared = true
            if (isAppInForeground && !isMuted) {
                mp.start()
                fadeTo(targetBgVolume, durationMs = 1400L)
            }
        }
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
        if (muted) {
            fadeTo(0f, durationMs = 260L)
        } else if (isAppInForeground) {
            ensureMusicStarted()
            fadeTo(targetBgVolume, durationMs = 600L)
        }
    }

    fun duckForReveal(duck: Boolean) {
        targetBgVolume = if (duck) BG_DUCKED_VOLUME else BG_NOMINAL_VOLUME
        if (!isMuted && isAppInForeground) {
            fadeTo(targetBgVolume, durationMs = 450L)
        }
    }

    fun playCatIntro() = playSfx(sfxCatIntro, 0.55f)
    fun playStart() = playSfx(sfxStart, 0.65f)
    fun playCrackShatter() = playSfx(sfxCrackShatter, 0.78f)
    fun playReveal() = playSfx(sfxReveal, 0.72f)
    fun playRepeat() = playSfx(sfxRepeat, 0.62f)

    fun playGelChargePulse() {
        val now = System.currentTimeMillis()
        if (now - lastChargePlayMs < 720L) return
        lastChargePlayMs = now
        playSfx(sfxGelCharge, 0.42f)
    }

    private fun playSfx(soundId: Int, volume: Float) {
        if (isMuted || !isAppInForeground || soundId == 0) return
        runCatching {
            soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
        }
    }

    private fun ensureMusicStarted() {
        val mp = mediaPlayer ?: return
        if (!bgPrepared) return
        runCatching {
            if (!mp.isPlaying) {
                mp.start()
            }
        }
    }

    private fun fadeTo(target: Float, durationMs: Long) {
        val mp = mediaPlayer ?: return
        if (!bgPrepared) return
        fadeJob?.cancel()
        fadeJob = scope.launch {
            val startVol = currentVolume
            val steps = 16
            val stepDelay = (durationMs / steps).coerceAtLeast(12L)
            for (i in 1..steps) {
                val t = i.toFloat() / steps
                currentVolume = startVol + (target - startVol) * t
                runCatching { mp.setVolume(currentVolume, currentVolume) }
                delay(stepDelay)
            }
            currentVolume = target
            if (target == 0f && (isMuted || !isAppInForeground)) {
                runCatching {
                    if (mp.isPlaying) mp.pause()
                }
            }
        }
    }

    fun onResume() {
        isAppInForeground = true
        if (!isMuted) {
            ensureMusicStarted()
            fadeTo(targetBgVolume, durationMs = 600L)
        }
    }

    fun onPause() {
        isAppInForeground = false
        fadeJob?.cancel()
        runCatching {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.pause()
            }
        }
    }

    fun release() {
        fadeJob?.cancel()
        scope.cancel()
        runCatching {
            mediaPlayer?.release()
            mediaPlayer = null
        }
        runCatching {
            soundPool.release()
        }
    }

    companion object {
        private const val BG_NOMINAL_VOLUME = 0.42f
        private const val BG_DUCKED_VOLUME = 0.22f
    }
}
