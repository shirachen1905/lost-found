package com.colman.lostandfound.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.colman.lostandfound.R
import com.colman.lostandfound.data.FormError
import com.colman.lostandfound.data.ItemDraft
import com.colman.lostandfound.ui.theme.sizes
import com.colman.lostandfound.ui.theme.spacing

/** The form of the New item and Edit item screens. [footer] is shown below Save. */
@Composable
fun ItemFormScreen(
    form: ItemDraft,
    errors: Set<FormError>,
    onFormChange: (ItemDraft) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
    footer: @Composable ColumnScope.() -> Unit = {},
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.m),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
    ) {
        FormField(
            value = form.title,
            onValueChange = { onFormChange(form.copy(title = it)) },
            label = R.string.label_title,
            error = R.string.error_title_empty.takeIf { FormError.TitleEmpty in errors },
        )
        FormField(
            value = form.id,
            onValueChange = { onFormChange(form.copy(id = it)) },
            label = R.string.label_id,
            error = when {
                FormError.IdEmpty in errors -> R.string.error_id_empty
                FormError.IdTaken in errors -> R.string.error_id_taken
                else -> null
            },
        )
        FormField(
            value = form.phone,
            onValueChange = { onFormChange(form.copy(phone = it)) },
            label = R.string.label_phone,
            error = R.string.error_phone_empty.takeIf { FormError.PhoneEmpty in errors },
            keyboardType = KeyboardType.Phone,
        )
        FormField(
            value = form.location,
            onValueChange = { onFormChange(form.copy(location = it)) },
            label = R.string.label_location,
            error = R.string.error_location_empty.takeIf { FormError.LocationEmpty in errors },
            imeAction = ImeAction.Done,
        )
        ReturnedRow(
            returned = form.returned,
            onReturnedChange = { onFormChange(form.copy(returned = it)) },
        )
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_save))
        }
        footer()
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes label: Int,
    @StringRes error: Int?,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(label)) },
        isError = error != null,
        supportingText = error?.let { { Text(stringResource(it)) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        singleLine = true,
    )
}

/** The whole row is one checkbox, so the box itself takes no taps. */
@Composable
private fun ReturnedRow(
    returned: Boolean,
    onReturnedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = MaterialTheme.sizes.minTouchTarget)
            .toggleable(value = returned, role = Role.Checkbox, onValueChange = onReturnedChange)
            .padding(vertical = MaterialTheme.spacing.s),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = returned, onCheckedChange = null)
        Text(
            text = stringResource(R.string.label_returned),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun FormPreview(form: ItemDraft, errors: Set<FormError> = emptySet()) {
    PreviewSurface {
        ItemFormScreen(form = form, errors = errors, onFormChange = {}, onSave = {})
    }
}

private val filledDraft = ItemDraft("A101", "Black backpack", "050-0000001", "Library, 2nd floor")

@ThemePreviews
@Composable
private fun ItemFormEmptyPreview() {
    FormPreview(ItemDraft())
}

@ThemePreviews
@Composable
private fun ItemFormFilledPreview() {
    FormPreview(filledDraft.copy(returned = true))
}

@ThemePreviews
@Composable
private fun ItemFormEmptyErrorsPreview() {
    FormPreview(
        form = ItemDraft(),
        errors = setOf(
            FormError.TitleEmpty,
            FormError.IdEmpty,
            FormError.PhoneEmpty,
            FormError.LocationEmpty,
        ),
    )
}

@ThemePreviews
@Composable
private fun ItemFormIdTakenPreview() {
    FormPreview(form = filledDraft, errors = setOf(FormError.IdTaken))
}
