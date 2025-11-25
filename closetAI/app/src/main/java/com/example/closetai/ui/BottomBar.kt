package com.example.closetai.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.closetai.ui.theme.*

@Composable
fun BottomBar(navController: NavController) {
    val colorScheme = MaterialTheme.colorScheme
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = currentRoute == NavDestination.Wardrobe.route,
            onClick = { navController.navigate(NavDestination.Wardrobe.route) },
            icon = { 
                Icon(
                    Icons.Filled.Checkroom, 
                    contentDescription = "Wardrobe",
                    tint = if (currentRoute == NavDestination.Wardrobe.route) colorScheme.secondary else colorScheme.onSurface.copy(alpha = 0.6f)
                ) 
            },
            label = { 
                Text(
                    "Wardrobe",
                    fontWeight = if (currentRoute == NavDestination.Wardrobe.route) FontWeight.SemiBold else FontWeight.Normal
                ) 
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = colorScheme.secondary,
                selectedTextColor = colorScheme.onSurface,
                indicatorColor = colorScheme.secondary.copy(alpha = 0.2f)
            )
        )

        NavigationBarItem(
            selected = currentRoute == NavDestination.AddClothing.route,
            onClick = { navController.navigate(NavDestination.AddClothing.route) },
            icon = { 
                Icon(
                    Icons.Filled.Add, 
                    contentDescription = "Add",
                    tint = if (currentRoute == NavDestination.AddClothing.route) colorScheme.primary else colorScheme.onSurface.copy(alpha = 0.6f)
                ) 
            },
            label = { 
                Text(
                    "Add",
                    fontWeight = if (currentRoute == NavDestination.AddClothing.route) FontWeight.SemiBold else FontWeight.Normal
                ) 
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = colorScheme.primary,
                selectedTextColor = colorScheme.onSurface,
                indicatorColor = colorScheme.primary.copy(alpha = 0.2f)
            )
        )

        NavigationBarItem(
            selected = currentRoute == NavDestination.Outfits.route,
            onClick = { navController.navigate(NavDestination.Outfits.route) },
            icon = { 
                Icon(
                    Icons.Filled.Style, 
                    contentDescription = "Outfits",
                    tint = if (currentRoute == NavDestination.Outfits.route) colorScheme.tertiary else colorScheme.onSurface.copy(alpha = 0.6f)
                ) 
            },
            label = { 
                Text(
                    "Outfits",
                    fontWeight = if (currentRoute == NavDestination.Outfits.route) FontWeight.SemiBold else FontWeight.Normal
                ) 
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = colorScheme.tertiary,
                selectedTextColor = colorScheme.onSurface,
                indicatorColor = colorScheme.tertiary.copy(alpha = 0.2f)
            )
        )
    }
}

