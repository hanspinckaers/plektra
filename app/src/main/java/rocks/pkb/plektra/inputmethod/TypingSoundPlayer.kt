package rocks.pkb.plektra.inputmethod

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import rocks.pkb.plektra.SettingsManager
import kotlin.random.Random

class TypingSoundPlayer(private val context: Context) {
    companion object {
        private const val MAX_STREAMS = 8
        private const val NORMAL_POOL_SIZE = 24
        private const val SPECIAL_POOL_SIZE = 5
    }

    private var soundPool: SoundPool? = null
    private var soundIdsByGroup: Map<KeyFeedbackGroup, List<Int>> = emptyMap()
    private var customSoundIdsByGroup: Map<KeyFeedbackGroup, List<Int>> = emptyMap()
    private var loadedSoundIds: Set<Int> = emptySet()
    private var activeMode: String = SettingsManager.TYPING_SOUND_MODE_OFF

    fun reload() {
        release()

        activeMode = SettingsManager.getTypingSoundMode(context)
        if (activeMode == SettingsManager.TYPING_SOUND_MODE_OFF ||
            activeMode == SettingsManager.TYPING_SOUND_MODE_SYSTEM
        ) {
            return
        }

        val pool = SoundPool.Builder()
            .setMaxStreams(MAX_STREAMS)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(resolveAudioUsage())
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()

        soundPool = pool
        loadedSoundIds = emptySet()
        pool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedSoundIds = loadedSoundIds + sampleId
            }
        }

        when (activeMode) {
            SettingsManager.TYPING_SOUND_MODE_CLICK -> {
                soundIdsByGroup = loadBuiltInPools(pool, "typing_click")
            }
            SettingsManager.TYPING_SOUND_MODE_TYPEWRITER -> {
                soundIdsByGroup = loadBuiltInPools(pool, "typing_typewriter")
            }
            SettingsManager.TYPING_SOUND_MODE_CUSTOM -> {
                customSoundIdsByGroup = loadCustomPools(pool)
            }
        }
    }

    fun play(keyCode: Int) {
        val group = KeyFeedbackGroup.forKeyCode(keyCode)
        if (!SettingsManager.isKeyGroupSoundEnabled(context, group)) {
            return
        }
        val masterVolume = SettingsManager.getTypingSoundVolumePercent(context) / 100f
        if (masterVolume <= 0f) {
            return
        }
        if (activeMode == SettingsManager.TYPING_SOUND_MODE_SYSTEM) {
            playSystemClick(group, masterVolume)
            return
        }
        val pool = soundPool ?: return
        val candidateIds = if (activeMode == SettingsManager.TYPING_SOUND_MODE_CUSTOM) {
            customSoundsForGroup(group)
        } else {
            soundIdsByGroup[group].orEmpty()
        }
        val availableIds = candidateIds.filter { it in loadedSoundIds }
        if (availableIds.isEmpty()) {
            return
        }

        val soundId = availableIds.random(Random.Default)
        val volume = Random.nextDouble(0.82, 1.0).toFloat() * masterVolume
        val rate = Random.nextDouble(0.965, 1.035).toFloat()
        pool.play(soundId, volume, volume, 1, 0, rate)
    }

    /**
     * Android's own keyboard click. The volume overload plays even when the system
     * "touch sounds" setting is off, which is what a keyboard sound choice should do.
     */
    private fun playSystemClick(group: KeyFeedbackGroup, volume: Float) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        audioManager.playSoundEffect(systemSoundEffect(group), volume)
    }

    fun release() {
        soundPool?.release()
        soundPool = null
        soundIdsByGroup = emptyMap()
        customSoundIdsByGroup = emptyMap()
        loadedSoundIds = emptySet()
    }

    private fun resolveAudioUsage(): Int {
        return when (SettingsManager.getTypingSoundOutputMode(context)) {
            SettingsManager.TYPING_SOUND_OUTPUT_SYSTEM -> AudioAttributes.USAGE_ASSISTANCE_SONIFICATION
            SettingsManager.TYPING_SOUND_OUTPUT_NOTIFICATION -> AudioAttributes.USAGE_NOTIFICATION
            else -> AudioAttributes.USAGE_MEDIA
        }
    }

    private fun loadBuiltInPools(pool: SoundPool, prefix: String): Map<KeyFeedbackGroup, List<Int>> {
        return KeyFeedbackGroup.values().associateWith { group ->
            val count = if (group == KeyFeedbackGroup.Normal) NORMAL_POOL_SIZE else SPECIAL_POOL_SIZE
            (1..count).mapNotNull { index ->
                val resourceId = context.resources.getIdentifier(
                    "${prefix}_${group.resourceName}_$index",
                    "raw",
                    context.packageName
                )
                if (resourceId == 0) null else pool.load(context, resourceId, 1)
            }
        }
    }

    private fun loadCustomPools(pool: SoundPool): Map<KeyFeedbackGroup, List<Int>> {
        val filesByGroup = SettingsManager.getTypingSoundCustomGroupFiles(context)
        return KeyFeedbackGroup.values().associateWith { group ->
            filesByGroup[group.resourceName].orEmpty().map { file ->
                pool.load(file.absolutePath, 1)
            }
        }
    }

    private fun customSoundsForGroup(group: KeyFeedbackGroup): List<Int> {
        return customSoundIdsByGroup[group]
            .orEmpty()
            .ifEmpty { customSoundIdsByGroup[KeyFeedbackGroup.Normal].orEmpty() }
    }
}

internal fun systemSoundEffect(group: KeyFeedbackGroup): Int = when (group) {
    KeyFeedbackGroup.Space -> AudioManager.FX_KEYPRESS_SPACEBAR
    KeyFeedbackGroup.Backspace -> AudioManager.FX_KEYPRESS_DELETE
    KeyFeedbackGroup.Enter -> AudioManager.FX_KEYPRESS_RETURN
    KeyFeedbackGroup.Normal,
    KeyFeedbackGroup.Modifier -> AudioManager.FX_KEYPRESS_STANDARD
}
