package com.colman.lostandfound

import com.colman.lostandfound.data.FormError
import com.colman.lostandfound.data.Invalid
import com.colman.lostandfound.data.Item
import com.colman.lostandfound.data.ItemDraft
import com.colman.lostandfound.data.ItemRepository
import com.colman.lostandfound.data.NotFound
import com.colman.lostandfound.data.SampleItems
import com.colman.lostandfound.data.Saved
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemRepositoryTest {

    private val repository = ItemRepository() // JUnit builds a new test class instance per test

    private val bag = ItemDraft("A1", "Bag", "050-1111111", "Library")
    private val keys = ItemDraft("B2", "Keys", "050-2222222", "Lobby")

    private fun addSaved(draft: ItemDraft): Long {
        val result = repository.add(draft)
        assertTrue("expected Saved, was $result", result is Saved)
        return (result as Saved).key
    }

    @Test
    fun newRepositoryIsEmpty() {
        assertEquals(emptyList<Item>(), repository.items)
    }

    @Test
    fun addStoresTrimmedItem() {
        val key = addSaved(ItemDraft(" A1 ", " Bag ", " 050-1111111 ", " Library ", returned = true))

        val expected = Item(key, "A1", "Bag", "050-1111111", "Library", true)
        assertEquals(listOf(expected), repository.items)
        assertEquals(expected, repository.find(key))
    }

    @Test
    fun addGivesEachItemItsOwnKey() {
        assertNotEquals(addSaved(bag), addSaved(keys))
    }

    @Test
    fun addWithTakenIdIsRejected() {
        addSaved(bag)
        val before = repository.items.toList()

        assertEquals(Invalid(setOf(FormError.IdTaken)), repository.add(keys.copy(id = " a1 ")))
        assertEquals(before, repository.items)
    }

    @Test
    fun addWithEmptyFieldIsRejected() {
        assertEquals(Invalid(setOf(FormError.TitleEmpty)), repository.add(bag.copy(title = " ")))
        assertEquals(emptyList<Item>(), repository.items)
    }

    @Test
    fun editKeepingTheSameIdIsAllowed() {
        val key = addSaved(bag)

        assertEquals(Saved(key), repository.update(key, bag.copy(title = "Backpack")))
        assertEquals("Backpack", repository.find(key)?.title)
        assertEquals(Saved(key), repository.update(key, bag.copy(id = "a1")))
        assertEquals("a1", repository.find(key)?.id)
    }

    @Test
    fun editChangingTheIdKeepsTheKeyAndFreesTheOldId() {
        val key = addSaved(bag)

        assertEquals(Saved(key), repository.update(key, bag.copy(id = "C3")))
        assertEquals("C3", repository.find(key)?.id)
        assertNotEquals(key, addSaved(keys.copy(id = "A1")))
    }

    @Test
    fun editToAnotherItemsIdIsRejected() {
        addSaved(bag)
        val key = addSaved(keys)
        val before = repository.find(key)

        assertEquals(Invalid(setOf(FormError.IdTaken)), repository.update(key, keys.copy(id = "A1")))
        assertEquals(before, repository.find(key))
    }

    @Test
    fun editWithEmptyFieldIsRejected() {
        val key = addSaved(bag)
        val before = repository.find(key)

        assertEquals(Invalid(setOf(FormError.PhoneEmpty)), repository.update(key, bag.copy(phone = "")))
        assertEquals(before, repository.find(key))
    }

    @Test
    fun editOfDeletedItemIsNotFound() {
        val key = addSaved(bag)
        repository.delete(key)

        assertEquals(NotFound, repository.update(key, bag))
        assertEquals(emptyList<Item>(), repository.items)
    }

    @Test
    fun deleteRemovesOnlyThatItem() {
        val bagKey = addSaved(bag)
        val keysKey = addSaved(keys)

        repository.delete(bagKey)

        assertNull(repository.find(bagKey))
        assertEquals(listOf(keysKey), repository.items.map { it.key })
    }

    @Test
    fun deleteOfMissingKeyChangesNothing() {
        addSaved(bag)
        val before = repository.items.toList()

        repository.delete(999)

        assertEquals(before, repository.items)
    }

    @Test
    fun setReturnedChangesTheFlagBothWays() {
        val key = addSaved(bag)

        repository.setReturned(key, true)
        assertEquals(true, repository.find(key)?.returned)
        repository.setReturned(key, false)
        assertEquals(false, repository.find(key)?.returned)
    }

    @Test
    fun setReturnedOfMissingKeyChangesNothing() {
        addSaved(bag)
        val before = repository.items.toList()

        repository.setReturned(999, true)

        assertEquals(before, repository.items)
    }

    @Test
    fun allSampleItemsLoad() {
        val seeded = ItemRepository(SampleItems.drafts)

        assertEquals(SampleItems.drafts.map { it.id }, seeded.items.map { it.id })
    }
}
