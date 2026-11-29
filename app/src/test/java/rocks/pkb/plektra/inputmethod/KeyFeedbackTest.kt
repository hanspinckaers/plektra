package rocks.pkb.plektra.inputmethod

import android.content.Context
import android.media.AudioManager
import android.os.VibrationEffect
import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import rocks.pkb.plektra.SettingsManager

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class KeyFeedbackTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Before
    fun resetSettings() {
        SettingsManager.getPreferences(context).edit().clear().commit()
    }

    @Test
    fun keysLandInTheirFeedbackGroup() {
        assertEquals(KeyFeedbackGroup.Normal, KeyFeedbackGroup.forKeyCode(KeyEvent.KEYCODE_A))
        assertEquals(KeyFeedbackGroup.Normal, KeyFeedbackGroup.forKeyCode(KeyEvent.KEYCODE_1))
        assertEquals(KeyFeedbackGroup.Space, KeyFeedbackGroup.forKeyCode(KeyEvent.KEYCODE_SPACE))
        assertEquals(KeyFeedbackGroup.Backspace, KeyFeedbackGroup.forKeyCode(KeyEvent.KEYCODE_DEL))
        assertEquals(KeyFeedbackGroup.Backspace, KeyFeedbackGroup.forKeyCode(KeyEvent.KEYCODE_FORWARD_DEL))
        assertEquals(KeyFeedbackGroup.Enter, KeyFeedbackGroup.forKeyCode(KeyEvent.KEYCODE_ENTER))
        assertEquals(KeyFeedbackGroup.Modifier, KeyFeedbackGroup.forKeyCode(KeyEvent.KEYCODE_SHIFT_LEFT))
        assertEquals(KeyFeedbackGroup.Modifier, KeyFeedbackGroup.forKeyCode(KeyEvent.KEYCODE_ALT_RIGHT))
        assertEquals(KeyFeedbackGroup.Modifier, KeyFeedbackGroup.forKeyCode(KeyEvent.KEYCODE_SYM))
    }

    @Test
    fun soundPackFolderNamesStayStable() {
        assertEquals(
            listOf("normal", "space", "backspace", "enter", "modifier"),
            KeyFeedbackGroup.values().map { it.resourceName }
        )
    }

    @Test
    fun defaultsKeepExistingBehaviour() {
        assertFalse(SettingsManager.isHardwareKeyHapticsEnabled(context))
        assertEquals(100, SettingsManager.getHapticStrengthPercent(context))
        assertEquals(100, SettingsManager.getTypingSoundVolumePercent(context))
        KeyFeedbackGroup.values().forEach { group ->
            assertTrue(SettingsManager.isKeyGroupSoundEnabled(context, group))
            assertTrue(SettingsManager.isKeyGroupHapticEnabled(context, group))
        }
    }

    @Test
    fun perGroupSettingsAreIndependent() {
        SettingsManager.setKeyGroupHapticEnabled(context, KeyFeedbackGroup.Space, false)
        SettingsManager.setKeyGroupSoundEnabled(context, KeyFeedbackGroup.Enter, false)

        assertFalse(SettingsManager.isKeyGroupHapticEnabled(context, KeyFeedbackGroup.Space))
        assertTrue(SettingsManager.isKeyGroupSoundEnabled(context, KeyFeedbackGroup.Space))
        assertFalse(SettingsManager.isKeyGroupSoundEnabled(context, KeyFeedbackGroup.Enter))
        assertTrue(SettingsManager.isKeyGroupHapticEnabled(context, KeyFeedbackGroup.Enter))
    }

    @Test
    fun strengthAndVolumeAreClamped() {
        SettingsManager.setHapticStrengthPercent(context, 0)
        assertEquals(SettingsManager.getMinHapticStrengthPercent(), SettingsManager.getHapticStrengthPercent(context))
        SettingsManager.setHapticStrengthPercent(context, 500)
        assertEquals(100, SettingsManager.getHapticStrengthPercent(context))
        SettingsManager.setTypingSoundVolumePercent(context, -20)
        assertEquals(0, SettingsManager.getTypingSoundVolumePercent(context))
    }

    @Test
    fun strengthMapsToVibratorAmplitude() {
        assertEquals(VibrationEffect.DEFAULT_AMPLITUDE, NotificationHelper.hapticAmplitude(100))
        assertEquals(128, NotificationHelper.hapticAmplitude(50))
        assertEquals(26, NotificationHelper.hapticAmplitude(10))
        assertEquals(3, NotificationHelper.hapticAmplitude(1))
    }

    @Test
    fun androidClickModeIsKeptAndMapsKeyTypes() {
        SettingsManager.setTypingSoundMode(context, SettingsManager.TYPING_SOUND_MODE_SYSTEM)
        assertEquals(SettingsManager.TYPING_SOUND_MODE_SYSTEM, SettingsManager.getTypingSoundMode(context))
        assertEquals(AudioManager.FX_KEYPRESS_STANDARD, systemSoundEffect(KeyFeedbackGroup.Normal))
        assertEquals(AudioManager.FX_KEYPRESS_SPACEBAR, systemSoundEffect(KeyFeedbackGroup.Space))
        assertEquals(AudioManager.FX_KEYPRESS_DELETE, systemSoundEffect(KeyFeedbackGroup.Backspace))
        assertEquals(AudioManager.FX_KEYPRESS_RETURN, systemSoundEffect(KeyFeedbackGroup.Enter))
    }
}
