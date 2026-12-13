package com.asb.asbkeyboard.settings

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.asb.asbkeyboard.ASBKeyboard
import com.asb.asbkeyboard.BuildConfig
import com.asb.asbkeyboard.R
import com.asb.asbkeyboard.feedback.Speaker
import com.asb.asbkeyboard.learn.LearnActivity
import com.asb.asbkeyboard.learn.ListeningActivity
import com.asb.asbkeyboard.learn.PracticeActivity
import com.asb.asbkeyboard.ui.AsbOutlinedButton
import com.asb.asbkeyboard.ui.AsbTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * The app's launcher screen: helps turn the keyboard on, holds its settings and has a field to
 * try it. It is meant for setup, often with a sighted helper; the keyboard itself needs no screen.
 * Buttons at the top open the chart of braille characters ([LearnActivity]) and the two practice
 * games: by sight ([PracticeActivity]) and by ear, for blind people ([ListeningActivity]).
 */
class SettingsActivity : ComponentActivity() {

    private data class KeyboardStatus(val enabled: Boolean, val selected: Boolean)

    private val status = mutableStateOf(KeyboardStatus(enabled = false, selected = false))

    /** Says a sample sentence at a new voice speed, so it can be heard at once. */
    private lateinit var speaker: Speaker

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val repository = SettingsRepository(this)
        speaker = Speaker(this)
        setContent {
            AsbTheme {
                val settings by repository.settings.collectAsStateWithLifecycle(initialValue = KeyboardSettings())
                val scope = rememberCoroutineScope()
                val current by status
                SettingsScreen(
                    enabled = current.enabled,
                    selected = current.selected,
                    settings = settings,
                    onOpenLearn = { startActivity(Intent(this, LearnActivity::class.java)) },
                    onOpenPractice = { startActivity(Intent(this, PracticeActivity::class.java)) },
                    onOpenListening = { startActivity(Intent(this, ListeningActivity::class.java)) },
                    onOpenInputSettings = { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) },
                    onOpenSpeechSettings = ::openSpeechSettings,
                    onSpeechRateChange = { rate ->
                        scope.launch { repository.update { it.copy(speechRate = rate) } }
                        speaker.speechRate = SpeechRate.factor(rate)
                        speaker.newAction()
                        speaker.say(getString(R.string.settings_speech_rate_sample))
                    },
                    onChooseKeyboard = { getSystemService(InputMethodManager::class.java)?.showInputMethodPicker() },
                    onChange = { transform -> scope.launch { repository.update(transform) } },
                    onReset = { scope.launch { repository.update { KeyboardSettings() } } },
                )
            }
        }
    }

    override fun onStop() {
        speaker.stop()
        super.onStop()
    }

    override fun onDestroy() {
        speaker.shutdown()
        super.onDestroy()
    }

    /**
     * TalkBack speaks with the phone's text-to-speech voice, whose speed only Android's own
     * settings can change: no app may change it. Falls back to the accessibility settings.
     */
    private fun openSpeechSettings() {
        val tts = Intent("com.android.settings.TTS_SETTINGS")
        try {
            startActivity(tts)
        } catch (_: ActivityNotFoundException) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    // The keyboard picker is a dialog: the choice is made without leaving this activity.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) refreshStatus()
    }

    private fun refreshStatus() {
        val keyboard = ComponentName(this, ASBKeyboard::class.java)
        val enabled = getSystemService(InputMethodManager::class.java)
            ?.enabledInputMethodList
            ?.any { it.component == keyboard } == true
        val current = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        val selected = current != null && ComponentName.unflattenFromString(current) == keyboard
        status.value = KeyboardStatus(enabled, selected)
    }
}

@Composable
private fun SettingsScreen(
    enabled: Boolean,
    selected: Boolean,
    settings: KeyboardSettings,
    onOpenLearn: () -> Unit,
    onOpenPractice: () -> Unit,
    onOpenListening: () -> Unit,
    onOpenInputSettings: () -> Unit,
    onOpenSpeechSettings: () -> Unit,
    onSpeechRateChange: (Int) -> Unit,
    onChooseKeyboard: () -> Unit,
    onChange: ((KeyboardSettings) -> KeyboardSettings) -> Unit,
    onReset: () -> Unit,
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            SectionHeading(stringResource(R.string.settings_setup))
            SetupStep(
                title = stringResource(R.string.settings_step_enable),
                done = enabled,
                button = stringResource(R.string.settings_step_enable_button),
                onClick = onOpenInputSettings,
            )
            SetupStep(
                title = stringResource(R.string.settings_step_select),
                done = selected,
                button = stringResource(R.string.settings_step_select_button),
                onClick = onChooseKeyboard,
            )

            SectionHeading(stringResource(R.string.settings_title))
            SwitchRow(
                title = stringResource(R.string.settings_speech),
                summary = stringResource(R.string.settings_speech_summary),
                checked = settings.speech,
                onCheckedChange = { on -> onChange { it.copy(speech = on) } },
            )
            ValueSlider(
                title = stringResource(R.string.settings_speech_rate),
                summary = stringResource(R.string.settings_speech_rate_summary),
                value = settings.speechRate,
                range = SpeechRate.MIN..SpeechRate.MAX,
                step = SpeechRate.STEP,
                format = { stringResource(R.string.settings_speech_rate_value, it) },
                onValueChange = onSpeechRateChange,
            )
            AsbOutlinedButton(onClick = onOpenSpeechSettings, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.settings_talkback_rate))
            }
            SwitchRow(
                title = stringResource(R.string.settings_vibration),
                summary = null,
                checked = settings.vibration,
                onCheckedChange = { on -> onChange { it.copy(vibration = on) } },
            )
            SwitchRow(
                title = stringResource(R.string.settings_turkish),
                summary = stringResource(R.string.settings_turkish_summary),
                checked = settings.turkishLetters,
                onCheckedChange = { on -> onChange { it.copy(turkishLetters = on) } },
            )
            SwitchRow(
                title = stringResource(R.string.settings_tolerance),
                summary = stringResource(R.string.settings_tolerance_summary),
                checked = settings.errorTolerance,
                onCheckedChange = { on -> onChange { it.copy(errorTolerance = on) } },
            )
            SwitchRow(
                title = stringResource(R.string.settings_mic),
                summary = stringResource(R.string.settings_mic_summary),
                checked = settings.micButton,
                onCheckedChange = { on -> onChange { it.copy(micButton = on) } },
            )
            RadioGroup(
                title = stringResource(R.string.settings_mic_position),
                options = listOf(
                    MicPosition.RIGHT to stringResource(R.string.settings_mic_right),
                    MicPosition.LEFT to stringResource(R.string.settings_mic_left),
                ),
                selected = settings.micPosition,
                onSelect = { position -> onChange { it.copy(micPosition = position) } },
            )
            SwitchRow(
                title = stringResource(R.string.settings_full_screen),
                summary = stringResource(R.string.settings_full_screen_summary),
                checked = settings.fullScreen,
                onCheckedChange = { on -> onChange { it.copy(fullScreen = on) } },
            )
            ValueSlider(
                title = stringResource(R.string.settings_delay),
                summary = stringResource(R.string.settings_delay_summary),
                value = settings.typingDelay,
                range = TypingDelay.MIN..TypingDelay.MAX,
                step = 1,
                format = { stringResource(R.string.settings_delay_value, it / 10f) },
                onValueChange = { delay -> onChange { it.copy(typingDelay = delay) } },
            )
            ResetButton(onReset)

            SectionHeading(stringResource(R.string.settings_try))
            var text by rememberSaveable { mutableStateOf("") }
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(stringResource(R.string.settings_try_hint)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )

            SectionHeading(stringResource(R.string.settings_lessons))
            AsbOutlinedButton(onClick = onOpenLearn, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.learn_open))
            }
            AsbOutlinedButton(onClick = onOpenPractice, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.practice_open))
            }
            AsbOutlinedButton(onClick = onOpenListening, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.listen_open))
            }

            SectionHeading(stringResource(R.string.settings_help_title))
            Text(stringResource(R.string.settings_help), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(top = 8.dp)
            .semantics { heading() },
    )
}

@Composable
private fun SetupStep(title: String, done: Boolean, button: String, onClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Read as one item by TalkBack: "1. Turn on ..., Done".
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(
                text = stringResource(if (done) R.string.settings_status_done else R.string.settings_status_todo),
                color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(button) }
    }
}

@Composable
private fun SwitchRow(title: String, summary: String?, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    // The whole row is one switch, so it is a large touch target and one TalkBack item.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (summary != null) {
                Text(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** A setting chosen from a few [options], one radio button each. TalkBack reads them as one group. */
@Composable
private fun <T> RadioGroup(title: String, options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    Column(Modifier.selectableGroup()) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        for ((value, label) in options) {
            // The whole row is the radio button, so it is a large touch target and one TalkBack item.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected = value == selected, role = Role.RadioButton, onClick = { onSelect(value) })
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = value == selected, onClick = null)
                Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 12.dp))
            }
        }
    }
}

@Composable
private fun ResetButton(onReset: () -> Unit) {
    var asking by rememberSaveable { mutableStateOf(false) }
    AsbOutlinedButton(onClick = { asking = true }, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.settings_reset))
    }
    if (asking) {
        // Asks first: one stray tap would otherwise undo every setting.
        AlertDialog(
            onDismissRequest = { asking = false },
            title = { Text(stringResource(R.string.settings_reset_question)) },
            text = {
                val defaults = KeyboardSettings()
                Text(stringResource(R.string.settings_reset_message, defaults.typingDelay / 10f))
            },
            confirmButton = {
                TextButton(onClick = {
                    asking = false
                    onReset()
                }) { Text(stringResource(R.string.settings_reset_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { asking = false }) { Text(stringResource(R.string.settings_reset_cancel)) }
            },
        )
    }
}

/** A setting chosen from [range] in steps of [step], shown with [format]. */
@Composable
private fun ValueSlider(
    title: String,
    summary: String,
    value: Int,
    range: IntRange,
    step: Int,
    format: @Composable (Int) -> String,
    onValueChange: (Int) -> Unit,
) {
    // Moves freely while dragging and is saved once, when released.
    val slider = rememberSliderState(
        value = value.toFloat(),
        steps = (range.last - range.first) / step - 1,
        trackRange = range.first.toFloat()..range.last.toFloat(),
    )
    // Follow changes made elsewhere, for example with the keyboard's options menu.
    LaunchedEffect(value) { slider.value = value.toFloat() }
    val shown = format(slider.value.roundToInt())
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(
            summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Slider(
                state = slider,
                onValueChange = { slider.value = it },
                onValueChangeFinished = { onValueChange(slider.value.roundToInt()) },
                modifier = Modifier
                    .weight(1f)
                    .semantics { stateDescription = shown },
            )
            Text(shown, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 16.dp))
        }
    }
}
