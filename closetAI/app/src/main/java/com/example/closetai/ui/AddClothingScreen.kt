package com.example.closetai.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.closetai.ui.theme.*
import com.example.closetai.utils.uriToFile
import com.example.closetai.utils.getMimeType
import com.example.closetai.utils.ColorUtils

@Composable
fun AddClothingScreen(
    navController: NavController,
    viewModel: AddClothingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    wardrobeVM: WardrobeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onThemeToggle: () -> Unit = {}
) {
    val ctx = LocalContext.current
    val state by viewModel.state.collectAsState()

    var selectedUri by remember { mutableStateOf<Uri?>(null) }

    // Gallery picker only
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let { selectedUri = it }
        }
    )

    LaunchedEffect(Unit) {
        if (wardrobeVM.state.value is WardrobeState.Idle) {
            wardrobeVM.loadWardrobe()
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    
    val pastelGradient = remember {
        Brush.verticalGradient(
            colors = listOf(
                Lavender.copy(alpha = 0.35f),
                SoftSky.copy(alpha = 0.4f),
                LightBackground
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pastelGradient)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(24.dp))
        ElevatedHeader(onThemeToggle = onThemeToggle)
        Spacer(Modifier.height(16.dp))

        AddItemSection(
            selectedUri = selectedUri,
            state = state,
            onSelectImage = { galleryLauncher.launch("image/*") },
            onAnalyze = {
                if (selectedUri != null) {
                    try {
                        val file = uriToFile(ctx, selectedUri!!)
                        val mimeType = getMimeType(ctx, selectedUri!!)
                        viewModel.analyzeClothing(file, mimeType)
                    } catch (_: Exception) { }
                }
            },
            onReset = {
                viewModel.reset()
                selectedUri = null
                wardrobeVM.refresh()
            },
            onNavigateToWardrobe = {
                navController.navigate(NavDestination.Wardrobe.route) {
                    popUpTo(NavDestination.Wardrobe.route)
                }
            }
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
fun AddItemSection(
    selectedUri: Uri?,
    state: AddState,
    onSelectImage: () -> Unit,
    onAnalyze: () -> Unit,
    onReset: () -> Unit,
    onNavigateToWardrobe: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val imageCardScale by animateFloatAsState(
        targetValue = if (selectedUri == null) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 180f),
        label = "imageScale"
    )
    val accentGradient = remember {
        Brush.linearGradient(
            listOf(
                colorScheme.primary.copy(alpha = 0.7f),
                colorScheme.secondary.copy(alpha = 0.9f)
            )
        )
    }
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Image Preview
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = imageCardScale
                    scaleY = imageCardScale
                }
                .background(
                    brush = Brush.linearGradient(
                        listOf(
                            colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            colorScheme.surface.copy(alpha = 0.7f)
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(3.dp)
        ) {
            Card(
                modifier = Modifier.size(320.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (selectedUri == null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = null,
                            tint = colorScheme.tertiary,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            "Select an image",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    Image(
                        painter = rememberAsyncImagePainter(selectedUri),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
        }

        Spacer(Modifier.height(24.dp))

        GradientButton(
            text = "Select From Gallery",
            gradient = accentGradient,
            modifier = Modifier.fillMaxWidth(),
            onClick = onSelectImage
        )

        Spacer(Modifier.height(12.dp))

        GradientButton(
            text = if (state is AddState.Loading) "Analyzing..." else "Analyze & Save",
            gradient = Brush.horizontalGradient(
                listOf(colorScheme.secondary, colorScheme.primary)
            ),
            modifier = Modifier.fillMaxWidth(),
            enabled = selectedUri != null && state !is AddState.Loading,
            isLoading = state is AddState.Loading,
            onClick = onAnalyze
        )

        Spacer(Modifier.height(20.dp))

        // State Results
        AnimatedVisibility(
            visible = state is AddState.Loading,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(20.dp)
            ) {
                CircularProgressIndicator(color = colorScheme.tertiary)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Analyzing your clothing...",
                    color = colorScheme.onSurface.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        AnimatedVisibility(
            visible = state is AddState.Error,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut()
        ) {
            val message = (state as? AddState.Error)?.message.orEmpty()
            Card(
                colors = CardDefaults.cardColors(containerColor = colorScheme.errorContainer),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "Something went wrong",
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        message,
                        color = colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = state is AddState.Success,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut() + slideOutVertically()
        ) {
            val item = (state as AddState.Success).item
            Card(
                colors = CardDefaults.cardColors(containerColor = colorScheme.tertiaryContainer),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Item Saved ✨",
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onTertiaryContainer,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "Category",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onTertiaryContainer.copy(alpha = 0.6f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                item.category.replaceFirstChar { it.uppercase() },
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onTertiaryContainer,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "Color",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onTertiaryContainer.copy(alpha = 0.6f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                ColorUtils.formatColorName(item.color),
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onTertiaryContainer,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    GradientButton(
                        text = "View Wardrobe",
                        gradient = Brush.horizontalGradient(
                            listOf(colorScheme.tertiary, colorScheme.secondary)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        onReset()
                        onNavigateToWardrobe()
                    }
                }
            }
        }
    }
}

@Composable
private fun ElevatedHeader(onThemeToggle: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val headerGradient = remember {
        Brush.horizontalGradient(
            listOf(
                colorScheme.primary.copy(alpha = 0.85f),
                colorScheme.secondary.copy(alpha = 0.9f),
                colorScheme.tertiary.copy(alpha = 0.8f)
            )
        )
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(headerGradient)
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Curate Your Closet",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Upload dreamy fits, let AI style the rest.",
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
                    Icon(Icons.Filled.SettingsBrightness, contentDescription = "Toggle theme")
                }
            }
        }
    }
}

@Composable
private fun GradientButton(
    text: String,
    gradient: Brush,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(18.dp)
                            .padding(end = 8.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                }
                Text(
                    text,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
