package com.example.ui.components

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.theme.ObsidianBg
import kotlinx.coroutines.delay

/**
 * Displays the user's exact provided PagePro portrait & landscape splash artwork
 * based on orientation, with a smooth transition directly into the DTP Studio.
 */
@Composable
fun PageProSplashScreen(
    onFinished: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    var fadingOut by remember { mutableStateOf(false) }

    val alpha by animateFloatAsState(
        targetValue = if (fadingOut) 0f else 1f,
        animationSpec = tween(durationMillis = 380),
        label = "splash_fade"
    )

    LaunchedEffect(Unit) {
        delay(1700L)
        fadingOut = true
        delay(380L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .alpha(alpha)
            .clickable { onFinished() }
    ) {
        Image(
            painter = painterResource(
                id = if (isLandscape) R.drawable.splash_landscape else R.drawable.splash_portrait
            ),
            contentDescription = "PagePro Splash Screen",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
