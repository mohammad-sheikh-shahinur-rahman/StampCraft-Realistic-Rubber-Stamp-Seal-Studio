package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.model.StampConfig
import com.example.rendering.StampRenderer
import com.example.utils.ExportUtils

@Composable
fun ExportDialog(
    context: android.content.Context,
    config: StampConfig,
    onDismiss: () -> Unit
) {
    var selectedFormat by remember { mutableStateOf("PNG") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Export Stamp Impression") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Choose export format:")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedFormat == "PNG",
                        onClick = { selectedFormat = "PNG" },
                        label = { Text("Paper PNG") }
                    )
                    FilterChip(
                        selected = selectedFormat == "TRANSPARENT",
                        onClick = { selectedFormat = "TRANSPARENT" },
                        label = { Text("Transparent PNG") }
                    )
                    FilterChip(
                        selected = selectedFormat == "JPEG",
                        onClick = { selectedFormat = "JPEG" },
                        label = { Text("JPEG") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val bitmap = if (selectedFormat == "TRANSPARENT") {
                        StampRenderer.renderStampOnlyBitmap(context, config)
                    } else {
                        StampRenderer.renderStampBitmap(context, config)
                    }
                    val intent = ExportUtils.saveAndShareBitmap(context, bitmap, if (selectedFormat == "TRANSPARENT") "PNG" else selectedFormat)
                    if (intent != null) {
                        context.startActivity(android.content.Intent.createChooser(intent, "Share Stamp Impression"))
                    }
                    onDismiss()
                }
            ) {
                Text("Export & Share")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
