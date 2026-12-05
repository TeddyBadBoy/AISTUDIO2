package com.bmw.carlauncher.ui.components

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
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TabletAndroid
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bmw.carlauncher.model.DeviceTelemetry
import com.bmw.carlauncher.model.DriveMode
import com.bmw.carlauncher.model.GpsTelemetry
import com.bmw.carlauncher.model.WeatherTelemetry
import com.bmw.carlauncher.theme.AnthraciteGlassCard
import com.bmw.carlauncher.theme.ChakraPetchFamily
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.bmw.carlauncher.theme.TABULAR_NUMS
import com.bmw.carlauncher.theme.oemRecessedWell
import com.example.R
import java.util.Locale

@Composable
fun WeatherGridTile(
    weather: WeatherTelemetry,
    hasGpsPermission: Boolean,
    onRefreshWeather: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current

    AnthraciteGlassCard(
        modifier = modifier
            .clickable {
                if (hasGpsPermission) onRefreshWeather() else onRequestLocationPermission()
            }
            .testTag("weather_grid_tile"),
        cornerRadius = 14.dp,
        accentGlowColor = colors.iceBluePrimary,
        accentGlowAlpha = 0.08f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .oemRecessedWell(cornerRadius = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = weatherIconForWmo(weather.weatherCode),
                            contentDescription = null,
                            tint = colors.iceBlueGlow,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.tile_weather),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.tungstenText,
                            maxLines = 1
                        )
                        weather.lastUpdatedTime?.let { updated ->
                            Text(
                                text = "LIVE • $updated",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = TABULAR_NUMS),
                                color = colors.secondaryText
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.backgroundRecessed)
                        .border(1.dp, colors.borderSubtle, CircleShape)
                        .clickable { onRefreshWeather() }
                        .testTag("weather_refresh_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (weather.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 2.dp,
                            color = colors.iceBlueGlow
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh_weather),
                            tint = colors.secondaryText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            when {
                weather.temperatureC != null -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.0f°C", weather.temperatureC),
                            style = TextStyle(
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 34.sp,
                                lineHeight = 36.sp,
                                fontFeatureSettings = TABULAR_NUMS,
                                color = colors.tungstenText
                            ),
                            modifier = Modifier.testTag("weather_temperature_text")
                        )
                        Text(
                            text = weather.conditionLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }
                weather.isLoading -> {
                    Text(
                        text = stringResource(R.string.tile_weather_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText
                    )
                }
                weather.errorMessage != null -> {
                    Text(
                        text = stringResource(R.string.tile_weather_error),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.redline,
                        maxLines = 2
                    )
                }
                else -> {
                    Text(
                        text = stringResource(R.string.tile_weather_waiting_gps),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText,
                        maxLines = 2
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .oemRecessedWell(cornerRadius = 10.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WeatherMicroChip(
                    icon = Icons.Rounded.Air,
                    label = weather.windSpeedKmh?.let { "${it.toInt()} km/h" } ?: "--"
                )
                WeatherMicroChip(
                    icon = Icons.Rounded.WaterDrop,
                    label = weather.humidityPercent?.let { "$it%" } ?: "--"
                )
                WeatherMicroChip(
                    icon = Icons.Rounded.Thermostat,
                    label = weather.apparentTempC?.let { "${it.toInt()}°C" } ?: "--"
                )
            }
        }
    }
}

@Composable
private fun WeatherMicroChip(
    icon: ImageVector,
    label: String
) {
    val colors = LocalCockpitColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.iceBlueGlow,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.sp,
                fontFeatureSettings = TABULAR_NUMS
            ),
            color = colors.tungstenText,
            maxLines = 1
        )
    }
}

@Composable
fun VehicleStatusGridTile(
    device: DeviceTelemetry,
    gps: GpsTelemetry,
    driveMode: DriveMode,
    onCycleDriveMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val modeName = when (driveMode) {
        DriveMode.COMFORT -> stringResource(R.string.mode_comfort)
        DriveMode.SPORT -> stringResource(R.string.mode_sport)
        DriveMode.NIGHT -> stringResource(R.string.mode_night)
    }
    val voltageFormatted = if (device.batteryVoltageMv > 0) {
        String.format(Locale.US, "%.2f V", device.batteryVoltageMv / 1000f)
    } else "--"
    val tempFormatted = if (device.batteryTempC > 0f) {
        String.format(Locale.US, "%.1f°C", device.batteryTempC)
    } else "--"

    AnthraciteGlassCard(
        modifier = modifier
            .clickable { onCycleDriveMode() }
            .testTag("vehicle_status_grid_tile"),
        cornerRadius = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .oemRecessedWell(cornerRadius = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TabletAndroid,
                            contentDescription = stringResource(R.string.tile_vehicle_status),
                            tint = colors.amberPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.tile_vehicle_status),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.tungstenText,
                            maxLines = 1
                        )
                        Text(
                            text = if (device.isCharging) {
                                stringResource(R.string.vehicle_power_ignition)
                            } else {
                                stringResource(R.string.vehicle_power_battery)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (device.isCharging) colors.chargingAmber else colors.secondaryText,
                            maxLines = 1
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .oemRecessedWell(
                            cornerRadius = 8.dp,
                            borderColor = colors.amberPrimary.copy(alpha = 0.45f)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = modeName,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.amberGlow
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusMetricCell(
                        label = stringResource(R.string.battery_label),
                        value = "${device.batteryPercent}%",
                        icon = if (device.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        accent = if (device.isCharging) colors.chargingAmber else colors.tungstenText,
                        modifier = Modifier.weight(1f)
                    )
                    StatusMetricCell(
                        label = stringResource(R.string.vehicle_voltage),
                        value = voltageFormatted,
                        icon = null,
                        accent = colors.tungstenText,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusMetricCell(
                        label = stringResource(R.string.vehicle_temp),
                        value = tempFormatted,
                        icon = Icons.Rounded.Thermostat,
                        accent = colors.amberGlow,
                        modifier = Modifier.weight(1f)
                    )
                    StatusMetricCell(
                        label = stringResource(R.string.vehicle_gps_signal),
                        value = if (gps.hasFix) {
                            gps.accuracyMeters?.let { "±${it.toInt()}m" } ?: "OK"
                        } else "--",
                        icon = if (gps.hasFix) Icons.Rounded.GpsFixed else Icons.Rounded.GpsOff,
                        accent = if (gps.hasFix) colors.gpsOk else colors.secondaryText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusMetricCell(
    label: String,
    value: String,
    icon: ImageVector?,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Column(
        modifier = modifier
            .oemRecessedWell(cornerRadius = 10.dp)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = TABULAR_NUMS
                ),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun weatherIconForWmo(code: Int?): ImageVector = when (code) {
    0 -> Icons.Rounded.WbSunny
    1, 2 -> Icons.Rounded.WbCloudy
    3, 45, 48 -> Icons.Rounded.Cloud
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Rounded.Grain
    71, 73, 75, 77, 85, 86 -> Icons.Rounded.AcUnit
    95, 96, 99 -> Icons.Rounded.Thunderstorm
    else -> Icons.Rounded.WbCloudy
}
