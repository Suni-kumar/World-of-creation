package com.sepfol.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Folder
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.data.preferences.WorkspaceType
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS

@Composable
fun WorkspaceDock(
    activeWorkspace: WorkspaceType,
    onSelectWorkspace: (WorkspaceType) -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(SepFolTheme.dimensions.radiusFull)
    val isDark = SepFolTheme.colors.isDark

    val dockBg = if (isDark) {
        SepFolTheme.colors.surface.copy(alpha = 0.92f)
    } else {
        SepFolTheme.colors.surface.copy(alpha = 0.95f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp, vertical = SpacingS)
            .testTag("workspace_dock_container"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .shadow(
                    elevation = 16.dp,
                    shape = pillShape,
                    ambientColor = SepFolTheme.colors.primary.copy(alpha = 0.25f),
                    spotColor = SepFolTheme.colors.liquidGlow.copy(alpha = 0.35f)
                )
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            SepFolTheme.colors.primary.copy(alpha = 0.40f),
                            SepFolTheme.colors.liquidGlow.copy(alpha = 0.40f)
                        )
                    ),
                    shape = pillShape
                ),
            shape = pillShape,
            color = dockBg
        ) {
            Row(
                modifier = Modifier
                    .padding(all = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Vault Tab
                DockTabItem(
                    label = "Vault",
                    icon = Icons.Rounded.Folder,
                    isSelected = activeWorkspace == WorkspaceType.FILES,
                    testTag = "nav_tab_vault",
                    onClick = { onSelectWorkspace(WorkspaceType.FILES) }
                )

                Spacer(modifier = Modifier.width(4.dp))

                // Flashcards Tab
                DockTabItem(
                    label = "Flashcards",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    isSelected = activeWorkspace == WorkspaceType.FLASHCARDS,
                    testTag = "nav_tab_flashcards",
                    onClick = { onSelectWorkspace(WorkspaceType.FLASHCARDS) }
                )
            }
        }
    }
}

@Composable
private fun DockTabItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val pillShape = RoundedCornerShape(SepFolTheme.dimensions.radiusFull)
    val interactionSource = remember { MutableInteractionSource() }

    val bgAnim by animateColorAsState(
        targetValue = if (isSelected) SepFolTheme.colors.primary.copy(alpha = 0.20f) else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dock_tab_bg"
    )

    val contentColorAnim by animateColorAsState(
        targetValue = if (isSelected) SepFolTheme.colors.primary else SepFolTheme.colors.textSecondary,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dock_tab_color"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(pillShape)
            .background(bgAnim)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColorAnim,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(SpacingS))
        Text(
            text = label,
            color = contentColorAnim,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
