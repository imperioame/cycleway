package com.cycleway.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun CycleWayTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CycleWayColorScheme,
        typography = CycleWayTypography,
        content = content
    )
}
