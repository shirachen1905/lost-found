package com.colman.lostandfound.details

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.colman.lostandfound.R
import com.colman.lostandfound.ui.theme.LostAndFoundTheme

/** Placeholder until the screen is built. */
class ItemDetailsActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LostAndFoundTheme {
                Scaffold(
                    topBar = { TopAppBar(title = { Text(stringResource(R.string.title_item_details)) }) },
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

    companion object {
        const val EXTRA_ITEM_KEY = "com.colman.lostandfound.extra.ITEM_KEY"

        fun intent(context: Context, key: Long): Intent =
            Intent(context, ItemDetailsActivity::class.java).putExtra(EXTRA_ITEM_KEY, key)
    }
}
