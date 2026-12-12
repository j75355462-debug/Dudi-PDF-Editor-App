package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DudiRedContainer
import com.example.ui.theme.DudiRedPrimary

/**
 * Adds an ultra-smooth, responsive bouncy spring scale effect when a user presses or hovers over any component.
 * Makes every button, card, and interaction feel alive, snappy, and tactile.
 */
fun Modifier.bouncyTouch(
    onClick: () -> Unit,
    pressedScale: Float = 0.94f,
    hoverScale: Float = 1.02f,
    enabled: Boolean = true
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val targetScale = when {
        !enabled -> 1.0f
        isPressed -> pressedScale
        isHovered -> hoverScale
        else -> 1.0f
    }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "bouncyTouchScale"
    )

    this
        .scale(animatedScale)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Bouncy scale effect for standard Material3 Buttons using an external interactionSource.
 */
fun Modifier.bouncyButton(interactionSource: MutableInteractionSource): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val targetScale = when {
        isPressed -> 0.95f
        isHovered -> 1.02f
        else -> 1.0f
    }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "bouncyButtonScale"
    )

    this.scale(animatedScale)
}

/**
 * Animated shimmering gradient modifier for buttons or banners.
 */
fun Modifier.shimmerEffect(): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = -300f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    val shimmerColors = listOf(
        Color.White.copy(alpha = 0.0f),
        Color.White.copy(alpha = 0.35f),
        Color.White.copy(alpha = 0.0f)
    )

    this.drawBehind {
        val brush = Brush.linearGradient(
            colors = shimmerColors,
            start = Offset(translateAnim, 0f),
            end = Offset(translateAnim + 250f, size.height)
        )
        drawRect(brush = brush)
    }
}

/**
 * Magical pulsating border that catches the user's eye without being jarring.
 */
fun Modifier.magicalGlowBorder(
    colors: List<Color> = listOf(Color(0xFFE5322D), Color(0xFFF59E0B), Color(0xFFE5322D)),
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    strokeWidth: Float = 3f
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "glowBorder")
    val alpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    this.border(
        width = 1.5.dp,
        brush = Brush.linearGradient(colors.map { it.copy(alpha = alpha) }),
        shape = shape
    )
}

/**
 * Jaw-dropping, magical processing animation card shown whenever a file is converting.
 * Features an orbital spinning energy ring, floating sparkle icons, live animated status,
 * and 100% offline safety reassurance so the user is captivated while their document is crafted.
 */
@Composable
fun CarTireSpinner(rotation: Float, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(
        modifier = modifier
            .size(86.dp)
            .rotate(rotation)
    ) {
        val centerOffset = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f
        val tireWidth = radius * 0.28f
        val rimRadius = radius - tireWidth

        // 1. Draw outer tire (Black rubber)
        drawCircle(
            color = Color(0xFF1E293B),
            radius = radius,
            center = centerOffset
        )

        // 2. Draw tire treads (notches on the outer edge)
        val treadCount = 18
        for (i in 0 until treadCount) {
            val angleDeg = (i * (360f / treadCount))
            val angleRad = Math.toRadians(angleDeg.toDouble())
            val startX = centerOffset.x + (radius - 5.dp.toPx()) * Math.cos(angleRad).toFloat()
            val startY = centerOffset.y + (radius - 5.dp.toPx()) * Math.sin(angleRad).toFloat()
            val endX = centerOffset.x + radius * Math.cos(angleRad).toFloat()
            val endY = centerOffset.y + radius * Math.sin(angleRad).toFloat()

            drawLine(
                color = Color(0xFF475569),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 3.dp.toPx()
            )
        }

        // 3. Draw inner rim edge (Metallic silver)
        drawCircle(
            color = Color(0xFFE2E8F0),
            radius = rimRadius,
            center = centerOffset,
            style = Stroke(width = 3.dp.toPx())
        )

        // 4. Draw metal alloy inner hub
        drawCircle(
            color = Color(0xFF64748B),
            radius = rimRadius * 0.85f,
            center = centerOffset
        )

        // 5. Spokes (5 sport spokes like a premium alloy wheel!)
        val spokesCount = 5
        for (i in 0 until spokesCount) {
            val angleDeg = (i * (360f / spokesCount)) - 90f
            val angleRad = Math.toRadians(angleDeg.toDouble())
            val endX = centerOffset.x + (rimRadius * 0.8f) * Math.cos(angleRad).toFloat()
            val endY = centerOffset.y + (rimRadius * 0.8f) * Math.sin(angleRad).toFloat()

            drawLine(
                color = Color(0xFFF1F5F9),
                start = centerOffset,
                end = Offset(endX, endY),
                strokeWidth = 5.dp.toPx()
            )
        }

        // 6. Center hub cap
        drawCircle(
            color = Color(0xFF334155),
            radius = rimRadius * 0.25f,
            center = centerOffset
        )
        drawCircle(
            color = Color(0xFF1E293B),
            radius = rimRadius * 0.15f,
            center = centerOffset
        )
    }
}

/**
 * Jaw-dropping, magical processing animation card shown whenever a file is converting.
 * Features an orbital spinning energy ring, floating sparkle icons, live animated status,
 * and 100% offline safety reassurance so the user is captivated while their document is crafted.
 */
@Composable
fun MagicalProcessingCard(
    status: String,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "magicConversion")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitalRotation"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val sparkleAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkleAlpha"
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF0F172A) // Sleek luxury obsidian dark slate
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = modifier
            .fillMaxWidth()
            .magicalGlowBorder(
                colors = listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF38BDF8), Color(0xFFEF4444)),
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Animated Magic Orbital Spinner (Car Tire rotating)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(96.dp)
                    .scale(pulseScale)
            ) {
                CarTireSpinner(rotation = rotation)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Magic Status Header with Sparkles
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "✨ Jadui File Processing ✨",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = Color(0xFFF8FAFC)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = status.ifBlank { "Optimizing & processing on native CPU..." },
                fontSize = 12.5.sp,
                color = Color(0xFF94A3B8),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Shimmering Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF334155))
            ) {
                LinearProgressIndicator(
                    progress = { if (progress > 0f) progress else 0.7f },
                    color = DudiRedPrimary,
                    trackColor = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .shimmerEffect()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Safety Reassurance Pill
            Surface(
                color = Color(0xFF14532D).copy(alpha = 0.4f),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF16A34A).copy(alpha = 0.5f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "100% Offline • Phone RAM Safe • Zero Server Upload",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF86EFAC)
                    )
                }
            }
        }
    }
}
