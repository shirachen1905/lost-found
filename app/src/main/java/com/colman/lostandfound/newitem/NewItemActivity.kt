package com.colman.lostandfound.newitem

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.colman.lostandfound.R
import com.colman.lostandfound.data.FormError
import com.colman.lostandfound.data.Invalid
import com.colman.lostandfound.data.ItemDraft
import com.colman.lostandfound.data.ItemRepository
import com.colman.lostandfound.data.Saved
import com.colman.lostandfound.data.errorsAfterChange
import com.colman.lostandfound.ui.components.BackTopBar
import com.colman.lostandfound.ui.components.FormErrorsSaver
import com.colman.lostandfound.ui.components.ItemDraftSaver
import com.colman.lostandfound.ui.components.ItemFormScreen
import com.colman.lostandfound.ui.theme.LostAndFoundTheme

class NewItemActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = ItemRepository.shared
        setContent {
            LostAndFoundTheme {
                // Both live as long as this screen, including rotation and process death.
                var form by rememberSaveable(stateSaver = ItemDraftSaver) {
                    mutableStateOf(ItemDraft())
                }
                var errors by rememberSaveable(stateSaver = FormErrorsSaver) {
                    mutableStateOf(emptySet<FormError>())
                }
                Scaffold(
                    topBar = {
                        BackTopBar(title = stringResource(R.string.title_new_item), onBack = ::finish)
                    },
                ) { innerPadding ->
                    ItemFormScreen(
                        form = form,
                        errors = errors,
                        onFormChange = { changed ->
                            errors = errorsAfterChange(errors, old = form, new = changed)
                            form = changed
                        },
                        onSave = {
                            // A second tap while the screen is closing must not add again.
                            if (!isFinishing) {
                                when (val result = repository.add(form)) {
                                    is Saved -> finish()
                                    is Invalid -> errors = result.errors
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                            .imePadding(),
                    )
                }
            }
        }
    }

    companion object {
        fun intent(context: Context): Intent = Intent(context, NewItemActivity::class.java)
    }
}
