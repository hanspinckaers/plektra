package rocks.pkb.plektra

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import rocks.pkb.plektra.inputmethod.NotificationHelper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.text.style.TextAlign
import rocks.pkb.plektra.inputmethod.KeyFeedbackGroup
import kotlin.math.roundToInt

@Composable
fun TypingSoundSettingsRow() {
    val context = LocalContext.current
    var typingSoundMode by remember {
        mutableStateOf(SettingsManager.getTypingSoundMode(context))
    }
    var typingSoundOutputMode by remember {
        mutableStateOf(SettingsManager.getTypingSoundOutputMode(context))
    }
    var customTypingSoundName by remember {
        mutableStateOf(SettingsManager.getTypingSoundCustomDisplayName(context))
    }
    var tapHapticUseSystem by remember {
        mutableStateOf(SettingsManager.getTapHapticUseSystem(context))
    }
    var tapHapticDurationMs by remember {
        mutableStateOf(SettingsManager.getTapHapticDurationMs(context).toFloat())
    }
    var hapticStrengthPercent by remember {
        mutableStateOf(SettingsManager.getHapticStrengthPercent(context).toFloat())
    }
    var hardwareKeyHapticsEnabled by remember {
        mutableStateOf(SettingsManager.isHardwareKeyHapticsEnabled(context))
    }
    var typingSoundVolumePercent by remember {
        mutableStateOf(SettingsManager.getTypingSoundVolumePercent(context).toFloat())
    }
    var showTypingSoundMenu by remember { mutableStateOf(false) }
    var showOutputMenu by remember { mutableStateOf(false) }

    val typingSoundImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val imported = SettingsManager.importTypingSound(context, uri)
            if (imported) {
                typingSoundMode = SettingsManager.getTypingSoundMode(context)
                customTypingSoundName = SettingsManager.getTypingSoundCustomDisplayName(context)
                Toast.makeText(context, R.string.typing_sound_import_success, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, R.string.typing_sound_import_failed, Toast.LENGTH_LONG).show()
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .settingRow("sounds.typing_mode") { showTypingSoundMenu = true }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Keyboard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.typing_sound_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Text(
                    text = typingSoundModeLabel(typingSoundMode, customTypingSoundName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        DropdownMenu(
            expanded = showTypingSoundMenu,
            onDismissRequest = { showTypingSoundMenu = false }
        ) {
            TypingSoundDropdownItem(
                text = stringResource(R.string.typing_sound_off),
                selected = typingSoundMode == SettingsManager.TYPING_SOUND_MODE_OFF,
                onClick = {
                    typingSoundMode = SettingsManager.TYPING_SOUND_MODE_OFF
                    SettingsManager.setTypingSoundMode(context, typingSoundMode)
                    showTypingSoundMenu = false
                }
            )
            TypingSoundDropdownItem(
                text = stringResource(R.string.typing_sound_system),
                selected = typingSoundMode == SettingsManager.TYPING_SOUND_MODE_SYSTEM,
                onClick = {
                    typingSoundMode = SettingsManager.TYPING_SOUND_MODE_SYSTEM
                    SettingsManager.setTypingSoundMode(context, typingSoundMode)
                    showTypingSoundMenu = false
                }
            )
            TypingSoundDropdownItem(
                text = stringResource(R.string.typing_sound_click),
                selected = typingSoundMode == SettingsManager.TYPING_SOUND_MODE_CLICK,
                onClick = {
                    typingSoundMode = SettingsManager.TYPING_SOUND_MODE_CLICK
                    SettingsManager.setTypingSoundMode(context, typingSoundMode)
                    showTypingSoundMenu = false
                }
            )
            TypingSoundDropdownItem(
                text = stringResource(R.string.typing_sound_typewriter),
                selected = typingSoundMode == SettingsManager.TYPING_SOUND_MODE_TYPEWRITER,
                onClick = {
                    typingSoundMode = SettingsManager.TYPING_SOUND_MODE_TYPEWRITER
                    SettingsManager.setTypingSoundMode(context, typingSoundMode)
                    showTypingSoundMenu = false
                }
            )
            TypingSoundDropdownItem(
                text = stringResource(R.string.typing_sound_custom),
                selected = typingSoundMode == SettingsManager.TYPING_SOUND_MODE_CUSTOM,
                onClick = {
                    showTypingSoundMenu = false
                    typingSoundImportLauncher.launch(
                        arrayOf(
                            "application/zip",
                            "application/x-zip-compressed",
                            "application/octet-stream"
                        )
                    )
                }
            )
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .settingRow("sounds.output") { showOutputMenu = true }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Keyboard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.typing_sound_output_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Text(
                    text = typingSoundOutputModeLabel(typingSoundOutputMode),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = stringResource(R.string.typing_sound_output_dnd_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        DropdownMenu(
            expanded = showOutputMenu,
            onDismissRequest = { showOutputMenu = false }
        ) {
            TypingSoundDropdownItem(
                text = stringResource(R.string.typing_sound_output_media),
                selected = typingSoundOutputMode == SettingsManager.TYPING_SOUND_OUTPUT_MEDIA,
                onClick = {
                    typingSoundOutputMode = SettingsManager.TYPING_SOUND_OUTPUT_MEDIA
                    SettingsManager.setTypingSoundOutputMode(context, typingSoundOutputMode)
                    showOutputMenu = false
                }
            )
            TypingSoundDropdownItem(
                text = stringResource(R.string.typing_sound_output_system),
                selected = typingSoundOutputMode == SettingsManager.TYPING_SOUND_OUTPUT_SYSTEM,
                onClick = {
                    typingSoundOutputMode = SettingsManager.TYPING_SOUND_OUTPUT_SYSTEM
                    SettingsManager.setTypingSoundOutputMode(context, typingSoundOutputMode)
                    showOutputMenu = false
                }
            )
            TypingSoundDropdownItem(
                text = stringResource(R.string.typing_sound_output_notification),
                selected = typingSoundOutputMode == SettingsManager.TYPING_SOUND_OUTPUT_NOTIFICATION,
                onClick = {
                    typingSoundOutputMode = SettingsManager.TYPING_SOUND_OUTPUT_NOTIFICATION
                    SettingsManager.setTypingSoundOutputMode(context, typingSoundOutputMode)
                    showOutputMenu = false
                }
            )
        }
    }

    if (typingSoundMode != SettingsManager.TYPING_SOUND_MODE_OFF) {
        SliderSettingRow(
            linkId = "sounds.volume",
            title = stringResource(R.string.typing_sound_volume_title, typingSoundVolumePercent.toInt()),
            description = stringResource(R.string.typing_sound_volume_description),
            value = typingSoundVolumePercent,
            valueRange = 0f..100f,
            steps = 19,
            onValueChange = { value ->
                val rounded = ((value / 5f).roundToInt() * 5).coerceIn(0, 100)
                if (rounded != typingSoundVolumePercent.toInt()) {
                    typingSoundVolumePercent = rounded.toFloat()
                    SettingsManager.setTypingSoundVolumePercent(context, rounded)
                }
            }
        )
    }

    SettingsToggleRow(
        title = stringResource(R.string.tap_haptic_system_title),
        description = stringResource(R.string.tap_haptic_system_description),
        icon = Icons.Filled.Keyboard,
        checked = tapHapticUseSystem,
        linkId = "sounds.system_haptics",
        onCheckedChange = { enabled ->
            tapHapticUseSystem = enabled
            SettingsManager.setTapHapticUseSystem(context, enabled)
        }
    )

    SettingsToggleRow(
        title = stringResource(R.string.hardware_key_haptics_title),
        description = stringResource(R.string.hardware_key_haptics_description),
        icon = Icons.Filled.Keyboard,
        checked = hardwareKeyHapticsEnabled,
        linkId = "sounds.hardware_haptics",
        onCheckedChange = { enabled ->
            hardwareKeyHapticsEnabled = enabled
            SettingsManager.setHardwareKeyHapticsEnabled(context, enabled)
        }
    )

    if (!tapHapticUseSystem) {
        Surface(
            modifier = Modifier
                .fillMaxWidth().settingRow("sounds.haptic_duration")
                .height(104.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.tap_haptic_duration_title, tapHapticDurationMs.toInt()),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Text(
                    text = stringResource(R.string.tap_haptic_duration_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Slider(
                    value = tapHapticDurationMs,
                    onValueChange = { value ->
                        val rounded = (value / 5f).toInt() * 5L
                        if (rounded == tapHapticDurationMs.toLong()) {
                            return@Slider
                        }
                        tapHapticDurationMs = rounded.toFloat()
                        SettingsManager.setTapHapticDurationMs(context, rounded)
                        NotificationHelper.triggerFixedDurationHapticFeedback(
                            context,
                            rounded,
                            SettingsManager.getHapticStrengthPercent(context),
                            hardwareKey = hardwareKeyHapticsEnabled
                        )
                    },
                    valueRange = SettingsManager.getMinTapHapticDurationMs().toFloat()..
                        SettingsManager.getMaxTapHapticDurationMs().toFloat(),
                    steps = 14
                )
            }
        }

        SliderSettingRow(
            linkId = "sounds.haptic_strength",
            title = stringResource(R.string.haptic_strength_title, hapticStrengthPercent.toInt()),
            description = stringResource(R.string.haptic_strength_description),
            value = hapticStrengthPercent,
            valueRange = SettingsManager.getMinHapticStrengthPercent().toFloat()..
                SettingsManager.getMaxHapticStrengthPercent().toFloat(),
            steps = 8,
            onValueChange = { value ->
                val rounded = ((value / 10f).roundToInt() * 10).coerceIn(
                    SettingsManager.getMinHapticStrengthPercent(),
                    SettingsManager.getMaxHapticStrengthPercent()
                )
                if (rounded != hapticStrengthPercent.toInt()) {
                    hapticStrengthPercent = rounded.toFloat()
                    SettingsManager.setHapticStrengthPercent(context, rounded)
                    NotificationHelper.triggerFixedDurationHapticFeedback(
                        context,
                        SettingsManager.getTapHapticDurationMs(context),
                        rounded,
                        hardwareKey = hardwareKeyHapticsEnabled
                    )
                }
            }
        )
    }

    KeyTypeFeedbackTable()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(context.getString(R.string.typing_sound_docs_url))
                )
                context.startActivity(intent)
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.typing_sound_docs_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Text(
                    text = stringResource(R.string.typing_sound_docs_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TypingSoundDropdownItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = { Text(text) },
        onClick = onClick,
        leadingIcon = {
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = null)
            }
        }
    )
}

@Composable
private fun typingSoundModeLabel(mode: String, customName: String?): String {
    return when (mode) {
        SettingsManager.TYPING_SOUND_MODE_SYSTEM -> stringResource(R.string.typing_sound_system)
        SettingsManager.TYPING_SOUND_MODE_CLICK -> stringResource(R.string.typing_sound_click)
        SettingsManager.TYPING_SOUND_MODE_TYPEWRITER -> stringResource(R.string.typing_sound_typewriter)
        SettingsManager.TYPING_SOUND_MODE_CUSTOM -> customName ?: stringResource(R.string.typing_sound_custom)
        else -> stringResource(R.string.typing_sound_off)
    }
}

@Composable
private fun typingSoundOutputModeLabel(mode: String): String {
    return when (mode) {
        SettingsManager.TYPING_SOUND_OUTPUT_SYSTEM -> stringResource(R.string.typing_sound_output_system)
        SettingsManager.TYPING_SOUND_OUTPUT_NOTIFICATION -> stringResource(R.string.typing_sound_output_notification)
        else -> stringResource(R.string.typing_sound_output_media)
    }
}

@Composable
private fun SliderSettingRow(
    linkId: String,
    title: String,
    description: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .settingRow(linkId)
            .height(104.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = steps
            )
        }
    }
}

/** One row per key type, with a sound and a vibration checkbox each. */
@Composable
private fun KeyTypeFeedbackTable() {
    val context = LocalContext.current
    val soundEnabled = remember {
        mutableStateMapOf<KeyFeedbackGroup, Boolean>().apply {
            KeyFeedbackGroup.values().forEach { put(it, SettingsManager.isKeyGroupSoundEnabled(context, it)) }
        }
    }
    val hapticEnabled = remember {
        mutableStateMapOf<KeyFeedbackGroup, Boolean>().apply {
            KeyFeedbackGroup.values().forEach { put(it, SettingsManager.isKeyGroupHapticEnabled(context, it)) }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .settingRow("sounds.key_types")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = stringResource(R.string.key_type_feedback_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            Text(
                text = stringResource(R.string.key_type_feedback_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.weight(1f))
                KeyTypeColumnHeader(stringResource(R.string.key_type_feedback_sound))
                KeyTypeColumnHeader(stringResource(R.string.key_type_feedback_vibrate))
            }
            KeyFeedbackGroup.values().forEach { group ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(keyTypeLabel(group)),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    Box(modifier = Modifier.width(KEY_TYPE_COLUMN_WIDTH), contentAlignment = Alignment.Center) {
                        Checkbox(
                            checked = soundEnabled[group] == true,
                            onCheckedChange = { enabled ->
                                soundEnabled[group] = enabled
                                SettingsManager.setKeyGroupSoundEnabled(context, group, enabled)
                            }
                        )
                    }
                    Box(modifier = Modifier.width(KEY_TYPE_COLUMN_WIDTH), contentAlignment = Alignment.Center) {
                        Checkbox(
                            checked = hapticEnabled[group] == true,
                            onCheckedChange = { enabled ->
                                hapticEnabled[group] = enabled
                                SettingsManager.setKeyGroupHapticEnabled(context, group, enabled)
                            }
                        )
                    }
                }
            }
        }
    }
}

private val KEY_TYPE_COLUMN_WIDTH = 72.dp

@Composable
private fun KeyTypeColumnHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(KEY_TYPE_COLUMN_WIDTH),
        maxLines = 1
    )
}

private fun keyTypeLabel(group: KeyFeedbackGroup): Int = when (group) {
    KeyFeedbackGroup.Normal -> R.string.key_type_normal
    KeyFeedbackGroup.Space -> R.string.key_type_space
    KeyFeedbackGroup.Backspace -> R.string.key_type_backspace
    KeyFeedbackGroup.Enter -> R.string.key_type_enter
    KeyFeedbackGroup.Modifier -> R.string.key_type_modifier
}
