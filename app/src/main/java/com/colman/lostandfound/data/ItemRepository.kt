package com.colman.lostandfound.data

import androidx.compose.runtime.mutableStateListOf
import java.util.concurrent.atomic.AtomicLong

sealed interface UpdateResult

sealed interface SaveResult : UpdateResult

data class Saved(val key: Long) : SaveResult

data class Invalid(val errors: Set<FormError>) : SaveResult

data object NotFound : UpdateResult

/** The items, in memory only. The app uses [shared]; each test creates its own instance. */
class ItemRepository(initial: List<ItemDraft> = emptyList()) {

    private val _items = mutableStateListOf<Item>() // Compose observes changes
    val items: List<Item> get() = _items
    private val nextKey = AtomicLong(1)

    init {
        initial.forEach { draft ->
            val result = add(draft)
            require(result is Saved) { "Invalid initial item $draft: $result" }
        }
    }

    fun find(key: Long): Item? = _items.find { it.key == key }

    fun add(draft: ItemDraft): SaveResult {
        val errors = validate(draft, _items, exceptKey = null)
        if (errors.isNotEmpty()) return Invalid(errors)
        val key = nextKey.getAndIncrement()
        _items.add(draft.toItem(key))
        return Saved(key)
    }

    fun update(key: Long, draft: ItemDraft): UpdateResult {
        val index = indexOf(key)
        if (index == -1) return NotFound
        val errors = validate(draft, _items, exceptKey = key)
        if (errors.isNotEmpty()) return Invalid(errors)
        _items[index] = draft.toItem(key)
        return Saved(key)
    }

    /** Does nothing if there is no item with [key]. */
    fun setReturned(key: Long, returned: Boolean) {
        val index = indexOf(key)
        if (index != -1) _items[index] = _items[index].copy(returned = returned)
    }

    /** Does nothing if there is no item with [key]. */
    fun delete(key: Long) {
        _items.removeAll { it.key == key }
    }

    private fun indexOf(key: Long): Int = _items.indexOfFirst { it.key == key }

    private fun ItemDraft.toItem(key: Long): Item {
        val clean = trimmed()
        return Item(key, clean.id, clean.title, clean.phone, clean.location, clean.returned)
    }

    companion object {
        val shared = ItemRepository(SampleItems.drafts)
    }
}
