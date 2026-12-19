package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BerryAccent
import com.example.ui.theme.GrapeFun
import com.example.ui.theme.LemonDeep
import com.example.ui.theme.LemonStar
import com.example.ui.theme.MangoPrimary
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SkyTertiary
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ToyBackground(
    darkMode: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val bgTop = if (darkMode) Color(0xFF1F1B2E) else Color(0xFFFFF8EE)
    val bgBottom = if (darkMode) Color(0xFF28213D) else Color(0xFFFFF0DB)
    val dotColor1 = if (darkMode) Color(0x18FFD166) else Color(0x28FFD166)
    val dotColor2 = if (darkMode) Color(0x162EC4B6) else Color(0x202EC4B6)
    val dotColor3 = if (darkMode) Color(0x16FF5D73) else Color(0x1AFF5D73)
    val dotColor4 = if (darkMode) Color(0x164D96FF) else Color(0x1E4D96FF)

    val drift by rememberInfiniteTransition(label = "bgDrift").animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgDriftValue"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(bgTop, bgBottom)
                    )
                )
                drawCircle(
                    color = dotColor1,
                    radius = size.minDimension * 0.34f,
                    center = Offset(size.width * 0.12f, size.height * 0.08f + drift * 2f)
                )
                drawCircle(
                    color = dotColor2,
                    radius = size.minDimension * 0.28f,
                    center = Offset(size.width * 0.92f, size.height * 0.18f - drift * 2f)
                )
                drawCircle(
                    color = dotColor3,
                    radius = size.minDimension * 0.24f,
                    center = Offset(size.width * 0.08f, size.height * 0.78f - drift * 1.5f)
                )
                drawCircle(
                    color = dotColor4,
                    radius = size.minDimension * 0.30f,
                    center = Offset(size.width * 0.95f, size.height * 0.88f + drift * 1.5f)
                )
            }
    ) {
        content()
    }
}

@Composable
fun ToyKeyButton(
    text: String,
    containerColor: Color,
    lipColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "toy_key_$text",
    fontSize: TextUnit = 26.sp,
    cornerRadius: Dp = 22.dp,
    lipHeight: Dp = 5.dp,
    enabled: Boolean = true,
    contentDescriptionText: String? = null,
    leadingEmoji: String? = null
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val topOffset by animateDpAsState(
        targetValue = if (isPressed) lipHeight else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.65f),
        label = "keyPressOffset"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "keyScale"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .testTag(testTag)
            .semantics {
                if (contentDescriptionText != null) contentDescription = contentDescriptionText
            }
    ) {
        // Bottom 3D toy block lip
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = lipHeight)
                .clip(shape)
                .background(if (enabled) lipColor else lipColor.copy(alpha = 0.4f))
        )
        // Top tactile face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = lipHeight)
                .offset(y = topOffset)
                .clip(shape)
                .background(if (enabled) containerColor else containerColor.copy(alpha = 0.5f))
                .border(
                    width = 1.5.dp,
                    color = Color.White.copy(alpha = 0.35f),
                    shape = shape
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.4f))
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (leadingEmoji != null) {
                    Text(text = leadingEmoji, fontSize = (fontSize.value * 0.78f).sp)
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = fontSize,
                        fontWeight = FontWeight.Bold
                    ),
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun StarCounterPill(
    stars: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val popScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "starPillScale"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = LemonStar,
        border = BorderStroke(2.dp, LemonDeep.copy(alpha = 0.45f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(popScale)
            .testTag("star_counter_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Earned stars",
                tint = Color(0xFF7A4E00),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stars.toString(),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF5A3700)
            )
        }
    }
}

@Composable
fun BuddyToken(
    emoji: String,
    accentColor: Color,
    softColor: Color,
    countBadge: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    faded: Boolean = false,
    tokenSize: Dp = 44.dp
) {
    val haptic = LocalHapticFeedback.current
    val bounce = remember { Animatable(1f) }
    val counted = countBadge != null

    LaunchedEffect(countBadge) {
        if (countBadge != null) {
            bounce.snapTo(1.28f)
            bounce.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(bounce.value)
            .alpha(if (faded) 0.42f else 1f)
            .clip(CircleShape)
            .clickable(
                indication = ripple(bounded = false, radius = tokenSize * 0.6f),
                interactionSource = remember { MutableInteractionSource() }
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .semantics {
                contentDescription = if (faded) "Taken away buddy" else "Tap to count buddy"
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(tokenSize)
                .clip(CircleShape)
                .background(if (counted) accentColor.copy(alpha = 0.25f) else softColor)
                .border(
                    width = if (counted) 2.5.dp else 1.5.dp,
                    color = if (counted) accentColor else accentColor.copy(alpha = 0.35f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emoji,
                fontSize = (tokenSize.value * 0.56f).sp
            )
            if (faded) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = BerryAccent,
                    modifier = Modifier.size(tokenSize * 0.68f)
                )
            }
        }
        if (countBadge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(accentColor)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = countBadge.toString(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    lineHeight = 10.sp
                )
            }
        }
    }
}

private data class ConfettiParticle(
    val angle: Float,
    val speed: Float,
    val radius: Float,
    val color: Color,
    val spinSpeed: Float,
    val isRect: Boolean
)

@Composable
fun ConfettiBurstOverlay(
    triggerNonce: Int,
    modifier: Modifier = Modifier
) {
    if (triggerNonce == 0) return

    val progress = remember(triggerNonce) { Animatable(0f) }
    val particles = remember(triggerNonce) {
        val palette = listOf(MangoPrimary, MintSecondary, BerryAccent, SkyTertiary, LemonStar, GrapeFun)
        val rng = Random(triggerNonce * 1337)
        List(30) {
            ConfettiParticle(
                angle = rng.nextFloat() * 360f,
                speed = 0.32f + rng.nextFloat() * 0.65f,
                radius = 5f + rng.nextFloat() * 7f,
                color = palette[rng.nextInt(palette.size)],
                spinSpeed = (rng.nextFloat() - 0.5f) * 360f,
                isRect = rng.nextBoolean()
            )
        }
    }

    LaunchedEffect(triggerNonce) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1050, easing = LinearEasing)
        )
    }

    if (progress.value < 0.99f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            val cx = size.width / 2f
            val cy = size.height * 0.42f
            val maxDist = size.minDimension * 0.68f
            val alpha = (1f - t * t).coerceIn(0f, 1f)

            for (p in particles) {
                val rad = Math.toRadians(p.angle.toDouble())
                val dist = maxDist * p.speed * t
                val gravity = 150f * t * t
                val x = cx + (cos(rad) * dist).toFloat()
                val y = cy + (sin(rad) * dist).toFloat() + gravity - 70f * t

                rotate(degrees = p.spinSpeed * t, pivot = Offset(x, y)) {
                    if (p.isRect) {
                        drawRoundRect(
                            color = p.color.copy(alpha = alpha),
                            topLeft = Offset(x - p.radius, y - p.radius * 0.55f),
                            size = Size(p.radius * 2f, p.radius * 1.1f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                    } else {
                        drawCircle(
                            color = p.color.copy(alpha = alpha),
                            radius = p.radius,
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }
    }
}

fun drawStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float): Path {
    val path = Path()
    for (i in 0 until 10) {
        val angle = Math.toRadians((i * 36.0) - 90.0)
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + (cos(angle) * r).toFloat()
        val y = cy + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
