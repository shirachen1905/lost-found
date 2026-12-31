package com.colman.lostandfound

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import com.colman.lostandfound.data.FormError
import com.colman.lostandfound.data.ItemDraft
import com.colman.lostandfound.ui.components.FormErrorsSaver
import com.colman.lostandfound.ui.components.ItemDraftSaver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormSaversTest {

    private fun <T> save(saver: Saver<T, Any>, value: T): Any? =
        with(saver) { SaverScope { true }.save(value) }

    private fun <T> roundTrip(saver: Saver<T, Any>, value: T): T? =
        save(saver, value)?.let(saver::restore)

    @Test
    fun draftComesBackUnchanged() {
        val draft = ItemDraft("A1", " Bag ", "050-1234567", "", returned = true)
        assertEquals(draft, roundTrip(ItemDraftSaver, draft))
    }

    @Test
    fun errorsComeBackUnchanged() {
        val errors = setOf(FormError.TitleEmpty, FormError.IdTaken)
        assertEquals(errors, roundTrip(FormErrorsSaver, errors))
    }

    @Test
    fun noErrorsSavesNothing() {
        assertNull(save(FormErrorsSaver, emptySet()))
    }
}
