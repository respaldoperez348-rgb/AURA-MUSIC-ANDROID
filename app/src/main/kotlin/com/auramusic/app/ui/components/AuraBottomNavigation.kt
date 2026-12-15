package com.auramusic.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auramusic.app.data.models.NavBarStyle
import com.auramusic.app.i18n.LocalAuraStrings

enum class AuraTab {
    HOME,
    EXPLORE,
    LIBRARY,
    SEARCH
}

private data class NavEntry(
    val tab: AuraTab,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

@Composable
private fun navEntries(): List<NavEntry> {
    val strings = LocalAuraStrings.current
    return listOf(
        NavEntry(AuraTab.HOME, strings.home, Icons.Outlined.Home, Icons.Filled.Home),
        NavEntry(AuraTab.EXPLORE, strings.explore, Icons.Outlined.Explore, Icons.Filled.Explore),
        NavEntry(AuraTab.LIBRARY, strings.library, Icons.Outlined.LibraryMusic, Icons.Filled.LibraryMusic),
        NavEntry(AuraTab.SEARCH, strings.search, Icons.Outlined.Search, Icons.Filled.Search),
    )
}

/**
 * Navegación principal.
 * - FLOATING: una sola cápsula sólida (sin cristal ni borde); la pestaña activa se abre
 *   mostrando su nombre, las demás quedan como glifos.
 * - NORMAL: barra completa anclada, con etiqueta bajo cada icono y una marca corta
 *   en el acento sobre la pestaña activa.
 */
@Composable
fun AuraBottomNavigation(
    selectedTab: AuraTab,
    onTabSelected: (AuraTab) -> Unit,
    style: NavBarStyle = NavBarStyle.FLOATING,
    modifier: Modifier = Modifier,
) {
    if (style == NavBarStyle.NORMAL) {
        DockedNavigation(selectedTab, onTabSelected, modifier)
    } else {
        CapsuleNavigation(selectedTab, onTabSelected, modifier)
    }
}

@Composable
private fun CapsuleNavigation(
    selectedTab: AuraTab,
    onTabSelected: (AuraTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = shape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .height(60.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                navEntries().forEach { entry ->
                    CapsuleItem(
                        entry = entry,
                        isSelected = entry.tab == selectedTab,
                        onClick = { onTabSelected(entry.tab) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CapsuleItem(
    entry: NavEntry,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val fg by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        tween(200), label = "capFg"
    )
    val bg by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        tween(200), label = "capBg"
    )
    Row(
        modifier = Modifier
            .height(46.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(bg)
            .semantics(mergeDescendants = true) {
                contentDescription = entry.label
                role = Role.Tab
                selected = isSelected
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isSelected) entry.selectedIcon else entry.icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(22.dp)
        )
        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(tween(160)) + expandHorizontally(tween(220)),
            exit = fadeOut(tween(100)) + shrinkHorizontally(tween(180))
        ) {
            Text(
                text = entry.label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = fg,
                maxLines = 1,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Composable
private fun DockedNavigation(
    selectedTab: AuraTab,
    onTabSelected: (AuraTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Hairline()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                navEntries().forEach { entry ->
                    DockedItem(
                        entry = entry,
                        isSelected = entry.tab == selectedTab,
                        onClick = { onTabSelected(entry.tab) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DockedItem(
    entry: NavEntry,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
        tween(200), label = "dockTint"
    )
    val mark by animateDpAsState(if (isSelected) 18.dp else 0.dp, tween(220), label = "dockMark")
    Column(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                contentDescription = entry.label
                role = Role.Tab
                selected = isSelected
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 36.dp),
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .width(mark)
                .height(2.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(1.dp))
        )
        Spacer(Modifier.height(8.dp))
        Icon(
            imageVector = if (isSelected) entry.selectedIcon else entry.icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = entry.label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = tint,
            maxLines = 1
        )
    }
}
