package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.draw.drawBehind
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
import com.example.R
import com.example.data.CalcMode
import com.example.engine.AngleMode
import com.example.ui.components.BrandDrawerSheet
import com.example.ui.components.CompactNumpadForScientific
import com.example.ui.components.DisplayCard
import com.example.ui.components.HistorySheet
import com.example.ui.components.ScientificFunctionsGrid
import com.example.ui.components.SettingsSheet
import com.example.ui.components.StandardActionBar
import com.example.ui.components.StandardKeypad
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PoranTheme
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val historyEntries by viewModel.historyEntries.collectAsStateWithLifecycle()
    val colors = PoranTheme.colors
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val copiedMsg = stringResource(R.string.action_copied)

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    LaunchedEffect(Unit) {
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
                    viewModel.setCalcMode(mode)
                    scope.launch { drawerState.close() }
                },
                onOpenHistory = {
                    scope.launch { drawerState.close() }
                    viewModel.openHistory(true)
                },
                onOpenSettings = {
                    scope.launch { drawerState.close() }
                    viewModel.openSettings(true)
                },
                onToggleTheme = {
                    viewModel.toggleTheme()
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
                    .background(
                        Brush.verticalGradient(listOf(colors.bgTop, colors.bgBottom))
                    )
                    .drawBehind {
                        if (colors.isDark) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(colors.blueOp.copy(alpha = 0.14f), Color.Transparent),
                                    center = center.copy(x = 0f, y = size.height * 0.25f),
                                    radius = size.minDimension * 0.85f,
                                ),
                                center = center.copy(x = 0f, y = size.height * 0.25f),
                                radius = size.minDimension * 0.85f,
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(colors.purpleAccent.copy(alpha = 0.14f), Color.Transparent),
                                    center = center.copy(x = size.width, y = size.height * 0.72f),
                                    radius = size.minDimension * 0.9f,
                                ),
                                center = center.copy(x = size.width, y = size.height * 0.72f),
                                radius = size.minDimension * 0.9f,
                            )
                        }
                    }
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
                    // Top Bar matching Image 2
                    TopBrandBar(
                        isDarkTheme = uiState.isDarkTheme,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onThemeToggle = viewModel::toggleTheme,
                        onSettingsClick = { viewModel.openSettings(true) },
                    )

                    if (isWideScreen) {
                        // Adaptive tablet/foldable dual layout — mirrors the side-by-side reference image!
                        DisplayCard(
                            uiState = uiState,
                            onToggleAngleMode = {
                                viewModel.setAngleMode(
                                    if (uiState.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
                                )
                            },
                            onToggleSciNotation = viewModel::toggleScientificNotation,
                            onCopyResult = viewModel::requestCopyResult,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp),
                        )

                        StandardActionBar(
                            hapticsEnabled = uiState.hapticsEnabled,
                            onHistoryClick = { viewModel.openHistory(true) },
                            onCopyClick = viewModel::requestCopyResult,
                            onClearAllClick = viewModel::onClearAll,
                            rowHeight = 48.dp,
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            ScientificFunctionsGrid(
                                viewModel = viewModel,
                                angleMode = uiState.angleMode,
                                hapticsEnabled = uiState.hapticsEnabled,
                                buttonHeight = 52.dp,
                                gap = 8.dp,
                                showParenAndDelRow = true,
                                modifier = Modifier.weight(1f),
                            )
                            StandardKeypad(
                                viewModel = viewModel,
                                hapticsEnabled = uiState.hapticsEnabled,
                                showActionRow = false,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        // Phone Portrait layout — exact match to Image 2!
                        ModeSwitcher(
                            currentMode = uiState.calcMode,
                            onSelectMode = viewModel::setCalcMode,
                        )

                        AnimatedContent(
                            targetState = uiState.calcMode,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                            label = "calc_mode_transition",
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) { mode ->
                            when (mode) {
                                CalcMode.STANDARD -> {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        DisplayCard(
                                            uiState = uiState,
                                            onToggleAngleMode = {
                                                viewModel.setAngleMode(
                                                    if (uiState.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
                                                )
                                            },
                                            onToggleSciNotation = viewModel::toggleScientificNotation,
                                            onCopyResult = viewModel::requestCopyResult,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(0.30f),
                                        )
                                        StandardKeypad(
                                            viewModel = viewModel,
                                            hapticsEnabled = uiState.hapticsEnabled,
                                            showActionRow = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(0.70f),
                                        )
                                    }
                                }

                                CalcMode.SCIENTIFIC -> {
                                    val scrollModifier = if (isCompactHeight) {
                                        Modifier.verticalScroll(rememberScrollState())
                                    } else {
                                        Modifier
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .then(scrollModifier),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        DisplayCard(
                                            uiState = uiState,
                                            onToggleAngleMode = {
                                                viewModel.setAngleMode(
                                                    if (uiState.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
                                                )
                                            },
                                            onToggleSciNotation = viewModel::toggleScientificNotation,
                                            onCopyResult = viewModel::requestCopyResult,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(if (isCompactHeight) 112.dp else 130.dp),
                                        )

                                        StandardActionBar(
                                            hapticsEnabled = uiState.hapticsEnabled,
                                            onHistoryClick = { viewModel.openHistory(true) },
                                            onCopyClick = viewModel::requestCopyResult,
                                            onClearAllClick = viewModel::onClearAll,
                                            rowHeight = 48.dp,
                                        )

                                        ScientificFunctionsGrid(
                                            viewModel = viewModel,
                                            angleMode = uiState.angleMode,
                                            hapticsEnabled = uiState.hapticsEnabled,
                                            buttonHeight = 48.dp,
                                            gap = 6.dp,
                                            showParenAndDelRow = true,
                                        )

                                        CompactNumpadForScientific(
                                            viewModel = viewModel,
                                            hapticsEnabled = uiState.hapticsEnabled,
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
        }
    }

    if (uiState.showHistorySheet) {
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
        SettingsSheet(
            uiState = uiState,
            historyCount = historyEntries.size,
            onSetDarkTheme = viewModel::setDarkTheme,
            onSetAngleMode = viewModel::setAngleMode,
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

    val stdBg by animateColorAsState(
        targetValue = if (currentMode == CalcMode.STANDARD) colors.blueOp else Color.Transparent,
        animationSpec = tween(220),
        label = "std_tab_bg",
    )
    val sciBg by animateColorAsState(
        targetValue = if (currentMode == CalcMode.SCIENTIFIC) colors.purpleAccentEnd else Color.Transparent,
        animationSpec = tween(220),
        label = "sci_tab_bg",
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.switcherTrack,
        border = BorderStroke(1.dp, colors.switcherBorder),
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

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(15.dp))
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
