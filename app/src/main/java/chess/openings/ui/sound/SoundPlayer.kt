package chess.openings.ui.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Handler
import android.os.Looper

interface SoundPlayer {
    fun play(effect: SoundEffect)

    fun playDelayed(effect: SoundEffect, delayMillis: Long)
}

class SoundPoolPlayer(context: Context) : SoundPlayer {
    private val handler = Handler(Looper.getMainLooper())
    private val loadedSamples = mutableSetOf<Int>()
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val sampleIds = SoundEffect.entries.associateWith { soundPool.load(context, it.resId, 1) }

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) loadedSamples += sampleId
        }
    }

    override fun play(effect: SoundEffect) {
        val sampleId = sampleIds.getValue(effect)
        if (sampleId == 0 || sampleId !in loadedSamples) return
        soundPool.play(sampleId, 1f, 1f, 1, 0, 1f)
    }

    override fun playDelayed(effect: SoundEffect, delayMillis: Long) {
        handler.postDelayed({ play(effect) }, delayMillis)
    }

    fun release() {
        handler.removeCallbacksAndMessages(null)
        soundPool.release()
    }
}