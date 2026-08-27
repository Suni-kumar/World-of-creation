package com.sepfol.app.ui.flashcards

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CrisisAlert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.TagAnalyticsResult
import com.sepfol.app.domain.model.TagMasteryStat
import com.sepfol.app.ui.components.GlassCard
import com.sepfol.app.ui.components.TagPill
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.RadiusS
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXL
import com.sepfol.app.ui.theme.SpacingXS
import com.sepfol.app.ui.theme.SpacingXXS

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TagAnalyticsModal(
    tagAnalytics: TagAnalyticsResult,
    onDismiss: () -> Unit,
    onPracticeTag: (String) -> Unit,
    onDrillWeakTags: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = SepFolTheme.colors.isDark
    val weakTags = tagAnalytics.tagStats.filter { it.isWeakArea }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SepFolTheme.colors.surface,
        shape = RoundedCornerShape(topStart = RadiusL, topEnd = RadiusL),
        modifier = modifier.testTag("tag_analytics_modal")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingL)
                .padding(bottom = SpacingXL)
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(RadiusM))
                            .background(SepFolTheme.colors.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrackChanges,
                            contentDescription = null,
                            tint = SepFolTheme.colors.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(SpacingS))
                    Column {
                        Text(
                            text = "Smart Tag Mastery Matrix",
                            color = SepFolTheme.colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Weak Area Radar & Topic Analytics",
                            color = SepFolTheme.colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_tag_analytics_modal")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = SepFolTheme.colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingM))

            // Summary Metric Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingS)
            ) {
                SummaryStatCard(
                    title = "Total Tags",
                    value = "${tagAnalytics.totalUniqueTags}",
                    accentColor = SepFolTheme.colors.primary,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    title = "Overall Mastery",
                    value = "${tagAnalytics.overallMasteryPercentage}%",
                    accentColor = if (tagAnalytics.overallMasteryPercentage >= 75) Color(0xFF10B981) else Color(0xFF06B6D4),
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    title = "Weak Areas",
                    value = "${tagAnalytics.weakTagsCount}",
                    accentColor = if (tagAnalytics.weakTagsCount > 0) Color(0xFFEF4444) else Color(0xFF10B981),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(SpacingM))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(SpacingM)
            ) {
                // Weak Area Radar Alert Banner
                if (weakTags.isNotEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("weak_area_radar_banner"),
                            backgroundColor = if (isDark) Color(0x18EF4444) else Color(0x14EF4444),
                            borderColor = Color(0xFFEF4444).copy(alpha = 0.5f),
                            contentPadding = SpacingM
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(SpacingS))
                                    Text(
                                        text = "⚠️ Critical Weak Areas Detected!",
                                        color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(SpacingXS))

                                Text(
                                    text = "${weakTags.size} tag(s) have <60% mastery rate with 3+ cards. Targeted spaced-repetition is recommended.",
                                    color = SepFolTheme.colors.textSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(SpacingS))

                                // List of weak tags
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(SpacingXS),
                                    verticalArrangement = Arrangement.spacedBy(SpacingXS)
                                ) {
                                    weakTags.forEach { stat ->
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(SepFolTheme.dimensions.radiusFull))
                                                .background(Color(0xFFEF4444).copy(alpha = 0.15f))
                                                .border(
                                                    width = 1.dp,
                                                    color = Color(0xFFEF4444).copy(alpha = 0.4f),
                                                    shape = RoundedCornerShape(SepFolTheme.dimensions.radiusFull)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = stat.tagName,
                                                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "• ${stat.masteryPercentage}%",
                                                color = if (isDark) Color(0xFFF87171) else Color(0xFFEF4444),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(SpacingM))

                                // Drill Weak Tags Button
                                Button(
                                    onClick = {
                                        onDrillWeakTags(weakTags.map { it.tagName })
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                        .testTag("drill_weak_tags_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFEF4444),
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(RadiusM)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(SpacingXS))
                                    Text(
                                        text = "⚡ Drill Weak Tags (${weakTags.size})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Section Title: Complete Tag Mastery Matrix
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tag Breakdown & Mastery",
                            color = SepFolTheme.colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${tagAnalytics.tagStats.size} Total",
                            color = SepFolTheme.colors.textMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                if (tagAnalytics.tagStats.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = SpacingL
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "No tags found across your flashcard decks.",
                                    color = SepFolTheme.colors.textSecondary,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.height(SpacingXS))
                                Text(
                                    text = "Add tags (e.g. #Biology, #Formulas) to cards to enable weak area detection.",
                                    color = SepFolTheme.colors.textMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                } else {
                    items(tagAnalytics.tagStats, key = { it.tagName }) { stat ->
                        TagMasteryItemRow(
                            stat = stat,
                            onPracticeTag = { onPracticeTag(stat.tagName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    title: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val isDark = SepFolTheme.colors.isDark
    GlassCard(
        modifier = modifier,
        backgroundColor = if (isDark) accentColor.copy(alpha = 0.08f) else accentColor.copy(alpha = 0.06f),
        borderColor = accentColor.copy(alpha = 0.25f),
        contentPadding = SpacingS
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = accentColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                color = SepFolTheme.colors.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun TagMasteryItemRow(
    stat: TagMasteryStat,
    onPracticeTag: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = SepFolTheme.colors.isDark
    val animatedProgress by animateFloatAsState(
        targetValue = if (stat.totalCards > 0) stat.masteredCards.toFloat() / stat.totalCards else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "tag_stat_progress"
    )

    val progressColor = when {
        stat.isWeakArea -> Color(0xFFEF4444)
        stat.masteryPercentage >= 80 -> Color(0xFF10B981)
        stat.masteryPercentage >= 50 -> Color(0xFFF59E0B)
        else -> SepFolTheme.colors.primary
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tag_mastery_row_${stat.tagName.removePrefix("#")}"),
        backgroundColor = if (stat.isWeakArea) {
            if (isDark) Color(0x0DEF4444) else Color(0x08EF4444)
        } else {
            SepFolTheme.colors.glassFill
        },
        borderColor = if (stat.isWeakArea) Color(0xFFEF4444).copy(alpha = 0.35f) else SepFolTheme.colors.glassBorder,
        contentPadding = SpacingM
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    TagPill(tag = stat.tagName)
                    if (stat.isWeakArea) {
                        Spacer(modifier = Modifier.width(SpacingS))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(SepFolTheme.dimensions.radiusFull))
                                .background(Color(0xFFEF4444).copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Weak Area",
                                color = Color(0xFFEF4444),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${stat.masteredCards}/${stat.totalCards} Mastered",
                        color = SepFolTheme.colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(SpacingS))
                    Text(
                        text = "${stat.masteryPercentage}%",
                        color = progressColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingS))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(RadiusS)),
                    color = progressColor,
                    trackColor = if (isDark) Color(0x1FFFFFFF) else Color(0x1F0F172A),
                )

                Spacer(modifier = Modifier.width(SpacingM))

                Button(
                    onClick = onPracticeTag,
                    modifier = Modifier
                        .height(30.dp)
                        .testTag("practice_tag_btn_${stat.tagName.removePrefix("#")}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (stat.isWeakArea) Color(0xFFEF4444) else SepFolTheme.colors.primary.copy(alpha = 0.85f),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(RadiusM),
                    contentPadding = PaddingValues(horizontal = SpacingS, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Practice",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
