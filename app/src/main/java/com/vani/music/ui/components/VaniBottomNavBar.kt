package com.vani.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.vani.music.ui.navigation.VaniDestination
import com.vani.music.ui.theme.VaniTheme

data class BottomNavItem(
    val destination: VaniDestination,
    val label: String,
    val icon: ImageVector
)

val vaniBottomNavItems = listOf(
    BottomNavItem(VaniDestination.HomeDiscover, "Home", Icons.Outlined.Home),
    BottomNavItem(VaniDestination.Library, "Library", Icons.Outlined.LibraryMusic),
    BottomNavItem(VaniDestination.AiDiscover, "Discover", Icons.Outlined.Psychology),
    BottomNavItem(VaniDestination.UpNextQueue, "Queue", Icons.AutoMirrored.Outlined.QueueMusic),
    BottomNavItem(VaniDestination.Settings, "Settings", Icons.Outlined.Tune)
)

@Composable
fun VaniBottomNavBar(
    currentRoute: String?,
    onNavigate: (VaniDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val shapes = VaniTheme.shapes

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surfaceContainerLowest.copy(alpha = 0.96f))
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.4f))
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        vaniBottomNavItems.forEach { item ->
            val selected = currentRoute == item.destination.route
            val tint = if (selected) colors.primary else colors.onSurfaceVariant
            Column(
                modifier = Modifier
                    .clip(shapes.md)
                    .clickable { onNavigate(item.destination) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = item.label,
                    style = typo.labelSm,
                    color = tint
                )
            }
        }
    }
}
