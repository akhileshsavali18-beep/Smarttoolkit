package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.aistudio.smarttoolkit.tyvz.model.AppScreen
import com.aistudio.smarttoolkit.tyvz.model.ToolCategory
import com.aistudio.smarttoolkit.tyvz.ui.theme.toolAccents
import kotlinx.coroutines.delay

internal val ToolGap = 10.dp

// Both shelves and Search use the actual available width after screen padding.
@Composable
internal fun toolColumns(width: Dp, minimum: Dp = 136.dp): Int {
    val minWidth = minimum.value * LocalDensity.current.fontScale.coerceAtLeast(1f)
    return ((width.value + ToolGap.value) / (minWidth + ToolGap.value)).toInt().coerceIn(1, 4)
}

@Composable
internal fun ToolFavouriteButton(tool: ToolDefinition, selected: Boolean, onToggle: () -> Unit) {
    IconToggleButton(
        checked = selected,
        onCheckedChange = { onToggle() },
        modifier = Modifier.size(48.dp).testTag("pin_favorite_${tool.screen.name}")
    ) {
        Icon(
            imageVector = if (selected) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = if (selected) "Remove ${tool.title} from favourites" else "Add ${tool.title} to favourites",
            tint = if (selected) Color(0xFFE53955) else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
    }
}

private fun toolLabel(tool: ToolDefinition, titleColor: Color) = buildAnnotatedString {
    withStyle(SpanStyle(color = titleColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)) {
        append(tool.title)
    }
    append("\n")
    append(tool.description)
}

@Composable
private fun toolLabelStyle() = MaterialTheme.typography.bodySmall.copy(
    fontSize = 12.sp, lineHeight = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable
private fun ToolTile(
    tool: ToolDefinition,
    selected: Boolean,
    onToggleFavourite: (String) -> Unit,
    onOpen: (AppScreen) -> Unit,
    modifier: Modifier,
    labelHeight: Dp? = null,
    lastUsed: String? = null
) {
    val colors = MaterialTheme.colorScheme
    Card(
        onClick = { onOpen(tool.screen) },
        modifier = modifier.testTag(tool.testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.8f))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 10.dp, top = 4.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(tool.backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(tool.icon, null, tint = tool.accentColor, modifier = Modifier.size(22.dp))
            }
            ToolFavouriteButton(tool, selected) { onToggleFavourite(tool.screen.name) }
        }
        Column(Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 10.dp)) {
            Text(
                text = toolLabel(tool, colors.onSurface),
                style = toolLabelStyle(),
                modifier = if (labelHeight == null) Modifier else Modifier.heightIn(min = labelHeight),
                minLines = if (labelHeight == null) 5 else 1
            )
            if (lastUsed != null) {
                Text(lastUsed, color = tool.accentColor, fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp, lineHeight = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
internal fun ToolShelf(
    tools: List<ToolDefinition>,
    state: LazyListState,
    favourites: Set<String>,
    onToggleFavourite: (String) -> Unit,
    onOpen: (AppScreen) -> Unit,
    recentTimes: Map<String, Long>? = null
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = toolColumns(maxWidth)
        val cellWidth = (maxWidth - ToolGap * (columns - 1)) / columns
        val now = if (recentTimes != null) recentClock() else 0L
        // Measure all six recent labels, including off-screen cards, before laying out the row.
        // Use the same rounded padding as ToolTile so wraps match even on fractional densities.
        val labelHeight = if (recentTimes != null) {
            val measurer = rememberTextMeasurer()
            val style = toolLabelStyle()
            val titleColor = MaterialTheme.colorScheme.onSurface
            with(LocalDensity.current) {
                val widthPx = (cellWidth.roundToPx() - 2 * 10.dp.roundToPx()).coerceAtLeast(1)
                val tallest = tools.maxOfOrNull { tool ->
                    measurer.measure(
                        text = toolLabel(tool, titleColor),
                        style = style,
                        constraints = Constraints(maxWidth = widthPx)
                    ).size.height
                } ?: 0
                tallest.toDp()
            }
        } else null
        // Recently Used is intentionally anchored by position when the opened tool moves to the front.
        val screenKey: (ToolDefinition) -> Any = { it.screen.name }
        LazyRow(state = state, horizontalArrangement = Arrangement.spacedBy(ToolGap)) {
            items(tools, key = if (recentTimes == null) screenKey else null) { tool ->
                ToolTile(
                    tool, tool.screen.name in favourites, onToggleFavourite, onOpen, Modifier.width(cellWidth),
                    labelHeight = labelHeight,
                    lastUsed = recentTimes?.let { recentLabel(it[tool.screen.name], now) }
                )
            }
        }
    }
}

@Composable
internal fun SearchToolRow(
    tools: List<ToolDefinition>,
    columns: Int,
    favourites: Set<String>,
    onToggleFavourite: (String) -> Unit,
    onOpen: (AppScreen) -> Unit
) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(ToolGap)) {
        tools.forEach { tool ->
            ToolTile(tool, tool.screen.name in favourites, onToggleFavourite, onOpen, Modifier.weight(1f).fillMaxHeight())
        }
        repeat(columns - tools.size) { Spacer(Modifier.weight(1f)) }
    }
}

// Curated shortcuts, resolved against the visible catalogue only.
private val trendingScreens = listOf(
    AppScreen.IMAGE_RESIZER, AppScreen.IMAGE_TO_PDF,
    AppScreen.PHOTO_COMPRESSOR, AppScreen.PDF_MERGER,
    AppScreen.LOAN_EMI_CALCULATOR, AppScreen.AGE_CALCULATOR,
    AppScreen.QR_CODE_TOOL, AppScreen.GST_CALCULATOR
)

@Composable
internal fun TrendingTools(tools: List<ToolDefinition>, onOpen: (AppScreen) -> Unit) {
    val picks = trendingScreens.mapNotNull { screen -> tools.find { it.screen == screen } }
    if (picks.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Trending", fontWeight = FontWeight.Bold)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = toolColumns(maxWidth)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                picks.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { tool ->
                            Surface(
                                onClick = { onOpen(tool.screen) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                shape = RoundedCornerShape(24.dp),
                                color = colors.primary.copy(alpha = 0.06f),
                                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.4f))
                            ) {
                                Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.TrendingUp, null, Modifier.size(16.dp), tint = colors.primary)
                                    Spacer(Modifier.width(6.dp))
                                    Text(tool.title, color = colors.onSurface, fontSize = 12.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
internal fun HomeCategories(tools: List<ToolDefinition>, onOpen: (ToolCategory) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = toolColumns(maxWidth, minimum = 148.dp)
        Column(verticalArrangement = Arrangement.spacedBy(ToolGap)) {
            tools.groupBy { it.category }.entries.chunked(columns).forEach { group ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ToolGap)) {
                    group.forEach { (category, entries) ->
                        val accents = MaterialTheme.colorScheme.toolAccents
                        val (icon, accent) = when (category) {
                            ToolCategory.IMAGE_TOOLS -> Icons.Default.Image to accents.purple
                            ToolCategory.PDF_TOOLS -> Icons.Default.PictureAsPdf to accents.rose
                            ToolCategory.QR_SCANNER -> Icons.Default.QrCode to accents.teal
                            ToolCategory.FINANCE_BUSINESS -> Icons.Default.AccountBalance to accents.green
                            ToolCategory.DAILY_UTILITIES -> Icons.Default.Build to accents.orange
                            ToolCategory.MATH_EDUCATION -> Icons.Default.School to accents.blue
                            else -> Icons.Default.Category to accents.slate
                        }
                        Card(
                            onClick = { onOpen(category) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                        ) {
                            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                                    Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(category.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 17.sp,
                                        minLines = 2)
                                    Spacer(Modifier.height(4.dp))
                                    Text(if (entries.size == 1) "1 tool" else "${entries.size} tools",
                                        color = accent, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                    repeat(columns - group.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun recentClock(): Long {
    val owner = LocalLifecycleOwner.current
    val now by produceState(initialValue = System.currentTimeMillis(), key1 = owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                value = System.currentTimeMillis()
                delay(30_000L)
            }
        }
    }
    return now
}

private fun recentLabel(time: Long?, now: Long): String = when {
    time == null || time <= 0L -> "Time unavailable"
    now - time in 0L until DateUtils.MINUTE_IN_MILLIS -> "Just now"
    else -> DateUtils.getRelativeTimeSpanString(time, now, DateUtils.MINUTE_IN_MILLIS).toString()
}
