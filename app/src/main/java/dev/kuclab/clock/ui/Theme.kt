package dev.kuclab.clock.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kuclab.clock.R
import dev.kuclab.clock.WakeScene

/**
 * "Fog Glass" design system v3.
 *
 * Gray glassmorphism: translucent frosted panels with lit hairline edges float over a
 * deep-gray backdrop carrying soft, already-diffuse gradient orbs - the orbs are what
 * the frosted surfaces visibly refract, so the glass reads without a single RenderEffect
 * (and therefore identically on every supported API level). Everything is monochrome
 * gray-silver; the only "color" in the app is light itself. Corner radii are generous
 * (cards 26dp, dock and pills fully rounded), and the only real gradients are the
 * backdrop orbs and the ringing wake scenes. Rapidly ticking numbers stay in the
 * platform monospace family so digits never jitter; everything else is set in the
 * bundled variable font Urbanist.
 */
data class ClockColors(
    val bg: Color,
    val surface: Color,
    val card: Color,
    val hairline: Color,
    val ink: Color,
    val muted: Color,
    val trackBg: Color,
    val accent: Color,
    val onAccent: Color,
    val err: Color
)

val FogGlassColors = ClockColors(
    bg = Color(0xFF0A0B0D),        // deep neutral gray-black
    surface = Color(0xFF121519),   // solid gray under sheets (they need opacity)
    card = Color(0x12FFFFFF),      // frosted fill: white @ ~7%
    hairline = Color(0x29FFFFFF),  // lit glass edge: white @ ~16%
    ink = Color(0xFFEFF1F4),       // near-white ink
    muted = Color(0xFF9BA1AA),     // cool gray
    trackBg = Color(0x16FFFFFF),   // white @ ~9% tracks
    accent = Color(0xFFE9EDF0),    // silver-white: the single "interactive" light
    onAccent = Color(0xFF0C0D10),  // near-black text on silver
    err = Color(0xFFFF7A70)
)

val LocalClockColors = staticCompositionLocalOf { FogGlassColors }

val Ink: Color @Composable @ReadOnlyComposable get() = LocalClockColors.current.bg
val SurfaceBg: Color @Composable @ReadOnlyComposable get() = LocalClockColors.current.surface
val CardBg: Color @Composable @ReadOnlyComposable get() = LocalClockColors.current.card
val Hairline: Color @Composable @ReadOnlyComposable get() = LocalClockColors.current.hairline
val OnDark: Color @Composable @ReadOnlyComposable get() = LocalClockColors.current.ink
val Muted: Color @Composable @ReadOnlyComposable get() = LocalClockColors.current.muted
val TrackBg: Color @Composable @ReadOnlyComposable get() = LocalClockColors.current.trackBg
val Accent: Color @Composable @ReadOnlyComposable get() = LocalClockColors.current.accent
val OnAccent: Color @Composable @ReadOnlyComposable get() = LocalClockColors.current.onAccent
val ErrRed: Color @Composable @ReadOnlyComposable get() = LocalClockColors.current.err

/**
 * The app's single typeface: res/font/urbanist.ttf is a VARIABLE font carrying the whole
 * Light→Black range in one 84 kB file. Each weight is exposed through an explicit
 * FontVariation setting so real, distinct weights render (no synthetic bolding), and the
 * family is wired into every Material typography slot so plain Text() calls inherit it.
 */
private fun urbanistWeight(weight: Int): Font {
    val fontWeight = when (weight) {
        300 -> FontWeight.W300
        400 -> FontWeight.Normal
        500 -> FontWeight.W500
        600 -> FontWeight.W600
        700 -> FontWeight.Bold
        else -> FontWeight.Normal
    }
    return Font(
        resId = R.font.urbanist,
        weight = fontWeight,
        variationSettings = FontVariation.Settings(FontVariation.weight(weight))
    )
}

val Urbanist: FontFamily = FontFamily(
    urbanistWeight(300),
    urbanistWeight(400),
    urbanistWeight(500),
    urbanistWeight(600),
    urbanistWeight(700)
)

private val KucLabTypography = Typography(
    displayLarge = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.W300, fontSize = 92.sp, letterSpacing = (-4).sp),
    displayMedium = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.W300, fontSize = 64.sp, letterSpacing = (-2).sp),
    displaySmall = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.W300, fontSize = 48.sp, letterSpacing = (-1).sp),
    headlineMedium = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.W600, fontSize = 26.sp),
    headlineSmall = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.W600, fontSize = 22.sp),
    titleMedium = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.W500, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.W500, fontSize = 14.sp),
    bodyLarge = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.W500, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.W500, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = Urbanist, fontWeight = FontWeight.W500, fontSize = 11.sp)
)

private val ClockShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KucLabTheme(content: @Composable () -> Unit) {
    val palette = FogGlassColors
    val scheme = darkColorScheme(
        primary = palette.accent,
        onPrimary = palette.onAccent,
        secondary = palette.accent,
        onSecondary = palette.onAccent,
        secondaryContainer = palette.surface,
        onSecondaryContainer = palette.ink,
        background = palette.bg,
        onBackground = palette.ink,
        surface = palette.surface,
        onSurface = palette.ink,
        surfaceVariant = palette.surface,
        onSurfaceVariant = palette.muted,
        error = palette.err,
        outline = palette.hairline
    )
    androidx.compose.runtime.CompositionLocalProvider(LocalClockColors provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            shapes = ClockShapes,
            typography = KucLabTypography,
            content = content
        )
    }
}

/**
 * The frosted glass surface every panel in the app is built from: a translucent fill,
 * a top-lit vertical sheen and a 1dp lit edge - generously rounded. Never give every
 * individual control its own panel; group meaningfully.
 */
@Composable
fun Modifier.hairlineCard(
    shape: Shape = RoundedCornerShape(26.dp),
    fill: Color = CardBg,
    borderAlpha: Float = 1f
): Modifier = this
    .clip(shape)
    .background(fill)
    .background(
        Brush.verticalGradient(listOf(Color(0x14FFFFFF), Color(0x05FFFFFF))),
        shape
    )
    .border(1.dp, Hairline.copy(alpha = borderAlpha), shape)

/** Compatibility name for old call sites. */
@Composable
fun Modifier.glassCard(shape: Shape = RoundedCornerShape(26.dp)): Modifier =
    hairlineCard(shape = shape)

@Composable
fun Modifier.hairlinePill(): Modifier =
    hairlineCard(shape = RoundedCornerShape(50), fill = Color(0x10FFFFFF))

private data class ScenePalette(val top: Color, val bottom: Color, val glow: Color)

private fun scenePalette(scene: WakeScene): ScenePalette = when (scene) {
    WakeScene.AURORA -> ScenePalette(Color(0xFF0C1213), Color(0xFF090B0D), Color(0xFF4FA09A))
    WakeScene.DAWN -> ScenePalette(Color(0xFF17100D), Color(0xFF0B0B0C), Color(0xFFD68755))
    WakeScene.DEEP -> ScenePalette(Color(0xFF0C0F14), Color(0xFF090A0C), Color(0xFF55759A))
    WakeScene.EMBER -> ScenePalette(Color(0xFF17100B), Color(0xFF0A0A0B), Color(0xFFC86F3D))
}

/** Scene colour is reserved for the actual wake-up flow, where atmosphere has a purpose. */
@Composable
fun WakeSceneBackground(
    scene: WakeScene,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = scenePalette(scene)
    Box(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.top, palette.bottom)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(palette.glow.copy(alpha = 0.13f), Color.Transparent),
                    center = Offset(size.width * .5f, 0f),
                    radius = size.width
                ),
                radius = size.width,
                center = Offset(size.width * .5f, 0f)
            )
        }
        content()
    }
}

/**
 * The deep-gray backdrop everything floats on, carrying two large soft gradient orbs.
 * The orbs are deliberately painted already-diffuse: they read as blurred bokeh seen
 * *through* the frosted panels stacked above them, without any real blur pipeline.
 */
@Composable
fun AppBackdrop(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Ink)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x2E8FA5BE), Color(0x008FA5BE)),
                    center = Offset(w * 0.18f, h * 0.06f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.18f, h * 0.06f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x24798CA4), Color(0x00798CA4)),
                    center = Offset(w * 0.88f, h * 0.92f),
                    radius = w * 0.95f
                ),
                radius = w * 0.95f,
                center = Offset(w * 0.88f, h * 0.92f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x14FFFFFF), Color(0x00FFFFFF)),
                    center = Offset(w * 0.55f, h * 0.42f),
                    radius = w * 0.7f
                ),
                radius = w * 0.7f,
                center = Offset(w * 0.55f, h * 0.42f)
            )
        }
        content()
    }
}

fun HapticFeedback.tap() = performHapticFeedback(HapticFeedbackType.TextHandleMove)
fun HapticFeedback.confirm() = performHapticFeedback(HapticFeedbackType.LongPress)

fun <T> motionSpring(): SpringSpec<T> =
    spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)

@Composable
fun rememberPressScale(interactionSource: MutableInteractionSource): State<Float> {
    val pressed by interactionSource.collectIsPressedAsState()
    return animateFloatAsState(if (pressed) .98f else 1f, motionSpring(), label = "pressScale")
}

@Composable
fun Modifier.pressScale(interactionSource: MutableInteractionSource): Modifier {
    val scale by rememberPressScale(interactionSource)
    return graphicsLayer { scaleX = scale; scaleY = scale }
}
