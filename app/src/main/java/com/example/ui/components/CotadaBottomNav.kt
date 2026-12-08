package com.example.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.SensorDoor
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.SensorDoor
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalCotadaColors
import com.example.ui.viewmodel.AppTab

@Composable
fun CotadaBottomNav(
  currentTab: AppTab,
  onTabSelected: (AppTab) -> Unit,
  modifier: Modifier = Modifier
) {
  val cotadaColors = LocalCotadaColors.current

  NavigationBar(
    modifier = modifier.testTag("cotada_bottom_nav"),
    windowInsets = WindowInsets.navigationBars,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface
  ) {
    AppTab.entries.forEach { tab ->
      val selected = currentTab == tab
      val icon = when (tab) {
        AppTab.VALIDATION -> if (selected) Icons.Filled.SensorDoor else Icons.Outlined.SensorDoor
        AppTab.ROOMS -> if (selected) Icons.Filled.MeetingRoom else Icons.Outlined.MeetingRoom
        AppTab.DATABASE -> if (selected) Icons.Filled.Badge else Icons.Outlined.Badge
        AppTab.DIRECTION -> if (selected) Icons.Filled.SupportAgent else Icons.Outlined.SupportAgent
      }

      val label = when (tab) {
        AppTab.VALIDATION -> "Portaria"
        AppTab.ROOMS -> "Salas"
        AppTab.DATABASE -> "Base UFPel"
        AppTab.DIRECTION -> "Direção"
      }

      val testTag = when (tab) {
        AppTab.VALIDATION -> "tab_validation"
        AppTab.ROOMS -> "tab_rooms"
        AppTab.DATABASE -> "tab_database"
        AppTab.DIRECTION -> "tab_direction"
      }

      NavigationBarItem(
        modifier = Modifier.testTag(testTag),
        selected = selected,
        onClick = { onTabSelected(tab) },
        icon = {
          Icon(
            imageVector = icon,
            contentDescription = tab.title
          )
        },
        label = {
          Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              fontSize = 11.sp
            )
          )
        },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = cotadaColors.chipSelectedText,
          selectedTextColor = cotadaColors.chipSelectedText,
          indicatorColor = cotadaColors.chipSelectedBg,
          unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
          unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
      )
    }
  }
}
