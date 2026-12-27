package com.aistudio.smarttoolkit.tyvz.ui.screens

import com.aistudio.smarttoolkit.tyvz.config.RemoteSettings
import com.aistudio.smarttoolkit.tyvz.analytics.PreviewReports
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.aistudio.smarttoolkit.tyvz.ads.AdMobTestPanel
import com.aistudio.smarttoolkit.tyvz.BuildConfig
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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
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
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import com.aistudio.smarttoolkit.tyvz.billing.MemberState
import com.aistudio.smarttoolkit.tyvz.ui.components.*
import com.aistudio.smarttoolkit.tyvz.model.AppPreferencesManager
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
    val testTag: String,
    val summary: String = description
)

enum class NavTab(val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    CATEGORIES("Categories", Icons.Filled.Category, Icons.Outlined.Category),
    FAVOURITES("Favourites", Icons.Filled.Favorite, Icons.Filled.FavoriteBorder),
    HISTORY("History", Icons.Filled.History, Icons.Filled.History),
    PROFILE("Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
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
    val remote by RemoteSettings.state.collectAsState()
    val preferencesManager = remember { AppPreferencesManager.getInstance(context) }
    val favoriteScreens by preferencesManager.favoriteTools.collectAsState()
    val recentScreenNames by preferencesManager.recentTools.collectAsState()
    val themeMode by preferencesManager.themeMode.collectAsState()
    val isCurrentlyDark = themeMode == ThemeMode.DARK
    var showProDialog by rememberSaveable { mutableStateOf(false) }
    val membership by billingManager.membership.collectAsState()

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

    // Dismissing the prompt must not clear the update badge in Settings.
    var availableVersion by rememberSaveable { mutableStateOf<String?>(null) }
    var checkedOnLaunch by rememberSaveable { mutableStateOf(false) }
    var checkingForUpdate by remember { mutableStateOf(false) }
    var previewCheckStatus by remember { mutableStateOf("No update check this session") }
    var manualCheck by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var updateProgress by remember { mutableStateOf(0) }
    val updateScope = rememberCoroutineScope()

    val catalogUid = if (BuildConfig.DEBUG) PreviewReports.uid.collectAsState().value else ""
    val reportState by PreviewReports.status.collectAsState()
    val reportsEnabled = remember(catalogUid, reportState) {
        BuildConfig.DEBUG && context.getSharedPreferences("aps_preview_reports", android.content.Context.MODE_PRIVATE)
            .getBoolean("enabled", false)
    }
    var autoPolicy by remember(catalogUid) { mutableStateOf<Boolean?>(null) }
    var updateSource by remember(catalogUid) { mutableStateOf("Waiting for server") }
    if (BuildConfig.DEBUG && catalogUid.isNotEmpty()) {
        androidx.compose.runtime.DisposableEffect(catalogUid) {
            var active = true
            val registration = com.google.firebase.firestore.FirebaseFirestore.getInstance("default")
                .collection("preview_controls").document("updates")
                .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE) { doc, error ->
                    if (!active || catalogUid != PreviewReports.uid.value) return@addSnapshotListener
                    autoPolicy = when {
                        error != null || doc == null || doc.metadata.isFromCache -> null
                        !doc.exists() -> true
                        else -> doc.get("automatic") as? Boolean
                    }
                    updateSource = when {
                        error != null || doc == null -> "Admin setting unavailable"
                        doc.metadata.isFromCache -> "Waiting for server"
                        !doc.exists() -> "App defaults"
                        autoPolicy == null -> "Invalid admin setting"
                        autoPolicy == false -> "Off by admin"
                        else -> "Allowed by admin"
                    }
                }
            onDispose { active = false; registration.remove() }
        }
    }
    val autoAllowed = remote.autoCheckPreview && (!reportsEnabled || autoPolicy == true)
    val latestAutoAllowed = androidx.compose.runtime.rememberUpdatedState(autoAllowed)

    fun checkForUpdate(manual: Boolean = false) {
        if (!BuildConfig.DEBUG) {
            if (manual) {
                val store = android.net.Uri.parse("https://play.google.com/store/apps/details?id=" + context.packageName)
                runCatching { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, store)) }
                    .onFailure { Toast.makeText(context, "Could not open Google Play.", Toast.LENGTH_SHORT).show() }
            }
            return
        }
        if (manual) manualCheck = true
        if (checkingForUpdate) return
        checkingForUpdate = true
        updateScope.launch {
            try {
                val result = UpdateManager.checkForUpdateResult()
                if (!manualCheck && (!latestAutoAllowed.value || !RemoteSettings.state.value.autoCheckPreview)) return@launch
                val source = if (manualCheck) "Manual" else "Automatic"
                if (result.isFailure) {
                    previewCheckStatus = "$source check failed. Try again."
                    if (manualCheck) Toast.makeText(context, "Could not check for updates. Try again.", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                checkedOnLaunch = true
                val info = result.getOrNull()
                val newlyAvailable = info != null && availableVersion != info.versionName
                previewCheckStatus = if (info == null) "$source check • Up to date"
                    else "$source check • Build ${info.versionCode} available"
                availableVersion = info?.versionName
                if (info != null && (manualCheck || (newlyAvailable && navigation.activeTab != NavTab.PROFILE))) {
                    updateInfo = info
                } else if (manualCheck && info == null) {
                    Toast.makeText(context, "You are using the latest APS TOOLS version.", Toast.LENGTH_SHORT).show()
                }
            } finally {
                checkingForUpdate = false
                manualCheck = false
            }
        }
    }

    LaunchedEffect(isActive, activeTab, autoAllowed) {
        if (isActive && autoAllowed && (!checkedOnLaunch || activeTab == NavTab.PROFILE)) checkForUpdate()
    }

    val savedHistory by preferencesManager.history.collectAsState()
    var confirmHistoryClear by remember { mutableStateOf(false) }
    if (confirmHistoryClear) ConfirmAction("Delete all history?",
        "All saved results and scans on this device will be deleted, including those outside your search. Recently used tools will stay.",
        { confirmHistoryClear = false }) { preferencesManager.clearHistory() }

    var chooseTheme by rememberSaveable { mutableStateOf(false) }
    if (chooseTheme) ChooseOption("Choose theme", listOf("Light", "Dark"),
        if (isCurrentlyDark) "Dark" else "Light", { chooseTheme = false }) {
        preferencesManager.setThemeMode(if (it == "Dark") ThemeMode.DARK else ThemeMode.LIGHT)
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
                testTag = "tool_card_compressor",
                summary = "Reduce photo file size."
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_RESIZER,
                title = "Image Resizer",
                description = "Custom dimensions, pixels, aspect ratio lock, and quick presets.",
                icon = Icons.Default.AspectRatio,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.teal,
                testTag = "tool_card_resizer",
                summary = "Set a new image size."
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_CROPPER,
                title = "Image Cropper",
                description = "Crop images using pixel coordinates.",
                icon = Icons.Default.Crop,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.purple,
                testTag = "tool_card_image_cropper",
                summary = "Trim an image."
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_CONVERTER,
                title = "Image Converter",
                description = "Convert images to JPG, PNG or WEBP.",
                icon = Icons.Default.Transform,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.orange,
                testTag = "tool_card_image_converter",
                summary = "Change image format."
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_ROTATE,
                title = "Image Rotate",
                description = "Rotate images by 90, 180 or 270 degrees.",
                icon = Icons.Default.RotateRight,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.indigo,
                testTag = "tool_card_image_rotate",
                summary = "Turn a photo."
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_FLIP,
                title = "Image Flip",
                description = "Flip images horizontally or vertically.",
                icon = Icons.Default.Flip,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.green,
                testTag = "tool_card_image_flip",
                summary = "Mirror an image."
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_WATERMARK,
                title = "Image Watermark",
                description = "Add a text watermark to an image.",
                icon = Icons.Default.BrandingWatermark,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.rose,
                testTag = "tool_card_image_watermark",
                summary = "Add text to photos."
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_METADATA_VIEWER,
                title = "Image Metadata Viewer",
                description = "View image dimensions and available metadata.",
                icon = Icons.Default.Info,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.sky,
                testTag = "tool_card_image_metadata_viewer",
                summary = "Read photo details."
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_METADATA_REMOVER,
                title = "Image Metadata Remover",
                description = "Export a new PNG without copying source metadata.",
                icon = Icons.Default.DeleteSweep,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.amber,
                testTag = "tool_card_image_metadata_remover",
                summary = "Strip metadata."
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_MERGER,
                title = "Image Merger",
                description = "Combine 2 to 8 images horizontally or vertically.",
                icon = Icons.Default.Collections,
                category = ToolCategory.IMAGE_TOOLS,
                accentColor = accents.violet,
                testTag = "tool_card_image_merger",
                summary = "Join up to 8 photos."
            ),
            ToolDefinition(
                screen = AppScreen.PDF_UNLOCK,
                title = "PDF Unlock",
                description = "Remove PDF password protection with the correct password.",
                icon = Icons.Default.LockOpen,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.teal,
                testTag = "tool_card_pdf_unlock",
                summary = "Unlock with a password."
            ),
            ToolDefinition(
                screen = AppScreen.PDF_PROTECT,
                title = "PDF Password Protect",
                description = "Encrypt PDF files with a password offline.",
                icon = Icons.Default.Lock,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.rose,
                testTag = "tool_card_pdf_protect",
                summary = "Set a PDF password."
            ),
            ToolDefinition(
                screen = AppScreen.PDF_WATERMARK,
                title = "PDF Watermark",
                description = "Add a custom text watermark to PDF pages offline.",
                icon = Icons.Default.BrandingWatermark,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.purple,
                testTag = "tool_card_pdf_watermark",
                summary = "Add text to PDF pages."
            ),
            ToolDefinition(
                screen = AppScreen.PDF_REORDER,
                title = "PDF Reorder",
                description = "Change the order of PDF pages offline.",
                icon = Icons.Default.SwapVert,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.amber,
                testTag = "tool_card_pdf_reorder",
                summary = "Rearrange PDF pages."
            ),
            ToolDefinition(
                screen = AppScreen.PDF_ROTATE,
                title = "PDF Rotate",
                description = "Rotate selected PDF pages by 90, 180 or 270 degrees.",
                icon = Icons.Default.RotateRight,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.blue,
                testTag = "tool_card_pdf_rotate",
                summary = "Turn selected pages."
            ),
            ToolDefinition(
                screen = AppScreen.PDF_EXTRACTOR,
                title = "PDF Page Extractor",
                description = "Extract selected PDF pages and ranges offline.",
                icon = Icons.Default.ContentCopy,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.green,
                testTag = "tool_card_pdf_extractor",
                summary = "Save selected pages."
            ),
            ToolDefinition(
                screen = AppScreen.PDF_COMPRESSOR,
                title = "PDF Compressor",
                description = "Reduce PDF file size offline.",
                icon = Icons.Default.Compress,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.orange,
                testTag = "tool_card_pdf_compressor",
                summary = "Reduce PDF file size."
            ),
            ToolDefinition(
                screen = AppScreen.PDF_TO_IMAGE,
                title = "PDF to Image",
                description = "Convert PDF pages to JPG or PNG offline.",
                icon = Icons.Default.Image,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.violet,
                testTag = "tool_card_pdf_to_image",
                summary = "Save pages as images."
            ),
            ToolDefinition(
                screen = AppScreen.PDF_SPLITTER,
                title = "PDF Splitter",
                description = "Split a PDF into smaller documents offline.",
                icon = Icons.Default.ContentCut,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.sky,
                testTag = "tool_card_pdf_splitter",
                summary = "Divide a PDF into files."
            ),
            ToolDefinition(
                screen = AppScreen.PDF_MERGER,
                title = "PDF Merger",
                description = "Combine multiple PDF files offline.",
                icon = Icons.Default.MergeType,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.indigo,
                testTag = "tool_card_pdf_merger",
                summary = "Combine PDF files."
            ),
            ToolDefinition(
                screen = AppScreen.IMAGE_TO_PDF,
                title = "Image to PDF Converter",
                description = "Multi-image PDF creation with custom quality & A4 sizing.",
                icon = Icons.Default.PictureAsPdf,
                category = ToolCategory.PDF_TOOLS,
                accentColor = accents.emerald,
                testTag = "tool_card_image_to_pdf",
                summary = "Make a PDF from photos."
            ),
            ToolDefinition(
                screen = AppScreen.SCAN_HISTORY,
                title = "Scan History",
                description = "View and manage manually saved QR and barcode scans.",
                icon = Icons.Default.History,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.slate,
                testTag = "tool_card_scan_history",
                summary = "Find saved scans."
            ),
            ToolDefinition(
                screen = AppScreen.CONTACT_QR_GENERATOR,
                title = "Contact QR Generator",
                description = "Create a digital contact card as a QR code.",
                icon = Icons.Default.Person,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.teal,
                testTag = "tool_card_contact_qr",
                summary = "Share contact details."
            ),
            ToolDefinition(
                screen = AppScreen.QR_IMAGE_SCANNER,
                title = "QR Scanner from Image",
                description = "Read QR codes from saved images and screenshots offline.",
                icon = Icons.Default.Image,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.purple,
                testTag = "tool_card_qr_image_scanner",
                summary = "Scan a QR image."
            ),
            ToolDefinition(
                screen = AppScreen.WIFI_QR_GENERATOR,
                title = "Wi-Fi QR Generator",
                description = "Create a QR code for Wi-Fi access offline.",
                icon = Icons.Default.Wifi,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.blue,
                testTag = "tool_card_wifi_qr",
                summary = "Share Wi-Fi access."
            ),
            ToolDefinition(
                screen = AppScreen.BARCODE_SCANNER,
                title = "Barcode Scanner",
                description = "Scan product barcodes from camera or photos offline.",
                icon = Icons.Default.QrCodeScanner,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.orange,
                testTag = "tool_card_barcode_scanner",
                summary = "Read product codes."
            ),
            ToolDefinition(
                screen = AppScreen.BARCODE_GENERATOR,
                title = "Barcode Generator",
                description = "Generate CODE 128, CODE 39, EAN and UPC barcodes offline.",
                icon = Icons.Default.ViewWeek,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.green,
                testTag = "tool_card_barcode_generator",
                summary = "Create a barcode."
            ),
            ToolDefinition(
                screen = AppScreen.QR_CODE_TOOL,
                title = "QR Code Generator & Scanner",
                description = "Generate crisp custom QR codes and scan instantly from camera or gallery.",
                icon = Icons.Default.QrCode,
                category = ToolCategory.QR_SCANNER,
                accentColor = accents.indigo,
                testTag = "tool_card_qr",
                summary = "Create or scan."
            ),

            // Category 2: Finance & Shopping (4 tools)
            ToolDefinition(
                screen = AppScreen.GST_CALCULATOR,
                title = "GST Calculator",
                description = "Inclusive and exclusive modes with 5%, 12%, 18%, 28% slabs and CGST/SGST split.",
                icon = Icons.Default.ReceiptLong,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.blue,
                testTag = "tool_card_gst",
                summary = "Add or remove GST."
            ),
            ToolDefinition(
                screen = AppScreen.LOAN_EMI_CALCULATOR,
                title = "Loan / EMI Calculator",
                description = "Principal, interest rate, and tenure monthly EMI & payment amortization.",
                icon = Icons.Default.AccountBalance,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.teal,
                testTag = "tool_card_emi",
                summary = "Estimate repayments."
            ),
            ToolDefinition(
                screen = AppScreen.DISCOUNT_CALCULATOR,
                title = "Discount Calculator",
                description = "Original price, discount %, and final sale price with savings breakdown.",
                icon = Icons.Default.LocalOffer,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.purple,
                testTag = "tool_card_discount",
                summary = "Find the sale price."
            ),
            ToolDefinition(
                screen = AppScreen.SPLIT_BILL,
                title = "Bill Splitter & Tip Calculator",
                description = "Split restaurant bills, custom tip %, and round off share per person.",
                icon = Icons.Default.Payments,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.sky,
                testTag = "tool_card_split_bill",
                summary = "Split the bill and tip."
            ),

            // Category 3: Daily Utilities & Health (4 tools)
            ToolDefinition(
                screen = AppScreen.AGE_CALCULATOR,
                title = "Age Calculator",
                description = "Exact age in years, months, days, and next birthday countdown.",
                icon = Icons.Default.Cake,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = accents.orange,
                testTag = "tool_card_age",
                summary = "Check your exact age."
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
                testTag = "tool_card_unit_converter",
                summary = "Convert measurements."
            ),
            ToolDefinition(
                screen = AppScreen.TALLY_COUNTER,
                title = "Digital Tally Counter",
                description = "Vibration tap count, customizable increments, and reset controls.",
                icon = Icons.Default.TouchApp,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = accents.violet,
                testTag = "tool_card_tally",
                summary = "Count with a tap."
            ),

            // Batch 2: Finance & Math (4 tools)
            ToolDefinition(
                screen = AppScreen.PERCENTAGE_CALCULATOR,
                title = "Percentage Calculator",
                description = "Quick % of value, increase/decrease %, and ratio percentage calculator.",
                icon = Icons.Default.Percent,
                category = ToolCategory.MATH_EDUCATION,
                accentColor = accents.orange,
                testTag = "tool_card_percentage",
                summary = "Find a percentage."
            ),
            ToolDefinition(
                screen = AppScreen.PROFIT_LOSS_CALCULATOR,
                title = "Profit & Loss Calculator",
                description = "Cost price, selling price, margin %, profit/loss breakdown with tax option.",
                icon = Icons.Default.TrendingUp,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.green,
                testTag = "tool_card_profit_loss",
                summary = "Check your margin."
            ),
            ToolDefinition(
                screen = AppScreen.CGPA_PERCENTAGE_CALCULATOR,
                title = "CGPA to Percentage Calculator",
                description = "Convert GPA/CGPA to percentage with custom university formula multiplier.",
                icon = Icons.Default.School,
                category = ToolCategory.MATH_EDUCATION,
                accentColor = accents.indigo,
                testTag = "tool_card_cgpa",
                summary = "Convert CGPA."
            ),
            ToolDefinition(
                screen = AppScreen.FUEL_COST_PLANNER,
                title = "Fuel Cost & Mileage Planner",
                description = "Trip distance, fuel mileage economy, total liters and passenger split cost.",
                icon = Icons.Default.LocalGasStation,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.amber,
                testTag = "tool_card_fuel_cost",
                summary = "Estimate trip costs."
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
                testTag = "tool_card_day_finder",
                summary = "Find the weekday."
            ),
            ToolDefinition(
                screen = AppScreen.WORLD_CLOCK,
                title = "World Clock / Timezone Difference",
                description = "Interactive timezone slider, global cities comparison, and day/night clocks.",
                icon = Icons.Default.Public,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = accents.teal,
                testTag = "tool_card_world_clock",
                summary = "Compare times."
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
                testTag = "tool_card_notes_counter",
                summary = "Count words and characters."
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
                testTag = "tool_card_event_countdown",
                summary = "Track time left."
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
                testTag = "tool_card_prime_factor",
                summary = "Find factors."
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
                testTag = "tool_card_inflation_calc",
                summary = "Forecast prices."
            ),
            ToolDefinition(
                screen = AppScreen.TIP_CALCULATOR,
                title = "Simple Tip & Round-Up Calculator",
                description = "Bill amount, tip slider (%), split count, and one-tap round-up total calculation.",
                icon = Icons.Default.Restaurant,
                category = ToolCategory.FINANCE_BUSINESS,
                accentColor = accents.emerald,
                testTag = "tool_card_tip_calculator",
                summary = "Work out a tip."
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
                testTag = "tool_card_aspect_ratio",
                summary = "Scale dimensions."
            ),
            ToolDefinition(
                screen = AppScreen.MULTIPLICATION_TABLE,
                title = "Multiplication Table Generator",
                description = "Instant times tables for any number 1-100 up to ×30 with one-tap copy.",
                icon = Icons.Default.GridOn,
                category = ToolCategory.MATH_EDUCATION,
                accentColor = accents.amber,
                testTag = "tool_card_multiplication_table",
                summary = "Build a times table."
            ),
            ToolDefinition(
                screen = AppScreen.FACTORIAL_EVEN_ODD,
                title = "Factorial & Even/Odd Checker",
                description = "Instant parity check (even/odd) and fast n! computation with exact digit count.",
                icon = Icons.Default.Functions,
                category = ToolCategory.MATH_EDUCATION,
                accentColor = accents.teal,
                testTag = "tool_card_factorial_even_odd",
                summary = "Test odd or even."
            ),

            // Batch 4: Daily Utilities & Sensors (Daily Utilities) (3 tools)
            ToolDefinition(
                screen = AppScreen.LEAP_YEAR_CHECKER,
                title = "Leap Year Checker",
                description = "Check whether any year is a leap year with rule details (400, 100, 4 divisibility).",
                icon = Icons.Default.CalendarMonth,
                category = ToolCategory.DAILY_UTILITIES,
                accentColor = accents.green,
                testTag = "tool_card_leap_year",
                summary = "Test a calendar year."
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
                accentColor = accents.rose,
                testTag = "tool_card_sleep_cycle",
                summary = "Plan your bedtime."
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
    val catalog = remember(allTools) {
        allTools.filter { it.category in V1_VISIBLE_CATEGORIES && it.screen !in V1_HIDDEN_SCREENS }
    }
    val baseTools = remember(catalog, remote) {
        catalog.filterNot { it.category.name in remote.disabledCategories || it.screen.name in remote.disabledTools }
            .takeIf { it.size >= 4 } ?: catalog
    }
    var promoFlags by remember(catalogUid) { mutableStateOf(mapOf<String, Boolean>()) }
    var promoStatus by remember(catalogUid) {
        mutableStateOf(if (catalogUid.isEmpty()) "App settings" else "Checking…")
    }
    if (BuildConfig.DEBUG && catalogUid.isNotEmpty()) {
        androidx.compose.runtime.DisposableEffect(catalogUid) {
            var active = true
            val registration = com.google.firebase.firestore.FirebaseFirestore.getInstance("default")
                .collection("preview_controls").document("banners")
                .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE) { doc, error ->
                    if (!active || catalogUid != PreviewReports.uid.value) return@addSnapshotListener
                    val keys = listOf("home", "tabs", "settings")
                    val valid = doc != null && error == null && keys.all { doc.get(it) is Boolean }
                    promoFlags = if (valid) keys.associateWith { doc?.getBoolean(it) == true } else emptyMap()
                    promoStatus = when {
                        error != null || doc == null -> "Unavailable • using app settings"
                        doc.metadata.isFromCache && !doc.exists() -> "Waiting for server"
                        !doc.exists() -> "App defaults"
                        !valid -> "Invalid settings"
                        doc.metadata.isFromCache -> "Cached"
                        else -> "Synced"
                    }
                }
            onDispose { active = false; registration.remove() }
        }
    }
    var hiddenIds by remember(catalogUid) { mutableStateOf(emptySet<String>()) }
    var catalogSource by remember(catalogUid) {
        mutableStateOf(if (catalogUid.isEmpty()) "App settings" else "Checking…")
    }
    if (BuildConfig.DEBUG && catalogUid.isNotEmpty()) {
        androidx.compose.runtime.DisposableEffect(catalogUid) {
            var active = true
            val registration = com.google.firebase.firestore.FirebaseFirestore.getInstance("default")
                .collection("preview_controls").document("catalog")
                .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE) { doc, error ->
                    if (!active || PreviewReports.uid.value != catalogUid) return@addSnapshotListener
                    val cached = doc?.metadata?.isFromCache == true
                    val ids = (doc?.get("hidden") as? List<*>)?.filterIsInstance<String>()
                    hiddenIds = ids.orEmpty().toSet()
                    catalogSource = when {
                        error != null || doc == null -> "Unavailable • using app settings"
                        cached && !doc.exists() -> "Waiting for server"
                        !doc.exists() -> "App defaults"
                        ids == null -> "Invalid settings"
                        cached -> "Saved settings"
                        else -> "Admin settings synced"
                    }
                }
            onDispose { active = false; registration.remove() }
        }
    }
    val filteredTools = remember(baseTools, hiddenIds) {
        baseTools.filterNot { it.category.name in hiddenIds || it.screen.name in hiddenIds }
    }
    val visibleTools = filteredTools.takeIf { it.size >= 4 } ?: baseTools
    val visibilityStatus = if (filteredTools.size < 4) "Ignored • fewer than 4 tools" else catalogSource
    val openAvailable: (AppScreen) -> Unit = { screen ->
        if (!RemoteSettings.state.value.maintenance && visibleTools.any { it.screen == screen }) {
            onNavigateToTool(screen)
        } else Toast.makeText(context, "Tool temporarily unavailable.", Toast.LENGTH_SHORT).show()
    }

    // Resolve recent tool definitions
    val recentTools = remember(recentScreenNames, visibleTools) {
        recentScreenNames.distinct().mapNotNull { name -> visibleTools.find { it.screen.name == name } }
    }

    // Favorite tool definitions
    val favoriteTools = remember(favoriteScreens, visibleTools) {
        visibleTools.filter { favoriteScreens.contains(it.screen.name) }
    }

    val apsPlayStoreUrl = "https://play.google.com/store/apps/details?id=" + context.packageName

    // APS TOOLS is distributed from its website, not Google Play.
    fun shareAppAction() {
        HapticUtils.performClick(context)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Try APS TOOLS on Google Play!\n$apsPlayStoreUrl"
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
            Column(Modifier.fillMaxWidth()) {
                if (!homeSearchOpen && !(activeTab == NavTab.HOME && navigation.homePage == HomePage.RECENT)) TopAppBar(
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
                        else Text(if (activeTab == NavTab.CATEGORIES) "All Categories" else activeTab.title, fontWeight = FontWeight.Bold)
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
            }
        },
        bottomBar = { if (!homeSearchOpen) {
            Column(modifier = Modifier.fillMaxWidth()) {
                StickyBannerAd(isPremium = isPremium, modifier = Modifier.testTag("sticky_banner_ad"))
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
                                    Text(tab.title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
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
                if (remote.maintenance) {
                    androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                        Text("Tools are temporarily under maintenance. Saved results remain available.", modifier = Modifier.padding(12.dp))
                    }
                } else if (remote.proBanners && promoFlags["tabs"] != false && !homeSearchOpen && !isPremium && activeTab != NavTab.HOME && activeTab != NavTab.PROFILE) {
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clickable { showProDialog = true },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE7A3), contentColor = Color(0xFF422800)), shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color(0xFF805300))
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Unlock APS Tools PRO", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Compare monthly and yearly plans", fontSize = 12.sp)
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
                                allowHomePromo = promoFlags["home"] != false,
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
                                onNavigateToTool = openAvailable,
                                onViewFavourites = { navigation = navigation.select(NavTab.FAVOURITES) },
                                onExploreCategories = { navigation = navigation.openCategory(it) }
                            )

                            NavTab.CATEGORIES -> CategoriesTabContent(
                                selectedCategoryFilter = navigation.category.takeIf { cat -> visibleTools.any { it.category == cat } } ?: ToolCategory.ALL,
                                onCategoryFilterChange = { navigation = navigation.openCategory(it) },
                                allTools = visibleTools,
                                favoriteScreens = favoriteScreens,
                                onToggleFavorite = { screenName ->
                                    HapticUtils.performClick(context)
                                    preferencesManager.toggleFavorite(screenName)
                                },
                                onNavigateToTool = openAvailable
                            )

                            NavTab.FAVOURITES -> FavoritesTabContent(
                                favoriteTools = favoriteTools,
                                onToggleFavorite = { screenName ->
                                    HapticUtils.performClick(context)
                                    preferencesManager.toggleFavorite(screenName)
                                },
                                onNavigateToTool = openAvailable,
                                onBrowseTools = { navigation = navigation.openCategory(ToolCategory.ALL) }
                            )

                            NavTab.HISTORY -> ToolHistoryTab(visibleTools, preferencesManager, openAvailable)

                            NavTab.PROFILE -> ProfileTabContent(
                                autoAllowed = autoAllowed,
                                policyStatus = if (!remote.autoCheckPreview) "Off by configuration" else if (reportsEnabled) updateSource else "App settings",
                                allowSettingsPromo = promoFlags["settings"] != false,
                                bannerStatus = "PRO banners • $promoStatus",
                                catalogStatus = "Tools ${visibleTools.size}/${catalog.size} • $visibilityStatus",
                                listState = rememberLazyListState(),
                                isPremium = isPremium,
                                isDark = isCurrentlyDark,
                                onOpenPro = { showProDialog = true },
                                onThemeChange = { chooseTheme = true },
                                onShareApp = { shareAppAction() },
                                onPrivacyPolicy = {
                                    HapticUtils.performClick(context)
                                    com.aistudio.smarttoolkit.tyvz.ui.components.openProUrl(context, "https://apstools.akhisave.online/privacy-policy.html")
                                },
                                updateAvailable = availableVersion != null,
                                previewCheckStatus = if (checkingForUpdate) "Checking for updates…" else previewCheckStatus,
                                onCheckForUpdate = {
                                    HapticUtils.performClick(context)
                                    checkForUpdate(manual = true)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    if (isActive && !showProDialog && !homeSearchOpen) MembershipReminders(membership) { showProDialog = true }
    if (showProDialog) {
        ProUpgradeDialog(
            billingManager = billingManager,
            onDismissRequest = { showProDialog = false }
        )
    }

}

// -----------------------------------------------------------------------------------------
// TAB 1: HOME TAB CONTENT
// -----------------------------------------------------------------------------------------
@Composable
private fun HomeTabContent(
    allowHomePromo: Boolean,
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
    onViewFavourites: () -> Unit,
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
    var confirmSearchClear by remember { mutableStateOf(false) }
    if (confirmSearchClear) ConfirmAction("Clear recent searches?", "Saved results and recently used tools will stay.", { confirmSearchClear = false }) {
        saveSearches(arrayListOf())
    }
    var quickIds by remember(allTools) {
        val available = allTools.map { it.screen.name }
        val saved = quickPrefs.getString("tools", null)?.split(",").orEmpty()
        mutableStateOf((saved + defaultQuick + available).distinct().filter { it in available }.take(4))
    }
    var editingQuick by remember { mutableStateOf(false) }
    if (editingQuick) {
        androidx.compose.runtime.key(allTools) { QuickAccessEditor(allTools, quickIds, onCancel = { editingQuick = false }) { ids ->
            quickIds = ids
            quickPrefs.edit().putString("tools", ids.joinToString(",")).apply()
            editingQuick = false
        } }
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
    val favouritesRow = rememberAnchoredListState(favourites.take(4).map { it.screen.name })
    val quickRow = rememberLazyListState()
    val recentRow = rememberLazyListState()
    val recentTimes by preferencesManager.recentTimes.collectAsState()

    if (page == HomePage.RECENT) {
        RecentToolsPage(recentTools, recentTimes, favoriteScreens, onToggleFavorite,
            onNavigateToTool, onBack = { onPageChange(HomePage.MAIN) },
            onClear = { preferencesManager.clearRecentTools() })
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
        val results = allTools.filter { query.isEmpty() || it.title.contains(query, true) || it.description.contains(query, true) || it.summary.contains(query, true) || it.category.title.contains(query, true) }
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
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                val columns = toolColumns(maxWidth)
                val openResult: (AppScreen) -> Unit = { screen ->
                    if (query.isNotEmpty()) saveSearches(ArrayList((listOf(query.take(100)) + recentSearches).distinct().take(8)))
                    onNavigateToTool(screen)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = searchPageListState,
                    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(ToolGap)
                ) {
                    if (query.isEmpty()) {
                        item(key = "trending") { TrendingTools(allTools, openResult) }
                    }
                    item(key = "results") {
                        Text(if (query.isEmpty()) "All Tools (${results.size})" else "RESULTS (${results.size})",
                            fontWeight = FontWeight.Bold)
                    }
                    if (results.isEmpty()) item { Text("No matching tools found") }
                    items(results.chunked(columns), key = { "result/${it.first().screen.name}" }) { row ->
                        SearchToolRow(row, columns, favoriteScreens, onToggleFavorite, openResult)
                    }
                    if (query.isEmpty() && recentSearches.isNotEmpty()) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("RECENT SEARCHES", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                                TextButton(onClick = { confirmSearchClear = true }) { Text("Clear") }
                            }
                            LazyRow(state = termsRow, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(recentSearches) { term -> TextButton(onClick = { searchQuery = term }) { Text(term) } }
                            }
                        }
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
        if (isPremium || allowHomePromo) item(key = "pro") {
            HomeProCard(isPremium = isPremium, onOpen = onOpenPro)
        }
        item(key = "featured") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Featured Tools", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = { onExploreCategories(ToolCategory.ALL) }) { Text("View All (${allTools.size})") }
            }
            ToolShelf(allTools.take(6), featuredRow, favoriteScreens, onToggleFavorite, onNavigateToTool)
        }
        if (favourites.isNotEmpty()) {
            item(key = "favourites") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Favourites", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onViewFavourites, modifier = Modifier.testTag("home_view_all_favourites")) {
                        Text("View All (${favourites.size})")
                    }
                }
                ToolShelf(favourites.take(4), favouritesRow, favoriteScreens, onToggleFavorite, onNavigateToTool)
            }
        }
        item(key = "quick") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Quick Access", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    editingQuick = true
                }) { Text("Edit") }
            }
            val quickTools = quickIds.mapNotNull { id -> allTools.firstOrNull { it.screen.name == id } }
            ToolShelf(quickTools, quickRow, favoriteScreens, onToggleFavorite, onNavigateToTool)
        }
        if (recentTools.isNotEmpty()) {
            item(key = "recent") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Recently Used", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { onPageChange(HomePage.RECENT) }) { Text("View All") }
                }
                ToolShelf(recentTools.take(6), recentRow, favoriteScreens, onToggleFavorite, onNavigateToTool, recentTimes)
            }
        }
        item(key = "categories") {
            Text("Categories", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            HomeCategories(allTools, onExploreCategories)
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
    val categories = remember(allTools) {
        ToolCategory.values().filter { cat -> cat != ToolCategory.ALL && allTools.any { it.category == cat } }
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
    autoAllowed: Boolean,
    policyStatus: String,
    allowSettingsPromo: Boolean,
    bannerStatus: String,
    catalogStatus: String,
    listState: LazyListState,
    isPremium: Boolean,
    isDark: Boolean,
    onOpenPro: () -> Unit,
    onThemeChange: () -> Unit,
    onShareApp: () -> Unit,
    onPrivacyPolicy: () -> Unit,
    updateAvailable: Boolean,
    previewCheckStatus: String,
    onCheckForUpdate: () -> Unit
) {
    val context = LocalContext.current
    val member by BillingManager.getInstance(context).membership.collectAsState()
    var showFeedback by remember { mutableStateOf(false) }
    var showReviewerAccess by remember { mutableStateOf(false) }
    var feedbackBusy by remember { mutableStateOf(false) }
    var feedbackSent by remember { mutableStateOf(false) }
    val appVersion = remember { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "unknown" }
    val privacyOptionsRequired by ConsentManager.privacyOptionsRequired.collectAsState()
    val settingsFlags by RemoteSettings.state.collectAsState()
    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        state = listState,
        modifier = Modifier.fillMaxSize()
    ) {
        if (BuildConfig.DEBUG) item(key = "remote_config") {
            val status by RemoteSettings.connection.collectAsState()
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Preview settings", fontWeight = FontWeight.Bold)
                    Text("$status • Revision ${settingsFlags.revision}", fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Preview build ${BuildConfig.VERSION_CODE}", fontSize = 13.sp)
                    Text(if (autoAllowed) "Automatic update checks on" else "Manual updates only",
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    Text("Updates • $policyStatus", fontSize = 13.sp)
                    Text(previewCheckStatus, fontSize = 13.sp)
                    Text(catalogStatus, fontSize = 13.sp)
                    Text(bannerStatus, fontSize = 13.sp)
                    if (!autoAllowed) {
                        Text("Use Check for Updates below to look for a new preview.", fontSize = 13.sp)
                    }
                    TextButton(onClick = { RemoteSettings.refresh(context.applicationContext) }) { Text("Refresh configuration") }
                }
            }
        }
        if (BuildConfig.DEBUG) item(key = "preview_reports") {
            val reports by PreviewReports.status.collectAsState()
            val deviceUid by PreviewReports.uid.collectAsState()
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Preview reports", fontWeight = FontWeight.Bold)
                    Text(reports, color = MaterialTheme.colorScheme.primary)
                    Text("Optional device test. Shares a random Firebase ID, app version, Android API level, app and tool opens, and timestamps with your private test dashboard.", fontSize = 13.sp)
                    if (deviceUid.isNotEmpty()) {
                        Text("Preview UID", fontWeight = FontWeight.SemiBold)
                        androidx.compose.foundation.text.selection.SelectionContainer {
                            Text(deviceUid, fontSize = 13.sp)
                        }
                    }
                    if (reports == "Off") {
                        Button(onClick = { PreviewReports.setEnabled(context, true) }) { Text("Enable preview reports") }
                    } else {
                        if (reports.contains("failed") || reports.contains("approval")) {
                            TextButton(onClick = { PreviewReports.start(context) }) { Text("Retry sync") }
                        }
                        if (deviceUid.isNotEmpty()) {
                            val shared by PreviewReports.sharePlan.collectAsState()
                            val planStatus by PreviewReports.planStatus.collectAsState()
                            val planBilling = BillingManager.getInstance(context.applicationContext)
                            val eligible by planBilling.adsEligible.collectAsState()
                            LaunchedEffect(eligible, member) {
                                if (PreviewReports.sharePlan.value) PreviewReports.reportPlan()
                            }
                            Text("Plan report · $planStatus", fontWeight = FontWeight.SemiBold)
                            Text("Optional. Share Free, PRO or Unknown and the time with your admin under this preview ID. Turning off stops updates and keeps the last report.", fontSize = 13.sp)
                            TextButton(onClick = { PreviewReports.enablePlan(context, !shared) }) {
                                Text(if (shared) "Turn off plan reports" else "Enable plan reports")
                            }
                            if (shared) {
                                val includeDetails by PreviewReports.shareDetails.collectAsState()
                                Text("Subscription details · " + if (includeDetails) "On" else "Off", fontWeight = FontWeight.SemiBold)
                                Text("Optional. Share status, monthly or yearly term, expiry and auto-renewal with your preview admin. No payment or purchase token is sent.", fontSize = 13.sp)
                                TextButton(onClick = { PreviewReports.enableDetails(context, !includeDetails) }) {
                                    Text(if (includeDetails) "Turn off subscription details" else "Enable subscription details")
                                }
                                TextButton(onClick = { PreviewReports.reportPlan() }) { Text("Sync plan now") }
                            }
                        }
                        TextButton(onClick = { PreviewReports.setEnabled(context, false) }) { Text("Turn off reports") }
                    }
                }
            }
        }
        if (BuildConfig.DEBUG && !isPremium) {
            item(key = "admob_tests") { AdMobTestPanel() }
        }
        if (BuildConfig.DEBUG) item(key = "pro_preview") { MembershipPreview() }
        if (settingsFlags.proBanners && allowSettingsPromo && !isPremium) item { ProBanner(member, onOpenPro) }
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
                    if (member.state == MemberState.FREE || member.state == MemberState.EXPIRED) {
                        SettingsActionRow(Icons.Default.WorkspacePremium,
                            if (member.state == MemberState.EXPIRED) "Renew PRO" else "Remove Ads",
                            "Compare monthly and yearly plans", onClick = onOpenPro)
                    } else MembershipDetails(member) { openProUrl(context, PLAY_MANAGE) }
                    HorizontalDivider()
                    SettingsActionRow(Icons.Default.SystemUpdate, "Restore Purchase", "Google Play account") {
                        BillingManager.getInstance(context).restore()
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
                    SettingsActionRow(Icons.Default.Share, "Share App", "Share APS Tools with friends", onClick = onShareApp)
                    HorizontalDivider()
                    SettingsActionRow(
                        Icons.Default.SystemUpdate, "Check for Updates",
                        if (!BuildConfig.DEBUG) "Open Google Play" else if (updateAvailable) "A new version is available" else "Check for a new version",
                        showNewBadge = updateAvailable, onClick = onCheckForUpdate
                    )
                    HorizontalDivider()
                    if (BuildConfig.DEBUG) {
                        SettingsActionRow(Icons.Default.Star, "Rate on Google Play", "Public ratings are unavailable during testing.") {
                            val page = android.net.Uri.parse("https://play.google.com/store/apps/details?id=" + context.packageName)
                            fun openListing(storeOnly: Boolean): Boolean {
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, page)
                                if (storeOnly) intent.setPackage("com.android.vending")
                                return try {
                                    context.startActivity(intent)
                                    true
                                } catch (_: android.content.ActivityNotFoundException) {
                                    false
                                } catch (_: SecurityException) {
                                    false
                                }
                            }
                            if (!openListing(true) && !openListing(false)) {
                                Toast.makeText(context, "Could not open Google Play. Check your Play Store or browser.", Toast.LENGTH_LONG).show()
                            }
                        }
                        HorizontalDivider()
                    }
                    if (!BuildConfig.DEBUG) {
                        SettingsActionRow(Icons.Default.Lock, "Reviewer access", "Authorized Google Play review account only") {
                            showReviewerAccess = true
                        }
                        HorizontalDivider()
                    }
                    SettingsActionRow(Icons.Default.ThumbUp, "Send Feedback", if (BuildConfig.DEBUG) "Share feedback privately or report a bug" else "Rate the app, share ideas or report a bug") {
                        feedbackSent = false
                        showFeedback = true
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
                    Text("LEGAL", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFF60A5FA) else ApsBlue)
                    SettingsActionRow(Icons.Default.PrivacyTip, "Privacy Policy", "Read our privacy policy", onClick = onPrivacyPolicy)
                    HorizontalDivider()
                    SettingsActionRow(Icons.Default.PrivacyTip, "Terms of Service", "Read our terms of service") {
                        com.aistudio.smarttoolkit.tyvz.ui.components.openProUrl(context, "https://apstools.akhisave.online/terms.html")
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
    if (showReviewerAccess && !BuildConfig.DEBUG) {
        com.aistudio.smarttoolkit.tyvz.ui.components.ReviewerAccessDialog { showReviewerAccess = false }
    }
    if (showFeedback) {
        InAppFeedbackDialog(isSubmitting = feedbackBusy, isSubmitted = feedbackSent,
            onDismiss = { if (!feedbackBusy) showFeedback = false },
            onSubmit = { rating, comment, isBug ->
                if (!feedbackBusy && !feedbackSent) {
                    if (BuildConfig.DEBUG && PreviewReports.uid.value.isEmpty()) {
                        Toast.makeText(context, "Preview reports must be on for this test device.", Toast.LENGTH_LONG).show()
                    } else if (comment.length > 2000) {
                        Toast.makeText(context, "Please keep feedback under 2000 characters.", Toast.LENGTH_SHORT).show()
                    } else {
                        feedbackBusy = true
                        val payload = mutableMapOf<String, Any>(
                            "rating" to rating, "comment" to comment.trim(),
                            "appVersion" to appVersion, "type" to (if (isBug) "bug" else "feedback"),
                            "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                        )
                        val inbox = if (BuildConfig.DEBUG) {
                            payload["status"] = "new"
                            com.google.firebase.firestore.FirebaseFirestore.getInstance("default").collection("preview_feedback")
                        } else {
                            com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("feedback")
                        }
                        inbox.add(payload)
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
    showNewBadge: Boolean = false,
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
        if (showNewBadge) {
            Text(
                text = "NEW",
                modifier = Modifier.padding(horizontal = 8.dp).testTag("new_update_badge")
                    .clip(RoundedCornerShape(50)).background(Color(0xFFC41D32))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                color = Color.White,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.Bold
            )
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
    val member by BillingManager.getInstance(LocalContext.current).membership.collectAsState()
    if ((isPremium || RemoteSettings.state.collectAsState().value.proBanners) && isPremium == member.active) ProBanner(member, onOpen)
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

                Box(Modifier.weight(1f).padding(horizontal = 8.dp), contentAlignment = Alignment.CenterEnd) {
                    Text(
                        text = tool.category.title.uppercase(),
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = tool.accentColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp))
                            .background(tool.backgroundColor).padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
                ToolFavouriteButton(tool, isFavorite, onToggleFavorite)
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
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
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
    onSubmit: (Int, String, Boolean) -> Unit
) {
    var rating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }
    var isBug by remember { mutableStateOf(false) }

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
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    if (BuildConfig.DEBUG) {
                        Text("Preview only. Submit sends your rating, comment, report type, app version and time to the admin. Leave out personal details. Preview reports must be on.", fontSize = 13.sp)
                    }
                    Text(
                        text = "Choose a rating for your experience",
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
                                enabled = !isSubmitting,
                                modifier = Modifier.weight(1f)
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

                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(
                            value = isBug, enabled = !isSubmitting, role = Role.Checkbox, onValueChange = { isBug = it }
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = isBug, onCheckedChange = null, enabled = !isSubmitting)
                        Text("This is a bug report", modifier = Modifier.padding(start = 10.dp))
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { if (!isSubmitting) comment = it },
                        placeholder = { Text(if (isBug) "Which tool did you use and what went wrong?" else "What could we improve?") },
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
                    onClick = { onSubmit(rating, comment, isBug) },
                    enabled = !isSubmitting && rating in 1..5 && (!isBug || comment.isNotBlank()),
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
