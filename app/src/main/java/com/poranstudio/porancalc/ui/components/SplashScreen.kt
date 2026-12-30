package com.poranstudio.porancalc.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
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
import com.poranstudio.porancalc.ui.theme.BrandGold
import com.poranstudio.porancalc.ui.theme.ElectricBlue
import com.poranstudio.porancalc.ui.theme.NavyBgBottom
import com.poranstudio.porancalc.ui.theme.NavyBgDeep
import com.poranstudio.porancalc.ui.theme.NeonPurple
import com.poranstudio.porancalc.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }

    val logoScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.78f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "splash_logo_scale",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "splash_content_alpha",
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(1250L)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NavyBgDeep, Color(0xFF0A1438), NavyBgBottom)
                )
            )
            .drawBehind {
                // Subtle ambient blue/purple neon glow behind the official logo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricBlue.copy(alpha = 0.28f), Color.Transparent),
                        center = center.copy(y = center.y - size.height * 0.06f),
                        radius = size.minDimension * 0.52f,
                    ),
                    center = center.copy(y = center.y - size.height * 0.06f),
                    radius = size.minDimension * 0.52f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonPurple.copy(alpha = 0.22f), Color.Transparent),
                        center = center.copy(x = center.x + size.width * 0.14f, y = center.y + size.height * 0.02f),
                        radius = size.minDimension * 0.44f,
                    ),
                    center = center.copy(x = center.x + size.width * 0.14f, y = center.y + size.height * 0.02f),
                    radius = size.minDimension * 0.44f,
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished,
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .alpha(contentAlpha)
                .padding(horizontal = 32.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(42.dp),
                shadowElevation = 24.dp,
                color = Color.Transparent,
                modifier = Modifier
                    .size(188.dp)
                    .scale(logoScale),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.poran_calc_logo),
                    contentDescription = stringResource(R.string.cd_app_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(42.dp)),
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.brand_poran),
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 36.sp,
                    color = Color.White,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = " ${stringResource(R.string.brand_calc)}",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 36.sp,
                    color = BrandGold,
                    letterSpacing = 1.sp,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF9FB6E8),
                letterSpacing = 0.4.sp,
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 44.dp)
                .alpha(contentAlpha),
        ) {
            Text(
                text = stringResource(R.string.developer_name),
                style = MaterialTheme.typography.labelLarge,
                color = BrandGold,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.app_version_label),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF7B90BA),
            )
        }
    }
}
