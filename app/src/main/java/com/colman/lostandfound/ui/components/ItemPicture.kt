package com.colman.lostandfound.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.colman.lostandfound.R
import com.colman.lostandfound.ui.theme.sizes

/** Pass a null [contentDescription] when the item's title is already shown next to the picture. */
@Composable
fun ItemPicture(
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    Icon(
        painter = painterResource(R.drawable.item_picture),
        contentDescription = contentDescription,
        modifier = modifier.size(MaterialTheme.sizes.itemPicture),
        tint = MaterialTheme.colorScheme.primary,
    )
}

@ThemePreviews
@Composable
private fun ItemPicturePreview() {
    PreviewSurface {
        ItemPicture(
            contentDescription = stringResource(
                R.string.cd_item_picture,
                stringResource(R.string.label_title),
            ),
        )
    }
}
