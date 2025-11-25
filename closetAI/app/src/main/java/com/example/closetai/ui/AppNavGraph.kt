package com.example.closetai.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun AppNavGraph(
    navController: NavHostController,
    paddingValues: PaddingValues,
    isDarkMode: Boolean,
    onThemeToggle: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = NavDestination.Wardrobe.route
    ) {

        // ───── WARDROBE SCREEN ─────
        composable(NavDestination.Wardrobe.route) {
            val viewModel: WardrobeViewModel = viewModel()
            WardrobeScreen(navController, viewModel, onThemeToggle)
        }

        // ───── ADD CLOTHING SCREEN ─────
        composable(NavDestination.AddClothing.route) {
            val wardrobeVM: WardrobeViewModel = viewModel()
            val addVM: AddClothingViewModel = viewModel()
            AddClothingScreen(navController, addVM, wardrobeVM, onThemeToggle)
        }

        // ───── OUTFIT SUGGESTIONS SCREEN ─────
        composable(NavDestination.Outfits.route) {
            val wardrobeVM: WardrobeViewModel = viewModel()
            val outfitVM: OutfitViewModel = viewModel()
            OutfitScreen(navController, wardrobeVM, outfitVM, onThemeToggle)
        }
    }
}
