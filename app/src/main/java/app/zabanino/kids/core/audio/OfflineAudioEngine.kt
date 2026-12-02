package app.zabanino.kids.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale
import java.util.UUID

object SpeechPlaybackRate {
    const val NORMAL = 1.0f
    const val SLOW = 0.68f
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
    fun setMusicEnabled(enabled: Boolean)
    fun onAppBackgrounded()
    fun onAppForegrounded()
    fun stopAll()
    fun release()
}

/**
 * 100% offline audio engine for Zabanino (زبانینو):
 * 1. Plays bundled American English OGG clips for every word, sentence, dialogue, story, phonics & Starters audio.
 * 2. Automatically falls back to on-device Android TextToSpeech (Locale.US) if a clip is absent.
 * 3. Plays gentle, seamless-looping offline background music (`audio/bgm_joyful_loop.ogg`) with
 *    automatic speech ducking and clean Activity lifecycle pause/resume.
 * 4. Plays soft kid-friendly WAV sound effects with safe MediaPlayer cleanup.
 */
class AndroidOfflineAudioEngine(private val context: Context) : OfflineAudioEngine {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechPlayer: MediaPlayer? = null
    private var sfxPlayer: MediaPlayer? = null
    private var musicPlayer: MediaPlayer? = null

    private var tts: TextToSpeech? = null

    @Volatile
    private var ttsReady = false

    @Volatile
    private var soundEnabled = true

    @Volatile
    private var musicEnabled = false

    @Volatile
    private var isBackgrounded = false

    private val restoreMusicVolumeRunnable = Runnable {
        setMusicVolume(BGM_NORMAL_VOLUME)
    }

    init {
        initTts()
    }

    private fun initTts() {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val res = tts?.setLanguage(Locale.US)
                    ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                    tts?.setOnUtteranceProgressListener(
                        object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                duckMusicForSpeech()
                            }

                            override fun onDone(utteranceId: String?) {
                                scheduleRestoreMusicVolume()
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                scheduleRestoreMusicVolume()
                            }
                        },
                    )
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

    override fun setMusicEnabled(enabled: Boolean) {
        val changed = musicEnabled != enabled
        musicEnabled = enabled
        if (!enabled) {
            stopAndReleaseMusic()
        } else if (!isBackgrounded && (changed || musicPlayer == null || musicPlayer?.isPlaying == false)) {
            startOrResumeMusic()
        }
    }

    override fun onAppBackgrounded() {
        isBackgrounded = true
        runCatching {
            if (musicPlayer?.isPlaying == true) {
                musicPlayer?.pause()
            }
        }
        stopSpeechAndSfx()
    }

    override fun onAppForegrounded() {
        isBackgrounded = false
        if (musicEnabled) {
            startOrResumeMusic()
        }
    }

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
        stopAndReleaseMusic()
    }

    override fun release() {
        mainHandler.removeCallbacks(restoreMusicVolumeRunnable)
        stopAll()
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
    }

    private fun startOrResumeMusic() {
        if (!musicEnabled || isBackgrounded) return
        runCatching {
            val existing = musicPlayer
            if (existing != null) {
                if (!existing.isPlaying) {
                    setMusicVolume(BGM_NORMAL_VOLUME)
                    existing.start()
                }
                return
            }
            val mp = context.assets.openFd(BGM_ASSET_PATH).use { afd ->
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    isLooping = true
                    setVolume(BGM_NORMAL_VOLUME, BGM_NORMAL_VOLUME)
                    setOnErrorListener { player, _, _ ->
                        if (musicPlayer === player) musicPlayer = null
                        runCatching { player.release() }
                        true
                    }
                    prepare()
                    start()
                }
            }
            musicPlayer = mp
        }.onFailure { err ->
            Log.w(TAG, "Background music unavailable: ${err.message}")
        }
    }

    private fun stopAndReleaseMusic() {
        mainHandler.removeCallbacks(restoreMusicVolumeRunnable)
        val mp = musicPlayer
        musicPlayer = null
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) mp.stop()
            }
            runCatching { mp.release() }
        }
    }

    private fun duckMusicForSpeech() {
        mainHandler.removeCallbacks(restoreMusicVolumeRunnable)
        setMusicVolume(BGM_DUCKED_VOLUME)
    }

    private fun scheduleRestoreMusicVolume() {
        mainHandler.removeCallbacks(restoreMusicVolumeRunnable)
        mainHandler.postDelayed(restoreMusicVolumeRunnable, 280L)
    }

    private fun setMusicVolume(vol: Float) {
        runCatching {
            musicPlayer?.setVolume(vol, vol)
        }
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
                        scheduleRestoreMusicVolume()
                    }
                    setOnErrorListener { player, _, _ ->
                        if (speechPlayer === player) speechPlayer = null
                        runCatching { player.release() }
                        scheduleRestoreMusicVolume()
                        true
                    }
                    prepare()
                    duckMusicForSpeech()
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
            duckMusicForSpeech()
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
        scheduleRestoreMusicVolume()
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
        const val BGM_ASSET_PATH = "audio/bgm_joyful_loop.ogg"
        private const val BGM_NORMAL_VOLUME = 0.24f
        private const val BGM_DUCKED_VOLUME = 0.05f
    }
}

class NoOpAudioEngine : OfflineAudioEngine {
    override fun playWordOrText(assetPath: String?, fallbackEnglishText: String, slow: Boolean) = Unit
    override fun playSfx(kind: SfxKind) = Unit
    override fun setSoundEnabled(enabled: Boolean) = Unit
    override fun setMusicEnabled(enabled: Boolean) = Unit
    override fun onAppBackgrounded() = Unit
    override fun onAppForegrounded() = Unit
    override fun stopAll() = Unit
    override fun release() = Unit
}
