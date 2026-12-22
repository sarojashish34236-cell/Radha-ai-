package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.db.ChatMessageEntity
import com.example.data.model.AiGenerationState
import com.example.data.model.LanguageMode
import com.example.data.model.RadhaMode
import com.example.data.model.SignatureDialogue
import com.example.ui.components.CinematicWaveBars
import com.example.ui.components.ModePillBadge
import com.example.ui.components.RadhaVoiceOrb
import com.example.ui.components.modeAccentColor
import com.example.ui.theme.BloodWine
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DeepRoyalPurple
import com.example.ui.theme.ElevatedAubergine
import com.example.ui.theme.HighAubergine
import com.example.ui.theme.PlumBorder
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SoftError
import com.example.ui.theme.WarmIvory
import com.example.viewmodel.RadhaControlState
import com.example.voice.VoiceEngineState

@Composable
fun VoiceChatScreen(
    controlState: RadhaControlState,
    voiceState: VoiceEngineState,
    messages: List<ChatMessageEntity>,
    onSendMessage: (String) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onStopSpeaking: () -> Unit,
    onSpeakMessage: (String, String) -> Unit,
    onToggleFavorite: (ChatMessageEntity) -> Unit,
    onQuickDialogue: (SignatureDialogue) -> Unit,
    onCycleMode: () -> Unit,
    onCycleLanguage: () -> Unit,
    onDismissAiError: () -> Unit,
    onDismissVoiceError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var draftText by rememberSaveable { mutableStateOf("") }
    var showMicRationale by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showMicRationale = false
            onStartListening()
        } else {
            showMicRationale = true
        }
    }

    val listState = rememberLazyListState()
    val isThinking = controlState.aiState is AiGenerationState.Loading ||
        controlState.aiState is AiGenerationState.Streaming
    val accent = modeAccentColor(controlState.activeMode)

    LaunchedEffect(messages.size, controlState.aiState) {
        val totalItems = messages.size + if (controlState.aiState is AiGenerationState.Streaming || controlState.aiState is AiGenerationState.Loading) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Scrollable conversation + hero stage
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Orb Stage
            item(key = "hero_stage") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RadhaVoiceOrb(
                        activeMode = controlState.activeMode,
                        isListening = voiceState.isListening,
                        isSpeaking = voiceState.isSpeaking,
                        isThinking = isThinking,
                        rmsNormalized = voiceState.rmsNormalized,
                        size = 152.dp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val statusText = when {
                        voiceState.isListening -> stringResource(id = R.string.status_listening)
                        isThinking -> stringResource(id = R.string.status_thinking)
                        voiceState.isSpeaking -> stringResource(id = R.string.status_speaking)
                        else -> stringResource(id = R.string.status_ready)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CinematicWaveBars(
                            active = voiceState.isListening || voiceState.isSpeaking || isThinking,
                            accentColor = accent,
                            barCount = 8
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = WarmIvory
                        )
                        CinematicWaveBars(
                            active = voiceState.isListening || voiceState.isSpeaking || isThinking,
                            accentColor = accent,
                            barCount = 8
                        )
                    }

                    if (voiceState.isListening && voiceState.partialTranscript.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CrimsonContainer.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, CrimsonGlow.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "“${voiceState.partialTranscript}”",
                                style = MaterialTheme.typography.bodyLarge,
                                color = WarmIvory,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mode & Language quick switcher chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .testTag("quick_mode_chip")
                                .clickable(onClick = onCycleMode)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GraphicEq,
                                    contentDescription = stringResource(id = R.string.cd_mode_badge),
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = controlState.activeMode.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarmIvory
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = HighAubergine.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, PlumBorder),
                            modifier = Modifier
                                .testTag("quick_language_chip")
                                .clickable(onClick = onCycleLanguage)
                        ) {
                            Text(
                                text = controlState.activeLanguage.nativeLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }

                    if (voiceState.isSpeaking) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CrimsonPrimary.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, CrimsonGlow),
                            modifier = Modifier
                                .testTag("stop_voice_chip")
                                .clickable(onClick = onStopSpeaking)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Stop,
                                    contentDescription = stringResource(id = R.string.cd_stop_voice),
                                    tint = CrimsonGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Stop Voice",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrimsonGlow
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick signature dialogue strip
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(controlState.dynamicDialogues.take(4), key = { it.id }) { dialogue ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ElevatedAubergine.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, PlumBorder.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .testTag("quick_dialogue_${dialogue.id}")
                                    .clickable { onQuickDialogue(dialogue) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = modeAccentColor(dialogue.mode),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = dialogue.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmIvory,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Last triggered custom command indicator
            if (!controlState.lastTriggeredCommand.isNullOrBlank()) {
                item(key = "command_banner") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = controlState.lastTriggeredCommand,
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalGold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Chat Messages
            items(messages, key = { it.id }) { msg ->
                if (msg.role == "USER") {
                    UserMessageBubble(text = msg.text)
                } else {
                    RadhaMessageBubble(
                        message = msg,
                        onReplay = { onSpeakMessage(msg.text, msg.languageId) },
                        onToggleFavorite = { onToggleFavorite(msg) },
                        onCopy = {
                            copyToClipboard(context, msg.text)
                        }
                    )
                }
            }

            // Streaming / Loading bubble
            when (val ai = controlState.aiState) {
                is AiGenerationState.Loading -> {
                    item(key = "ai_loading") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ElevatedAubergine.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = accent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(id = R.string.status_thinking),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                is AiGenerationState.Streaming -> {
                    item(key = "ai_streaming") {
                        RadhaStreamingBubble(
                            text = ai.partialText,
                            mode = controlState.activeMode
                        )
                    }
                }

                else -> Unit
            }
        }

        // Transparent Error Banner (AI or Voice)
        AnimatedVisibility(
            visible = controlState.aiState is AiGenerationState.Error || !voiceState.lastError.isNullOrBlank(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            val errorText = (controlState.aiState as? AiGenerationState.Error)?.message
                ?: voiceState.lastError.orEmpty()
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BloodWine.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, SoftError.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = SoftError,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmIvory,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            onDismissAiError()
                            onDismissVoiceError()
                        },
                        modifier = Modifier.testTag("dismiss_error_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss error",
                            tint = WarmIvory,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Microphone permission rationale card
        AnimatedVisibility(visible = showMicRationale) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedAubergine,
                border = BorderStroke(1.dp, RoyalAmethyst),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MicOff,
                        contentDescription = null,
                        tint = CrimsonGlow
                    )
                    Text(
                        text = stringResource(id = R.string.mic_permission_rationale),
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmIvory,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        modifier = Modifier.testTag("grant_mic_permission_button")
                    ) {
                        Text(text = stringResource(id = R.string.action_grant_permission))
                    }
                }
            }
        }

        // Docked Voice & Text Composer
        Surface(
            color = DeepRoyalPurple.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, PlumBorder.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Mic Voice Button
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            brush = if (voiceState.isListening) {
                                Brush.linearGradient(listOf(CrimsonGlow, RoyalAmethyst))
                            } else {
                                Brush.linearGradient(listOf(CrimsonPrimary, BloodWine))
                            }
                        )
                        .testTag("mic_button")
                        .clickable {
                            if (voiceState.isListening) {
                                onStopListening()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    onStartListening()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (voiceState.isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = stringResource(id = R.string.cd_mic_button),
                        tint = WarmIvory,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Message Input Field
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.hint_ask_radha),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = WarmIvory),
                    singleLine = true,
                    shape = RoundedCornerShape(26.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = PlumBorder,
                        focusedContainerColor = ElevatedAubergine,
                        unfocusedContainerColor = ElevatedAubergine.copy(alpha = 0.7f),
                        cursorColor = CrimsonGlow
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (draftText.isNotBlank()) {
                                onSendMessage(draftText)
                                draftText = ""
                            }
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field")
                )

                // Send Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            color = if (draftText.isNotBlank() && !isThinking) {
                                CrimsonPrimary
                            } else {
                                HighAubergine
                            }
                        )
                        .testTag("send_message_button")
                        .clickable(enabled = draftText.isNotBlank() && !isThinking) {
                            onSendMessage(draftText)
                            draftText = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(id = R.string.cd_send_message),
                        tint = if (draftText.isNotBlank() && !isThinking) WarmIvory else PlumBorder,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UserMessageBubble(text: String) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            color = Color.Transparent,
            modifier = Modifier
                .widthIn(max = 290.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(CrimsonPrimary.copy(alpha = 0.85f), BloodWine.copy(alpha = 0.92f))
                    ),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
                )
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = WarmIvory,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun RadhaMessageBubble(
    message: ChatMessageEntity,
    onReplay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCopy: () -> Unit
) {
    val mode = RadhaMode.fromId(message.modeId)
    val accent = modeAccentColor(mode)

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 22.dp),
            color = ElevatedAubergine.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.48f)),
            modifier = Modifier.widthIn(max = 328.dp)
        ) {
            Column(modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ModePillBadge(mode = mode)
                    Text(
                        text = LanguageMode.fromId(message.languageId).label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = WarmIvory,
                    modifier = Modifier.padding(end = 10.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onReplay,
                        modifier = Modifier.testTag("replay_dialogue_button_${message.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolumeUp,
                            contentDescription = stringResource(id = R.string.cd_replay_dialogue),
                            tint = accent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("copy_dialogue_button_${message.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = stringResource(id = R.string.cd_copy_dialogue),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("favorite_dialogue_button_${message.id}")
                    ) {
                        Icon(
                            imageVector = if (message.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite dialogue",
                            tint = if (message.isFavorite) CrimsonGlow else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RadhaStreamingBubble(text: String, mode: RadhaMode) {
    val accent = modeAccentColor(mode)
    Surface(
        shape = RoundedCornerShape(topStart = 6.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 22.dp),
        color = ElevatedAubergine.copy(alpha = 0.90f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.72f)),
        modifier = Modifier.widthIn(max = 328.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            ModePillBadge(mode = mode)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = WarmIvory
            )
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Radha AI Dialogue", text))
    Toast.makeText(context, "Dialogue copied", Toast.LENGTH_SHORT).show()
}
