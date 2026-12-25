package com.aelokia.music.ui.common

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin
import androidx.compose.ui.unit.toIntSize
import androidx.compose.ui.unit.toSize
import androidx.core.splashscreen.SplashScreenViewProvider
import com.aelokia.music.R
import com.aelokia.music.data.local.AppIcon
import kotlinx.coroutines.delay

@Stable
private class LaunchBrandState(val visible: MutableState<Boolean>) {
    var targetBounds by mutableStateOf<Rect?>(null)
}

private val LocalLaunchBrand = staticCompositionLocalOf<LaunchBrandState?> { null }

@Composable
internal fun launchBrandVisible(): Boolean = LocalLaunchBrand.current?.visible?.value == true

@Composable
private fun AelokiaLogo(modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(R.drawable.ic_launcher_logo),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
    )
}

@Composable
internal fun AelokiaBrand() {
    val launch = LocalLaunchBrand.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.semantics(mergeDescendants = true) { heading() },
    ) {
        AelokiaLogo(
            Modifier.size(36.dp)
                .onGloballyPositioned {
                    launch?.targetBounds = Rect(it.positionInWindow(), it.size.toSize())
                }
                .graphicsLayer { alpha = if (launch?.visible?.value == true) 0f else 1f },
        )
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 28.sp,
                lineHeight = 36.sp,
                letterSpacing = (-0.5).sp,
            ),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

// Engineering credit shown under the launch emblem (brand copy, not user-facing
// translatable text). Wording and the gold alias follow the owner's reference.
private const val LAUNCH_CREDIT_EYEBROW = "ENGINEERED BY"
private const val LAUNCH_CREDIT_NAME = "ARK DURRANI"
private const val LAUNCH_CREDIT_ROLE = "DEVELOPER PATHAN"
private val LaunchCreditGold = Color(0xFFD9A441)

private const val MorphDuration = 300
private const val FlightDuration = 650
private val MorphEnd = MorphDuration.toFloat() / (MorphDuration + FlightDuration)

// Entrance choreography. The emblem starts at exactly the system-splash
// geometry (seamless handoff), breathes up by EmblemBloomAmplitude and back,
// while the credit lines rise into place over staggered windows — so the
// whole brand block visibly animates in before the exit morph begins.
private const val EntranceDuration = 600
private const val EmblemBloomAmplitude = 0.06f

private fun staggerFraction(progress: Float, start: Float, end: Float): Float =
    ((progress - start) / (end - start)).coerceIn(0f, 1f)

private fun Modifier.creditRise(fraction: Float, slideDp: Float = 12f): Modifier = graphicsLayer {
    alpha = fraction
    translationY = (1f - fraction) * slideDp.dp.toPx()
}

private fun morphFraction(progress: Float) =
    FastOutSlowInEasing.transform((progress / MorphEnd).coerceIn(0f, 1f))

private fun flightFraction(progress: Float) =
    FastOutSlowInEasing.transform(((progress - MorphEnd) / (1f - MorphEnd)).coerceIn(0f, 1f))

@Composable
internal fun LaunchBrandHost(
    splash: SplashScreenViewProvider?,
    appIcon: AppIcon,
    hasHeader: Boolean,
    content: @Composable () -> Unit,
) {
    val visible = rememberSaveable { mutableStateOf(true) }
    val launch = remember { LaunchBrandState(visible) }
    val progress = remember { Animatable(0f) }
    val entrance = remember { Animatable(0f) }
    val background = MaterialTheme.colorScheme.background
    val splashBackground = colorResource(R.color.splash_background)
    val iconBackground = colorResource(appIcon.backgroundRes)
    val iconForeground = colorResource(appIcon.foregroundRes)
    val headerForeground = MaterialTheme.colorScheme.onSurface
    val glyph = painterResource(appIcon.logoRes)
    val glyphLayer = rememberGraphicsLayer()
    val viewportScale = if (Build.VERSION.SDK_INT >= 31) 1.5f else 1f
    val splashIconSize = dimensionResource(androidx.core.splashscreen.R.dimen.splashscreen_icon_size_no_background)
    val initialGlyphSize = with(LocalDensity.current) { splashIconSize.toPx() * viewportScale / 2f }
    val home by rememberUpdatedState(hasHeader)
    var landOnHeader by remember { mutableStateOf(false) }
    var sourceBounds by remember { mutableStateOf<Rect?>(null) }
    var initialBounds by remember { mutableStateOf<Rect?>(null) }

    DisposableEffect(splash, visible.value) {
        val provider = splash
        val view = provider?.view
        if (provider != null && visible.value && progress.value == 0f) {
            val icon = provider.iconView
            if (icon.width > 0 && icon.height > 0) {
                val location = IntArray(2)
                icon.getLocationInWindow(location)
                // Android 12+ expands a nonadaptive splash vector by 1.5 before masking.
                val width = icon.width * viewportScale * icon.scaleX
                val height = icon.height * viewportScale * icon.scaleY
                val center = Offset(
                    location[0] + icon.width * icon.scaleX / 2f,
                    location[1] + icon.height * icon.scaleY / 2f,
                )
                // ic_splash_logo puts the header glyph in the middle half of its viewport.
                initialBounds = Rect(
                    center - Offset(width / 4f, height / 4f),
                    Size(width / 2f, height / 2f),
                )
            }
        }
        // Hand off after Compose draws the measured artwork, independently of its frame clock.
        val remove = Runnable { provider?.remove() }
        val prepare = Runnable { view?.postOnAnimation(remove) }
        if (visible.value && progress.value == 0f) view?.postOnAnimation(prepare) else provider?.remove()
        onDispose {
            view?.removeCallbacks(prepare)
            view?.removeCallbacks(remove)
            provider?.remove()
        }
    }
    // Entrance runs as the brand first appears, strictly before the exit
    // morph (750 ms hold), so the sequence reads as launch → settle → fly.
    LaunchedEffect(Unit) {
        if (!visible.value) return@LaunchedEffect
        withFrameNanos { }
        entrance.animateTo(1f, tween(EntranceDuration, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        if (!visible.value) return@LaunchedEffect
        try {
            withFrameNanos { }
            // Hold the settled brand moment so the complete cold-start sequence
            // (system splash → entrance → hold → morph) lands in the 3-5s
            // window without ever delaying a launch that is ready sooner.
            delay(1_400)
            // A restored tab or deep link may never place the Home logo. Launch must still finish.
            landOnHeader = home && launch.targetBounds != null
            progress.animateTo(1f, tween(MorphDuration + FlightDuration, easing = LinearEasing))
        } finally {
            visible.value = false
        }
    }

    CompositionLocalProvider(LocalLaunchBrand provides launch) {
        Box(Modifier.fillMaxSize()) {
            content()
            if (visible.value) {
                Box(
                    Modifier.fillMaxSize()
                        .drawBehind {
                            drawRect(
                                lerp(splashBackground, background, morphFraction(progress.value)),
                                alpha = 1f - flightFraction(progress.value),
                            )
                        }
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) awaitPointerEvent().changes.forEach { it.consume() }
                            }
                        },
                ) {
                    // Keep the source measurement outside the layers that move the artwork.
                    Box(
                        Modifier.align(Alignment.Center).size(192.dp).onGloballyPositioned {
                            val bounds = Rect(it.positionInWindow(), it.size.toSize())
                            sourceBounds = Rect(
                                bounds.center - Offset(bounds.width / 4f, bounds.height / 4f),
                                bounds.size / 2f,
                            )
                            // Warm starts may have no system splash view to measure.
                            if (initialBounds == null) {
                                initialBounds = Rect(
                                    bounds.center - Offset(initialGlyphSize / 2f, initialGlyphSize / 2f),
                                    Size(initialGlyphSize, initialGlyphSize),
                                )
                            }
                        },
                    ) {
                        Box(
                            Modifier.matchParentSize().graphicsLayer {
                                val source = sourceBounds
                                val initial = initialBounds ?: source
                                // Seamless handoff: the bloom starts at 1.0 (the
                                // exact system-splash geometry), grows to 1.06 and
                                // settles back as the launch brand appears.
                                val bloom = 1f + EmblemBloomAmplitude * sin(PI.toFloat() * entrance.value)
                                if (source != null && initial != null) {
                                    translationX = initial.center.x - source.center.x
                                    translationY = initial.center.y - source.center.y
                                    scaleX = initial.width / source.width * bloom
                                    scaleY = initial.height / source.height * bloom
                                } else {
                                    scaleX = bloom
                                    scaleY = bloom
                                }
                                alpha = 1f - morphFraction(progress.value)
                            }.drawBehind {
                                // Match the circle in the system splash during the handoff.
                                drawCircle(
                                    iconBackground,
                                    radius = size.minDimension * 31f / 108f,
                                )
                            },
                        )
                        Box(
                            Modifier.fillMaxSize().graphicsLayer {
                                // The glyph occupies half the square viewport even before first layout.
                                val bloom = 1f + EmblemBloomAmplitude * sin(PI.toFloat() * entrance.value)
                                scaleX = 0.5f * bloom
                                scaleY = 0.5f * bloom
                                val fraction = flightFraction(progress.value)
                                val source = sourceBounds
                                val initial = initialBounds ?: source
                                val target = launch.targetBounds
                                if (source != null && initial != null) {
                                    translationX = initial.center.x - source.center.x
                                    translationY = initial.center.y - source.center.y
                                    scaleX = initial.width / size.width * bloom
                                    scaleY = initial.height / size.height * bloom
                                    if (landOnHeader && target != null) {
                                        translationX += (target.center.x - initial.center.x) * fraction
                                        translationY += (target.center.y - initial.center.y) * fraction
                                        scaleX += (target.width - initial.width) / size.width * fraction
                                        scaleY += (target.height - initial.height) / size.height * fraction
                                    } else {
                                        alpha = 1f - fraction
                                    }
                                }
                            }.drawWithCache {
                                glyphLayer.record(this, layoutDirection, size.toIntSize()) {
                                    with(glyph) { draw(size) }
                                }
                                onDrawBehind {
                                    glyphLayer.colorFilter = ColorFilter.tint(
                                        lerp(iconForeground, headerForeground, morphFraction(progress.value)),
                                    )
                                    drawLayer(glyphLayer)
                                }
                            },
                        )
                    }

                    // Premium engineering credit below the launch emblem. The
                    // lines rise into place in a stagger (synced with the
                    // emblem bloom) and fade out with the morph so they never
                    // linger into the app UI. The offset keeps a full
                    // emblem-height of breathing room between the logo and the
                    // text so the composition reads as one balanced block.
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = 108.dp)
                            .graphicsLayer { alpha = 1f - morphFraction(progress.value) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val eyebrowIn = staggerFraction(entrance.value, 0.05f, 0.50f)
                        val nameIn = staggerFraction(entrance.value, 0.18f, 0.62f)
                        val roleIn = staggerFraction(entrance.value, 0.34f, 0.80f)
                        Text(
                            text = LAUNCH_CREDIT_EYEBROW,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                letterSpacing = 3.5.sp,
                            ),
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.55f),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.creditRise(eyebrowIn),
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = LAUNCH_CREDIT_NAME,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 21.sp,
                                lineHeight = 26.sp,
                                letterSpacing = 2.5.sp,
                            ),
                            fontWeight = FontWeight.Bold,
                            // Matches the emblem tint so the name follows the
                            // chosen app-icon variant (default/white/black/desktop).
                            color = iconForeground,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.creditRise(nameIn, slideDp = 14f),
                        )
                        Spacer(Modifier.height(9.dp))
                        // Hairline gold accent separating the name from the role.
                        Box(
                            Modifier
                                .width(26.dp)
                                .height(1.dp)
                                .background(LaunchCreditGold.copy(alpha = 0.55f))
                                .graphicsLayer {
                                    alpha = roleIn
                                    scaleX = roleIn
                                },
                        )
                        Spacer(Modifier.height(9.dp))
                        Text(
                            text = LAUNCH_CREDIT_ROLE,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                letterSpacing = 3.sp,
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = LaunchCreditGold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.creditRise(roleIn, slideDp = 10f),
                        )
                    }
                }
            }
        }
    }
}
