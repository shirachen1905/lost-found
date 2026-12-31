package com.colman.lostandfound.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.colman.lostandfound.R
import com.colman.lostandfound.data.Item
import com.colman.lostandfound.ui.theme.spacing

@Composable
fun ItemRow(
    item: Item,
    onClick: () -> Unit,
    onReturnedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(MaterialTheme.spacing.m),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ItemPicture(contentDescription = null)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(text = item.id, style = MaterialTheme.typography.bodySmall)
            }
            // The checkbox takes its own taps, so they do not reach the card.
            val checkboxLabel = stringResource(R.string.cd_returned_checkbox, item.title)
            Checkbox(
                checked = item.returned,
                onCheckedChange = onReturnedChange,
                modifier = Modifier.semantics { contentDescription = checkboxLabel },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ItemRowNotReturnedPreview() {
    PreviewSurface {
        ItemRow(item = previewItems[0], onClick = {}, onReturnedChange = {})
    }
}

@ThemePreviews
@Composable
private fun ItemRowReturnedPreview() {
    PreviewSurface {
        ItemRow(item = previewItems[1], onClick = {}, onReturnedChange = {})
    }
}

@ThemePreviews
@Composable
private fun ItemRowLongTitlePreview() {
    PreviewSurface {
        ItemRow(
            item = previewItems[0].copy(
                title = "Black backpack with a laptop sleeve, two notebooks, " +
                    "a calculator and a set of keys in the front pocket",
            ),
            onClick = {},
            onReturnedChange = {},
        )
    }
}
