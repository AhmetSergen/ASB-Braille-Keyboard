package com.asb.asbkeyboard.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** The theme of the app's screens: yellow on black, like the keyboard, for low-vision users. */
@Composable
fun AsbTheme(content: @Composable () -> Unit) {
    val yellow = Color(0xFFFFFF00)
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = yellow,
            onPrimary = Color.Black,
            secondary = yellow,
            onSecondary = Color.Black,
            background = Color.Black,
            onBackground = Color.White,
            surface = Color.Black,
            onSurface = Color.White,
            surfaceVariant = Color(0xFF2A2A2A),
            onSurfaceVariant = Color(0xFFE0E0E0),
            error = Color(0xFFFF8A80),
        ),
        content = content,
    )
}
