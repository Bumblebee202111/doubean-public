package com.github.bumblebee202111.doubean.ui.common

import androidx.compose.runtime.staticCompositionLocalOf

val LocalCanOpenUriInternally = staticCompositionLocalOf<(String) -> Boolean> { { false } }