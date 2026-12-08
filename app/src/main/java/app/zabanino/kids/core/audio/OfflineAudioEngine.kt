package app.zabanino.kids.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale
import java.util.UUID

object SpeechPlaybackRate {
    const val NORMAL = 1.0f
    const val SLOW = 0.78f
}

enum class SfxKind(val assetPath: String) {
    CORRECT("audio/sfx_correct.wav"),
    TRY_AGAIN("audio/sfx_try_again.wav"),
    CELEBRATE("audio/sfx_celebrate.wav"),
    TAP("audio/sfx_tap.wav"),
}

interface OfflineAudioEngine {
    fun playWordOrText(assetPath: String?, fallbackEnglishText: String, slow: Boolean = false)
    fun playSfx(kind: SfxKind)
    fun setSoundEnabled(enabled: Boolean)
    fun onAppBackgrounded()
    fun onAppForegrounded()
    fun stopAll()
    fun release()
}

/**
 * 100% offline audio engine for Zabanino (زبانینو):
 * 1. Plays bundled American English OGG clips for every word, sentence, dialogue, story, phonics & Starters audio.
 * 2. Automatically falls back to on-device Android TextToSpeech (Locale.US) if a clip is absent.
 * 3. Plays soft kid-friendly WAV sound effects with safe MediaPlayer cleanup.
 * Background music is intentionally not part of the app.
 */
class AndroidOfflineAudioEngine(private val context: Context) : OfflineAudioEngine {

    private var speechPlayer: MediaPlayer? = null
    private var sfxPlayer: MediaPlayer? = null

    private var tts: TextToSpeech? = null

    @Volatile
    private var ttsReady = false

    @Volatile
    private var soundEnabled = true

    init {
        initTts()
    }

    private fun initTts() {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val res = tts?.setLanguage(Locale.US)
                    ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                }
            }
        }
    }

    override fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        if (!enabled) {
            stopSpeechAndSfx()
        }
    }

    override fun onAppBackgrounded() {
        stopSpeechAndSfx()
    }

    override fun onAppForegrounded() = Unit

    override fun playWordOrText(assetPath: String?, fallbackEnglishText: String, slow: Boolean) {
        if (!soundEnabled) return
        val cleanText = fallbackEnglishText.trim()
        stopSpeechOnly()

        if (!assetPath.isNullOrBlank() && tryPlayAsset(assetPath, slow)) {
            return
        }
        if (cleanText.isNotEmpty()) {
            speakTts(cleanText, slow)
        }
    }

    override fun playSfx(kind: SfxKind) {
        if (!soundEnabled) return
        runCatching {
            releaseSfxPlayer()
            val mp = context.assets.openFd(kind.assetPath).use { afd ->
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    setOnCompletionListener { player ->
                        if (sfxPlayer === player) sfxPlayer = null
                        runCatching { player.release() }
                    }
                    setOnErrorListener { player, _, _ ->
                        if (sfxPlayer === player) sfxPlayer = null
                        runCatching { player.release() }
                        true
                    }
                    prepare()
                    start()
                }
            }
            sfxPlayer = mp
        }.onFailure {
            Log.d(TAG, "SFX playback skipped: ${it.message}")
        }
    }

    override fun stopAll() {
        stopSpeechAndSfx()
    }

    override fun release() {
        stopAll()
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
    }

    private fun tryPlayAsset(assetPath: String, slow: Boolean): Boolean {
        // PlaybackParams are unavailable below API 23. Use the speech synthesizer instead of
        // silently playing the ordinary-speed bundled clip on supported API 21–22 devices.
        if (slow && Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return false
        return runCatching {
            val mp = context.assets.openFd(assetPath).use { afd ->
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build(),
                    )
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    setOnCompletionListener { player ->
                        if (speechPlayer === player) speechPlayer = null
                        runCatching { player.release() }
                    }
                    setOnErrorListener { player, _, _ ->
                        if (speechPlayer === player) speechPlayer = null
                        runCatching { player.release() }
                        true
                    }
                    prepare()
                    if (slow) {
                        playbackParams = android.media.PlaybackParams()
                            .setSpeed(SpeechPlaybackRate.SLOW)
                            .setPitch(1.0f)
                    }
                    if (!isPlaying) {
                        start()
                    }
                }
            }
            speechPlayer = mp
            true
        }.getOrElse {
            Log.d(TAG, "Asset '$assetPath' not found or failed, using TTS fallback")
            false
        }
    }

    private fun speakTts(text: String, slow: Boolean) {
        if (!ttsReady) return
        runCatching {
            tts?.setSpeechRate(if (slow) SpeechPlaybackRate.SLOW else SpeechPlaybackRate.NORMAL)
            tts?.setPitch(1.04f)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "zabanino_${UUID.randomUUID()}")
        }
    }

    private fun stopSpeechOnly() {
        val sp = speechPlayer
        speechPlayer = null
        if (sp != null) {
            runCatching { if (sp.isPlaying) sp.stop() }
            runCatching { sp.release() }
        }
        runCatching { tts?.stop() }
    }

    private fun releaseSfxPlayer() {
        val sfx = sfxPlayer
        sfxPlayer = null
        if (sfx != null) {
            runCatching { if (sfx.isPlaying) sfx.stop() }
            runCatching { sfx.release() }
        }
    }

    private fun stopSpeechAndSfx() {
        stopSpeechOnly()
        releaseSfxPlayer()
    }

    companion object {
        private const val TAG = "OfflineAudioEngine"
    }
}

class NoOpAudioEngine : OfflineAudioEngine {
    override fun playWordOrText(assetPath: String?, fallbackEnglishText: String, slow: Boolean) = Unit
    override fun playSfx(kind: SfxKind) = Unit
    override fun setSoundEnabled(enabled: Boolean) = Unit
    override fun onAppBackgrounded() = Unit
    override fun onAppForegrounded() = Unit
    override fun stopAll() = Unit
    override fun release() = Unit
}
