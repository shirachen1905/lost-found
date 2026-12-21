package com.colman.lostandfound.ui.components

import android.content.res.Configuration
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.colman.lostandfound.ui.theme.LostAndFoundTheme

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Hebrew", locale = "iw")
@Preview(name = "Font 200%", fontScale = 2f)
annotation class ThemePreviews

@Composable
fun PreviewSurface(content: @Composable () -> Unit) {
    LostAndFoundTheme {
        Surface(content = content)
    }
}
