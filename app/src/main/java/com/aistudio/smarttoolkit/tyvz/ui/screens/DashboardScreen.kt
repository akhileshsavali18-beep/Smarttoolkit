package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.aistudio.smarttoolkit.tyvz.ads.AdManager
import com.aistudio.smarttoolkit.tyvz.ads.ConsentManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.filled.Build
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.BrandingWatermark
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.smarttoolkit.tyvz.R
import com.aistudio.smarttoolkit.tyvz.ads.StickyBannerAd
import com.aistudio.smarttoolkit.tyvz.billing.BillingManager
import com.aistudio.smarttoolkit.tyvz.ui.components.ProUpgradeDialog
import com.aistudio.smarttoolkit.tyvz.model.AppPreferencesManager
import com.aistudio.smarttoolkit.tyvz.model.AppLanguage
import com.aistudio.smarttoolkit.tyvz.model.AppScreen
import com.aistudio.smarttoolkit.tyvz.model.ThemeMode
import com.aistudio.smarttoolkit.tyvz.model.ToolCategory
import com.aistudio.smarttoolkit.tyvz.update.UpdateInfo
import com.aistudio.smarttoolkit.tyvz.update.UpdateManager
import com.aistudio.smarttoolkit.tyvz.ui.theme.ApsBlue
import com.aistudio.smarttoolkit.tyvz.ui.theme.AreaEmerald
import com.aistudio.smarttoolkit.tyvz.ui.theme.AreaEmeraldBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.Base64Slate
import com.aistudio.smarttoolkit.tyvz.ui.theme.Base64SlateBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.BmiTeal
import com.aistudio.smarttoolkit.tyvz.ui.theme.BmiTealBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.BodyFatRose
import com.aistudio.smarttoolkit.tyvz.ui.theme.BodyFatRoseBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.BreathingCyan
import com.aistudio.smarttoolkit.tyvz.ui.theme.BreathingCyanBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.CompassTeal
import com.aistudio.smarttoolkit.tyvz.ui.theme.CompassTealBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.DataBlue
import com.aistudio.smarttoolkit.tyvz.ui.theme.DataBlueBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.DeadPixelDark
import com.aistudio.smarttoolkit.tyvz.ui.theme.DeadPixelDarkBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.DecisionPink
import com.aistudio.smarttoolkit.tyvz.ui.theme.DecisionPinkBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.DuplicateCyan
import com.aistudio.smarttoolkit.tyvz.ui.theme.DuplicateCyanBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.HeartRateRed
import com.aistudio.smarttoolkit.tyvz.ui.theme.HeartRateRedBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.IdealWeightViolet
import com.aistudio.smarttoolkit.tyvz.ui.theme.IdealWeightVioletBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.InverterViolet
import com.aistudio.smarttoolkit.tyvz.ui.theme.InverterVioletBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.LevelLime
import com.aistudio.smarttoolkit.tyvz.ui.theme.LevelLimeBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.MorseCodeAmber
import com.aistudio.smarttoolkit.tyvz.ui.theme.MorseCodeAmberBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.NumberBasePurple
import com.aistudio.smarttoolkit.tyvz.ui.theme.NumberBasePurpleBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.RomanGold
import com.aistudio.smarttoolkit.tyvz.ui.theme.RomanGoldBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.ScreenLightYellow
import com.aistudio.smarttoolkit.tyvz.ui.theme.ScreenLightYellowBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.SlugIndigo
import com.aistudio.smarttoolkit.tyvz.ui.theme.SlugIndigoBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.SoundMeterCyan
import com.aistudio.smarttoolkit.tyvz.ui.theme.SoundMeterCyanBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.SpeedOrange
import com.aistudio.smarttoolkit.tyvz.ui.theme.SpeedOrangeBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.UrlTeal
import com.aistudio.smarttoolkit.tyvz.ui.theme.UrlTealBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.WhiteboardBlue
import com.aistudio.smarttoolkit.tyvz.ui.theme.WhiteboardBlueBg
import com.aistudio.smarttoolkit.tyvz.ui.theme.toolAccents
import com.aistudio.smarttoolkit.tyvz.utils.HapticUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val V1_VISIBLE_CATEGORIES = setOf(
    ToolCategory.DAILY_UTILITIES,
    ToolCategory.MATH_EDUCATION,
    ToolCategory.FINANCE_BUSINESS,
    ToolCategory.QR_SCANNER,
    ToolCategory.PDF_TOOLS,
    ToolCategory.IMAGE_TOOLS
)

// V1 hides Decision Maker / Choice Maker without deleting its implementation.
private val V1_HIDDEN_SCREENS = setOf(AppScreen.DECISION_MAKER)

data class ToolDefinition(
    val screen: AppScreen,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val category: ToolCategory,
    val accentColor: Color,
    val backgroundColor: Color = accentColor.copy(alpha = 0.10f),
    val testTag: String
)

enum class NavTab(val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    CATEGORIES("Categories", Icons.Filled.Category, Icons.Outlined.Category),
    FAVOURITES("Favourites", Icons.Filled.Favorite, Icons.Filled.FavoriteBorder),
    HISTORY("History", Icons.Filled.History, Icons.Filled.History),
    PROFILE("Settings", Icons.Filled.Settings, Icons.Outlined.Settings);

    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.KANNADA -> when (this) { HOME -> "ಮುಖಪುಟ"; CATEGORIES -> "ವಿಭಾಗಗಳು"; FAVOURITES -> "ಮೆಚ್ಚಿನವು"; PROFILE -> "ಸೆಟ್ಟಿಂಗ್ಸ್"; HISTORY -> "ಇತಿಹಾಸ" }
        AppLanguage.TELUGU -> when (this) { HOME -> "హోమ్"; CATEGORIES -> "వర్గాలు"; FAVOURITES -> "ఇష్టమైనవి"; PROFILE -> "సెట్టింగ్స్"; HISTORY -> "చరిత్ర" }
        AppLanguage.TAMIL -> when (this) { HOME -> "முகப்பு"; CATEGORIES -> "வகைகள்"; FAVOURITES -> "பிடித்தவை"; PROFILE -> "அமைப்புகள்"; HISTORY -> "வரலாறு" }
        AppLanguage.MARATHI -> when (this) { HOME -> "मुख्यपृष्ठ"; CATEGORIES -> "विभाग"; FAVOURITES -> "आवडते"; PROFILE -> "सेटिंग्ज"; HISTORY -> "इतिहास" }
        AppLanguage.HINDI -> when (this) { HOME -> "होम"; CATEGORIES -> "श्रेणियाँ"; FAVOURITES -> "पसंदीदा"; PROFILE -> "सेटिंग्स"; HISTORY -> "इतिहास" }
        else -> title
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    billingManager: BillingManager,
    onNavigateToTool: (AppScreen) -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = true
) {
    val context = LocalContext.current
    val isPremium by billingManager.isPremium.collectAsState()
    val preferencesManager = remember { AppPreferencesManager.getInstance(context) }
    val favoriteScreens by preferencesManager.favoriteTools.collectAsState()
    val recentScreenNames by preferencesManager.recentTools.collectAsState()
    val themeMode by preferencesManager.themeMode.collectAsState()
    val appLanguage by preferencesManager.language.collectAsState()
    val isCurrentlyDark = themeMode == ThemeMode.DARK
    var showLanguageMenu by remember { mutableStateOf(false) }
    var showProDialog by remember { mutableStateOf(false) }

    var navigation by rememberSaveable(stateSaver = DashboardNavigation.Saver) {
        mutableStateOf(DashboardNavigation())
    }
    val activeTab = navigation.activeTab
    val homeSearchOpen = activeTab == NavTab.HOME && navigation.homePage == HomePage.SEARCH
    val tabStates = rememberSaveableStateHolder()

    // Only the foreground dashboard should intercept Back during a screen transition.
    BackHandler(enabled = isActive && navigation.canGoBack) {
        navigation = navigation.back()
    }

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showCoffeeDialog by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var updateProgress by remember { mutableStateOf(0) }
    val updateScope = rememberCoroutineScope()

    fun checkForUpdate(showNoUpdateMessage: Boolean = false) {
        updateScope.launch {
            val result = UpdateManager.checkForUpdate()
            if (result != null) {
                updateInfo = result
            } else if (showNoUpdateMessage) {
                Toast.makeText(context, "You are using the latest APS TOOLS version.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        checkForUpdate()
    }

    val savedHistory by preferencesManager.history.collectAsState()
    var confirmHistoryClear by remember { mutableStateOf(false) }
    if (confirmHistoryClear) {
        AlertDialog(onDismissRequest = { confirmHistoryClear = false },
            title = { Text("Delete all history?") },
            text = { Text("All saved results will be deleted from this device. Recently used tools will not be affected.") },
            confirmButton = { TextButton(onClick = { preferencesManager.clearHistory(); confirmHistoryClear = false }) { Text("Delete All", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { confirmHistoryClear = false }) { Text("Cancel") } })
    }

    val accents = MaterialTheme.colorScheme.toolAccents
    val allTools = remember(accents) {
        listOf(
            // Category 1: Media & Documents (4 tools)
            ToolDefinition(
                screen = AppScreen.PHOTO_COMPRESSOR,
                title = "Photo Compressor",
                description = "Compress KB/MB file size up to 90% while keeping sharp clarity.",
                icon = Icons.Default.Compress,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_compressor"
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_RESIZER,
                title = "Image Resizer",
                description = "Custom dimensions, pixels, aspect ratio lock, and quick presets.",
                icon = Icons.Default.AspectRatio,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_resizer"
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_CROPPER,
                title = "Image Cropper",
                description = "Crop images using pixel coordinates.",
                icon = Icons.Default.Crop,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_image_cropper"
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_CONVERTER,
                title = "Image Converter",
                description = "Convert images to JPG, PNG or WEBP.",
                icon = Icons.Default.Transform,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_image_converter"
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_ROTATE,
                title = "Image Rotate",
                description = "Rotate images by 90, 180 or 270 degrees.",
                icon = Icons.Default.RotateRight,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_image_rotate"
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_FLIP,
                title = "Image Flip",
                description = "Flip images horizontally or vertically.",
                icon = Icons.Default.Flip,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_image_flip"
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_WATERMARK,
                title = "Image Watermark",
                description = "Add a text watermark to an image.",
                icon = Icons.Default.BrandingWatermark,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_image_watermark"
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_METADATA_VIEWER,
                title = "Image Metadata Viewer",
                description = "View image dimensions and available metadata.",
                icon = Icons.Default.Info,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_image_metadata_viewer"
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_METADATA_REMOVER,
                title = "Image Metadata Remover",
                description = "Export a new PNG without copying source metadata.",
                icon = Icons.Default.DeleteSweep,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_image_metadata_remover"
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_MERGER,
                title = "Image Merger",
                description = "Combine 2 to 8 images horizontally or vertically.",
                icon = Icons.Default.Collections,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_image_merger"
            ),
            ToolDefinition(
                screen = AppScreen.PDF_UNLOCK,
                title = "PDF Unlock",
                description = "Remove PDF password protection with the correct password.",
                icon = Icons.Default.LockOpen,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_pdf_unlock"
            ),
            ToolDefinition(
                screen = AppScreen.PDF_PROTECT,
                title = "PDF Password Protect",
                description = "Encrypt PDF files with a password offline.",
                icon = Icons.Default.Lock,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_pdf_protect"
            ),
            ToolDefinition(
                screen = AppScreen.PDF_WATERMARK,
                title = "PDF Watermark",
                description = "Add a custom text watermark to PDF pages offline.",
                icon = Icons.Default.BrandingWatermark,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_pdf_watermark"
            ),
            ToolDefinition(
                screen = AppScreen.PDF_REORDER,
                title = "PDF Reorder",
                description = "Change the order of PDF pages offline.",
                icon = Icons.Default.SwapVert,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_pdf_reorder"
            ),
            ToolDefinition(
                screen = AppScreen.PDF_ROTATE,
                title = "PDF Rotate",
                description = "Rotate selected PDF pages by 90, 180 or 270 degrees.",
                icon = Icons.Default.RotateRight,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_pdf_rotate"
            ),
            ToolDefinition(
                screen = AppScreen.PDF_EXTRACTOR,
                title = "PDF Page Extractor",
                description = "Extract selected PDF pages and ranges offline.",
                icon = Icons.Default.ContentCopy,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_pdf_extractor"
            ),
            ToolDefinition(
                screen = AppScreen.PDF_COMPRESSOR,
                title = "PDF Compressor",
                description = "Reduce PDF file size offline.",
                icon = Icons.Default.Compress,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_pdf_compressor"
            ),
            ToolDefinition(
                screen = AppScreen.PDF_TO_IMAGE,
                title = "PDF to Image",
                description = "Convert PDF pages to JPG or PNG offline.",
                icon = Icons.Default.Image,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_pdf_to_image"
            ),
            ToolDefinition(
                screen = AppScreen.PDF_SPLITTER,
                title = "PDF Splitter",
                description = "Split a PDF into smaller documents offline.",
                icon = Icons.Default.ContentCut,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_pdf_splitter"
            ),
            ToolDefinition(
                screen = AppScreen.PDF_MERGER,
                title = "PDF Merger",
                description = "Combine multiple PDF files offline.",
                icon = Icons.Default.MergeType,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_pdf_merger"
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_TO_PDF,
                title = "Image to PDF Converter",
                description = "Multi-image PDF creation with custom quality & A4 sizing.",
                icon = Icons.Default.PictureAsPdf,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_image_to_pdf"
            ),
            ToolDefinition(
                screen = AppScreen.SCAN_HISTORY,
                title = "Scan History",
                description = "View and manage manually saved QR and barcode scans.",
                icon = Icons.Default.History,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.indigo,
                testTag = "tool_card_scan_history"
            ),
            ToolDefinition(
                screen = AppScreen.CONTACT_QR_GENERATOR,
                title = "Contact QR Generator",
                description = "Create a digital contact card as a QR code.",
                icon = Icons.Default.Person,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.indigo,
                testTag = "tool_card_contact_qr"
            ),
            ToolDefinition(
                screen = AppScreen.QR_IMAGE_SCANNER,
                title = "QR Scanner from Image",
                description = "Read QR codes from saved images and screenshots offline.",
                icon = Icons.Default.Image,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.indigo,
                testTag = "tool_card_qr_image_scanner"
            ),
            ToolDefinition(
                screen = AppScreen.WIFI_QR_GENERATOR,
                title = "Wi-Fi QR Generator",
                description = "Create a QR code for Wi-Fi access offline.",
                icon = Icons.Default.Wifi,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.indigo,
                testTag = "tool_card_wifi_qr"
            ),
            ToolDefinition(
                screen = AppScreen.BARCODE_SCANNER,
                title = "Barcode Scanner",
                description = "Scan product barcodes from camera or photos offline.",
                icon = Icons.Default.QrCodeScanner,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.indigo,
                testTag = "tool_card_barcode_scanner"
            ),
            ToolDefinition(
                screen = AppScreen.BARCODE_GENERATOR,
                title = "Barcode Generator",
                description = "Generate CODE 128, CODE 39, EAN and UPC barcodes offline.",
                icon = Icons.Default.ViewWeek,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.indigo,
                testTag = "tool_card_barcode_generator"
            ),
            ToolDefinition(
                screen = AppScreen.QR_CODE_TOOL,
                title = "QR Code Generator & Scanner",
                description = "Generate crisp custom QR codes and scan instantly from camera or gallery.",
                icon = Icons.Default.QrCode,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.indigo,
                testTag = "tool_card_qr"
            ),

            // Category 2: Finance & Shopping (4 tools)
            ToolDefinition(
                screen = AppScreen.GST_CALCULATOR,
                title = "GST Calculator",
                description = "Inclusive and exclusive modes with 5%, 12%, 18%, 28% slabs and CGST/SGST split.",
                icon = Icons.Default.ReceiptLong,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.blue,
                testTag = "tool_card_gst"
            ),
            ToolDefinition(
                screen = AppScreen.LOAN_EMI_CALCULATOR,
                title = "Loan / EMI Calculator",
                description = "Principal, interest rate, and tenure monthly EMI & payment amortization.",
                icon = Icons.Default.AccountBalance,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.teal,
                testTag = "tool_card_emi"
            ),
            ToolDefinition(
                screen = AppScreen.DISCOUNT_CALCULATOR,
                title = "Discount Calculator",
                description = "Original price, discount %, and final sale price with savings breakdown.",
                icon = Icons.Default.LocalOffer,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.purple,
                testTag = "tool_card_discount"
            ),
            ToolDefinition(
                screen = AppScreen.SPLIT_BILL,
                title = "Bill Splitter & Tip Calculator",
                description = "Split restaurant bills, custom tip %, and round off share per person.",
                icon = Icons.Default.Payments,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.sky,
                testTag = "tool_card_split_bill"
            ),

            // Category 3: Daily Utilities & Health (4 tools)
            ToolDefinition(
                screen = AppScreen.AGE_CALCULATOR,
                title = "Age Calculator",
                description = "Exact age in years, months, days, and next birthday countdown.",
                icon = Icons.Default.Cake,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = accents.orange,
                testTag = "tool_card_age"
            ),
            ToolDefinition(
                screen = AppScreen.BMI_CALCULATOR,
                title = "BMI & Health Metric Calculator",
                description = "Height and weight BMI status, category gauge, and ideal weight range.",
                icon = Icons.Default.FitnessCenter,
                category = ToolCategory.HEALTH_FITNESS,
                accentColor = BmiTeal,
                backgroundColor = BmiTealBg,
                testTag = "tool_card_bmi"
            ),
            ToolDefinition(
                screen = AppScreen.UNIT_CONVERTER,
                title = "Unit Converter",
                description = "Convert Length, Weight, and Temperature units with multi-unit breakdown.",
                icon = Icons.Default.Straighten,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = accents.sky,
                testTag = "tool_card_unit_converter"
            ),
            ToolDefinition(
                screen = AppScreen.TALLY_COUNTER,
                title = "Digital Tally Counter",
                description = "Vibration tap count, customizable increments, and reset controls.",
                icon = Icons.Default.TouchApp,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = accents.violet,
                testTag = "tool_card_tally"
            ),

            // Batch 2: Finance & Math (4 tools)
            ToolDefinition(
                screen = AppScreen.PERCENTAGE_CALCULATOR,
                title = "Percentage Calculator",
                description = "Quick % of value, increase/decrease %, and ratio percentage calculator.",
                icon = Icons.Default.Percent,
                category = ToolCategory.MATH_EDUCATION,
                accentColor = accents.orange,
                testTag = "tool_card_percentage"
            ),
            ToolDefinition(
                screen = AppScreen.PROFIT_LOSS_CALCULATOR,
                title = "Profit & Loss Calculator",
                description = "Cost price, selling price, margin %, profit/loss breakdown with tax option.",
                icon = Icons.Default.TrendingUp,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.green,
                testTag = "tool_card_profit_loss"
            ),
            ToolDefinition(
                screen = AppScreen.CGPA_PERCENTAGE_CALCULATOR,
                title = "CGPA to Percentage Calculator",
                description = "Convert GPA/CGPA to percentage with custom university formula multiplier.",
                icon = Icons.Default.School,
                category = ToolCategory.MATH_EDUCATION,
                accentColor = accents.indigo,
                testTag = "tool_card_cgpa"
            ),
            ToolDefinition(
                screen = AppScreen.FUEL_COST_PLANNER,
                title = "Fuel Cost & Mileage Planner",
                description = "Trip distance, fuel mileage economy, total liters and passenger split cost.",
                icon = Icons.Default.LocalGasStation,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.amber,
                testTag = "tool_card_fuel_cost"
            ),

            // Batch 2: Daily Utilities & Device Sensors (4 tools)
            ToolDefinition(
                screen = AppScreen.COMPASS_TOOL,
                title = "Compass & Direction Finder",
                description = "Precise magnetic azimuth heading dial, cardinal directions and sensor readout.",
                icon = Icons.Default.Explore,
                category = ToolCategory.DEVICE_SENSORS,
                accentColor = CompassTeal,
                backgroundColor = CompassTealBg,
                testTag = "tool_card_compass"
            ),
            ToolDefinition(
                screen = AppScreen.BUBBLE_LEVEL,
                title = "Bubble Level (Spirit Level)",
                description = "Dual-axis accelerometer surface tilt level with calibration & haptic lock.",
                icon = Icons.Default.Speed,
                category = ToolCategory.DEVICE_SENSORS,
                accentColor = LevelLime,
                backgroundColor = LevelLimeBg,
                testTag = "tool_card_bubble_level"
            ),
            ToolDefinition(
                screen = AppScreen.DAY_FINDER,
                title = "Day Finder",
                description = "Pick any past or future date for exact day of week, leap year & facts.",
                icon = Icons.Default.Event,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = accents.blue,
                testTag = "tool_card_day_finder"
            ),
            ToolDefinition(
                screen = AppScreen.WORLD_CLOCK,
                title = "World Clock / Timezone Difference",
                description = "Interactive timezone slider, global cities comparison, and day/night clocks.",
                icon = Icons.Default.Public,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = accents.violet,
                testTag = "tool_card_world_clock"
            ),

            // Batch 2: Health & Fitness (4 tools)
            ToolDefinition(
                screen = AppScreen.IDEAL_BODY_WEIGHT,
                title = "Ideal Body Weight Calculator",
                description = "Devine, Robinson, and Miller clinical formulas by gender and body frame.",
                icon = Icons.Default.FitnessCenter,
                category = ToolCategory.HEALTH_FITNESS,
                accentColor = IdealWeightViolet,
                backgroundColor = IdealWeightVioletBg,
                testTag = "tool_card_ideal_weight"
            ),
            ToolDefinition(
                screen = AppScreen.BODY_FAT_ESTIMATOR,
                title = "Body Fat Percentage Estimator",
                description = "U.S. Navy circumference standard calculation with lean vs fat mass breakdown.",
                icon = Icons.Default.MonitorWeight,
                category = ToolCategory.HEALTH_FITNESS,
                accentColor = BodyFatRose,
                backgroundColor = BodyFatRoseBg,
                testTag = "tool_card_body_fat"
            ),
            ToolDefinition(
                screen = AppScreen.BREATHING_EXERCISE,
                title = "Breathing Exercise Guide",
                description = "Pulsating visual guide for 4-7-8 relaxation and stress-relief rhythm.",
                icon = Icons.Default.Air,
                category = ToolCategory.HEALTH_FITNESS,
                accentColor = BreathingCyan,
                backgroundColor = BreathingCyanBg,
                testTag = "tool_card_breathing"
            ),
            ToolDefinition(
                screen = AppScreen.HEART_RATE_ZONES,
                title = "Target Heart Rate Zones",
                description = "5 cardio training intensity zones, Tanaka formula, and maximum heart rate.",
                icon = Icons.Default.Favorite,
                category = ToolCategory.HEALTH_FITNESS,
                accentColor = HeartRateRed,
                backgroundColor = HeartRateRedBg,
                testTag = "tool_card_heart_rate"
            ),

            // Batch 2: Science & Converters (3 tools)
            ToolDefinition(
                screen = AppScreen.AREA_CONVERTER,
                title = "Area & Land Converter",
                description = "Sq ft, sq m, acres, guntha, hectares, bigha, and full unit breakdown.",
                icon = Icons.Default.SquareFoot,
                category = ToolCategory.SCIENCE_CONVERTERS,
                accentColor = AreaEmerald,
                backgroundColor = AreaEmeraldBg,
                testTag = "tool_card_area_converter"
            ),
            ToolDefinition(
                screen = AppScreen.DATA_STORAGE_CONVERTER,
                title = "Data & Storage Converter",
                description = "Binary (1024) vs Decimal (1000) storage conversion and download speed estimator.",
                icon = Icons.Default.SdStorage,
                category = ToolCategory.SCIENCE_CONVERTERS,
                accentColor = DataBlue,
                backgroundColor = DataBlueBg,
                testTag = "tool_card_data_converter"
            ),
            ToolDefinition(
                screen = AppScreen.ROMAN_NUMERAL_CONVERTER,
                title = "Roman Numeral Converter",
                description = "Bi-directional numbers to Roman numerals conversion with quick keypad.",
                icon = Icons.Default.FormatListNumbered,
                category = ToolCategory.SCIENCE_CONVERTERS,
                accentColor = RomanGold,
                backgroundColor = RomanGoldBg,
                testTag = "tool_card_roman_numerals"
            ),

            // Notes and word count
            ToolDefinition(
                screen = AppScreen.NOTES_COUNTER,
                title = "Notes & Word Counter",
                description = "Count words, characters, sentences and paragraphs, and estimate reading time.",
                icon = Icons.Default.Notes,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.slate,
                testTag = "tool_card_notes_counter"
            ),

            // Batch 3: Text & Developer Utilities (4 tools)
            ToolDefinition(
                screen = AppScreen.BASE64_TOOL,
                title = "Base64 Encoder / Decoder",
                description = "Convert plain text to Base64 and decode Base64 back to plain text offline.",
                icon = Icons.Default.Code,
                category = ToolCategory.TEXT_DEVELOPER,
                accentColor = Base64Slate,
                backgroundColor = Base64SlateBg,
                testTag = "tool_card_base64"
            ),
            ToolDefinition(
                screen = AppScreen.URL_ENCODER_TOOL,
                title = "URL Encoder / Decoder",
                description = "Encode URLs to safe query percent-encoding and decode back with parameter breakdown.",
                icon = Icons.Default.Link,
                category = ToolCategory.TEXT_DEVELOPER,
                accentColor = UrlTeal,
                backgroundColor = UrlTealBg,
                testTag = "tool_card_url_encoder"
            ),
            ToolDefinition(
                screen = AppScreen.NUMBER_BASE_CONVERTER,
                title = "Number Base Converter",
                description = "Convert numbers dynamically across Binary (2), Octal (8), Decimal (10), and Hex (16).",
                icon = Icons.Default.Memory,
                category = ToolCategory.TEXT_DEVELOPER,
                accentColor = NumberBasePurple,
                backgroundColor = NumberBasePurpleBg,
                testTag = "tool_card_number_base"
            ),
            ToolDefinition(
                screen = AppScreen.MORSE_CODE_TOOL,
                title = "Morse Code Converter",
                description = "Convert alphanumeric text to international Morse code dots/dashes with audio/vibration pulse.",
                icon = Icons.Default.GraphicEq,
                category = ToolCategory.TEXT_DEVELOPER,
                accentColor = MorseCodeAmber,
                backgroundColor = MorseCodeAmberBg,
                testTag = "tool_card_morse_code"
            ),

            // Batch 3: Daily Utilities & Decision Makers (4 tools)
            ToolDefinition(
                screen = AppScreen.DECISION_MAKER,
                title = "Decision Maker & Choice Picker",
                description = "Enter options separated by commas or lines, tap to pick a random choice with animated selector.",
                icon = Icons.Default.Casino,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = DecisionPink,
                backgroundColor = DecisionPinkBg,
                testTag = "tool_card_decision_maker"
            ),
            ToolDefinition(
                screen = AppScreen.EVENT_COUNTDOWN,
                title = "Event Countdown Timer",
                description = "Pick an event title and target future date to show live ticking days, hours, and minutes remaining.",
                icon = Icons.Default.HourglassTop,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = accents.indigo,
                testTag = "tool_card_event_countdown"
            ),
            ToolDefinition(
                screen = AppScreen.SCREEN_LIGHT,
                title = "Screen Ambient Color Light",
                description = "Fullscreen night light with warm white, amber, calm blue, red and brightness slider.",
                icon = Icons.Default.ColorLens,
                category = ToolCategory.DEVICE_SENSORS,
                accentColor = ScreenLightYellow,
                backgroundColor = ScreenLightYellowBg,
                testTag = "tool_card_screen_light"
            ),
            ToolDefinition(
                screen = AppScreen.SOUND_METER,
                title = "Sound Level Decibel Meter",
                description = "Clean decibel meter display showing approximate ambient noise level with quiet/moderate/loud gauge.",
                icon = Icons.Default.GraphicEq,
                category = ToolCategory.DEVICE_SENSORS,
                accentColor = SoundMeterCyan,
                backgroundColor = SoundMeterCyanBg,
                testTag = "tool_card_sound_meter"
            ),

            // Batch 3: Math & Academic Utilities (4 tools)
            ToolDefinition(
                screen = AppScreen.PRIME_FACTOR_FINDER,
                title = "Prime Number & Factor Finder",
                description = "Enter any integer to instantly check primality, view prime factorization, and all divisors.",
                icon = Icons.Default.Numbers,
                category = ToolCategory.MATH_EDUCATION,
                accentColor = accents.green,
                testTag = "tool_card_prime_factor"
            ),
            ToolDefinition(
                screen = AppScreen.SPEED_CONVERTER,
                title = "Speed & Velocity Converter",
                description = "Real-time conversion across km/h, mph, m/s, knots, ft/s, and Mach speed.",
                icon = Icons.Default.Speed,
                category = ToolCategory.SCIENCE_CONVERTERS,
                accentColor = SpeedOrange,
                backgroundColor = SpeedOrangeBg,
                testTag = "tool_card_speed_converter"
            ),
            ToolDefinition(
                screen = AppScreen.INFLATION_CALCULATOR,
                title = "Inflation & Purchasing Power",
                description = "Current cost, annual inflation rate %, and years to compute future price and purchasing loss.",
                icon = Icons.Default.TrendingUp,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.rose,
                testTag = "tool_card_inflation_calc"
            ),
            ToolDefinition(
                screen = AppScreen.TIP_CALCULATOR,
                title = "Simple Tip & Round-Up Calculator",
                description = "Bill amount, tip slider (%), split count, and one-tap round-up total calculation.",
                icon = Icons.Default.Restaurant,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.emerald,
                testTag = "tool_card_tip_calculator"
            ),

            // Batch 4: Text & Utility (Media & Documents) (3 tools)
            ToolDefinition(
                screen = AppScreen.REVERSE_TEXT_TOOL,
                title = "Reverse Text & Inverter",
                description = "Flip characters backwards, reverse word order, or generate upside-down text.",
                icon = Icons.Default.SwapVert,
                category = ToolCategory.TEXT_DEVELOPER,
                accentColor = InverterViolet,
                backgroundColor = InverterVioletBg,
                testTag = "tool_card_reverse_text"
            ),
            ToolDefinition(
                screen = AppScreen.DUPLICATE_LINE_REMOVER,
                title = "Duplicate Line / Word Remover",
                description = "Clean duplicate items, repetitive lists, and words with case and whitespace trimming.",
                icon = Icons.Default.DeleteSweep,
                category = ToolCategory.TEXT_DEVELOPER,
                accentColor = DuplicateCyan,
                backgroundColor = DuplicateCyanBg,
                testTag = "tool_card_duplicate_remover"
            ),
            ToolDefinition(
                screen = AppScreen.URL_SLUG_GENERATOR,
                title = "Text to URL Slug Generator",
                description = "Convert blog titles and sentences into clean kebab-case or snake_case URL slugs.",
                icon = Icons.Default.Link,
                category = ToolCategory.TEXT_DEVELOPER,
                accentColor = SlugIndigo,
                backgroundColor = SlugIndigoBg,
                testTag = "tool_card_url_slug"
            ),

            // Batch 4: Math & Daily Utility (Finance & Shopping) (3 tools)
            ToolDefinition(
                screen = AppScreen.ASPECT_RATIO_CALCULATOR,
                title = "Aspect Ratio Calculator",
                description = "Calculate aspect ratios for 16:9, 4:3, 1:1, 9:16 and scale custom image resolutions.",
                icon = Icons.Default.AspectRatio,
                category = ToolCategory.MATH_EDUCATION,
                accentColor = accents.blue,
                testTag = "tool_card_aspect_ratio"
            ),
            ToolDefinition(
                screen = AppScreen.MULTIPLICATION_TABLE,
                title = "Multiplication Table Generator",
                description = "Instant times tables for any number 1-100 up to ×30 with one-tap copy.",
                icon = Icons.Default.GridOn,
                category = ToolCategory.MATH_EDUCATION,
                accentColor = accents.amber,
                testTag = "tool_card_multiplication_table"
            ),
            ToolDefinition(
                screen = AppScreen.FACTORIAL_EVEN_ODD,
                title = "Factorial & Even/Odd Checker",
                description = "Instant parity check (even/odd) and fast n! computation with exact digit count.",
                icon = Icons.Default.Functions,
                category = ToolCategory.MATH_EDUCATION,
                accentColor = accents.teal,
                testTag = "tool_card_factorial_even_odd"
            ),

            // Batch 4: Daily Utilities & Sensors (Daily Utilities) (3 tools)
            ToolDefinition(
                screen = AppScreen.LEAP_YEAR_CHECKER,
                title = "Leap Year Checker",
                description = "Check whether any year is a leap year with rule details (400, 100, 4 divisibility).",
                icon = Icons.Default.CalendarMonth,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = accents.green,
                testTag = "tool_card_leap_year"
            ),
            ToolDefinition(
                screen = AppScreen.DEAD_PIXEL_TESTER,
                title = "Screen Dead-Pixel & Color Tester",
                description = "Fullscreen pure Red, Green, Blue, White, and Black test tiles for display defect inspection.",
                icon = Icons.Default.Tv,
                category = ToolCategory.DEVICE_SENSORS,
                accentColor = DeadPixelDark,
                backgroundColor = DeadPixelDarkBg,
                testTag = "tool_card_dead_pixel"
            ),
            ToolDefinition(
                screen = AppScreen.SLEEP_CYCLE_CALCULATOR,
                title = "Sleep Cycle Calculator",
                description = "Calculates optimal bedtimes and wake-up times based on 90-minute REM sleep cycles.",
                icon = Icons.Default.Bedtime,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = accents.violet,
                testTag = "tool_card_sleep_cycle"
            ),
            ToolDefinition(
                screen = AppScreen.WHITEBOARD_SIGNATURE_PAD,
                title = "Simple Whiteboard / Quick Signature Pad",
                description = "Smooth canvas sketching, finger signature creator, undo/redo, and direct PNG export.",
                icon = Icons.Default.Brush,
                category = ToolCategory.CREATIVE_WHITEBOARD,
                accentColor = WhiteboardBlue,
                backgroundColor = WhiteboardBlueBg,
                testTag = "tool_card_whiteboard"
            )
        )
    }

    // Version 1 keeps all tool implementations in the source but exposes only the selected six categories.
    // Future categories remain compiled and can be re-enabled by changing this visibility set.
    val visibleTools = remember(allTools) {
        allTools.filter { it.category in V1_VISIBLE_CATEGORIES && it.screen !in V1_HIDDEN_SCREENS }
    }

    // Resolve recent tool definitions
    val recentTools = remember(recentScreenNames, visibleTools) {
        recentScreenNames.mapNotNull { name -> visibleTools.find { it.screen.name == name } }
    }

    // Favorite tool definitions
    val favoriteTools = remember(favoriteScreens, visibleTools) {
        visibleTools.filter { favoriteScreens.contains(it.screen.name) }
    }

    val apsToolsWebsite = "https://akhileshsavali18-beep.github.io/Smarttoolkit/"

    // APS TOOLS is distributed from its website, not Google Play.
    fun shareAppAction() {
        HapticUtils.performClick(context)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Try APS TOOLS — 25+ smart utility tools in one app. Download: $apsToolsWebsite"
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Refer APS TOOLS"))
    }

    if (updateInfo != null) {
        UpdateAvailableDialog(
            updateInfo = updateInfo!!,
            isDownloading = isDownloadingUpdate,
            downloadProgress = updateProgress,
            onDismiss = { if (!isDownloadingUpdate) updateInfo = null },
            onUpdate = {
                isDownloadingUpdate = true
                updateProgress = 0
                updateScope.launch {
                    val info = updateInfo ?: return@launch
                    val result = UpdateManager.downloadAndInstall(
                        context = context,
                        updateInfo = info,
                        onProgress = { progress -> updateProgress = progress }
                    )
                    isDownloadingUpdate = false
                    if (result.isFailure) {
                        updateProgress = 0
                        Toast.makeText(
                            context,
                            "Update download failed. Please try again.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        topBar = {
            if (!homeSearchOpen) TopAppBar(
                modifier = Modifier.fillMaxWidth(),
                title = {
                    if (activeTab == NavTab.HOME) Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.aps_tools_logo),
                            contentDescription = "APS Tools Banner Logo",
                            modifier = Modifier
                                .height(38.dp)
                                .width(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Text(
                                text = "APS TOOLS",
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                ),
                                letterSpacing = 0.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Simple Tools • Smart Results",
                                fontSize = 11.sp,
                                style = TextStyle(
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    else Text(if (activeTab == NavTab.CATEGORIES) "All Categories" else activeTab.localizedTitle(appLanguage), fontWeight = FontWeight.Bold)
                },
                actions = {
                    if (activeTab == NavTab.HOME) {
                        Button(onClick = { if (isPremium) navigation = navigation.select(NavTab.PROFILE) else showProDialog = true }, modifier = Modifier.padding(end = 8.dp), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD66B), contentColor = Color(0xFF422800)), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(if (isPremium) "PRO ACTIVE" else "REMOVE ADS", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                    if (activeTab == NavTab.HISTORY) {
                        IconButton(onClick = { confirmHistoryClear = true }, enabled = savedHistory.any { it.result.isNotBlank() }) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Delete all history")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = { if (!homeSearchOpen) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Sticky Banner Ad (hidden for PRO users)
                StickyBannerAd(
                    isPremium = isPremium,
                    modifier = Modifier.testTag("sticky_banner_ad")
                )

                // Compact outline navigation, without a selected background pill.
                val darkNav = MaterialTheme.colorScheme.background.luminance() < 0.5f
                val navBackground = MaterialTheme.colorScheme.background
                val selectedColor = MaterialTheme.colorScheme.primary
                val inactiveColor = if (darkNav) Color(0xFFAAAAAA) else Color(0xFF666666)
                Column(Modifier.fillMaxWidth().background(navBackground)) {
                    HorizontalDivider(thickness = 1.dp, color = inactiveColor.copy(alpha = 0.2f))
                    NavigationBar(
                        containerColor = navBackground,
                        tonalElevation = 0.dp,
                        modifier = Modifier.testTag("bottom_nav_bar").heightIn(min = 64.dp)
                    ) {
                        NavTab.values().forEach { tab ->
                            val isSelected = activeTab == tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    HapticUtils.performClick(context)
                                    navigation = navigation.select(tab)
                                },
                                icon = {
                                    Icon(tab.unselectedIcon, contentDescription = tab.title, modifier = Modifier.size(23.dp))
                                },
                                label = {
                                    Text(tab.localizedTitle(appLanguage), fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 10.sp, maxLines = 1, softWrap = false)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = selectedColor,
                                    selectedTextColor = selectedColor,
                                    indicatorColor = Color.Transparent,
                                    unselectedIconColor = inactiveColor,
                                    unselectedTextColor = inactiveColor
                                ),
                                modifier = Modifier.testTag("bottom_nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        } },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(Modifier.fillMaxSize()) {
                if (!homeSearchOpen && !isPremium && activeTab != NavTab.HOME && activeTab != NavTab.PROFILE) {
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clickable { showProDialog = true },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE7A3), contentColor = Color(0xFF422800)), shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color(0xFF805300))
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Unlock APS Tools PRO", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Ad-free experience • ₹99/month", fontSize = 12.sp)
                            }
                            Button(onClick = { showProDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC947), contentColor = Color(0xFF422800)), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("UPGRADE", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
                Box(Modifier.weight(1f)) {
                    // Each tab and each category owns its vertical and horizontal list state.
                    tabStates.SaveableStateProvider(navigation.stateKey) {
                        when (activeTab) {
                            NavTab.HOME -> HomeTabContent(
                                page = navigation.homePage,
                                onPageChange = { navigation = navigation.copy(homePage = it) },
                                allTools = visibleTools,
                                isPremium = isPremium,
                                onOpenPro = { showProDialog = true },
                                recentTools = recentTools,
                                preferencesManager = preferencesManager,
                                favoriteScreens = favoriteScreens,
                                onToggleFavorite = { screenName ->
                                    HapticUtils.performClick(context)
                                    preferencesManager.toggleFavorite(screenName)
                                },
                                onNavigateToTool = onNavigateToTool,
                                onExploreCategories = { navigation = navigation.openCategory(it) }
                            )

                            NavTab.CATEGORIES -> CategoriesTabContent(
                                selectedCategoryFilter = navigation.category,
                                onCategoryFilterChange = { navigation = navigation.openCategory(it) },
                                allTools = visibleTools,
                                favoriteScreens = favoriteScreens,
                                onToggleFavorite = { screenName ->
                                    HapticUtils.performClick(context)
                                    preferencesManager.toggleFavorite(screenName)
                                },
                                onNavigateToTool = onNavigateToTool
                            )

                            NavTab.FAVOURITES -> FavoritesTabContent(
                                favoriteTools = favoriteTools,
                                onToggleFavorite = { screenName ->
                                    HapticUtils.performClick(context)
                                    preferencesManager.toggleFavorite(screenName)
                                },
                                onNavigateToTool = onNavigateToTool,
                                onBrowseTools = { navigation = navigation.openCategory(ToolCategory.ALL) }
                            )

                            NavTab.HISTORY -> ToolHistoryTab(visibleTools, preferencesManager, onNavigateToTool)

                            NavTab.PROFILE -> ProfileTabContent(
                                listState = rememberLazyListState(),
                                language = appLanguage,
                                isPremium = isPremium,
                                isDark = isCurrentlyDark,
                                onOpenPro = { showProDialog = true },
                                onThemeChange = { preferencesManager.setThemeMode(if (isCurrentlyDark) ThemeMode.LIGHT else ThemeMode.DARK) },
                                onLanguageChange = { preferencesManager.setLanguage(it) },
                                onShareApp = { shareAppAction() },
                                onPrivacyPolicy = {
                                    HapticUtils.performClick(context)
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://akhileshsavali18-beep.github.io/Smarttoolkit/privacy-policy.html"))) }
                                },
                                onCheckForUpdate = {
                                    HapticUtils.performClick(context)
                                    checkForUpdate(showNoUpdateMessage = true)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    if (showProDialog) {
        ProUpgradeDialog(
            billingManager = billingManager,
            onStartIntroPayment = { (context as? android.app.Activity)?.let { activity ->
                (activity as? com.aistudio.smarttoolkit.tyvz.MainActivity)?.startIntroPayment()
            } },
            onStartSubscriptionPayment = { plan -> (context as? com.aistudio.smarttoolkit.tyvz.MainActivity)?.startSubscriptionPayment(plan) },
            onDismissRequest = { showProDialog = false }
        )
    }

}

// -----------------------------------------------------------------------------------------
// TAB 1: HOME TAB CONTENT
// -----------------------------------------------------------------------------------------
@Composable
private fun HomeTabContent(
    page: HomePage,
    onPageChange: (HomePage) -> Unit,
    allTools: List<ToolDefinition>,
    isPremium: Boolean,
    onOpenPro: () -> Unit,
    recentTools: List<ToolDefinition>,
    preferencesManager: AppPreferencesManager,
    favoriteScreens: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onNavigateToTool: (AppScreen) -> Unit,
    onExploreCategories: (ToolCategory) -> Unit
) {
    val context = LocalContext.current

    val searchPrefs = remember(context) { context.getSharedPreferences("aps_search_history", android.content.Context.MODE_PRIVATE) }
    var recentSearches by remember { mutableStateOf(runCatching { val array = org.json.JSONArray(searchPrefs.getString("terms", "[]") ?: "[]"); ArrayList((0 until array.length()).map { array.getString(it) }) }.getOrDefault(arrayListOf<String>())) }
    fun saveSearches(terms: ArrayList<String>) {
        recentSearches = terms
        searchPrefs.edit().putString("terms", org.json.JSONArray(terms).toString()).apply()
    }
    val quickPrefs = remember(context) { context.getSharedPreferences("aps_quick_access", android.content.Context.MODE_PRIVATE) }
    val defaultQuick = listOf("IMAGE_RESIZER", "QR_CODE_TOOL", "GST_CALCULATOR", "AGE_CALCULATOR")
    var quickIds by remember { mutableStateOf(quickPrefs.getString("tools", null)?.split(",")?.distinct()?.filter { id -> allTools.any { it.screen.name == id } }?.takeIf { it.size == 4 } ?: defaultQuick) }
    var editingQuick by remember { mutableStateOf(false) }
    var draftQuick by remember { mutableStateOf(quickIds) }
    if (editingQuick) {
        AlertDialog(
            onDismissRequest = { editingQuick = false },
            title = { Text("Choose 4 tools (${draftQuick.size}/4)") },
            text = {
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(allTools) { tool ->
                        val selected = tool.screen.name in draftQuick
                        Row(Modifier.fillMaxWidth().clickable(enabled = selected || draftQuick.size < 4) {
                            draftQuick = if (selected) draftQuick - tool.screen.name else draftQuick + tool.screen.name
                        }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = selected, enabled = selected || draftQuick.size < 4, onCheckedChange = null)
                            Spacer(Modifier.width(8.dp))
                            Text(tool.title)
                        }
                    }
                }
            },
            confirmButton = { TextButton(enabled = draftQuick.size == 4, onClick = {
                quickIds = draftQuick.toList()
                quickPrefs.edit().putString("tools", quickIds.joinToString(",")).apply()
                editingQuick = false
            }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { editingQuick = false }) { Text("Cancel") } }
        )
    }
    // Keep the Home rows alive while showing Search or Recently Used.
    val favourites = allTools.filter { it.screen.name in favoriteScreens }
    val sections = buildList {
        add("search")
        add("pro")
        add("featured")
        if (favourites.isNotEmpty()) add("favourites")
        add("quick")
        if (recentTools.isNotEmpty()) add("recent")
        add("categories")
    }
    val listState = rememberAnchoredListState(sections)
    val featuredRow = rememberLazyListState()
    val favouritesRow = rememberAnchoredListState(favourites.map { it.screen.name })
    val quickRow = rememberLazyListState()
    val recentRow = rememberLazyListState()
    val recentTimes by preferencesManager.recentTimes.collectAsState()

    if (page == HomePage.RECENT) {
        var recentQuery by rememberSaveable { mutableStateOf("") }
        // Opening a tool moves it to the front. Preserve the scroll offset in
        // the reordered list instead of following the clicked tool to the top.
        val recentPageListState = rememberSaveable(recentQuery, saver = LazyListState.Saver) { LazyListState() }
        var confirmRecentClear by remember { mutableStateOf(false) }
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onPageChange(HomePage.MAIN) }) { Text("Back") }
                Text("Recently Used", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { confirmRecentClear = true }, enabled = recentTools.isNotEmpty()) { Icon(Icons.Default.DeleteSweep, "Clear recently used") }
            }
            OutlinedTextField(value = recentQuery, onValueChange = { recentQuery = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Search recently used") })
            LazyColumn(modifier = Modifier.weight(1f), state = recentPageListState, verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 12.dp)) {
                val matches = recentTools.filter { it.title.contains(recentQuery, true) }
                if (matches.isEmpty()) item { Text("No recently used tools") }
                items(matches) { tool ->
                    Card(Modifier.fillMaxWidth().clickable { onNavigateToTool(tool.screen) }, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(tool.icon, null, tint = tool.accentColor)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(tool.title, fontWeight = FontWeight.Bold)
                                recentTimes[tool.screen.name]?.let { Text(android.text.format.DateFormat.getDateFormat(context).format(java.util.Date(it)) + " • " + android.text.format.DateFormat.getTimeFormat(context).format(java.util.Date(it)), fontSize = 12.sp) }
                            }
                        }
                    }
                }
            }
        }
        if (confirmRecentClear) AlertDialog(onDismissRequest = { confirmRecentClear = false }, title = { Text("Clear recently used?") }, text = { Text("Saved results will not be deleted.") }, confirmButton = { TextButton(onClick = { preferencesManager.clearRecentTools(); confirmRecentClear = false }) { Text("Clear") } }, dismissButton = { TextButton(onClick = { confirmRecentClear = false }) { Text("Cancel") } })
        return
    }
    if (page == HomePage.SEARCH) {
        var searchQuery by rememberSaveable { mutableStateOf("") }
        var searchFocusRequested by rememberSaveable { mutableStateOf(false) }
        val searchPageListState = rememberSaveable(searchQuery, saver = LazyListState.Saver) { LazyListState() }
        val termsRow = rememberLazyListState()
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) { if (!searchFocusRequested) { focusRequester.requestFocus(); searchFocusRequested = true } }
        val query = searchQuery.trim()
        val results = allTools.filter { query.isEmpty() || it.title.contains(query, true) || it.description.contains(query, true) || it.category.title.contains(query, true) }
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it },
                    singleLine = true, placeholder = { Text("Search ${allTools.size} tools...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    trailingIcon = { if (searchQuery.isNotEmpty()) IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Clear, "Clear search") } },
                    shape = RoundedCornerShape(28.dp), modifier = Modifier.weight(1f).focusRequester(focusRequester),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)))
                TextButton(onClick = { onPageChange(HomePage.MAIN) }) { Text("Cancel") }
            }
            LazyColumn(modifier = Modifier.weight(1f), state = searchPageListState, contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (query.isEmpty() && recentSearches.isNotEmpty()) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("RECENT SEARCHES", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                            TextButton(onClick = { saveSearches(arrayListOf()) }) { Text("Clear") }
                        }
                        LazyRow(state = termsRow, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(recentSearches) { term -> TextButton(onClick = { searchQuery = term }) { Text(term) } }
                        }
                    }
                }
                if (query.isEmpty()) {
                    item { Text("Featured Tools", fontWeight = FontWeight.Bold) }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            allTools.take(8).chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    pair.forEach { tool ->
                                        OutlinedButton(onClick = { onNavigateToTool(tool.screen) }, modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(6.dp)) { Text(tool.title, fontSize = 12.sp, maxLines = 2) }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                item { Text(if (query.isEmpty()) "ALL TOOLS (${results.size})" else "RESULTS (${results.size})", fontWeight = FontWeight.Bold) }
                if (results.isEmpty()) item { Text("No matching tools found") }
                items(results.chunked(2)) { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { tool ->
                            Card(modifier = Modifier.weight(1f).clickable {
                                if (query.isNotEmpty()) saveSearches(ArrayList((listOf(query.take(100)) + recentSearches).distinct().take(8)))
                                onNavigateToTool(tool.screen)
                            }, shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                                Column(Modifier.heightIn(min = 112.dp).padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(tool.icon, contentDescription = null, tint = tool.accentColor, modifier = Modifier.size(26.dp))
                                        Spacer(Modifier.weight(1f))
                                        IconButton(onClick = { onToggleFavorite(tool.screen.name) }, modifier = Modifier.size(40.dp)) {
                                            val selected = tool.screen.name in favoriteScreens
                                            Icon(if (selected) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Favourite", tint = if (selected) Color(0xFFE53955) else MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Text(tool.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 2)
                                    Text(tool.description, fontSize = 11.sp, maxLines = 2, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        return
    }
    LazyColumn(contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp), state = listState, modifier = Modifier.fillMaxSize()) {
        item(key = "search") {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)),
                modifier = Modifier.fillMaxWidth().clickable { onPageChange(HomePage.SEARCH) }.testTag("home_search_bar")) {
                Row(Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("Search ${allTools.size} tools...", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                }
            }
        }
            item(key = "pro") {
                HomeProCard(isPremium = isPremium, onOpen = onOpenPro)
            }
            item(key = "featured") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Featured Tools", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { onExploreCategories(ToolCategory.ALL) }) { Text("View All (${allTools.size})") }
                }
                LazyRow(state = featuredRow, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allTools.take(6), key = { it.screen.name }) { tool ->
                        RecentToolChipCard(tool = tool, onClick = { onNavigateToTool(tool.screen) })
                    }
                }
            }
            if (favourites.isNotEmpty()) {
                item(key = "favourites") {
                    Text("Favourites", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(state = favouritesRow, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(favourites, key = { it.screen.name }) { tool ->
                            RecentToolChipCard(tool = tool, onClick = { onNavigateToTool(tool.screen) })
                        }
                    }
                }
            }
            item(key = "quick") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Quick Access", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { draftQuick = quickIds.toList(); editingQuick = true }) { Text("Edit") }
                }
                LazyRow(state = quickRow, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickIds.mapNotNull { id -> allTools.firstOrNull { it.screen.name == id } }, key = { it.screen.name }) { tool ->
                        RecentToolChipCard(tool = tool, onClick = { onNavigateToTool(tool.screen) })
                    }
                }
            }
            if (recentTools.isNotEmpty()) {
                item(key = "recent") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Recently Used", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onPageChange(HomePage.RECENT) }) { Text("View All") }
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyRow(state = recentRow, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(recentTools.distinctBy { it.screen }.take(6)) { tool ->
                            val time = recentTimes[tool.screen.name]
                            val subtitle = time?.let { if (System.currentTimeMillis() - it < 60_000L) "Just now" else android.text.format.DateUtils.getRelativeTimeSpanString(it, System.currentTimeMillis(), android.text.format.DateUtils.MINUTE_IN_MILLIS).toString() }
                            RecentToolChipCard(tool = tool, subtitle = subtitle, onClick = { onNavigateToTool(tool.screen) })
                        }
                    }
                }
            }
            item(key = "categories") {
                Text("CATEGORIES", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                allTools.groupBy { it.category }.entries.toList().chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { (category, tools) ->
                            Card(modifier = Modifier.weight(1f).clickable { onExploreCategories(category) }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
                                Row(Modifier.heightIn(min = 76.dp).padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(when (category) {
                                        ToolCategory.IMAGE_TOOLS -> Icons.Default.Image
                                        ToolCategory.PDF_TOOLS -> Icons.Default.PictureAsPdf
                                        ToolCategory.QR_SCANNER -> Icons.Default.QrCode
                                        ToolCategory.FINANCE_BUSINESS -> Icons.Default.AccountBalance
                                        ToolCategory.DAILY_UTILITIES -> Icons.Default.Build
                                        ToolCategory.MATH_EDUCATION -> Icons.Default.School
                                        else -> Icons.Default.Category
                                    }, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Column(Modifier.weight(1f)) {
                                    Text(category.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(if (tools.size == 1) "1 tool" else "${tools.size} tools", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

    }
}

// -----------------------------------------------------------------------------------------
// TAB 2: CATEGORIES TAB CONTENT
// -----------------------------------------------------------------------------------------
@Composable
private fun CategoriesTabContent(
    selectedCategoryFilter: ToolCategory,
    onCategoryFilterChange: (ToolCategory) -> Unit,
    allTools: List<ToolDefinition>,
    favoriteScreens: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onNavigateToTool: (AppScreen) -> Unit
) {
    val context = LocalContext.current
    // All Categories occupies slot zero in the filter row.
    val categories = remember {
        ToolCategory.values().filter { it != ToolCategory.ALL && it in V1_VISIBLE_CATEGORIES }
    }
    val listState = rememberLazyListState()
    val filterRow = rememberLazyListState(initialFirstVisibleItemIndex = categories.indexOf(selectedCategoryFilter) + 1)
    val displayedTools = remember(selectedCategoryFilter, allTools) {
        if (selectedCategoryFilter == ToolCategory.ALL) {
            allTools
        } else {
            allTools.filter { it.category == selectedCategoryFilter }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        state = listState,
        modifier = Modifier.fillMaxSize()
    ) {
        // Filter Chips Bar
        item(key = "filters") {
            LazyRow(
                state = filterRow,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryFilter == ToolCategory.ALL,
                        onClick = {
                            HapticUtils.performClick(context)
                            onCategoryFilterChange(ToolCategory.ALL)
                        },
                        label = { Text("All Categories", fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                items(categories, key = { it.name }) { cat ->
                    FilterChip(
                        selected = selectedCategoryFilter == cat,
                        onClick = {
                            HapticUtils.performClick(context)
                            onCategoryFilterChange(cat)
                        },
                        label = { Text(cat.title, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // Sectioned or Filtered Display
        if (selectedCategoryFilter != ToolCategory.ALL) {
            item {
                Text(
                    text = "${selectedCategoryFilter.title.uppercase()} (${displayedTools.size})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
            }

            items(displayedTools, key = { it.screen.name }) { tool ->
                val isFav = favoriteScreens.contains(tool.screen.name)
                DashboardToolCard(
                    tool = tool,
                    isFavorite = isFav,
                    onToggleFavorite = { onToggleFavorite(tool.screen.name) },
                    onClick = {
                        HapticUtils.performClick(context)
                        onNavigateToTool(tool.screen)
                    }
                )
            }
        } else {
            item {
                Text(
                    text = "ALL TOOLS (${allTools.size})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
            }

            // Grouped By Categories without inner banner card
            categories.forEach { cat ->
                val groupTools = allTools.filter { it.category == cat }
                if (groupTools.isNotEmpty()) item(key = "group/${cat.name}") {
                    Text("${cat.title} (${groupTools.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }

                items(groupTools, key = { it.screen.name }) { tool ->
                    val isFav = favoriteScreens.contains(tool.screen.name)
                    DashboardToolCard(
                        tool = tool,
                        isFavorite = isFav,
                        onToggleFavorite = { onToggleFavorite(tool.screen.name) },
                        onClick = {
                            HapticUtils.performClick(context)
                            onNavigateToTool(tool.screen)
                        }
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// TAB 3: FAVOURITES TAB CONTENT
// -----------------------------------------------------------------------------------------
@Composable
private fun FavoritesTabContent(
    favoriteTools: List<ToolDefinition>,
    onToggleFavorite: (String) -> Unit,
    onNavigateToTool: (AppScreen) -> Unit,
    onBrowseTools: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberAnchoredListState(listOf("favourites_header") + favoriteTools.map { it.screen.name })

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        state = listState,
        modifier = Modifier.fillMaxSize()
    ) {
        item(key = "favourites_header") {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "YOUR FAVOURITE TOOLS (${favoriteTools.size})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
            }
        }

        if (favoriteTools.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.toolAccents.amber.copy(alpha = 0.10f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.toolAccents.amber,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "No Favourite Tools Yet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Tap the heart on any tool on Home or Categories to create your customized quick-access dashboard.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                HapticUtils.performClick(context)
                                onBrowseTools()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Browse All Tools", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(favoriteTools, key = { it.screen.name }) { tool ->
                DashboardToolCard(
                    tool = tool,
                    isFavorite = true,
                    onToggleFavorite = { onToggleFavorite(tool.screen.name) },
                    onClick = {
                        HapticUtils.performClick(context)
                        onNavigateToTool(tool.screen)
                    }
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// TAB 4: PROFILE / SETTINGS TAB CONTENT
// -----------------------------------------------------------------------------------------
@Composable
private fun ProfileTabContent(
    listState: LazyListState,
    language: AppLanguage,
    isPremium: Boolean,
    isDark: Boolean,
    onOpenPro: () -> Unit,
    onThemeChange: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onShareApp: () -> Unit,
    onPrivacyPolicy: () -> Unit,
    onCheckForUpdate: () -> Unit
) {
    val context = LocalContext.current
    val preferences = remember(context) { AppPreferencesManager.getInstance(context) }
    val saveHistory by preferences.historyEnabled.collectAsState()
    var clearHistory by remember { mutableStateOf(false) }
    var feedbackKind by remember { mutableStateOf("feedback") }
    var showFeedback by remember { mutableStateOf(false) }
    var feedbackBusy by remember { mutableStateOf(false) }
    var feedbackSent by remember { mutableStateOf(false) }
    val appVersion = remember { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "unknown" }
    var languageMenu by remember { mutableStateOf(false) }
    val privacyOptionsRequired by ConsentManager.privacyOptionsRequired.collectAsState()
    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        state = listState,
        modifier = Modifier.fillMaxSize()
    ) {
        item { HomeProCard(isPremium = isPremium, onOpen = onOpenPro) }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isDark) Color(0xFF60A5FA) else ApsBlue),
                colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF121212) else Color.White, contentColor = if (isDark) Color.White else Color(0xFF111111)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("SUBSCRIPTION", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFF60A5FA) else ApsBlue)
                    if (!isPremium) SettingsActionRow(Icons.Default.WorkspacePremium, "Remove Ads", "Explore PRO", onOpenPro)
                    else SettingsActionRow(Icons.Default.WorkspacePremium, "Manage Subscription", "Google Play subscriptions") {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/account/subscriptions"))) }
                    }
                    HorizontalDivider()
                    SettingsActionRow(Icons.Default.SystemUpdate, "Restore Purchase", "Available after Play Billing setup") {
                        Toast.makeText(context, "Restore purchase will be available after Play Billing setup.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isDark) Color(0xFF60A5FA) else ApsBlue),
                colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF121212) else Color.White, contentColor = if (isDark) Color.White else Color(0xFF111111)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("APPEARANCE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFF60A5FA) else ApsBlue)
                    SettingsActionRow(icon = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                        title = "Theme", subtitle = if (isDark) "Dark" else "Light", onClick = onThemeChange)
                    HorizontalDivider()
                    Box {
                        SettingsActionRow(icon = Icons.Default.Public, title = "Language", subtitle = language.nativeName, onClick = { languageMenu = true })
                        DropdownMenu(expanded = languageMenu, onDismissRequest = { languageMenu = false }) {
                            AppLanguage.values().forEach { option ->
                                DropdownMenuItem(text = { Text(option.nativeName) }, onClick = { onLanguageChange(option); languageMenu = false })
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isDark) Color(0xFF60A5FA) else ApsBlue),
                colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF121212) else Color.White, contentColor = if (isDark) Color.White else Color(0xFF111111)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("PREFERENCES", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFF60A5FA) else ApsBlue)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Save calculation history", modifier = Modifier.weight(1f))
                        androidx.compose.material3.Switch(checked = saveHistory, onCheckedChange = { preferences.setHistoryEnabled(it) })
                    }
                    HorizontalDivider()
                    SettingsActionRow(Icons.Default.Clear, "Clear History", "Delete saved history on this device") { clearHistory = true }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isDark) Color(0xFF60A5FA) else ApsBlue),
                colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF121212) else Color.White, contentColor = if (isDark) Color.White else Color(0xFF111111)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("APP & SUPPORT", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFF60A5FA) else ApsBlue)
                    SettingsActionRow(Icons.Default.Share, "Share App", "Share APS Tools with friends", onShareApp)
                    HorizontalDivider()
                    SettingsActionRow(Icons.Default.SystemUpdate, "Check for Updates", "Check for a new version", onCheckForUpdate)
                    HorizontalDivider()
                    SettingsActionRow(Icons.Default.ThumbUp, "Send Feedback", "Share your rating and suggestions") { feedbackKind = "feedback"; feedbackSent = false; showFeedback = true }
                    HorizontalDivider()
                    SettingsActionRow(Icons.Default.Star, "Rate App", "Available after Google Play launch") {
                        Toast.makeText(context, "Rating will be available after Google Play launch.", Toast.LENGTH_SHORT).show()
                    }
                    HorizontalDivider()
                    SettingsActionRow(Icons.Default.ThumbUp, "Report a Bug", "Report technical problems") { feedbackKind = "bug"; feedbackSent = false; showFeedback = true }

                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isDark) Color(0xFF60A5FA) else ApsBlue),
                colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF121212) else Color.White, contentColor = if (isDark) Color.White else Color(0xFF111111)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("LEGAL", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFF60A5FA) else ApsBlue)
                    SettingsActionRow(Icons.Default.PrivacyTip, "Privacy Policy", "Read our privacy policy", onPrivacyPolicy)
                    HorizontalDivider()
                    SettingsActionRow(Icons.Default.PrivacyTip, "Terms of Service", "Available before Play Store launch") {
                        Toast.makeText(context, "Terms of Service will be published before launch.", Toast.LENGTH_SHORT).show()
                    }
                    if (privacyOptionsRequired) {
                        HorizontalDivider()
                        SettingsActionRow(Icons.Default.PrivacyTip, "Privacy Choices", "Manage ad consent") {
                            (context as? Activity)?.let { ConsentManager.showPrivacyOptions(it) }
                        }
                    }
                }
            }
        }
    }
    if (clearHistory) {
        AlertDialog(onDismissRequest = { clearHistory = false }, title = { Text("Clear history?") },
            text = { Text("Delete saved history from this device?") },
            confirmButton = { TextButton(onClick = { preferences.clearHistory(); clearHistory = false }) { Text("Clear") } },
            dismissButton = { TextButton(onClick = { clearHistory = false }) { Text("Cancel") } })
    }
    if (showFeedback) {
        InAppFeedbackDialog(isSubmitting = feedbackBusy, isSubmitted = feedbackSent,
            onDismiss = { if (!feedbackBusy) showFeedback = false },
            onSubmit = { rating, comment ->
                if (!feedbackBusy && !feedbackSent) {
                    if (comment.length > 2000) {
                        Toast.makeText(context, "Please keep feedback under 2000 characters.", Toast.LENGTH_SHORT).show()
                    } else {
                        feedbackBusy = true
                        com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("feedback")
                            .add(mapOf("rating" to rating, "comment" to comment.trim(), "appVersion" to appVersion, "type" to feedbackKind,
                                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()))
                            .addOnSuccessListener { feedbackBusy = false; feedbackSent = true }
                            .addOnFailureListener { feedbackBusy = false; Toast.makeText(context, "Could not send feedback. Please try again.", Toast.LENGTH_LONG).show() }
                    }
                }
            })
    }

}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0xFF60A5FA) else ApsBlue,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

// -----------------------------------------------------------------------------------------
// REUSABLE SUB-COMPONENTS
// -----------------------------------------------------------------------------------------
@Composable
private fun HomeProCard(isPremium: Boolean, onOpen: () -> Unit) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.4f
    Card(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)
    ) {
        Column(
            Modifier.fillMaxWidth().background(Brush.linearGradient(if (dark) listOf(Color(0xFF173B75), Color(0xFF2359A8)) else listOf(Color(0xFF1E40AF), Color(0xFF1D4ED8)))).padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("APS TOOLS PRO", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Text(if (isPremium) "PRO membership" else "Unlock PRO Tools.", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.height(4.dp))
            Text(if (isPremium) "View membership details" else "Enjoy an Ad-Free Experience.", color = if (isPremium) Color.White else Color(0xFFFDE047), fontSize = 15.sp)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isPremium) { Text("₹99/month", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)) }
                Text(if (isPremium) "View PRO" else "Explore PRO", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun RecentToolChipCard(
    tool: ToolDefinition,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Card(
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .clickable(onClick = onClick)
            .width(108.dp)
            .height(116.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tool.backgroundColor)
            ) {
                Icon(
                    imageVector = tool.icon,
                    contentDescription = tool.title,
                    tint = tool.accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = tool.title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (subtitle != null) Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun CategoryHeaderCard(
    category: ToolCategory,
    count: Int
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = category.title,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.toolAccents.blue.copy(alpha = 0.12f))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = "$count Tools",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.toolAccents.blue
            )
        }
    }
}

@Composable
private fun DashboardToolCard(
    tool: ToolDefinition,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(tool.testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon Box
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(tool.backgroundColor)
                ) {
                    Icon(
                        imageVector = tool.icon,
                        contentDescription = tool.title,
                        tint = tool.accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Category Tag
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(tool.backgroundColor)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = tool.category.title.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tool.accentColor,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Favorite Pin Button
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("pin_favorite_${tool.screen.name}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove from favorites" else "Pin to favorites",
                            tint = if (isFavorite) Color(0xFFE53955) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = tool.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = tool.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Launch Tool",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = tool.accentColor
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(tool.backgroundColor)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = tool.accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

// In-App Feedback Dialog
@Composable
private fun InAppFeedbackDialog(
    isSubmitting: Boolean,
    isSubmitted: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var rating by remember { mutableStateOf(5) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Share Your Feedback",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isSubmitted) {
                    Text(
                        text = "✓ Feedback submitted successfully",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Thank you for helping us improve APS TOOLS.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "How has your experience been with APS Tools?",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (i in 1..5) {
                            IconButton(
                                onClick = { if (!isSubmitting) rating = i },
                                enabled = !isSubmitting
                            ) {
                                Icon(
                                    imageVector = if (i <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "$i Stars",
                                    tint = if (i <= rating) MaterialTheme.colorScheme.toolAccents.amber else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = comment,
                        onValueChange = { if (!isSubmitting) comment = it },
                        placeholder = { Text("Tell us what you like or what we should improve...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 3,
                        maxLines = 5,
                        enabled = !isSubmitting
                    )
                }
            }
        },
        confirmButton = {
            if (isSubmitted) {
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = { onSubmit(rating, comment) },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        if (isSubmitting) "Submitting..." else "Submit Feedback",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            if (!isSubmitted) {
                TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
private fun UpdateAvailableDialog(
    updateInfo: UpdateInfo,
    isDownloading: Boolean,
    downloadProgress: Int,
    onDismiss: () -> Unit,
    onUpdate: () -> Unit
) {
    val sizeLabel = formatFileSize(updateInfo.sizeBytes)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Available", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    if (isDownloading) {
                        "Downloading APS TOOLS " + updateInfo.versionName + "…"
                    } else {
                        "APS TOOLS " + updateInfo.versionName + " is available."
                    },
                    fontSize = 15.sp
                )

                Text(
                    "APK size: " + sizeLabel,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (isDownloading) {
                    LinearProgressIndicator(
                        progress = downloadProgress / 100f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        downloadProgress.toString() + "% downloaded",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        if (downloadProgress >= 100) {
                            "Download complete. Opening installer…"
                        } else {
                            "Please keep the app open until the download reaches 100%."
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        "Tap Download to download the APK. The Android install screen will open automatically after 100%.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onUpdate,
                enabled = !isDownloading,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    if (isDownloading) "Downloading " + downloadProgress + "%" else "Download",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDownloading) {
                Text("Later")
            }
        }
    )
}

private fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "Unknown size"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1.0) {
        String.format(java.util.Locale.US, "%.1f MB", mb)
    } else {
        val kb = bytes / 1024.0
        String.format(java.util.Locale.US, "%.0f KB", kb)
    }
}

@Composable
fun MainDashboardScreen(modifier: Modifier = Modifier) {
    com.aistudio.smarttoolkit.tyvz.ui.ApsToolsApp(modifier = modifier)
}


@Composable
private fun ToolHistoryTab(
    tools: List<ToolDefinition>,
    preferences: AppPreferencesManager,
    onOpen: (AppScreen) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val allHistory by preferences.history.collectAsState()
    val history = allHistory.filter { it.result.isNotBlank() }
    val enabled by preferences.historyEnabled.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    val entries = history.mapNotNull { entry -> tools.firstOrNull { it.screen.name == entry.screen }?.let { entry to it } }
        .filter { it.second.title.contains(query.trim(), ignoreCase = true) || it.first.result.contains(query.trim(), ignoreCase = true) }
    val listState = rememberAnchoredListState(listOf("history_header") + entries.map { it.first.id }, query)
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(key = "history_header") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Save calculation history", modifier = Modifier.weight(1f))
                androidx.compose.material3.Switch(checked = enabled, onCheckedChange = { preferences.setHistoryEnabled(it) })
            }
            OutlinedTextField(value = query, onValueChange = { query = it }, singleLine = true,
                placeholder = { Text("Search history...") }, leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth())
        }
        if (entries.isEmpty()) item { Text(if (query.isBlank()) "No saved results yet." else "No matching history.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(entries, key = { it.first.id }) { (entry, tool) ->
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { onOpen(tool.screen) }) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(tool.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tool.title, fontWeight = FontWeight.Bold)
                        Text(entry.result, fontSize = 13.sp)
                        TextButton(onClick = {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Result", entry.result))
                        }) { Text("Copy result") }
                        Text(java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT).format(java.util.Date(entry.time)), fontSize = 12.sp)
                    }
                    IconButton(onClick = { preferences.deleteHistory(entry.id) }) { Icon(Icons.Default.Clear, contentDescription = "Delete history entry") }
                }
            }
        }
    }
}
