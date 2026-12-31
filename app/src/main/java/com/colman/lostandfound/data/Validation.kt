package com.colman.lostandfound.data

enum class FormError { TitleEmpty, IdEmpty, IdTaken, PhoneEmpty, LocationEmpty }

/**
 * Returns every problem with [draft]. Ids are compared trimmed and ignoring case.
 * [exceptKey] is the item being edited, so it can keep its own id.
 */
fun validate(draft: ItemDraft, items: List<Item>, exceptKey: Long?): Set<FormError> {
    val clean = draft.trimmed()
    return buildSet {
        if (clean.title.isEmpty()) add(FormError.TitleEmpty)
        if (clean.id.isEmpty()) {
            add(FormError.IdEmpty)
        } else if (items.any { it.key != exceptKey && it.id.equals(clean.id, ignoreCase = true) }) {
            add(FormError.IdTaken)
        }
        if (clean.phone.isEmpty()) add(FormError.PhoneEmpty)
        if (clean.location.isEmpty()) add(FormError.LocationEmpty)
    }
}

/** The errors that still apply after an edit: changing a field clears that field's errors. */
fun errorsAfterChange(errors: Set<FormError>, old: ItemDraft, new: ItemDraft): Set<FormError> =
    errors.filterNot { error ->
        when (error) {
            FormError.TitleEmpty -> old.title != new.title
            FormError.IdEmpty, FormError.IdTaken -> old.id != new.id
            FormError.PhoneEmpty -> old.phone != new.phone
            FormError.LocationEmpty -> old.location != new.location
        }
    }.toSet()
