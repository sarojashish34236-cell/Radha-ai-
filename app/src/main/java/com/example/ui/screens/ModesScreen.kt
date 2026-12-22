package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LanguageMode
import com.example.data.model.RadhaMode
import com.example.data.model.SignatureDialogue
import com.example.ui.components.GlassPlumCard
import com.example.ui.components.ModePillBadge
import com.example.ui.components.modeAccentColor
import com.example.ui.components.modeIcon
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ElevatedAubergine
import com.example.ui.theme.PlumBorder
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.SoftError
import com.example.ui.theme.WarmIvory
import com.example.viewmodel.RadhaControlState

@Composable
fun ModesScreen(
    controlState: RadhaControlState,
    onSelectMode: (RadhaMode) -> Unit,
    onSelectLanguage: (LanguageMode) -> Unit,
    onPlayDialogue: (SignatureDialogue) -> Unit,
    onSendDialogueToChat: (SignatureDialogue) -> Unit,
    onGenerateFreshDialogue: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "modes_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Personality Arena",
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmIvory
                )
                Text(
                    text = "Switch Radha's attitude, accent, and dramatic energy.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Language selector row
        item(key = "language_selector") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "VOICE LANGUAGE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LanguageMode.entries, key = { it.id }) { lang ->
                        val selected = controlState.activeLanguage == lang
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) CrimsonPrimary.copy(alpha = 0.24f) else ElevatedAubergine.copy(alpha = 0.8f),
                            border = BorderStroke(
                                width = if (selected) 1.4.dp else 1.dp,
                                color = if (selected) CrimsonGlow else PlumBorder
                            ),
                            modifier = Modifier
                                .testTag("language_option_${lang.id}")
                                .clickable { onSelectLanguage(lang) }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = lang.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) WarmIvory else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = lang.nativeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) CrimsonGlow else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Personality Mode Cards
        items(RadhaMode.entries, key = { it.id }) { mode ->
            val selected = controlState.activeMode == mode
            val accent = modeAccentColor(mode)

            GlassPlumCard(
                accentBorder = if (selected) accent else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mode_card_${mode.id}")
                    .clickable { onSelectMode(mode) }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = if (selected) {
                                Brush.horizontalGradient(
                                    colors = listOf(accent.copy(alpha = 0.20f), Color.Transparent)
                                )
                            } else {
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = modeIcon(mode),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = mode.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmIvory
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Active",
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = mode.bhojpuriTagline,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = accent
                            )
                            Text(
                                text = mode.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Signature Dialogues Theater Header + AI Generator
        item(key = "signature_header") {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.sample_dialogue_header),
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmIvory
                    )
                    Text(
                        text = "Tap play to hear dramatic delivery",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onGenerateFreshDialogue,
                    enabled = !controlState.freshDialogueLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalAmethyst,
                        contentColor = WarmIvory
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("generate_dialogue_button")
                ) {
                    if (controlState.freshDialogueLoading) {
                        CircularProgressIndicator(
                            color = WarmIvory,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "New Line",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (!controlState.freshDialogueError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = controlState.freshDialogueError,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftError
                )
            }
        }

        // Dialogue Cards
        items(controlState.dynamicDialogues, key = { it.id }) { dialogue ->
            val accent = modeAccentColor(dialogue.mode)
            GlassPlumCard(
                accentBorder = accent.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ModePillBadge(mode = dialogue.mode)
                        Text(
                            text = dialogue.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmIvory,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onPlayDialogue(dialogue) },
                            modifier = Modifier.testTag("play_signature_${dialogue.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = stringResource(id = R.string.cd_replay_dialogue),
                                tint = accent
                            )
                        }
                        IconButton(
                            onClick = { onSendDialogueToChat(dialogue) },
                            modifier = Modifier.testTag("send_signature_${dialogue.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Send,
                                contentDescription = "Send dialogue to chat",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = "“${dialogue.text}”",
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmIvory,
                        modifier = Modifier.padding(end = 10.dp, top = 4.dp, bottom = 6.dp)
                    )
                }
            }
        }

        item(key = "modes_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
