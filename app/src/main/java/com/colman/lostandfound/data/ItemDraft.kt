package com.colman.lostandfound.data

/** What the user typed, before it is checked and saved. */
data class ItemDraft(
    val id: String = "",
    val title: String = "",
    val phone: String = "",
    val location: String = "",
    val returned: Boolean = false,
) {
    fun trimmed(): ItemDraft = copy(
        id = id.trim(),
        title = title.trim(),
        phone = phone.trim(),
        location = location.trim(),
    )
}
