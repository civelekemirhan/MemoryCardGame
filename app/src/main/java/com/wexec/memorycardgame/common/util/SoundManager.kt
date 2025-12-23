package com.wexec.memorycardgame.common.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.wexec.memorycardgame.R

class SoundManager(context: Context) {
    private var soundPool: SoundPool
    private val soundMap = mutableMapOf<Int, Int>()
    private var isSoundEnabled = true

    companion object {
        val SOUND_FLIP = R.raw.flip
        val SOUND_MATCH = R.raw.correct
        val SOUND_WIN = R.raw.win

    }

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()

        loadSound(context, SOUND_FLIP)
        loadSound(context, SOUND_MATCH)
        loadSound(context, SOUND_WIN)
    }

    private fun loadSound(context: Context, resourceId: Int) {
        try {
            val soundId = soundPool.load(context, resourceId, 1)
            soundMap[resourceId] = soundId
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playSound(resourceId: Int) {
        if (!isSoundEnabled) return

        val soundId = soundMap[resourceId]
        if (soundId != null) {
            soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        isSoundEnabled = enabled
    }

    fun release() {
        soundPool.release()
    }
}