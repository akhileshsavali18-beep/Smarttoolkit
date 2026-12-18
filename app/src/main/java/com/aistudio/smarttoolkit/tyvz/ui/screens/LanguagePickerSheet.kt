package com.aistudio.smarttoolkit.tyvz.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.model.AppLanguage
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LanguagePickerSheet(
    current: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = colors.surface
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Translate, null, tint = colors.primary)
            Text("App language", Modifier.weight(1f).padding(horizontal = 12.dp),
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close language selection") }
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false).selectableGroup(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AppLanguage.values().toList(), key = { it.name }) { option ->
                val selected = current == option
                val englishName = option.name.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) colors.primaryContainer else colors.surface,
                    border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant)
                ) {
                    Row(
                        Modifier.fillMaxWidth()
                            .selectable(selected, role = Role.RadioButton, onClick = { onSelect(option) })
                            .testTag("language_${option.name}")
                            .heightIn(min = 62.dp)
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(option.nativeName, style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) colors.onPrimaryContainer else colors.onSurface)
                            if (englishName != option.nativeName) {
                                Text(englishName, style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant)
                            }
                        }
                        RadioButton(selected = selected, onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = colors.onPrimaryContainer))
                    }
                }
            }
        }
    }
}
