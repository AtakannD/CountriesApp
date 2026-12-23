package com.atakandalkiran.androidcountriesapp.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition

/** The animation has light artwork, so its background is the same in dark mode. */
private val SplashBackground = Color(0xFFFFFBE7)

/** Plays the animation once, then calls [onFinished]; also when it cannot be loaded. */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val composition = rememberLottieComposition(
        LottieCompositionSpec.Asset("splash_animation_world.json")
    )
    val animatable = rememberLottieAnimatable()
    val currentOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(composition.value, composition.isFailure) {
        if (composition.isFailure) {
            currentOnFinished()
        } else if (composition.value != null) {
            animatable.animate(composition.value)
            currentOnFinished()
        }
    }

    LottieAnimation(
        composition = composition.value,
        progress = { animatable.progress },
        modifier = Modifier
            .fillMaxSize()
            .background(SplashBackground)
    )
}
