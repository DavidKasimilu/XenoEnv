package com.example.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Message
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.XenoTab

data class BottomBarItem(
    val tab: XenoTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

private fun buildBarItems(missedCallsCount: Int, unreadMessagesCount: Int): List<BottomBarItem> {
    return listOf(
        BottomBarItem(
            tab = XenoTab.CALLS,
            label = "Home",
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            badgeCount = missedCallsCount
        ),
        BottomBarItem(
            tab = XenoTab.KEYPAD,
            label = "Keypad",
            selectedIcon = Icons.Filled.Dialpad,
            unselectedIcon = Icons.Outlined.Dialpad
        ),
        BottomBarItem(
            tab = XenoTab.MESSAGES,
            label = "Messages",
            selectedIcon = Icons.Filled.Message,
            unselectedIcon = Icons.Outlined.Message,
            badgeCount = unreadMessagesCount
        ),
        BottomBarItem(
            tab = XenoTab.CLONE_SPACE,
            label = "Space",
            selectedIcon = Icons.Filled.Layers,
            unselectedIcon = Icons.Outlined.Layers
        )
    )
}

@Composable
fun XenoBottomBar(
    currentTab: XenoTab,
    onTabSelected: (XenoTab) -> Unit,
    missedCallsCount: Int,
    unreadMessagesCount: Int,
    modifier: Modifier = Modifier
) {
    val items = buildBarItems(missedCallsCount, unreadMessagesCount)

    NavigationBar(
        modifier = modifier
            .testTag("xeno_bottom_bar"),
        windowInsets = NavigationBarDefaults.windowInsets,
        containerColor = Color(0xFF1F1F1F),
        tonalElevation = 4.dp
    ) {
        items.forEach { item ->
            val isSelected = currentTab == item.tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(item.tab) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color(0xFF474747),
                    selectedIconColor = Color.White,
                    unselectedIconColor = Color(0xFF9E9E9E),
                    selectedTextColor = Color.White,
                    unselectedTextColor = Color(0xFF9E9E9E)
                ),
                icon = {
                    if (item.badgeCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = if (item.tab == XenoTab.CALLS) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                ) {
                                    Text(text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString())
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label
                        )
                    }
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                },
                modifier = Modifier.testTag("tab_${item.tab.name.lowercase()}")
            )
        }
    }
}


/** Tablet / wide-screen navigation: the same destinations as the bottom bar, as a side rail. */
@Composable
fun XenoNavigationRail(
    currentTab: XenoTab,
    onTabSelected: (XenoTab) -> Unit,
    missedCallsCount: Int,
    unreadMessagesCount: Int,
    modifier: Modifier = Modifier
) {
    // Tablet Home already contains the dialer, so the separate Keypad destination is hidden
    val items = buildBarItems(missedCallsCount, unreadMessagesCount).filter { it.tab != XenoTab.KEYPAD }
    androidx.compose.material3.NavigationRail(
        modifier = modifier.testTag("xeno_navigation_rail"),
        containerColor = Color(0xFF1B1B1B)
    ) {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
        items.forEach { item ->
            val isSelected = currentTab == item.tab || (item.tab == XenoTab.CALLS && currentTab == XenoTab.KEYPAD)
            androidx.compose.material3.NavigationRailItem(
                selected = isSelected,
                onClick = { onTabSelected(item.tab) },
                alwaysShowLabel = true,
                colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                    indicatorColor = Color(0xFF474747),
                    selectedIconColor = Color.White,
                    unselectedIconColor = Color(0xFF9E9E9E),
                    selectedTextColor = Color.White,
                    unselectedTextColor = Color(0xFF9E9E9E)
                ),
                icon = {
                    if (item.badgeCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge {
                                    Text(text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString())
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label
                        )
                    }
                },
                label = { Text(text = item.label, fontSize = 11.sp, maxLines = 1) },
                modifier = Modifier.testTag("rail_tab_${item.tab.name.lowercase()}")
            )
        }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
    }
}
