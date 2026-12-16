package com.aistudio.smarttoolkit.tyvz.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Use accents on neutral surfaces and on tints up to 15%. For a solid accent
// background use onPrimary for its text and icons in both APS themes.
@Immutable
internal class ToolAccents(
    val blue: Color,
    val teal: Color,
    val orange: Color,
    val sky: Color,
    val indigo: Color,
    val slate: Color,
    val purple: Color,
    val violet: Color,
    val green: Color,
    val amber: Color,
    val rose: Color,
    val emerald: Color,
)

private val lightAccents = ToolAccents(
    blue = ApsBlueDark,
    teal = Color(0xFF0F695F),
    orange = Color(0xFFAC3708),
    sky = Color(0xFF075F92),
    indigo = Color(0xFF4338CA),
    slate = Slate600,
    purple = Color(0xFF7E22CE),
    violet = Color(0xFF6D28D9),
    green = Color(0xFF15703D),
    amber = Color(0xFF924B08),
    rose = Color(0xFFB5123C),
    emerald = Color(0xFF04694F),
)

private val darkAccents = ToolAccents(
    blue = ApsBlueLight,
    teal = Color(0xFF5EEAD4),
    orange = Color(0xFFFDBA74),
    sky = Color(0xFF7DD3FC),
    indigo = Color(0xFFA5B4FC),
    slate = Color(0xFFCBD5E1),
    purple = Color(0xFFD8B4FE),
    violet = Color(0xFFC4B5FD),
    green = Color(0xFF86EFAC),
    amber = Color(0xFFFCD34D),
    rose = Color(0xFFFDA4AF),
    emerald = Color(0xFF6EE7B7),
)

// Follow the selected app theme even if the device uses a different mode.
internal val ColorScheme.toolAccents: ToolAccents
    get() = if (background.luminance() < 0.5f) darkAccents else lightAccents
