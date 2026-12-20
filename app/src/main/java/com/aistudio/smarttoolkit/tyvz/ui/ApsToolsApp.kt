package com.aistudio.smarttoolkit.tyvz.ui

import com.aistudio.smarttoolkit.tyvz.ads.AdManager
import com.aistudio.smarttoolkit.tyvz.ads.LocalToolFinished
import com.aistudio.smarttoolkit.tyvz.ads.rememberToolBreak
import com.aistudio.smarttoolkit.tyvz.ads.showOnReturn
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.aistudio.smarttoolkit.tyvz.analytics.AppAnalytics
import com.aistudio.smarttoolkit.tyvz.billing.BillingManager
import com.aistudio.smarttoolkit.tyvz.model.AppScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.aistudio.smarttoolkit.tyvz.ui.screens.AgeCalculatorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.AreaConverterScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.BmiCalculatorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.BodyFatScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.BreathingExerciseScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.BubbleLevelScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.CgpaCalculatorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.CompassScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.DashboardScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.DataConverterScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.DayFinderScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.DiscountCalculatorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.FuelCostScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.GstCalculatorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.HeartRateZonesScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.IdealWeightScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.AdvancedImageScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.ImageEditorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.ImageResizerScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.ImageToPdfScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.LoanEmiScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.NotesCounterScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.PercentageCalculatorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.PhotoCompressorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.ProfitLossCalculatorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.QrToolScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.RomanNumeralScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.SplashScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.SplitBillScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.TallyCounterScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.UnitConverterScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.WorldClockScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.Base64ToolScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.UrlEncoderScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.NumberBaseConverterScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.MorseCodeScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.DecisionMakerScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.EventCountdownScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.ScreenLightScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.SoundMeterScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.PrimeFactorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.SpeedConverterScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.InflationCalculatorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.TipCalculatorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.ReverseTextScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.DuplicateRemoverScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.UrlSlugGeneratorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.AspectRatioScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.MultiplicationTableScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.FactorialEvenOddScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.LeapYearScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.DeadPixelTesterScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.SleepCycleCalculatorScreen
import com.aistudio.smarttoolkit.tyvz.ui.screens.WhiteboardScreen

@Composable
fun ApsToolsApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current


    val billingManager = remember { BillingManager.getInstance(context) }

    LaunchedEffect(Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                com.aistudio.smarttoolkit.tyvz.update.UpdateManager.cleanupInstalledUpdates(context.applicationContext)
                AppAnalytics.initialize(context.applicationContext)
                AppAnalytics.logAppOpened(context.applicationContext)
            } catch (e: Throwable) {
                // Background analytics init
            }


        }
    }

    var currentScreen by rememberSaveable { mutableStateOf(AppScreen.SPLASH) }
    val toolBreak = rememberToolBreak(billingManager, currentScreen)
    var finishedThisVisit by rememberSaveable { mutableStateOf(false) }
    val saveableStateHolder = rememberSaveableStateHolder()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val clearInput: () -> Unit = {
        focusManager.clearFocus(force = true)
        keyboard?.hide()
    }

    // The outgoing dashboard can still receive taps while the tool slides in.
    // Record a visit only when we actually navigate, never on activity recreation.
    val openTool: (AppScreen) -> Unit = { tool ->
        if (currentScreen == AppScreen.DASHBOARD) {
            clearInput()
            finishedThisVisit = false
            if (!billingManager.isPremium.value) AdManager.preload(context)
            currentScreen = tool
            AppAnalytics.logToolOpened(context, tool.name)
            com.aistudio.smarttoolkit.tyvz.model.AppPreferencesManager.getInstance(context).recordRecentTool(tool.name)
        }
    }
    val backToDashboard: () -> Unit = {
        if (currentScreen != AppScreen.DASHBOARD && currentScreen != AppScreen.SPLASH) {
            clearInput()
            val tool = currentScreen
            currentScreen = AppScreen.DASHBOARD
            if (!finishedThisVisit && showOnReturn(tool)) toolBreak(AppScreen.DASHBOARD)
        }
    }
    BackHandler(
        enabled = currentScreen != AppScreen.DASHBOARD && currentScreen != AppScreen.SPLASH,
        onBack = backToDashboard
    )

    Surface(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                if (initialState == AppScreen.SPLASH) {
                    fadeIn().togetherWith(fadeOut())
                } else if (targetState != AppScreen.DASHBOARD) {
                    (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> -width / 3 } + fadeOut()
                    )
                } else {
                    (slideInHorizontally { width -> -width / 3 } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> width } + fadeOut()
                    )
                }
            },
            label = "screen_navigation"
        ) { screen ->
            saveableStateHolder.SaveableStateProvider(screen.name) {
                androidx.compose.runtime.CompositionLocalProvider(
                    com.aistudio.smarttoolkit.tyvz.ui.components.LocalToolScreen provides screen,
                    com.aistudio.smarttoolkit.tyvz.ui.screens.LocalResultState provides
                        remember(screen) { com.aistudio.smarttoolkit.tyvz.ui.screens.ResultState() },
                    LocalToolFinished provides {
                        // Ignore late exports from an outgoing screen.
                        if (currentScreen == screen && !finishedThisVisit) {
                            finishedThisVisit = true
                            toolBreak(screen)
                        }
                    }
                ) {
                when (screen) {
                AppScreen.SPLASH -> SplashScreen(
                    onSplashFinished = { currentScreen = AppScreen.DASHBOARD }
                )

                AppScreen.DASHBOARD -> DashboardScreen(
                    billingManager = billingManager,
                    onNavigateToTool = openTool,
                    isActive = currentScreen == AppScreen.DASHBOARD
                )

                // Image & Doc Tools
                AppScreen.PHOTO_COMPRESSOR -> PhotoCompressorScreen(onBack = backToDashboard)
                AppScreen.IMAGE_RESIZER -> ImageResizerScreen(onBack = backToDashboard)
                AppScreen.IMAGE_CROPPER -> ImageEditorScreen(title = "Image Cropper", onBack = backToDashboard)
                AppScreen.IMAGE_CONVERTER -> ImageEditorScreen(title = "Image Converter", onBack = backToDashboard)
                AppScreen.IMAGE_ROTATE -> ImageEditorScreen(title = "Image Rotate", onBack = backToDashboard)
                AppScreen.IMAGE_FLIP -> ImageEditorScreen(title = "Image Flip", onBack = backToDashboard)
                AppScreen.IMAGE_WATERMARK -> AdvancedImageScreen(title = "Image Watermark", onBack = backToDashboard)
                AppScreen.IMAGE_METADATA_VIEWER -> AdvancedImageScreen(title = "Image Metadata Viewer", onBack = backToDashboard)
                AppScreen.IMAGE_METADATA_REMOVER -> AdvancedImageScreen(title = "Image Metadata Remover", onBack = backToDashboard)
                AppScreen.IMAGE_MERGER -> AdvancedImageScreen(title = "Image Merger", onBack = backToDashboard)
                AppScreen.PDF_UNLOCK -> com.aistudio.smarttoolkit.tyvz.ui.screens.PdfUnlockScreen(onBack = backToDashboard)
                AppScreen.PDF_PROTECT -> com.aistudio.smarttoolkit.tyvz.ui.screens.PdfProtectScreen(onBack = backToDashboard)
                AppScreen.PDF_WATERMARK -> com.aistudio.smarttoolkit.tyvz.ui.screens.PdfWatermarkScreen(onBack = backToDashboard)
                AppScreen.PDF_REORDER -> com.aistudio.smarttoolkit.tyvz.ui.screens.PdfReorderScreen(onBack = backToDashboard)
                AppScreen.PDF_ROTATE -> com.aistudio.smarttoolkit.tyvz.ui.screens.PdfRotateScreen(onBack = backToDashboard)
                AppScreen.PDF_EXTRACTOR -> com.aistudio.smarttoolkit.tyvz.ui.screens.PdfExtractScreen(onBack = backToDashboard)
                AppScreen.PDF_COMPRESSOR -> com.aistudio.smarttoolkit.tyvz.ui.screens.PdfCompressScreen(onBack = backToDashboard)
                AppScreen.PDF_TO_IMAGE -> com.aistudio.smarttoolkit.tyvz.ui.screens.PdfToImageScreen(onBack = backToDashboard)
                AppScreen.PDF_SPLITTER -> com.aistudio.smarttoolkit.tyvz.ui.screens.PdfSplitScreen(onBack = backToDashboard)
                AppScreen.PDF_MERGER -> com.aistudio.smarttoolkit.tyvz.ui.screens.PdfMergeScreen(onBack = backToDashboard)
                AppScreen.IMAGE_TO_PDF -> ImageToPdfScreen(onBack = backToDashboard)

                // Financial & Utility Tools
                AppScreen.GST_CALCULATOR -> GstCalculatorScreen(
                    onBack = backToDashboard
                )
                AppScreen.LOAN_EMI_CALCULATOR -> LoanEmiScreen(
                    onBack = backToDashboard
                )
                AppScreen.AGE_CALCULATOR -> AgeCalculatorScreen(
                    onBack = backToDashboard
                )
                AppScreen.SPLIT_BILL -> SplitBillScreen(
                    onBack = backToDashboard,
                    billingManager = billingManager
                )
                AppScreen.DISCOUNT_CALCULATOR -> DiscountCalculatorScreen(
                    onBack = backToDashboard
                )

                // Daily Quick Tools
                AppScreen.SCAN_HISTORY -> com.aistudio.smarttoolkit.tyvz.ui.screens.ScanHistoryScreen(onBack = backToDashboard)
                AppScreen.CONTACT_QR_GENERATOR -> com.aistudio.smarttoolkit.tyvz.ui.screens.ContactQrScreen(onBack = backToDashboard)
                AppScreen.QR_IMAGE_SCANNER -> com.aistudio.smarttoolkit.tyvz.ui.screens.QrImageScannerScreen(onBack = backToDashboard)
                AppScreen.WIFI_QR_GENERATOR -> com.aistudio.smarttoolkit.tyvz.ui.screens.WifiQrScreen(onBack = backToDashboard)
                AppScreen.BARCODE_SCANNER -> com.aistudio.smarttoolkit.tyvz.ui.screens.BarcodeScannerScreen(onBack = backToDashboard)
                AppScreen.BARCODE_GENERATOR -> com.aistudio.smarttoolkit.tyvz.ui.screens.BarcodeGeneratorScreen(onBack = backToDashboard)
                AppScreen.QR_CODE_TOOL -> QrToolScreen(onBack = backToDashboard)
                AppScreen.NOTES_COUNTER -> NotesCounterScreen(onBack = backToDashboard)
                AppScreen.BMI_CALCULATOR -> BmiCalculatorScreen(
                    onBack = backToDashboard
                )
                AppScreen.UNIT_CONVERTER -> UnitConverterScreen(
                    onBack = backToDashboard
                )
                AppScreen.TALLY_COUNTER -> TallyCounterScreen(
                    onBack = backToDashboard
                )

                // Batch 2: Finance & Math
                AppScreen.PERCENTAGE_CALCULATOR -> PercentageCalculatorScreen(
                    onBack = backToDashboard
                )
                AppScreen.PROFIT_LOSS_CALCULATOR -> ProfitLossCalculatorScreen(
                    onBack = backToDashboard
                )
                AppScreen.CGPA_PERCENTAGE_CALCULATOR -> CgpaCalculatorScreen(
                    onBack = backToDashboard
                )
                AppScreen.FUEL_COST_PLANNER -> FuelCostScreen(
                    onBack = backToDashboard
                )

                // Batch 2: Daily Utilities & Device Sensors
                AppScreen.COMPASS_TOOL -> CompassScreen(
                    onBack = backToDashboard
                )
                AppScreen.BUBBLE_LEVEL -> BubbleLevelScreen(
                    onBack = backToDashboard
                )
                AppScreen.DAY_FINDER -> DayFinderScreen(
                    onBack = backToDashboard
                )
                AppScreen.WORLD_CLOCK -> WorldClockScreen(
                    onBack = backToDashboard
                )

                // Batch 2: Health & Fitness
                AppScreen.IDEAL_BODY_WEIGHT -> IdealWeightScreen(
                    onBack = backToDashboard
                )
                AppScreen.BODY_FAT_ESTIMATOR -> BodyFatScreen(
                    onBack = backToDashboard
                )
                AppScreen.BREATHING_EXERCISE -> BreathingExerciseScreen(
                    onBack = backToDashboard
                )
                AppScreen.HEART_RATE_ZONES -> HeartRateZonesScreen(
                    onBack = backToDashboard
                )

                // Batch 2: Science & Converters
                AppScreen.AREA_CONVERTER -> AreaConverterScreen(
                    onBack = backToDashboard
                )
                AppScreen.DATA_STORAGE_CONVERTER -> DataConverterScreen(
                    onBack = backToDashboard
                )
                AppScreen.ROMAN_NUMERAL_CONVERTER -> RomanNumeralScreen(
                    onBack = backToDashboard
                )

                // Batch 3: Text & Developer Utilities
                AppScreen.BASE64_TOOL -> Base64ToolScreen(
                    onBack = backToDashboard
                )
                AppScreen.URL_ENCODER_TOOL -> UrlEncoderScreen(
                    onBack = backToDashboard
                )
                AppScreen.NUMBER_BASE_CONVERTER -> NumberBaseConverterScreen(
                    onBack = backToDashboard
                )
                AppScreen.MORSE_CODE_TOOL -> MorseCodeScreen(
                    onBack = backToDashboard
                )

                // Batch 3: Daily Utilities & Decision Makers
                AppScreen.DECISION_MAKER -> DecisionMakerScreen(
                    onBack = backToDashboard
                )
                AppScreen.EVENT_COUNTDOWN -> EventCountdownScreen(
                    onBack = backToDashboard
                )
                AppScreen.SCREEN_LIGHT -> ScreenLightScreen(
                    onBack = backToDashboard
                )
                AppScreen.SOUND_METER -> SoundMeterScreen(
                    onBack = backToDashboard
                )

                // Batch 3: Math & Academic Utilities
                AppScreen.PRIME_FACTOR_FINDER -> PrimeFactorScreen(
                    onBack = backToDashboard
                )
                AppScreen.SPEED_CONVERTER -> SpeedConverterScreen(
                    onBack = backToDashboard
                )
                AppScreen.INFLATION_CALCULATOR -> InflationCalculatorScreen(
                    onBack = backToDashboard
                )
                AppScreen.TIP_CALCULATOR -> TipCalculatorScreen(
                    onBack = backToDashboard
                )

                // Batch 4: Text & Utility (Media & Documents)
                AppScreen.REVERSE_TEXT_TOOL -> ReverseTextScreen(
                    onBack = backToDashboard
                )
                AppScreen.DUPLICATE_LINE_REMOVER -> DuplicateRemoverScreen(
                    onBack = backToDashboard
                )
                AppScreen.URL_SLUG_GENERATOR -> UrlSlugGeneratorScreen(
                    onBack = backToDashboard
                )

                // Batch 4: Math & Daily Utility (Finance & Shopping)
                AppScreen.ASPECT_RATIO_CALCULATOR -> AspectRatioScreen(
                    onBack = backToDashboard
                )
                AppScreen.MULTIPLICATION_TABLE -> MultiplicationTableScreen(
                    onBack = backToDashboard
                )
                AppScreen.FACTORIAL_EVEN_ODD -> FactorialEvenOddScreen(
                    onBack = backToDashboard
                )

                // Batch 4: Daily Utilities & Sensors (Daily Utilities)
                AppScreen.LEAP_YEAR_CHECKER -> LeapYearScreen(
                    onBack = backToDashboard
                )
                AppScreen.DEAD_PIXEL_TESTER -> DeadPixelTesterScreen(
                    onBack = backToDashboard
                )
                AppScreen.SLEEP_CYCLE_CALCULATOR -> SleepCycleCalculatorScreen(
                    onBack = backToDashboard
                )
                AppScreen.WHITEBOARD_SIGNATURE_PAD -> WhiteboardScreen(
                    onBack = backToDashboard
                )
            }
                }
            }
        }
    }
    com.aistudio.smarttoolkit.tyvz.ui.components.PlayFeedback(billingManager)
}

// Backward compatibility alias
@Composable
fun SmartToolKitApp(modifier: Modifier = Modifier) {
    ApsToolsApp(modifier = modifier)
}

@Composable
fun MainDashboardScreen(modifier: Modifier = Modifier) {
    ApsToolsApp(modifier = modifier)
}
