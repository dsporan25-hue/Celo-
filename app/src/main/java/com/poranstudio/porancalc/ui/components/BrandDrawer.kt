package com.poranstudio.porancalc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poranstudio.porancalc.R
import com.poranstudio.porancalc.data.CalcMode
import com.poranstudio.porancalc.ui.theme.OutfitFontFamily
import com.poranstudio.porancalc.ui.theme.PoranTheme

@Composable
fun BrandDrawerSheet(
    currentMode: CalcMode,
    isDarkTheme: Boolean,
    onSelectMode: (CalcMode) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val colors = PoranTheme.colors

    ModalDrawerSheet(
        drawerContainerColor = colors.sheetBg,
        drawerContentColor = colors.keyText,
        modifier = Modifier.width(300.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            // Official Logo & Brand Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.poran_calc_logo),
                    contentDescription = stringResource(R.string.cd_app_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.brand_poran),
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 22.sp,
                            color = colors.brandPoran,
                        )
                        Text(
                            text = " ${stringResource(R.string.brand_calc)}",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 22.sp,
                            color = colors.brandCalc,
                        )
                    }
                    Text(
                        text = stringResource(R.string.developer_name),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.mutedText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = colors.cardBorder)
            Spacer(modifier = Modifier.height(12.dp))

            val itemColors = NavigationDrawerItemDefaults.colors(
                selectedContainerColor = colors.blueOp.copy(alpha = 0.2f),
                selectedIconColor = colors.blueOp,
                selectedTextColor = colors.keyText,
                unselectedIconColor = colors.mutedText,
                unselectedTextColor = colors.keyText,
                unselectedContainerColor = Color.Transparent,
            )

            NavigationDrawerItem(
                label = { Text(stringResource(R.string.mode_standard)) },
                icon = { Icon(Icons.Outlined.Calculate, contentDescription = null) },
                selected = currentMode == CalcMode.STANDARD,
                onClick = { onSelectMode(CalcMode.STANDARD) },
                colors = itemColors,
                modifier = Modifier.testTag("drawer_standard_item"),
            )

            NavigationDrawerItem(
                label = { Text(stringResource(R.string.mode_scientific)) },
                icon = { Icon(Icons.Outlined.Science, contentDescription = null) },
                selected = currentMode == CalcMode.SCIENTIFIC,
                onClick = { onSelectMode(CalcMode.SCIENTIFIC) },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = colors.purpleAccent.copy(alpha = 0.22f),
                    selectedIconColor = colors.purpleAccent,
                    selectedTextColor = colors.keyText,
                    unselectedIconColor = colors.mutedText,
                    unselectedTextColor = colors.keyText,
                ),
                modifier = Modifier.testTag("drawer_scientific_item"),
            )

            NavigationDrawerItem(
                label = { Text(stringResource(R.string.action_history)) },
                icon = { Icon(Icons.Outlined.History, contentDescription = null) },
                selected = false,
                onClick = onOpenHistory,
                colors = itemColors,
                modifier = Modifier.testTag("drawer_history_item"),
            )

            NavigationDrawerItem(
                label = { Text(if (isDarkTheme) "Switch to Light Theme" else "Switch to Dark Theme") },
                icon = {
                    Icon(
                        if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = null,
                    )
                },
                selected = false,
                onClick = onToggleTheme,
                colors = itemColors,
                modifier = Modifier.testTag("drawer_theme_item"),
            )

            NavigationDrawerItem(
                label = { Text(stringResource(R.string.settings_title)) },
                icon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                selected = false,
                onClick = onOpenSettings,
                colors = itemColors,
                modifier = Modifier.testTag("drawer_settings_item"),
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = colors.cardBorder)
            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.drawer_about_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.keyText,
                    )
                    Text(
                        text = stringResource(R.string.drawer_about_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.mutedText,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    FeatureBullet(stringResource(R.string.drawer_feature_bodmas))
                    FeatureBullet(stringResource(R.string.drawer_feature_sci))
                    FeatureBullet(stringResource(R.string.drawer_feature_history))
                    FeatureBullet(stringResource(R.string.drawer_feature_theme))
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.app_version_label),
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun FeatureBullet(text: String) {
    val colors = PoranTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = colors.greenEqual,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = colors.keySubText,
        )
    }
}
