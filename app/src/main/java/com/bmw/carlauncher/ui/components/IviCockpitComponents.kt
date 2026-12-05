package com.bmw.carlauncher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Splitscreen
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bmw.carlauncher.model.DeviceTelemetry
import com.bmw.carlauncher.model.DriveMode
import com.bmw.carlauncher.model.InstalledApp
import com.bmw.carlauncher.theme.AnthraciteGlassCard
import com.bmw.carlauncher.theme.ChakraPetchFamily
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.bmw.carlauncher.theme.TABULAR_NUMS
import com.bmw.carlauncher.theme.oemRecessedWell
import com.example.R

/**
 * OEM Premium BMW Night Clock Card:
 * - Anthracite Glass (#14161B) with 1dp rgba(255,255,255,0.08) hairline
 * - High-contrast #F2F4F8 tabular-nums clock for 1-second glanceability
 * - Subtle dark OEM Mode & Night pills with #FF5500 indicator LED (zero neon frames)
 */
@Composable
fun GiantIviClockCard(
    timeText: String,
    dateText: String,
    driveMode: DriveMode,
    nightDimmerEnabled: Boolean,
    onCycleDriveMode: () -> Unit,
    onToggleNightDimmer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val modeLabel = when (driveMode) {
        DriveMode.COMFORT -> stringResource(R.string.mode_comfort)
        DriveMode.SPORT -> stringResource(R.string.mode_sport)
        DriveMode.NIGHT -> stringResource(R.string.mode_night)
    }

    AnthraciteGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ivi_giant_clock_card"),
        cornerRadius = 14.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = timeText,
                    style = TextStyle(
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 50.sp,
                        lineHeight = 52.sp,
                        letterSpacing = (-0.8).sp,
                        fontFeatureSettings = TABULAR_NUMS,
                        color = colors.tungstenText
                    ),
                    maxLines = 1,
                    modifier = Modifier.testTag("ivi_giant_clock_text")
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = dateText.ifBlank { stringResource(R.string.ivi_clock_label) },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Restrained OEM Drive Mode pill with #FF5500 / #E53935 active LED dot
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(42.dp)
                        .oemRecessedWell(
                            cornerRadius = 12.dp,
                            borderColor = colors.amberPrimary.copy(alpha = 0.45f)
                        )
                        .clickable { onCycleDriveMode() }
                        .padding(horizontal = 12.dp)
                        .testTag("clock_drive_mode_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (driveMode == DriveMode.SPORT) colors.redline else colors.amberPrimary)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = modeLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.tungstenText
                    )
                }

                // Restrained Night Dimmer toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(40.dp)
                        .oemRecessedWell(
                            cornerRadius = 12.dp,
                            borderColor = if (nightDimmerEnabled) colors.amberPrimary.copy(alpha = 0.55f) else colors.borderSubtle
                        )
                        .clickable { onToggleNightDimmer() }
                        .padding(horizontal = 12.dp)
                        .testTag("clock_night_dimmer_button")
                ) {
                    Icon(
                        imageVector = if (nightDimmerEnabled) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = stringResource(R.string.cd_night_dimmer),
                        tint = if (nightDimmerEnabled) colors.amberGlow else colors.secondaryText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.mode_night),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (nightDimmerEnabled) colors.tungstenText else colors.secondaryText
                    )
                }
            }
        }
    }
}

/**
 * BMW OEM Premium Navigation Shortcuts Panel (Waze, Yanosik, Google Maps):
 * - Exclusively uses complementary Ice Blue / BMW M (#1C69D4 / #3B82F6) navigation accents
 * - 68dp high automotive touch targets with clean 12dp OEM glass surfaces (no neon orange frames)
 */
@Composable
fun NavigationShortcutsPanel(
    wazeApp: InstalledApp?,
    yanosikApp: InstalledApp?,
    googleMapsApp: InstalledApp?,
    splitScreenEnabled: Boolean = true,
    onLaunchWaze: () -> Unit,
    onLaunchYanosik: () -> Unit,
    onLaunchGoogleMaps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current

    AnthraciteGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("navigation_shortcuts_panel"),
        cornerRadius = 14.dp,
        accentGlowColor = colors.iceBluePrimary,
        accentGlowAlpha = 0.10f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Navigation,
                        contentDescription = null,
                        tint = colors.iceBlueGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.nav_panel_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.tungstenText
                    )
                }
                if (splitScreenEnabled) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.iceBluePrimary.copy(alpha = 0.18f))
                            .border(1.dp, colors.iceBlueGlow.copy(alpha = 0.40f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .testTag("nav_split_badge")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Splitscreen,
                            contentDescription = null,
                            tint = colors.iceBlueGlow,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.badge_split_50_50),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.tungstenText
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IviNavShortcutButton(
                    title = stringResource(R.string.app_waze),
                    fallbackIcon = Icons.Rounded.Navigation,
                    installedApp = wazeApp,
                    onClick = onLaunchWaze,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_shortcut_waze")
                )
                IviNavShortcutButton(
                    title = stringResource(R.string.app_yanosik),
                    fallbackIcon = Icons.Rounded.Radar,
                    installedApp = yanosikApp,
                    onClick = onLaunchYanosik,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_shortcut_yanosik")
                )
                IviNavShortcutButton(
                    title = stringResource(R.string.app_google_maps),
                    fallbackIcon = Icons.Rounded.Map,
                    installedApp = googleMapsApp,
                    onClick = onLaunchGoogleMaps,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_shortcut_google_maps")
                )
            }
        }
    }
}

@Composable
private fun IviNavShortcutButton(
    title: String,
    fallbackIcon: ImageVector,
    installedApp: InstalledApp?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val isReady = installedApp != null

    Row(
        modifier = modifier
            .height(66.dp)
            .oemRecessedWell(
                cornerRadius = 12.dp,
                borderColor = if (isReady) colors.iceBlueGlow.copy(alpha = 0.28f) else colors.borderSubtle
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.background)
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (installedApp?.icon != null) {
                Image(
                    bitmap = installedApp.icon,
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Icon(
                    imageVector = fallbackIcon,
                    contentDescription = title,
                    tint = colors.iceBlueGlow,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.tungstenText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isReady) colors.iceBlueGlow else colors.secondaryText.copy(alpha = 0.5f))
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = stringResource(if (isReady) R.string.status_ready else R.string.status_not_installed),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isReady) colors.secondaryText else colors.secondaryText.copy(alpha = 0.65f),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * BMW OEM Premium Spotify Media Tile:
 * - Anthracite Glass with subtle 15% dark ambient color tint
 * - Zero glaring solid orange CTA pills; 64dp automotive transport buttons with #FF5500 play glow
 */
@Composable
fun SpotifyGridTile(
    spotifyApp: InstalledApp?,
    onOpenSpotify: () -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current

    AnthraciteGlassCard(
        modifier = modifier.testTag("spotify_grid_tile"),
        cornerRadius = 14.dp,
        accentGlowColor = Color(0xFF1DB954),
        accentGlowAlpha = 0.14f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenSpotify() }
                    .padding(vertical = 2.dp)
                    .testTag("spotify_launch_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.backgroundRecessed)
                            .border(1.dp, colors.borderSubtle, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (spotifyApp?.icon != null) {
                            Image(
                                bitmap = spotifyApp.icon,
                                contentDescription = stringResource(R.string.app_spotify),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(7.dp))
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = stringResource(R.string.app_spotify),
                                tint = colors.amberPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_spotify),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.tungstenText,
                            maxLines = 1
                        )
                        Text(
                            text = stringResource(R.string.tile_spotify_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Restrained OEM dark glass open chip (no glaring solid orange fill)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .oemRecessedWell(cornerRadius = 10.dp)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_open_app),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.tungstenText
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = colors.amberPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Large 64dp glove-friendly IVI transport controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IviTransportKey(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.cd_media_prev),
                    isPrimary = false,
                    onClick = onPrevious,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("spotify_prev_button")
                )
                IviTransportKey(
                    icon = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_media_play_pause),
                    isPrimary = true,
                    onClick = onPlayPause,
                    modifier = Modifier
                        .weight(1.35f)
                        .testTag("spotify_play_pause_button")
                )
                IviTransportKey(
                    icon = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.cd_media_next),
                    isPrimary = false,
                    onClick = onNext,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("spotify_next_button")
                )
            }
        }
    }
}

/**
 * BMW OEM Premium YouTube Music & Audio Deck Tile:
 * - Anthracite Glass with subtle 15% ambient warm tint
 * - High-legibility tnum volume percentage + 64dp tactile volume keys
 */
@Composable
fun YouTubeMusicGridTile(
    ytMusicApp: InstalledApp?,
    device: DeviceTelemetry,
    onOpenYouTubeMusic: () -> Unit,
    onVolumeDown: () -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current

    AnthraciteGlassCard(
        modifier = modifier.testTag("youtube_music_grid_tile"),
        cornerRadius = 14.dp,
        accentGlowColor = colors.amberPrimary,
        accentGlowAlpha = 0.14f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenYouTubeMusic() }
                    .padding(vertical = 2.dp)
                    .testTag("ytmusic_launch_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.backgroundRecessed)
                            .border(1.dp, colors.borderSubtle, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (ytMusicApp?.icon != null) {
                            Image(
                                bitmap = ytMusicApp.icon,
                                contentDescription = stringResource(R.string.app_youtube_music),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(7.dp))
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = stringResource(R.string.app_youtube_music),
                                tint = colors.amberPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_youtube_music),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.tungstenText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.tile_ytmusic_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .oemRecessedWell(cornerRadius = 10.dp)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_open_app),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.tungstenText
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = colors.amberPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Sleek Audio Progress + 64dp Tactile Volume Keys
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = colors.secondaryText,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "GŁOŚNOŚĆ",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText
                        )
                    }
                    Text(
                        text = if (device.isMuted) "WYCISZONO" else "${device.volumePercent}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = TABULAR_NUMS
                        ),
                        color = if (device.isMuted) colors.redline else colors.tungstenText
                    )
                }

                LinearProgressIndicator(
                    progress = { device.volumePercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (device.isMuted) colors.redline else colors.amberPrimary,
                    trackColor = colors.gaugeTrack,
                    strokeCap = StrokeCap.Round
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .oemRecessedWell(
                                cornerRadius = 12.dp,
                                borderColor = if (device.isMuted) colors.redline.copy(alpha = 0.7f) else colors.borderSubtle
                            )
                            .clickable { onVolumeMute() }
                            .testTag("ytmusic_mute_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = stringResource(R.string.cd_volume_mute),
                            tint = if (device.isMuted) colors.redline else colors.secondaryText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .height(58.dp)
                            .oemRecessedWell(cornerRadius = 12.dp)
                            .clickable { onVolumeDown() }
                            .testTag("ytmusic_vol_down_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
                            contentDescription = stringResource(R.string.cd_volume_down),
                            tint = colors.tungstenText,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        colors.amberPrimary.copy(alpha = 0.22f),
                                        colors.backgroundRecessed
                                    )
                                )
                            )
                            .border(1.dp, colors.amberPrimary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .clickable { onVolumeUp() }
                            .testTag("ytmusic_vol_up_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_volume_up),
                            tint = colors.amberGlow,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IviTransportKey(
    icon: ImageVector,
    contentDescription: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Box(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isPrimary) {
                    Brush.verticalGradient(
                        listOf(
                            colors.amberPrimary.copy(alpha = 0.26f),
                            colors.backgroundRecessed
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            colors.surfaceElevated,
                            colors.backgroundRecessed
                        )
                    )
                }
            )
            .border(
                1.dp,
                if (isPrimary) colors.amberPrimary.copy(alpha = 0.65f) else colors.borderSubtle,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isPrimary) colors.amberGlow else colors.tungstenText,
            modifier = Modifier.size(30.dp)
        )
    }
}

/**
 * Compact BMW OEM Half-Screen Header Strip shown in 50/50 horizontal Split-Screen:
 * - Anthracite Glass + Ice Blue 50/50 indicator + tabular-nums Speed & Clock
 */
@Composable
fun SplitScreenHeaderCard(
    timeText: String,
    dateText: String,
    displaySpeed: Int,
    unitLabel: String,
    hasGpsFix: Boolean,
    driveMode: DriveMode,
    onCycleDriveMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val modeLabel = when (driveMode) {
        DriveMode.COMFORT -> stringResource(R.string.mode_comfort)
        DriveMode.SPORT -> stringResource(R.string.mode_sport)
        DriveMode.NIGHT -> stringResource(R.string.mode_night)
    }

    AnthraciteGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("split_screen_header_card"),
        cornerRadius = 14.dp,
        accentGlowColor = colors.amberPrimary,
        accentGlowAlpha = 0.08f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = displaySpeed.toString(),
                    style = TextStyle(
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        lineHeight = 44.sp,
                        fontFeatureSettings = TABULAR_NUMS,
                        color = colors.tungstenText
                    ),
                    modifier = Modifier.testTag("split_speed_text")
                )
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(
                        text = unitLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.amberPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (hasGpsFix) colors.gpsOk else colors.iceBlueGlow)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.badge_split_50_50),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.iceBlueGlow
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = timeText,
                    style = TextStyle(
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        lineHeight = 34.sp,
                        fontFeatureSettings = TABULAR_NUMS,
                        color = colors.tungstenText
                    )
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (dateText.isNotBlank()) {
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .oemRecessedWell(
                                cornerRadius = 8.dp,
                                borderColor = colors.amberPrimary.copy(alpha = 0.45f)
                            )
                            .clickable { onCycleDriveMode() }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = modeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.tungstenText
                        )
                    }
                }
            }
        }
    }
}
