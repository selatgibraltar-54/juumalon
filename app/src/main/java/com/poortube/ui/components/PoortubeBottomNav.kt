package com.poortube.ui.components

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SupervisorAccount
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poortube.ui.theme.DarkText
import com.poortube.ui.theme.PoorTubeRed
import com.poortube.ui.theme.SubtitleText
import com.poortube.ui.viewmodel.ScreenState

@Composable
fun PoortubeBottomNav(
    currentScreen: ScreenState,
    onTabSelected: (ScreenState) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
            .navigationBarsPadding()
            .testTag("poortube_bottom_navigation"),
        containerColor = Color.White,
        tonalElevation = 6.dp
    ) {
        val items = listOf(
            Triple(ScreenState.HOME, "Beranda", Pair(Icons.Filled.Home, Icons.Outlined.Home)),
            Triple(ScreenState.EXPLORE, "Jelajah", Pair(Icons.Filled.Explore, Icons.Outlined.Explore)),
            Triple(ScreenState.FAVORITES, "Favorit", Pair(Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder)),
            Triple(ScreenState.PARENT_DASHBOARD, "Orang Tua", Pair(Icons.Filled.SupervisorAccount, Icons.Outlined.SupervisorAccount))
        )

        items.forEach { (screen, label, icons) ->
            val isSelected = (currentScreen == screen) ||
                    (screen == ScreenState.PARENT_DASHBOARD && currentScreen == ScreenState.PARENT_PIN_GATE)
            val icon = if (isSelected) icons.first else icons.second

            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(screen) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PoorTubeRed,
                    selectedTextColor = PoorTubeRed,
                    unselectedIconColor = SubtitleText,
                    unselectedTextColor = SubtitleText,
                    indicatorColor = Color(0xFFFFEBEE)
                )
            )
        }
    }
}
