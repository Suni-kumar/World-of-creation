package com.sepfol.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.TimerMode
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun FloatingTimerWidget(
    isTimerRunning: Boolean,
    elapsedSeconds: Int,
    timerMode: TimerMode,
    targetSeconds: Int,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSetMode: (TimerMode) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val minutes = elapsedSeconds / 60
    val seconds = elapsedSeconds % 60
    val timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

    val progress = when (timerMode) {
        TimerMode.STOPWATCH -> (elapsedSeconds % 60) / 60f
        TimerMode.POMODORO -> if (targetSeconds > 0) 1f - (elapsedSeconds.toFloat() / targetSeconds.toFloat()) else 0f
    }

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .testTag("floating_timer_widget")
    ) {
        if (!isExpanded) {
            // Minimized Floating Pill
            GlassCard(
                modifier = Modifier
                    .clip(RoundedCornerShape(SepFolTheme.dimensions.radiusFull))
                    .clickable { isExpanded = true }
                    .testTag("timer_minimized_pill"),
                backgroundColor = if (isTimerRunning) SepFolTheme.colors.primary.copy(alpha = 0.25f) else SepFolTheme.colors.surface.copy(alpha = 0.90f),
                borderColor = if (isTimerRunning) SepFolTheme.colors.primary else SepFolTheme.colors.glassBorder,
                contentPadding = SpacingS
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SpacingS)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(24.dp),
                            color = SepFolTheme.colors.primary,
                            strokeWidth = 2.5.dp,
                            trackColor = SepFolTheme.colors.glassBorder
                        )
                        Icon(
                            imageVector = if (isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Toggle Timer",
                            tint = if (isTimerRunning) SepFolTheme.colors.primary else SepFolTheme.colors.textSecondary,
                            modifier = Modifier
                                .size(12.dp)
                                .clickable { onToggleTimer() }
                        )
                    }

                    Text(
                        text = timeFormatted,
                        color = SepFolTheme.colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Expand Timer",
                        tint = SepFolTheme.colors.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else {
            // Expanded Floating Card
            GlassCard(
                modifier = Modifier
                    .width(260.dp)
                    .testTag("timer_expanded_card"),
                backgroundColor = SepFolTheme.colors.surface.copy(alpha = 0.96f),
                borderColor = SepFolTheme.colors.primary.copy(alpha = 0.50f),
                contentPadding = SpacingM
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (timerMode == TimerMode.POMODORO) Icons.Rounded.HourglassBottom else Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = SepFolTheme.colors.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(SpacingXS))
                            Text(
                                text = if (timerMode == TimerMode.POMODORO) "Pomodoro Focus" else "Study Stopwatch",
                                color = SepFolTheme.colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { isExpanded = false },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Collapse",
                                    tint = SepFolTheme.colors.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = SepFolTheme.colors.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(SpacingS))

                    // Mode Selector Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SpacingXS)
                    ) {
                        FilterChip(
                            selected = timerMode == TimerMode.STOPWATCH,
                            onClick = { onSetMode(TimerMode.STOPWATCH) },
                            label = { Text("Stopwatch", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SepFolTheme.colors.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                        FilterChip(
                            selected = timerMode == TimerMode.POMODORO,
                            onClick = { onSetMode(TimerMode.POMODORO) },
                            label = { Text("25m Pomodoro", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SepFolTheme.colors.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(SpacingM))

                    // Main Countdown Display & Circular Dial
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.size(72.dp),
                                color = SepFolTheme.colors.primary,
                                strokeWidth = 5.dp,
                                trackColor = SepFolTheme.colors.glassBorder
                            )
                            Text(
                                text = timeFormatted,
                                color = SepFolTheme.colors.textPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(SpacingM))

                    // Action Controls: Play/Pause, Reset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onResetTimer,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SepFolTheme.colors.glassFill)
                                .testTag("timer_reset_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset Timer",
                                tint = SepFolTheme.colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = onToggleTimer,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SepFolTheme.colors.primary)
                                .testTag("timer_toggle_btn")
                        ) {
                            Icon(
                                imageVector = if (isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isTimerRunning) "Pause" else "Start",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
