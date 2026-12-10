package com.vani.music.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vani.music.R
import com.vani.music.ui.theme.VaniTheme
import kotlinx.coroutines.delay

@Composable
fun VaniBrandMark(
    iconSize: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_vani_logo),
            contentDescription = "Vani logo",
            modifier = Modifier.size(iconSize)
        )
        Text(
            text = "Vani",
            style = typo.labelLg.copy(letterSpacing = 3.sp),
            color = colors.primary
        )
    }
}

@Composable
fun VaniSplashOverlay(
    reducedMotion: Boolean = false
) {
    var visible by remember { mutableStateOf(!reducedMotion) }
    LaunchedEffect(Unit) {
        if (visible) {
            delay(450L)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(250))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VaniTheme.colors.surfaceContainerLowest),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_vani_logo),
                    contentDescription = "Vani",
                    modifier = Modifier.size(72.dp)
                )
                Text(
                    text = "Vani",
                    style = VaniTheme.typography.headlineLgMobile.copy(letterSpacing = 6.sp),
                    color = VaniTheme.colors.onSurface
                )
                Text(
                    text = "OFFLINE MUSIC INTELLIGENCE",
                    style = VaniTheme.typography.labelSm,
                    color = VaniTheme.colors.secondary
                )
            }
        }
    }
}
