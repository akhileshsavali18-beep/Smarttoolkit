package com.aistudio.smarttoolkit.tyvz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.ui.theme.ApsBlue
import com.aistudio.smarttoolkit.tyvz.ui.theme.ApsBlueContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ImageToolHeader(title: String, busy: Boolean, onBack: () -> Unit, onReset: () -> Unit) {
    CenterAlignedTopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, maxLines = 2, textAlign = TextAlign.Center) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
        actions = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderActions();  IconButton(onClick = onReset, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") } },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )
}

@Composable
internal fun ImageToolCard(content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
internal fun ImageToolPicker(title: String, selected: Boolean, busy: Boolean, kannada: Boolean, onPick: () -> Unit) {
    val (icon, description) = when (title) {
        "Image Cropper" -> Icons.Default.Crop to "Select and crop the part of your image you need"
        "Image Converter" -> Icons.Default.Transform to "Convert images to JPG, PNG or WEBP"
        "Image Rotate" -> Icons.Default.RotateRight to "Rotate your image to the desired angle"
        "Image Flip" -> Icons.Default.Flip to "Mirror your image horizontally or vertically"
        "Image Watermark" -> Icons.Default.BrandingWatermark to "Add a text watermark to your image"
        "Image Metadata Viewer" -> Icons.Default.Info to "View available image and camera information"
        "Image Metadata Remover" -> Icons.Default.DeleteSweep to "Export a new image without copying original metadata"
        else -> Icons.Default.Collections to "Combine two to eight images into one"
    }
    ImageToolCard {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!selected) {
                Box(Modifier.size(64.dp).clip(CircleShape).background(ApsBlueContainer), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = ApsBlue, modifier = Modifier.size(32.dp))
                }
                Text(if (kannada) "ಚಿತ್ರ ಆಯ್ಕೆಮಾಡಿ" else if (title == "Image Merger") "Select Images to Merge" else "Select an Image", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(if (kannada) "ಗ್ಯಾಲರಿಯಿಂದ ಚಿತ್ರವನ್ನು ಆಯ್ಕೆಮಾಡಿ" else description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
            Button(onClick = onPick, enabled = !busy, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = ApsBlue)) {
                Icon(Icons.Default.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (kannada) "ಗ್ಯಾಲರಿಯಿಂದ ಆಯ್ಕೆಮಾಡಿ" else if (selected) "Change Photo" else "Choose from Gallery", fontWeight = FontWeight.Bold)
            }
        }
    }
}
