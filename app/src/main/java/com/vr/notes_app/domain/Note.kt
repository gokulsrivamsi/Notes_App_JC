package com.vr.notes_app.domain

data class Note(
    val id: Int,
    val title: String,
    val content: String,
    val updatedTime: Long,
    val isPinned: Boolean
)
