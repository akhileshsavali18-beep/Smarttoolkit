package com.aistudio.smarttoolkit.tyvz.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickAccessEditor(
    tools: List<ToolDefinition>,
    saved: List<String>,
    onCancel: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    val byId = tools.associateBy { it.screen.name }
    var slots by rememberSaveable { mutableStateOf(ArrayList(saved)) }
    var query by rememberSaveable { mutableStateOf("") }
    val selected = slots.filter { it in byId }.distinct()
    val full = selected.size == 4
    val matches = tools.filter {
        it.screen.name !in selected &&
            (it.title.contains(query.trim(), true) || it.category.title.contains(query.trim(), true))
    }
    val list = rememberLazyListState()
    LaunchedEffect(query, slots) { list.scrollToItem(0) }

    ModalBottomSheet(
        onDismissRequest = onCancel,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = null
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.92f).imePadding().padding(horizontal = 16.dp)) {
            Box(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 10.dp)
                .size(38.dp, 4.dp).background(colors.outlineVariant, CircleShape))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Quick Access", Modifier.weight(1f), fontWeight = FontWeight.Bold,
                    fontSize = 21.sp, color = colors.onSurface)
                Text("${selected.size} / 4", Modifier.background(colors.primary.copy(.1f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 5.dp), color = colors.primary,
                    fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(Modifier.height(10.dp))
            LazyColumn(Modifier.weight(1f), state = list, verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp)) {
                item(key = "selection") {
                    Text(if (full) "Remove a shortcut to choose another." else "Choose four shortcuts for Home.",
                        color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    repeat(2) { row ->
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(2) { column ->
                                val index = row * 2 + column
                                val tool = byId[slots[index]]
                                Surface(
                                    onClick = { slots = ArrayList(slots).apply { set(index, "") } },
                                    enabled = tool != null,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(15.dp),
                                    color = colors.primary.copy(if (tool == null) .025f else .07f),
                                    border = BorderStroke(1.dp, if (tool == null) colors.outlineVariant else colors.primary.copy(.55f))
                                ) {
                                    Row(Modifier.heightIn(min = 62.dp).padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically) {
                                        if (tool != null) {
                                            Icon(tool.icon, null, Modifier.size(21.dp), tint = tool.accentColor)
                                            Text(tool.title, Modifier.weight(1f).padding(horizontal = 6.dp),
                                                fontSize = 12.sp, lineHeight = 16.sp, maxLines = 3,
                                                overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                                            Icon(Icons.Default.RemoveCircleOutline, "Remove ${tool.title}",
                                                Modifier.size(18.dp), tint = colors.primary)
                                        } else {
                                            Text("Slot ${index + 1}", color = colors.onSurfaceVariant, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item(key = "search") {
                    Column(Modifier.padding(top = 6.dp)) {
                        ActivitySearch(query, "Search tools or categories") { query = it }
                    }
                }
                if (matches.isEmpty()) item {
                    Text("No other tools found. Try another search.", Modifier.padding(12.dp),
                        color = colors.onSurfaceVariant)
                }
                items(matches, key = { it.screen.name }) { tool ->
                    Surface(onClick = {
                        val vacant = slots.indexOfFirst { it !in byId }
                        if (vacant >= 0 && tool.screen.name !in slots) {
                            slots = ArrayList(slots).apply { set(vacant, tool.screen.name) }
                            focus.clearFocus()
                            query = ""
                        }
                    }, enabled = !full, color = colors.surface,
                        shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, colors.outlineVariant)) {
                        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(38.dp).background(tool.backgroundColor, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center) {
                                Icon(tool.icon, null, Modifier.size(23.dp), tint = tool.accentColor)
                            }
                            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text(tool.title, fontSize = 15.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold)
                                Text(tool.category.title, color = colors.onSurfaceVariant, fontSize = 12.sp, lineHeight = 16.sp)
                            }
                            Icon(Icons.Default.AddCircle, "Add ${tool.title}", tint = if (full) colors.outlineVariant else colors.primary)
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.outlineVariant)
            Row(Modifier.padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Cancel") }
                Button(onClick = { onSave(selected) }, enabled = full && selected != saved,
                    modifier = Modifier.weight(1.6f).heightIn(min = 48.dp)) {
                    Text("Save changes", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
