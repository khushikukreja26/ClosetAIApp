package com.example.closetai.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.closetai.network.ClothingItem
import com.example.closetai.ui.theme.*
import com.example.closetai.utils.ColorUtils

@Composable
fun WardrobeScreen(
    navController: NavController,
    viewModel: WardrobeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onThemeToggle: () -> Unit = {}
) {
    val clothes by viewModel.clothes.collectAsState()
    val state by viewModel.state.collectAsState()
    
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (state is WardrobeState.Idle) {
            viewModel.loadWardrobe()
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val backgroundColor = Color(0xFF020617)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(top= 32.dp, bottom = 16.dp)
    ) {
        WardrobeHeader(count = clothes.size, onThemeToggle = onThemeToggle)
        Spacer(Modifier.height(16.dp))
        AnimatedContent(
            targetState = Pair(state, selectedCategory),
            transitionSpec = {
                (fadeIn() + slideInVertically { it / 3 }) togetherWith (fadeOut() + slideOutVertically { it / 3 })
            },
            label = "wardrobeContent"
        ) { (currentState, currentCategory) ->
            when (currentState) {
                is WardrobeState.Loading -> LoadingState()
                is WardrobeState.Error -> ErrorState(currentState.message) { viewModel.refresh() }
                is WardrobeState.Success -> {
                    if (clothes.isEmpty()) {
                        EmptyWardrobeState()
                    } else if (currentCategory == null) {
                        CategoryOverview(clothes) { selectedCategory = it }
                    } else {
                        CategoryItemsView(
                            category = currentCategory,
                            clothes = clothes,
                            onBack = { selectedCategory = null }
                        )
                    }
                }
                else -> LoadingState()
            }
        }
    }
}

@Composable
private fun WardrobeHeader(count: Int, onThemeToggle: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val headerBrush = remember {
        Brush.horizontalGradient(
            listOf(
                colorScheme.primary.copy(alpha = 0.85f),
                colorScheme.secondary.copy(alpha = 0.9f),
                colorScheme.tertiary.copy(alpha = 0.85f)
            )
        )
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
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
                        "My Closet",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "$count items curated",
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
private fun LoadingState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 60.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.tertiary)
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = colorScheme.errorContainer),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.padding(24.dp)) {
                Text(
                    "We couldn't load your wardrobe",
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    message,
                    color = colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.secondary)
        ) {
            Text("Retry", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyWardrobeState() {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Filled.Checkroom,
            contentDescription = null,
            tint = colorScheme.tertiary,
            modifier = Modifier.size(96.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Your wardrobe is empty",
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.onSurface.copy(alpha = 0.8f)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Add some clothing pieces to let the AI style your outfits.",
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CategoryOverview(
    clothes: List<ClothingItem>,
    onCategorySelected: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val categories = listOf("Tops", "Bottoms", "Shoes")
        items(categories) { category ->
            val count = clothes.count { ColorUtils.getCategoryGroup(it.category) == category }
            CategoryGroupCard(
                category = category,
                itemCount = count,
                onClick = { onCategorySelected(category) }
            )
        }
    }
}

@Composable
fun CategoryGroupCard(
    category: String,
    itemCount: Int,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val groupBrush = remember(category) {
        Brush.linearGradient(
            when (category) {
                "Tops" -> listOf(colorScheme.primary.copy(alpha = 0.6f), colorScheme.secondary.copy(alpha = 0.8f))
                "Bottoms" -> listOf(colorScheme.tertiary.copy(alpha = 0.6f), colorScheme.primary.copy(alpha = 0.7f))
                else -> listOf(colorScheme.secondary.copy(alpha = 0.6f), colorScheme.tertiary.copy(alpha = 0.8f))
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(20.dp)
    ) {
        Box(
            modifier = Modifier
                .background(groupBrush)
                .padding(20.dp)
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when (category) {
                                "Tops" -> colorScheme.secondary.copy(alpha = 0.3f)
                                "Bottoms" -> colorScheme.tertiary.copy(alpha = 0.3f)
                                "Shoes" -> colorScheme.tertiary.copy(alpha = 0.3f)
                                else -> colorScheme.primary.copy(alpha = 0.3f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getCategoryGroupIcon(category),
                        contentDescription = category,
                        tint = when (category) {
                            "Tops" -> colorScheme.secondary
                            "Bottoms" -> colorScheme.tertiary
                            "Shoes" -> colorScheme.onSurface
                            else -> colorScheme.tertiary
                        },
                        modifier = Modifier.size(32.dp)
                    )
                }
                Column {
                    Text(
                        category,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "$itemCount items",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = "View",
                tint = Color.White.copy(alpha = 0.8f)
            )
        }
        }
    }
}

@Composable
fun CategoryItemsView(
    category: String,
    clothes: List<ClothingItem>,
    onBack: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val filteredItems = clothes.filter { 
        ColorUtils.getCategoryGroup(it.category) == category 
    }.groupBy { it.category.lowercase() }

    Column(modifier = Modifier.fillMaxSize()) {
        val headerBrush = remember(category) {
            Brush.horizontalGradient(
                listOf(
                    colorScheme.primary.copy(alpha = 0.8f),
                    colorScheme.secondary.copy(alpha = 0.9f)
                )
            )
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .background(headerBrush)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(onClick = onBack, colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color.White.copy(alpha = 0.2f),
                        contentColor = Color.White
                    )) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                    Text(
                        category,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            filteredItems.forEach { (subCategory, items) ->
                item {
                    Text(
                        subCategory.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    )
                }
                items(items) { item ->
                    ClothingItemRow(item)
                }
            }
        }
    }
}

@Composable
fun ClothingItemRow(item: ClothingItem) {
    val colorScheme = MaterialTheme.colorScheme
    val imageUrl = item.imageUrl?.let { 
        if (it.startsWith("http")) it else "http://10.0.2.2:8000$it"
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Image or Icon placeholder
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colorScheme.tertiaryContainer.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                if (imageUrl != null) {
                    coil.compose.AsyncImage(
                        model = imageUrl,
                        contentDescription = item.category,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = getCategoryIcon(item.category),
                        contentDescription = item.category,
                        tint = colorScheme.tertiary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    item.category.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    ColorUtils.formatColorName(item.color),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}

fun getCategoryGroupIcon(category: String): ImageVector {
    return when (category) {
        "Tops" -> Icons.Filled.Checkroom
        "Bottoms" -> Icons.Filled.ShoppingBag
        "Shoes" -> Icons.Filled.DirectionsWalk
        else -> Icons.Filled.Checkroom
    }
}

fun getCategoryIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "tshirt", "shirt" -> Icons.Filled.Checkroom
        "jeans", "pants", "shorts" -> Icons.Filled.ShoppingBag
        "dress" -> Icons.Filled.Woman
        "sneakers", "boots", "heels", "sandals" -> Icons.Filled.DirectionsWalk
        "jacket", "hoodie", "sweatshirt" -> Icons.Filled.LocalOffer
        else -> Icons.Filled.Checkroom
    }
}
