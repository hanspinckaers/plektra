package rocks.pkb.plektra.inputmethod

import android.view.KeyEvent

/**
 * The kind of key a sound or vibration belongs to.
 *
 * Sound packs use [resourceName] as their folder name, and per-key-type sound and
 * vibration settings are stored under it, so the names must never change.
 */
enum class KeyFeedbackGroup(val resourceName: String) {
    Normal("normal"),
    Space("space"),
    Backspace("backspace"),
    Enter("enter"),
    Modifier("modifier");

    companion object {
        fun forKeyCode(keyCode: Int): KeyFeedbackGroup = when (keyCode) {
            KeyEvent.KEYCODE_SPACE -> Space
            KeyEvent.KEYCODE_DEL,
            KeyEvent.KEYCODE_FORWARD_DEL -> Backspace
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER -> Enter
            KeyEvent.KEYCODE_SHIFT_LEFT,
            KeyEvent.KEYCODE_SHIFT_RIGHT,
            KeyEvent.KEYCODE_CTRL_LEFT,
            KeyEvent.KEYCODE_CTRL_RIGHT,
            KeyEvent.KEYCODE_ALT_LEFT,
            KeyEvent.KEYCODE_ALT_RIGHT,
            KeyEvent.KEYCODE_META_LEFT,
            KeyEvent.KEYCODE_META_RIGHT,
            KeyEvent.KEYCODE_FUNCTION,
            KeyEvent.KEYCODE_SYM -> Modifier
            else -> Normal
        }
    }
}
