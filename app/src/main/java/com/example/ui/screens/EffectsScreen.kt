package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.VoiceEffectPreset
import com.example.data.model.VoiceSettings
import com.example.ui.components.CinematicWaveBars
import com.example.ui.components.GlassPlumCard
import com.example.ui.components.modeAccentColor
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DeepRoyalPurple
import com.example.ui.theme.ElevatedAubergine
import com.example.ui.theme.PlumBorder
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.WarmIvory
import com.example.viewmodel.RadhaControlState
import com.example.voice.VoiceEngineState
import kotlin.math.roundToInt

@Composable
fun EffectsScreen(
    controlState: RadhaControlState,
    voiceState: VoiceEngineState,
    onApplyPreset: (VoiceEffectPreset) -> Unit,
    onUpdateSettings: ((VoiceSettings) -> VoiceSettings) -> Unit,
    onTestVoice: () -> Unit,
    onStopVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = controlState.voiceSettings
    val accent = modeAccentColor(controlState.activeMode)
    var showVoicePicker by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "fx_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(id = R.string.fx_header),
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmIvory
                )
                Text(
                    text = "Tune pitch, bass weight, speed, and dramatic pauses for cinematic delivery.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Live Soundwave Preview Card
        item(key = "fx_preview_card") {
            GlassPlumCard(
                accentBorder = accent.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "“जहाँ राधा के आवाज गूंजेला, उहाँ सबके ध्यान अपने आप खिंच जाला!”",
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmIvory
                    )
                    CinematicWaveBars(
                        active = voiceState.isSpeaking,
                        accentColor = accent,
                        barCount = 24,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (voiceState.isSpeaking) onStopVoice() else onTestVoice()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (voiceState.isSpeaking) RoyalAmethyst else CrimsonPrimary,
                                contentColor = WarmIvory
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("test_voice_button")
                        ) {
                            Icon(
                                imageVector = if (voiceState.isSpeaking) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (voiceState.isSpeaking) "Stop Preview" else stringResource(id = R.string.fx_test_voice),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    Text(
                        text = "Active Voice: ${voiceState.activeVoiceName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Preset Pills
        item(key = "fx_presets") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CINEMATIC PRESETS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(
                        VoiceEffectPreset.entries.filter { it != VoiceEffectPreset.CUSTOM },
                        key = { it.id }
                    ) { preset ->
                        val selected = settings.preset == preset
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) accent.copy(alpha = 0.22f) else ElevatedAubergine.copy(alpha = 0.85f),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) accent else PlumBorder
                            ),
                            modifier = Modifier
                                .testTag("fx_preset_${preset.id}")
                                .clickable { onApplyPreset(preset) }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) WarmIvory else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Fine-tune Studio Sliders
        item(key = "fx_sliders") {
            GlassPlumCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    EffectSliderRow(
                        label = "Voice Depth (Pitch)",
                        valueDisplay = "${"%.2f".format(settings.pitch)}×",
                        value = settings.pitch,
                        range = 0.65f..1.25f,
                        accent = CrimsonGlow,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(preset = VoiceEffectPreset.CUSTOM, pitch = v) }
                        }
                    )
                    EffectSliderRow(
                        label = "Dialogue Speed",
                        valueDisplay = "${"%.2f".format(settings.speechRate)}×",
                        value = settings.speechRate,
                        range = 0.65f..1.30f,
                        accent = RoyalAmethyst,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(preset = VoiceEffectPreset.CUSTOM, speechRate = v) }
                        }
                    )
                    EffectSliderRow(
                        label = "Bass Weight",
                        valueDisplay = "${(settings.bassBoost * 100).roundToInt()}%",
                        value = settings.bassBoost,
                        range = 0f..1f,
                        accent = RoyalGold,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(preset = VoiceEffectPreset.CUSTOM, bassBoost = v) }
                        }
                    )
                    EffectSliderRow(
                        label = "Cinema Echo Pacing",
                        valueDisplay = "${(settings.reverbLevel * 100).roundToInt()}%",
                        value = settings.reverbLevel,
                        range = 0f..1f,
                        accent = CrimsonGlow,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(preset = VoiceEffectPreset.CUSTOM, reverbLevel = v) }
                        }
                    )
                }
            }
        }

        // Toggles + Voice Accent Picker
        item(key = "fx_toggles") {
            GlassPlumCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToggleOptionRow(
                        title = "Dramatic Pause Beats",
                        subtitle = "Inserts theatrical silence between punchlines.",
                        checked = settings.dramaticPause,
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(dramaticPause = checked) }
                        },
                        testTag = "toggle_dramatic_pause"
                    )
                    ToggleOptionRow(
                        title = "Auto-Speak Replies",
                        subtitle = "Radha speaks every answer aloud automatically.",
                        checked = settings.autoSpeak,
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(autoSpeak = checked) }
                        },
                        testTag = "toggle_auto_speak"
                    )

                    Box {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DeepRoyalPurple,
                            border = BorderStroke(1.dp, PlumBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_accent_selector")
                                .clickable { showVoicePicker = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Voice Accent Profile",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = WarmIvory
                                    )
                                    Text(
                                        text = voiceState.activeVoiceName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = "Choose voice",
                                    tint = WarmIvory
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showVoicePicker,
                            onDismissRequest = { showVoicePicker = false },
                            containerColor = ElevatedAubergine
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Auto Best (Hindi / Bhojpuri Female)",
                                        color = RoyalGold
                                    )
                                },
                                onClick = {
                                    onUpdateSettings { it.copy(preferredVoiceName = null) }
                                    showVoicePicker = false
                                }
                            )
                            voiceState.availableVoices.forEach { voice ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = voice.displayLabel,
                                            color = if (voice.isHindiOrIndian) WarmIvory else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    onClick = {
                                        onUpdateSettings { it.copy(preferredVoiceName = voice.name) }
                                        showVoicePicker = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "fx_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun EffectSliderRow(
    label: String,
    valueDisplay: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: androidx.compose.ui.graphics.Color,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = WarmIvory
            )
            Text(
                text = valueDisplay,
                style = MaterialTheme.typography.labelLarge,
                color = accent
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = PlumBorder
            )
        )
    }
}

@Composable
private fun ToggleOptionRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = WarmIvory
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = WarmIvory,
                checkedTrackColor = CrimsonPrimary,
                uncheckedTrackColor = DeepRoyalPurple
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
