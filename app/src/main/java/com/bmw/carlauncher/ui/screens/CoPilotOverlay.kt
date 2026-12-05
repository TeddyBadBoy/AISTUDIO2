package com.bmw.carlauncher.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bmw.carlauncher.model.CockpitUiState
import com.bmw.carlauncher.model.SpeedUnit
import com.bmw.carlauncher.theme.AnthraciteGlassCard
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.bmw.carlauncher.theme.TABULAR_NUMS
import com.bmw.carlauncher.theme.oemRecessedWell
import com.bmw.carlauncher.viewmodel.CoPilotMessage
import com.bmw.carlauncher.viewmodel.CoPilotRequestState
import com.bmw.carlauncher.viewmodel.CoPilotUiState
import com.example.R
import java.util.Locale

private data class QuickDrivingPrompt(
    val id: String,
    val titleRes: Int,
    val promptRes: Int,
    val icon: ImageVector,
    val accentBlue: Boolean = false
)

private val AUTOMOTIVE_QUICK_PROMPTS = listOf(
    QuickDrivingPrompt(
        id = "briefing",
        titleRes = R.string.copilot_quick_briefing_title,
        promptRes = R.string.copilot_quick_briefing_prompt,
        icon = Icons.Rounded.Route,
        accentBlue = true
    ),
    QuickDrivingPrompt(
        id = "bmw_diag",
        titleRes = R.string.copilot_quick_bmw_title,
        promptRes = R.string.copilot_quick_bmw_prompt,
        icon = Icons.Rounded.Build,
        accentBlue = false
    ),
    QuickDrivingPrompt(
        id = "rest_stop",
        titleRes = R.string.copilot_quick_rest_title,
        promptRes = R.string.copilot_quick_rest_prompt,
        icon = Icons.Rounded.LocalCafe,
        accentBlue = false
    ),
    QuickDrivingPrompt(
        id = "eco_night",
        titleRes = R.string.copilot_quick_eco_title,
        promptRes = R.string.copilot_quick_eco_prompt,
        icon = Icons.Rounded.DirectionsCar,
        accentBlue = true
    )
)

/**
 * BMW OEM Night Amber AI Co-Pilot Overlay powered by Firebase AI Logic (Gemini).
 * Designed for 1-second automotive glanceability and 64dp+ touch targets across both
 * full landscape (1340x800 Galaxy Tab A11) and 50/50 split-screen alongside Maps/Waze.
 */
@Composable
fun CoPilotOverlay(
    cockpitState: CockpitUiState,
    coPilotState: CoPilotUiState,
    onSendPrompt: (String) -> Unit,
    onRetry: () -> Unit,
    onClearConversation: () -> Unit,
    onToggleAutoSpeak: () -> Unit,
    onSpeakMessage: (String) -> Unit,
    onVoiceUnavailable: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    val colors = LocalCockpitColors.current
    var inputText by rememberSaveable { mutableStateOf("") }
    val voicePromptText = stringResource(R.string.copilot_voice_prompt)
    val voiceUnavailableText = stringResource(R.string.copilot_voice_unavailable)

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty()) {
                inputText = ""
                onSendPrompt(spoken)
            }
        }
    }

    val launchVoiceInput: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale("pl", "PL").toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, voicePromptText)
        }
        runCatching { voiceLauncher.launch(intent) }
            .onFailure { onVoiceUnavailable(voiceUnavailableText) }
    }

    val isBusy = coPilotState.requestState is CoPilotRequestState.Loading ||
        coPilotState.requestState is CoPilotRequestState.Streaming

    val submitInput: () -> Unit = {
        val trimmed = inputText.trim()
        if (trimmed.isNotEmpty() && !isBusy) {
            inputText = ""
            onSendPrompt(trimmed)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("copilot_overlay"),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.brushedSheen,
                            Color.Transparent,
                            colors.innerShadow.copy(alpha = 0.30f)
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top OEM Header Strip
            CoPilotHeader(
                autoSpeakEnabled = coPilotState.autoSpeakEnabled,
                hasMessages = coPilotState.messages.isNotEmpty(),
                onToggleAutoSpeak = onToggleAutoSpeak,
                onClearConversation = onClearConversation,
                onClose = onClose
            )

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val wideLayout = maxWidth >= 700.dp

                if (wideLayout) {
                    // Full Landscape Automotive Two-Pane Console
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.36f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LiveTelemetryContextCard(cockpitState = cockpitState)

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AUTOMOTIVE_QUICK_PROMPTS.forEach { preset ->
                                    val promptText = stringResource(preset.promptRes)
                                    QuickPromptTile(
                                        title = stringResource(preset.titleRes),
                                        icon = preset.icon,
                                        accentBlue = preset.accentBlue,
                                        enabled = !isBusy,
                                        onClick = { onSendPrompt(promptText) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .testTag("copilot_quick_${preset.id}")
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(0.64f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CoPilotConversationPane(
                                coPilotState = coPilotState,
                                onRetry = onRetry,
                                onSpeakMessage = onSpeakMessage,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                            CoPilotInputBar(
                                inputText = inputText,
                                isBusy = isBusy,
                                onInputChanged = { inputText = it },
                                onVoiceClick = launchVoiceInput,
                                onSendClick = submitInput
                            )
                        }
                    }
                } else {
                    // Compact 50/50 Split-Screen Layout
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiveTelemetryContextCard(cockpitState = cockpitState)

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(AUTOMOTIVE_QUICK_PROMPTS, key = { it.id }) { preset ->
                                val promptText = stringResource(preset.promptRes)
                                CompactQuickPromptChip(
                                    title = stringResource(preset.titleRes),
                                    icon = preset.icon,
                                    accentBlue = preset.accentBlue,
                                    enabled = !isBusy,
                                    onClick = { onSendPrompt(promptText) },
                                    modifier = Modifier.testTag("copilot_quick_${preset.id}")
                                )
                            }
                        }

                        CoPilotConversationPane(
                            coPilotState = coPilotState,
                            onRetry = onRetry,
                            onSpeakMessage = onSpeakMessage,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )

                        CoPilotInputBar(
                            inputText = inputText,
                            isBusy = isBusy,
                            onInputChanged = { inputText = it },
                            onVoiceClick = launchVoiceInput,
                            onSendClick = submitInput
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CoPilotHeader(
    autoSpeakEnabled: Boolean,
    hasMessages: Boolean,
    onToggleAutoSpeak: () -> Unit,
    onClearConversation: () -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalCockpitColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                colors.amberPrimary.copy(alpha = 0.28f),
                                colors.backgroundRecessed
                            )
                        )
                    )
                    .border(1.dp, colors.amberPrimary.copy(alpha = 0.65f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = colors.amberGlow,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.copilot_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.tungstenText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.copilot_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Auto-TTS Voice Readout Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .oemRecessedWell(
                        cornerRadius = 12.dp,
                        borderColor = if (autoSpeakEnabled) colors.amberPrimary.copy(alpha = 0.65f) else colors.borderSubtle
                    )
                    .clickable { onToggleAutoSpeak() }
                    .padding(horizontal = 12.dp)
                    .testTag("copilot_auto_tts_toggle")
            ) {
                Icon(
                    imageVector = if (autoSpeakEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = stringResource(R.string.cd_copilot_speak),
                    tint = if (autoSpeakEnabled) colors.amberGlow else colors.secondaryText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(if (autoSpeakEnabled) R.string.copilot_auto_tts_on else R.string.copilot_auto_tts_off),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (autoSpeakEnabled) colors.tungstenText else colors.secondaryText
                )
            }

            if (hasMessages) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .oemRecessedWell(cornerRadius = 12.dp)
                        .clickable { onClearConversation() }
                        .testTag("copilot_clear_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_copilot_clear),
                        tint = colors.secondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.borderSubtle, CircleShape)
                    .clickable { onClose() }
                    .testTag("copilot_close_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close_overlay),
                    tint = colors.amberGlow,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun LiveTelemetryContextCard(
    cockpitState: CockpitUiState
) {
    val colors = LocalCockpitColors.current
    val unitSpeed = if (cockpitState.settings.speedUnit == SpeedUnit.KMH) "km/h" else "mph"
    val unitDist = if (cockpitState.settings.speedUnit == SpeedUnit.KMH) "km" else "mi"
    val speedStr = "${cockpitState.gps.displaySpeed(cockpitState.settings.speedUnit)} $unitSpeed"
    val tripStr = String.format(
        Locale.US,
        "%.1f %s",
        cockpitState.gps.displayTripDistance(cockpitState.settings.speedUnit),
        unitDist
    )
    val tempStr = cockpitState.weather.temperatureC?.let {
        String.format(Locale.US, "%.0f°C", it)
    } ?: "--°C"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .oemRecessedWell(
                cornerRadius = 12.dp,
                borderColor = colors.iceBlueGlow.copy(alpha = 0.35f)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("copilot_telemetry_strip"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(colors.iceBlueGlow)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.copilot_telemetry_badge),
                style = MaterialTheme.typography.labelSmall,
                color = colors.iceBlueGlow
            )
        }
        Text(
            text = "$speedStr  •  $tripStr  •  $tempStr",
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TABULAR_NUMS),
            color = colors.tungstenText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickPromptTile(
    title: String,
    icon: ImageVector,
    accentBlue: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val accent = if (accentBlue) colors.iceBlueGlow else colors.amberPrimary

    Row(
        modifier = modifier
            .height(66.dp)
            .oemRecessedWell(
                cornerRadius = 12.dp,
                borderColor = accent.copy(alpha = if (enabled) 0.38f else 0.14f)
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (accentBlue) colors.iceBlueGlow else colors.amberGlow,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (enabled) colors.tungstenText else colors.secondaryText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CompactQuickPromptChip(
    title: String,
    icon: ImageVector,
    accentBlue: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val accent = if (accentBlue) colors.iceBlueGlow else colors.amberPrimary
    Row(
        modifier = modifier
            .height(52.dp)
            .oemRecessedWell(
                cornerRadius = 12.dp,
                borderColor = accent.copy(alpha = if (enabled) 0.42f else 0.15f)
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (accentBlue) colors.iceBlueGlow else colors.amberGlow,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) colors.tungstenText else colors.secondaryText,
            maxLines = 1
        )
    }
}

@Composable
private fun CoPilotConversationPane(
    coPilotState: CoPilotUiState,
    onRetry: () -> Unit,
    onSpeakMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val listState = rememberLazyListState()

    val itemCount = coPilotState.messages.size + when (coPilotState.requestState) {
        is CoPilotRequestState.Loading,
        is CoPilotRequestState.Streaming,
        is CoPilotRequestState.Error -> 1
        else -> 0
    }

    LaunchedEffect(itemCount, (coPilotState.requestState as? CoPilotRequestState.Streaming)?.text?.length) {
        if (itemCount > 0) {
            listState.animateScrollToItem(itemCount - 1)
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.backgroundRecessed)
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
            .testTag("copilot_conversation_pane")
    ) {
        if (coPilotState.messages.isEmpty() && coPilotState.requestState is CoPilotRequestState.Idle) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colors.amberPrimary.copy(alpha = 0.16f))
                        .border(1.dp, colors.amberPrimary.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = colors.amberGlow,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.copilot_empty_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.tungstenText
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.copilot_empty_desc),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.secondaryText,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(coPilotState.messages, key = { it.id }) { msg ->
                    CoPilotMessageCard(
                        message = msg,
                        onSpeakMessage = onSpeakMessage
                    )
                }

                when (val req = coPilotState.requestState) {
                    is CoPilotRequestState.Loading -> {
                        item(key = "copilot_loading") {
                            CoPilotLoadingBubble()
                        }
                    }

                    is CoPilotRequestState.Streaming -> {
                        item(key = "copilot_streaming") {
                            CoPilotStreamingBubble(text = req.text)
                        }
                    }

                    is CoPilotRequestState.Error -> {
                        item(key = "copilot_error") {
                            CoPilotErrorCard(
                                errorMessage = req.message,
                                onRetry = onRetry
                            )
                        }
                    }

                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun CoPilotMessageCard(
    message: CoPilotMessage,
    onSpeakMessage: (String) -> Unit
) {
    val colors = LocalCockpitColors.current
    val isUser = message.isUser
    val accent = if (isUser) colors.amberPrimary else colors.iceBlueGlow

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isUser) colors.surfaceElevated else colors.surfacePanel)
            .border(
                1.dp,
                if (isUser) colors.amberPrimary.copy(alpha = 0.35f) else colors.borderSubtle,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(if (isUser) "copilot_user_msg_${message.id}" else "copilot_ai_msg_${message.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(if (isUser) R.string.copilot_user_label else R.string.copilot_ai_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = message.timestamp,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TABULAR_NUMS),
                    color = colors.secondaryText
                )
            }

            if (!isUser) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.backgroundRecessed)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
                        .clickable { onSpeakMessage(message.text) }
                        .testTag("copilot_speak_msg_${message.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cd_copilot_speak),
                        tint = colors.amberGlow,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = message.text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                lineHeight = 23.sp
            ),
            color = colors.tungstenText
        )
    }
}

@Composable
private fun CoPilotLoadingBubble() {
    val colors = LocalCockpitColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfacePanel)
            .border(1.dp, colors.amberPrimary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("copilot_loading_indicator"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            color = colors.amberPrimary,
            trackColor = colors.gaugeTrack,
            strokeWidth = 2.5.dp
        )
        Text(
            text = stringResource(R.string.copilot_thinking),
            style = MaterialTheme.typography.titleMedium,
            color = colors.amberGlow
        )
    }
}

@Composable
private fun CoPilotStreamingBubble(text: String) {
    val colors = LocalCockpitColors.current
    val pulseTransition = rememberInfiniteTransition(label = "streaming_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfacePanel)
            .border(1.dp, colors.amberPrimary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("copilot_streaming_bubble")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(pulseAlpha)
                    .clip(CircleShape)
                    .background(colors.amberGlow)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.copilot_streaming),
                style = MaterialTheme.typography.labelSmall,
                color = colors.amberGlow
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                lineHeight = 23.sp
            ),
            color = colors.tungstenText
        )
    }
}

@Composable
private fun CoPilotErrorCard(
    errorMessage: String,
    onRetry: () -> Unit
) {
    val colors = LocalCockpitColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.redline.copy(alpha = 0.14f))
            .border(1.dp, colors.redline.copy(alpha = 0.70f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("copilot_error_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = colors.redline,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.tungstenText,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceElevated)
                .border(1.dp, colors.redline.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                .clickable { onRetry() }
                .padding(horizontal = 12.dp)
                .testTag("copilot_retry_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                tint = colors.tungstenText,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.copilot_retry),
                style = MaterialTheme.typography.labelLarge,
                color = colors.tungstenText
            )
        }
    }
}

@Composable
private fun CoPilotInputBar(
    inputText: String,
    isBusy: Boolean,
    onInputChanged: (String) -> Unit,
    onVoiceClick: () -> Unit,
    onSendClick: () -> Unit
) {
    val colors = LocalCockpitColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 64dp Automotive Voice Dictation Button
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(64.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.iceBluePrimary.copy(alpha = 0.28f),
                            colors.backgroundRecessed
                        )
                    )
                )
                .border(1.dp, colors.iceBlueGlow.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                .clickable(enabled = !isBusy) { onVoiceClick() }
                .testTag("copilot_voice_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = stringResource(R.string.cd_copilot_voice),
                tint = colors.iceBlueGlow,
                modifier = Modifier.size(28.dp)
            )
        }

        OutlinedTextField(
            value = inputText,
            onValueChange = onInputChanged,
            enabled = !isBusy,
            placeholder = {
                Text(
                    text = stringResource(R.string.copilot_input_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSendClick() }),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.backgroundRecessed,
                unfocusedContainerColor = colors.backgroundRecessed,
                disabledContainerColor = colors.backgroundRecessed.copy(alpha = 0.6f),
                focusedBorderColor = colors.amberPrimary,
                unfocusedBorderColor = colors.borderSubtle,
                focusedTextColor = colors.tungstenText,
                unfocusedTextColor = colors.tungstenText,
                cursorColor = colors.amberGlow
            ),
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .testTag("copilot_text_input")
        )

        val canSend = inputText.isNotBlank() && !isBusy
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(64.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (canSend) {
                        Brush.verticalGradient(listOf(colors.amberGlow, colors.amberPrimary))
                    } else {
                        Brush.verticalGradient(listOf(colors.surfaceElevated, colors.backgroundRecessed))
                    }
                )
                .border(
                    1.dp,
                    if (canSend) colors.amberGlow else colors.borderSubtle,
                    RoundedCornerShape(14.dp)
                )
                .clickable(enabled = canSend) { onSendClick() }
                .testTag("copilot_send_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = stringResource(R.string.cd_copilot_send),
                tint = if (canSend) Color(0xFF08090B) else colors.secondaryText,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

/**
 * Compact BMW OEM Anthracite Glass quick-access tile for the IVI Grid / Split-Screen Dashboard.
 */
@Composable
fun CoPilotGridTile(
    lastResponsePreview: String?,
    onOpenCoPilot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current

    AnthraciteGlassCard(
        modifier = modifier
            .clickable { onOpenCoPilot() }
            .testTag("copilot_grid_tile"),
        cornerRadius = 14.dp,
        accentGlowColor = colors.amberPrimary,
        accentGlowAlpha = 0.14f,
        borderColor = colors.amberPrimary.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    colors.amberPrimary.copy(alpha = 0.25f),
                                    colors.backgroundRecessed
                                )
                            )
                        )
                        .border(1.dp, colors.amberPrimary.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = stringResource(R.string.cd_copilot_open),
                        tint = colors.amberGlow,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.copilot_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.tungstenText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = lastResponsePreview ?: stringResource(R.string.copilot_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .height(48.dp)
                    .oemRecessedWell(
                        cornerRadius = 12.dp,
                        borderColor = colors.amberPrimary.copy(alpha = 0.55f)
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.copilot_tile_cta),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.amberGlow
                )
            }
        }
    }
}
