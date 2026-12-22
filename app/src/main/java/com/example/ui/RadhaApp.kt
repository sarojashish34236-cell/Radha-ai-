package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.model.BuiltInDialogues
import com.example.data.model.LanguageMode
import com.example.data.model.RadhaMode
import com.example.data.model.RadhaTab
import com.example.ui.components.CinematicBackdrop
import com.example.ui.components.modeAccentColor
import com.example.ui.screens.CommandsScreen
import com.example.ui.screens.EffectsScreen
import com.example.ui.screens.ModesScreen
import com.example.ui.screens.VoiceChatScreen
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DeepRoyalPurple
import com.example.ui.theme.ElevatedAubergine
import com.example.ui.theme.ObsidianPlum
import com.example.ui.theme.PlumBorder
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.WarmIvory
import com.example.viewmodel.RadhaViewModel

@Composable
fun RadhaApp(
    viewModel: RadhaViewModel = viewModel()
) {
    val controlState by viewModel.controlState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val commands by viewModel.commands.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(RadhaTab.VOICE) }
    var showClearDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(controlState.statusBanner) {
        val msg = controlState.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    // Sub-screen back handler returns to Voice tab first
    BackHandler(enabled = currentTab != RadhaTab.VOICE) {
        currentTab = RadhaTab.VOICE
    }

    val accent = modeAccentColor(controlState.activeMode)

    CinematicBackdrop(activeMode = controlState.activeMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = if (useRail) 16.dp else 0.dp)
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = ObsidianPlum.copy(alpha = 0.94f)
                        ) {
                            RadhaTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = WarmIvory,
                                        selectedTextColor = accent,
                                        indicatorColor = CrimsonContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = ObsidianPlum.copy(alpha = 0.92f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            RadhaTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = WarmIvory,
                                        selectedTextColor = accent,
                                        indicatorColor = CrimsonContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${tab.route}")
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        // Branded Top Bar
                        RadhaTopBar(
                            activeMode = controlState.activeMode,
                            showClearAction = currentTab == RadhaTab.VOICE,
                            onClearClick = { showClearDialog = true }
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            when (currentTab) {
                                RadhaTab.VOICE -> VoiceChatScreen(
                                    controlState = controlState,
                                    voiceState = voiceState,
                                    messages = messages,
                                    onSendMessage = { text -> viewModel.sendUserInput(text) },
                                    onStartListening = { viewModel.startVoiceListening() },
                                    onStopListening = { viewModel.stopVoiceListening() },
                                    onStopSpeaking = { viewModel.voiceEngine.stopSpeaking() },
                                    onSpeakMessage = { text, langId ->
                                        viewModel.speakMessage(text, langId)
                                    },
                                    onToggleFavorite = { viewModel.toggleMessageFavorite(it) },
                                    onQuickDialogue = { dialogue ->
                                        viewModel.playDialogue(dialogue, saveToChat = true)
                                    },
                                    onCycleMode = {
                                        val entries = RadhaMode.entries
                                        val nextIndex = (entries.indexOf(controlState.activeMode) + 1) % entries.size
                                        viewModel.selectMode(entries[nextIndex], announce = false)
                                    },
                                    onCycleLanguage = {
                                        val entries = LanguageMode.entries
                                        val nextIndex = (entries.indexOf(controlState.activeLanguage) + 1) % entries.size
                                        viewModel.selectLanguage(entries[nextIndex])
                                    },
                                    onDismissAiError = { viewModel.clearAiError() },
                                    onDismissVoiceError = { viewModel.voiceEngine.clearError() }
                                )

                                RadhaTab.MODES -> ModesScreen(
                                    controlState = controlState,
                                    onSelectMode = { viewModel.selectMode(it, announce = true) },
                                    onSelectLanguage = { viewModel.selectLanguage(it) },
                                    onPlayDialogue = { viewModel.playDialogue(it, saveToChat = false) },
                                    onSendDialogueToChat = {
                                        viewModel.playDialogue(it, saveToChat = true)
                                        currentTab = RadhaTab.VOICE
                                    },
                                    onGenerateFreshDialogue = { viewModel.generateFreshDialogue() }
                                )

                                RadhaTab.COMMANDS -> CommandsScreen(
                                    commands = commands,
                                    onSaveCommand = { id, trigger, response, mode, action ->
                                        viewModel.saveCustomCommand(id, trigger, response, mode, action)
                                    },
                                    onToggleEnabled = { viewModel.toggleCommandEnabled(it) },
                                    onDeleteCommand = { viewModel.deleteCommand(it) },
                                    onTestCommand = { viewModel.testCommand(it) }
                                )

                                RadhaTab.EFFECTS -> EffectsScreen(
                                    controlState = controlState,
                                    voiceState = voiceState,
                                    onApplyPreset = { viewModel.applyVoicePreset(it) },
                                    onUpdateSettings = { viewModel.updateVoiceSettings(it) },
                                    onTestVoice = {
                                        val sample = BuiltInDialogues.firstOrNull {
                                            it.mode == controlState.activeMode
                                        } ?: BuiltInDialogues[2]
                                        viewModel.playDialogue(sample, saveToChat = false)
                                    },
                                    onStopVoice = { viewModel.voiceEngine.stopSpeaking() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = DeepRoyalPurple,
            title = {
                Text(
                    text = stringResource(id = R.string.clear_chat_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = WarmIvory
                )
            },
            text = {
                Text(
                    text = stringResource(id = R.string.clear_chat_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(
                        text = stringResource(id = R.string.action_cancel),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllHistory()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    modifier = Modifier.testTag("confirm_clear_chat_button")
                ) {
                    Text(stringResource(id = R.string.action_clear))
                }
            }
        )
    }
}

@Composable
private fun RadhaTopBar(
    activeMode: RadhaMode,
    showClearAction: Boolean,
    onClearClick: () -> Unit
) {
    val accent = modeAccentColor(activeMode)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(id = R.string.brand_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    brush = Brush.linearGradient(
                        colors = listOf(WarmIvory, CrimsonGlow, RoyalGold)
                    )
                )
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = ElevatedAubergine.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, PlumBorder.copy(alpha = 0.6f))
            ) {
                Text(
                    text = stringResource(id = R.string.brand_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        if (showClearAction) {
            IconButton(
                onClick = onClearClick,
                modifier = Modifier.testTag("clear_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteSweep,
                    contentDescription = stringResource(id = R.string.cd_clear_chat),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

private fun tabIcon(tab: RadhaTab, selected: Boolean): ImageVector = when (tab) {
    RadhaTab.VOICE -> if (selected) Icons.Filled.Mic else Icons.Outlined.Mic
    RadhaTab.MODES -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    RadhaTab.COMMANDS -> if (selected) Icons.Filled.RecordVoiceOver else Icons.Outlined.RecordVoiceOver
    RadhaTab.EFFECTS -> if (selected) Icons.Filled.GraphicEq else Icons.Outlined.GraphicEq
}
