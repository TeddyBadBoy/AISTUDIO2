package com.bmw.carlauncher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bmw.carlauncher.model.CockpitUiState
import com.bmw.carlauncher.model.SpeedUnit
import com.bmw.carlauncher.theme.AnthraciteGlassCard
import com.bmw.carlauncher.theme.ChakraPetchFamily
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.bmw.carlauncher.theme.TABULAR_NUMS
import com.bmw.carlauncher.theme.oemRecessedWell
import com.example.R
import java.util.Locale

/**
 * BMW OEM Premium On-Board Trip Computer Tile:
 * - Anthracite Glass (#14161B) with crisp 1dp rgba(255,255,255,0.08) hairline
 * - Tabular-nums (tnum) across traveled distance, ETA, remaining custom distance, and avg speed
 * - Zero glaring red wireframe; subtle #FF5500 ambient glow on Reset & progress bar
 */
@Composable
fun TripComputerGridTile(
    state: CockpitUiState,
    onResetTrip: () -> Unit,
    onAdjustTargetDistance: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val unitSuffix = if (state.settings.speedUnit == SpeedUnit.KMH) "km" else "mi"
    val speedUnitShort = if (state.settings.speedUnit == SpeedUnit.KMH) "km/h" else "mph"

    val traveledDisplay = state.gps.displayTripDistance(state.settings.speedUnit)
    val remainingDisplay = state.remainingDistanceDisplay()
    val targetDisplay = state.targetDistanceDisplay()
    val avgSpeedDisplay = (state.averageMovingSpeedKmh() * state.settings.speedUnit.factorFromKmh)
        .toInt()
        .coerceAtLeast(0)
    val etaMinutes = state.estimatedMinutesToDestination()
    val progressTarget = state.tripProgressFraction()

    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "trip_computer_progress"
    )

    AnthraciteGlassCard(
        modifier = modifier.testTag("tile_trip_computer"),
        cornerRadius = 14.dp,
        accentGlowColor = colors.amberPrimary,
        accentGlowAlpha = 0.08f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Header Row: OBC Title, Average Moving Speed Pill, and OEM Reset Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .oemRecessedWell(cornerRadius = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Route,
                            contentDescription = stringResource(R.string.tile_trip_computer),
                            tint = colors.amberPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Text(
                        text = stringResource(R.string.tile_trip_computer),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.tungstenText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .oemRecessedWell(cornerRadius = 8.dp)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("trip_avg_speed_chip")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = colors.amberGlow,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.trip_avg_speed)} $avgSpeedDisplay $speedUnitShort",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.sp,
                                fontFeatureSettings = TABULAR_NUMS
                            ),
                            color = colors.tungstenText,
                            maxLines = 1
                        )
                    }
                }

                // Restrained OEM Reset Button (dark glass + subtle #FF5500 ambient glow)
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    colors.amberPrimary.copy(alpha = 0.20f),
                                    colors.backgroundRecessed
                                )
                            )
                        )
                        .border(1.dp, colors.amberPrimary.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .clickable { onResetTrip() }
                        .padding(horizontal = 12.dp)
                        .testTag("trip_computer_reset_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = stringResource(R.string.cd_reset_trip),
                        tint = colors.amberGlow,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = stringResource(R.string.trip_new_trip),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.tungstenText,
                        maxLines = 1
                    )
                }
            }

            // 2. Three Recessed Telemetry Wells (Distance Traveled | ETA | Remaining Custom Distance)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TripMetricBox(
                    label = stringResource(R.string.trip_traveled),
                    valueText = String.format(Locale.US, "%.1f %s", traveledDisplay, unitSuffix),
                    subtitleText = "${stringResource(R.string.trip_duration)} ${formatTripClock(state.tripDurationSeconds)}",
                    valueColor = colors.tungstenText,
                    accentBorder = colors.borderSubtle,
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .testTag("trip_distance_traveled_box")
                )

                val etaValue = formatEtaDuration(etaMinutes)
                val etaSubtitle = when {
                    etaMinutes == null -> stringResource(R.string.trip_eta_waiting)
                    etaMinutes == 0L -> stringResource(R.string.trip_eta_arrived)
                    state.etaArrivalClockText != null -> stringResource(
                        R.string.trip_eta_for_target,
                        state.etaArrivalClockText
                    )
                    else -> "GPS aktywny"
                }
                val etaAccent = when {
                    etaMinutes == 0L -> colors.gpsOk
                    etaMinutes != null -> colors.amberGlow
                    else -> colors.secondaryText
                }

                TripMetricBox(
                    label = stringResource(R.string.trip_eta),
                    valueText = etaValue,
                    subtitleText = etaSubtitle,
                    valueColor = etaAccent,
                    accentBorder = if (etaMinutes != null) colors.amberPrimary.copy(alpha = 0.40f) else colors.borderSubtle,
                    leadingIcon = Icons.Rounded.Schedule,
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                        .testTag("trip_eta_box")
                )

                // Block C: Remaining to User-Set Distance (-25 / +25 km)
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight()
                        .oemRecessedWell(cornerRadius = 12.dp)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("trip_remaining_box"),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = colors.amberPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = stringResource(R.string.trip_remaining),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                lineHeight = 11.sp,
                                color = colors.secondaryText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = String.format(
                                Locale.US,
                                stringResource(R.string.trip_target_label),
                                targetDisplay,
                                unitSuffix
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 10.sp,
                                fontFeatureSettings = TABULAR_NUMS
                            ),
                            color = colors.amberGlow,
                            maxLines = 1
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceElevated)
                                .border(1.dp, colors.borderSubtle, CircleShape)
                                .clickable { onAdjustTargetDistance(-25.0) }
                                .testTag("trip_target_minus_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = stringResource(R.string.cd_trip_target_minus),
                                tint = colors.tungstenText,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = String.format(Locale.US, "%.1f %s", remainingDisplay, unitSuffix),
                            style = TextStyle(
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                fontFeatureSettings = TABULAR_NUMS,
                                color = colors.tungstenText
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceElevated)
                                .border(1.dp, colors.amberPrimary.copy(alpha = 0.55f), CircleShape)
                                .clickable { onAdjustTargetDistance(25.0) }
                                .testTag("trip_target_plus_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_trip_target_plus),
                                tint = colors.amberGlow,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 3. Bottom BMW Classic Amber Progress Track
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .testTag("trip_progress_bar"),
                    color = if (progressTarget >= 1f) colors.gpsOk else colors.amberPrimary,
                    trackColor = colors.gaugeTrack,
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = "${(progressTarget * 100f).toInt()}%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFeatureSettings = TABULAR_NUMS
                    ),
                    color = if (progressTarget >= 1f) colors.gpsOk else colors.secondaryText
                )
            }
        }
    }
}

@Composable
private fun TripMetricBox(
    label: String,
    valueText: String,
    subtitleText: String,
    valueColor: Color,
    accentBorder: Color,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val colors = LocalCockpitColors.current
    Column(
        modifier = modifier
            .oemRecessedWell(cornerRadius = 12.dp, borderColor = accentBorder)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = colors.amberPrimary,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = valueText,
            style = TextStyle(
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 23.sp,
                fontFeatureSettings = TABULAR_NUMS,
                color = valueColor
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = subtitleText,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TABULAR_NUMS),
            color = colors.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun formatEtaDuration(minutes: Long?): String {
    if (minutes == null) return "--:--"
    if (minutes <= 0L) return "0 min"
    val hours = minutes / 60L
    val remMinutes = minutes % 60L
    return if (hours > 0L) {
        "${hours}h ${remMinutes}m"
    } else {
        "$remMinutes min"
    }
}

private fun formatTripClock(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hours = safe / 3600L
    val minutes = (safe % 3600L) / 60L
    val seconds = safe % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
