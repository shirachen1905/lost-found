package com.colman.lostandfound.data

data class Item(
    val key: Long,          // internal, stable, never shown or edited
    val id: String,         // the id the user sees and can edit
    val title: String,
    val phone: String,
    val location: String,
    val returned: Boolean,
)
