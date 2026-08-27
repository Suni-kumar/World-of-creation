package com.sepfol.app.ui.flashcards.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.FlashCard
import com.sepfol.app.ui.components.TagPill
import com.sepfol.app.ui.flashcards.theme.getDeckPalette
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXL
import com.sepfol.app.ui.theme.SpacingXS

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Flashcard3DStage(
    card: FlashCard,
    paletteIndex: Int,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    modifier: Modifier = Modifier,
    onRemoveTag: ((String) -> Unit)? = null
) {
    val density = LocalDensity.current.density
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "card_flip_rotation"
    )

    val palette = remember(paletteIndex) { getDeckPalette(paletteIndex) }
    val isDark = SepFolTheme.colors.isDark
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 360.dp, max = 500.dp)
            .padding(horizontal = SpacingM, vertical = SpacingS)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onFlip() }
            .testTag("flashcard_3d_stage"),
        contentAlignment = Alignment.Center
    ) {
        if (rotation <= 90f) {
            // FRONT FACE: Question / Concept
            CardFrontFace(
                card = card,
                palettePrimary = palette.primaryColor,
                isDark = isDark
            )
        } else {
            // BACK FACE: Explanation / Answer
            // Counter-rotate using scaleX(-1f) to prevent mirrored text
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { scaleX = -1f }
            ) {
                CardBackFace(
                    card = card,
                    isDark = isDark,
                    onRemoveTag = onRemoveTag
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CardFrontFace(
    card: FlashCard,
    palettePrimary: Color,
    isDark: Boolean
) {
    val cardShape = RoundedCornerShape(24.dp)
    val bgGradient = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF1E293B).copy(alpha = 0.95f),
                Color(0xFF0F172A).copy(alpha = 0.98f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFF8FAFC)
            )
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .shadow(
                elevation = if (isDark) 16.dp else 8.dp,
                shape = cardShape,
                ambientColor = palettePrimary.copy(alpha = 0.35f),
                spotColor = palettePrimary.copy(alpha = 0.45f)
            )
            .border(
                width = 1.5.dp,
                color = palettePrimary.copy(alpha = 0.45f),
                shape = cardShape
            ),
        shape = cardShape,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgGradient)
                .padding(SpacingXL)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Eyebrow & Status Row
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(palettePrimary)
                            )
                            Spacer(modifier = Modifier.width(SpacingXS))
                            Text(
                                text = "QUESTION / CONCEPT",
                                color = palettePrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            )
                        }

                        if (card.isMastered) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(SepFolTheme.dimensions.radiusFull))
                                    .background(Color(0xFF10B981).copy(alpha = 0.18f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Mastered",
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Mastered",
                                    color = Color(0xFF10B981),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Smart Tag Pills
                    if (card.tags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(SpacingS))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            card.tags.forEach { tag ->
                                TagPill(tag = tag)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SpacingL))

                // Question Text (Centered, Large Typography)
                Text(
                    text = card.question,
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 28.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingS)
                        .testTag("flashcard_question_text")
                )

                Spacer(modifier = Modifier.height(SpacingL))

                // Bottom Flip Hint Prompt
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(RadiusL))
                        .background(SepFolTheme.colors.glassFill)
                        .padding(vertical = 8.dp, horizontal = SpacingM)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RotateRight,
                        contentDescription = null,
                        tint = SepFolTheme.colors.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tap card to reveal answer",
                        color = SepFolTheme.colors.textMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CardBackFace(
    card: FlashCard,
    isDark: Boolean,
    onRemoveTag: ((String) -> Unit)?
) {
    val emeraldAccent = Color(0xFF10B981)
    val cardShape = RoundedCornerShape(24.dp)
    val bgGradient = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF064E3B).copy(alpha = 0.40f),
                Color(0xFF0F172A).copy(alpha = 0.98f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFECFDF5),
                Color(0xFFFFFFFF)
            )
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .shadow(
                elevation = if (isDark) 16.dp else 8.dp,
                shape = cardShape,
                ambientColor = emeraldAccent.copy(alpha = 0.35f),
                spotColor = emeraldAccent.copy(alpha = 0.45f)
            )
            .border(
                width = 1.5.dp,
                color = emeraldAccent.copy(alpha = 0.50f),
                shape = cardShape
            ),
        shape = cardShape,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgGradient)
                .padding(SpacingXL)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Eyebrow
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(emeraldAccent)
                            )
                            Spacer(modifier = Modifier.width(SpacingXS))
                            Text(
                                text = "EXPLANATION / ANSWER",
                                color = emeraldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            )
                        }

                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = emeraldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Attached Tags with removal option
                    if (card.tags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(SpacingS))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            card.tags.forEach { tag ->
                                TagPill(
                                    tag = tag,
                                    onRemoveClick = if (onRemoveTag != null) { { onRemoveTag(tag) } } else null
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SpacingL))

                // Answer Text
                Text(
                    text = card.answer,
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 26.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingS)
                        .testTag("flashcard_answer_text")
                )

                Spacer(modifier = Modifier.height(SpacingL))

                // Flip Back Prompt
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(RadiusL))
                        .background(emeraldAccent.copy(alpha = 0.12f))
                        .padding(vertical = 8.dp, horizontal = SpacingM)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flip,
                        contentDescription = null,
                        tint = emeraldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tap to flip back to question",
                        color = emeraldAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
