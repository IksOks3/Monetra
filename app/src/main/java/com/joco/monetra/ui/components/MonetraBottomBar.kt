package com.joco.monetra.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.joco.monetra.ui.navigation.Screen
import com.joco.monetra.ui.theme.AccentBlue
import com.joco.monetra.ui.theme.DeepNavy
import com.joco.monetra.ui.theme.TextSecondary

// Bottom navigation bar used for switching between main app screens.
@Composable
fun MonetraBottomBar(navController: NavController) {

    // Gets the currently opened navigation route.
    val backStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry.value?.destination?.route

    // List of bottom navigation items with route, label, and icon.
    val items = listOf(
        Triple(Screen.Home.route, "Home", Icons.Outlined.Home),
        Triple(Screen.Analytics.route, "Analytics", Icons.Outlined.Analytics),
        Triple(Screen.Budget.route, "Budget", Icons.Outlined.Wallet),
        Triple(Screen.Settings.route, "Settings", Icons.Outlined.Settings)
    )

    NavigationBar(
        modifier = Modifier
            .background(DeepNavy)
            .navigationBarsPadding(),
        containerColor = DeepNavy
    ) {

        // Creates navigation items for each screen.
        items.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = currentRoute == route,

                // Navigates to selected screen while keeping navigation state.
                onClick = {
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },

                // Displays item icon.
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label
                    )
                },

                // Displays item label text.
                label = {
                    Text(text = label)
                },

                // Defines selected and unselected item colors.
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AccentBlue,
                    selectedTextColor = AccentBlue,
                    indicatorColor = DeepNavy,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}