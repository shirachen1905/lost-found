package com.colman.lostandfound

import com.colman.lostandfound.data.FormError
import com.colman.lostandfound.data.Item
import com.colman.lostandfound.data.ItemDraft
import com.colman.lostandfound.data.errorsAfterChange
import com.colman.lostandfound.data.validate
import org.junit.Assert.assertEquals
import org.junit.Test

class ValidationTest {

    private val draft = ItemDraft("B2", "Keys", "050-1234567", "Lobby")
    private val items = listOf(Item(1, "A1", "Bag", "050-7654321", "Library", false))

    private fun errors(draft: ItemDraft, exceptKey: Long? = null) = validate(draft, items, exceptKey)

    @Test
    fun validDraftHasNoErrors() {
        assertEquals(emptySet<FormError>(), errors(draft))
    }

    @Test
    fun emptyOrBlankFieldGivesItsError() {
        for (blank in listOf("", "   ")) {
            assertEquals(setOf(FormError.TitleEmpty), errors(draft.copy(title = blank)))
            assertEquals(setOf(FormError.IdEmpty), errors(draft.copy(id = blank)))
            assertEquals(setOf(FormError.PhoneEmpty), errors(draft.copy(phone = blank)))
            assertEquals(setOf(FormError.LocationEmpty), errors(draft.copy(location = blank)))
        }
    }

    @Test
    fun allEmptyGivesAllErrorsAtOnce() {
        val expected = setOf(
            FormError.TitleEmpty,
            FormError.IdEmpty,
            FormError.PhoneEmpty,
            FormError.LocationEmpty,
        )
        assertEquals(expected, errors(ItemDraft()))
    }

    @Test
    fun takenIdIsRejectedIgnoringCaseAndSpaces() {
        for (id in listOf("A1", "a1", "  A1  ")) {
            assertEquals(setOf(FormError.IdTaken), errors(draft.copy(id = id)))
        }
    }

    @Test
    fun itemCanKeepItsOwnId() {
        assertEquals(emptySet<FormError>(), errors(draft.copy(id = "A1"), exceptKey = 1))
    }

    @Test
    fun changingAFieldClearsOnlyItsError() {
        val all = FormError.entries.toSet()
        val idErrors = setOf(FormError.IdEmpty, FormError.IdTaken)
        fun after(new: ItemDraft) = errorsAfterChange(all, old = draft, new = new)

        assertEquals(all - FormError.TitleEmpty, after(draft.copy(title = "x")))
        assertEquals(all - idErrors, after(draft.copy(id = "x")))
        assertEquals(all - FormError.PhoneEmpty, after(draft.copy(phone = "x")))
        assertEquals(all - FormError.LocationEmpty, after(draft.copy(location = "x")))
    }

    @Test
    fun checkboxClearsNoError() {
        val all = FormError.entries.toSet()
        assertEquals(all, errorsAfterChange(all, old = draft, new = draft.copy(returned = true)))
    }
}
