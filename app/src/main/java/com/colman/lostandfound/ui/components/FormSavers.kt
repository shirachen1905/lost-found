package com.colman.lostandfound.ui.components

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import com.colman.lostandfound.data.FormError
import com.colman.lostandfound.data.ItemDraft

/** Keeps what the user typed across rotation and process death. */
val ItemDraftSaver: Saver<ItemDraft, Any> = listSaver(
    save = { listOf(it.id, it.title, it.phone, it.location, it.returned.toString()) },
    restore = { (id, title, phone, location, returned) ->
        ItemDraft(id, title, phone, location, returned.toBoolean())
    },
)

/** An empty set saves nothing, so restoring falls back to the initial empty set. */
val FormErrorsSaver: Saver<Set<FormError>, Any> = listSaver(
    save = { errors -> errors.map { it.name } },
    restore = { names -> names.map { FormError.valueOf(it) }.toSet() },
)
