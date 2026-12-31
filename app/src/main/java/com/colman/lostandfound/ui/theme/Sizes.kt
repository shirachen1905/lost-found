package com.colman.lostandfound.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class Sizes(
    val itemPicture: Dp = 48.dp,
    val minTouchTarget: Dp = 48.dp,
    val fabClearance: Dp = 72.dp, // a 56 dp FAB and the margin under it
)

val LocalSizes = staticCompositionLocalOf { Sizes() }

val MaterialTheme.sizes: Sizes
    @Composable
    @ReadOnlyComposable
    get() = LocalSizes.current
