package com.bmw.carlauncher.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bmw.carlauncher.model.DriveMode
import com.example.R

val ChakraPetchFamily = FontFamily(
    Font(R.font.chakra_petch, FontWeight.Normal),
    Font(R.font.chakra_petch, FontWeight.Medium),
    Font(R.font.chakra_petch, FontWeight.SemiBold),
    Font(R.font.chakra_petch, FontWeight.Bold)
)

val RajdhaniFamily = FontFamily(
    Font(R.font.rajdhani, FontWeight.Normal),
    Font(R.font.rajdhani, FontWeight.Medium),
    Font(R.font.rajdhani, FontWeight.SemiBold),
    Font(R.font.rajdhani, FontWeight.Bold)
)

val InterFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold)
)

const val TABULAR_NUMS = "tnum"

/**
 * BMW OEM Premium (Night Amber & Cockpit Integration) color tokens calibrated to
 * fuse seamlessly with the matte black BMW F25/F-series dashboard and classic
 * warm amber instrument cluster illumination at night:
 * - Background (OLED / Matte Black): #08090B & recessed #0D0E12
 * - Cards (Anthracite Glass): #14161B with 1px rgba(255,255,255,0.08) hairline
 * - Primary Accent (BMW Classic Amber): #FF5500 with #FF7A00 soft ambient glow
 * - Complementary Accent (Ice Blue / BMW M): #1C69D4 / #3B82F6 for navigation & cool states
 * - Typography: #F2F4F8 high-contrast off-white, #8E95A5 metadata, #E53935 warnings
 */
@Immutable
data class CockpitColors(
    val background: Color,
    val backgroundRecessed: Color,
    val surfacePanel: Color,
    val surfaceElevated: Color,
    val borderSubtle: Color,
    val borderActive: Color,
    val innerShadow: Color,
    val brushedSheen: Color,
    val amberPrimary: Color,
    val amberGlow: Color,
    val amberMuted: Color,
    val iceBluePrimary: Color,
    val iceBlueGlow: Color,
    val tungstenText: Color,
    val secondaryText: Color,
    val redline: Color,
    val gpsOk: Color,
    val chargingAmber: Color,
    val gaugeTrack: Color,
    val bezelSilverLight: Color,
    val bezelSilverMid: Color,
    val bezelSilverDark: Color
)

// BMW Classic Night Amber OEM (Default Comfort)
private val BmwOemComfortPalette = CockpitColors(
    background = Color(0xFF08090B),           // OLED Matte Black
    backgroundRecessed = Color(0xFF0D0E12),   // Recessed piano-black wells & dial faces
    surfacePanel = Color(0xFF14161B),         // Anthracite Glass cards
    surfaceElevated = Color(0xFF1A1D24),      // Elevated OEM buttons & nested metric wells
    borderSubtle = Color(0x14FFFFFF),         // rgba(255, 255, 255, 0.08) crisp OEM hairline
    borderActive = Color(0x99FF5500),         // Restrained amber focus ring
    innerShadow = Color(0x66000000),          // Subtle inner depth shadow
    brushedSheen = Color(0x0DFFFFFF),         // Subtle brushed-aluminum top specular sheen
    amberPrimary = Color(0xFFFF5500),         // BMW Classic Amber
    amberGlow = Color(0xFFFF7A00),            // Soft BMW ambient glow
    amberMuted = Color(0xFF6B2805),           // Deep muted amber track/well
    iceBluePrimary = Color(0xFF1C69D4),       // BMW M / Ice Blue for Navigation & cool telemetry
    iceBlueGlow = Color(0xFF3B82F6),          // Crisp Ice Blue highlight
    tungstenText = Color(0xFFF2F4F8),         // High-contrast off-white (non-glaring at night)
    secondaryText = Color(0xFF8E95A5),        // Metallic cool slate labels & metadata
    redline = Color(0xFFE53935),              // OEM warning & redline limit
    gpsOk = Color(0xFF22C55E),                // Subtle OEM emerald status LED
    chargingAmber = Color(0xFFFF9800),        // Warm power status accent
    gaugeTrack = Color(0xFF1C1F26),           // Recessed dark dial track
    bezelSilverLight = Color(0xFFC8CFD8),     // Satin brushed-aluminum gauge ring highlight
    bezelSilverMid = Color(0xFF7B8390),
    bezelSilverDark = Color(0xFF2C3038)
)

// BMW OEM Sport Night (Same obsidian glass discipline — stronger amber glow & redline emphasis)
private val BmwOemSportPalette = CockpitColors(
    background = Color(0xFF08090B),
    backgroundRecessed = Color(0xFF0C0D11),
    surfacePanel = Color(0xFF14161B),
    surfaceElevated = Color(0xFF1B1E25),
    borderSubtle = Color(0x17FFFFFF),
    borderActive = Color(0xCCFF5500),
    innerShadow = Color(0x73000000),
    brushedSheen = Color(0x10FFFFFF),
    amberPrimary = Color(0xFFFF5500),
    amberGlow = Color(0xFFFF7A00),
    amberMuted = Color(0xFF7A2A06),
    iceBluePrimary = Color(0xFF1C69D4),
    iceBlueGlow = Color(0xFF3B82F6),
    tungstenText = Color(0xFFF2F4F8),
    secondaryText = Color(0xFF8E95A5),
    redline = Color(0xFFE53935),
    gpsOk = Color(0xFF22C55E),
    chargingAmber = Color(0xFFFF8F00),
    gaugeTrack = Color(0xFF1E2027),
    bezelSilverLight = Color(0xFFD2D8E0),
    bezelSilverMid = Color(0xFF848C99),
    bezelSilverDark = Color(0xFF30353E)
)

// BMW OEM Pure Night (Dimmed luminance for pitch-black highway driving)
private val BmwOemNightPalette = CockpitColors(
    background = Color(0xFF050608),
    backgroundRecessed = Color(0xFF090A0D),
    surfacePanel = Color(0xFF101216),
    surfaceElevated = Color(0xFF15181E),
    borderSubtle = Color(0x12FFFFFF),
    borderActive = Color(0x88E64C00),
    innerShadow = Color(0x80000000),
    brushedSheen = Color(0x08FFFFFF),
    amberPrimary = Color(0xFFE64D00),
    amberGlow = Color(0xFFFF6D00),
    amberMuted = Color(0xFF521E04),
    iceBluePrimary = Color(0xFF195BB8),
    iceBlueGlow = Color(0xFF3271D9),
    tungstenText = Color(0xFFDCE1EA),
    secondaryText = Color(0xFF777E8E),
    redline = Color(0xFFC9322E),
    gpsOk = Color(0xFF1EA34F),
    chargingAmber = Color(0xFFD98200),
    gaugeTrack = Color(0xFF16191F),
    bezelSilverLight = Color(0xFF9EA6B2),
    bezelSilverMid = Color(0xFF606874),
    bezelSilverDark = Color(0xFF23272F)
)

val LocalCockpitColors = staticCompositionLocalOf { BmwOemComfortPalette }

val CockpitTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = ChakraPetchFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 62.sp,
        lineHeight = 64.sp,
        letterSpacing = (-1.0).sp,
        fontFeatureSettings = TABULAR_NUMS
    ),
    displayMedium = TextStyle(
        fontFamily = ChakraPetchFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = TABULAR_NUMS
    ),
    headlineMedium = TextStyle(
        fontFamily = RajdhaniFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 26.sp,
        letterSpacing = 1.0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = RajdhaniFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.8.sp
    ),
    titleMedium = TextStyle(
        fontFamily = RajdhaniFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.7.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = RajdhaniFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.0.sp
    ),
    labelMedium = TextStyle(
        fontFamily = ChakraPetchFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp,
        fontFeatureSettings = TABULAR_NUMS
    ),
    labelSmall = TextStyle(
        fontFamily = RajdhaniFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.9.sp
    )
)

/**
 * Shared OEM Premium Anthracite Glass card surface:
 * - #14161B base with subtle brushed-aluminum top highlight & inner shadow depth
 * - Crisp 1dp hairline border rgba(255,255,255,0.08)
 * - Optional subtle ambient glow (#FF5500 or #1C69D4) without neon wireframe clutter
 */
@Composable
fun AnthraciteGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    accentGlowColor: Color? = null,
    accentGlowAlpha: Float = 0.14f,
    borderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalCockpitColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val resolvedBorder = borderColor ?: colors.borderSubtle

    Surface(
        modifier = modifier,
        shape = shape,
        color = colors.surfacePanel,
        border = BorderStroke(1.dp, resolvedBorder)
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.brushedSheen,
                            Color.Transparent,
                            colors.innerShadow.copy(alpha = 0.25f)
                        )
                    )
                )
                .drawWithContent {
                    drawContent()
                    // Subtle inner top metallic bevel & bottom depth recess
                    drawLine(
                        color = colors.brushedSheen,
                        start = Offset(12.dp.toPx(), 1f),
                        end = Offset(size.width - 12.dp.toPx(), 1f),
                        strokeWidth = 1.dp.toPx()
                    )
                    if (accentGlowColor != null) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentGlowColor.copy(alpha = accentGlowAlpha),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.5f, size.height),
                                radius = size.width * 0.65f
                            )
                        )
                    }
                },
            content = content
        )
    }
}

/**
 * Recessed dark piano-black well used inside Anthracite Glass cards for metrics & controls.
 */
@Composable
fun Modifier.oemRecessedWell(
    cornerRadius: Dp = 12.dp,
    borderColor: Color? = null
): Modifier {
    val colors = LocalCockpitColors.current
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(
                    colors.backgroundRecessed,
                    colors.surfaceElevated.copy(alpha = 0.85f)
                )
            )
        )
        .border(1.dp, borderColor ?: colors.borderSubtle, shape)
}

@Composable
fun BmwAmberTheme(
    driveMode: DriveMode = DriveMode.COMFORT,
    content: @Composable () -> Unit
) {
    val palette = when (driveMode) {
        DriveMode.COMFORT -> BmwOemComfortPalette
        DriveMode.SPORT -> BmwOemSportPalette
        DriveMode.NIGHT -> BmwOemNightPalette
    }

    val colorScheme = darkColorScheme(
        primary = palette.amberPrimary,
        onPrimary = Color(0xFF08090B),
        primaryContainer = palette.amberMuted,
        onPrimaryContainer = palette.tungstenText,
        secondary = palette.iceBluePrimary,
        onSecondary = palette.tungstenText,
        tertiary = palette.amberGlow,
        background = palette.background,
        onBackground = palette.tungstenText,
        surface = palette.surfacePanel,
        onSurface = palette.tungstenText,
        surfaceVariant = palette.surfaceElevated,
        onSurfaceVariant = palette.secondaryText,
        outline = palette.borderSubtle,
        error = palette.redline,
        onError = palette.tungstenText
    )

    CompositionLocalProvider(LocalCockpitColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CockpitTypography,
            content = content
        )
    }
}
