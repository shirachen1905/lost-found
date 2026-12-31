package com.colman.lostandfound.data

/** Demo data, so the list is not empty at start. Shown as typed, like anything a user reports. */
object SampleItems {
    val drafts: List<ItemDraft> = listOf(
        ItemDraft("A101", "Black backpack", "050-0000001", "Library, 2nd floor"),
        ItemDraft("A102", "Student card", "050-0000002", "Cafeteria", returned = true),
        ItemDraft("A103", "Water bottle", "050-0000003", "Building C, room 12"),
    )
}
