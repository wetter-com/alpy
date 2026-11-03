package com.wetter.ski.feature.alpy.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

/** Stub until the onboarding screens are built. */
@Composable
fun AlpyOnboarding(onFinished: (skipped: Boolean) -> Unit) {
    LaunchedEffect(Unit) { onFinished(false) }
}
