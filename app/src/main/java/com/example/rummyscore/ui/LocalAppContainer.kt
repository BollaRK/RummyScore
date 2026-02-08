package com.example.rummyscore.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.rummyscore.AppContainer

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer not provided")
}
