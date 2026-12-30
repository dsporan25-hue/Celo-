package com.poranstudio.porancalc.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poranstudio.porancalc.R
import com.poranstudio.porancalc.data.CalcMode
import com.poranstudio.porancalc.engine.AngleMode
import com.poranstudio.porancalc.ui.components.BrandDrawerSheet
import com.poranstudio.porancalc.ui.components.CompactNumpadForScientific
import com.poranstudio.porancalc.ui.components.DisplayCard
import com.poranstudio.porancalc.ui.components.HistorySheet
import com.poranstudio.porancalc.ui.components.ScientificFunctionsGrid
import com.poranstudio.porancalc.ui.components.SettingsSheet
import com.poranstudio.porancalc.ui.components.StandardActionBar
import com.poranstudio.porancalc.ui.components.StandardKeypad
import com.poranstudio.porancalc.ui.theme.OutfitFontFamily
import com.poranstudio.porancalc.ui.theme.PoranTheme
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = PoranTheme.colors
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val copiedMsg = stringResource(R.string.action_copied)

    // Pre-cache stable action lambdas so rapid typing only recomposes DisplayCard, never all 40+ buttons
    val onDigit = remember(viewModel) { { d: String -> viewModel.onDigit(d) } }
    val onDecimal = remember(viewModel) { { viewModel.onDecimal() } }
    val onOperator = remember(viewModel) { { op: String -> viewModel.onOperator(op) } }
    val onParenthesis = remember(viewModel) { { p: String -> viewModel.onParenthesis(p) } }
    val onPercent = remember(viewModel) { { viewModel.onPostfix("%") } }
    val onToggleSign = remember(viewModel) { { viewModel.onToggleSign() } }
    val onDelete = remember(viewModel) { { viewModel.onDelete() } }
    val onClearAll = remember(viewModel) { { viewModel.onClearAll() } }
    val onEquals = remember(viewModel) { { viewModel.onEquals() } }
    val onFunction = remember(viewModel) { { f: String -> viewModel.onFunction(f) } }
    val onConstant = remember(viewModel) { { c: String -> viewModel.onConstant(c) } }
    val onPostfix = remember(viewModel) { { s: String -> viewModel.onPostfix(s) } }
    val onReciprocal = remember(viewModel) { { viewModel.onReciprocal() } }
    val onSmartParenthesis = remember(viewModel) { { viewModel.onSmartParenthesis() } }
    val onSetAngleMode = remember(viewModel) { { m: AngleMode -> viewModel.setAngleMode(m) } }
    val onOpenHistory = remember(viewModel) { { viewModel.openHistory(true) } }
    val onOpenSettings = remember(viewModel) { { viewModel.openSettings(true) } }
    val onCopyResult = remember(viewModel) { { viewModel.requestCopyResult() } }
    val onToggleTheme = remember(viewModel) { { viewModel.toggleTheme() } }
    val onToggleSciNotation = remember(viewModel) { { viewModel.toggleScientificNotation() } }
    val onSetCalcMode = remember(viewModel) { { m: CalcMode -> viewModel.setCalcMode(m) } }

    // Single cached background brush (eliminates heavy per-frame radial shader allocations)
    val bgBrush = remember(colors.bgTop, colors.bgBottom, colors.isDark, colors.blueOp, colors.purpleAccent) {
        if (colors.isDark) {
            Brush.verticalGradient(
                listOf(
                    colors.bgTop,
                    colors.bgBottom,
                    Color(0xFF0E1436),
                )
            )
        } else {
            Brush.verticalGradient(listOf(colors.bgTop, colors.bgBottom))
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    LaunchedEffect(viewModel) {
        viewModel.copyEvent.collect { value ->
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("PORAN CALC", value))
            snackbarHostState.showSnackbar(copiedMsg)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            BrandDrawerSheet(
                currentMode = uiState.calcMode,
                isDarkTheme = uiState.isDarkTheme,
                onSelectMode = { mode ->
                    onSetCalcMode(mode)
                    scope.launch { drawerState.close() }
                },
                onOpenHistory = {
                    scope.launch { drawerState.close() }
                    onOpenHistory()
                },
                onOpenSettings = {
                    scope.launch { drawerState.close() }
                    onOpenSettings()
                },
                onToggleTheme = {
                    onToggleTheme()
                    scope.launch { drawerState.close() }
                },
            )
        },
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding(),
                )
            },
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgBrush)
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                val isWideScreen = maxWidth >= 700.dp
                val isCompactHeight = maxHeight < 750.dp

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = if (isWideScreen) 980.dp else 560.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TopBrandBar(
                        isDarkTheme = uiState.isDarkTheme,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onThemeToggle = onToggleTheme,
                        onSettingsClick = onOpenSettings,
                    )

                    if (isWideScreen) {
                        DisplayCard(
                            uiState = uiState,
                            onToggleAngleMode = {
                                onSetAngleMode(
                                    if (uiState.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
                                )
                            },
                            onToggleSciNotation = onToggleSciNotation,
                            onCopyResult = onCopyResult,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp),
                        )

                        StandardActionBar(
                            hapticsEnabled = uiState.hapticsEnabled,
                            onHistoryClick = onOpenHistory,
                            onCopyClick = onCopyResult,
                            onClearAllClick = onClearAll,
                            rowHeight = 48.dp,
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            ScientificFunctionsGrid(
                                angleMode = uiState.angleMode,
                                hapticsEnabled = uiState.hapticsEnabled,
                                onFunction = onFunction,
                                onConstant = onConstant,
                                onPostfix = onPostfix,
                                onOperator = onOperator,
                                onReciprocal = onReciprocal,
                                onAngleMode = onSetAngleMode,
                                onSmartParenthesis = onSmartParenthesis,
                                onDelete = onDelete,
                                onClearAll = onClearAll,
                                buttonHeight = 52.dp,
                                gap = 8.dp,
                                showParenAndDelRow = true,
                                modifier = Modifier.weight(1f),
                            )
                            StandardKeypad(
                                hapticsEnabled = uiState.hapticsEnabled,
                                showActionRow = false,
                                onDigit = onDigit,
                                onDecimal = onDecimal,
                                onOperator = onOperator,
                                onParenthesis = onParenthesis,
                                onPercent = onPercent,
                                onToggleSign = onToggleSign,
                                onDelete = onDelete,
                                onClearAll = onClearAll,
                                onEquals = onEquals,
                                onHistoryClick = onOpenHistory,
                                onCopyClick = onCopyResult,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        ModeSwitcher(
                            currentMode = uiState.calcMode,
                            onSelectMode = onSetCalcMode,
                        )

                        // Keep DisplayCard outside mode switch so switching Standard/Scientific is instant
                        if (uiState.calcMode == CalcMode.STANDARD) {
                            DisplayCard(
                                uiState = uiState,
                                onToggleAngleMode = {
                                    onSetAngleMode(
                                        if (uiState.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
                                    )
                                },
                                onToggleSciNotation = onToggleSciNotation,
                                onCopyResult = onCopyResult,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.28f),
                            )
                            StandardKeypad(
                                hapticsEnabled = uiState.hapticsEnabled,
                                showActionRow = true,
                                onDigit = onDigit,
                                onDecimal = onDecimal,
                                onOperator = onOperator,
                                onParenthesis = onParenthesis,
                                onPercent = onPercent,
                                onToggleSign = onToggleSign,
                                onDelete = onDelete,
                                onClearAll = onClearAll,
                                onEquals = onEquals,
                                onHistoryClick = onOpenHistory,
                                onCopyClick = onCopyResult,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.72f),
                            )
                        } else {
                            val scrollModifier = if (isCompactHeight) {
                                Modifier.verticalScroll(rememberScrollState())
                            } else {
                                Modifier
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .then(scrollModifier),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                DisplayCard(
                                    uiState = uiState,
                                    onToggleAngleMode = {
                                        onSetAngleMode(
                                            if (uiState.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
                                        )
                                    },
                                    onToggleSciNotation = onToggleSciNotation,
                                    onCopyResult = onCopyResult,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (isCompactHeight) 112.dp else 130.dp),
                                )

                                StandardActionBar(
                                    hapticsEnabled = uiState.hapticsEnabled,
                                    onHistoryClick = onOpenHistory,
                                    onCopyClick = onCopyResult,
                                    onClearAllClick = onClearAll,
                                    rowHeight = 48.dp,
                                )

                                ScientificFunctionsGrid(
                                    angleMode = uiState.angleMode,
                                    hapticsEnabled = uiState.hapticsEnabled,
                                    onFunction = onFunction,
                                    onConstant = onConstant,
                                    onPostfix = onPostfix,
                                    onOperator = onOperator,
                                    onReciprocal = onReciprocal,
                                    onAngleMode = onSetAngleMode,
                                    onSmartParenthesis = onSmartParenthesis,
                                    onDelete = onDelete,
                                    onClearAll = onClearAll,
                                    buttonHeight = 48.dp,
                                    gap = 6.dp,
                                    showParenAndDelRow = true,
                                )

                                CompactNumpadForScientific(
                                    hapticsEnabled = uiState.hapticsEnabled,
                                    onDigit = onDigit,
                                    onDecimal = onDecimal,
                                    onOperator = onOperator,
                                    onToggleSign = onToggleSign,
                                    onEquals = onEquals,
                                    buttonHeight = 48.dp,
                                    gap = 6.dp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Collect history entries ONLY when History or Settings sheet is open (zero recomposition during typing)
    if (uiState.showHistorySheet) {
        val historyEntries by viewModel.historyEntries.collectAsStateWithLifecycle()
        HistorySheet(
            entries = historyEntries,
            onReuseExpression = viewModel::reuseHistoryExpression,
            onReuseResult = viewModel::reuseHistoryResult,
            onDeleteEntry = viewModel::deleteHistoryEntry,
            onClearAll = viewModel::clearAllHistory,
            onDismiss = { viewModel.openHistory(false) },
        )
    }

    if (uiState.showSettingsSheet) {
        val historyEntries by viewModel.historyEntries.collectAsStateWithLifecycle()
        SettingsSheet(
            uiState = uiState,
            historyCount = historyEntries.size,
            onSetDarkTheme = viewModel::setDarkTheme,
            onSetAngleMode = onSetAngleMode,
            onSetSciNotation = viewModel::setScientificNotation,
            onSetHaptics = viewModel::setHapticsEnabled,
            onClearHistory = viewModel::clearAllHistory,
            onDismiss = { viewModel.openSettings(false) },
        )
    }
}

@Composable
private fun TopBrandBar(
    isDarkTheme: Boolean,
    onMenuClick: () -> Unit,
    onThemeToggle: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val colors = PoranTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier.testTag("btn_menu"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Menu,
                contentDescription = stringResource(R.string.cd_open_menu),
                tint = colors.keyText,
                modifier = Modifier.size(26.dp),
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.brand_poran),
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 23.sp,
                color = colors.brandPoran,
                letterSpacing = 0.6.sp,
            )
            Text(
                text = " ${stringResource(R.string.brand_calc)}",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 23.sp,
                color = colors.brandCalc,
                letterSpacing = 0.6.sp,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        IconButton(
            onClick = onThemeToggle,
            modifier = Modifier.testTag("btn_theme_toggle"),
        ) {
            Icon(
                imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = stringResource(R.string.cd_toggle_theme),
                tint = if (isDarkTheme) colors.brandCalc else colors.blueOp,
                modifier = Modifier.size(24.dp),
            )
        }

        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier.testTag("btn_settings"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = stringResource(R.string.cd_open_settings),
                tint = colors.keyText,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun ModeSwitcher(
    currentMode: CalcMode,
    onSelectMode: (CalcMode) -> Unit,
) {
    val colors = PoranTheme.colors
    val stdBg = if (currentMode == CalcMode.STANDARD) colors.blueOp else Color.Transparent
    val sciBg = if (currentMode == CalcMode.SCIENTIFIC) colors.purpleAccentEnd else Color.Transparent
    val shape = remember { RoundedCornerShape(18.dp) }
    val border = remember(colors.switcherBorder) { BorderStroke(1.dp, colors.switcherBorder) }

    Surface(
        shape = shape,
        color = colors.switcherTrack,
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("mode_switcher"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ModeTabButton(
                label = stringResource(R.string.mode_standard),
                icon = Icons.Outlined.Calculate,
                active = currentMode == CalcMode.STANDARD,
                activeBg = stdBg,
                onClick = { onSelectMode(CalcMode.STANDARD) },
                modifier = Modifier.weight(1f),
                testTag = "tab_standard",
            )
            ModeTabButton(
                label = stringResource(R.string.mode_scientific),
                icon = Icons.Outlined.Science,
                active = currentMode == CalcMode.SCIENTIFIC,
                activeBg = sciBg,
                onClick = { onSelectMode(CalcMode.SCIENTIFIC) },
                modifier = Modifier.weight(1f),
                testTag = "tab_scientific",
            )
        }
    }
}

@Composable
private fun ModeTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    activeBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    val colors = PoranTheme.colors
    val contentColor = if (active) Color.White else colors.keySubText
    val shape = remember { RoundedCornerShape(15.dp) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .clip(shape)
            .background(activeBg)
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontFamily = OutfitFontFamily,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                fontSize = 15.sp,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}
