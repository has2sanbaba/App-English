package app.petalspeak.kids.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

enum class SfxKind(val assetPath: String) {
    CORRECT("audio/sfx_correct.wav"),
    TRY_AGAIN("audio/sfx_try_again.wav"),
    CELEBRATE("audio/sfx_celebrate.wav"),
    TAP("audio/sfx_tap.wav"),
}

interface OfflineAudioEngine {
    fun playWordOrText(assetPath: String?, fallbackTextEn: String, slow: Boolean = false)
    fun playSfx(kind: SfxKind)
    fun setSoundEnabled(enabled: Boolean)
    fun stop()
    fun release()
}

class NoOpAudioEngine : OfflineAudioEngine {
    override fun playWordOrText(assetPath: String?, fallbackTextEn: String, slow: Boolean) = Unit
    override fun playSfx(kind: SfxKind) = Unit
    override fun setSoundEnabled(enabled: Boolean) = Unit
    override fun stop() = Unit
    override fun release() = Unit
}

/**
 * 100% Offline-First Audio Engine:
 * 1. First plays bundled OGG/WAV assets from assets/audio/ via MediaPlayer (zero internet!).
 * 2. Falls back to Android's on-device offline TextToSpeech (Locale.US) for extra sentences.
 * 3. Supports child-friendly slow mode (0.75x) on API 23+ and graceful fallback on API 21-22.
 */
class AndroidOfflineAudioEngine(
    private val context: Context,
) : OfflineAudioEngine {

    @Volatile
    private var soundEnabled: Boolean = true

    @Volatile
    private var ttsReady: Boolean = false

    private var tts: TextToSpeech? = null
    private var speechPlayer: MediaPlayer? = null
    private var sfxPlayer: MediaPlayer? = null

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val res = tts?.setLanguage(Locale.US)
                    ttsReady = res != TextToSpeech.LANG_MISSING_DATA &&
                        res != TextToSpeech.LANG_NOT_SUPPORTED
                }
            }
        }.onFailure {
            Log.w(TAG, "Offline TTS init skipped on this environment: ${it.message}")
        }
    }

    override fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        if (!enabled) stop()
    }

    override fun playWordOrText(assetPath: String?, fallbackTextEn: String, slow: Boolean) {
        if (!soundEnabled) return

        // Try bundled offline audio asset first
        if (!assetPath.isNullOrBlank() && playAsset(assetPath, slow)) {
            return
        }

        // Fallback to offline Android TextToSpeech (Locale.US)
        if (ttsReady && fallbackTextEn.isNotBlank()) {
            runCatching {
                tts?.setSpeechRate(if (slow) 0.72f else 0.92f)
                tts?.setPitch(1.05f)
                tts?.speak(fallbackTextEn, TextToSpeech.QUEUE_FLUSH, null, "ps_${fallbackTextEn.hashCode()}")
            }
        }
    }

    override fun playSfx(kind: SfxKind) {
        if (!soundEnabled) return
        runCatching {
            sfxPlayer?.release()
            val afd = context.assets.openFd(kind.assetPath)
            sfxPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener { it.release() }
                prepare()
                start()
            }
        }
    }

    private fun playAsset(assetPath: String, slow: Boolean): Boolean {
        return try {
            speechPlayer?.let {
                runCatching { if (it.isPlaying) it.stop() }
                runCatching { it.release() }
            }
            val afd = context.assets.openFd(assetPath)
            speechPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                prepare()
                if (slow && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    runCatching {
                        playbackParams = playbackParams.setSpeed(0.75f)
                    }
                }
                setOnCompletionListener { mp ->
                    runCatching { mp.release() }
                    if (speechPlayer === mp) speechPlayer = null
                }
                start()
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    override fun stop() {
        runCatching { speechPlayer?.stop() }
        runCatching { speechPlayer?.release() }
        speechPlayer = null
        runCatching { tts?.stop() }
    }

    override fun release() {
        stop()
        runCatching { sfxPlayer?.release() }
        sfxPlayer = null
        runCatching { tts?.shutdown() }
        tts = null
    }

    companion object {
        private const val TAG = "OfflineAudioEngine"
    }
}
