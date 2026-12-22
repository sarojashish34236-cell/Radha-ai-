package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.db.CustomCommandEntity
import com.example.data.model.CommandActionType
import com.example.data.model.RadhaMode
import com.example.ui.components.EmptyStageState
import com.example.ui.components.GlassPlumCard
import com.example.ui.components.ModePillBadge
import com.example.ui.components.modeAccentColor
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DeepRoyalPurple
import com.example.ui.theme.ElevatedAubergine
import com.example.ui.theme.PlumBorder
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SoftError
import com.example.ui.theme.WarmIvory

@Composable
fun CommandsScreen(
    commands: List<CustomCommandEntity>,
    onSaveCommand: (
        existingId: Long,
        triggerPhrase: String,
        responseTemplate: String,
        mode: RadhaMode,
        actionType: CommandActionType
    ) -> Unit,
    onToggleEnabled: (CustomCommandEntity) -> Unit,
    onDeleteCommand: (CustomCommandEntity) -> Unit,
    onTestCommand: (CustomCommandEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingCommand by remember { mutableStateOf<CustomCommandEntity?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "commands_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Voice Commands",
                        style = MaterialTheme.typography.headlineMedium,
                        color = WarmIvory
                    )
                    Text(
                        text = "Say a trigger phrase to fire instant dialogues or switch modes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        editingCommand = null
                        showEditorDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = WarmIvory
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("add_command_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(id = R.string.cd_add_command),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add")
                }
            }
        }

        if (commands.isEmpty()) {
            item(key = "commands_empty") {
                EmptyStageState(
                    icon = Icons.Filled.RecordVoiceOver,
                    title = stringResource(id = R.string.empty_commands_title),
                    subtitle = stringResource(id = R.string.empty_commands_body)
                )
            }
        } else {
            items(commands, key = { it.id }) { cmd ->
                val mode = RadhaMode.fromId(cmd.modeId)
                val action = CommandActionType.fromId(cmd.actionType)
                val accent = modeAccentColor(mode)

                GlassPlumCard(
                    accentBorder = if (cmd.isEnabled) accent.copy(alpha = 0.55f) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "“${cmd.triggerPhrase}”",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (cmd.isEnabled) WarmIvory else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ModePillBadge(mode = mode)
                                    Text(
                                        text = action.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalGold
                                    )
                                    if (cmd.useCount > 0) {
                                        Text(
                                            text = "Used ${cmd.useCount}×",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Switch(
                                checked = cmd.isEnabled,
                                onCheckedChange = { onToggleEnabled(cmd) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = WarmIvory,
                                    checkedTrackColor = CrimsonPrimary,
                                    uncheckedTrackColor = ElevatedAubergine
                                ),
                                modifier = Modifier.testTag("toggle_command_${cmd.id}")
                            )
                        }

                        Text(
                            text = cmd.responseTemplate,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onTestCommand(cmd) },
                                modifier = Modifier.testTag("test_command_${cmd.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Test command",
                                    tint = accent
                                )
                            }
                            IconButton(
                                onClick = {
                                    editingCommand = cmd
                                    showEditorDialog = true
                                },
                                modifier = Modifier.testTag("edit_command_${cmd.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit command",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteCommand(cmd) },
                                modifier = Modifier.testTag("delete_command_${cmd.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = stringResource(id = R.string.cd_delete_command),
                                    tint = SoftError,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "commands_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showEditorDialog) {
        CommandEditorDialog(
            existing = editingCommand,
            onDismiss = { showEditorDialog = false },
            onSave = { trigger, response, mode, action ->
                onSaveCommand(
                    editingCommand?.id ?: 0L,
                    trigger,
                    response,
                    mode,
                    action
                )
                showEditorDialog = false
            }
        )
    }
}

@Composable
private fun CommandEditorDialog(
    existing: CustomCommandEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, RadhaMode, CommandActionType) -> Unit
) {
    var trigger by remember(existing) { mutableStateOf(existing?.triggerPhrase.orEmpty()) }
    var response by remember(existing) { mutableStateOf(existing?.responseTemplate.orEmpty()) }
    var selectedMode by remember(existing) {
        mutableStateOf(RadhaMode.fromId(existing?.modeId))
    }
    var selectedAction by remember(existing) {
        mutableStateOf(CommandActionType.fromId(existing?.actionType))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepRoyalPurple,
        title = {
            Text(
                text = if (existing == null) "New Voice Command" else "Edit Voice Command",
                style = MaterialTheme.typography.headlineMedium,
                color = WarmIvory
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = trigger,
                    onValueChange = { trigger = it },
                    label = { Text("Trigger phrase") },
                    placeholder = { Text("e.g. entry maro, roast me") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonGlow,
                        unfocusedBorderColor = PlumBorder,
                        focusedLabelColor = CrimsonGlow,
                        cursorColor = CrimsonGlow,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("command_trigger_input")
                )

                Text(
                    text = "Action Type",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CommandActionType.entries, key = { it.id }) { action ->
                        val selected = selectedAction == action
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) CrimsonPrimary.copy(alpha = 0.25f) else ElevatedAubergine,
                            border = BorderStroke(
                                1.dp,
                                if (selected) CrimsonGlow else PlumBorder
                            ),
                            modifier = Modifier.clickable { selectedAction = action }
                        ) {
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) WarmIvory else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Target Persona Mode",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(RadhaMode.entries, key = { it.id }) { mode ->
                        val selected = selectedMode == mode
                        val accent = modeAccentColor(mode)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) accent.copy(alpha = 0.25f) else ElevatedAubergine,
                            border = BorderStroke(
                                1.dp,
                                if (selected) accent else PlumBorder
                            ),
                            modifier = Modifier.clickable { selectedMode = mode }
                        ) {
                            Text(
                                text = mode.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) WarmIvory else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = response,
                    onValueChange = { response = it },
                    label = {
                        Text(
                            if (selectedAction == CommandActionType.ASK_AI) {
                                "Prompt to send to Radha AI"
                            } else {
                                "Radha dialogue line"
                            }
                        )
                    },
                    placeholder = { Text("का हो मालिक...") },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalAmethyst,
                        unfocusedBorderColor = PlumBorder,
                        focusedLabelColor = RoyalAmethyst,
                        cursorColor = CrimsonGlow,
                        focusedTextColor = WarmIvory,
                        unfocusedTextColor = WarmIvory
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("command_response_input")
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.action_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(trigger, response, selectedMode, selectedAction) },
                enabled = trigger.isNotBlank() && response.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                modifier = Modifier.testTag("save_command_button")
            ) {
                Text(stringResource(id = R.string.action_save))
            }
        }
    )
}
