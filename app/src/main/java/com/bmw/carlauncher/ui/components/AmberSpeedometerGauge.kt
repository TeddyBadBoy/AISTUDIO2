package com.bmw.carlauncher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsNotFixed
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bmw.carlauncher.model.DriveMode
import com.bmw.carlauncher.model.GpsTelemetry
import com.bmw.carlauncher.model.SpeedUnit
import com.bmw.carlauncher.theme.AnthraciteGlassCard
import com.bmw.carlauncher.theme.ChakraPetchFamily
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.bmw.carlauncher.theme.TABULAR_NUMS
import com.bmw.carlauncher.theme.oemRecessedWell
import com.example.R
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * BMW F25 OEM Premium Night Speedometer Cluster:
 * - Anthracite Glass housing (#14161B) with 1dp rgba(255,255,255,0.08) hairline
 * - Deep matte piano-black dial face (#08090B / #0D0E12) with brushed satin-aluminum rim
 * - Classic BMW Night Amber (#FF5500) perimeter numerals (0..260), crisp ticks & glowing needle (#FF7A00)
 * - Fixed-width tabular-nums (tnum) center speed & recessed OBC trip strip
 */
@Composable
fun AmberSpeedometerCard(
    gps: GpsTelemetry,
    speedUnit: SpeedUnit,
    maxScaleKmh: Int,
    driveMode: DriveMode,
    tripDurationSeconds: Long,
    onResetTrip: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val textMeasurer = rememberTextMeasurer()
    val displaySpeed = gps.displaySpeed(speedUnit)
    val maxScaleDisplayed = (maxScaleKmh * speedUnit.factorFromKmh).toInt().coerceAtLeast(120)
    val speedFraction = (displaySpeed.toFloat() / maxScaleDisplayed.toFloat()).coerceIn(0f, 1f)

    val animatedFraction by animateFloatAsState(
        targetValue = speedFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "speedometer_needle"
    )

    AnthraciteGlassCard(
        modifier = modifier.testTag("speedometer_cluster_card"),
        cornerRadius = 14.dp,
        accentGlowColor = if (displaySpeed > 0) colors.amberPrimary else null,
        accentGlowAlpha = 0.08f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top minimal OEM telemetry micro-pills (Compass + GPS Status)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .oemRecessedWell(cornerRadius = 8.dp)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = colors.iceBlueGlow,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = gps.compassCardinal(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.tungstenText
                    )
                    gps.altitudeMeters?.let { alt ->
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "${alt.toInt()}m",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.secondaryText
                        )
                    }
                }

                val gpsStatusColor = when {
                    !gps.hasPermission -> colors.amberGlow
                    gps.hasFix -> colors.gpsOk
                    else -> colors.iceBlueGlow
                }
                val gpsStatusText = when {
                    !gps.hasPermission -> stringResource(R.string.gps_no_permission)
                    !gps.isGpsProviderEnabled -> stringResource(R.string.gps_disabled)
                    gps.hasFix -> stringResource(R.string.gps_locked)
                    else -> stringResource(R.string.gps_searching)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .oemRecessedWell(
                            cornerRadius = 8.dp,
                            borderColor = if (!gps.hasPermission) colors.amberPrimary.copy(alpha = 0.55f) else colors.borderSubtle
                        )
                        .clickable(enabled = !gps.hasPermission) { onRequestLocationPermission() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("gps_status_pill")
                ) {
                    Icon(
                        imageVector = if (gps.hasFix) Icons.Rounded.GpsFixed else Icons.Rounded.GpsNotFixed,
                        contentDescription = stringResource(R.string.cd_gps_status),
                        tint = gpsStatusColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = gpsStatusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (gps.hasFix) colors.tungstenText else gpsStatusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Classic BMW F25 Black-Panel Circular Gauge with Illuminated Amber Numerals
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                val dialSize = min(maxWidth.value, maxHeight.value).dp.coerceAtLeast(150.dp)
                val isCompactDial = dialSize < 210.dp
                val scaleLabelStyle = TextStyle(
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (isCompactDial) 9.sp else 11.sp,
                    fontFeatureSettings = TABULAR_NUMS
                )

                Box(
                    modifier = Modifier
                        .size(dialSize)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val diameter = min(size.width, size.height)
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerRadius = diameter * 0.485f
                        val startAngle = 135f
                        val sweepTotal = 270f

                        // Deep OLED matte black recessed dial face
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.backgroundRecessed,
                                    colors.background,
                                    Color(0xFF040507)
                                ),
                                center = center,
                                radius = outerRadius
                            ),
                            radius = outerRadius,
                            center = center
                        )

                        // Subtle BMW Classic Amber night backlight bloom around hub
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.amberPrimary.copy(alpha = 0.14f),
                                    colors.amberPrimary.copy(alpha = 0.04f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = outerRadius * 0.65f
                            ),
                            radius = outerRadius * 0.65f,
                            center = center
                        )

                        // Precision satin brushed-aluminum BMW F25 outer bezel ring
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    colors.bezelSilverDark,
                                    colors.bezelSilverLight,
                                    colors.bezelSilverMid,
                                    colors.bezelSilverDark,
                                    colors.bezelSilverLight,
                                    colors.bezelSilverDark
                                ),
                                center = center
                            ),
                            radius = outerRadius,
                            center = center,
                            style = Stroke(width = diameter * 0.022f)
                        )

                        // Fine inner hairline bevel
                        drawCircle(
                            color = colors.borderSubtle,
                            radius = outerRadius - diameter * 0.015f,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Subtle recessed sweep track (no blinding neon ring)
                        val arcRadius = outerRadius * 0.875f
                        val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
                        val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

                        drawArc(
                            color = colors.gaugeTrack,
                            startAngle = startAngle,
                            sweepAngle = sweepTotal,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = diameter * 0.016f, cap = StrokeCap.Round)
                        )

                        // Restrained BMW Classic Amber active sweep
                        if (animatedFraction > 0.005f) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        colors.amberMuted,
                                        colors.amberPrimary,
                                        colors.amberGlow,
                                        if (animatedFraction > 0.82f) colors.redline else colors.amberPrimary
                                    ),
                                    center = center
                                ),
                                startAngle = startAngle,
                                sweepAngle = (sweepTotal * animatedFraction).coerceAtLeast(2f),
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcSize,
                                style = Stroke(width = diameter * 0.018f, cap = StrokeCap.Round)
                            )
                        }

                        // Authentic BMW F25 amber radial graduations & illuminated numerals (0, 20, 40 ... maxScale)
                        val majorStep = if (speedUnit == SpeedUnit.KMH) 20 else 20
                        val majorCount = (maxScaleDisplayed / majorStep).coerceAtLeast(6)
                        val totalTicks = majorCount * 4

                        for (i in 0..totalTicks) {
                            val t = i.toFloat() / totalTicks.toFloat()
                            val angleDeg = startAngle + sweepTotal * t
                            val angleRad = angleDeg * PI / 180.0
                            val isMajor = i % 4 == 0
                            val isMedium = i % 2 == 0
                            val isRedZone = t >= 0.84f
                            val isPassed = t <= animatedFraction + 0.005f

                            val tickOuter = outerRadius * 0.93f
                            val tickInner = outerRadius * when {
                                isMajor -> 0.82f
                                isMedium -> 0.86f
                                else -> 0.89f
                            }

                            val startPt = Offset(
                                x = center.x + (tickInner * cos(angleRad)).toFloat(),
                                y = center.y + (tickInner * sin(angleRad)).toFloat()
                            )
                            val endPt = Offset(
                                x = center.x + (tickOuter * cos(angleRad)).toFloat(),
                                y = center.y + (tickOuter * sin(angleRad)).toFloat()
                            )

                            val tickColor = when {
                                isRedZone && isPassed -> colors.redline
                                isRedZone -> colors.redline.copy(alpha = if (driveMode == DriveMode.SPORT) 0.80f else 0.55f)
                                isPassed -> colors.amberGlow
                                isMajor -> colors.amberPrimary
                                else -> colors.amberPrimary.copy(alpha = 0.50f)
                            }

                            drawLine(
                                color = tickColor,
                                start = startPt,
                                end = endPt,
                                strokeWidth = when {
                                    isMajor -> diameter * 0.011f
                                    isMedium -> diameter * 0.007f
                                    else -> diameter * 0.0045f
                                },
                                cap = StrokeCap.Round
                            )

                            // Illuminated BMW F25 perimeter numbers every major step (or every 2nd if very compact)
                            val showNumber = isMajor && (!isCompactDial || (i / 4) % 2 == 0)
                            if (showNumber) {
                                val labelVal = (i / 4) * majorStep
                                val textColor = when {
                                    isRedZone -> colors.redline.copy(alpha = 0.90f)
                                    isPassed -> colors.amberGlow
                                    else -> colors.amberPrimary.copy(alpha = 0.88f)
                                }
                                val measured = textMeasurer.measure(
                                    text = labelVal.toString(),
                                    style = scaleLabelStyle.copy(color = textColor)
                                )
                                val numRadius = outerRadius * 0.69f
                                val nx = center.x + (numRadius * cos(angleRad)).toFloat() - measured.size.width / 2f
                                val ny = center.y + (numRadius * sin(angleRad)).toFloat() - measured.size.height / 2f
                                drawText(
                                    textLayoutResult = measured,
                                    topLeft = Offset(nx, ny)
                                )
                            }
                        }

                        // Glowing BMW Classic Amber F25 needle pointer
                        val needleAngleRad = (startAngle + sweepTotal * animatedFraction) * PI / 180.0
                        val needleTipRadius = outerRadius * 0.80f
                        val needleStartRadius = outerRadius * 0.46f
                        val tip = Offset(
                            x = center.x + (needleTipRadius * cos(needleAngleRad)).toFloat(),
                            y = center.y + (needleTipRadius * sin(needleAngleRad)).toFloat()
                        )
                        val tail = Offset(
                            x = center.x + (needleStartRadius * cos(needleAngleRad)).toFloat(),
                            y = center.y + (needleStartRadius * sin(needleAngleRad)).toFloat()
                        )

                        // Soft #FF5500 ambient halo
                        drawLine(
                            color = colors.amberPrimary.copy(alpha = 0.42f),
                            start = tail,
                            end = tip,
                            strokeWidth = diameter * 0.034f,
                            cap = StrokeCap.Round
                        )
                        // Sharp glowing #FF7A00 core
                        drawLine(
                            color = colors.amberGlow,
                            start = tail,
                            end = tip,
                            strokeWidth = diameter * 0.013f,
                            cap = StrokeCap.Round
                        )
                        // Fine luminous center filament
                        drawLine(
                            color = colors.tungstenText.copy(alpha = 0.82f),
                            start = tail,
                            end = tip,
                            strokeWidth = diameter * 0.004f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Center high-contrast digital readout with tabular-nums (tnum)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = displaySpeed.toString(),
                            style = TextStyle(
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isCompactDial) 42.sp else 54.sp,
                                lineHeight = if (isCompactDial) 44.sp else 56.sp,
                                fontFeatureSettings = TABULAR_NUMS,
                                color = colors.tungstenText
                            ),
                            modifier = Modifier.testTag("speedometer_value_text")
                        )
                        Text(
                            text = stringResource(
                                if (speedUnit == SpeedUnit.KMH) R.string.unit_kmh else R.string.unit_mph
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.amberPrimary
                        )
                    }
                }
            }

            // Recessed BMW OBC Trip Strip (tabular-nums)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .oemRecessedWell(cornerRadius = 12.dp)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ObcMetricItem(
                    label = stringResource(R.string.trip_distance),
                    value = String.format(
                        Locale.US,
                        "%.1f %s",
                        gps.displayTripDistance(speedUnit),
                        if (speedUnit == SpeedUnit.KMH) "km" else "mi"
                    ),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(colors.borderSubtle)
                )
                ObcMetricItem(
                    label = stringResource(R.string.trip_max_speed),
                    value = "${gps.displayMaxSpeed(speedUnit)}",
                    modifier = Modifier.weight(0.7f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(colors.borderSubtle)
                )
                ObcMetricItem(
                    label = stringResource(R.string.trip_duration),
                    value = formatTripDuration(tripDurationSeconds),
                    modifier = Modifier.weight(0.9f)
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.borderSubtle, CircleShape)
                        .clickable { onResetTrip() }
                        .testTag("trip_reset_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_reset_trip),
                        tint = colors.amberPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ObcMetricItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.secondaryText,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = TABULAR_NUMS
            ),
            color = colors.tungstenText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatTripDuration(totalSeconds: Long): String {
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d", hours, minutes)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
