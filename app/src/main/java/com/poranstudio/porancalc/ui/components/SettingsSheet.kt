package com.poranstudio.porancalc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.poranstudio.porancalc.R
import com.poranstudio.porancalc.engine.AngleMode
import com.poranstudio.porancalc.ui.CalculatorUiState
import com.poranstudio.porancalc.ui.theme.OutfitFontFamily
import com.poranstudio.porancalc.ui.theme.PoranTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    uiState: CalculatorUiState,
    historyCount: Int,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetAngleMode: (AngleMode) -> Unit,
    onSetSciNotation: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = PoranTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showConfirmClear by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.sheetBg,
        contentColor = colors.keyText,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("settings_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = colors.brandCalc,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.keyText,
                )
            }

            // Dark / Light Theme
            SettingSwitchCard(
                icon = if (uiState.isDarkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                iconTint = colors.brandCalc,
                title = stringResource(R.string.settings_dark_mode),
                subtitle = stringResource(R.string.settings_dark_mode_desc),
                checked = uiState.isDarkTheme,
                onCheckedChange = onSetDarkTheme,
                testTag = "settings_dark_mode_switch",
            )

            // Default Angle Mode (DEG / RAD)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = stringResource(R.string.settings_angle_unit),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.keyText,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AngleOptionChip(
                            label = stringResource(R.string.settings_angle_deg),
                            selected = uiState.angleMode == AngleMode.DEG,
                            accent = colors.blueOp,
                            onClick = { onSetAngleMode(AngleMode.DEG) },
                            modifier = Modifier.weight(1f),
                            testTag = "settings_deg_button",
                        )
                        AngleOptionChip(
                            label = stringResource(R.string.settings_angle_rad),
                            selected = uiState.angleMode == AngleMode.RAD,
                            accent = colors.purpleAccent,
                            onClick = { onSetAngleMode(AngleMode.RAD) },
                            modifier = Modifier.weight(1f),
                            testTag = "settings_rad_button",
                        )
                    }
                }
            }

            // Scientific Notation
            SettingSwitchCard(
                icon = null,
                leadingText = "10ˣ",
                iconTint = colors.cyanHighlight,
                title = stringResource(R.string.settings_sci_notation),
                subtitle = stringResource(R.string.settings_sci_notation_desc),
                checked = uiState.scientificNotation,
                onCheckedChange = onSetSciNotation,
                testTag = "settings_sci_notation_switch",
            )

            // Haptics
            SettingSwitchCard(
                icon = Icons.Outlined.Vibration,
                iconTint = colors.purpleAccent,
                title = stringResource(R.string.settings_haptics),
                subtitle = stringResource(R.string.settings_haptics_desc),
                checked = uiState.hapticsEnabled,
                onCheckedChange = onSetHaptics,
                testTag = "settings_haptics_switch",
            )

            // Clear History
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = historyCount > 0) { showConfirmClear = true }
                    .testTag("settings_clear_history_button"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        tint = if (historyCount > 0) colors.redClear else colors.mutedText,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.settings_clear_history),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (historyCount > 0) colors.redClear else colors.mutedText,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "$historyCount",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.mutedText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Offline & Developer Badge
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.greenEqual.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, colors.greenEqual.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colors.greenEqual,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings_offline_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.greenEqual,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Text(
                text = "${stringResource(R.string.developer_name)} · ${stringResource(R.string.app_version_label)}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 4.dp),
            )
        }
    }

    if (showConfirmClear) {
        AlertDialog(
            onDismissRequest = { showConfirmClear = false },
            containerColor = colors.cardBg,
            titleContentColor = colors.keyText,
            textContentColor = colors.mutedText,
            title = { Text(stringResource(R.string.history_clear_confirm_title)) },
            text = { Text(stringResource(R.string.history_clear_confirm_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmClear = false
                        onClearHistory()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.redClear),
                ) {
                    Text(stringResource(R.string.action_clear_all))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClear = false }) {
                    Text(stringResource(R.string.action_cancel), color = colors.mutedText)
                }
            },
        )
    }
}

@Composable
private fun SettingSwitchCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    leadingText: String? = null,
) {
    val colors = PoranTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                } else if (leadingText != null) {
                    Text(
                        text = leadingText,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = iconTint,
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.keyText,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = colors.blueOp,
                ),
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}

@Composable
private fun AngleOptionChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    val colors = PoranTheme.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent else colors.keyAltBg,
        border = BorderStroke(1.dp, if (selected) Color.White.copy(alpha = 0.25f) else colors.keyBorder),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else colors.keyText,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}
