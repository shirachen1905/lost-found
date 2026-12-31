package com.colman.lostandfound.list

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.colman.lostandfound.data.ItemRepository
import com.colman.lostandfound.details.ItemDetailsActivity
import com.colman.lostandfound.newitem.NewItemActivity
import com.colman.lostandfound.ui.theme.LostAndFoundTheme

class ItemsListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = ItemRepository.shared
        setContent {
            LostAndFoundTheme {
                ItemsListScreen(
                    items = repository.items,
                    onItemClick = { key -> startActivity(ItemDetailsActivity.intent(this, key)) },
                    onReturnedChange = repository::setReturned,
                    onAddClick = { startActivity(NewItemActivity.intent(this)) },
                )
            }
        }
    }
}
