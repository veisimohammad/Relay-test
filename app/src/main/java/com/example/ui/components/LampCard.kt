package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.UiStrings
import com.example.ui.theme.LocalPiLampColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LampCard(
    lampId: Int,
    /** Authoritative state from the server: true = ON, false = OFF, null = unknown yet. */
    isOn: Boolean?,
    enabled: Boolean,
    strings: UiStrings,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalPiLampColors.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val lampActive = isOn == true

    // Tactile spring press bounce
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "lamp_press_scale_$lampId",
    )

    // Smooth ON/OFF transition factor (0f = OFF, 1f = ON)
    val onProgress by animateFloatAsState(
        targetValue = if (lampActive) 1f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "lamp_on_progress_$lampId",
    )

    // Dim cleanly while disconnected while keeping crisp hardware detail readable
    val containerAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.54f,
        animationSpec = tween(durationMillis = 280),
        label = "lamp_enabled_alpha_$lampId",
    )

    // Slow gentle rotation for luminous sunburst rays when ON
    val rayTransition = rememberInfiniteTransition(label = "lamp_ray_spin_$lampId")
    val rayRotation by rayTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ray_rotation_$lampId",
    )

    val titleColor by animateColorAsState(
        targetValue = if (lampActive) extended.lampOnContent else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(durationMillis = 260),
        label = "lamp_title_color_$lampId",
    )

    val subtitleColor by animateColorAsState(
        targetValue = if (lampActive) extended.lampOnSubtle else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 260),
        label = "lamp_subtitle_color_$lampId",
    )

    val statusTextColor by animateColorAsState(
        targetValue = if (lampActive) extended.lampOnContent else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 260),
        label = "lamp_status_text_color_$lampId",
    )

    val statusBadgeColor by animateColorAsState(
        targetValue = if (lampActive) extended.lampOnBadgeBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        animationSpec = tween(durationMillis = 260),
        label = "lamp_status_badge_color_$lampId",
    )

    val ledColor by animateColorAsState(
        targetValue = if (lampActive) Color.White else extended.switchSlotOff,
        animationSpec = tween(durationMillis = 280),
        label = "lamp_led_color_$lampId",
    )

    val label = strings.lampLabel(lampId)
    val relayCaption = strings.relayLabel(lampId)
    val statusLabel = when (isOn) {
        true -> strings.lampOn
        false -> strings.lampOff
        null -> strings.lampUnknown
    }
    val accessibilityStatus = when (isOn) {
        true -> stringResource(R.string.cd_lamp_on)
        false -> stringResource(R.string.cd_lamp_off)
        null -> strings.lampUnknown
    }

    val cardShape = RoundedCornerShape(30.dp)
    val glowColor = extended.lampOnGlow
    val rayColor = extended.lampOnRay
    val specularColor = extended.lampOnSpecular

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = containerAlpha
            }
            // Multi-stop outer radial glow painted behind the card when ON
            .drawBehind {
                if (onProgress > 0.01f) {
                    val outerRadius = size.maxDimension * 0.90f
                    val innerRadius = size.maxDimension * 0.56f
                    val center = Offset(size.width * 0.5f, size.height * 0.52f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = glowColor.alpha * 0.95f * onProgress),
                                glowColor.copy(alpha = glowColor.alpha * 0.40f * onProgress),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = outerRadius,
                        ),
                        radius = outerRadius,
                        center = center,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                specularColor.copy(alpha = 0.35f * onProgress),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = innerRadius,
                        ),
                        radius = innerRadius,
                        center = center,
                    )
                }
            }
            .shadow(
                elevation = if (lampActive && enabled) 20.dp else 12.dp,
                shape = cardShape,
                ambientColor = if (lampActive) extended.lampOnEnd else extended.cardShadow,
                spotColor = if (lampActive) extended.lampOnEnd else extended.cardShadow,
            )
            .clip(cardShape)
            // OFF state: sculpted vertical neutral gradient for tactile hardware depth
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        extended.lampOffTop,
                        extended.lampOffBottom,
                    ),
                ),
            )
            .semantics {
                contentDescription = "$label, $accessibilityStatus"
            }
            .clickable(
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = ripple(
                    color = if (lampActive) Color.White else extended.lampOnEnd,
                ),
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    onToggle()
                },
            )
            .testTag("lamp_button_$lampId"),
    ) {
        // ON state: rich amber gradient (#ffb938 -> #ff8a00) + warm upper specular bloom
        if (onProgress > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(onProgress)
                    .background(
                        brush = Brush.linearGradient(
                            colorStops = arrayOf(
                                0.0f to extended.lampOnStart,
                                0.55f to extended.lampOnEnd,
                                1.0f to extended.lampOnRichEdge,
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                        ),
                    )
                    .drawBehind {
                        // Soft internal top-center sunbloom highlight
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.32f),
                                    specularColor.copy(alpha = 0.14f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.5f, size.height * 0.42f),
                                radius = size.maxDimension * 0.58f,
                            ),
                            radius = size.maxDimension * 0.58f,
                            center = Offset(size.width * 0.5f, size.height * 0.42f),
                        )
                    },
            )
        }

        // Sculpted diagonal bevel border (bright specular top edge -> subtle bottom edge)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = if (lampActive) 1.5.dp else 1.dp,
                    brush = Brush.linearGradient(
                        colors = if (lampActive) {
                            listOf(extended.lampOnBorderTop, extended.lampOnBorderBottom)
                        } else {
                            listOf(extended.lampOffBorderTop, extended.lampOffBorderBottom)
                        },
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                    ),
                    shape = cardShape,
                )
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top row: sleek status pill + hardware LED dot
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(statusBadgeColor)
                            .border(
                                width = 0.75.dp,
                                color = if (lampActive) {
                                    Color.White.copy(alpha = 0.35f)
                                } else {
                                    extended.lampOffBorderBottom.copy(alpha = 0.55f)
                                },
                                shape = RoundedCornerShape(50),
                            )
                            .padding(horizontal = 10.dp, vertical = 3.5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                            ),
                            color = statusTextColor,
                        )
                    }

                    // Mini glowing power LED
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .drawBehind {
                                if (onProgress > 0.01f) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.75f * onProgress),
                                                Color.Transparent,
                                            ),
                                        ),
                                        radius = size.minDimension * 0.9f,
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ledColor),
                        )
                    }
                }

                // Centerpiece: luminous lightbulb emblem with rotating sunburst rays & concentric ring
                Box(
                    modifier = Modifier.size(92.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val baseRadius = size.minDimension * 0.34f

                        // Subtle outer orbit ring (always crisp; brighter when ON)
                        drawCircle(
                            color = if (lampActive) {
                                Color.White.copy(alpha = 0.28f * onProgress)
                            } else {
                                extended.lampOffBorderBottom.copy(alpha = 0.55f)
                            },
                            radius = size.minDimension * 0.43f,
                            center = center,
                            style = Stroke(width = if (lampActive) 1.5.dp.toPx() else 1.dp.toPx()),
                        )

                        // Animated sunburst rays around the glowing halo when ON
                        if (onProgress > 0.02f) {
                            val rayCount = 8
                            val innerR = baseRadius + 6.dp.toPx()
                            val rayLen = 7.dp.toPx() * onProgress
                            val rotRad = rayRotation * PI / 180.0
                            for (i in 0 until rayCount) {
                                val angle = rotRad + i * (2.0 * PI / rayCount)
                                val cosA = cos(angle).toFloat()
                                val sinA = sin(angle).toFloat()
                                val start = Offset(
                                    x = center.x + cosA * innerR,
                                    y = center.y + sinA * innerR,
                                )
                                val end = Offset(
                                    x = center.x + cosA * (innerR + rayLen),
                                    y = center.y + sinA * (innerR + rayLen),
                                )
                                drawLine(
                                    color = rayColor.copy(alpha = rayColor.alpha * onProgress),
                                    start = start,
                                    end = end,
                                    strokeWidth = 2.4.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                        }
                    }

                    // Pillowed circular icon disc
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(
                                brush = if (lampActive) {
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.42f),
                                            Color.White.copy(alpha = 0.16f),
                                        ),
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            extended.lampOffIconBgTop,
                                            extended.lampOffIconBgBottom,
                                        ),
                                    )
                                },
                            )
                            .border(
                                width = 1.dp,
                                color = if (lampActive) {
                                    Color.White.copy(alpha = 0.45f)
                                } else {
                                    extended.lampOffBorderTop.copy(alpha = 0.65f)
                                },
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        AnimatedContent(
                            targetState = lampActive,
                            transitionSpec = {
                                (fadeIn(tween(240)) + scaleIn(initialScale = 0.78f, animationSpec = tween(240)))
                                    .togetherWith(
                                        fadeOut(tween(180)) + scaleOut(targetScale = 0.84f, animationSpec = tween(180)),
                                    )
                            },
                            label = "lamp_icon_anim_$lampId",
                        ) { active ->
                            Icon(
                                imageVector = if (active) Icons.Filled.Lightbulb else Icons.Outlined.Lightbulb,
                                contentDescription = null,
                                tint = if (active) extended.lampOnContent else extended.lampOffIcon,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }
                }

                // Bottom section: bold title + subtle relay channel + sleek indicator bar
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        ),
                        color = titleColor,
                    )
                    Text(
                        text = relayCaption,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                        ),
                        color = subtitleColor,
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    // Hardware smart-switch bottom light bar
                    Box(
                        modifier = Modifier
                            .width(if (lampActive) 40.dp else 26.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (lampActive) {
                                    Color.White.copy(alpha = 0.90f)
                                } else {
                                    extended.switchSlotOff
                                },
                            ),
                    )
                }
            }
        }
    }
}
