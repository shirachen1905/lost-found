package com.colman.lostandfound.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.colman.lostandfound.R
import com.colman.lostandfound.data.Item
import com.colman.lostandfound.ui.components.ItemRow
import com.colman.lostandfound.ui.components.ThemePreviews
import com.colman.lostandfound.ui.components.previewItems
import com.colman.lostandfound.ui.theme.LostAndFoundTheme
import com.colman.lostandfound.ui.theme.sizes
import com.colman.lostandfound.ui.theme.spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemsListScreen(
    items: List<Item>,
    onItemClick: (Long) -> Unit,
    onReturnedChange: (Long, Boolean) -> Unit,
    onAddClick: () -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.cd_add_item),
                )
            }
        },
    ) { innerPadding ->
        if (items.isEmpty()) {
            EmptyList(
                onAddClick = onAddClick,
                modifier = Modifier.padding(innerPadding),
            )
        } else {
            val layoutDirection = LocalLayoutDirection.current
            val spacing = MaterialTheme.spacing
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // As content padding, so rows scroll under the bars and the last one clears the FAB.
                contentPadding = PaddingValues(
                    start = innerPadding.calculateStartPadding(layoutDirection) + spacing.m,
                    top = innerPadding.calculateTopPadding() + spacing.s,
                    end = innerPadding.calculateEndPadding(layoutDirection) + spacing.m,
                    bottom = innerPadding.calculateBottomPadding() + spacing.m +
                        MaterialTheme.sizes.fabClearance,
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
                items(items, key = { it.key }) { item ->
                    ItemRow(
                        item = item,
                        onClick = { onItemClick(item.key) },
                        onReturnedChange = { returned -> onReturnedChange(item.key, returned) },
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyList(
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.m),
        verticalArrangement = Arrangement.spacedBy(
            MaterialTheme.spacing.m,
            Alignment.CenterVertically,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.empty_list),
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(onClick = onAddClick) {
            Text(stringResource(R.string.action_add_item))
        }
    }
}

@ThemePreviews
@Composable
private fun ItemsListScreenPreview() {
    LostAndFoundTheme {
        ItemsListScreen(
            items = previewItems,
            onItemClick = {},
            onReturnedChange = { _, _ -> },
            onAddClick = {},
        )
    }
}

@ThemePreviews
@Composable
private fun ItemsListScreenEmptyPreview() {
    LostAndFoundTheme {
        ItemsListScreen(
            items = emptyList(),
            onItemClick = {},
            onReturnedChange = { _, _ -> },
            onAddClick = {},
        )
    }
}
