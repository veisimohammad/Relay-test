package com.example.ui

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.LampUiState
import com.example.ui.components.ConnectionStatusBar
import com.example.ui.components.LampCard
import com.example.ui.components.RaspberryPiGuideSheet
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.theme.LocalPiLampColors

@Composable
fun LampControlScreen(
    uiState: LampUiState,
    strings: UiStrings,
    onToggleLamp: (Int) -> Unit,
    onTurnOffAll: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onSaveSettings: (host: String, portText: String) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onOpenGuide: () -> Unit,
    onCloseGuide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalPiLampColors.current
    val view = LocalView.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    // Slow breathing aurora drift for rich living background atmosphere
    val bgTransition = rememberInfiniteTransition(label = "bg_aurora_drift")
    val drift by bgTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "aurora_drift_offset",
    )

    // Smooth per-lamp ambient lighting spill on the background
    val glow1 by animateFloatAsState(
        targetValue = if (uiState.isConnected && uiState.lamps[1] == true) 1f else 0f,
        animationSpec = tween(520),
        label = "bg_glow_1",
    )
    val glow2 by animateFloatAsState(
        targetValue = if (uiState.isConnected && uiState.lamps[2] == true) 1f else 0f,
        animationSpec = tween(520),
        label = "bg_glow_2",
    )
    val glow3 by animateFloatAsState(
        targetValue = if (uiState.isConnected && uiState.lamps[3] == true) 1f else 0f,
        animationSpec = tween(520),
        label = "bg_glow_3",
    )
    val glow4 by animateFloatAsState(
        targetValue = if (uiState.isConnected && uiState.lamps[4] == true) 1f else 0f,
        animationSpec = tween(520),
        label = "bg_glow_4",
    )

    val controlsAlpha by animateFloatAsState(
        targetValue = if (uiState.isConnected) 1f else 0.54f,
        animationSpec = tween(durationMillis = 280),
        label = "all_off_alpha",
    )

    val hasActiveLamps = uiState.isConnected && uiState.activeLampCount > 0

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = extended.bgTop,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            // Full-bleed atmospheric background with gradient, breathing aurora orbs, dot matrix, and reactive lamp spill
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Base multi-stop gradient
                drawRect(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to extended.bgTop,
                            0.52f to extended.bgMid,
                            1.0f to extended.bgBottom,
                        ),
                    ),
                )

                // Ambient breathing aurora orbs
                val orb1Center = Offset(
                    x = w * (0.18f + 0.06f * drift),
                    y = h * (0.14f - 0.03f * drift),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(extended.orbPrimary, Color.Transparent),
                        center = orb1Center,
                        radius = w * 0.85f,
                    ),
                    radius = w * 0.85f,
                    center = orb1Center,
                )

                val orb2Center = Offset(
                    x = w * (0.86f - 0.05f * drift),
                    y = h * (0.82f + 0.04f * drift),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(extended.orbSecondary, Color.Transparent),
                        center = orb2Center,
                        radius = w * 0.80f,
                    ),
                    radius = w * 0.80f,
                    center = orb2Center,
                )

                val orb3Center = Offset(
                    x = w * (0.82f + 0.04f * drift),
                    y = h * (0.26f + 0.04f * drift),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(extended.orbAccent, Color.Transparent),
                        center = orb3Center,
                        radius = w * 0.65f,
                    ),
                    radius = w * 0.65f,
                    center = orb3Center,
                )

                // Subtle architectural micro-dot grid
                val step = 28.dp.toPx()
                val dotRadius = 1.dp.toPx()
                var y = step * 0.5f
                while (y < h) {
                    var x = step * 0.5f
                    while (x < w) {
                        drawCircle(
                            color = extended.gridDot,
                            radius = dotRadius,
                            center = Offset(x, y),
                        )
                        x += step
                    }
                    y += step
                }

                // Dynamic warm-amber light pool reacting to each illuminated lamp quadrant
                val leftX = if (isRtl) w * 0.72f else w * 0.28f
                val rightX = if (isRtl) w * 0.28f else w * 0.72f
                val topY = h * 0.37f
                val bottomY = h * 0.63f
                val spillRadius = w * 0.68f

                fun drawLampSpill(strength: Float, center: Offset) {
                    if (strength <= 0.01f) return
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                extended.ambientGlowTint.copy(
                                    alpha = extended.ambientGlowTint.alpha * strength,
                                ),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = spillRadius,
                        ),
                        radius = spillRadius,
                        center = center,
                    )
                }

                drawLampSpill(glow1, Offset(leftX, topY))
                drawLampSpill(glow2, Offset(rightX, topY))
                drawLampSpill(glow3, Offset(leftX, bottomY))
                drawLampSpill(glow4, Offset(rightX, bottomY))
            }

            // Main content column respecting safe drawing insets
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // 1. Top Connection Status Bar (tappable to open IP settings)
                ConnectionStatusBar(
                    status = uiState.connectionStatus,
                    host = uiState.settings.host,
                    port = uiState.settings.port,
                    strings = strings,
                    onClick = onOpenSettings,
                )

                // 2. Centered 2x2 Grid of 4 Large Lamp Buttons
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val spacing = 18.dp
                    val maxCardWidth = (maxWidth - spacing) / 2f
                    val maxCardHeight = (maxHeight - spacing) / 2f
                    val cardHeight = min(maxCardHeight, maxCardWidth * 1.24f).coerceAtLeast(148.dp)

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing),
                        ) {
                            LampCard(
                                lampId = 1,
                                isOn = uiState.lamps[1],
                                enabled = uiState.isConnected,
                                strings = strings,
                                onToggle = { onToggleLamp(1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cardHeight),
                            )
                            LampCard(
                                lampId = 2,
                                isOn = uiState.lamps[2],
                                enabled = uiState.isConnected,
                                strings = strings,
                                onToggle = { onToggleLamp(2) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cardHeight),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing),
                        ) {
                            LampCard(
                                lampId = 3,
                                isOn = uiState.lamps[3],
                                enabled = uiState.isConnected,
                                strings = strings,
                                onToggle = { onToggleLamp(3) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cardHeight),
                            )
                            LampCard(
                                lampId = 4,
                                isOn = uiState.lamps[4],
                                enabled = uiState.isConnected,
                                strings = strings,
                                onToggle = { onToggleLamp(4) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cardHeight),
                            )
                        }
                    }
                }

                // 3. Bottom Master "Turn off all" Button
                MasterPowerOffButton(
                    enabled = uiState.isConnected,
                    hasActiveLamps = hasActiveLamps,
                    activeCount = uiState.activeLampCount,
                    alpha = controlsAlpha,
                    strings = strings,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                        onTurnOffAll()
                    },
                )
            }
        }
    }

    if (uiState.isSettingsOpen) {
        SettingsBottomSheet(
            settings = uiState.settings,
            strings = strings,
            onDismiss = onCloseSettings,
            onSave = onSaveSettings,
            onLanguageChange = onLanguageChange,
            onOpenGuide = onOpenGuide,
        )
    }

    if (uiState.isGuideOpen) {
        RaspberryPiGuideSheet(
            strings = strings,
            onDismiss = onCloseGuide,
        )
    }
}

@Composable
private fun MasterPowerOffButton(
    enabled: Boolean,
    hasActiveLamps: Boolean,
    activeCount: Int,
    alpha: Float,
    strings: UiStrings,
    onClick: () -> Unit,
) {
    val extended = LocalPiLampColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "master_off_press_scale",
    )

    val buttonShape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                this.alpha = alpha
            }
            .shadow(
                elevation = if (hasActiveLamps) 16.dp else 10.dp,
                shape = buttonShape,
                ambientColor = if (hasActiveLamps) extended.lampOnEnd else extended.cardShadow,
                spotColor = if (hasActiveLamps) extended.lampOnEnd else extended.cardShadow,
            )
            .clip(buttonShape)
            .background(
                brush = if (hasActiveLamps) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            extended.masterActiveStart,
                            extended.masterActiveEnd,
                        ),
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            extended.lampOffTop,
                            extended.lampOffBottom,
                        ),
                    )
                },
            )
            .border(
                width = if (hasActiveLamps) 1.25.dp else 1.dp,
                brush = Brush.linearGradient(
                    colors = if (hasActiveLamps) {
                        listOf(extended.masterActiveBorder, extended.lampOffBorderBottom)
                    } else {
                        listOf(extended.lampOffBorderTop, extended.lampOffBorderBottom)
                    },
                ),
                shape = buttonShape,
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(color = extended.lampOnEnd),
                onClick = onClick,
            )
            .padding(horizontal = 16.dp)
            .testTag("turn_off_all_button"),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            // Tactile circular power medallion
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        brush = if (hasActiveLamps) {
                            Brush.linearGradient(
                                colors = listOf(extended.lampOnStart, extended.lampOnEnd),
                            )
                        } else {
                            Brush.verticalGradient(
                                colors = listOf(extended.lampOffIconBgTop, extended.lampOffIconBgBottom),
                            )
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = stringResource(R.string.cd_turn_off_all),
                    tint = if (hasActiveLamps) Color.White else extended.lampOffIcon,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = strings.turnOffAll,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )

            AnimatedVisibility(
                visible = hasActiveLamps,
                enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.8f),
                exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.8f),
            ) {
                Row {
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(extended.lampOnEnd.copy(alpha = 0.2f))
                            .border(0.75.dp, extended.lampOnStart.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = strings.activeCountLabel(activeCount),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
