package com.example.closetai.ui

sealed class NavDestination(val route: String) {
    object Wardrobe : NavDestination("wardrobe")
    object AddClothing : NavDestination("addClothing")
    object Outfits : NavDestination("outfits")
}