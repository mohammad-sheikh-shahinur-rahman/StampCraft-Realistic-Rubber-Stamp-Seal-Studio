package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.rendering.StampRenderer
import com.example.ui.viewmodel.StampViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignerScreen(
    viewModel: StampViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val config by viewModel.config.collectAsState()
    val isBeforeAfter by viewModel.isBeforeAfterComparing.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveTitle by remember { mutableStateOf(config.title) }

    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    BackHandler { onBack() }

    // Render bitmap when config changes
    LaunchedEffect(config) {
        withContext(Dispatchers.Default) {
            renderedBitmap = StampRenderer.renderStampBitmap(context, config)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(config.title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Undo
                    IconButton(
                        onClick = { viewModel.undo() },
                        enabled = viewModel.canUndo()
                    ) {
                        Icon(Icons.Default.Undo, contentDescription = "Undo")
                    }
                    // Redo
                    IconButton(
                        onClick = { viewModel.redo() },
                        enabled = viewModel.canRedo()
                    ) {
                        Icon(Icons.Default.Redo, contentDescription = "Redo")
                    }
                    // Save
                    IconButton(onClick = { showSaveDialog = true }) {
                        Icon(Icons.Default.Save, contentDescription = "Save Project")
                    }
                    // Export
                    IconButton(onClick = { showExportDialog = true }) {
                        Icon(Icons.Default.Share, contentDescription = "Export / Share")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Preview Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (renderedBitmap != null) {
                            Image(
                                bitmap = renderedBitmap!!.asImageBitmap(),
                                contentDescription = "Stamp Preview",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            CircularProgressIndicator()
                        }

                        // Before/After comparison pill button
                        FilledTonalButton(
                            onClick = { viewModel.toggleBeforeAfter() },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            Icon(Icons.Default.Compare, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isBeforeAfter) "Clean" else "Fresh Ink")
                        }

                        // Randomize Fresh Ink Seed Button
                        FloatingActionButton(
                            onClick = { viewModel.randomizeSeed() },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .size(48.dp),
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Randomize Fresh Ink Pattern")
                        }
                    }
                }
            }

            // Tab Navigation
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Shape & Text") },
                    icon = { Icon(Icons.Default.Title, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Ink & Color") },
                    icon = { Icon(Icons.Default.Palette, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Paper") },
                    icon = { Icon(Icons.Default.Note, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Transform") },
                    icon = { Icon(Icons.Default.Tune, contentDescription = null) }
                )
            }

            // Tab Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selectedTab) {
                    0 -> ShapeAndTextEditor(config, viewModel)
                    1 -> InkAndColorEditor(config, viewModel)
                    2 -> PaperEditor(config, viewModel)
                    3 -> TransformEditor(config, viewModel)
                }
            }
        }
    }

    if (showExportDialog) {
        ExportDialog(context = context, config = config) {
            showExportDialog = false
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Stamp Project") },
            text = {
                OutlinedTextField(
                    value = saveTitle,
                    onValueChange = { saveTitle = it },
                    label = { Text("Project Title") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveProject(saveTitle) {
                        showSaveDialog = false
                    }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ShapeAndTextEditor(config: StampConfig, viewModel: StampViewModel) {
    Text("Stamp Shape", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StampShape.values().forEach { shape ->
            FilterChip(
                selected = config.shape == shape,
                onClick = { viewModel.updateConfig(config.copy(shape = shape)) },
                label = { Text(shape.name.replace("_", " ")) }
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text("Emblem", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StampEmblem.values().take(4).forEach { emblem ->
            FilterChip(
                selected = config.emblem == emblem,
                onClick = { viewModel.updateConfig(config.copy(emblem = emblem)) },
                label = { Text(emblem.name) }
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = config.textTop,
        onValueChange = { viewModel.updateConfig(config.copy(textTop = it)) },
        label = { Text("Top Ring / Header Text") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )

    OutlinedTextField(
        value = config.textCenter,
        onValueChange = { viewModel.updateConfig(config.copy(textCenter = it)) },
        label = { Text("Center Main Text") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )

    OutlinedTextField(
        value = config.textBottom,
        onValueChange = { viewModel.updateConfig(config.copy(textBottom = it)) },
        label = { Text("Bottom Ring / Footer Text") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )

    OutlinedTextField(
        value = config.subText,
        onValueChange = { viewModel.updateConfig(config.copy(subText = it)) },
        label = { Text("Sub Text / ID") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}

@Composable
fun InkAndColorEditor(config: StampConfig, viewModel: StampViewModel) {
    Text("Ink Color", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InkColorOption.values().forEach { colorOpt ->
            FilterChip(
                selected = config.inkColor == colorOpt,
                onClick = { viewModel.updateConfig(config.copy(inkColor = colorOpt)) },
                label = { Text(colorOpt.displayName) }
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text("Fresh Ink Density: ${(config.inkDensity * 100).toInt()}%")
    Slider(
        value = config.inkDensity,
        onValueChange = { viewModel.updateConfig(config.copy(inkDensity = it), pushHistory = false) },
        valueRange = 0.2f..1.0f
    )

    Text("Ink Bleeding & Fiber Diffusion: ${(config.inkBleeding * 100).toInt()}%")
    Slider(
        value = config.inkBleeding,
        onValueChange = { viewModel.updateConfig(config.copy(inkBleeding = it), pushHistory = false) },
        valueRange = 0.0f..1.0f
    )

    Text("Edge Roughness & Imperfections: ${(config.edgeRoughness * 100).toInt()}%")
    Slider(
        value = config.edgeRoughness,
        onValueChange = { viewModel.updateConfig(config.copy(edgeRoughness = it), pushHistory = false) },
        valueRange = 0.0f..1.0f
    )

    Text("Ink Opacity: ${(config.inkOpacity * 100).toInt()}%")
    Slider(
        value = config.inkOpacity,
        onValueChange = { viewModel.updateConfig(config.copy(inkOpacity = it), pushHistory = false) },
        valueRange = 0.2f..1.0f
    )
}

@Composable
fun PaperEditor(config: StampConfig, viewModel: StampViewModel) {
    Text("Paper Background Texture", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PaperType.values().forEach { paper ->
            RadioButtonRow(
                selected = config.paperType == paper,
                text = paper.displayName,
                onClick = { viewModel.updateConfig(config.copy(paperType = paper)) }
            )
        }
    }
}

@Composable
fun TransformEditor(config: StampConfig, viewModel: StampViewModel) {
    Text("Stamp Rotation: ${config.rotation.toInt()}°")
    Slider(
        value = config.rotation,
        onValueChange = { viewModel.updateConfig(config.copy(rotation = it), pushHistory = false) },
        valueRange = -45f..45f
    )

    Text("Stamp Scale Size: ${(config.stampSize * 100).toInt()}%")
    Slider(
        value = config.stampSize,
        onValueChange = { viewModel.updateConfig(config.copy(stampSize = it), pushHistory = false) },
        valueRange = 0.6f..1.4f
    )

    Text("Border Thickness: ${config.borderThickness.toInt()}px")
    Slider(
        value = config.borderThickness,
        onValueChange = { viewModel.updateConfig(config.copy(borderThickness = it), pushHistory = false) },
        valueRange = 2f..16f
    )
}

@Composable
fun RadioButtonRow(selected: Boolean, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}
