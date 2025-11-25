package com.example.closetai.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.closetai.ui.theme.*
import com.example.closetai.utils.ColorUtils

@Composable
fun OutfitScreen(
    navController: NavController,
    wardrobeVM: WardrobeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    viewModel: OutfitViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onThemeToggle: () -> Unit = {}
) {
    val clothes by wardrobeVM.clothes.collectAsState()
    val state by viewModel.state.collectAsState()

    var selectedWeather by remember { mutableStateOf<String?>(null) }

    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()

    val backgroundColor = Color(0xFF020617)
    
    Column(
        Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        GradientOutfitHeader(onThemeToggle)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // Weather Selection
            Text(
                "Select Weather",
                color = colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                WeatherChip("Hot", selectedWeather) { selectedWeather = it }
                WeatherChip("Mild", selectedWeather) { selectedWeather = it }
                WeatherChip("Cold", selectedWeather) { selectedWeather = it }
            }

            Spacer(Modifier.height(24.dp))

            GradientActionButton(
                text = "Generate Outfit",
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedWeather != null && clothes.isNotEmpty()
            ) {
                if (selectedWeather != null) {
                    viewModel.generateOutfit(
                        categories = clothes.map { it.category },
                        colors = clothes.map { it.color },
                        weather = selectedWeather!!
                    )
                }
            }

            if (clothes.isEmpty()) {
                Spacer(Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = colorScheme.tertiaryContainer.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Add some clothing items to your wardrobe first!",
                        color = colorScheme.onSurface.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Result Area
            when (val s = state) {
                is OutfitState.Idle -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Select weather to generate an outfit recommendation.",
                            color = colorScheme.onSurface.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }

                is OutfitState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = colorScheme.tertiary)
                            Text(
                                "Generating outfit...",
                                color = colorScheme.onSurface.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                is OutfitState.Error -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = colorScheme.errorContainer),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                "Error",
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                s.message,
                                color = colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                is OutfitState.Success -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = colorScheme.tertiaryContainer),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "Recommended Outfit",
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Spacer(Modifier.height(20.dp))

                            s.outfit.forEachIndexed { index, item ->
                                OutfitItemRow(item, index)
                                if (index < s.outfit.size - 1) {
                                    Spacer(Modifier.height(12.dp))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    GradientActionButton(
                        text = "Generate New Outfit",
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        viewModel.reset()
                    }
                }
            }
        }
    }
}

@Composable
fun OutfitItemRow(item: String, index: Int) {
    val colorScheme = MaterialTheme.colorScheme
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    when (index % 3) {
                        0 -> colorScheme.secondary.copy(alpha = 0.3f)
                        1 -> colorScheme.primary.copy(alpha = 0.3f)
                        else -> colorScheme.tertiary.copy(alpha = 0.3f)
                    },
                    RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "${index + 1}",
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        
        // Parse and format the outfit item
        val formattedItem = if (item.contains("(") && item.contains(")")) {
            val parts = item.split("(")
            val category = parts[0].replace(":", "").trim()
            val colorPart = parts.getOrNull(1)?.replace(")", "")?.trim() ?: ""
            val colorName = ColorUtils.formatColorName(colorPart)
            "$category: $colorName"
        } else {
            item
        }
        
        Text(
            formattedItem,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurface,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun WeatherChip(label: String, selected: String?, onSelect: (String) -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val isSelected = selected == label
    
    FilterChip(
        selected = isSelected,
        onClick = { onSelect(label) },
        label = { 
            Text(
                label, 
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ) 
        },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = if (isSelected) colorScheme.secondary else colorScheme.primary.copy(alpha = 0.5f),
            selectedContainerColor = colorScheme.secondary,
            labelColor = if (isSelected) colorScheme.onSecondary else colorScheme.onSurface.copy(alpha = 0.8f)
        )
    )
}

@Composable
private fun GradientOutfitHeader(onThemeToggle: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val headerBrush = remember {
        Brush.horizontalGradient(
            listOf(
                colorScheme.secondary.copy(alpha = 0.85f),
                colorScheme.primary.copy(alpha = 0.85f),
                colorScheme.tertiary.copy(alpha = 0.85f)
            )
        )
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(headerBrush)
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Outfit Suggestions",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Dress perfectly for the weather with AI-curated looks.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                IconButton(
                    onClick = onThemeToggle,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color.White.copy(alpha = 0.2f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Filled.SettingsBrightness, contentDescription = "Toggle Theme")
                }
            }
        }
    }
}

@Composable
private fun GradientActionButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val gradient = Brush.horizontalGradient(
        listOf(colorScheme.secondary, colorScheme.primary)
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (enabled) gradient else Brush.horizontalGradient(
                        listOf(colorScheme.surfaceVariant, colorScheme.surfaceVariant)
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
